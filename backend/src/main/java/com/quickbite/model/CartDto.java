package com.quickbite.model;

import java.math.BigDecimal;
import java.util.List;

public record CartDto(
        List<CartLineDto> items,
        BigDecimal totalPrice
) {
    public record CartLineDto(Long menuItemId, Long restaurantId, String name, BigDecimal price,
                              int quantity, BigDecimal lineTotal) {
    }

    /** The total is always computed from the lines, never stored, so it can't drift out of sync. */
    public static CartDto from(List<CartItemView> lines) {
        List<CartLineDto> items = lines.stream()
                .map(l -> new CartLineDto(l.menuItemId(), l.restaurantId(), l.name(), l.price(), l.quantity(), l.lineTotal()))
                .toList();
        BigDecimal total = lines.stream().map(CartItemView::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartDto(items, total);
    }
}
