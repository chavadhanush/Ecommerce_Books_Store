package com.ltp.Ecommerce_Books_Store.security.filter;

import java.io.IOException;
import java.util.Date;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ltp.Ecommerce_Books_Store.entity.User;
import com.ltp.Ecommerce_Books_Store.security.SecurityConstants;
import com.ltp.Ecommerce_Books_Store.security.manager.CustomAuthenticatonManager;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class AuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private CustomAuthenticatonManager authenticatonManager;

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        try {
            User user = new ObjectMapper().readValue(request.getInputStream(), User.class);
            Authentication authentication = new UsernamePasswordAuthenticationToken(user.getUsername(),
                    user.getPassword());
            return authenticatonManager.authenticate(authentication);
        } catch (IOException e) {
            throw new RuntimeException();
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
                                            Authentication authResult) throws IOException, ServletException {
        String token = JWT.create()
                .withSubject(authResult.getName())
                .withExpiresAt(new Date(System.currentTimeMillis() + SecurityConstants.TOKEN_EXPIRATION))
                .sign(Algorithm.HMAC512(SecurityConstants.SECRET_KEY));

        response.addHeader(SecurityConstants.AUTHORIZATION, SecurityConstants.BEARER + token);

        System.out.println("✅ LOGIN SUCCESS for user: " + authResult.getName());
        System.out.println("✅ JWT token generated: " + token);

        // Optional: send success message too
        response.setContentType("application/json");
        response.getWriter().write("{ \"success\": true }");
        response.getWriter().flush();
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
                                              AuthenticationException failed) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_OK); // Keep 200 so response body is readable
        response.setContentType("application/json;charset=UTF-8");

        String errorMessage = failed.getMessage();
        String json = "{ \"success\": false, \"error\": \"" + errorMessage + "\" }";

        System.out.println("🔥 Sending login error payload: " + json);

        response.getWriter().write(json);
        response.flushBuffer();
    }

}

 /*   @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
                                              AuthenticationException failed) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write(failed.getMessage());
        response.getWriter().flush(); // Important to flush!
    }


    ------------------

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("text/plain;charset=UTF-8");

        String errorMessage = failed.getMessage(); // e.g., "You provided Incorrect password"

        System.out.println("🔥 Sending error response from filter: " + errorMessage);

        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write(errorMessage);
        response.flushBuffer(); // CRUCIAL ✅ Critical: forces the buffer to be flushed!*/

