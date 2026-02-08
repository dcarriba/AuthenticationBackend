package com.project.softwarearchi.controller.authentication;

import com.project.softwarearchi.entity.authentication.Credential;
import com.project.softwarearchi.entity.authentication.Identity;
import com.project.softwarearchi.entity.authentication.Token;
import com.project.softwarearchi.service.authentication.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthenticationRestController {
    
    @Autowired
    private AuthenticationService authenticationService;

    /**
     * Register a new user
     * POST /auth/register
     * Body: { "credential": "username", "password": "password" }
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        try {
            String credentialStr = request.get("credential");
            String password = request.get("password");
            
            if (credentialStr == null || password == null) {
                return ResponseEntity.badRequest().body("Credential and password are required");
            }

            Credential credential = new Credential(credentialStr);
            Identity identity = authenticationService.register(credential, password);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("identity", identity);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Registration failed: " + e.getMessage());
        }
    }

    /**
     * Login - authenticate user and get token
     * POST /auth/login
     * Body: { "credential": "username", "password": "password" }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String credentialStr = request.get("credential");
        String password = request.get("password");
        
        if (credentialStr == null || password == null) {
            return ResponseEntity.badRequest().body("Credential and password are required");
        }

        Credential credential = new Credential(credentialStr);
        Optional<Token> token = authenticationService.authenticate(credential, password);
        
        if (token.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Authentication successful");
            response.put("token", token.get().getTokenValue());
            response.put("expiresAt", token.get().getExpiresAt());
            
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid credential or password");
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
    @GetMapping("/identity/{credentialStr}")
    public ResponseEntity<?> getIdentity(@PathVariable String credentialStr, 
                                         @RequestHeader(value = "Authorization", required = false) String authHeader) {
        // Simple token validation from Authorization header
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (!authenticationService.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
            }
        }

        Credential credential = new Credential(credentialStr);
        Optional<Identity> identity = authenticationService.getIdentity(credential);
        
        if (identity.isPresent()) {
            return ResponseEntity.ok(identity.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
