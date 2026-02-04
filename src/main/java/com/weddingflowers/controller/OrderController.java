package com.weddingflowers.controller;

import com.weddingflowers.model.*;
import com.weddingflowers.model.Order;
import com.weddingflowers.security.JwtUtil;
import com.weddingflowers.service.BillingService;
import com.weddingflowers.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@SuppressWarnings("null")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private BillingService billingService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Order createOrder(
            @RequestHeader("Authorization") String token,
            @RequestBody CreateOrderRequest request) {

        Long userId = jwtUtil.extractClaim(token.substring(7), claims -> claims.get("userId", Long.class));
        return orderService.createOrder(userId, request);
    }

    @GetMapping("/user/{userId}")
    public List<Order> getUserOrders(@PathVariable Long userId) {
        return orderService.getUserOrders(userId);
    }

    @GetMapping("/{orderId}")
    public Order getOrderById(@PathVariable Long orderId) {
        return orderService.getOrderById(orderId);
    }

    @GetMapping("/{orderId}/bill")
    public ResponseEntity<byte[]> generateBill(@PathVariable Long orderId) {
        byte[] pdfBytes = billingService.generateBillRequest(orderId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bill_" + orderId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PostMapping("/{orderId}/payment")
    public String processPayment(
            @PathVariable Long orderId,
            @Valid @RequestBody PaymentRequest request) {
        orderService.processPayment(orderId, request.getTransactionId());
        return "Payment info submitted";
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @PatchMapping("/{orderId}/status")
    public String updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody java.util.Map<String, String> body) {
        String statusStr = body.get("status");
        OrderStatus status = OrderStatus.valueOf(statusStr);
        orderService.updateStatus(orderId, status);
        return "Order status updated";
    }
}
