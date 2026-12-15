import { useEffect, useState } from 'react';
import { RotateCcw } from 'lucide-react';
import client from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function RentalsPage() {
  const [rentals, setRentals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [sortBy, setSortBy] = useState('user');
  const [direction, setDirection] = useState('asc');
  const [statusFilter, setStatusFilter] = useState('');
  const { user, hasAuthority } = useAuth();
  const { showToast } = useToast();

  const loadRentals = () => {
    setLoading(true);
    client
      .get('/rentals', { params: { sortBy, direction, status: statusFilter || undefined } })
      .then((res) => setRentals(res.data))
      .catch(() => showToast('Failed to load rentals', 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadRentals();
  }, [sortBy, direction, statusFilter]);

  const handleReturn = async (id) => {
    try {
      const { data } = await client.post(`/rentals/${id}/return`);
      const lateMsg = Number(data.lateFee) > 0 ? ` (Late fee: ₹${Number(data.lateFee).toFixed(2)})` : '';
      showToast(`Book returned${lateMsg}`, 'success');
      loadRentals();
    } catch (err) {
      showToast(err.response?.data?.detail || 'Could not return book', 'error');
    }
  };

  return (
    <div className="container">
      <p className="label">Lending &amp; Circulation</p>
      <h1 style={{ fontSize: '2rem', marginBottom: '0.4rem' }}>Book Rentals</h1>
      <p style={{ color: 'var(--text-slate)', marginBottom: '1.5rem' }}>
        View active and returned rentals across readers, due dates, GST, and late fees.
      </p>

      <div className="card" style={{ marginBottom: '1.5rem', display: 'flex', gap: '1rem', flexWrap: 'wrap', alignItems: 'end' }}>
        <div style={{ minWidth: '170px' }}>
          <label className="label">Status</label>
          <select className="select" value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="">All</option>
            <option value="ACTIVE">Active</option>
            <option value="RETURNED">Returned</option>
          </select>
        </div>
        <div style={{ minWidth: '170px' }}>
          <label className="label">Sort By</label>
          <select className="select" value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
            <option value="user">Borrower (User)</option>
            <option value="author">Author</option>
            <option value="publishedYear">Published Year</option>
            <option value="title">Book Title</option>
          </select>
        </div>
        <div style={{ minWidth: '150px' }}>
          <label className="label">Order</label>
          <select className="select" value={direction} onChange={(e) => setDirection(e.target.value)}>
            <option value="asc">Ascending</option>
            <option value="desc">Descending</option>
          </select>
        </div>
      </div>

      {loading ? (
        <div className="card"><div className="skeleton" style={{ height: '160px' }} /></div>
      ) : rentals.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
          <h3>No rentals found</h3>
          <p style={{ color: 'var(--text-slate)', margin: 0 }}>Rent a book from the catalog to see it here.</p>
        </div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Book</th>
                <th>Borrowed By</th>
                <th>Days</th>
                <th>Due Date</th>
                <th>Total Fee (incl. GST)</th>
                <th>Late Fee</th>
                <th>Status</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {rentals.map((r) => {
                const canReturn = r.status === 'ACTIVE' && (r.borrowedBy === user?.username || hasAuthority('BOOK_UPDATE'));
                return (
                  <tr key={r.id}>
                    <td>
                      <div style={{ fontWeight: 600 }}>{r.bookTitle}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-slate)' }}>{r.author}</div>
                    </td>
                    <td><strong>{r.borrowedBy}</strong></td>
                    <td className="tabular-nums">{r.days}d</td>
                    <td className="tabular-nums">{new Date(r.dueDate).toLocaleDateString()}</td>
                    <td className="tabular-nums" style={{ fontWeight: 600 }}>₹{Number(r.totalFee).toFixed(2)}</td>
                    <td className="tabular-nums">₹{Number(r.lateFee || 0).toFixed(2)}</td>
                    <td>
                      <span className={`badge ${r.status === 'ACTIVE' ? 'badge-ochre' : 'badge-forest'}`}>{r.status}</span>
                    </td>
                    <td>
                      {canReturn && (
                        <button className="btn btn-secondary" style={{ padding: '0.35rem 0.7rem', fontSize: '0.8rem' }} onClick={() => handleReturn(r.id)}>
                          <RotateCcw size={13} /> Return
                        </button>
                      )}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
