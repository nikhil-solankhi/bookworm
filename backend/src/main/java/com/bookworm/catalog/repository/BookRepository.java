package com.bookworm.catalog.repository;

import com.bookworm.catalog.entity.Book;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID>, JpaSpecificationExecutor<Book> {

    Optional<Book> findBySlugIgnoreCase(String slug);

    boolean existsByIsbnIgnoreCase(String isbn);

    @Query("SELECT DISTINCT b FROM Book b JOIN b.authors a WHERE a.id = :authorId")
    List<Book> findAllByAuthorId(@Param("authorId") UUID authorId);

    @Query("SELECT DISTINCT b FROM Book b JOIN b.categories c WHERE c.id IN :categoryIds AND b.id <> :excludeBookId ORDER BY b.soldCount DESC")
    List<Book> findRelatedByCategories(@Param("categoryIds") Collection<UUID> categoryIds,
                                       @Param("excludeBookId") UUID excludeBookId,
                                       Pageable pageable);

    @Query("SELECT DISTINCT b FROM Book b JOIN b.categories c WHERE c.id IN :categoryIds AND b.id NOT IN :excludeIds ORDER BY b.averageRating DESC, b.soldCount DESC")
    List<Book> findRecommendationsByCategories(@Param("categoryIds") Collection<UUID> categoryIds,
                                                 @Param("excludeIds") Collection<UUID> excludeIds,
                                                 Pageable pageable);

    List<Book> findByRecommendedTrueOrderBySoldCountDesc(Pageable pageable);

    List<Book> findAllByOrderByAverageRatingDescSoldCountDesc(Pageable pageable);
}
