package com.ltp.Ecommerce_Books_Store.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.ltp.Ecommerce_Books_Store.entity.User;
import com.ltp.Ecommerce_Books_Store.service.UserService;

import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Controller
public class UserController {

    private final UserService userService;

    @Value("${app.api.base-url}")
    private String baseUrl;

    public UserController(UserService userService, @Value("${app.api.base-url}") String baseUrl) {
        this.userService = userService;
        this.baseUrl = baseUrl;
    }

    @GetMapping("/")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model) {
        if (userService.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "User already exists");
            return "register";
        }

        userService.saveUser(user); // Must encode password inside service!
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("login", new User());
        return "login";
    }

    @PostMapping("/auth-login")
    public String loginUser(@ModelAttribute("login") User user, HttpSession session, Model model) {
        System.out.println("Login request received -> Username: " + user.getUsername());

        try {
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.setErrorHandler(new DefaultResponseErrorHandler() {
                @Override
                public boolean hasError(ClientHttpResponse response) throws IOException {
                    return false;
                }
            });

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> loginRequest = new HashMap<>();
            loginRequest.put("username", user.getUsername());
            loginRequest.put("password", user.getPassword());

            HttpEntity<Map<String, String>> request = new HttpEntity<>(loginRequest, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    baseUrl + "/authenticate", request, String.class
            );

            String body = response.getBody();
            System.out.println("💥 Login response body: " + body);

            // ✅ Login failed — handled early
            if (body != null && body.contains("\"success\":false")) {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    Map<String, Object> parsed = mapper.readValue(body, Map.class);
                    String errorMsg = (String) parsed.getOrDefault("error", "Login failed");
                    model.addAttribute("error", errorMsg);
                } catch (Exception ex) {
                    model.addAttribute("error", "Login failed.");
                }
                model.addAttribute("login", new User());
                return "login"; // ✅ EARLY RETURN
            }

            // ✅ Login passed — get token
            String token = response.getHeaders().getFirst("Authorization");

            if ((token == null || token.isBlank()) && body != null) {
                ObjectMapper mapper = new ObjectMapper();
                Map<String, Object> parsed = mapper.readValue(body, Map.class);
                token = (String) parsed.getOrDefault("token", null);
            }

            if (token == null || token.isBlank()) {
                model.addAttribute("error", "Authentication failed. No token received.");
                model.addAttribute("login", new User());
                return "login";
            }

            // ✅ Save JWT + username to session
            session.setAttribute("JWT_TOKEN", token);
            session.setAttribute("USERNAME", user.getUsername());

            return "redirect:/bookstore";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Unexpected error during login.");
            model.addAttribute("login", new User());
            return "login";
        }
    }

    @GetMapping("/bookstore")
    public String bookstore(HttpSession session, Model model) {
        String token = (String) session.getAttribute("JWT_TOKEN");
        String username = (String) session.getAttribute("USERNAME");

        if (token == null || username == null) {
            return "redirect:/login";
        }

        model.addAttribute("username", username);
        return "book-store";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
