package com.project.softwarearchi.controller;


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/identities")
public class LoginRestController {
    private static Map<String,Integer> identityRepo = new HashMap<>();
    

}
