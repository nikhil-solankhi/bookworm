package com.bookworm.catalog.controller;

import com.bookworm.catalog.dto.CatalogDtos.BookSummaryResponse;
import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.catalog.service.CatalogService;
import com.bookworm.common.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Tag(name = "Catalog", description = "Global catalog search")
public class SearchController {

    private final CatalogService catalogService;

    @GetMapping
    @Operation(summary = "Search books by keyword and facets")
    public PagedResponse<BookSummaryResponse> searchBooks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) BookFormat format,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return catalogService.listBooks(
                q, category, language, format, minPrice, maxPrice, null,
                null, null, sortBy, sortDir, page, size);
    }
}
