package com.auth.backend.authentication.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                   http
                        .csrf(csrf->csrf.disable())
                        .authorizeHttpRequests(auth -> auth
                        .requestMatchers("api/v1/auth")
                        .permitAll()
                        .anyRequest()
                        .authenticated());
                   http.httpBasic(Customizer.withDefaults());
        return http.build();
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
