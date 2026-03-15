package com.project.softwarearchi.controller.authentication;

import com.project.softwarearchi.dto.common.ErrorResponse;
import com.project.softwarearchi.dto.common.MessageResponse;
import com.project.softwarearchi.dto.authentication.IdentityResponse;
import com.project.softwarearchi.dto.authentication.LoginRequest;
import com.project.softwarearchi.dto.authentication.LoginResponse;
import com.project.softwarearchi.dto.authentication.LogoutRequest;
import com.project.softwarearchi.dto.authentication.RegisterRequest;
import com.project.softwarearchi.dto.authentication.RegisterResponse;
import com.project.softwarearchi.dto.authentication.TokenValidationResponse;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.entity.Token;
import com.project.softwarearchi.model.Group;
import com.project.softwarearchi.service.authentication.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthenticationRestController {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationRestController.class);
    @Autowired
    private AuthenticationService authenticationService;

    /**
     * Login - authenticate user and get token
     *
     * POST /auth/login
     * Body: { "username": "username", "password": "password" }
     *
     * @param request request payload containing username and password
     * @return 200 with token when authentication succeeds, or an error response otherwise
     */
    @PostMapping("/login")
        @Operation(summary = "Login")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentication successful",
                content = @Content(schema = @Schema(implementation = LoginResponse.class), examples = @ExampleObject(value = "{" +
                    "\"message\":\"Authentication successful\"," +
                    "\"token\":\"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyMSJ9.signature\"," +
                    "\"expiresAt\":\"2026-03-15T14:30:00\"}"))),
            @ApiResponse(responseCode = "400", description = "Missing fields",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Username and password are required\"}"))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Invalid username or password\"}"))),
            @ApiResponse(responseCode = "403", description = "Forbidden",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Forbidden\"}")))
        })
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String username = request.username();
        String password = request.password();
        
        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Username and password are required"));
        }

        Optional<Token> token;
        try {
            token = authenticationService.authenticate(username, password);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(e.getMessage()));
        }

        if (token.isPresent()) {
            LoginResponse response = new LoginResponse(
                    "Authentication successful",
                    token.get().getTokenValue(),
                    token.get().getExpiresAt()
            );
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Invalid username or password"));
        }
    }

    /**
     * Register a new user
     *
     * POST /auth/register
     * Body: {"username":"user1","email":"user@example.com","password":"user1pass"}
     * 
     * The created account is automatically assigned the USER group.
     *
     * @param request request payload containing username, email, and password
     * @return 201 when registration succeeds, or an error response otherwise
     */
    @PostMapping("/register")
        @Operation(summary = "Register")
        @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered",
                content = @Content(schema = @Schema(implementation = RegisterResponse.class), examples = @ExampleObject(value = "{" +
                    "\"message\":\"User registered. Verification email sent to user1@example.com\"," +
                    "\"identity\":{\"uid\":\"4f98d7ed-9070-4a8a-aef2-9893873f8b8e\",\"username\":\"user1\",\"email\":\"user1@example.com\",\"verified\":false}," +
                    "\"group\":\"USER\"}"))),
            @ApiResponse(responseCode = "400", description = "Bad request",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Bad request\"}"))),
            @ApiResponse(responseCode = "500", description = "Server error",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Registration failed: ...\"}")))
        })
    public ResponseEntity<?> userRegister(
            @RequestBody RegisterRequest request) {
        try {
            String username = request.username();
            String email = request.email();
            String password = request.password();

            Identity identity = authenticationService.selfRegister(username, email, password);

            RegisterResponse response = new RegisterResponse(
                    "User registered. Verification email sent to " + email,
                    IdentityResponse.from(identity),
                    Group.USER
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            logger.warn("Registration rejected: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            logger.error("Registration error: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Registration failed: " + e.getMessage()));
        }
    }

    /**
     * Validate token
     *
     * GET /auth/validate?token=xyz
     *
     * @param token access token to validate
     * @return 200 with validation details when token is valid, or 401 when invalid
     */
    @GetMapping("/validate")
        @Operation(summary = "Validate token")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token valid",
                content = @Content(schema = @Schema(implementation = TokenValidationResponse.class), examples = @ExampleObject(value = "{" +
                    "\"valid\":true," +
                    "\"identity\":{\"uid\":\"4f98d7ed-9070-4a8a-aef2-9893873f8b8e\",\"username\":\"user1\",\"email\":\"user1@example.com\",\"verified\":true}}"))),
            @ApiResponse(responseCode = "401", description = "Token invalid",
                content = @Content(schema = @Schema(implementation = TokenValidationResponse.class), examples = @ExampleObject(value = "{\"valid\":false,\"identity\":null}")))
        })
    public ResponseEntity<?> validateToken(@RequestParam String token) {
        boolean isValid = authenticationService.validateToken(token);

        if (!isValid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new TokenValidationResponse(false, null));
        }

        Optional<Identity> identity = authenticationService.getIdentityFromToken(token);
        return ResponseEntity.ok(new TokenValidationResponse(true, identity.map(IdentityResponse::from).orElse(null)));
    }

    /**
     * Logout
     *
     * POST /auth/logout
     * Body: { "token": "xyz" }
     *
     * @param request request payload containing the token to invalidate
     * @return 200 when logout succeeds, or an error response otherwise
     */
    @PostMapping("/logout")
        @Operation(summary = "Logout")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logout successful",
                content = @Content(schema = @Schema(implementation = MessageResponse.class), examples = @ExampleObject(value = "{\"message\":\"Logged out successfully\"}"))),
            @ApiResponse(responseCode = "400", description = "Bad request",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Token is required\"}")))
        })
    public ResponseEntity<?> logout(@RequestBody LogoutRequest request) {
        String token = request.token();
        
        if (token == null) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Token is required"));
        }

        authenticationService.logout(token);
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }

    /**
     * Get identity by credential
     *
     * GET /auth/identity/{credentialStr}
     * Header: "Authorization: Bearer TOKEN" (optional)
     *
     * @param username username path variable to resolve
     * @param authHeader optional Authorization header with Bearer token
     * @return 200 with identity when authorized, or an error response otherwise
     */
    @GetMapping("/identity/{username}")
        @Operation(summary = "Get identity")
        @SecurityRequirement(name = "bearerAuth")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Identity returned",
                content = @Content(schema = @Schema(implementation = IdentityResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Invalid or expired token\"}"))),
            @ApiResponse(responseCode = "404", description = "Not found",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Identity not found\"}")))
        })
    public ResponseEntity<?> getIdentity(@PathVariable String username,
                                         @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Optional<Identity> identity = Optional.empty();

        // Simple token validation from Authorization header
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (!authenticationService.validateToken(token)) {
                logger.warn("Unauthorized access to identity/{} - invalid token", username);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Invalid or expired token"));
            }
            identity = authenticationService.getIdentityFromToken(token);
        }else {
            logger.warn(" no token provided");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Authorization token is required"));
        }

        if (identity.isPresent()) {
            if (Objects.equals(username, identity.get().getUsername())) {
                return ResponseEntity.ok(IdentityResponse.from(identity.get()));
            } else {
                logger.warn("Unauthorized access to identity/{} - token belongs to different user", username);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Invalid or expired token"));
            }
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("Identity not found"));
        }
    }

    /**
     * Verify email address
     *
     * GET /auth/verify?tokenId=xxx&t=yyy
     *
     * @param tokenId
     * @param t
     * @return 200 when verification succeeds, or 400 if link is invalid or expired
     */
    @GetMapping("/verify")
        @Operation(summary = "Verify email")
        @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Email verified",
                content = @Content(schema = @Schema(implementation = MessageResponse.class), examples = @ExampleObject(value = "{\"message\":\"Email verified successfully! You can now log in.\"}"))),
            @ApiResponse(responseCode = "400", description = "Invalid verification link",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"message\":\"Invalid or expired verification link\"}")))
        })
    public ResponseEntity<?> verifyEmail(@RequestParam String tokenId, @RequestParam String t) {
        boolean verified = authenticationService.verifyEmail(tokenId, t);
        
        if (verified) {
            return ResponseEntity.ok(new MessageResponse("Email verified successfully! You can now log in."));
        } else {
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid or expired verification link"));
        }
    }
}
