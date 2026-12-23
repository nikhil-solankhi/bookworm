package com.bookworm.catalog.dto;

import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.engagement.dto.EngagementDtos.ReviewResponse;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class CatalogDtos {

    private CatalogDtos() {
    }

    public record CategoryResponse(
            UUID id,
            String name,
            String slug,
            String description,
            Integer displayOrder
    ) {
    }

    public record CategoryRequest(
            @NotBlank String name,
            String slug,
            String description,
            Integer displayOrder
    ) {
    }

    public record AuthorResponse(
            UUID id,
            String name,
            String slug,
            String bio,
            String avatarUrl,
            String nationality
    ) {
    }

    public record AuthorRequest(
            @NotBlank String name,
            String bio,
            String avatarUrl,
            String nationality
    ) {
    }

    public record AuthorDetailResponse(
            UUID id,
            String name,
            String slug,
            String bio,
            String avatarUrl,
            String nationality,
            List<BookSummaryResponse> books
    ) {
    }

    public record PublisherResponse(
            UUID id,
            String name,
            String slug,
            String website,
            String country
    ) {
    }

    public record PublisherRequest(
            @NotBlank String name,
            String website,
            String country
    ) {
    }

    public record BookSummaryResponse(
            UUID id,
            String isbn,
            String title,
            String slug,
            String shortDescription,
            BigDecimal price,
            BookFormat format,
            String language,
            BigDecimal averageRating,
            Integer reviewCount,
            Integer soldCount,
            Integer stockQuantity,
            String deliveryEstimateLabel,
            boolean isBestseller,
            boolean isNewLaunch,
            boolean isRecommended,
            String coverImageUrl,
            String coverThemeColor,
            List<AuthorResponse> authors,
            List<CategoryResponse> categories,
            String publisherName
    ) {
    }

    public record BookDetailResponse(
            UUID id,
            String isbn,
            String title,
            String slug,
            String shortDescription,
            String fullDescription,
            BigDecimal price,
            BookFormat format,
            String language,
            Integer pageCount,
            BigDecimal averageRating,
            Integer reviewCount,
            Integer soldCount,
            Integer stockQuantity,
            String deliveryEstimateLabel,
            boolean isBestseller,
            boolean isNewLaunch,
            boolean isRecommended,
            String coverImageUrl,
            String backCoverImageUrl,
            String coverThemeColor,
            PublisherResponse publisher,
            List<AuthorResponse> authors,
            List<CategoryResponse> categories,
            List<BookSummaryResponse> relatedReads,
            List<ReviewResponse> reviews
    ) {
    }

    public record BookCreateRequest(
            @NotBlank String isbn,
            @NotBlank String title,
            @NotBlank String shortDescription,
            String fullDescription,
            @NotNull @DecimalMin("0.00") BigDecimal price,
            @NotNull BookFormat format,
            @NotBlank String language,
            Integer pageCount,
            @NotNull @Min(0) Integer stockQuantity,
            Integer deliveryDays,
            boolean isBestseller,
            boolean isNewLaunch,
            boolean isRecommended,
            String coverImageUrl,
            String coverThemeColor,
            UUID publisherId,
            List<UUID> authorIds,
            List<UUID> categoryIds
    ) {
    }
}
