import React from 'react';
import { BookOpen, ShoppingCart, User, LogOut, Award, Shield } from 'lucide-react';

export default function Navbar({
  view,
  onNavigate,
  user,
  isGuest,
  cartCount,
  onOpenAuth,
  onLogout
}) {
  return (
    <header className="navbar">
      <div className="navbar-left">
        <button className="brand-btn" onClick={() => onNavigate('home')}>
          <BookOpen size={20} color="#78a9ff" />
          <span>Book Worm</span>
        </button>

        <nav className="nav-links">
          <button
            className={`nav-link ${view === 'orders' ? 'active' : ''}`}
            onClick={() => (user ? onNavigate('orders') : onOpenAuth())}
          >
            My Orders
          </button>
          <button
            className={`nav-link ${view === 'wishlist' ? 'active' : ''}`}
            onClick={() => (user ? onNavigate('wishlist') : onOpenAuth())}
          >
            My Wishlist
          </button>
          <button
            className={`nav-link ${view === 'writers' ? 'active' : ''}`}
            onClick={() => onNavigate('writers')}
          >
            My Writers
          </button>
          {user?.role === 'ADMIN' && (
            <button
              className={`nav-link ${view === 'admin' ? 'active' : ''}`}
              onClick={() => onNavigate('admin')}
            >
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                <Shield size={14} /> Admin
              </span>
            </button>
          )}
        </nav>
      </div>

      <div className="navbar-right">
        {user && (
          <div className="points-pill" title="Available Gift Points (1 pt = ₹1)">
            <Award size={13} />
            <span>{user.giftPoints ?? 0} pts</span>
          </div>
        )}

        <button
          className="icon-btn"
          onClick={() => onNavigate('cart')}
          aria-label="Shopping Cart"
        >
          <ShoppingCart size={18} />
          <span>Cart</span>
          {cartCount > 0 && <span className="cart-badge">{cartCount}</span>}
        </button>

        {user ? (
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <button
              className="icon-btn"
              onClick={() => onNavigate('profile')}
              title="Profile & Addresses"
            >
              <User size={17} />
              <span>{user.firstName}</span>
            </button>
            <button
              className="icon-btn"
              onClick={onLogout}
              title="Sign Out"
            >
              <LogOut size={16} />
            </button>
          </div>
        ) : (
          <button className="btn btn-primary btn-sm" onClick={onOpenAuth}>
            <User size={15} />
            <span>{isGuest ? 'Guest · Sign In' : 'Sign In'}</span>
          </button>
        )}
      </div>
    </header>
  );
}
