package com.quickbite.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderDto(
        Long id,
        BigDecimal totalPrice,
        OffsetDateTime createdAt,
        List<OrderLineDto> items
) {
    public record OrderLineDto(Long menuItemId, String name, BigDecimal price, int quantity) {
        static OrderLineDto from(OrderItemEntity e) {
            return new OrderLineDto(e.menuItemId(), e.name(), e.price(), e.quantity());
        }
    }

    public static OrderDto from(OrderEntity order, List<OrderItemEntity> items) {
        return new OrderDto(order.id(), order.totalPrice(), order.createdAt(),
                items.stream().map(OrderLineDto::from).toList());
    }
}
