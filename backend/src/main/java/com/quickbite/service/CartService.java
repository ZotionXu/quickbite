package com.quickbite.service;

import com.quickbite.model.CartDto;
import com.quickbite.model.CartEntity;
import com.quickbite.repository.CartItemRepository;
import com.quickbite.repository.CartRepository;
import com.quickbite.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MenuItemRepository menuItemRepository;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository,
                       MenuItemRepository menuItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public CartDto getCart(long customerId) {
        return CartDto.from(cartItemRepository.findLines(cartIdOf(customerId)));
    }

    @Transactional
    public CartDto addItem(long customerId, long menuItemId, int quantity) {
        if (!menuItemRepository.existsById(menuItemId)) {
            throw new ResourceNotFoundException("Menu item " + menuItemId + " not found");
        }
        long cartId = cartIdOf(customerId);
        cartItemRepository.addQuantity(cartId, menuItemId, quantity);
        return CartDto.from(cartItemRepository.findLines(cartId));
    }

    @Transactional
    public CartDto updateItem(long customerId, long menuItemId, int quantity) {
        long cartId = cartIdOf(customerId);
        int changed = quantity == 0
                ? cartItemRepository.deleteLine(cartId, menuItemId)
                : cartItemRepository.setQuantity(cartId, menuItemId, quantity);
        if (changed == 0) {
            throw new ResourceNotFoundException("Menu item " + menuItemId + " is not in the cart");
        }
        return CartDto.from(cartItemRepository.findLines(cartId));
    }

    @Transactional
    public CartDto clear(long customerId) {
        cartItemRepository.deleteAllInCart(cartIdOf(customerId));
        return CartDto.from(java.util.List.of());
    }

    private long cartIdOf(long customerId) {
        return cartRepository.findByCustomerId(customerId)
                .map(CartEntity::id)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
    }
}
