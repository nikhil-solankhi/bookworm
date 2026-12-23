import React, { useState } from 'react';
import { RefreshCw, XCircle, RotateCcw, Truck } from 'lucide-react';
import BookCover from './BookCover';

function statusBadge(status) {
  switch (status) {
    case 'CONFIRMED':
    case 'DELIVERED':
      return 'badge badge-green';
    case 'SHIPPED':
    case 'PROCESSING':
      return 'badge badge-blue';
    case 'CANCELLED':
    case 'REFUNDED':
    case 'PAYMENT_FAILED':
      return 'badge badge-red';
    default:
      return 'badge badge-gold';
  }
}

export default function OrdersView({
  orders,
  onBackHome,
  onBuyAgain,
  onCancelOrder,
  onReturnOrder,
  onSelectBook
}) {
  const [busyId, setBusyId] = useState(null);

  const handleAction = async (id, fn) => {
    setBusyId(id);
    try {
      await fn();
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="page-shell">
      <div className="breadcrumb">
        <button onClick={onBackHome}>Home</button>
        <span>/</span>
        <span style={{ color: 'var(--text-primary)' }}>My Orders</span>
      </div>

      <h1 style={{ margin: '0 0 18px', fontSize: 22 }}>My Orders</h1>

      {orders.length === 0 ? (
        <div className="panel-card" style={{ textAlign: 'center', padding: 48 }}>
          <p style={{ color: 'var(--text-secondary)', marginBottom: 14 }}>
            You haven&apos;t placed any orders yet.
          </p>
          <button className="btn btn-primary" onClick={onBackHome}>
            Start Shopping
          </button>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
          {orders.map((order) => (
            <div key={order.id} className="panel-card" style={{ marginTop: 0 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10, paddingBottom: 12, borderBottom: '1px solid var(--border-subtle)' }}>
                <div>
                  <strong style={{ fontSize: 15 }}>Order #{order.orderNumber}</strong>
                  <div style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 2 }}>
                    Placed on {new Date(order.placedAt).toLocaleString()}
                    {order.payment && ` · Paid via ${order.payment.paymentMethod} (${order.payment.maskedAccount})`}
                  </div>
                </div>
                <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                  <span className={statusBadge(order.status)}>{order.status}</span>
                  <strong style={{ fontSize: 16 }}>₹{Number(order.totalAmount).toFixed(2)}</strong>
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(260px, 1fr))', gap: 12, marginTop: 14 }}>
                {order.items?.map((item) => (
                  <div
                    key={item.bookId}
                    style={{
                      display: 'flex',
                      gap: 10,
                      background: 'var(--bg-elevated)',
                      padding: 10,
                      borderRadius: 4,
                      alignItems: 'center'
                    }}
                  >
                    <BookCover
                      book={{ title: item.bookTitle, authorName: item.authorName }}
                      size="sm"
                      onClick={() => onSelectBook(item.bookId)}
                    />
                    <div>
                      <div
                        style={{ fontWeight: 600, fontSize: 13.5, cursor: 'pointer' }}
                        onClick={() => onSelectBook(item.bookId)}
                      >
                        {item.bookTitle}
                      </div>
                      <div style={{ fontSize: 12, color: 'var(--text-secondary)' }}>By {item.authorName}</div>
                      <div style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 4 }}>
                        Qty {item.quantity} × ₹{Number(item.unitPrice).toFixed(0)}
                      </div>
                    </div>
                  </div>
                ))}
              </div>

              {order.shipment && (
                <div style={{
                  marginTop: 14,
                  background: 'var(--bg-elevated)',
                  padding: '10px 14px',
                  borderRadius: 4,
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  flexWrap: 'wrap',
                  gap: 10,
                  fontSize: 12.5
                }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    <Truck size={15} color="#78a9ff" />
                    <span>
                      <strong>{order.shipment.carrier}</strong> · Tracking: <code>{order.shipment.trackingNumber}</code> · Status: <strong>{order.shipment.status}</strong>
                    </span>
                  </div>
                  <span style={{ color: '#6fdc8c' }}>{order.shipment.formattedDeliveryDate}</span>
                </div>
              )}

              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10, marginTop: 14 }}>
                <div style={{ fontSize: 12, color: 'var(--text-muted)' }}>
                  {order.canCancel
                    ? `Eligible for 48-hr cancellation until ${new Date(order.cancellableUntil).toLocaleString()}`
                    : `Cancellation window closed or order finalized`}
                </div>

                <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                  <button
                    className="btn btn-primary btn-sm"
                    disabled={busyId === order.id}
                    onClick={() => handleAction(order.id, () => onBuyAgain(order.id))}
                  >
                    <RefreshCw size={13} />
                    <span>Buy It Again</span>
                  </button>

                  {order.canCancel && (
                    <button
                      className="btn btn-danger btn-sm"
                      disabled={busyId === order.id}
                      onClick={() => handleAction(order.id, () => onCancelOrder(order.id))}
                    >
                      <XCircle size={13} />
                      <span>Cancel Order (48h)</span>
                    </button>
                  )}

                  {order.status === 'DELIVERED' && (
                    <button
                      className="btn btn-secondary btn-sm"
                      disabled={busyId === order.id}
                      onClick={() => handleAction(order.id, () => onReturnOrder(order.id))}
                    >
                      <RotateCcw size={13} />
                      <span>Return Order</span>
                    </button>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
