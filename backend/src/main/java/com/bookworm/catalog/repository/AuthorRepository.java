package com.bookworm.catalog.repository;

import com.bookworm.catalog.entity.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AuthorRepository extends JpaRepository<Author, UUID> {
    Page<Author> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Optional<Author> findBySlugIgnoreCase(String slug);
}
