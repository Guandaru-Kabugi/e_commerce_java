package com.ecommerce.order.service;

import com.ecommerce.order.dto.CartAddStatus;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.dto.UserResponse;
import com.ecommerce.order.httpinterface.HttpInterfaceClient;
import com.ecommerce.order.httpinterface.UserInterfaceClient;
import com.ecommerce.order.model.CartItem;
import com.ecommerce.order.repository.CartItemRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final HttpInterfaceClient  httpInterfaceClient;
    private final UserInterfaceClient  userInterfaceClient;
    int attempts = 0;


    //@CircuitBreaker(name = "productService", fallbackMethod = "cartFallBackMethod")
    @Retry(name = "retryBreaker", fallbackMethod = "cartFallBackMethod")
    public CartAddStatus addToCart(Long userId, CartItemRequest request) {

        System.out.println("retry number: " + ++attempts);
//        //check if product exists
        Optional<ProductResponse> product = Optional.ofNullable(httpInterfaceClient.getProduct(request.getProductId()));
       if(product.isEmpty()){
           return CartAddStatus.PRODUCT_NOT_FOUND;
       }
       if(product.get().getStockQuantity() < request.getQuantity()){
           return CartAddStatus.OUT_OF_STOCK;
       }
//       //user
        Optional<UserResponse> user = Optional.ofNullable(userInterfaceClient.getUser(userId));
       if(user.isEmpty()){
           return CartAddStatus.USER_NOT_FOUND;
       }

       //cart logic
        CartItem existingCartItem = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());
        if(existingCartItem != null){
            //update
            existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
            existingCartItem.setPrice(BigDecimal.valueOf(1000.00));
            cartItemRepository.save(existingCartItem);
        }else{
            //create
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            cartItem.setPrice(BigDecimal.valueOf(1000.00));
            cartItemRepository.save(cartItem);
        }

        return CartAddStatus.SUCCESS;

    }
//    public CartAddStatus cartFallBackMethod(Long userId, CartItemRequest request, Exception e){
//
//        e.printStackTrace();
//        return CartAddStatus.SERVICE_UNAVAILABLE;
//
//    }

    public CartAddStatus cartFallBackMethod(Long userId, CartItemRequest request, Throwable e) {
        e.printStackTrace();
        return CartAddStatus.SERVICE_UNAVAILABLE;
    }


    public boolean deleteItemFromCart(Long userId, Long productId) {
        //check if product exists
        CartItem item = cartItemRepository.findByUserIdAndProductId(userId,productId);
        if(item != null){
            cartItemRepository.delete(item);
            return true;
        }
        return false;
    }

    public List<CartItem> getAllCartItems(Long userId) {
        return cartItemRepository.findByUserId(userId);
    }

    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
