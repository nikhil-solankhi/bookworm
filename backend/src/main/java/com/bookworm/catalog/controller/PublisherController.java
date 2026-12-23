package com.bookworm.catalog.controller;

import com.bookworm.catalog.dto.CatalogDtos.PublisherRequest;
import com.bookworm.catalog.dto.CatalogDtos.PublisherResponse;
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
@RequestMapping("/api/v1/publishers")
@RequiredArgsConstructor
@Tag(name = "Catalog", description = "Book publishers")
public class PublisherController {

    private final CatalogService catalogService;

    @GetMapping
    @Operation(summary = "List publishers")
    public PagedResponse<PublisherResponse> listPublishers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return catalogService.listPublishers(page, Math.min(size, 50));
    }

    @GetMapping("/{publisherId}")
    @Operation(summary = "Get publisher details")
    public PublisherResponse getPublisher(@PathVariable UUID publisherId) {
        return catalogService.getPublisher(publisherId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a publisher (Admin only)")
    public PublisherResponse createPublisher(@Valid @RequestBody PublisherRequest request) {
        return catalogService.createPublisher(request);
    }
}
