package com.bookworm.catalog.service;

import com.bookworm.catalog.dto.CatalogDtos.AuthorDetailResponse;
import com.bookworm.catalog.dto.CatalogDtos.AuthorRequest;
import com.bookworm.catalog.dto.CatalogDtos.AuthorResponse;
import com.bookworm.catalog.dto.CatalogDtos.BookCreateRequest;
import com.bookworm.catalog.dto.CatalogDtos.BookDetailResponse;
import com.bookworm.catalog.dto.CatalogDtos.BookSummaryResponse;
import com.bookworm.catalog.dto.CatalogDtos.CategoryRequest;
import com.bookworm.catalog.dto.CatalogDtos.CategoryResponse;
import com.bookworm.catalog.dto.CatalogDtos.PublisherRequest;
import com.bookworm.catalog.dto.CatalogDtos.PublisherResponse;
import com.bookworm.catalog.entity.Author;
import com.bookworm.catalog.entity.Book;
import com.bookworm.catalog.entity.BookFormat;
import com.bookworm.catalog.entity.Category;
import com.bookworm.catalog.entity.Publisher;
import com.bookworm.catalog.entity.Store;
import com.bookworm.catalog.mapper.CatalogMapper;
import com.bookworm.catalog.repository.AuthorRepository;
import com.bookworm.catalog.repository.BookRepository;
import com.bookworm.catalog.repository.BookSpecification;
import com.bookworm.catalog.repository.CategoryRepository;
import com.bookworm.catalog.repository.PublisherRepository;
import com.bookworm.catalog.repository.StoreRepository;
import com.bookworm.common.dto.PagedResponse;
import com.bookworm.common.exception.ConflictException;
import com.bookworm.common.exception.ResourceNotFoundException;
import com.bookworm.engagement.dto.EngagementDtos.ReviewResponse;
import com.bookworm.engagement.mapper.EngagementMapper;
import com.bookworm.engagement.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;
    private final StoreRepository storeRepository;
    private final ReviewRepository reviewRepository;
    private final CatalogMapper catalogMapper;
    private final EngagementMapper engagementMapper;

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAscNameAsc()
                .stream()
                .map(catalogMapper::toCategoryResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String slug = StringUtils.hasText(request.slug()) ? toSlug(request.slug()) : toSlug(request.name());
        if (categoryRepository.existsBySlugIgnoreCase(slug)) {
            throw new ConflictException("CATEGORY_EXISTS", "Category slug already exists: " + slug);
        }
        Category category = new Category();
        category.setName(request.name().trim());
        category.setSlug(slug);
        category.setDescription(request.description());
        category.setDisplayOrder(request.displayOrder() != null ? request.displayOrder() : 99);
        return catalogMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public PagedResponse<AuthorResponse> listAuthors(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Author> result = StringUtils.hasText(query)
                ? authorRepository.findByNameContainingIgnoreCase(query.trim(), pageable)
                : authorRepository.findAll(pageable);
        return PagedResponse.from(result, catalogMapper::toAuthorResponse);
    }

    @Transactional(readOnly = true)
    public AuthorDetailResponse getAuthorDetail(UUID authorId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author", authorId));
        List<BookSummaryResponse> books = bookRepository.findAllByAuthorId(authorId).stream()
                .map(catalogMapper::toBookSummaryResponse)
                .toList();
        return new AuthorDetailResponse(
                author.getId(),
                author.getName(),
                author.getSlug(),
                author.getBio(),
                author.getAvatarUrl(),
                author.getNationality(),
                books
        );
    }

    @Transactional
    public AuthorResponse createAuthor(AuthorRequest request) {
        Author author = new Author();
        author.setName(request.name().trim());
        author.setSlug(toSlug(request.name()) + "-" + UUID.randomUUID().toString().substring(0, 6));
        author.setBio(request.bio());
        author.setAvatarUrl(request.avatarUrl());
        author.setNationality(request.nationality());
        return catalogMapper.toAuthorResponse(authorRepository.save(author));
    }

    @Transactional(readOnly = true)
    public PagedResponse<PublisherResponse> listPublishers(int page, int size) {
        Page<Publisher> result = publisherRepository.findAll(PageRequest.of(page, size, Sort.by("name").ascending()));
        return PagedResponse.from(result, catalogMapper::toPublisherResponse);
    }

    @Transactional(readOnly = true)
    public PublisherResponse getPublisher(UUID publisherId) {
        Publisher publisher = publisherRepository.findById(publisherId)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", publisherId));
        return catalogMapper.toPublisherResponse(publisher);
    }

    @Transactional
    public PublisherResponse createPublisher(PublisherRequest request) {
        Publisher publisher = new Publisher();
        publisher.setName(request.name().trim());
        publisher.setSlug(toSlug(request.name()));
        publisher.setWebsite(request.website());
        publisher.setCountry(request.country());
        return catalogMapper.toPublisherResponse(publisherRepository.save(publisher));
    }

    @Transactional(readOnly = true)
    public PagedResponse<BookSummaryResponse> listBooks(
            String query,
            String category,
            String language,
            BookFormat format,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String section,
            UUID authorId,
            UUID publisherId,
            String sortBy,
            String sortDir,
            int page,
            int size) {

        Sort sort = resolveSort(sortBy, sortDir);
        Pageable pageable = PageRequest.of(page, Math.min(size, 50), sort);

        Page<Book> books = bookRepository.findAll(
                BookSpecification.filterBooks(query, category, language, format, minPrice, maxPrice, section, authorId, publisherId),
                pageable);
        return PagedResponse.from(books, catalogMapper::toBookSummaryResponse);
    }

    @Transactional(readOnly = true)
    public BookDetailResponse getBookDetail(UUID bookId) {
        Book book = getBookEntity(bookId);
        List<BookSummaryResponse> relatedReads = getRelatedBooks(bookId);
        List<ReviewResponse> reviews = reviewRepository.findByBookIdOrderByCreatedAtDesc(bookId, PageRequest.of(0, 20))
                .getContent()
                .stream()
                .map(engagementMapper::toReviewResponse)
                .toList();

        return new BookDetailResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getSlug(),
                book.getShortDescription(),
                book.getFullDescription(),
                book.getPrice(),
                book.getFormat(),
                book.getLanguage(),
                book.getPageCount(),
                book.getAverageRating(),
                book.getReviewCount(),
                book.getSoldCount(),
                book.getStockQuantity(),
                catalogMapper.formatDeliveryEstimate(book.getDeliveryDays()),
                book.isBestseller(),
                book.isNewLaunch(),
                book.isRecommended(),
                book.getCoverImageUrl(),
                book.getBackCoverImageUrl(),
                book.getCoverThemeColor(),
                book.getPublisher() != null ? catalogMapper.toPublisherResponse(book.getPublisher()) : null,
                book.getAuthors().stream().map(catalogMapper::toAuthorResponse).toList(),
                book.getCategories().stream().map(catalogMapper::toCategoryResponse).toList(),
                relatedReads,
                reviews
        );
    }

    @Transactional(readOnly = true)
    public List<BookSummaryResponse> getRelatedBooks(UUID bookId) {
        Book book = getBookEntity(bookId);
        List<UUID> categoryIds = book.getCategories().stream().map(Category::getId).toList();
        List<Book> related = categoryIds.isEmpty()
                ? bookRepository.findByRecommendedTrueOrderBySoldCountDesc(PageRequest.of(0, 4))
                : bookRepository.findRelatedByCategories(categoryIds, bookId, PageRequest.of(0, 4));
        return related.stream()
                .filter(b -> !b.getId().equals(bookId))
                .limit(3)
                .map(catalogMapper::toBookSummaryResponse)
                .toList();
    }

    @Transactional
    public BookDetailResponse createBook(BookCreateRequest request) {
        if (bookRepository.existsByIsbnIgnoreCase(request.isbn().trim())) {
            throw new ConflictException("ISBN_EXISTS", "Book with ISBN already exists: " + request.isbn());
        }
        Book book = new Book();
        book.setIsbn(request.isbn().trim());
        book.setTitle(request.title().trim());
        book.setSlug(toSlug(request.title()) + "-" + UUID.randomUUID().toString().substring(0, 6));
        book.setShortDescription(request.shortDescription().trim());
        book.setFullDescription(request.fullDescription());
        book.setPrice(request.price());
        book.setFormat(request.format());
        book.setLanguage(request.language().trim());
        book.setPageCount(request.pageCount());
        book.setStockQuantity(request.stockQuantity());
        book.setDeliveryDays(request.deliveryDays() != null ? request.deliveryDays() : 4);
        book.setBestseller(request.isBestseller());
        book.setNewLaunch(request.isNewLaunch());
        book.setRecommended(request.isRecommended());
        book.setCoverImageUrl(request.coverImageUrl());
        book.setCoverThemeColor(request.coverThemeColor());

        if (request.publisherId() != null) {
            book.setPublisher(publisherRepository.findById(request.publisherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Publisher", request.publisherId())));
        }
        if (request.authorIds() != null && !request.authorIds().isEmpty()) {
            book.setAuthors(new LinkedHashSet<>(authorRepository.findAllById(request.authorIds())));
        }
        if (request.categoryIds() != null && !request.categoryIds().isEmpty()) {
            book.setCategories(new LinkedHashSet<>(categoryRepository.findAllById(request.categoryIds())));
        }

        Book saved = bookRepository.save(book);
        log.info("Created book {} ({})", saved.getTitle(), saved.getId());
        return getBookDetail(saved.getId());
    }

    @Transactional
    public BookDetailResponse updateBook(UUID bookId, BookCreateRequest request) {
        Book book = getBookEntity(bookId);
        if (!book.getIsbn().equalsIgnoreCase(request.isbn().trim())
                && bookRepository.existsByIsbnIgnoreCase(request.isbn().trim())) {
            throw new ConflictException("ISBN_EXISTS", "Book with ISBN already exists: " + request.isbn());
        }
        book.setIsbn(request.isbn().trim());
        book.setTitle(request.title().trim());
        book.setShortDescription(request.shortDescription().trim());
        book.setFullDescription(request.fullDescription());
        book.setPrice(request.price());
        book.setFormat(request.format());
        book.setLanguage(request.language().trim());
        book.setPageCount(request.pageCount());
        book.setStockQuantity(request.stockQuantity());
        book.setDeliveryDays(request.deliveryDays() != null ? request.deliveryDays() : book.getDeliveryDays());
        book.setBestseller(request.isBestseller());
        book.setNewLaunch(request.isNewLaunch());
        book.setRecommended(request.isRecommended());
        book.setCoverImageUrl(request.coverImageUrl());
        book.setCoverThemeColor(request.coverThemeColor());

        if (request.publisherId() != null) {
            book.setPublisher(publisherRepository.findById(request.publisherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Publisher", request.publisherId())));
        }
        if (request.authorIds() != null) {
            book.setAuthors(new LinkedHashSet<>(authorRepository.findAllById(request.authorIds())));
        }
        if (request.categoryIds() != null) {
            book.setCategories(new LinkedHashSet<>(categoryRepository.findAllById(request.categoryIds())));
        }

        Book saved = bookRepository.save(book);
        log.info("Updated book {} ({})", saved.getTitle(), saved.getId());
        return getBookDetail(saved.getId());
    }

    @Transactional
    public void deleteBook(UUID bookId) {
        Book book = getBookEntity(bookId);
        book.setDeleted(true);
        bookRepository.save(book);
        log.info("Soft deleted book {}", bookId);
    }

    @Transactional(readOnly = true)
    public Book getBookEntity(UUID bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book", bookId));
    }

    @Transactional(readOnly = true)
    public Store getDefaultStore() {
        return storeRepository.findByCode("BOOKWORM_IN")
                .orElseGet(() -> storeRepository.findAll().stream().findFirst().orElse(new Store()));
    }

    private Sort resolveSort(String sortBy, String sortDir) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        if (!StringUtils.hasText(sortBy) || "relevance".equalsIgnoreCase(sortBy)) {
            return Sort.by(Sort.Direction.DESC, "soldCount");
        }
        return switch (sortBy) {
            case "price" -> Sort.by(direction, "price");
            case "averageRating" -> Sort.by(direction, "averageRating");
            case "soldCount" -> Sort.by(direction, "soldCount");
            case "createdAt" -> Sort.by(direction, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "soldCount");
        };
    }

    private String toSlug(String text) {
        return text.trim().toLowerCase(Locale.ENGLISH)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}
