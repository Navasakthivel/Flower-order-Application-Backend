package com.weddingflowers.repository;

import com.weddingflowers.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);

    List<Order> findByCreatedAtBetween(Timestamp start, Timestamp end);

    @Query("SELECT SUM(o.totalAmount) FROM Order o")
    Double sumTotalSales();

    @Query("SELECT MAX(oi.deliveryDate) FROM OrderItem oi WHERE oi.order.user.id = :userId")
    Optional<LocalDate> findFarthestDeliveryDateByUserId(@Param("userId") Long userId);
}
