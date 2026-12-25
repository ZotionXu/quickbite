package com.quickbite.service;

import com.quickbite.model.CartDto;
import com.quickbite.model.CartEntity;
import com.quickbite.model.CartItemView;
import com.quickbite.model.OrderDto;
import com.quickbite.model.OrderEntity;
import com.quickbite.model.OrderItemEntity;
import com.quickbite.repository.CartItemRepository;
import com.quickbite.repository.CartRepository;
import com.quickbite.repository.OrderItemRepository;
import com.quickbite.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderService(CartRepository cartRepository, CartItemRepository cartItemRepository,
                        OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    /**
     * Turns the cart into an order, all in one transaction:
     * 1. lock the cart row, so a second checkout of the same cart waits here;
     * 2. read the lines with today's menu prices;
     * 3. save the order and copy name/price into order_items;
     * 4. empty the cart.
     * If anything fails, the whole thing rolls back and the cart is untouched.
     */
    @Transactional
    public OrderDto checkout(long customerId) {
        CartEntity cart = cartRepository.findForUpdateByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        List<CartItemView> lines = cartItemRepository.findLines(cart.id());
        if (lines.isEmpty()) {
            // also what the second of two simultaneous checkouts sees, after the first one emptied the cart
            throw new EmptyCartException();
        }

        OrderEntity order = orderRepository.save(new OrderEntity(
                null, customerId, CartDto.from(lines).totalPrice(), OffsetDateTime.now(ZoneOffset.UTC)));
        List<OrderItemEntity> items = orderItemRepository.saveAll(lines.stream()
                .map(l -> new OrderItemEntity(null, order.id(), l.menuItemId(), l.name(), l.price(), l.quantity()))
                .toList());
        cartItemRepository.deleteAllInCart(cart.id());

        return OrderDto.from(order, items);
    }

    /** Newest first. Two queries (orders, then all their items), not one per order. */
    public List<OrderDto> getOrders(long customerId) {
        List<OrderEntity> orders = orderRepository.findByCustomerIdOrderByIdDesc(customerId);
        if (orders.isEmpty()) {
            return List.of();
        }
        Map<Long, List<OrderItemEntity>> itemsByOrder = orderItemRepository
                .findByOrderIdInOrderById(orders.stream().map(OrderEntity::id).toList()).stream()
                .collect(Collectors.groupingBy(OrderItemEntity::orderId));
        return orders.stream()
                .map(o -> OrderDto.from(o, itemsByOrder.getOrDefault(o.id(), List.of())))
                .toList();
    }
}
