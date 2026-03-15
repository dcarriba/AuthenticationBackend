package com.project.softwarearchi.controller.admin;

import com.project.softwarearchi.dto.admin.AdminRegisterRequest;
import com.project.softwarearchi.dto.admin.AdminRegisterResponse;
import com.project.softwarearchi.dto.admin.DeleteUserRequest;
import com.project.softwarearchi.dto.admin.DeleteUserResponse;
import com.project.softwarearchi.dto.authentication.IdentityResponse;
import com.project.softwarearchi.dto.common.ErrorResponse;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.model.Group;
import com.project.softwarearchi.service.authentication.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/admin")
@SecurityRequirement(name = "bearerAuth")
public class AdminRestController {

    private static final Logger logger = LoggerFactory.getLogger(AdminRestController.class);
    @Autowired
    private AuthenticationService authenticationService;

    /**
     * Register a new user (admin only)
     * 
     * POST /admin/userregister
     * Header: "Authorization: Bearer TOKEN"
     * Body: {"username":"user1","email":"user@example.com","password":"user1pass","group":"USER"}
     * 
     * The created account is immediately verified (no email verification needed).
     *
     * @param authHeader Authorization header containing a Bearer token
     * @param request request payload containing username, email, password, and group
     * @return 201 when registration succeeds, or an error response otherwise
     */
    @PostMapping("/userregister")
        @Operation(summary = "Admin register user")
        @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered",
                content = @Content(schema = @Schema(implementation = AdminRegisterResponse.class), examples = @ExampleObject(value = "{" +
                    "\"message\":\"User registered successfully\"," +
                    "\"identity\":{\"uid\":\"4f98d7ed-9070-4a8a-aef2-9893873f8b8e\",\"username\":\"user2\",\"email\":\"user2@example.com\",\"verified\":true}," +
                    "\"group\":\"USER\"}"))),
            @ApiResponse(responseCode = "400", description = "Bad request",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Username already exists\"}"))),
            @ApiResponse(responseCode = "401", description = "Missing token",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Authorization token is required\"}"))),
            @ApiResponse(responseCode = "403", description = "Forbidden",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Admin privileges required\"}"))),
            @ApiResponse(responseCode = "500", description = "Server error",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Registration failed: ...\"}")))
        })
    public ResponseEntity<?> userRegister(
            @Parameter(hidden = true)
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody AdminRegisterRequest request) {
        try {
            // Vérification admin
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (!authenticationService.isAdminToken(token)) {
                    logger.warn("Admin register denied - insufficient privileges");
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("Admin privileges required"));
                }
            } else {
                logger.warn("Admin register denied - no token provided");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Authorization token is required"));
            }

            String username = request.username();
            String email = request.email();
            String password = request.password();
            String groupStr = request.group();

            Identity identity = authenticationService.adminRegister(username, email, password, groupStr);
            Group group = identity.getCredentialGroup();
            AdminRegisterResponse response = new AdminRegisterResponse(
                    "User registered successfully",
                    IdentityResponse.from(identity),
                    group
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Admin register rejected: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            logger.error("Admin register error: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Registration failed: " + e.getMessage()));
        }
    }

    /**
     * Delete a user (admin only)
     * 
     * DELETE /admin/userdelete
     * Header: "Authorization: Bearer TOKEN"
     * Body: {"username":"user1"}
     *
     * @param authHeader Authorization header containing a Bearer token
     * @param request request payload containing the username to delete
     * @return 200 when deletion succeeds, or an error response otherwise
     */
    @DeleteMapping("/userdelete")
        @Operation(summary = "Delete user")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User deleted",
                content = @Content(schema = @Schema(implementation = DeleteUserResponse.class), examples = @ExampleObject(value = "{\"message\":\"User deleted successfully\"}"))),
            @ApiResponse(responseCode = "400", description = "Bad request",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Username is required\"}"))),
            @ApiResponse(responseCode = "401", description = "Missing token",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Authorization token is required\"}"))),
            @ApiResponse(responseCode = "403", description = "Forbidden",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Admin privileges required\"}"))),
            @ApiResponse(responseCode = "404", description = "User not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"User not found\"}"))),
            @ApiResponse(responseCode = "500", description = "Server error",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Delete failed: ...\"}")))
        })
    public ResponseEntity<?> deleteUser(
            @Parameter(hidden = true)
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody DeleteUserRequest request) {
        try {
            // Vérifie que le token est admin
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (!authenticationService.isAdminToken(token)) {
                    logger.warn("Admin delete denied - insufficient privileges");
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("Admin privileges required"));
                }
            } else {
                logger.warn("Admin delete denied - no token provided");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Authorization token is required"));
            }

            String username = request.username();
            boolean deleted = authenticationService.deleteUser(username);
            if (deleted) {
                return ResponseEntity.ok(new DeleteUserResponse("User deleted successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("User not found"));
            }
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            logger.warn("Admin delete rejected: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            logger.error("Admin delete error: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Delete failed: " + e.getMessage()));
        }
    }
}
