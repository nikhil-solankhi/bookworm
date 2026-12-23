package com.bookworm.order.repository;

import com.bookworm.order.entity.Order;
import com.bookworm.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    Page<Order> findByUserIdOrderByPlacedAtDesc(UUID userId, Pageable pageable);
    Page<Order> findByUserIdAndStatusOrderByPlacedAtDesc(UUID userId, OrderStatus status, Pageable pageable);
    Optional<Order> findByIdAndUserId(UUID id, UUID userId);

    @Query("SELECT DISTINCT oi.book.id FROM Order o JOIN o.items oi WHERE o.user.id = :userId")
    List<UUID> findPurchasedBookIdsByUserId(@Param("userId") UUID userId);

    @Query("SELECT DISTINCT c.id FROM Order o JOIN o.items oi JOIN oi.book b JOIN b.categories c WHERE o.user.id = :userId")
    List<UUID> findPurchasedCategoryIdsByUserId(@Param("userId") UUID userId);
}
