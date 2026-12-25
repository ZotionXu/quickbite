package com.quickbite.controller;

import com.quickbite.model.OrderDto;
import com.quickbite.security.QuickBiteUser;
import com.quickbite.service.OrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderDto> getOrders(@AuthenticationPrincipal QuickBiteUser user) {
        return orderService.getOrders(user.getCustomerId());
    }
}
