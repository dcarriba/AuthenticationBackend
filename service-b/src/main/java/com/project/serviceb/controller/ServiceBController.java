package com.project.serviceb.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServiceBController {

    @GetMapping("/")
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("hello B");
    }
}
