package com.weddingflowers.controller;

import com.weddingflowers.model.LoginRequest;
import com.weddingflowers.model.Order;
import com.weddingflowers.model.OrderStatus;
import com.weddingflowers.service.AuthService;
import com.weddingflowers.service.OrderService;
import com.weddingflowers.service.OwnerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owner")
public class OwnerController {

    @Autowired
    private AuthService authService;

    @Autowired
    private OwnerService ownerService;

    @Autowired
    private OrderService orderService;

    @PostMapping("/login")
    public Map<String, Object> ownerLogin(@Valid @RequestBody LoginRequest request) {
        return authService.ownerLogin(request);
    }

    @GetMapping("/dashboard/metrics")
    public Map<String, Object> getMetrics() {
        return ownerService.getDashboardMetrics();
    }

    @GetMapping("/orders")
    public List<Order> getAllOrders() {
        return ownerService.getAllOrders();
    }

    @PutMapping("/orders/{id}/status")
    public String updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {
        orderService.updateStatus(id, status);
        return "Order status updated";
    }
}
