import React from 'react';
import { ShoppingCart, Trash2 } from 'lucide-react';
import BookCover from './BookCover';

export default function WishlistView({
  wishlist,
  onBackHome,
  onSelectBook,
  onMoveToCart,
  onRemoveFromWishlist
}) {
  const items = wishlist?.items || [];

  return (
    <div className="page-shell">
      <div className="breadcrumb">
        <button onClick={onBackHome}>Home</button>
        <span>/</span>
        <span style={{ color: 'var(--text-primary)' }}>My Wishlist</span>
      </div>

      <h1 style={{ margin: '0 0 18px', fontSize: 22 }}>My Wishlist ({items.length})</h1>

      {items.length === 0 ? (
        <div className="panel-card" style={{ textAlign: 'center', padding: 48 }}>
          <p style={{ color: 'var(--text-secondary)', marginBottom: 14 }}>
            Your wishlist is currently empty.
          </p>
          <button className="btn btn-primary" onClick={onBackHome}>
            Discover Books
          </button>
        </div>
      ) : (
        <div className="books-grid">
          {items.map((book) => (
            <div key={book.id} className="book-card">
              <BookCover book={book} size="md" onClick={() => onSelectBook(book.id)} />
              <div className="book-card-body">
                <div>
                  <h3 className="book-title" onClick={() => onSelectBook(book.id)}>
                    {book.title}
                  </h3>
                  <div className="book-author">By {book.authors?.[0]?.name || 'Author'}</div>
                  <p className="book-desc">{book.shortDescription}</p>
                </div>
                <div>
                  <div className="price-tag" style={{ marginBottom: 8 }}>₹{Number(book.price).toFixed(0)}</div>
                  <div className="card-actions" style={{ marginTop: 0 }}>
                    <button className="btn btn-primary btn-sm" onClick={() => onMoveToCart(book.id)}>
                      <ShoppingCart size={13} />
                      <span>Move to Cart</span>
                    </button>
                    <button className="btn btn-ghost btn-sm" onClick={() => onRemoveFromWishlist(book.id)}>
                      <Trash2 size={13} />
                    </button>
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
