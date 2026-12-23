package com.bookworm.catalog.controller;

import com.bookworm.catalog.dto.CatalogDtos.BookCreateRequest;
import com.bookworm.catalog.dto.CatalogDtos.BookDetailResponse;
import com.bookworm.catalog.dto.CatalogDtos.BookSummaryResponse;
import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.catalog.service.CatalogService;
import com.bookworm.common.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
@Tag(name = "Catalog", description = "Books catalog and detail operations")
public class BookController {

    private final CatalogService catalogService;

    @GetMapping
    @Operation(summary = "Browse and filter books with pagination and sorting")
    public PagedResponse<BookSummaryResponse> listBooks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) BookFormat format,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String section,
            @RequestParam(required = false) UUID authorId,
            @RequestParam(required = false) UUID publisherId,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return catalogService.listBooks(
                q, category, language, format, minPrice, maxPrice, section,
                authorId, publisherId, sortBy, sortDir, page, size);
    }

    @GetMapping("/{bookId}")
    @Operation(summary = "Get full book details, author bio, reviews, and related reads")
    public BookDetailResponse getBookDetail(@PathVariable UUID bookId) {
        return catalogService.getBookDetail(bookId);
    }

    @GetMapping("/{bookId}/related")
    @Operation(summary = "Get related reads for a book")
    public List<BookSummaryResponse> getRelatedBooks(@PathVariable UUID bookId) {
        return catalogService.getRelatedBooks(bookId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a book (Admin only)")
    public BookDetailResponse createBook(@Valid @RequestBody BookCreateRequest request) {
        return catalogService.createBook(request);
    }

    @PutMapping("/{bookId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a book (Admin only)")
    public BookDetailResponse updateBook(
            @PathVariable UUID bookId,
            @Valid @RequestBody BookCreateRequest request) {
        return catalogService.updateBook(bookId, request);
    }

    @DeleteMapping("/{bookId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft delete a book (Admin only)")
    public void deleteBook(@PathVariable UUID bookId) {
        catalogService.deleteBook(bookId);
    }
}
