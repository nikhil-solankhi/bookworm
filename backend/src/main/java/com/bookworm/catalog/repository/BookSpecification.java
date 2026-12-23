package com.bookworm.catalog.repository;

import com.bookworm.catalog.entity.Author;
import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.catalog.entity.Category;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.UUID;

public final class BookSpecification {

    private BookSpecification() {
    }

    public static Specification<Book> filterBooks(
            String query,
            String categorySlugOrName,
            String language,
            BookFormat format,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String section,
            UUID authorId,
            UUID publisherId) {

        return Specification.where(hasQuery(query))
                .and(hasCategory(categorySlugOrName))
                .and(hasLanguage(language))
                .and(hasFormat(format))
                .and(hasMinPrice(minPrice))
                .and(hasMaxPrice(maxPrice))
                .and(hasSection(section))
                .and(hasAuthor(authorId))
                .and(hasPublisher(publisherId));
    }

    private static Specification<Book> hasQuery(String query) {
        return (root, cq, cb) -> {
            if (!StringUtils.hasText(query)) {
                return null;
            }
            cq.distinct(true);
            String pattern = "%" + query.trim().toLowerCase() + "%";
            Join<Book, Author> authorJoin = root.join("authors", JoinType.LEFT);
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("shortDescription")), pattern),
                    cb.like(cb.lower(root.get("isbn")), pattern),
                    cb.like(cb.lower(authorJoin.get("name")), pattern)
            );
        };
    }

    private static Specification<Book> hasCategory(String category) {
        return (root, cq, cb) -> {
            if (!StringUtils.hasText(category) || "all".equalsIgnoreCase(category.trim())) {
                return null;
            }
            cq.distinct(true);
            Join<Book, Category> catJoin = root.join("categories", JoinType.INNER);
            String val = category.trim().toLowerCase();
            return cb.or(
                    cb.equal(cb.lower(catJoin.get("slug")), val),
                    cb.equal(cb.lower(catJoin.get("name")), val)
            );
        };
    }

    private static Specification<Book> hasLanguage(String language) {
        return (root, cq, cb) -> {
            if (!StringUtils.hasText(language) || "all".equalsIgnoreCase(language.trim())) {
                return null;
            }
            return cb.equal(cb.lower(root.get("language")), language.trim().toLowerCase());
        };
    }

    private static Specification<Book> hasFormat(BookFormat format) {
        return (root, cq, cb) -> format == null ? null : cb.equal(root.get("format"), format);
    }

    private static Specification<Book> hasMinPrice(BigDecimal minPrice) {
        return (root, cq, cb) -> minPrice == null ? null : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    private static Specification<Book> hasMaxPrice(BigDecimal maxPrice) {
        return (root, cq, cb) -> maxPrice == null ? null : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

    private static Specification<Book> hasSection(String section) {
        return (root, cq, cb) -> {
            if (!StringUtils.hasText(section)) {
                return null;
            }
            return switch (section.trim().toUpperCase()) {
                case "RECOMMENDED" -> cb.isTrue(root.get("recommended"));
                case "BESTSELLER" -> cb.isTrue(root.get("bestseller"));
                case "NEW_LAUNCH" -> cb.isTrue(root.get("newLaunch"));
                default -> null;
            };
        };
    }

    private static Specification<Book> hasAuthor(UUID authorId) {
        return (root, cq, cb) -> {
            if (authorId == null) {
                return null;
            }
            cq.distinct(true);
            Join<Book, Author> authorJoin = root.join("authors", JoinType.INNER);
            return cb.equal(authorJoin.get("id"), authorId);
        };
    }

    private static Specification<Book> hasPublisher(UUID publisherId) {
        return (root, cq, cb) -> publisherId == null ? null : cb.equal(root.get("publisher").get("id"), publisherId);
    }
}
