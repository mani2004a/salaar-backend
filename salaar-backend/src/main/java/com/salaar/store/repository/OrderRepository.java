package com.salaar.store.repository;

import com.salaar.store.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // All orders for a user, newest first
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Fetch order with details in one query (avoids N+1)
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.orderDetails od LEFT JOIN FETCH od.product WHERE o.id = :id")
    Optional<Order> findByIdWithDetails(@Param("id") Long id);

    // Same but scoped to a user (security: users can only see their own orders)
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.orderDetails od LEFT JOIN FETCH od.product WHERE o.id = :id AND o.user.id = :userId")
    Optional<Order> findByIdAndUserIdWithDetails(@Param("id") Long id, @Param("userId") Long userId);
}
