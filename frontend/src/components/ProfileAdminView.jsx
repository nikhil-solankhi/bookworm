import React, { useState } from 'react';
import { Trash2, Plus } from 'lucide-react';

export function ProfileView({
  user,
  addresses,
  wallet,
  onBackHome,
  onAddAddress,
  onDeleteAddress
}) {
  const [form, setForm] = useState({
    firstName: user?.firstName || '',
    lastName: user?.lastName || '',
    email: user?.email || '',
    phone: user?.phone || '+91',
    addressLine: '',
    city: '',
    state: '',
    pinCode: '',
    country: 'India',
    isDefault: true
  });

  const handleAdd = async (e) => {
    e.preventDefault();
    await onAddAddress(form);
    setForm({ ...form, addressLine: '', city: '', state: '', pinCode: '' });
  };

  return (
    <div className="page-shell">
      <div className="breadcrumb">
        <button onClick={onBackHome}>Home</button>
        <span>/</span>
        <span style={{ color: 'var(--text-primary)' }}>Profile & Wallet</span>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20 }}>
        <div className="panel-card" style={{ marginTop: 0 }}>
          <h2 style={{ margin: '0 0 12px', fontSize: 18 }}>Account Profile</h2>
          <div style={{ fontSize: 14, lineHeight: 1.8 }}>
            <div><strong>Name:</strong> {user.firstName} {user.lastName}</div>
            <div><strong>Email:</strong> {user.email}</div>
            <div><strong>Phone:</strong> {user.phone || 'Not set'}</div>
            <div><strong>Role:</strong> {user.role}</div>
          </div>

          <h3 style={{ margin: '20px 0 10px', fontSize: 16 }}>
            Gift Points Wallet ({wallet?.giftPoints ?? user.giftPoints} pts = ₹{wallet?.pointsValueInr ?? user.giftPoints})
          </h3>
          {wallet?.transactions?.length === 0 ? (
            <div style={{ fontSize: 12.5, color: 'var(--text-muted)' }}>No wallet transactions yet.</div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              {wallet?.transactions?.slice(0, 8).map((tx) => (
                <div
                  key={tx.id}
                  style={{
                    background: 'var(--bg-elevated)',
                    padding: '8px 12px',
                    borderRadius: 4,
                    display: 'flex',
                    justifyContent: 'space-between',
                    fontSize: 12.5
                  }}
                >
                  <span>{tx.description}</span>
                  <strong style={{ color: tx.points >= 0 ? '#6fdc8c' : '#ff8389' }}>
                    {tx.points >= 0 ? `+${tx.points}` : tx.points} pts
                  </strong>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="panel-card" style={{ marginTop: 0 }}>
          <h2 style={{ margin: '0 0 12px', fontSize: 18 }}>Saved Delivery Addresses</h2>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginBottom: 18 }}>
            {addresses.map((addr) => (
              <div
                key={addr.id}
                style={{
                  background: 'var(--bg-elevated)',
                  padding: '10px 12px',
                  borderRadius: 4,
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center'
                }}
              >
                <div style={{ fontSize: 12.5 }}>
                  <strong>{addr.firstName} {addr.lastName}</strong> {addr.isDefault && <span className="badge badge-blue">Default</span>}
                  <div style={{ color: 'var(--text-secondary)', marginTop: 2 }}>
                    {addr.addressLine}, {addr.city}, {addr.state} - {addr.pinCode}
                  </div>
                </div>
                <button className="btn btn-ghost btn-sm" onClick={() => onDeleteAddress(addr.id)}>
                  <Trash2 size={13} />
                </button>
              </div>
            ))}
          </div>

          <h3 style={{ margin: '0 0 10px', fontSize: 15 }}>Add New Address</h3>
          <form onSubmit={handleAdd} style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
            <input className="input" placeholder="Address Line" value={form.addressLine} onChange={(e) => setForm({ ...form, addressLine: e.target.value })} required style={{ gridColumn: '1 / -1' }} />
            <input className="input" placeholder="City" value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} required />
            <input className="input" placeholder="State" value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })} required />
            <input className="input" placeholder="PIN Code" value={form.pinCode} onChange={(e) => setForm({ ...form, pinCode: e.target.value })} required />
            <input className="input" placeholder="Country" value={form.country} onChange={(e) => setForm({ ...form, country: e.target.value })} required />
            <button type="submit" className="btn btn-primary btn-sm" style={{ gridColumn: '1 / -1' }}>
              <Plus size={14} /> <span>Save Address</span>
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

