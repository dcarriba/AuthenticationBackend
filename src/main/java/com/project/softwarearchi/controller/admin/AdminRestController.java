package com.project.softwarearchi.controller.admin;


import com.project.softwarearchi.entity.authentication.Credential;
import com.project.softwarearchi.entity.authentication.Identity;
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
//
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


