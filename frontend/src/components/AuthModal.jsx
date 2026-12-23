import React, { useState } from 'react';
import { X, ArrowRight, ExternalLink } from 'lucide-react';
import { apiRequest } from '../api/client';

export default function AuthModal({ open, onClose, onAuthSuccess, onContinueGuest, guestToken, notify }) {
  const [mode, setMode] = useState('login'); // 'login' | 'register' | 'forgot'
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('+91');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  if (!open) return null;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      if (mode === 'login') {
        const res = await apiRequest('/auth/login', {
          method: 'POST',
          body: JSON.stringify({ identifier, password, guestToken })
        });
        onAuthSuccess(res);
      } else if (mode === 'register') {
        const res = await apiRequest('/auth/register', {
          method: 'POST',
          body: JSON.stringify({ firstName, lastName, email, phone, password, guestToken })
        });
        onAuthSuccess(res);
      } else {
        const res = await apiRequest('/auth/forgot-password', {
          method: 'POST',
          body: JSON.stringify({ email })
        });
        notify(res.message || 'Reset instructions sent.', 'success');
        setMode('login');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (demoEmail) => {
    setMode('login');
    setIdentifier(demoEmail);
    setPassword('Password@123');
    setError('');
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <div className="auth-modal-grid">
          <div className="auth-form-pane">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
              <h2 style={{ margin: 0, fontSize: 20 }}>
                {mode === 'login' ? 'Welcome to Book Worm' : mode === 'register' ? 'Create Account' : 'Reset Password'}
              </h2>
              <button className="icon-btn" onClick={onClose} aria-label="Close modal">
                <X size={18} />
              </button>
            </div>

            {error && (
              <div style={{
                background: 'rgba(218,30,40,0.16)',
                border: '1px solid rgba(218,30,40,0.4)',
                color: '#ff8389',
                padding: '8px 12px',
                borderRadius: 4,
                fontSize: 12.5,
                marginBottom: 14
              }}>
                {error}
              </div>
            )}

            <form onSubmit={handleSubmit}>
              {mode === 'login' && (
                <>
                  <div style={{ marginBottom: 12 }}>
                    <label className="field-label">Phone Number / e-mail</label>
                    <input
                      className="input"
                      placeholder="john.smith@bookworm.com"
                      value={identifier}
                      onChange={(e) => setIdentifier(e.target.value)}
                      required
                    />
                  </div>
                  <div style={{ marginBottom: 14 }}>
                    <label className="field-label">Password</label>
                    <input
                      className="input"
                      type="password"
                      placeholder="Password"
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      required
                    />
                  </div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
                    <button
                      type="button"
                      className="btn-link"
                      style={{ background: 'none', border: 'none', color: 'var(--accent-link)', cursor: 'pointer', fontSize: 12.5, padding: 0 }}
                      onClick={() => setMode('forgot')}
                    >
                      Forgot Password?
                    </button>
                    <button type="submit" className="btn btn-primary" disabled={loading}>
                      <span>{loading ? 'Signing In...' : 'Sign In'}</span>
                      <ArrowRight size={15} />
                    </button>
                  </div>
                </>
              )}

              {mode === 'register' && (
                <>
                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10, marginBottom: 10 }}>
                    <div>
                      <label className="field-label">First Name</label>
                      <input className="input" value={firstName} onChange={(e) => setFirstName(e.target.value)} required />
                    </div>
                    <div>
                      <label className="field-label">Last Name</label>
                      <input className="input" value={lastName} onChange={(e) => setLastName(e.target.value)} required />
                    </div>
                  </div>
                  <div style={{ marginBottom: 10 }}>
                    <label className="field-label">Email</label>
                    <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
                  </div>
                  <div style={{ marginBottom: 10 }}>
                    <label className="field-label">Phone</label>
                    <input className="input" value={phone} onChange={(e) => setPhone(e.target.value)} required />
                  </div>
                  <div style={{ marginBottom: 14 }}>
                    <label className="field-label">Password (min 8 chars)</label>
                    <input className="input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} minLength={8} required />
                  </div>
                  <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
                    <span>{loading ? 'Creating...' : 'Sign Up & Get 100 Gift Points'}</span>
                    <ArrowRight size={15} />
                  </button>
                </>
              )}

              {mode === 'forgot' && (
                <>
                  <div style={{ marginBottom: 14 }}>
                    <label className="field-label">Registered Email</label>
                    <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
                  </div>
                  <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => setMode('login')}>
                      Back to Sign In
                    </button>
                    <button type="submit" className="btn btn-primary btn-sm" disabled={loading}>
                      Send Reset Link
                    </button>
                  </div>
                </>
              )}
            </form>

            <div style={{ borderTop: '1px solid var(--border-subtle)', marginTop: 18, paddingTop: 14, display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
              <div style={{ fontSize: 12.5, color: 'var(--text-secondary)' }}>
                {mode === 'login' ? (
                  <>
                    New to Book Worm?{' '}
                    <button
                      type="button"
                      onClick={() => { setMode('register'); setError(''); }}
                      style={{ background: 'none', border: 'none', color: 'var(--accent-link)', cursor: 'pointer', padding: 0, fontWeight: 600 }}
                    >
                      Sign Up Here
                    </button>
                  </>
                ) : (
                  <>
                    Already have an account?{' '}
                    <button
                      type="button"
                      onClick={() => { setMode('login'); setError(''); }}
                      style={{ background: 'none', border: 'none', color: 'var(--accent-link)', cursor: 'pointer', padding: 0, fontWeight: 600 }}
                    >
                      Sign In
                    </button>
                  </>
                )}
              </div>

              <button type="button" className="btn btn-secondary btn-sm" onClick={onContinueGuest}>
                <span>Continue as Guest</span>
                <ExternalLink size={13} />
              </button>
            </div>

            <div style={{ marginTop: 14, paddingTop: 10, borderTop: '1px dashed var(--border-subtle)', display: 'flex', gap: 8, flexWrap: 'wrap' }}>
              <span style={{ fontSize: 11, color: 'var(--text-muted)', width: '100%' }}>Quick Demo Credentials (Password@123):</span>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => fillDemo('john.smith@bookworm.com')}>
                Demo Customer
              </button>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => fillDemo('admin@bookworm.com')}>
                Demo Admin
              </button>
            </div>
          </div>

          <div className="auth-art-pane">
            <svg width="200" height="220" viewBox="0 0 220 240">
              <rect x="25" y="45" width="90" height="120" rx="6" fill="#e67e22" transform="rotate(-12 70 105)" />
              <rect x="33" y="53" width="74" height="104" rx="4" fill="#f39c12" transform="rotate(-12 70 105)" />
              <rect x="95" y="25" width="95" height="125" rx="6" fill="#2980b9" transform="rotate(8 142 87)" />
              <rect x="103" y="33" width="79" height="109" rx="4" fill="#3498db" transform="rotate(8 142 87)" />
              <path d="M40 185 Q110 155 180 185 L180 215 Q110 185 40 215 Z" fill="#f4efe6" />
              <line x1="110" y1="170" x2="110" y2="200" stroke="#c0b6a2" strokeWidth="2" />
              <circle cx="52" cy="36" r="5" fill="#f1c21b" />
              <circle cx="185" cy="155" r="4" fill="#78a9ff" />
            </svg>
            <p style={{ color: '#dbeafe', fontSize: 12.5, textAlign: 'center', marginTop: 8, maxWidth: 210 }}>
              Discover thousands of curated titles, save your wishlist, and enjoy 48-hour hassle-free cancellation.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