export function AdminView({ categories, authors, onCreateBook, onBackHome }) {
  const [form, setForm] = useState({
    isbn: `978${Date.now().toString().slice(-10)}`,
    title: '',
    shortDescription: '',
    fullDescription: '',
    price: 299,
    format: 'PAPERBACK',
    language: 'English',
    pageCount: 220,
    stockQuantity: 50,
    deliveryDays: 4,
    isBestseller: false,
    isNewLaunch: true,
    isRecommended: true,
    coverThemeColor: '#1b365d',
    authorIds: authors?.[0]?.id ? [authors[0].id] : [],
    categoryIds: categories?.[0]?.id ? [categories[0].id] : []
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    await onCreateBook({
      ...form,
      price: Number(form.price),
      pageCount: Number(form.pageCount),
      stockQuantity: Number(form.stockQuantity),
      deliveryDays: Number(form.deliveryDays)
    });
    setForm({
      ...form,
      isbn: `978${Date.now().toString().slice(-10)}`,
      title: '',
      shortDescription: '',
      fullDescription: ''
    });
  };

  return (
    <div className="page-shell">
      <div className="breadcrumb">
        <button onClick={onBackHome}>Home</button>
        <span>/</span>
        <span style={{ color: 'var(--text-primary)' }}>Catalog Administration</span>
      </div>

      <div className="panel-card" style={{ marginTop: 0, maxWidth: 780 }}>
        <h1 style={{ margin: '0 0 16px', fontSize: 20 }}>Add New Book to Catalog</h1>
        <form onSubmit={handleSubmit} style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
          <div>
            <label className="field-label">ISBN</label>
            <input className="input" value={form.isbn} onChange={(e) => setForm({ ...form, isbn: e.target.value })} required />
          </div>
          <div>
            <label className="field-label">Title</label>
            <input className="input" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          </div>
          <div style={{ gridColumn: '1 / -1' }}>
            <label className="field-label">Short Description</label>
            <input className="input" value={form.shortDescription} onChange={(e) => setForm({ ...form, shortDescription: e.target.value })} required />
          </div>
          <div>
            <label className="field-label">Price (₹)</label>
            <input className="input" type="number" min="1" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} required />
          </div>
          <div>
            <label className="field-label">Format</label>
            <select className="select" value={form.format} onChange={(e) => setForm({ ...form, format: e.target.value })}>
              <option value="PAPERBACK">Paperback</option>
              <option value="HARDCOVER">Hard Cover</option>
              <option value="EBOOK">eBook</option>
            </select>
          </div>
          <div>
            <label className="field-label">Author</label>
            <select
              className="select"
              value={form.authorIds[0] || ''}
              onChange={(e) => setForm({ ...form, authorIds: e.target.value ? [e.target.value] : [] })}
            >
              {authors.map((a) => (
                <option key={a.id} value={a.id}>{a.name}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="field-label">Category</label>
            <select
              className="select"
              value={form.categoryIds[0] || ''}
              onChange={(e) => setForm({ ...form, categoryIds: e.target.value ? [e.target.value] : [] })}
            >
              {categories.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="field-label">Cover Accent Color</label>
            <input className="input" type="color" value={form.coverThemeColor} onChange={(e) => setForm({ ...form, coverThemeColor: e.target.value })} style={{ height: 38 }} />
          </div>
          <div>
            <label className="field-label">Stock Quantity</label>
            <input className="input" type="number" min="0" value={form.stockQuantity} onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })} required />
          </div>
          <div style={{ gridColumn: '1 / -1', display: 'flex', justifyContent: 'flex-end', marginTop: 8 }}>
            <button type="submit" className="btn btn-primary">
              <Plus size={15} /> <span>Publish Book</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
