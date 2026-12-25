package com.quickbite.model;

import java.math.BigDecimal;

/** One cart line joined with its menu item, so we always show the menu's current name and price. */
public record CartItemView(
        Long menuItemId,
        Long restaurantId,
        String name,
        BigDecimal price,
        int quantity
) {
    public BigDecimal lineTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
