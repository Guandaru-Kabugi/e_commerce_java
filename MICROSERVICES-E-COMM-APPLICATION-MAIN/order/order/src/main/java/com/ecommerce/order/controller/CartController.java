package com.ecommerce.order.controller;

import com.ecommerce.order.dto.CartAddStatus;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.model.CartItem;
import com.ecommerce.order.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    //add cart
    @PostMapping
    public ResponseEntity<String> addToCart(
            @RequestHeader("X-User-ID") Long userId,
            @RequestBody CartItemRequest request
    ){
        CartAddStatus status = cartService.addToCart(userId, request);
        return switch (status) {
            case SUCCESS -> new ResponseEntity<>("Cart created successfully", HttpStatus.CREATED);
            case PRODUCT_NOT_FOUND -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
            case OUT_OF_STOCK -> ResponseEntity.badRequest().body("Product out of stock");
            case USER_NOT_FOUND -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            case SERVICE_UNAVAILABLE -> ResponseEntity.badRequest().body("Service unavailable");
        };
    }

    //delete item from cart
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromCart(
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable Long productId
    ){
        boolean deleted = cartService.deleteItemFromCart(userId,productId);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();

    }

    //get the cart
    @GetMapping
    public ResponseEntity<List<CartItem>> getCart(
            @RequestHeader("X-User-ID") Long userId
    ){
        return ResponseEntity.ok(cartService.getAllCartItems(userId));
    }
}
