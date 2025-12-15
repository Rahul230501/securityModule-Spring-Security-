package com.auth.backend.authentication.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


import java.util.Map;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

                   http
                        .csrf(csrf->csrf.disable())
                           .cors(Customizer.withDefaults())
                           .sessionManagement(sm->sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                        .authorizeHttpRequests(auth ->
                                auth
                                        .requestMatchers("api/v1/auth/register")
                                        .permitAll()
                                        .requestMatchers("api/v1/auth/login")
                                        .permitAll()
                                        .anyRequest()
                                        .authenticated());
                   http.exceptionHandling(ex->ex.authenticationEntryPoint((request, response, authException) ->{
                          authException.printStackTrace();
                          response.setStatus(401);
                          response.setContentType("application/json");
                          String message = "Unauthorized access "+authException.getMessage();
                          Map<String,String> errorMap = Map.of("message",message,"status",String.valueOf(401),"statusCode",Integer.toString(401));
                          var objectMapper = new ObjectMapper();
                          response.getWriter().write(objectMapper.writeValueAsString(errorMap));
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
