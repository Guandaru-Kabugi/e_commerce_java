package com.ecommerce.order.httpinterface;

import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.dto.UserResponse;
import jakarta.ws.rs.OPTIONS;
import jakarta.ws.rs.Path;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface HttpInterfaceClient {

    @GetExchange("/api/products/{id}")
    ProductResponse getProduct(@PathVariable Long id);


}
