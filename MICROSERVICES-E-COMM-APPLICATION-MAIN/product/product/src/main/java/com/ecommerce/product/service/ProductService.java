package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository  productRepository;

    //create
    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = new Product();
        updateProductFromRequest(product,productRequest);
        Product savedProduct = productRepository.save(product);
        return updateResponseFromProduct(savedProduct);

    }

    private ProductResponse updateResponseFromProduct(Product savedProduct) {
        ProductResponse response = new ProductResponse();
        response.setId(savedProduct.getId());
        response.setName(savedProduct.getName());
        response.setDescription(savedProduct.getDescription());
        response.setPrice(savedProduct.getPrice());
        response.setCategory(savedProduct.getCategory());
        response.setStockQuantity(savedProduct.getStockQuantity());
        response.setImageUrl(savedProduct.getImageUrl());
        response.setIsActive(savedProduct.getIsActive());
        return response;


    }

    private void updateProductFromRequest(Product product, ProductRequest productRequest) {
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setCategory(productRequest.getCategory());
        product.setStockQuantity(productRequest.getStockQuantity());
        product.setImageUrl(productRequest.getImageUrl());
    }

    //update

    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {
        return productRepository.findById(id)
                .map(existingProduct ->
                {updateProductFromRequest(existingProduct,productRequest);
                    Product savedProduct = productRepository.save(existingProduct);
                    return updateResponseFromProduct(savedProduct);
                }).orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));
    }

    public List<ProductResponse> getProducts() {
        return productRepository.findByIsActiveTrue().stream()
                .map(this::updateResponseFromProduct)
                .collect(Collectors.toList());
    }

//    public ProductResponse getOneProducts(Long id) {
//        return productRepository.findByIdAndIsActiveTrue(id)
//                .map(this::updateResponseFromProduct)
//                .orElseThrow(() -> new EntityNotFoundException("Product not found with id " + id));
//    }
    public Optional<ProductResponse> getOneProducts(Long id) {
        return productRepository.findByIdAndIsActiveTrue(id)
                .map(this::updateResponseFromProduct);
    }
    public void deleteOneProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Product not found with id " + id));
        product.setIsActive(false);
        productRepository.save(product);
    }

    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.searchProducts(keyword).stream()
                .map(this::updateResponseFromProduct)
                .collect(Collectors.toList());
    }

//    public void deleteOneProduct(Long id) {
//        if (productRepository.findById(id).isPresent()) {
//            productRepository.deleteById(id);
//        }else {
//            throw new EntityNotFoundException("Product not found with id " + id);
//        }
//    }

}
