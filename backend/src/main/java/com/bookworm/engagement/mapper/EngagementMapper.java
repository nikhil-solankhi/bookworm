package com.bookworm.engagement.mapper;

import com.bookworm.engagement.dto.EngagementDtos.ReviewResponse;
import com.bookworm.engagement.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EngagementMapper {

    @Mapping(target = "bookId", source = "book.id")
    ReviewResponse toReviewResponse(Review review);
}
