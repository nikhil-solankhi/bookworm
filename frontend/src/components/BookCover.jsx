import React from 'react';

function isLightColor(hex) {
  if (!hex || !hex.startsWith('#') || hex.length < 7) return false;
  const r = parseInt(hex.slice(1, 3), 16);
  const g = parseInt(hex.slice(3, 5), 16);
  const b = parseInt(hex.slice(5, 7), 16);
  return (r * 299 + g * 587 + b * 114) / 1000 > 155;
}

export default function BookCover({ book, size = 'md', onClick }) {
  const bg = book?.coverThemeColor || '#1b365d';
  const light = isLightColor(bg);
  const fg = light ? '#161616' : '#f7f7f2';
  const accent = light ? '#161616' : '#f5c518';

  const dims =
    size === 'lg'
      ? { width: 155, height: 225, titleSize: 15, authorSize: 10.5 }
      : size === 'sm'
      ? { width: 82, height: 118, titleSize: 10.5, authorSize: 8.5 }
      : { width: 108, height: 156, titleSize: 12.5, authorSize: 9.5 };

  const authorName =
    book?.authors?.[0]?.name || book?.authorName || 'Book Worm Author';

  return (
    <div
      onClick={onClick}
      role={onClick ? 'button' : undefined}
      tabIndex={onClick ? 0 : undefined}
      style={{
        width: dims.width,
        minWidth: dims.width,
        height: dims.height,
        background: `linear-gradient(155deg, ${bg}, ${bg}dd)`,
        color: fg,
        borderRadius: 4,
        padding: size === 'sm' ? '9px 7px' : '14px 10px',
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        position: 'relative',
        boxShadow: '0 8px 18px rgba(0,0,0,0.45)',
        border: '1px solid rgba(255,255,255,0.12)',
        cursor: onClick ? 'pointer' : 'default',
        overflow: 'hidden',
        userSelect: 'none'
      }}
    >
      <div
        style={{
          position: 'absolute',
          left: 0,
          top: 0,
          bottom: 0,
          width: 4,
          background: 'rgba(0,0,0,0.22)'
        }}
      />
      <div
        style={{
          fontFamily: "'Playfair Display', Georgia, serif",
          fontSize: dims.titleSize,
          fontWeight: 700,
          lineHeight: 1.15,
          textTransform: 'uppercase',
          textAlign: 'center',
          letterSpacing: '0.03em'
        }}
      >
        {book?.title || 'Book Title'}
      </div>

      <div style={{ display: 'flex', justifyContent: 'center', opacity: 0.9 }}>
        <svg width={size === 'sm' ? 26 : 40} height={size === 'sm' ? 26 : 40} viewBox="0 0 40 40">
          <circle cx="20" cy="20" r="16" fill="none" stroke={accent} strokeWidth="2.2" />
          <circle cx="20" cy="20" r="9" fill="none" stroke={fg} strokeWidth="1.6" strokeDasharray="3 2" />
          <circle cx="20" cy="20" r="3" fill={accent} />
        </svg>
      </div>

      <div
        style={{
          fontSize: dims.authorSize,
          fontWeight: 600,
          textAlign: 'center',
          letterSpacing: '0.05em',
          textTransform: 'uppercase',
          opacity: 0.9
        }}
      >
        {authorName}
      </div>
    </div>
  );
}
