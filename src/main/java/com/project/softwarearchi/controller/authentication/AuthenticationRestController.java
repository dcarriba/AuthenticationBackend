package com.project.softwarearchi.controller.authentication;

import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.entity.Token;
import com.project.softwarearchi.service.authentication.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthenticationRestController {
    
    @Autowired
    private AuthenticationService authenticationService;

    /**
     * Login - authenticate user and get token
     * POST /auth/login
     * Body: { "username": "username", "password": "password" }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        
        if (username == null || password == null) {
            return ResponseEntity.badRequest().body("Username and password are required");
        }
        Optional<Token> token = authenticationService.authenticate(username, password);
        
        if (token.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Authentication successful");
            response.put("token", token.get().getTokenValue());
            response.put("expiresAt", token.get().getExpiresAt());
            
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }
    }

    /**
     * Validate token
     * GET /auth/validate?token=xyz
     */
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestParam String token) {
        boolean isValid = authenticationService.validateToken(token);
        
        Map<String, Object> response = new HashMap<>();
        response.put("valid", isValid);
        
        if (isValid) {
            Optional<Identity> identity = authenticationService.getIdentityFromToken(token);
            identity.ifPresent(id -> response.put("identity", id));
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Logout
     * POST /auth/logout
     * Body: { "token": "xyz" }
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        
        if (token == null) {
            return ResponseEntity.badRequest().body("Token is required");
        }

        authenticationService.logout(token);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out successfully");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get identity by credential
     * GET /auth/identity/{credentialStr}
     */
    @GetMapping("/identity/{username}")
    public ResponseEntity<?> getIdentity(@PathVariable String username,
                                         @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Optional<Identity> identity = Optional.empty();

        // Simple token validation from Authorization header
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (!authenticationService.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
            }
            identity = authenticationService.getIdentityFromToken(token);
        }

        if (identity.isPresent()) {
            if (Objects.equals(username, identity.get().getUsername())) {
                return ResponseEntity.ok(identity.get());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Verify email address
     * GET /auth/verify?tokenId=xxx&t=yyy
     */
    @GetMapping("/verify")
    public ResponseEntity<?> verifyEmail(@RequestParam String tokenId, @RequestParam String t) {
        boolean verified = authenticationService.verifyEmail(tokenId, t);
        
        if (verified) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Email verified successfully! You can now log in.");
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body("Invalid or expired verification link");
        }
    }
}
