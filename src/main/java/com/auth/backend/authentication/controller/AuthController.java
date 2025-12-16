package com.auth.backend.authentication.controller;

import com.auth.backend.authentication.dtos.LoginRequest;
import com.auth.backend.authentication.dtos.RefreshTokenRequest;
import com.auth.backend.authentication.dtos.TokenResponse;
import com.auth.backend.authentication.dtos.UserDto;
import com.auth.backend.authentication.entities.RefreshToken;
import com.auth.backend.authentication.entities.User;
import com.auth.backend.authentication.repositories.RefreshTokenRepository;
import com.auth.backend.authentication.repositories.UserRepository;
import com.auth.backend.authentication.security.CookieService;
import com.auth.backend.authentication.security.JwtService;
import com.auth.backend.authentication.services.AuthService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CookieService cookieService;


    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser(@RequestBody UserDto userDto){
        userDto.setPassword(passwordEncoder.encode(userDto.getPassword()));
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerService(userDto));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> loginHandler(@RequestBody LoginRequest loginRequest , HttpServletResponse response){
           Authentication authentication  = authenticate(loginRequest);
           User user = userRepository.findByEmail(loginRequest.username()).orElseThrow(()->new BadCredentialsException("Invalid Username or Password"));
           if(!user.isEnabled()){
               throw new DisabledException("User is Disabled");
           }
           //Generate refreshToken
           String jti  = UUID.randomUUID().toString();
           var refreshTokenOb = RefreshToken.builder()
                   .jti(jti)
                   .user(user)
                   .createdAt(Instant.now())
                   .expireAt(Instant.now().plusSeconds(jwtService.getRefreshTtlSecond()))
                   .revoked(false)
                   .build();

           refreshTokenRepository.save(refreshTokenOb);
           String refreshToken = jwtService.generateRefreshToken(user,refreshTokenOb.getJti());
           //Generate accessToken
           String accessToken = jwtService.generateToken(user);

           // attach refresh token to cookies

        cookieService.attachRefreshCookie(response,refreshToken,(int)jwtService.getRefreshTtlSecond());
        cookieService.addNoStoreHeaders(response);

           TokenResponse tokenResponse = TokenResponse.of(accessToken,refreshToken,jwtService.getAccessTtlSecond(),modelMapper.map(user,UserDto.class));
          return ResponseEntity.ok(tokenResponse);
    }

    // request for new access token and refresh token

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> generateRefreshToken(@RequestBody(required = false) RefreshTokenRequest refreshToken, HttpServletResponse response , HttpServletRequest request){
          String token = readRefreshTokenFromRequest(refreshToken,request).orElseThrow(()->new BadCredentialsException("Refresh Token is missing"));

          System.out.println("Refresh Token: "+token);
          if(!jwtService.isRefreshToken(token)){
                throw new BadCredentialsException("Invalid Refresh Token Type");
          }
          String jti = jwtService.getJti(token);
          UUID userId = jwtService.getUserId(token);
          RefreshToken storedRefreshToken = refreshTokenRepository.findByJti(jti).orElseThrow(()->new BadCredentialsException("Invalid Refresh Token"));

          if(storedRefreshToken.isRevoked() || storedRefreshToken.getExpireAt().isBefore(Instant.now())){
                throw new BadCredentialsException("Refresh Token is expired or revoked");
          }
          if(!storedRefreshToken.getUser().getId().equals(userId)){
              throw new BadCredentialsException("Refresh Token does not match the user");
          }
          //refresh token rotate

           storedRefreshToken.setRevoked(true);
           String newJti = UUID.randomUUID().toString();
           storedRefreshToken.setReplacedByToken(newJti);
           refreshTokenRepository.save(storedRefreshToken);

              // create new refresh token
          User user = storedRefreshToken.getUser();
            var newRefreshTokenOb = RefreshToken.builder()
                    .jti(newJti)
                    .user(user)
                    .createdAt(Instant.now())
                    .expireAt(Instant.now().plusSeconds(jwtService.getRefreshTtlSecond()))
                    .revoked(false)
                    .build();

            refreshTokenRepository.save(newRefreshTokenOb);

            String newRefreshToken = jwtService.generateRefreshToken(user,newRefreshTokenOb.getJti());
            String newAccessToken = jwtService.generateToken(user);
            // attach new refresh token to cookies
              cookieService.attachRefreshCookie(response,newRefreshToken,(int)jwtService.getRefreshTtlSecond());
              cookieService.addNoStoreHeaders(response);
              return ResponseEntity.ok(
                      TokenResponse.of(
                              newAccessToken,
                              newRefreshToken,
                              jwtService.getAccessTtlSecond(),
                              modelMapper.map(user,UserDto.class)
                      )
              );


    }


    @PostMapping("/logout")
    public ResponseEntity<Void> logoutHandler(HttpServletRequest request, HttpServletResponse response){
        readRefreshTokenFromRequest(null,request).ifPresent(token->{
            try{
                if(jwtService.isRefreshToken(token)){
                    String jti = jwtService.getJti(token);
                    refreshTokenRepository.findByJti(jti).ifPresent(refreshToken -> {
                        refreshToken.setRevoked(true);
                        refreshTokenRepository.save(refreshToken);
                    });
                }
            }catch (JwtException ignored) {

            }
        });
        cookieService.clearCookies(response);
        cookieService.addNoStoreHeaders(response);
        SecurityContextHolder.clearContext();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


    private Optional<String> readRefreshTokenFromRequest(RefreshTokenRequest body , HttpServletRequest request){

        // 1. Cookies
            if(request.getCookies()!=null){
                Optional<String> value = Arrays.stream(request.getCookies())
                        .filter(c->cookieService.getRefreshTokenCookieName().equals(c.getName()))
                        .map(c->c.getValue())
                        .filter(c->!c.isBlank())
                        .findFirst();

                if(value.isPresent()){
                    return value;
                }
            }

            // 2. body

        if(body!=null && body.refreshToken()!=null && !body.refreshToken().isBlank()){
            return Optional.of(body.refreshToken());
        }

        // 3. custom header

        String refreshHeader = request.getHeader("X-Refresh-Token");
        if(refreshHeader != null && !refreshHeader.isBlank()){
            return Optional.of(refreshHeader.trim());
        }

        // 4. Authorization  = Bearer <Token>

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if(authHeader!=null && authHeader.regionMatches(true,0,"Bearer ",0,7));
        {
            String candidate = authHeader.substring(7).trim();
            if(!candidate.isBlank()){
                try{
                    if(jwtService.isRefreshToken(candidate)){
                        return Optional.of(candidate);
                    }
                }catch (Exception ignored){

                }
            }
                return Optional.empty();
        }
    }

    private Authentication authenticate(LoginRequest loginRequest) {
        try {
            return authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.username(),loginRequest.password()));
        }catch (Exception e){
            throw new BadCredentialsException("Invalid Username or Password !!");
        }
    }

}
