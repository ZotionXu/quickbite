package com.quickbite.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("cart_items")
public record CartItemEntity(
        @Id Long id,
        Long cartId,
        Long menuItemId,
        int quantity
) {
}
