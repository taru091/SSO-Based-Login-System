package com.bhel.project.controller;

import com.bhel.project.model.User;
import com.bhel.project.security.JwtUtil;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simulates the legacy login endpoint and mints a JWT for the new SSO flow.
 */
@RestController
@RequestMapping("/old")
public class OldController {

    private final JwtUtil jwtUtil;

    public OldController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * Validates the demo credentials and returns either JSON metadata or an HTTP redirect target.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody User request,
                                   @RequestParam(name = "redirect", defaultValue = "false") boolean redirect) {
        User validUser = getValidUser(request.getUsername(), request.getPassword());
        if (validUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password"));
        }

        String token = jwtUtil.generateToken(validUser.getUsername(), validUser.getRole(), validUser.getEmail());
        String redirectUrl = "/new/dashboard?token=" + token;

        if (redirect) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, redirectUrl)
                    .build();
        }

        return ResponseEntity.ok(Map.of(
                "message", "Login successful",
                "token", token,
                "redirectUrl", redirectUrl,
                "role", validUser.getRole(),
                "email", validUser.getEmail()
        ));
    }

    /**
     * Keeps the demo self-contained by resolving a fixed set of in-memory users.
     */
    private User getValidUser(String username, String password) {
        if ("admin".equals(username) && "1234".equals(password)) {
            return new User(username, password, "ADMIN", "admin@bhel.co.in");
        }

        if ("user".equals(username) && "1234".equals(password)) {
            return new User(username, password, "USER", "user@bhel.co.in");
        }

        return null;
    }
}
