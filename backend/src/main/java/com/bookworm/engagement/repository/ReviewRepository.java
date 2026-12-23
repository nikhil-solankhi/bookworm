package com.bookworm.engagement.repository;

import com.bookworm.engagement.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    Page<Review> findByBookIdOrderByCreatedAtDesc(UUID bookId, Pageable pageable);
    Optional<Review> findByBookIdAndUserId(UUID bookId, UUID userId);

    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.book.id = :bookId")
    Double calculateAverageRating(@Param("bookId") UUID bookId);

    long countByBookId(UUID bookId);
}
