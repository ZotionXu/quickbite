package com.quickbite.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

/** Name and price are copied from the menu at checkout time. */
@Table("order_items")
public record OrderItemEntity(
        @Id Long id,
        Long orderId,
        Long menuItemId,
        String name,
        BigDecimal price,
        int quantity
) {
}
