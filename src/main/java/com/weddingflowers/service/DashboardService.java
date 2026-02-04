package com.weddingflowers.service;

import com.weddingflowers.model.Order;
import com.weddingflowers.model.OrderItem;
import com.weddingflowers.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@SuppressWarnings("null")
public class DashboardService {

    @Autowired
    private OrderRepository orderRepository;

    public Map<String, Object> getStats() {
        List<Order> orders = orderRepository.findAll();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", orders.size());
        stats.put("totalRevenue", orders.stream()
                .mapToDouble(Order::getTotalAmount)
                .sum());
        stats.put("pendingOrders", orders.stream()
                .filter(o -> "PENDING".equals(o.getStatus().name()))
                .count());
        stats.put("completedOrders", orders.stream()
                .filter(o -> "READY".equals(o.getStatus().name()))
                .count());

        return stats;
    }

    public List<Map<String, Object>> getOrdersByEvent() {
        List<Order> orders = orderRepository.findAll();

        Map<String, Long> eventCounts = new HashMap<>();
        Map<String, Double> eventRevenue = new HashMap<>();

        for (Order order : orders) {
            if (order.getOrderItems() != null) {
                for (OrderItem item : order.getOrderItems()) {
                    String event = item.getOccasion() != null ? item.getOccasion().toUpperCase() : "OTHER";
                    eventCounts.merge(event, 1L, Long::sum);
                    eventRevenue.merge(event,
                            item.getQuantity() * (item.getPrice() != null ? item.getPrice() : 0),
                            Double::sum);
                }
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (String event : eventCounts.keySet()) {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("event", event);
            eventData.put("count", eventCounts.get(event));
            eventData.put("revenue", eventRevenue.getOrDefault(event, 0.0));
            result.add(eventData);
        }

        return result;
    }

    public List<Map<String, Object>> getUpcomingDeliveries() {
        List<Order> orders = orderRepository.findAll();
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);

        List<Map<String, Object>> deliveries = new ArrayList<>();

        for (Order order : orders) {
            if (order.getOrderItems() != null) {
                for (OrderItem item : order.getOrderItems()) {
                    LocalDate deliveryDate = item.getDeliveryDate();
                    if (deliveryDate != null &&
                            !deliveryDate.isBefore(today) &&
                            !deliveryDate.isAfter(nextWeek)) {

                        Map<String, Object> delivery = new HashMap<>();
                        delivery.put("orderId", order.getId());
                        delivery.put("customerName", order.getUser() != null ? order.getUser().getName() : "Unknown");
                        delivery.put("deliveryDate", deliveryDate.toString());
                        delivery.put("product", item.getProductName() != null ? item.getProductName() : "Unknown");
                        delivery.put("quantity", item.getQuantity());
                        delivery.put("event", item.getOccasion() != null ? item.getOccasion().toUpperCase() : "OTHER");
                        deliveries.add(delivery);
                    }
                }
            }
        }

        // Sort by delivery date
        deliveries.sort((a, b) -> ((String) a.get("deliveryDate")).compareTo((String) b.get("deliveryDate")));

        return deliveries;
    }
}
