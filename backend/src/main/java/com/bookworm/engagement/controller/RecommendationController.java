package com.bookworm.engagement.controller;

import com.bookworm.catalog.dto.CatalogDtos.BookSummaryResponse;
import com.bookworm.engagement.service.RecommendationService;
import com.bookworm.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recommendations")
@RequiredArgsConstructor
@Tag(name = "Recommendations", description = "Order-history-based recommendations and curated picks")
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping
    @Operation(summary = "Get personalized or top-rated book recommendations")
    public List<BookSummaryResponse> getRecommendations(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "6") int limit) {
        return recommendationService.getRecommendations(principal != null ? principal.getId() : null, limit);
    }
}
