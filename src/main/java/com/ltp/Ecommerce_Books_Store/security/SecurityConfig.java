package com.ltp.Ecommerce_Books_Store.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import com.ltp.Ecommerce_Books_Store.security.filter.*;
import com.ltp.Ecommerce_Books_Store.security.manager.CustomAuthenticatonManager;

import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
public class SecurityConfig {

    private final CustomAuthenticatonManager customAuthenticatonManager;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        AuthenticationFilter authenticationFilter = new AuthenticationFilter(customAuthenticatonManager);
        authenticationFilter.setFilterProcessesUrl("/authenticate"); // This is for JWT login

        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable()) // ❗ DISABLE SPRING DEFAULT FORM LOGIN
                .httpBasic(basic -> basic.disable()) // Optional: disable basic auth popup
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/authenticate", "/login", "/auth-login", "/", "/register","/bookstore").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(new ExceptionHandlerFilter(), AuthenticationFilter.class)
                .addFilter(authenticationFilter)
                .addFilterAfter(new JWTAuthorizationFilter(), AuthenticationFilter.class);

        return http.build();
    }
}

