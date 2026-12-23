package com.bookworm.engagement.service;

import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.catalog.service.CatalogService;
import com.bookworm.common.dto.PagedResponse;
import com.bookworm.common.exception.BusinessException;
import com.bookworm.common.exception.ConflictException;
import com.bookworm.common.exception.ResourceNotFoundException;
import com.bookworm.engagement.dto.EngagementDtos.CreateReviewRequest;
import com.bookworm.engagement.dto.EngagementDtos.ReviewResponse;
import com.bookworm.engagement.entity.Review;
import com.bookworm.engagement.mapper.EngagementMapper;
import com.bookworm.engagement.repository.ReviewRepository;
import com.bookworm.user.entity.User;
import com.bookworm.user.entity.UserRole;
import com.bookworm.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final CatalogService catalogService;
    private final UserService userService;
    private final EngagementMapper engagementMapper;

    @Transactional(readOnly = true)
    public PagedResponse<ReviewResponse> listBookReviews(UUID bookId, int page, int size) {
        catalogService.getBookEntity(bookId);
        Page<Review> reviews = reviewRepository.findByBookIdOrderByCreatedAtDesc(bookId, PageRequest.of(page, size));
        return PagedResponse.from(reviews, engagementMapper::toReviewResponse);
    }

    @Transactional
    public ReviewResponse createReview(UUID bookId, UUID userId, CreateReviewRequest request) {
        Book book = catalogService.getBookEntity(bookId);
        User user = userService.getUserEntity(userId);

        if (reviewRepository.findByBookIdAndUserId(bookId, userId).isPresent()) {
            throw new ConflictException("REVIEW_ALREADY_EXISTS", "You have already reviewed this book");
        }

        Review review = new Review();
        review.setBook(book);
        review.setUser(user);
        review.setReviewerName(user.getFullName());
        review.setRating(request.rating());
        review.setComment(request.comment().trim());

        Review saved = reviewRepository.save(review);
        recalculateBookRating(book);
        log.info("User {} submitted {} star review for book {}", userId, request.rating(), bookId);
        return engagementMapper.toReviewResponse(saved);
    }

    @Transactional
    public void deleteReview(UUID reviewId, UUID actorUserId, UserRole actorRole) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", reviewId));
        if (!review.getUser().getId().equals(actorUserId) && actorRole != UserRole.ADMIN) {
            throw new BusinessException("FORBIDDEN", "Not authorized to delete this review", HttpStatus.FORBIDDEN);
        }
        Book book = review.getBook();
        review.setDeleted(true);
        reviewRepository.save(review);
        reviewRepository.flush();
        recalculateBookRating(book);
    }

    private void recalculateBookRating(Book book) {
        Double avg = reviewRepository.calculateAverageRating(book.getId());
        long count = reviewRepository.countByBookId(book.getId());
        book.setAverageRating(BigDecimal.valueOf(avg != null ? avg : 0.0).setScale(2, RoundingMode.HALF_UP));
        book.setReviewCount((int) count);
        bookRepository.save(book);
    }
}
