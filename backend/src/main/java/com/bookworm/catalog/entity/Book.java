package com.bookworm.catalog.entity;

import com.bookworm.common.audit.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "books")
@SQLRestriction("is_deleted = false")
public class Book extends AuditableEntity {

    @Column(name = "isbn", nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "slug", nullable = false, unique = true, length = 280)
    private String slug;

    @Column(name = "short_description", nullable = false, length = 500)
    private String shortDescription;

    @Column(name = "full_description", columnDefinition = "TEXT")
    private String fullDescription;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "format", nullable = false, length = 30)
    private BookFormat format = BookFormat.PAPERBACK;

    @Column(name = "language", nullable = false, length = 50)
    private String language = "English";

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 100;

    @Column(name = "sold_count", nullable = false)
    private Integer soldCount = 0;

    @Column(name = "average_rating", nullable = false, precision = 3, scale = 2)
    private BigDecimal averageRating = BigDecimal.ZERO;

    @Column(name = "review_count", nullable = false)
    private Integer reviewCount = 0;

    @Column(name = "delivery_days", nullable = false)
    private Integer deliveryDays = 4;

    @Column(name = "is_bestseller", nullable = false)
    private boolean bestseller = false;

    @Column(name = "is_new_launch", nullable = false)
    private boolean newLaunch = false;

    @Column(name = "is_recommended", nullable = false)
    private boolean recommended = false;

    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Column(name = "back_cover_image_url", length = 500)
    private String backCoverImageUrl;

    @Column(name = "cover_theme_color", length = 30)
    private String coverThemeColor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id")
    private Publisher publisher;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "book_categories",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new LinkedHashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "book_authors",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    private Set<Author> authors = new LinkedHashSet<>();
}
