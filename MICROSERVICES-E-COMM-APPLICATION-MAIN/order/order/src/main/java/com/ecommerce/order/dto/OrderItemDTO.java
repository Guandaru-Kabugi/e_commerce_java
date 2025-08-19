package com.ecommerce.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class OrderItemDTO {
    private long id;
    private long productId;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subTotal;
}
