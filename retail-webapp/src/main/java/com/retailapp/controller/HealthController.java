package com.retailapp.controller;

import com.retailapp.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("service", "retail-webapp");
        health.put("version", "1.0.0");
        
        return ResponseEntity.ok(ApiResponse.success(health, "Service is healthy"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> apiInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("name", "Retail WebApp API");
        info.put("version", "1.0.0");
        info.put("description", "Online Retail Web Application API");
        info.put("endpoints", "/api/products, /api/customers, /api/orders, /api/cart");
        
        return ResponseEntity.ok(ApiResponse.success(info, "API information"));
    }
}
