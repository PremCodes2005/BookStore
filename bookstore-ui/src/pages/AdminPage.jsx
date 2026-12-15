import { useEffect, useState } from 'react';
import { FileDown, Sparkles, Check, X, Trash2 } from 'lucide-react';
import client, { downloadPdf } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function AdminPage() {
  const { hasAuthority } = useAuth();
  const { showToast } = useToast();

  const canCreate = hasAuthority('BOOK_CREATE');
  const canUpdate = hasAuthority('BOOK_UPDATE');
  const canDelete = hasAuthority('BOOK_DELETE');
  const canApproveSell = hasAuthority('SELL_APPROVE');
  const canViewDashboard = hasAuthority('SALES_DASHBOARD_READ');
  const canExportReport = hasAuthority('REPORT_EXPORT');

  const [dashboard, setDashboard] = useState(null);
  const [books, setBooks] = useState([]);
  const [sellRequests, setSellRequests] = useState([]);
  const [newBook, setNewBook] = useState({
    title: '',
    author: '',
    price: '',
    quantity: 1,
    publishedYear: 2024,
    edition: '1st Edition',
    isbn: '',
    condition: 'NEW',
    usedDiscountPercent: 0,
    gstPercentage: 5,
    rentPricePerDay: 20,
  });

  const loadData = () => {
    if (canViewDashboard) {
      client.get('/sales/dashboard').then((res) => setDashboard(res.data)).catch(() => {});
    }
    if (canCreate || canUpdate || canDelete) {
      client.get('/books').then((res) => setBooks(res.data)).catch(() => {});
    }
    if (canApproveSell) {
      client.get('/sell-requests').then((res) => setSellRequests(res.data)).catch(() => {});
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleCreateBook = async (e) => {
    e.preventDefault();
    try {
      await client.post('/books', {
        ...newBook,
        price: Number(newBook.price),
        quantity: Number(newBook.quantity),
        publishedYear: Number(newBook.publishedYear),
        usedDiscountPercent: Number(newBook.usedDiscountPercent),
        gstPercentage: Number(newBook.gstPercentage),
        rentPricePerDay: Number(newBook.rentPricePerDay),
      });
      showToast('Book saved to inventory', 'success');
      setNewBook({ ...newBook, title: '', author: '', price: '', isbn: '' });
      loadData();
    } catch (err) {
      showToast(err.response?.data?.detail || 'Failed to create book', 'error');
    }
  };

  const handleEvaluateClearance = async () => {
    try {
      const { data } = await client.post('/books/clearance/evaluate');
      showToast(`Clearance evaluation complete: ${data.flaggedCount} book(s) flagged`, 'success');
      loadData();
    } catch {
      showToast('Clearance evaluation failed', 'error');
    }
  };

  const handleDeleteBook = async (id) => {
    try {
      await client.delete(`/books/${id}`);
      showToast('Book deleted', 'info');
      loadData();
    } catch {
      showToast('Could not delete book', 'error');
    }
  };

  const handleSellAction = async (id, action) => {
    try {
      await client.post(`/sell-requests/${id}/${action}`);
      showToast(`Sell request ${action}d`, 'success');
      loadData();
    } catch (err) {
      showToast(err.response?.data?.detail || 'Action failed', 'error');
    }
  };

  const handleExportPdf = async () => {
    try {
      await downloadPdf('/reports/sales/pdf', 'sales-gst-summary.pdf');
      showToast('Downloaded sales-gst-summary.pdf', 'success');
    } catch {
      showToast('Failed to export PDF report', 'error');
    }
  };

  return (
    <div className="container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.5rem' }}>
        <div>
          <p className="label">Staff &amp; Admin Workspace</p>
          <h1 style={{ fontSize: '2rem', margin: 0 }}>Operations &amp; Analytics</h1>
        </div>
        <div style={{ display: 'flex', gap: '0.6rem', flexWrap: 'wrap' }}>
          {canUpdate && (
            <button className="btn btn-terracotta" onClick={handleEvaluateClearance}>
              <Sparkles size={15} /> Run Clearance Evaluation
            </button>
          )}
          {canExportReport && (
            <button className="btn btn-primary" onClick={handleExportPdf}>
              <FileDown size={15} /> Download Sales &amp; GST Report (PDF)
            </button>
          )}
        </div>
      </div>

      {/* Sales Dashboard */}
      {canViewDashboard && dashboard && (
        <div style={{ marginBottom: '2rem' }}>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem', marginBottom: '1.25rem' }}>
            {[
              ['Total Revenue', `₹${Number(dashboard.totalRevenue).toFixed(2)}`],
              ['Buy Revenue', `₹${Number(dashboard.totalBuyRevenue).toFixed(2)}`],
              ['Rental Revenue', `₹${Number(dashboard.totalRentalRevenue).toFixed(2)}`],
              ['Total GST Collected', `₹${Number(dashboard.totalGstCollected).toFixed(2)}`],
              ['Clearance Stock', `${dashboard.clearanceStockCount} titles`],
              ['Active Rentals', `${dashboard.activeRentals}`],
            ].map(([label, val]) => (
              <div key={label} className="card">
                <div className="label">{label}</div>
                <div className="tabular-nums" style={{ fontSize: '1.5rem', fontWeight: 700 }}>{val}</div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Sell Request Approvals */}
      {canApproveSell && (
        <div style={{ marginBottom: '2rem' }}>
          <h2 style={{ fontSize: '1.4rem', marginBottom: '0.75rem' }}>Trade-In Approvals</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Seller</th>
                  <th>Book</th>
                  <th>Condition</th>
                  <th>Asking Price</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {sellRequests.map((r) => (
                  <tr key={r.id}>
                    <td>{r.sellerUsername}</td>
                    <td><strong>{r.title}</strong> <span style={{ color: 'var(--text-slate)' }}>by {r.author}</span></td>
                    <td><span className="badge badge-terracotta">{r.condition}</span></td>
                    <td className="tabular-nums">₹{Number(r.askingPrice).toFixed(2)}</td>
                    <td><span className={`badge ${r.status === 'APPROVED' ? 'badge-forest' : r.status === 'REJECTED' ? 'badge-terracotta' : 'badge-ochre'}`}>{r.status}</span></td>
                    <td>
                      {r.status === 'PENDING' && (
                        <div style={{ display: 'flex', gap: '0.4rem' }}>
                          <button className="btn btn-primary" style={{ padding: '0.3rem 0.6rem', fontSize: '0.78rem' }} onClick={() => handleSellAction(r.id, 'approve')}>
                            <Check size={13} /> Approve
                          </button>
                          <button className="btn btn-danger" style={{ padding: '0.3rem 0.6rem', fontSize: '0.78rem' }} onClick={() => handleSellAction(r.id, 'reject')}>
                            <X size={13} /> Reject
                          </button>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Inventory Management */}
      {canCreate && (
        <div className="card" style={{ marginBottom: '2rem' }}>
          <h2 style={{ fontSize: '1.4rem', marginBottom: '1rem' }}>Add Book / Edition to Inventory</h2>
          <form onSubmit={handleCreateBook} style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(170px, 1fr))', gap: '0.85rem', alignItems: 'end' }}>
            <div><label className="label">Title</label><input className="input" value={newBook.title} onChange={(e) => setNewBook({ ...newBook, title: e.target.value })} required /></div>
            <div><label className="label">Author</label><input className="input" value={newBook.author} onChange={(e) => setNewBook({ ...newBook, author: e.target.value })} required /></div>
            <div><label className="label">Price (₹)</label><input className="input tabular-nums" type="number" step="0.01" value={newBook.price} onChange={(e) => setNewBook({ ...newBook, price: e.target.value })} required /></div>
            <div><label className="label">Qty</label><input className="input tabular-nums" type="number" value={newBook.quantity} onChange={(e) => setNewBook({ ...newBook, quantity: e.target.value })} required /></div>
            <div><label className="label">Year</label><input className="input tabular-nums" type="number" value={newBook.publishedYear} onChange={(e) => setNewBook({ ...newBook, publishedYear: e.target.value })} /></div>
            <div><label className="label">Edition</label><input className="input" value={newBook.edition} onChange={(e) => setNewBook({ ...newBook, edition: e.target.value })} /></div>
            <div><label className="label">ISBN</label><input className="input" value={newBook.isbn} onChange={(e) => setNewBook({ ...newBook, isbn: e.target.value })} /></div>
            <div>
              <label className="label">Condition</label>
              <select className="select" value={newBook.condition} onChange={(e) => setNewBook({ ...newBook, condition: e.target.value })}>
                <option value="NEW">NEW</option>
                <option value="USED">USED</option>
              </select>
            </div>
            <button className="btn btn-primary" type="submit">Save Book</button>
          </form>
        </div>
      )}

      {canDelete && books.length > 0 && (
        <div>
          <h2 style={{ fontSize: '1.4rem', marginBottom: '0.75rem' }}>Inventory List</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Title</th>
                  <th>Author</th>
                  <th>Condition</th>
                  <th>Effective Price</th>
                  <th>Stock</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {books.map((b) => (
                  <tr key={b.id}>
                    <td><strong>{b.title}</strong></td>
                    <td>{b.author}</td>
                    <td><span className="badge badge-slate">{b.condition}</span></td>
                    <td className="tabular-nums">₹{Number(b.effectivePrice).toFixed(2)}</td>
                    <td className="tabular-nums">{b.quantity}</td>
                    <td>
                      <button className="btn btn-danger" style={{ padding: '0.3rem 0.6rem' }} onClick={() => handleDeleteBook(b.id)}>
                        <Trash2 size={14} />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
