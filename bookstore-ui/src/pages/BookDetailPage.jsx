import { useEffect, useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { ArrowLeft, ShoppingBag, Repeat } from 'lucide-react';
import client from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function BookDetailPage() {
  const { id } = useParams();
  const [book, setBook] = useState(null);
  const [loading, setLoading] = useState(true);
  const [rentalDays, setRentalDays] = useState(5);
  const [renting, setRenting] = useState(false);
  const { user } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  useEffect(() => {
    client
      .get(`/books/${id}`)
      .then((res) => setBook(res.data))
      .catch(() => showToast('Book not found', 'error'))
      .finally(() => setLoading(false));
  }, [id, showToast]);

  const handleAddToCart = async () => {
    if (!user) return navigate('/login');
    try {
      await client.post('/cart/items', { bookId: book.id, quantity: 1 });
      showToast(`Added "${book.title}" to cart`, 'success');
    } catch (err) {
      showToast(err.response?.data?.detail || 'Failed to add to cart', 'error');
    }
  };

  const handleRent = async (e) => {
    e.preventDefault();
    if (!user) return navigate('/login');
    setRenting(true);
    try {
      await client.post('/rentals', { bookId: book.id, days: Number(rentalDays) });
      showToast(`Rented "${book.title}" for ${rentalDays} days`, 'success');
      navigate('/rentals');
    } catch (err) {
      showToast(err.response?.data?.detail || 'Could not rent book', 'error');
    } finally {
      setRenting(false);
    }
  };

  if (loading) {
    return (
      <div className="container" style={{ maxWidth: '820px' }}>
        <div className="card">
          <div className="skeleton" style={{ height: '32px', width: '60%', marginBottom: '1rem' }} />
          <div className="skeleton" style={{ height: '18px', width: '40%', marginBottom: '1.5rem' }} />
          <div className="skeleton" style={{ height: '100px', width: '100%' }} />
        </div>
      </div>
    );
  }

  if (!book) {
    return (
      <div className="container">
        <div className="card">Book not found. <Link to="/books">Return to catalog</Link></div>
      </div>
    );
  }

  const baseRent = Number(book.rentPricePerDay || 20) * Number(rentalDays || 1);
  const rentGst = (baseRent * Number(book.gstPercentage || 5)) / 100;
  const totalRent = baseRent + rentGst;

  return (
    <div className="container" style={{ maxWidth: '860px' }}>
      <Link to="/books" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem', marginBottom: '1rem', fontSize: '0.9rem' }}>
        <ArrowLeft size={15} /> Back to catalog
      </Link>

      <div className="card" style={{ padding: '2rem' }}>
        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.75rem', flexWrap: 'wrap' }}>
          <span className={`badge ${book.condition === 'USED' ? 'badge-terracotta' : 'badge-forest'}`}>{book.condition}</span>
          {book.isClearance && <span className="badge badge-terracotta">Clearance -{book.clearanceDiscountPercent}%</span>}
          <span className="badge badge-slate">{book.quantity} in stock</span>
        </div>

        <h1 style={{ fontSize: '2.2rem', marginBottom: '0.25rem' }}>{book.title}</h1>
        <p style={{ color: 'var(--text-slate)', fontSize: '1.05rem', marginBottom: '1.5rem' }}>
          by {book.author} • {book.edition || 'Standard Edition'} {book.publishedYear ? `• ${book.publishedYear}` : ''} {book.isbn ? `• ISBN ${book.isbn}` : ''}
        </p>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: '1.25rem' }}>
          <div style={{ padding: '1.25rem', borderRadius: '8px', background: 'var(--bg-subtle)', border: '1px solid var(--border-hairline)' }}>
            <p className="label">Purchase</p>
            <div className="tabular-nums" style={{ fontSize: '1.75rem', fontWeight: 700, marginBottom: '0.25rem' }}>
              ₹{Number(book.effectivePrice).toFixed(2)}
              {Number(book.effectivePrice) < Number(book.price) && (
                <span style={{ fontSize: '1rem', textDecoration: 'line-through', color: 'var(--text-slate)', marginLeft: '0.5rem' }}>
                  ₹{Number(book.price).toFixed(2)}
                </span>
              )}
            </div>
            <p style={{ fontSize: '0.82rem', color: 'var(--text-slate)', marginBottom: '1rem' }}>
              Includes {book.gstPercentage}% GST at checkout
            </p>
            <button className="btn btn-primary" disabled={book.quantity <= 0} onClick={handleAddToCart} style={{ width: '100%' }}>
              <ShoppingBag size={15} /> Add to Cart
            </button>
          </div>

          {book.isAvailableForRent && (
            <form onSubmit={handleRent} style={{ padding: '1.25rem', borderRadius: '8px', background: 'var(--bg-subtle)', border: '1px solid var(--border-hairline)' }}>
              <p className="label">Rent This Book</p>
              <div style={{ marginBottom: '0.75rem' }}>
                <label className="label">Rental Days</label>
                <input
                  className="input tabular-nums"
                  type="number"
                  min={1}
                  max={90}
                  value={rentalDays}
                  onChange={(e) => setRentalDays(e.target.value)}
                />
              </div>
              <div className="tabular-nums" style={{ fontSize: '0.85rem', color: 'var(--text-slate)', marginBottom: '1rem' }}>
                ₹{Number(book.rentPricePerDay).toFixed(2)}/day × {rentalDays}d + {book.gstPercentage}% GST ={' '}
                <strong style={{ color: 'var(--text-ink)' }}>₹{totalRent.toFixed(2)}</strong>
              </div>
              <button className="btn btn-terracotta" type="submit" disabled={renting || book.quantity <= 0} style={{ width: '100%' }}>
                <Repeat size={15} /> {renting ? 'Renting...' : 'Rent Now'}
              </button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
}
