import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  apiRequest,
  clearAuthSession,
  getAuthToken,
  getGuestToken,
  getStoredUser,
  setAuthSession
} from './api/client';
import Navbar from './components/Navbar';
import AuthModal from './components/AuthModal';
import CatalogView from './components/CatalogView';
import BookDetailView from './components/BookDetailView';
import CartCheckoutView from './components/CartCheckoutView';
import PaymentModal from './components/PaymentModal';
import OrdersView from './components/OrdersView';
import WishlistView from './components/WishlistView';
import WritersView from './components/WritersView';
import { AdminView, ProfileView } from './components/ProfileAdminView';

export default function App() {
  const [view, setView] = useState('home'); // home | detail | cart | orders | wishlist | writers | profile | admin
  const [user, setUser] = useState(() => getStoredUser());
  const [guestToken, setGuestToken] = useState(() => getGuestToken());
  const [authModalOpen, setAuthModalOpen] = useState(() => !getAuthToken() && !getGuestToken());

  const [categories, setCategories] = useState([]);
  const [authors, setAuthors] = useState([]);
  const [recommendedBooks, setRecommendedBooks] = useState([]);
  const [bestsellerBooks, setBestsellerBooks] = useState([]);
  const [newLaunchBooks, setNewLaunchBooks] = useState([]);
  const [filteredBooks, setFilteredBooks] = useState([]);
  const [loadingCatalog, setLoadingCatalog] = useState(true);

  const [selectedCategory, setSelectedCategory] = useState('all');
  const [searchQuery, setSearchQuery] = useState('');
  const [language, setLanguage] = useState('');
  const [format, setFormat] = useState('');
  const [priceRange, setPriceRange] = useState('');
  const [sortBy, setSortBy] = useState('relevance');

  const [selectedBookDetail, setSelectedBookDetail] = useState(null);
  const [selectedAuthorDetail, setSelectedAuthorDetail] = useState(null);
  const [cart, setCart] = useState({ itemCount: 0, items: [], subtotalAmount: 0, taxAmount: 0, shippingAmount: 0, discountAmount: 0, totalAmount: 0 });
  const [wishlist, setWishlist] = useState({ items: [] });
  const [orders, setOrders] = useState([]);
  const [addresses, setAddresses] = useState([]);
  const [wallet, setWallet] = useState(null);

  const [paymentModalOpen, setPaymentModalOpen] = useState(false);
  const [pendingCheckout, setPendingCheckout] = useState(null);
  const [confirmedOrder, setConfirmedOrder] = useState(null);

  const [toast, setToast] = useState(null);

  const notify = useCallback((message, type = 'info') => {
    setToast({ message, type });
    setTimeout(() => setToast(null), 3500);
  }, []);

  const ensureGuestSession = useCallback(async () => {
    if (getAuthToken() || getGuestToken()) return getGuestToken();
    try {
      const res = await apiRequest('/auth/guest', { method: 'POST' });
      localStorage.setItem('bw_guest_token', res.guestToken);
      setGuestToken(res.guestToken);
      return res.guestToken;
    } catch {
      return null;
    }
  }, []);

  const refreshCart = useCallback(async () => {
    if (!getAuthToken() && !getGuestToken()) return;
    try {
      const data = await apiRequest('/cart');
      setCart(data);
    } catch {
      // Ignore if session not established yet
    }
  }, []);

  const refreshUserData = useCallback(async () => {
    if (!getAuthToken()) return;
    try {
      const [profile, wl, addrList, walletRes, orderPage] = await Promise.all([
        apiRequest('/users/me'),
        apiRequest('/wishlist'),
        apiRequest('/users/me/addresses'),
        apiRequest('/users/me/wallet'),
        apiRequest('/orders?size=20')
      ]);
      setUser(profile);
      localStorage.setItem('bw_user', JSON.stringify(profile));
      setWishlist(wl);
      setAddresses(addrList);
      setWallet(walletRes);
      setOrders(orderPage.content || []);
    } catch {
      // Token may be expired
    }
  }, []);

  const loadHomeCatalog = useCallback(async () => {
    setLoadingCatalog(true);
    try {
      const [cats, auths, rec, best, launches] = await Promise.all([
        apiRequest('/categories'),
        apiRequest('/authors?size=50'),
        apiRequest('/recommendations?limit=6'),
        apiRequest('/books?section=BESTSELLER&size=6'),
        apiRequest('/books?section=NEW_LAUNCH&size=6')
      ]);
      setCategories(cats);
      setAuthors(auths.content || []);
      setRecommendedBooks(rec);
      setBestsellerBooks(best.content || []);
      setNewLaunchBooks(launches.content || []);
    } catch (err) {
      notify(err.message, 'error');
    } finally {
      setLoadingCatalog(false);
    }
  }, [notify]);

  useEffect(() => {
    loadHomeCatalog();
    refreshCart();
    refreshUserData();
  }, [loadHomeCatalog, refreshCart, refreshUserData]);

  const hasActiveFilters = useMemo(() => {
    return (
      selectedCategory !== 'all' ||
      searchQuery.trim() !== '' ||
      language !== '' ||
      format !== '' ||
      priceRange !== '' ||
      sortBy !== 'relevance'
    );
  }, [selectedCategory, searchQuery, language, format, priceRange, sortBy]);

  useEffect(() => {
    if (!hasActiveFilters) return;
    const params = new URLSearchParams();
    if (searchQuery.trim()) params.set('q', searchQuery.trim());
    if (selectedCategory !== 'all') params.set('category', selectedCategory);
    if (language) params.set('language', language);
    if (format) params.set('format', format);
    if (priceRange) {
      const [min, max] = priceRange.split('-');
      if (min) params.set('minPrice', min);
      if (max) params.set('maxPrice', max);
    }
    if (sortBy === 'price-asc') {
      params.set('sortBy', 'price');
      params.set('sortDir', 'asc');
    } else if (sortBy === 'price-desc') {
      params.set('sortBy', 'price');
      params.set('sortDir', 'desc');
    } else if (sortBy === 'rating') {
      params.set('sortBy', 'averageRating');
    } else if (sortBy === 'bestsellers') {
      params.set('section', 'BESTSELLER');
    } else if (sortBy === 'newest') {
      params.set('section', 'NEW_LAUNCH');
    }
    params.set('size', '24');

    apiRequest(`/books?${params.toString()}`)
      .then((res) => setFilteredBooks(res.content || []))
      .catch((err) => notify(err.message, 'error'));
  }, [hasActiveFilters, selectedCategory, searchQuery, language, format, priceRange, sortBy, notify]);

  const wishlistBookIds = useMemo(() => {
    return new Set((wishlist?.items || []).map((i) => i.id));
  }, [wishlist]);

  const handleAuthSuccess = async (authRes) => {
    setAuthSession(authRes);
    localStorage.removeItem('bw_guest_token');
    setGuestToken(null);
    setUser(authRes.user);
    setAuthModalOpen(false);
    notify(`Welcome, ${authRes.user.firstName}!`, 'success');
    await Promise.all([refreshCart(), refreshUserData(), loadHomeCatalog()]);
  };

  const handleContinueGuest = async () => {
    await ensureGuestSession();
    setAuthModalOpen(false);
    await refreshCart();
  };

  const handleLogout = () => {
    clearAuthSession();
    setUser(null);
    setWishlist({ items: [] });
    setOrders([]);
    setAddresses([]);
    setWallet(null);
    setCart({ itemCount: 0, items: [], subtotalAmount: 0, taxAmount: 0, shippingAmount: 0, discountAmount: 0, totalAmount: 0 });
    setView('home');
    setAuthModalOpen(true);
  };

  const handleSelectBook = async (bookId) => {
    try {
      const detail = await apiRequest(`/books/${bookId}`);
      setSelectedBookDetail(detail);
      setView('detail');
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleSelectAuthor = async (authorId) => {
    try {
      const detail = await apiRequest(`/authors/${authorId}`);
      setSelectedAuthorDetail(detail);
      setView('writers');
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleAddToCart = async (bookId) => {
    if (!getAuthToken() && !getGuestToken()) {
      await ensureGuestSession();
    }
    try {
      const updated = await apiRequest('/cart/items', {
        method: 'POST',
        body: JSON.stringify({ bookId, quantity: 1 })
      });
      setCart(updated);
      notify('Added book to your shopping cart', 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleUpdateQty = async (bookId, quantity) => {
    try {
      const updated = await apiRequest(`/cart/items/${bookId}`, {
        method: 'PATCH',
        body: JSON.stringify({ quantity: Math.max(0, quantity) })
      });
      setCart(updated);
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleRemoveCartItem = async (bookId) => {
    try {
      const updated = await apiRequest(`/cart/items/${bookId}`, { method: 'DELETE' });
      setCart(updated);
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleApplyCoupon = async (couponCode) => {
    try {
      const updated = await apiRequest('/cart/coupon', {
        method: 'POST',
        body: JSON.stringify({ couponCode })
      });
      setCart(updated);
      notify(`Coupon ${couponCode.toUpperCase()} applied!`, 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleRemoveCoupon = async () => {
    try {
      const updated = await apiRequest('/cart/coupon', { method: 'DELETE' });
      setCart(updated);
      notify('Coupon removed', 'info');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleToggleWishlist = async (bookId) => {
    if (!user) {
      setAuthModalOpen(true);
      return;
    }
    try {
      const updated = wishlistBookIds.has(bookId)
        ? await apiRequest(`/wishlist/items/${bookId}`, { method: 'DELETE' })
        : await apiRequest('/wishlist/items', {
            method: 'POST',
            body: JSON.stringify({ bookId })
          });
      setWishlist(updated);
      notify(wishlistBookIds.has(bookId) ? 'Removed from wishlist' : 'Saved to wishlist', 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleMoveToCart = async (bookId) => {
    try {
      const updatedCart = await apiRequest(`/wishlist/items/${bookId}/move-to-cart`, { method: 'POST' });
      setCart(updatedCart);
      const wl = await apiRequest('/wishlist');
      setWishlist(wl);
      notify('Moved item to shopping cart', 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleSubmitReview = async (bookId, payload) => {
    try {
      await apiRequest(`/books/${bookId}/reviews`, {
        method: 'POST',
        body: JSON.stringify(payload)
      });
      const refreshed = await apiRequest(`/books/${bookId}`);
      setSelectedBookDetail(refreshed);
      notify('Review submitted!', 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleDeleteReview = async (bookId, reviewId) => {
    try {
      await apiRequest(`/reviews/${reviewId}`, { method: 'DELETE' });
      const refreshed = await apiRequest(`/books/${bookId}`);
      setSelectedBookDetail(refreshed);
      notify('Review deleted', 'info');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleProceedToPay = (checkoutData) => {
    setPendingCheckout(checkoutData);
    setConfirmedOrder(null);
    setPaymentModalOpen(true);
  };

  const handleCompletePayment = async (paymentPayload) => {
    const order = await apiRequest('/orders/checkout', {
      method: 'POST',
      body: JSON.stringify({
        savedAddressId: pendingCheckout.savedAddressId,
        address: pendingCheckout.address,
        couponCode: pendingCheckout.couponCode,
        redeemGiftPoints: pendingCheckout.redeemGiftPoints
      })
    });

    await apiRequest('/payments', {
      method: 'POST',
      body: JSON.stringify({
        orderId: order.id,
        ...paymentPayload
      })
    });

    const fullOrder = await apiRequest(`/orders/${order.id}`);
    setConfirmedOrder(fullOrder);
    await Promise.all([refreshCart(), refreshUserData(), loadHomeCatalog()]);
  };

  const handleBuyAgain = async (orderId) => {
    try {
      const updated = await apiRequest(`/orders/${orderId}/buy-again`, { method: 'POST' });
      setCart(updated);
      setView('cart');
      notify('Items added back to your cart!', 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleCancelOrder = async (orderId) => {
    try {
      await apiRequest(`/orders/${orderId}/cancel`, {
        method: 'POST',
        body: JSON.stringify({ reason: 'Cancelled by customer within 48 hours' })
      });
      await refreshUserData();
      notify('Order cancelled and refund initiated', 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleReturnOrder = async (orderId) => {
    try {
      await apiRequest(`/orders/${orderId}/return`, {
        method: 'POST',
        body: JSON.stringify({ reason: 'Customer return requested' })
      });
      await refreshUserData();
      notify('Return pickup requested', 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleSearchAuthors = async (q) => {
    try {
      const res = await apiRequest(`/authors?q=${encodeURIComponent(q)}&size=50`);
      setAuthors(res.content || []);
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleAddAddress = async (addrForm) => {
    try {
      await apiRequest('/users/me/addresses', {
        method: 'POST',
        body: JSON.stringify(addrForm)
      });
      await refreshUserData();
      notify('Address saved', 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleDeleteAddress = async (addressId) => {
    try {
      await apiRequest(`/users/me/addresses/${addressId}`, { method: 'DELETE' });
      await refreshUserData();
      notify('Address deleted', 'info');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  const handleAdminCreateBook = async (payload) => {
    try {
      await apiRequest('/books', {
        method: 'POST',
        body: JSON.stringify(payload)
      });
      await loadHomeCatalog();
      notify('Book published to catalog!', 'success');
    } catch (err) {
      notify(err.message, 'error');
    }
  };

  return (
    <div>
      <Navbar
        view={view}
        onNavigate={(next) => {
          if (next === 'writers') setSelectedAuthorDetail(null);
          setView(next);
        }}
        user={user}
        isGuest={!user && Boolean(guestToken)}
        cartCount={cart?.itemCount || 0}
        onOpenAuth={() => setAuthModalOpen(true)}
        onLogout={handleLogout}
      />

      {view === 'home' && (
        <CatalogView
          categories={categories}
          selectedCategory={selectedCategory}
          onSelectCategory={(slug) => setSelectedCategory(slug)}
          searchQuery={searchQuery}
          onSearchChange={setSearchQuery}
          language={language}
          onLanguageChange={setLanguage}
          format={format}
          onFormatChange={setFormat}
          priceRange={priceRange}
          onPriceRangeChange={setPriceRange}
          sortBy={sortBy}
          onSortChange={setSortBy}
          recommendedBooks={recommendedBooks}
          bestsellerBooks={bestsellerBooks}
          newLaunchBooks={newLaunchBooks}
          filteredBooks={filteredBooks}
          hasActiveFilters={hasActiveFilters}
          onClearFilters={() => {
            setSelectedCategory('all');
            setSearchQuery('');
            setLanguage('');
            setFormat('');
            setPriceRange('');
            setSortBy('relevance');
          }}
          onSelectBook={handleSelectBook}
          onSelectAuthor={handleSelectAuthor}
          onAddToCart={handleAddToCart}
          onToggleWishlist={handleToggleWishlist}
          wishlistBookIds={wishlistBookIds}
          loading={loadingCatalog}
        />
      )}

      {view === 'detail' && (
        <BookDetailView
          book={selectedBookDetail}
          user={user}
          onBackHome={() => setView('home')}
          onSelectCategory={(slug) => {
            setSelectedCategory(slug);
            setView('home');
          }}
          onSelectAuthor={handleSelectAuthor}
          onSelectBook={handleSelectBook}
          onAddToCart={handleAddToCart}
          onToggleWishlist={handleToggleWishlist}
          isWishlisted={selectedBookDetail ? wishlistBookIds.has(selectedBookDetail.id) : false}
          onSubmitReview={handleSubmitReview}
          onDeleteReview={handleDeleteReview}
          onOpenAuth={() => setAuthModalOpen(true)}
        />
      )}

      {view === 'cart' && (
        <CartCheckoutView
          cart={cart}
          user={user}
          savedAddresses={addresses}
          onBackHome={() => setView('home')}
          onUpdateQty={handleUpdateQty}
          onRemoveItem={handleRemoveCartItem}
          onApplyCoupon={handleApplyCoupon}
          onRemoveCoupon={handleRemoveCoupon}
          onProceedToPay={handleProceedToPay}
          onOpenAuth={() => setAuthModalOpen(true)}
        />
      )}

      {view === 'orders' && (
        <OrdersView
          orders={orders}
          onBackHome={() => setView('home')}
          onBuyAgain={handleBuyAgain}
          onCancelOrder={handleCancelOrder}
          onReturnOrder={handleReturnOrder}
          onSelectBook={handleSelectBook}
        />
      )}

      {view === 'wishlist' && (
        <WishlistView
          wishlist={wishlist}
          onBackHome={() => setView('home')}
          onSelectBook={handleSelectBook}
          onMoveToCart={handleMoveToCart}
          onRemoveFromWishlist={handleToggleWishlist}
        />
      )}

      {view === 'writers' && (
        <WritersView
          authors={authors}
          selectedAuthorDetail={selectedAuthorDetail}
          onSelectAuthor={handleSelectAuthor}
          onClearAuthor={() => setSelectedAuthorDetail(null)}
          onSearchAuthors={handleSearchAuthors}
          onBackHome={() => setView('home')}
          onSelectBook={handleSelectBook}
          onSelectCategory={(slug) => {
            setSelectedCategory(slug);
            setView('home');
          }}
          onAddToCart={handleAddToCart}
          onToggleWishlist={handleToggleWishlist}
          wishlistBookIds={wishlistBookIds}
        />
      )}

      {view === 'profile' && user && (
        <ProfileView
          user={user}
          addresses={addresses}
          wallet={wallet}
          onBackHome={() => setView('home')}
          onAddAddress={handleAddAddress}
          onDeleteAddress={handleDeleteAddress}
        />
      )}

      {view === 'admin' && user?.role === 'ADMIN' && (
        <AdminView
          categories={categories}
          authors={authors}
          onCreateBook={handleAdminCreateBook}
          onBackHome={() => setView('home')}
        />
      )}

      <AuthModal
        open={authModalOpen}
        onClose={() => setAuthModalOpen(false)}
        onAuthSuccess={handleAuthSuccess}
        onContinueGuest={handleContinueGuest}
        guestToken={guestToken}
        notify={notify}
      />

      <PaymentModal
        open={paymentModalOpen}
        pendingCheckout={pendingCheckout}
        confirmedOrder={confirmedOrder}
        onClose={() => setPaymentModalOpen(false)}
        onCompletePayment={handleCompletePayment}
        onContinueShopping={() => {
          setPaymentModalOpen(false);
          setConfirmedOrder(null);
          setView('home');
        }}
        onViewOrders={() => {
          setPaymentModalOpen(false);
          setConfirmedOrder(null);
          setView('orders');
        }}
      />

      {toast && <div className={`toast ${toast.type}`}>{toast.message}</div>}
    </div>
  );
}
