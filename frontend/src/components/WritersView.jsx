import React, { useState } from 'react';
import BookCard from './BookCard';

export default function WritersView({
  authors,
  selectedAuthorDetail,
  onSelectAuthor,
  onClearAuthor,
  onSearchAuthors,
  onBackHome,
  onSelectBook,
  onSelectCategory,
  onAddToCart,
  onToggleWishlist,
  wishlistBookIds
}) {
  const [query, setQuery] = useState('');

  const handleSearch = (val) => {
    setQuery(val);
    onSearchAuthors(val);
  };

  return (
    <div className="page-shell">
      <div className="breadcrumb">
        <button onClick={onBackHome}>Home</button>
        <span>/</span>
        <button onClick={onClearAuthor}>My Writers</button>
        {selectedAuthorDetail && (
          <>
            <span>/</span>
            <span style={{ color: 'var(--text-primary)' }}>{selectedAuthorDetail.name}</span>
          </>
        )}
      </div>

      {selectedAuthorDetail ? (
        <div>
          <div className="panel-card" style={{ marginTop: 0, marginBottom: 22 }}>
            <div style={{ display: 'flex', gap: 18, alignItems: 'flex-start', flexWrap: 'wrap' }}>
              <div
                style={{
                  width: 72,
                  height: 72,
                  borderRadius: 8,
                  background: 'linear-gradient(135deg, #2b4c7e, #1b2838)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  fontSize: 22,
                  fontWeight: 700,
                  color: '#fff'
                }}
              >
                {selectedAuthorDetail.name.split(' ').map((n) => n[0]).join('').slice(0, 2)}
              </div>
              <div style={{ flex: 1 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <h1 style={{ margin: '0 0 6px', fontSize: 22 }}>{selectedAuthorDetail.name}</h1>
                  <button className="btn btn-ghost btn-sm" onClick={onClearAuthor}>
                    All Writers
                  </button>
                </div>
                {selectedAuthorDetail.nationality && (
                  <div style={{ fontSize: 12.5, color: 'var(--text-muted)', marginBottom: 8 }}>
                    {selectedAuthorDetail.nationality}
                  </div>
                )}
                <p style={{ margin: 0, color: 'var(--text-secondary)', fontSize: 14, lineHeight: 1.55 }}>
                  {selectedAuthorDetail.bio}
                </p>
              </div>
            </div>
          </div>

          <h2 style={{ fontSize: 18, marginBottom: 14 }}>
            Published Books ({selectedAuthorDetail.books?.length || 0})
          </h2>
          <div className="books-grid">
            {selectedAuthorDetail.books?.map((b) => (
              <BookCard
                key={b.id}
                book={b}
                onSelectBook={onSelectBook}
                onSelectAuthor={onSelectAuthor}
                onSelectCategory={onSelectCategory}
                onAddToCart={onAddToCart}
                onToggleWishlist={onToggleWishlist}
                isWishlisted={wishlistBookIds.has(b.id)}
              />
            ))}
          </div>
        </div>
      ) : (
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 18, gap: 12, flexWrap: 'wrap' }}>
            <h1 style={{ margin: 0, fontSize: 22 }}>My Writers</h1>
            <input
              className="input"
              style={{ maxWidth: 280 }}
              placeholder="Search writers..."
              value={query}
              onChange={(e) => handleSearch(e.target.value)}
            />
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(290px, 1fr))', gap: 16 }}>
            {authors.map((a) => (
              <div
                key={a.id}
                className="panel-card"
                style={{ marginTop: 0, cursor: 'pointer' }}
                onClick={() => onSelectAuthor(a.id)}
              >
                <div style={{ display: 'flex', gap: 12, alignItems: 'center', marginBottom: 10 }}>
                  <div
                    style={{
                      width: 44,
                      height: 44,
                      borderRadius: 6,
                      background: 'linear-gradient(135deg, #2b4c7e, #1b2838)',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      fontWeight: 700,
                      color: '#fff',
                      flexShrink: 0
                    }}
                  >
                    {a.name.split(' ').map((n) => n[0]).join('').slice(0, 2)}
                  </div>
                  <div>
                    <div style={{ fontWeight: 600, fontSize: 15, color: 'var(--accent-link)' }}>{a.name}</div>
                    <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>{a.nationality || 'Author'}</div>
                  </div>
                </div>
                <p style={{ margin: 0, fontSize: 12.5, color: 'var(--text-secondary)', lineHeight: 1.45 }}>
                  {a.bio}
                </p>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
