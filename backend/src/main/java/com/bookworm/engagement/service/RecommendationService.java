package com.bookworm.engagement.service;

import com.bookworm.catalog.dto.CatalogDtos.BookSummaryResponse;
import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.mapper.CatalogMapper;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final CatalogMapper catalogMapper;

    @Transactional(readOnly = true)
    public List<BookSummaryResponse> getRecommendations(UUID userId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 20));
        if (userId != null) {
            List<UUID> categoryIds = orderRepository.findPurchasedCategoryIdsByUserId(userId);
            if (!categoryIds.isEmpty()) {
                List<UUID> purchasedBookIds = orderRepository.findPurchasedBookIdsByUserId(userId);
                List<Book> personalized = bookRepository.findRecommendationsByCategories(
                        categoryIds,
                        purchasedBookIds.isEmpty() ? List.of(UUID.randomUUID()) : purchasedBookIds,
                        PageRequest.of(0, safeLimit));
                if (!personalized.isEmpty()) {
                    return personalized.stream().map(catalogMapper::toBookSummaryResponse).toList();
                }
            }
        }
        List<Book> recommended = bookRepository.findByRecommendedTrueOrderBySoldCountDesc(PageRequest.of(0, safeLimit));
        if (recommended.isEmpty()) {
            recommended = bookRepository.findAllByOrderByAverageRatingDescSoldCountDesc(PageRequest.of(0, safeLimit));
        }
        return recommended.stream().map(catalogMapper::toBookSummaryResponse).toList();
    }
}
