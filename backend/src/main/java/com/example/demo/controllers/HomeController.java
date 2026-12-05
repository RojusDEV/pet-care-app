package com.example.demo.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
                "service", "Pet Care API",
                "status", "OK",
                "time", LocalDateTime.now().toString()
        );
    }
}
