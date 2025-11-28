package com.fincascafe.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class TestController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/hash/{password}")
    public Map<String, String> hashPassword(@PathVariable String password) {
        Map<String, String> response = new HashMap<>();
        String hash = passwordEncoder.encode(password);
        response.put("password", password);
        response.put("hash", hash);
        return response;
    }
}
