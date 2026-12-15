import { Link, useLocation, useNavigate } from 'react-router-dom';
import { BookOpen, ShoppingBag, Repeat, Tag, ShieldCheck, LogOut, User } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout, hasAnyAuthority } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  const isStaff = hasAnyAuthority([
    'BOOK_CREATE',
    'BOOK_UPDATE',
    'BOOK_DELETE',
    'SELL_APPROVE',
    'SALES_DASHBOARD_READ',
    'REPORT_EXPORT',
  ]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const navLink = (to, label, Icon) => {
    const active = location.pathname.startsWith(to);
    return (
      <Link
        to={to}
        style={{
          display: 'inline-flex',
          alignItems: 'center',
          gap: '0.35rem',
          padding: '0.4rem 0.7rem',
          borderRadius: '6px',
          fontSize: '0.875rem',
          fontWeight: active ? 600 : 500,
          color: active ? 'var(--accent-forest)' : 'var(--text-slate)',
          background: active ? '#E9F1EE' : 'transparent',
          textDecoration: 'none',
        }}
      >
        <Icon size={15} />
        {label}
      </Link>
    );
  };

  return (
    <header
      style={{
        background: 'var(--bg-surface)',
        borderBottom: '1px solid var(--border-hairline)',
        position: 'sticky',
        top: 0,
        zIndex: 50,
      }}
    >
      <div
        className="container"
        style={{
          padding: '0.85rem 1.5rem',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: '1rem',
          flexWrap: 'wrap',
        }}
      >
        <Link
          to="/books"
          className="font-serif"
          style={{
            fontSize: '1.35rem',
            fontWeight: 600,
            color: 'var(--text-ink)',
            textDecoration: 'none',
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem',
          }}
        >
          <BookOpen size={20} color="var(--accent-forest)" />
          The Parchment &amp; Spine
        </Link>

        <nav style={{ display: 'flex', alignItems: 'center', gap: '0.25rem', flexWrap: 'wrap' }}>
          {navLink('/books', 'Catalog', BookOpen)}
          {user && navLink('/cart', 'Cart', ShoppingBag)}
          {user && navLink('/orders', 'Orders', ShoppingBag)}
          {user && navLink('/rentals', 'Rentals', Repeat)}
          {user && navLink('/sell', 'Sell Book', Tag)}
          {isStaff && navLink('/admin', 'Staff Workspace', ShieldCheck)}
        </nav>

        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          {user ? (
            <>
              <span style={{ fontSize: '0.85rem', color: 'var(--text-slate)', display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}>
                <User size={14} />
                <strong style={{ color: 'var(--text-ink)' }}>{user.username}</strong>
              </span>
              <button className="btn btn-secondary" onClick={handleLogout} style={{ padding: '0.35rem 0.7rem', fontSize: '0.8rem' }}>
                <LogOut size={14} />
                Sign out
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-secondary" style={{ padding: '0.4rem 0.85rem' }}>
                Sign in
              </Link>
              <Link to="/register" className="btn btn-primary" style={{ padding: '0.4rem 0.85rem' }}>
                Join
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
