package com.example.bookstore_api.order;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderService.OrderResponse> checkout(Authentication authentication) {
        OrderService.OrderResponse order = orderService.checkout(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping
    public List<OrderService.OrderResponse> getMyOrders(Authentication authentication) {
        return orderService.getOrdersForUser(authentication.getName());
    }

    @GetMapping("/{id}")
    public OrderService.OrderResponse getOrderById(@PathVariable Long id, Authentication authentication) {
        boolean canViewAll = authentication.getAuthorities().stream()
            .anyMatch(a -> "SALES_DASHBOARD_READ".equals(a.getAuthority()));
        return orderService.getOrderById(id, authentication.getName(), canViewAll);
    }
}
