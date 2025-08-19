package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductRequest ;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.service.ProductService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;
//    private static Logger  logger = LoggerFactory.getLogger(ProductController.class);

    //create a product
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductRequest productRequest) {
        return new ResponseEntity<ProductResponse>(productService.createProduct(productRequest), HttpStatus.CREATED);
    }
    //get all product
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProducts() {
        log.info("ProductController returned all products");
        return ResponseEntity.ok(productService.getProducts());
    }
    //get a single product
    @GetMapping("/{id}")
    public ResponseEntity<?> getOneProduct(@PathVariable Long id) {
        return productService.getOneProducts(id)
                .map(ResponseEntity::ok)  // ✅ Use lambda
                .orElseGet(() -> {
                    log.error("Product not found with id {}", id);
                    return ResponseEntity.notFound().build();
                });
    }


    //update a product
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, @RequestBody ProductRequest productRequest) {
        return new ResponseEntity<ProductResponse>(productService.updateProduct(id, productRequest), HttpStatus.OK);
    }
    //delete a single product
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        productService.deleteOneProduct(id);
        return ResponseEntity.ok("product with id: " + id + " deleted");
    }
    //search products
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchProducts(@RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }
}
