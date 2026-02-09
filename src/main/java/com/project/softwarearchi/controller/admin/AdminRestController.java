package com.project.softwarearchi.controller.admin;

import com.project.softwarearchi.entity.Identity;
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
     * Register a new user
     * POST /admin/userregister
     * Body: { "username": "username", "password": "password" }
     */
    @PostMapping("/userregister")
    public ResponseEntity<?> userRegister(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");

            if (username == null || password == null) {
                return ResponseEntity.badRequest().body("Username and password are required");
            }

            Identity identity = authenticationService.register(username, password);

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

    // TODO: user deletion
    //  needs same admin verification as userRegister needs
    /**
     * Delete an existing user
     * DELETE /admin/userdelete
     * Body: { "username": "username"}
     */
//    @DeleteMapping("userdelete")
//    public ResponseEntity<?> userDelete(@RequestBody Map<String, String> request){
//        try {
//            String username = request.get("username");
//
//            if (username == null ) {
//                return ResponseEntity.badRequest().body("Username is required");
//            }
//
//            //Identity identity = authenticationService.register(username, password);
//            //Identity identity = authenticationService.delete(username, password);
//
//            //Map<String, Object> response = new HashMap<>();
//            //response.put("message", "User registered successfully");
//            //response.put("identity", identity);
//
//            return ResponseEntity.status(HttpStatus.CREATED).body(response);
//        } catch (IllegalArgumentException e) {
//            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Registration failed: " + e.getMessage());
//        }
//    }
//

}
