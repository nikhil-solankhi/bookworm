package com.bookworm.engagement.dto;

import com.bookworm.catalog.dto.CatalogDtos.BookSummaryResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class EngagementDtos {

    private EngagementDtos() {
    }

    public record WishlistItemRequest(@NotNull UUID bookId) {
    }

    public record WishlistResponse(UUID id, List<BookSummaryResponse> items) {
    }

    public record CreateReviewRequest(
            @NotNull @Min(1) @Max(5) Integer rating,
            @NotBlank @Size(min = 3, max = 1000) String comment
    ) {
    }

    public record ReviewResponse(
            UUID id,
            UUID bookId,
            String reviewerName,
            Integer rating,
            String comment,
            OffsetDateTime createdAt
    ) {
    }
}
