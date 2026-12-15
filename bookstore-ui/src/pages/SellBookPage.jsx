import { useEffect, useState } from 'react';
import client from '../api/client';
import { useToast } from '../context/ToastContext';

export default function SellBookPage() {
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [form, setForm] = useState({ title: '', author: '', isbn: '', condition: 'USED', askingPrice: '' });
  const [submitting, setSubmitting] = useState(false);
  const { showToast } = useToast();

  const loadRequests = () => {
    setLoading(true);
    client
      .get('/sell-requests')
      .then((res) => setRequests(res.data))
      .catch(() => showToast('Failed to load sell requests', 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadRequests();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await client.post('/sell-requests', {
        ...form,
        askingPrice: Number(form.askingPrice),
      });
      showToast('Sell request submitted for review', 'success');
      setForm({ title: '', author: '', isbn: '', condition: 'USED', askingPrice: '' });
      loadRequests();
    } catch (err) {
      showToast(err.response?.data?.detail || 'Submission failed', 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="container" style={{ maxWidth: '960px' }}>
      <p className="label">Trade-In Program</p>
      <h1 style={{ fontSize: '2rem', marginBottom: '0.4rem' }}>Sell Your Book to the Store</h1>
      <p style={{ color: 'var(--text-slate)', marginBottom: '1.5rem' }}>
        Submit a used copy for store review. Approved books are added to our used catalog.
      </p>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '1.5rem', alignItems: 'start' }}>
        <form className="card" onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem' }}>
          <h3 style={{ marginBottom: '0.25rem' }}>Submit a Book</h3>
          <div>
            <label className="label">Title</label>
            <input className="input" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          </div>
          <div>
            <label className="label">Author</label>
            <input className="input" value={form.author} onChange={(e) => setForm({ ...form, author: e.target.value })} required />
          </div>
          <div>
            <label className="label">ISBN (optional)</label>
            <input className="input" value={form.isbn} onChange={(e) => setForm({ ...form, isbn: e.target.value })} />
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
            <div>
              <label className="label">Condition</label>
              <select className="select" value={form.condition} onChange={(e) => setForm({ ...form, condition: e.target.value })}>
                <option value="USED">USED</option>
                <option value="NEW">NEW</option>
              </select>
            </div>
            <div>
              <label className="label">Asking Price (₹)</label>
              <input className="input tabular-nums" type="number" step="0.01" min="1" value={form.askingPrice} onChange={(e) => setForm({ ...form, askingPrice: e.target.value })} required />
            </div>
          </div>
          <button className="btn btn-primary" type="submit" disabled={submitting}>
            {submitting ? 'Submitting...' : 'Submit Sell Request'}
          </button>
        </form>

        <div>
          <h3 style={{ marginBottom: '0.75rem' }}>Your Submissions</h3>
          {loading ? (
            <div className="card"><div className="skeleton" style={{ height: '120px' }} /></div>
          ) : requests.length === 0 ? (
            <div className="card" style={{ color: 'var(--text-slate)' }}>No sell requests submitted yet.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Book</th>
                    <th>Asking</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {requests.map((r) => (
                    <tr key={r.id}>
                      <td>
                        <div style={{ fontWeight: 600 }}>{r.title}</div>
                        <div style={{ fontSize: '0.8rem', color: 'var(--text-slate)' }}>{r.author}</div>
                      </td>
                      <td className="tabular-nums">₹{Number(r.askingPrice).toFixed(2)}</td>
                      <td>
                        <span className={`badge ${r.status === 'APPROVED' ? 'badge-forest' : r.status === 'REJECTED' ? 'badge-terracotta' : 'badge-ochre'}`}>
                          {r.status}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
