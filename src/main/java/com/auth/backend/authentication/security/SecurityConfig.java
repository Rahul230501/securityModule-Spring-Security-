package com.auth.backend.authentication.security;

import com.auth.backend.authentication.config.AppConstant;
import com.auth.backend.authentication.dtos.ApiError;
import com.auth.backend.authentication.dtos.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.OAuth2AuthorizationSuccessHandler;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


import java.util.Map;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final AuthenticationSuccessHandler successHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

                   http
                        .csrf(csrf->csrf.disable())
                        .cors(Customizer.withDefaults())
                           .sessionManagement(sm->sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                        .authorizeHttpRequests(auth ->
                                auth
                                        .requestMatchers(AppConstant.allowedApi).permitAll()
                                        .anyRequest()
                                        .authenticated())
                           .oauth2Login(oauth->oauth.successHandler( successHandler)
                                   .failureHandler(null))
                                   .logout(logout->logout.disable());
                   http.exceptionHandling(ex->ex.authenticationEntryPoint((request, response, authException) ->{
                          authException.printStackTrace();
                          response.setStatus(401);
                          response.setContentType("application/json");
                          String message = authException.getMessage();
                          String error  = (String) request.getAttribute("error");
                          if(error!=null){
                              message = error;
                          }
//                          Map<String,String> errorMap = Map.of("message",message,"status",String.valueOf(401),"statusCode",Integer.toString(401));
                               ApiError apiError = ApiError.of(HttpStatus.UNAUTHORIZED.value(), "Unauthorized Access !!",message,request.getRequestURI(),true);
                          var objectMapper = new ObjectMapper();
                          response.getWriter().write(objectMapper.writeValueAsString(apiError));
                           }
                   ));
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }


    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return  authenticationConfiguration.getAuthenticationManager();
    }


//    @Bean
//    public UserDetailsService userDetailsService(){
//        User.UserBuilder user = User.withDefaultPasswordEncoder();
//        UserDetails user1 = user.username("rahul").password("123").roles("ADMIN").build();
//        UserDetails user2 = user.username("raj").password("abc").roles("USER").build();
//        UserDetails user3 = user.username("vishal").password("xyz").roles("ADMIN").build();
//
//        return new InMemoryUserDetailsManager(user1,user2,user3);
//    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
