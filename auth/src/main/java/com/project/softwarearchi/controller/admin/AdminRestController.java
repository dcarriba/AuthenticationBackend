package com.project.softwarearchi.controller.admin;

import com.project.softwarearchi.dto.admin.AdminRegisterRequest;
import com.project.softwarearchi.dto.admin.DeleteUserRequest;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.model.Group;
import com.project.softwarearchi.service.authentication.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminRestController {

    @Autowired
    private AuthenticationService authenticationService;


    /**
     * Register a new user (admin only)
     * POST /admin/userregister
     * Header: "Authorization: Bearer TOKEN"
     * Body: {"username":"user1","email":"user@example.com","password":"user1pass","group":"USER"}
     * The created account is immediately verified (no email verification needed).
     */
    @PostMapping("/userregister")
    @Operation(summary = "Admin registers a user", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> userRegister(
            @Parameter(hidden = true)
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody AdminRegisterRequest request) {
        try {
            // Vérification admin
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (!authenticationService.isAdminToken(token)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Admin privileges required");
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authorization token is required");
            }

            String username = request.username();
            String email = request.email();
            String password = request.password();
            String groupStr = request.group();

            Identity identity = authenticationService.adminRegister(username, email, password, groupStr);
            Group group = identity.getCredentialGroup();

            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("identity", identity);
            response.put("group", group);
            response.put("verified", identity.isVerified());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Registration failed: " + e.getMessage());
        }
    }

  /**
   * 
   * Delete a user 
   * DELETE /admin/userdelete
   * HEADER : "Authorization: TOKEN"
   * BODY : {"username":"USER"}
   * 
   * @param authHeader
   * @param request
   * @return
   */
    @DeleteMapping("/userdelete")
    @Operation(summary = "Admin deletes a user", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> deleteUser(
            @Parameter(hidden = true)
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody DeleteUserRequest request) {
        try {
            // Vérifie que le token est admin
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (!authenticationService.isAdminToken(token)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Admin privileges required");
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authorization token is required");
            }

            String username = request.username();
            boolean deleted = authenticationService.deleteUser(username);
            if (deleted) {
                return ResponseEntity.ok("User deleted successfully");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Delete failed: " + e.getMessage());
        }
    }

}
