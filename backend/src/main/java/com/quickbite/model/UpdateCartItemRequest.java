package com.quickbite.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Quantity 0 removes the line. */
public record UpdateCartItemRequest(
        @NotNull @Min(0) @Max(99) Integer quantity
) {
}
