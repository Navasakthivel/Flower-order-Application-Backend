package com.weddingflowers.repository;

import com.weddingflowers.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByDeliveryDateBetween(LocalDate start, LocalDate end);

    long countByDeliveryDateBetween(LocalDate start, LocalDate end);
}
