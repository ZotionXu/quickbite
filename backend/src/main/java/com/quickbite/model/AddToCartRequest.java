package com.quickbite.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddToCartRequest(
        @NotNull Long menuItemId,
        @Min(1) @Max(99) Integer quantity
) {
    public int quantityOrOne() {
        return quantity == null ? 1 : quantity;
    }
}
