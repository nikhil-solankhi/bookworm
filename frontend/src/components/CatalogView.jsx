import React from 'react';
import { Search } from 'lucide-react';
import BookCard from './BookCard';

export default function CatalogView({
  categories,
  selectedCategory,
  onSelectCategory,
  searchQuery,
  onSearchChange,
  language,
  onLanguageChange,
  format,
  onFormatChange,
  priceRange,
  onPriceRangeChange,
  sortBy,
  onSortChange,
  recommendedBooks,
  bestsellerBooks,
  newLaunchBooks,
  filteredBooks,
  hasActiveFilters,
  onClearFilters,
  onSelectBook,
  onSelectAuthor,
  onAddToCart,
  onToggleWishlist,
  wishlistBookIds,
  loading
}) {
  return (
    <div className="catalog-layout">
      <aside className="sidebar" aria-label="Book Categories">
        <div className="sidebar-title">Categories</div>
        <button
          className={`cat-item ${selectedCategory === 'all' ? 'active' : ''}`}
          onClick={() => onSelectCategory('all')}
        >
          All
        </button>
        {categories.map((cat) => (
          <button
            key={cat.id}
            className={`cat-item ${selectedCategory === cat.slug ? 'active' : ''}`}
            onClick={() => onSelectCategory(cat.slug)}
          >
            {cat.name}
          </button>
        ))}
      </aside>

      <main>
        <div className="filter-bar">
          <div>
            <label className="field-label">Search you want to read here</label>
            <div style={{ position: 'relative' }}>
              <input
                className="input"
                placeholder="Search title, author, ISBN..."
                value={searchQuery}
                onChange={(e) => onSearchChange(e.target.value)}
                style={{ paddingRight: 34 }}
              />
              <Search
                size={15}
                style={{ position: 'absolute', right: 11, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }}
              />
            </div>
          </div>

          <div>
            <label className="field-label">Language</label>
            <select className="select" value={language} onChange={(e) => onLanguageChange(e.target.value)}>
              <option value="">All</option>
              <option value="English">English</option>
              <option value="Hindi">Hindi</option>
            </select>
          </div>

          <div>
            <label className="field-label">Format (Paperback, eBook etc)</label>
            <select className="select" value={format} onChange={(e) => onFormatChange(e.target.value)}>
              <option value="">All</option>
              <option value="PAPERBACK">Paperback</option>
              <option value="HARDCOVER">Hard Cover</option>
              <option value="EBOOK">eBook</option>
            </select>
          </div>

          <div>
            <label className="field-label">Price Range</label>
            <select className="select" value={priceRange} onChange={(e) => onPriceRangeChange(e.target.value)}>
              <option value="">All</option>
              <option value="0-200">Under ₹200</option>
              <option value="200-400">₹200 – ₹400</option>
              <option value="400-9999">Above ₹400</option>
            </select>
          </div>

          <div>
            <label className="field-label">Sort by</label>
            <select className="select" value={sortBy} onChange={(e) => onSortChange(e.target.value)}>
              <option value="relevance">Relevance</option>
              <option value="price-asc">Price: Low to High</option>
              <option value="price-desc">Price: High to Low</option>
              <option value="rating">Top Rated</option>
              <option value="bestsellers">Bestsellers</option>
              <option value="newest">New Launches</option>
            </select>
          </div>
        </div>

        {loading ? (
          <div style={{ padding: 48, textAlign: 'center', color: 'var(--text-secondary)' }}>
            Loading curated catalog...
          </div>
        ) : hasActiveFilters ? (
          <section>
            <div className="section-header">
              <h2 className="section-title">
                Browse Books ({filteredBooks.length})
              </h2>
              <button className="btn btn-ghost btn-sm" onClick={onClearFilters}>
                Clear Filters
              </button>
            </div>
            {filteredBooks.length === 0 ? (
              <div className="panel-card" style={{ textAlign: 'center', color: 'var(--text-secondary)' }}>
                No books matched your search or filter selection.
              </div>
            ) : (
              <div className="books-grid">
                {filteredBooks.map((book) => (
                  <BookCard
                    key={book.id}
                    book={book}
                    onSelectBook={onSelectBook}
                    onSelectAuthor={onSelectAuthor}
                    onSelectCategory={onSelectCategory}
                    onAddToCart={onAddToCart}
                    onToggleWishlist={onToggleWishlist}
                    isWishlisted={wishlistBookIds.has(book.id)}
                  />
                ))}
              </div>
            )}
          </section>
        ) : (
          <>
            <section>
              <div className="section-header">
                <h2 className="section-title">Recommended for You</h2>
              </div>
              <div className="books-grid">
                {recommendedBooks.map((book) => (
                  <BookCard
                    key={book.id}
                    book={book}
                    onSelectBook={onSelectBook}
                    onSelectAuthor={onSelectAuthor}
                    onSelectCategory={onSelectCategory}
                    onAddToCart={onAddToCart}
                    onToggleWishlist={onToggleWishlist}
                    isWishlisted={wishlistBookIds.has(book.id)}
                  />
                ))}
              </div>
            </section>

            <section>
              <div className="section-header">
                <h2 className="section-title">Bestsellers this Month</h2>
              </div>
              <div className="books-grid">
                {bestsellerBooks.map((book) => (
                  <BookCard
                    key={book.id}
                    book={book}
                    onSelectBook={onSelectBook}
                    onSelectAuthor={onSelectAuthor}
                    onSelectCategory={onSelectCategory}
                    onAddToCart={onAddToCart}
                    onToggleWishlist={onToggleWishlist}
                    isWishlisted={wishlistBookIds.has(book.id)}
                  />
                ))}
              </div>
            </section>

            <section>
              <div className="section-header">
                <h2 className="section-title">New Launches</h2>
              </div>
              <div className="books-grid">
                {newLaunchBooks.map((book) => (
                  <BookCard
                    key={book.id}
                    book={book}
                    onSelectBook={onSelectBook}
                    onSelectAuthor={onSelectAuthor}
                    onSelectCategory={onSelectCategory}
                    onAddToCart={onAddToCart}
                    onToggleWishlist={onToggleWishlist}
                    isWishlisted={wishlistBookIds.has(book.id)}
                  />
                ))}
              </div>
            </section>
          </>
        )}
      </main>
    </div>
  );
}
