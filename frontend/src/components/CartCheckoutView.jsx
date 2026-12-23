import React, { useEffect, useState } from 'react';
import { Minus, Plus, Trash2, ArrowRight } from 'lucide-react';
import BookCover from './BookCover';

export default function CartCheckoutView({
  cart,
  user,
  savedAddresses,
  onBackHome,
  onUpdateQty,
  onRemoveItem,
  onApplyCoupon,
  onRemoveCoupon,
  onProceedToPay,
  onOpenAuth
}) {
  const [useSavedAddress, setUseSavedAddress] = useState(false);
  const [selectedAddressId, setSelectedAddressId] = useState('');
  const [couponInput, setCouponInput] = useState('');
  const [redeemPoints, setRedeemPoints] = useState(0);
  const [address, setAddress] = useState({
    firstName: user?.firstName || '',
    lastName: user?.lastName || '',
    addressLine: '',
    email: user?.email || '',
    city: '',
    pinCode: '',
    phone: user?.phone || '+91',
    state: '',
    country: 'India'
  });

  useEffect(() => {
    if (savedAddresses?.length > 0 && !selectedAddressId) {
      const def = savedAddresses.find((a) => a.isDefault) || savedAddresses[0];
      setSelectedAddressId(def.id);
    }
  }, [savedAddresses, selectedAddressId]);

  useEffect(() => {
    if (useSavedAddress && selectedAddressId) {
      const found = savedAddresses.find((a) => a.id === selectedAddressId);
      if (found) {
        setAddress({
          firstName: found.firstName,
          lastName: found.lastName,
          addressLine: found.addressLine,
          email: found.email,
          city: found.city,
          pinCode: found.pinCode,
          phone: found.phone,
          state: found.state,
          country: found.country
        });
      }
    }
  }, [useSavedAddress, selectedAddressId, savedAddresses]);

  const items = cart?.items || [];
  const maxPoints = user ? Math.min(user.giftPoints || 0, Math.floor(Number(cart?.totalAmount || 0))) : 0;
  const finalTotal = Math.max(0, Number(cart?.totalAmount || 0) - Number(redeemPoints || 0));

  const handlePaySubmit = (e) => {
    e.preventDefault();
    if (!user) {
      onOpenAuth();
      return;
    }
    onProceedToPay({
      savedAddressId: useSavedAddress && selectedAddressId ? selectedAddressId : null,
      address: useSavedAddress ? null : { ...address, isDefault: false },
      couponCode: cart?.appliedCouponCode || null,
      redeemGiftPoints: Number(redeemPoints || 0),
      payableAmount: finalTotal
    });
  };

  return (
    <div className="page-shell">
      <div className="breadcrumb">
        <button onClick={onBackHome}>Home</button>
        <span>/</span>
        <span style={{ color: 'var(--text-primary)' }}>Shopping Cart & Checkout</span>
      </div>

      <h1 style={{ margin: '0 0 18px', fontSize: 22 }}>Shopping Cart</h1>

      {items.length === 0 ? (
        <div className="panel-card" style={{ textAlign: 'center', padding: 48 }}>
          <p style={{ color: 'var(--text-secondary)', marginBottom: 16 }}>
            Your shopping cart is empty. Explore curated books to get started!
          </p>
          <button className="btn btn-primary" onClick={onBackHome}>
            Browse Books
          </button>
        </div>
      ) : (
        <div className="checkout-grid">
          <div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 14, marginBottom: 24 }}>
              {items.map((item) => (
                <div key={item.bookId} className="book-card" style={{ alignItems: 'center' }}>
                  <BookCover
                    book={{
                      title: item.title,
                      authorName: item.authorName,
                      coverThemeColor: item.coverThemeColor
                    }}
                    size="md"
                  />
                  <div className="book-card-body">
                    <h3 className="book-title">{item.title}</h3>
                    <div className="book-author">By {item.authorName}</div>
                    <p className="book-desc">{item.shortDescription}</p>
                    <div className="book-meta">{item.format}</div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
                      <div>
                        <div className="price-tag">₹{Number(item.unitPrice).toFixed(0)}</div>
                        <div className="delivery-label">{item.deliveryEstimateLabel}</div>
                      </div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                        <button
                          className="btn btn-secondary btn-sm"
                          onClick={() => onUpdateQty(item.bookId, item.quantity - 1)}
                        >
                          <Minus size={13} />
                        </button>
                        <span style={{ minWidth: 22, textAlign: 'center', fontWeight: 600 }}>
                          {item.quantity}
                        </span>
                        <button
                          className="btn btn-secondary btn-sm"
                          onClick={() => onUpdateQty(item.bookId, item.quantity + 1)}
                        >
                          <Plus size={13} />
                        </button>
                        <button
                          className="btn btn-ghost btn-sm"
                          onClick={() => onRemoveItem(item.bookId)}
                          title="Remove item"
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>

            <form id="checkout-address-form" onSubmit={handlePaySubmit} className="panel-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14, flexWrap: 'wrap', gap: 10 }}>
                <h2 style={{ margin: 0, fontSize: 17 }}>Address</h2>
                {user && savedAddresses?.length > 0 && (
                  <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 13, cursor: 'pointer' }}>
                    <input
                      type="checkbox"
                      checked={useSavedAddress}
                      onChange={(e) => setUseSavedAddress(e.target.checked)}
                    />
                    <span>Use Saved Address</span>
                  </label>
                )}
              </div>

              {useSavedAddress && savedAddresses?.length > 0 && (
                <div style={{ marginBottom: 14 }}>
                  <label className="field-label">Select Saved Address</label>
                  <select
                    className="select"
                    value={selectedAddressId}
                    onChange={(e) => setSelectedAddressId(e.target.value)}
                  >
                    {savedAddresses.map((addr) => (
                      <option key={addr.id} value={addr.id}>
                        {addr.firstName} {addr.lastName} — {addr.addressLine}, {addr.city} ({addr.pinCode})
                      </option>
                    ))}
                  </select>
                </div>
              )}

              <div className="address-grid">
                <div>
                  <label className="field-label">First Name</label>
                  <input
                    className="input"
                    value={address.firstName}
                    onChange={(e) => setAddress({ ...address, firstName: e.target.value })}
                    required={!useSavedAddress}
                    disabled={useSavedAddress}
                  />
                </div>
                <div>
                  <label className="field-label">Last Name</label>
                  <input
                    className="input"
                    value={address.lastName}
                    onChange={(e) => setAddress({ ...address, lastName: e.target.value })}
                    required={!useSavedAddress}
                    disabled={useSavedAddress}
                  />
                </div>
                <div>
                  <label className="field-label">Address</label>
                  <input
                    className="input"
                    placeholder="Street / Apartment"
                    value={address.addressLine}
                    onChange={(e) => setAddress({ ...address, addressLine: e.target.value })}
                    required={!useSavedAddress}
                    disabled={useSavedAddress}
                  />
                </div>
                <div>
                  <label className="field-label">e-mail</label>
                  <input
                    className="input"
                    type="email"
                    value={address.email}
                    onChange={(e) => setAddress({ ...address, email: e.target.value })}
                    required={!useSavedAddress}
                    disabled={useSavedAddress}
                  />
                </div>
                <div>
                  <label className="field-label">City</label>
                  <input
                    className="input"
                    value={address.city}
                    onChange={(e) => setAddress({ ...address, city: e.target.value })}
                    required={!useSavedAddress}
                    disabled={useSavedAddress}
                  />
                </div>
                <div>
                  <label className="field-label">Pin</label>
                  <input
                    className="input"
                    placeholder="560001"
                    value={address.pinCode}
                    onChange={(e) => setAddress({ ...address, pinCode: e.target.value })}
                    required={!useSavedAddress}
                    disabled={useSavedAddress}
                  />
                </div>
                <div>
                  <label className="field-label">Phone Number</label>
                  <input
                    className="input"
                    value={address.phone}
                    onChange={(e) => setAddress({ ...address, phone: e.target.value })}
                    required={!useSavedAddress}
                    disabled={useSavedAddress}
                  />
                </div>
                <div>
                  <label className="field-label">State</label>
                  <input
                    className="input"
                    value={address.state}
                    onChange={(e) => setAddress({ ...address, state: e.target.value })}
                    required={!useSavedAddress}
                    disabled={useSavedAddress}
                  />
                </div>
                <div>
                  <label className="field-label">Country</label>
                  <input
                    className="input"
                    value={address.country}
                    onChange={(e) => setAddress({ ...address, country: e.target.value })}
                    required={!useSavedAddress}
                    disabled={useSavedAddress}
                  />
                </div>
              </div>
            </form>
          </div>

          <aside className="summary-card">
            <div className="summary-art">
              <svg width="88" height="120" viewBox="0 0 100 130">
                <rect x="12" y="15" width="42" height="58" rx="4" fill="#e67e22" transform="rotate(-12 33 44)" />
                <rect x="44" y="26" width="44" height="60" rx="4" fill="#2980b9" transform="rotate(9 66 56)" />
                <path d="M12 96 Q50 82 88 96 L88 114 Q50 100 12 114 Z" fill="#f4efe6" />
              </svg>
            </div>

            <div className="summary-body">
              <h2 style={{ margin: '0 0 14px', fontSize: 17 }}>Grand Total</h2>
              <div className="summary-line">
                <span>Price ({cart.itemCount} items)</span>
                <span>₹{Number(cart.subtotalAmount).toFixed(2)}</span>
              </div>
              <div className="summary-line">
                <span>Tax</span>
                <span>₹{Number(cart.taxAmount).toFixed(2)}</span>
              </div>
              <div className="summary-line">
                <span>Delivery Charges</span>
                <span>{Number(cart.shippingAmount) === 0 ? 'Free' : `₹${Number(cart.shippingAmount).toFixed(2)}`}</span>
              </div>

              <div style={{ display: 'flex', gap: 6, margin: '12px 0' }}>
                <input
                  className="input"
                  placeholder="Apply Coupon (BOOK100)"
                  value={couponInput}
                  onChange={(e) => setCouponInput(e.target.value)}
                />
                {cart.appliedCouponCode ? (
                  <button type="button" className="btn btn-ghost btn-sm" onClick={onRemoveCoupon}>
                    Remove
                  </button>
                ) : (
                  <button
                    type="button"
                    className="btn btn-primary btn-sm"
                    onClick={() => couponInput && onApplyCoupon(couponInput)}
                  >
                    Apply
                  </button>
                )}
              </div>

              {user && maxPoints > 0 && (
                <div style={{ marginBottom: 10 }}>
                  <label className="field-label">
                    Redeem Gift Points (Available: {user.giftPoints} pts)
                  </label>
                  <input
                    type="number"
                    className="input"
                    min={0}
                    max={maxPoints}
                    value={redeemPoints}
                    onChange={(e) => setRedeemPoints(Math.min(maxPoints, Math.max(0, Number(e.target.value))))}
                  />
                </div>
              )}

              <div className="summary-line">
                <span>Discount</span>
                <span style={{ color: '#6fdc8c' }}>
                  -₹{(Number(cart.discountAmount) + Number(redeemPoints || 0)).toFixed(2)}
                </span>
              </div>

              <div className="summary-total">
                <span>Total Amount</span>
                <span>₹{finalTotal.toFixed(2)}</span>
              </div>

              <button
                type="submit"
                form="checkout-address-form"
                className="btn btn-primary"
                style={{ width: '100%', marginTop: 14 }}
              >
                <span>{user ? 'Pay Now' : 'Sign In to Pay'}</span>
                <ArrowRight size={15} />
              </button>
            </div>
          </aside>
        </div>
      )}
    </div>
  );
}
