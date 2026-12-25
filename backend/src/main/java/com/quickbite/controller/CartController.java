package com.quickbite.controller;

import com.quickbite.model.AddToCartRequest;
import com.quickbite.model.CartDto;
import com.quickbite.model.OrderDto;
import com.quickbite.model.UpdateCartItemRequest;
import com.quickbite.security.QuickBiteUser;
import com.quickbite.service.CartService;
import com.quickbite.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Every endpoint works on the logged-in customer's own cart; the customer id comes from the session, never from the request. */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final OrderService orderService;

    public CartController(CartService cartService, OrderService orderService) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping
    public CartDto getCart(@AuthenticationPrincipal QuickBiteUser user) {
        return cartService.getCart(user.getCustomerId());
    }

    @PostMapping("/items")
    public CartDto addItem(@AuthenticationPrincipal QuickBiteUser user, @Valid @RequestBody AddToCartRequest request) {
        return cartService.addItem(user.getCustomerId(), request.menuItemId(), request.quantityOrOne());
    }

    @PatchMapping("/items/{menuItemId}")
    public CartDto updateItem(@AuthenticationPrincipal QuickBiteUser user, @PathVariable long menuItemId,
                              @Valid @RequestBody UpdateCartItemRequest request) {
        return cartService.updateItem(user.getCustomerId(), menuItemId, request.quantity());
    }

    @DeleteMapping
    public CartDto clear(@AuthenticationPrincipal QuickBiteUser user) {
        return cartService.clear(user.getCustomerId());
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto checkout(@AuthenticationPrincipal QuickBiteUser user) {
        return orderService.checkout(user.getCustomerId());
    }
}
