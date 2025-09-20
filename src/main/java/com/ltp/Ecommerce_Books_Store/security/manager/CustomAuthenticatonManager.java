package com.ltp.Ecommerce_Books_Store.security.manager;

import java.util.Arrays;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.ltp.Ecommerce_Books_Store.entity.User;
import com.ltp.Ecommerce_Books_Store.service.UserService;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class CustomAuthenticatonManager implements AuthenticationManager {

    private final UserService userService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String inputUsername = authentication.getName();
        String inputRawPassword = authentication.getCredentials().toString();

        User user = userService.getUser(inputUsername); // Fetches from DB
        String storedEncodedPassword = user.getPassword();

        // Log for debugging (DO NOT show passwords in production logs)
        System.out.println("Login request received -> Username: " + inputUsername);
        System.out.println("Raw password (input): " + inputRawPassword);
        System.out.println("Encoded password (DB): " + storedEncodedPassword);
        System.out.println("Password match result: " + bCryptPasswordEncoder.matches(inputRawPassword, storedEncodedPassword));

        // Validate password
        if (!bCryptPasswordEncoder.matches(inputRawPassword, storedEncodedPassword)) {
            System.out.println("❌ Incorrect password - throwing BadCredentialsException");
            throw new BadCredentialsException("You provided Incorrect password");
        }

        // Return authenticated token
        return new UsernamePasswordAuthenticationToken(inputUsername, storedEncodedPassword, Arrays.asList());
    }
}
