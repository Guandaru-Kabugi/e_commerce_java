package org.ecommerce.notification.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDTO {
    private long id;
    private long productId;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subTotal;
}
