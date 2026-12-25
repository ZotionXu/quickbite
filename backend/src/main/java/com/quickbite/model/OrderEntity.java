package com.quickbite.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Table("orders")
public record OrderEntity(
        @Id Long id,
        Long customerId,
        BigDecimal totalPrice,
        OffsetDateTime createdAt
) {
}
