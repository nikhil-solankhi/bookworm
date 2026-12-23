import React from 'react';
import { Heart, ShoppingCart } from 'lucide-react';
import BookCover from './BookCover';

const FORMAT_LABELS = {
  PAPERBACK: 'Paperback',
  HARDCOVER: 'Hard Cover',
  EBOOK: 'eBook'
};

export default function BookCard({
  book,
  onSelectBook,
  onSelectAuthor,
  onSelectCategory,
  onAddToCart,
  onToggleWishlist,
  isWishlisted
}) {
  const primaryAuthor = book.authors?.[0];

  return (
    <article className="book-card">
      <BookCover book={book} size="md" onClick={() => onSelectBook(book.id)} />

      <div className="book-card-body">
        <div>
          <h3 className="book-title" onClick={() => onSelectBook(book.id)}>
            {book.title}
          </h3>
          <div className="book-author">
            By{' '}
            {primaryAuthor ? (
              <button onClick={() => onSelectAuthor(primaryAuthor.id)}>
                {primaryAuthor.name}
              </button>
            ) : (
              'Unknown Author'
            )}
          </div>
          <p className="book-desc">{book.shortDescription}</p>
          <div className="book-meta">
            {FORMAT_LABELS[book.format] || book.format} · {book.language}
          </div>

          <div className="tag-row">
            {book.categories?.slice(0, 3).map((cat) => (
              <span
                key={cat.id}
                className="tag-chip"
                onClick={() => onSelectCategory(cat.slug)}
              >
                {cat.name}
              </span>
            ))}
          </div>
        </div>

        <div>
          <div className="price-row">
            <div>
              <div className="price-tag">₹{Number(book.price).toFixed(0)}</div>
              <div className="delivery-label">{book.deliveryEstimateLabel}</div>
            </div>
            <div className="card-actions" style={{ marginTop: 0 }}>
              <button
                className="btn btn-ghost btn-sm"
                onClick={() => onToggleWishlist(book.id)}
                title="Add to Wishlist"
              >
                <Heart
                  size={14}
                  color={isWishlisted ? '#ff8389' : 'currentColor'}
                  fill={isWishlisted ? '#ff8389' : 'none'}
                />
              </button>
              <button
                className="btn btn-primary btn-sm"
                onClick={() => onAddToCart(book.id)}
                disabled={book.stockQuantity <= 0}
              >
                <ShoppingCart size={13} />
                <span>{book.stockQuantity > 0 ? 'Add' : 'Out'}</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </article>
  );
}
