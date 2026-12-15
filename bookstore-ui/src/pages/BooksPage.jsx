import { useEffect, useState, useMemo } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Search, ShoppingBag, Repeat } from 'lucide-react';
import client from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function BooksPage() {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [conditionFilter, setConditionFilter] = useState('ALL');
  const [clearanceOnly, setClearanceOnly] = useState(false);
  const [rentableOnly, setRentableOnly] = useState(false);
  const [sortBy, setSortBy] = useState('title');
  const [direction, setDirection] = useState('asc');
  const { user } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  useEffect(() => {
    let active = true;
    setLoading(true);
    client
      .get('/books', { params: { sortBy, direction } })
      .then((res) => {
        if (active) setBooks(res.data);
      })
      .catch(() => showToast('Failed to load catalog', 'error'))
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [sortBy, direction, showToast]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return books.filter((b) => {
      if (q && !b.title.toLowerCase().includes(q) && !b.author.toLowerCase().includes(q) && !(b.isbn || '').toLowerCase().includes(q)) {
        return false;
      }
      if (conditionFilter !== 'ALL' && b.condition !== conditionFilter) return false;
      if (clearanceOnly && !b.isClearance) return false;
      if (rentableOnly && !b.isAvailableForRent) return false;
      return true;
    });
  }, [books, search, conditionFilter, clearanceOnly, rentableOnly]);

  const handleAddToCart = async (book) => {
    if (!user) {
      navigate('/login');
      return;
    }
    try {
      await client.post('/cart/items', { bookId: book.id, quantity: 1 });
      showToast(`Added "${book.title}" to cart`, 'success');
    } catch (err) {
      showToast(err.response?.data?.detail || 'Could not add to cart', 'error');
    }
  };

  return (
    <div className="container">
      <div style={{ marginBottom: '1.75rem', borderBottom: '1px solid var(--border-hairline)', paddingBottom: '1.25rem' }}>
        <p className="label" style={{ marginBottom: '0.25rem' }}>Curated Collection</p>
        <h1 style={{ fontSize: '2.1rem', marginBottom: '0.4rem' }}>Bookstore Catalog</h1>
        <p style={{ color: 'var(--text-slate)', margin: 0 }}>
          Browse new editions, discounted used copies, clearance finds, and rentable titles.
        </p>
      </div>

      {/* Filters */}
      <div className="card" style={{ marginBottom: '1.5rem', display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '0.85rem', alignItems: 'end' }}>
        <div style={{ gridColumn: 'span 2' }}>
          <label className="label">Search</label>
          <div style={{ position: 'relative' }}>
            <Search size={15} style={{ position: 'absolute', left: '0.7rem', top: '0.68rem', color: 'var(--text-slate)' }} />
            <input
              className="input"
              style={{ paddingLeft: '2.1rem' }}
              placeholder="Title, author, or ISBN..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>
        <div>
          <label className="label">Condition</label>
          <select className="select" value={conditionFilter} onChange={(e) => setConditionFilter(e.target.value)}>
            <option value="ALL">All Conditions</option>
            <option value="NEW">New</option>
            <option value="USED">Used</option>
          </select>
        </div>
        <div>
          <label className="label">Sort By</label>
          <select className="select" value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
            <option value="title">Title (Name)</option>
            <option value="author">Author</option>
            <option value="publishedYear">Published Year</option>
          </select>
        </div>
        <div>
          <label className="label">Order</label>
          <select className="select" value={direction} onChange={(e) => setDirection(e.target.value)}>
            <option value="asc">Ascending</option>
            <option value="desc">Descending</option>
          </select>
        </div>
        <div style={{ display: 'flex', gap: '1rem', alignItems: 'center', paddingBottom: '0.35rem' }}>
          <label style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem', fontSize: '0.85rem', cursor: 'pointer' }}>
            <input type="checkbox" checked={clearanceOnly} onChange={(e) => setClearanceOnly(e.target.checked)} />
            Clearance
          </label>
          <label style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem', fontSize: '0.85rem', cursor: 'pointer' }}>
            <input type="checkbox" checked={rentableOnly} onChange={(e) => setRentableOnly(e.target.checked)} />
            Rentable
          </label>
        </div>
      </div>

      {/* Grid */}
      {loading ? (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '1.25rem' }}>
          {[1, 2, 3, 4, 5, 6].map((n) => (
            <div key={n} className="card">
              <div className="skeleton" style={{ height: '20px', width: '40%', marginBottom: '0.75rem' }} />
              <div className="skeleton" style={{ height: '28px', width: '85%', marginBottom: '0.5rem' }} />
              <div className="skeleton" style={{ height: '16px', width: '60%', marginBottom: '1.25rem' }} />
              <div className="skeleton" style={{ height: '36px', width: '100%' }} />
            </div>
          ))}
        </div>
      ) : filtered.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
          <h3 style={{ marginBottom: '0.4rem' }}>No matching books found</h3>
          <p style={{ color: 'var(--text-slate)', margin: 0 }}>Try adjusting your search or filter criteria.</p>
        </div>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(285px, 1fr))', gap: '1.25rem' }}>
          {filtered.map((book) => {
            const hasDiscount = Number(book.effectivePrice) < Number(book.price);
            return (
              <div key={book.id} className="card" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', gap: '1rem' }}>
                <div>
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap', marginBottom: '0.6rem' }}>
                    <span className={`badge ${book.condition === 'USED' ? 'badge-terracotta' : 'badge-forest'}`}>
                      {book.condition || 'NEW'}
                    </span>
                    {book.isClearance && (
                      <span className="badge badge-terracotta">
                        Clearance -{book.clearanceDiscountPercent}%
                      </span>
                    )}
                    {book.isAvailableForRent && (
                      <span className="badge badge-ochre">
                        Rent ₹{book.rentPricePerDay}/day
                      </span>
                    )}
                  </div>

                  <Link to={`/books/${book.id}`} style={{ color: 'var(--text-ink)', textDecoration: 'none' }}>
                    <h3 style={{ fontSize: '1.25rem', marginBottom: '0.2rem' }}>{book.title}</h3>
                  </Link>
                  <p style={{ color: 'var(--text-slate)', fontSize: '0.9rem', margin: '0 0 0.5rem' }}>
                    by {book.author} {book.publishedYear ? `(${book.publishedYear})` : ''}
                  </p>
                  <p style={{ fontSize: '0.78rem', color: 'var(--text-slate)', margin: 0 }}>
                    {book.edition || 'Standard'} {book.isbn ? `• ISBN ${book.isbn}` : ''}
                  </p>
                </div>

                <div>
                  <div style={{ display: 'flex', alignItems: 'baseline', justifyContent: 'space-between', marginBottom: '0.75rem', paddingTop: '0.75rem', borderTop: '1px solid var(--border-hairline)' }}>
                    <div className="tabular-nums">
                      <span style={{ fontSize: '1.25rem', fontWeight: 700, color: 'var(--text-ink)' }}>
                        ₹{Number(book.effectivePrice).toFixed(2)}
                      </span>
                      {hasDiscount && (
                        <span style={{ marginLeft: '0.5rem', textDecoration: 'line-through', color: 'var(--text-slate)', fontSize: '0.85rem' }}>
                          ₹{Number(book.price).toFixed(2)}
                        </span>
                      )}
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-slate)' }}>
                        +{book.gstPercentage}% GST
                      </div>
                    </div>
                    <span className={`badge ${book.quantity > 0 ? 'badge-slate' : 'badge-terracotta'}`}>
                      {book.quantity > 0 ? `${book.quantity} in stock` : 'Out of stock'}
                    </span>
                  </div>

                  <div style={{ display: 'flex', gap: '0.5rem' }}>
                    <button
                      className="btn btn-primary"
                      style={{ flex: 1 }}
                      disabled={book.quantity <= 0}
                      onClick={() => handleAddToCart(book)}
                    >
                      <ShoppingBag size={14} />
                      Add to Cart
                    </button>
                    {book.isAvailableForRent && book.quantity > 0 && (
                      <Link to={`/books/${book.id}`} className="btn btn-secondary">
                        <Repeat size={14} />
                        Rent
                      </Link>
                    )}
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
