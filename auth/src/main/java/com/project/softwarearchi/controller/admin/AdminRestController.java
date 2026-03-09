package com.project.softwarearchi.controller.admin;

import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.model.Group;
import com.project.softwarearchi.service.authentication.AuthenticationService;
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

    // TODO: verify if the user doing this request is actually an admin.
    //  The admin will have to login using username = admin and password = admin to receive its token
    //  verify if the token provided in the post request is a token of an admin identity
    // TODO: a default admin identity needs to exist where:
    //  username = admin, authority_password = admin, credential_group = Group.ADMIN
    /**
     * Register a new user (admin only)
     * POST /admin/userregister
     * Header: "Authorization: Bearer TOKEN"
     * Body: {"username":"user1","email":"user@example.com","password":"user1pass","group":"USER"}
     * The created account is immediately verified (no email verification needed).
     */
    @PostMapping("/userregister")
    public ResponseEntity<?> userRegister(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, String> request) {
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

            String username = request.get("username");
            String email = request.get("email");
            String password = request.get("password");
            String groupStr = request.get("group");

            if (username == null || password == null || email == null || groupStr == null) {
                return ResponseEntity.badRequest().body("Username, email, password and group are required");
            }

            Group group;
            try {
                group = Group.valueOf(groupStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Invalid group: " + groupStr + ". Valid values: USER, ADMIN");
            }

            Identity identity = authenticationService.registerWithGroupVerified(email, username, password, group);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "User registered successfully");
            response.put("identity", identity);
            response.put("group", group);
            response.put("verified", identity.isVerified());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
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
    public ResponseEntity<?> deleteUser(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, String> request) {
        // Vérifie que le token est admin
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (!authenticationService.isAdminToken(token)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Admin privileges required");
            }
        }
        String username = request.get("username");
        if (username == null) {
            return ResponseEntity.badRequest().body("Username is required");
        }
        boolean deleted = authenticationService.deleteUser(username);
        if (deleted) {
            return ResponseEntity.ok("User deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
    }

}
