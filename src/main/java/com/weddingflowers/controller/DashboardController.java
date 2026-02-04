package com.weddingflowers.controller;

import com.weddingflowers.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        return dashboardService.getStats();
    }

    @GetMapping("/orders-by-event")
    public List<Map<String, Object>> getOrdersByEvent() {
        return dashboardService.getOrdersByEvent();
    }

    @GetMapping("/upcoming-deliveries")
    public List<Map<String, Object>> getUpcomingDeliveries() {
        return dashboardService.getUpcomingDeliveries();
    }
}
