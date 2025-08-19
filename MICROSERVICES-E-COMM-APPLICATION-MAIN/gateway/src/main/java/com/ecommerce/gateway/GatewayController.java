package com.ecommerce.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@RestController
public class GatewayController {

    @GetMapping("/fallback/products")
    public ResponseEntity<List<String>> fallBackProductController(){
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList("Service Unavailable"));
    }
    @GetMapping("/fallback/orders")
    public ResponseEntity<List<String>> fallBackOrderController(){
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList("Service Unavailable"));
    }
    @GetMapping("/fallback/users")
    public ResponseEntity<List<String>> fallBackUserController(){
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList("Service Unavailable"));
    }

    // ✅ Add these to handle POST requests as fallbacks
    @PostMapping("/fallback/products")
    public ResponseEntity<List<String>> fallBackProductPost() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList("Product Service Unavailable"));
    }

    @PostMapping("/fallback/orders")
    public ResponseEntity<List<String>> fallBackOrderPost() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList("Order Service Unavailable"));
    }

    @PostMapping("/fallback/users")
    public ResponseEntity<List<String>> fallBackUserPost() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList("User Service Unavailable"));
    }
}
