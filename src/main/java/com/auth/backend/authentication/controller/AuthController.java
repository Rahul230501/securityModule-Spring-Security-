package com.auth.backend.authentication.controller;

import com.auth.backend.authentication.dtos.LoginRequest;
import com.auth.backend.authentication.dtos.TokenResponse;
import com.auth.backend.authentication.dtos.UserDto;
import com.auth.backend.authentication.entities.User;
import com.auth.backend.authentication.repositories.UserRepository;
import com.auth.backend.authentication.security.JwtFilter;
import com.auth.backend.authentication.security.JwtService;
import com.auth.backend.authentication.services.AuthService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser(@RequestBody UserDto userDto){
        userDto.setPassword(passwordEncoder.encode(userDto.getPassword()));
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerService(userDto));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> loginHandler(@RequestBody LoginRequest loginRequest){
           Authentication authentication  = authenticate(loginRequest);
           User user = userRepository.findByEmail(loginRequest.username()).orElseThrow(()->new BadCredentialsException("Invalid Username or Password"));
           if(!user.isEnabled()){
               throw new DisabledException("User is Disabled");
           }
           String accessToken = jwtService.generateToken(user);
           TokenResponse tokenResponse = TokenResponse.of(accessToken,"",jwtService.getAccessTtlSecond(),modelMapper.map(user,UserDto.class));
          return ResponseEntity.ok(tokenResponse);
    }

    private Authentication authenticate(LoginRequest loginRequest) {
        try {
            return authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.username(),loginRequest.password()));
        }catch (Exception e){
            throw new BadCredentialsException("Invalid Username or Password");
        }
    }

}
