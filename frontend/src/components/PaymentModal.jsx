import React, { useState } from 'react';
import { ArrowRight, CheckCircle2, X } from 'lucide-react';
import BookCover from './BookCover';

export default function PaymentModal({
  open,
  pendingCheckout,
  confirmedOrder,
  onClose,
  onCompletePayment,
  onContinueShopping,
  onViewOrders
}) {
  const [method, setMethod] = useState('CREDIT_CARD');
  const [cardNumber, setCardNumber] = useState('4111-2222-3333-4444');
  const [cardHolderName, setCardHolderName] = useState('');
  const [cvv, setCvv] = useState('123');
  const [expiry, setExpiry] = useState('12/2028');
  const [upiId, setUpiId] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  if (!open) return null;

  const handlePay = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await onCompletePayment({
        paymentMethod: method,
        cardNumber: method === 'CREDIT_CARD' || method === 'DEBIT_CARD' ? cardNumber : null,
        cardHolderName: method === 'CREDIT_CARD' || method === 'DEBIT_CARD' ? cardHolderName : null,
        cvv: method === 'CREDIT_CARD' || method === 'DEBIT_CARD' ? cvv : null,
        expiry: method === 'CREDIT_CARD' || method === 'DEBIT_CARD' ? expiry : null,
        upiId: method === 'UPI' ? upiId : null
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  if (confirmedOrder) {
    return (
      <div className="modal-backdrop">
        <div className="modal-card" style={{ maxWidth: 660, padding: 28, textAlign: 'center' }}>
          <div style={{ display: 'flex', justifyContent: 'center', marginBottom: 12 }}>
            <CheckCircle2 size={44} color="#24a148" />
          </div>
          <h2 style={{ margin: '0 0 6px', fontSize: 19 }}>
            Your purchase of the following reads is successful
          </h2>
          <div style={{ fontSize: 12.5, color: 'var(--text-secondary)', marginBottom: 18 }}>
            Order #{confirmedOrder.orderNumber} · Total Paid ₹{Number(confirmedOrder.totalAmount).toFixed(2)}
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: 12, textAlign: 'left', marginBottom: 22 }}>
            {confirmedOrder.items?.map((item) => (
              <div key={item.bookId} className="book-card" style={{ padding: 10 }}>
                <BookCover
                  book={{ title: item.bookTitle, authorName: item.authorName }}
                  size="sm"
                />
                <div className="book-card-body">
                  <div style={{ fontWeight: 600, fontSize: 13.5 }}>{item.bookTitle}</div>
                  <div style={{ fontSize: 12, color: 'var(--accent-link)' }}>By {item.authorName}</div>
                  <div style={{ fontSize: 12, color: 'var(--text-secondary)', marginTop: 4 }}>
                    Qty {item.quantity} · ₹{Number(item.lineTotal).toFixed(0)}
                  </div>
                  {confirmedOrder.shipment && (
                    <div style={{ fontSize: 11, color: '#6fdc8c', marginTop: 4 }}>
                      {confirmedOrder.shipment.formattedDeliveryDate}
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>

          <div style={{ display: 'flex', justifyContent: 'center', gap: 12 }}>
            <button className="btn btn-secondary" onClick={onViewOrders}>
              View My Orders
            </button>
            <button className="btn btn-primary" onClick={onContinueShopping}>
              <span>Continue your Shopping</span>
              <ArrowRight size={15} />
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" style={{ maxWidth: 660 }} onClick={(e) => e.stopPropagation()}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '16px 20px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 20 }}>
            <h2 style={{ margin: 0, fontSize: 18 }}>Complete Payment</h2>
            <span style={{ fontSize: 15, fontWeight: 700, color: '#fff' }}>
              Payable Amount: ₹{Number(pendingCheckout?.payableAmount || 0).toFixed(2)}
            </span>
          </div>
          <button className="icon-btn" onClick={onClose}>
            <X size={18} />
          </button>
        </div>

        <form onSubmit={handlePay}>
          <div className="payment-tabs">
            <div className="payment-method-list">
              {[
                { id: 'CREDIT_CARD', label: 'Credit Card' },
                { id: 'DEBIT_CARD', label: 'Debit Card' },
                { id: 'UPI', label: 'UPI' },
                { id: 'WALLET', label: 'Wallet' }
              ].map((m) => (
                <button
                  key={m.id}
                  type="button"
                  className={`payment-method-btn ${method === m.id ? 'active' : ''}`}
                  onClick={() => { setMethod(m.id); setError(''); }}
                >
                  {m.label}
                </button>
              ))}
            </div>

            <div style={{ padding: 20 }}>
              {error && (
                <div style={{
                  background: 'rgba(218,30,40,0.16)',
                  border: '1px solid rgba(218,30,40,0.4)',
                  color: '#ff8389',
                  padding: '8px 12px',
                  borderRadius: 4,
                  fontSize: 12.5,
                  marginBottom: 12
                }}>
                  {error}
                </div>
              )}

              {(method === 'CREDIT_CARD' || method === 'DEBIT_CARD') && (
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
                  <div>
                    <label className="field-label">Card Number</label>
                    <input
                      className="input"
                      value={cardNumber}
                      onChange={(e) => setCardNumber(e.target.value)}
                      required
                    />
                  </div>
                  <div>
                    <label className="field-label">Name on Card</label>
                    <input
                      className="input"
                      placeholder="John Smith"
                      value={cardHolderName}
                      onChange={(e) => setCardHolderName(e.target.value)}
                      required
                    />
                  </div>
                  <div>
                    <label className="field-label">CVV</label>
                    <input
                      className="input"
                      type="password"
                      maxLength={4}
                      value={cvv}
                      onChange={(e) => setCvv(e.target.value)}
                      required
                    />
                  </div>
                  <div>
                    <label className="field-label">Date of Expiry</label>
                    <input
                      className="input"
                      placeholder="MM/YYYY"
                      value={expiry}
                      onChange={(e) => setExpiry(e.target.value)}
                      required
                    />
                  </div>
                </div>
              )}

              {method === 'UPI' && (
                <div>
                  <label className="field-label">UPI ID</label>
                  <input
                    className="input"
                    placeholder="name@upi"
                    value={upiId}
                    onChange={(e) => setUpiId(e.target.value)}
                    required
                  />
                </div>
              )}

              {method === 'WALLET' && (
                <p style={{ margin: 0, fontSize: 13.5, color: 'var(--text-secondary)', lineHeight: 1.5 }}>
                  Complete instant settlement using your BookWorm Wallet balance.
                </p>
              )}

              <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: 20 }}>
                <button type="submit" className="btn btn-primary" disabled={loading}>
                  <span>{loading ? 'Processing...' : 'Pay Now'}</span>
                  <ArrowRight size={15} />
                </button>
              </div>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
}
