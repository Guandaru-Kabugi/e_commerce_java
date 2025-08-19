package com.ecommerce.order.controller;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MessageService {

    @Value("${app.message}")
    private String message;

    @RateLimiter(name = "rateLimiting", fallbackMethod = "getFallBackMessage")
    public String getMessage() {
        log.info("Inside getMessage");
        return message;
    }

    public String getFallBackMessage(Exception e) {
        log.info("Sorry Order!. Too many requests");
        return "Sorry Order!. Too many requests";
    }
}
