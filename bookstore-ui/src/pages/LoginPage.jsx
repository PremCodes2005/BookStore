import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const user = await login(username.trim(), password);
      showToast(`Welcome back, ${user.username}`, 'success');
      navigate('/books');
    } catch (err) {
      setError(err.response?.data?.detail || err.response?.data?.error || 'Invalid username or password');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container" style={{ maxWidth: '440px', paddingTop: '4rem' }}>
      <div className="card" style={{ padding: '2rem' }}>
        <p className="label" style={{ marginBottom: '0.25rem' }}>Member Sign In</p>
        <h1 style={{ fontSize: '1.85rem', marginBottom: '0.5rem' }}>Welcome back</h1>
        <p style={{ color: 'var(--text-slate)', fontSize: '0.9rem', marginBottom: '1.5rem' }}>
          Sign in to buy, rent, or trade in books.
        </p>

        {error && (
          <div style={{ padding: '0.7rem 0.9rem', borderRadius: '6px', background: '#FDF5F5', border: '1px solid #E2C6C6', color: 'var(--danger)', fontSize: '0.85rem', marginBottom: '1rem' }}>
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div>
            <label className="label">Username</label>
            <input className="input" value={username} onChange={(e) => setUsername(e.target.value)} required autoFocus />
          </div>
          <div>
            <label className="label">Password</label>
            <input className="input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </div>
          <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%', marginTop: '0.25rem' }}>
            {loading ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <p style={{ marginTop: '1.25rem', fontSize: '0.875rem', color: 'var(--text-slate)', textAlign: 'center' }}>
          New to The Parchment &amp; Spine? <Link to="/register">Create an account</Link>
        </p>
      </div>
    </div>
  );
}
