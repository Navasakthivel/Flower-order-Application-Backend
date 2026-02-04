package com.weddingflowers.service;

import com.weddingflowers.model.Order;
import com.weddingflowers.repository.OrderItemRepository;
import com.weddingflowers.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OwnerService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    public Map<String, Object> getDashboardMetrics() {
        LocalDate today = LocalDate.now();
        Timestamp startOfDay = Timestamp.valueOf(today.atStartOfDay());
        Timestamp endOfDay = Timestamp.valueOf(today.atTime(23, 59, 59));

        List<Order> ordersToday = orderRepository.findByCreatedAtBetween(startOfDay, endOfDay);
        long upcomingDeliveries = orderItemRepository.countByDeliveryDateBetween(
                today, today.plusDays(7) // Next 7 days
        );
        Double totalSales = orderRepository.sumTotalSales();

        if (totalSales == null)
            totalSales = 0.0;

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("ordersToday", ordersToday.size());
        metrics.put("upcomingDeliveries", upcomingDeliveries);
        metrics.put("totalSales", totalSales);

        return metrics;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
