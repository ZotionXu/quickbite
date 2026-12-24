package com.quickbite.model;

import java.math.BigDecimal;

public record MenuItemDto(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String imageUrl
) {
    public static MenuItemDto from(MenuItemEntity entity) {
        return new MenuItemDto(entity.id(), entity.name(), entity.description(), entity.price(), entity.imageUrl());
    }
}
