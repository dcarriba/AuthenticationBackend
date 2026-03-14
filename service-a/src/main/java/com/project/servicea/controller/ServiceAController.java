package com.project.servicea.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServiceAController {

    @GetMapping("/")
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("hello A");
    }
}
