package com.bookworm.catalog.controller;

import com.bookworm.catalog.dto.CatalogDtos.AuthorDetailResponse;
import com.bookworm.catalog.dto.CatalogDtos.AuthorRequest;
import com.bookworm.catalog.dto.CatalogDtos.AuthorResponse;
import com.bookworm.catalog.service.CatalogService;
import com.bookworm.common.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/authors")
@RequiredArgsConstructor
@Tag(name = "Catalog", description = "Writers / Authors")
public class AuthorController {

    private final CatalogService catalogService;

    @GetMapping
    @Operation(summary = "List authors (My Writers directory)")
    public PagedResponse<AuthorResponse> listAuthors(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return catalogService.listAuthors(q, page, Math.min(size, 50));
    }

    @GetMapping("/{authorId}")
    @Operation(summary = "Get author biography and published books")
    public AuthorDetailResponse getAuthorDetail(@PathVariable UUID authorId) {
        return catalogService.getAuthorDetail(authorId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an author (Admin only)")
    public AuthorResponse createAuthor(@Valid @RequestBody AuthorRequest request) {
        return catalogService.createAuthor(request);
    }
}
