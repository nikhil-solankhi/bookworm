import React, { useState } from 'react';
import { Globe, Star, PackageCheck, ArrowRight, Trash2 } from 'lucide-react';
import BookCover from './BookCover';
import BookCard from './BookCard';

export default function BookDetailView({
  book,
  user,
  onBackHome,
  onSelectCategory,
  onSelectAuthor,
  onSelectBook,
  onAddToCart,
  onToggleWishlist,
  isWishlisted,
  onSubmitReview,
  onDeleteReview,
  onOpenAuth
}) {
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (!book) return null;

  const primaryAuthor = book.authors?.[0];
  const primaryCategory = book.categories?.[0];

  const handleReviewSubmit = async (e) => {
    e.preventDefault();
    if (!user) {
      onOpenAuth();
      return;
    }
    setSubmitting(true);
    try {
      await onSubmitReview(book.id, { rating, comment });
      setComment('');
      setRating(5);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="page-shell">
      <div className="breadcrumb">
        <button onClick={onBackHome}>Home</button>
        {primaryCategory && (
          <>
            <span>/</span>
            <button onClick={() => onSelectCategory(primaryCategory.slug)}>{primaryCategory.name}</button>
          </>
        )}
        <span>/</span>
        <span style={{ color: 'var(--text-primary)' }}>{book.title}</span>
      </div>

      <div className="detail-grid">
        <div>
          <div className="detail-main-card">
            <div className="detail-hero">
              <BookCover book={book} size="lg" />

              <div className="back-cover-card">
                <div style={{ fontWeight: 700, marginBottom: 6 }}>
                  {book.shortDescription}
                </div>
                <p style={{ margin: '0 0 8px' }}>
                  {book.fullDescription || book.shortDescription}
                </p>
                {primaryAuthor && (
                  <div style={{ borderTop: '1px solid rgba(0,0,0,0.2)', paddingTop: 6, marginTop: 6 }}>
                    <strong>About the Author</strong>
                    <div>{primaryAuthor.name}</div>
                  </div>
                )}
              </div>

              <div>
                <h1 style={{ margin: '0 0 6px', fontSize: 24 }}>{book.title}</h1>
                <div className="book-author" style={{ marginBottom: 10 }}>
                  By{' '}
                  {primaryAuthor ? (
                    <button onClick={() => onSelectAuthor(primaryAuthor.id)}>
                      {primaryAuthor.name}
                    </button>
                  ) : (
                    'Unknown Author'
                  )}
                </div>
                <p style={{ color: 'var(--text-secondary)', fontSize: 13.5, margin: '0 0 12px', lineHeight: 1.5 }}>
                  {book.shortDescription}
                </p>

                {book.publisher && (
                  <div style={{ fontSize: 12.5, color: 'var(--text-secondary)', marginBottom: 8 }}>
                    Published by: <span style={{ color: 'var(--accent-link)' }}>{book.publisher.name}</span>
                  </div>
                )}

                <div style={{ fontSize: 12.5, color: 'var(--text-secondary)', marginBottom: 8 }}>
                  {book.format === 'HARDCOVER' ? 'Hard Cover' : book.format === 'EBOOK' ? 'eBook' : 'Paperback'}
                  {book.pageCount ? ` · ${book.pageCount} pages` : ''}
                </div>

                <div className="tag-row" style={{ marginBottom: 14 }}>
                  {book.categories?.map((c) => (
                    <span key={c.id} className="tag-chip" onClick={() => onSelectCategory(c.slug)}>
                      {c.name}
                    </span>
                  ))}
                </div>

                <div style={{ fontSize: 26, fontWeight: 700, marginBottom: 4 }}>
                  ₹{Number(book.price).toFixed(0)}
                </div>
                <div style={{ fontSize: 12.5, color: 'var(--text-secondary)', marginBottom: 16 }}>
                  {book.deliveryEstimateLabel}
                </div>

                <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
                  <button
                    className="btn btn-primary"
                    onClick={() => onAddToCart(book.id)}
                    disabled={book.stockQuantity <= 0}
                  >
                    {book.stockQuantity > 0 ? 'Add to Cart' : 'Out of Stock'}
                  </button>
                  <button
                    className="btn btn-secondary"
                    onClick={() => onToggleWishlist(book.id)}
                  >
                    {isWishlisted ? 'In Wishlist' : 'Add to Wishlist'}
                  </button>
                </div>
              </div>
            </div>

            <div className="stats-strip">
              <div className="stat-box">
                <div className="stat-label"><Globe size={13} /> Language</div>
                <div className="stat-value">{book.language}</div>
              </div>
              <div className="stat-box">
                <div className="stat-label"><Star size={13} /> Rating</div>
                <div className="stat-value" style={{ color: 'var(--accent-gold)' }}>
                  {'★'.repeat(Math.round(Number(book.averageRating || 0)))} ({Number(book.averageRating || 0).toFixed(1)})
                </div>
              </div>
              <div className="stat-box">
                <div className="stat-label"><PackageCheck size={13} /> Sells</div>
                <div className="stat-value">{book.soldCount} copies sold</div>
              </div>
            </div>
          </div>

          {primaryAuthor && (
            <div className="panel-card">
              <h3 style={{ margin: '0 0 12px', fontSize: 16 }}>About the writer</h3>
              <div style={{ display: 'flex', gap: 14, alignItems: 'flex-start' }}>
                <div
                  style={{
                    width: 54,
                    height: 54,
                    borderRadius: 6,
                    background: 'linear-gradient(135deg, #2b4c7e, #1b2838)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    fontWeight: 700,
                    fontSize: 18,
                    color: '#fff',
                    flexShrink: 0
                  }}
                >
                  {primaryAuthor.name.split(' ').map((n) => n[0]).join('').slice(0, 2)}
                </div>
                <div>
                  <div style={{ fontWeight: 600, fontSize: 15, marginBottom: 4 }}>
                    <button
                      style={{ background: 'none', border: 'none', padding: 0, color: 'var(--accent-link)', cursor: 'pointer', fontSize: 15, fontWeight: 600 }}
                      onClick={() => onSelectAuthor(primaryAuthor.id)}
                    >
                      {primaryAuthor.name}
                    </button>
                  </div>
                  <p style={{ margin: 0, fontSize: 13, color: 'var(--text-secondary)', lineHeight: 1.5 }}>
                    {primaryAuthor.bio}
                  </p>
                </div>
              </div>
            </div>
          )}

          <div className="panel-card">
            <h3 style={{ margin: '0 0 14px', fontSize: 16 }}>Reviews ({book.reviewCount})</h3>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1.2fr', gap: 18 }}>
              <form onSubmit={handleReviewSubmit}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 6 }}>
                  <label className="field-label" style={{ margin: 0 }}>Leave Your Review</label>
                  <span style={{ fontSize: 11, color: 'var(--text-muted)' }}>{comment.length}/1000</span>
                </div>
                <textarea
                  className="textarea"
                  rows={4}
                  maxLength={1000}
                  placeholder="Share what you liked about this book..."
                  value={comment}
                  onChange={(e) => setComment(e.target.value)}
                  required
                />
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: 10 }}>
                  <div style={{ display: 'flex', gap: 4 }}>
                    {[1, 2, 3, 4, 5].map((star) => (
                      <button
                        key={star}
                        type="button"
                        onClick={() => setRating(star)}
                        style={{
                          background: 'none',
                          border: 'none',
                          cursor: 'pointer',
                          fontSize: 18,
                          color: star <= rating ? 'var(--accent-gold)' : 'var(--border-strong)',
                          padding: 0
                        }}
                      >
                        ★
                      </button>
                    ))}
                  </div>
                  <button type="submit" className="btn btn-primary btn-sm" disabled={submitting}>
                    <span>{submitting ? 'Submitting...' : 'Submit'}</span>
                    <ArrowRight size={14} />
                  </button>
                </div>
              </form>

              <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                {book.reviews?.length === 0 && (
                  <div style={{ color: 'var(--text-muted)', fontSize: 13 }}>
                    No reviews yet. Be the first to review!
                  </div>
                )}
                {book.reviews?.map((rev) => (
                  <div
                    key={rev.id}
                    style={{
                      background: 'var(--bg-elevated)',
                      padding: '10px 14px',
                      borderRadius: 4,
                      border: '1px solid var(--border-subtle)'
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 4 }}>
                      <strong style={{ fontSize: 13 }}>{rev.reviewerName}</strong>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                        <span style={{ color: 'var(--accent-gold)', fontSize: 12.5 }}>
                          {'★'.repeat(rev.rating)}
                        </span>
                        {user && (user.role === 'ADMIN' || rev.reviewerName === `${user.firstName} ${user.lastName}`) && (
                          <button
                            className="icon-btn"
                            style={{ padding: 2 }}
                            onClick={() => onDeleteReview(book.id, rev.id)}
                            title="Delete review"
                          >
                            <Trash2 size={13} />
                          </button>
                        )}
                      </div>
                    </div>
                    <p style={{ margin: 0, fontSize: 12.5, color: 'var(--text-secondary)', lineHeight: 1.45 }}>
                      {rev.comment}
                    </p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>

        <aside>
          <h3 style={{ margin: '0 0 12px', fontSize: 16 }}>Related Reads</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            {book.relatedReads?.map((rel) => (
              <BookCard
                key={rel.id}
                book={rel}
                onSelectBook={onSelectBook}
                onSelectAuthor={onSelectAuthor}
                onSelectCategory={onSelectCategory}
                onAddToCart={onAddToCart}
                onToggleWishlist={onToggleWishlist}
                isWishlisted={false}
              />
            ))}
          </div>
        </aside>
      </div>
    </div>
  );
}
