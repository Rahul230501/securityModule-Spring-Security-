package com.auth.backend.authentication.security;

import com.auth.backend.authentication.entities.Provider;
import com.auth.backend.authentication.entities.RefreshToken;
import com.auth.backend.authentication.entities.User;
import com.auth.backend.authentication.repositories.RefreshTokenRepository;
import com.auth.backend.authentication.repositories.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizationSuccessHandler;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OauthSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CookieService cookieService;
    private final Logger logger = LoggerFactory.getLogger(OauthSuccessHandler.class);

    @Value("${app.auth.frontend.success-redirect}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

       OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
       //identify user details from OAuth2User
        String registrationId = "unknown";
        if(authentication instanceof OAuth2AuthenticationToken){
            registrationId = ((OAuth2AuthenticationToken) authentication).getAuthorizedClientRegistrationId();
        }

        User user;
        switch (registrationId){
            case "google"-> {
                String googleId = oAuth2User.getAttributes().getOrDefault("sub", "").toString();
                String email = oAuth2User.getAttributes().getOrDefault("email", "").toString();
                String name = oAuth2User.getAttributes().getOrDefault("name", "").toString();
                String picture = oAuth2User.getAttributes().getOrDefault("picture", "").toString();

                try {
                    authHelper(googleId,email, name, picture, response, Provider.GOOGLE);
                } catch (Exception e) {
                    logger.error("Error during Google OAuth2 authentication: " + e.getMessage());
                    throw new ServletException("Google OAuth2 authentication failed", e);
                }

               response.getWriter().write("Login successful with Google");
            }
            case "github"->{
                String githubId = oAuth2User.getAttributes().getOrDefault("id", "").toString();
                String name = oAuth2User.getAttributes().getOrDefault("login", "").toString();
                String picture = oAuth2User.getAttributes().getOrDefault("avatar_url", "").toString();
                String email =(String) oAuth2User.getAttributes().get("email");
                if(email==null || email.isEmpty()){
                    // GitHub may not provide email directly; additional API call may be needed.
                    email = name + "@github.com"; // Fallback to a dummy email
                }

               try{
                   authHelper(githubId,email, name, picture, response, Provider.GITHUB);
               }catch (Exception e){
                   logger.error("Error during GitHub OAuth2 authentication: " + e.getMessage());
                   throw new ServletException("GitHub OAuth2 authentication failed", e);
               }

               response.sendRedirect(frontendUrl);
            }
            default -> {
                throw new RuntimeException("Invalid OAuth2 Provider");
            }

        }

    }

    private void authHelper(String id , String email, String name, String picture, HttpServletResponse response,Provider provider){
       User newUser = User.builder()
               .providerId(id)
                .email(email)
                .name(name)
                .image(picture)
                .enable(true)
                .provider(provider)
                .build();

        // Here you would typically check if the user exists in your database
        User user = userRepository.findByEmail(email).orElseGet(() -> userRepository.save(newUser));

        // Generate and save refresh token
        RefreshToken refreshTokenOb = RefreshToken.builder()
                .jti(UUID.randomUUID().toString())
                .user(user)
                .createdAt(Instant.now())
                .expireAt(Instant.now().plusSeconds(jwtService.getRefreshTtlSecond()))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshTokenOb);

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user, refreshTokenOb.getJti());
        cookieService.attachRefreshCookie(response, refreshToken, (int) jwtService.getRefreshTtlSecond());

    }
}
