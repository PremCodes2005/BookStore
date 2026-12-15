import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Trash2, CheckCircle } from 'lucide-react';
import client from '../api/client';
import { useToast } from '../context/ToastContext';

export default function CartPage() {
  const [cart, setCart] = useState(null);
  const [loading, setLoading] = useState(true);
  const [checkingOut, setCheckingOut] = useState(false);
  const { showToast } = useToast();
  const navigate = useNavigate();

  const loadCart = () => {
    setLoading(true);
    client
      .get('/cart')
      .then((res) => setCart(res.data))
      .catch(() => showToast('Failed to load cart', 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadCart();
  }, []);

  const handleRemove = async (bookId) => {
    try {
      const { data } = await client.delete(`/cart/items/${bookId}`);
      setCart(data);
      showToast('Item removed from cart', 'info');
    } catch {
      showToast('Failed to remove item', 'error');
    }
  };

  const handleCheckout = async () => {
    setCheckingOut(true);
    try {
      const { data } = await client.post('/orders/checkout');
      showToast(`Order #${data.id} placed! Total: ₹${Number(data.totalAmount).toFixed(2)}`, 'success');
      navigate('/orders');
    } catch (err) {
      showToast(err.response?.data?.detail || 'Checkout failed', 'error');
    } finally {
      setCheckingOut(false);
    }
  };

  if (loading) {
    return (
      <div className="container" style={{ maxWidth: '900px' }}>
        <div className="card"><div className="skeleton" style={{ height: '140px' }} /></div>
      </div>
    );
  }

  const items = cart?.items || [];

  return (
    <div className="container" style={{ maxWidth: '920px' }}>
      <p className="label">Shopping Bag</p>
      <h1 style={{ fontSize: '2rem', marginBottom: '1.5rem' }}>Your Cart</h1>

      {items.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
          <h3>Your cart is empty</h3>
          <p style={{ color: 'var(--text-slate)', marginBottom: '1.25rem' }}>Explore our catalog to add books.</p>
          <Link to="/books" className="btn btn-primary">Browse Catalog</Link>
        </div>
      ) : (
        <div style={{ display: 'grid', gap: '1.5rem' }}>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Book</th>
                  <th>Qty</th>
                  <th>Unit Price</th>
                  <th>GST</th>
                  <th>Line Base</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {items.map((item) => (
                  <tr key={item.bookId}>
                    <td>
                      <div style={{ fontWeight: 600 }}>{item.title}</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-slate)' }}>{item.author}</div>
                    </td>
                    <td className="tabular-nums">{item.quantity}</td>
                    <td className="tabular-nums">₹{Number(item.unitEffectivePrice).toFixed(2)}</td>
                    <td className="tabular-nums">{item.gstPercentage}% (₹{Number(item.lineGstAmount).toFixed(2)})</td>
                    <td className="tabular-nums" style={{ fontWeight: 600 }}>₹{Number(item.lineBaseAmount).toFixed(2)}</td>
                    <td>
                      <button className="btn btn-danger" style={{ padding: '0.35rem 0.6rem' }} onClick={() => handleRemove(item.bookId)}>
                        <Trash2 size={14} />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="card" style={{ maxWidth: '380px', marginLeft: 'auto', width: '100%' }}>
            <div className="tabular-nums" style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', marginBottom: '1rem' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-slate)' }}>
                <span>Base Amount</span>
                <span>₹{Number(cart.baseAmount).toFixed(2)}</span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', color: 'var(--text-slate)' }}>
                <span>Total GST (CGST + SGST)</span>
                <span>₹{Number(cart.gstAmount).toFixed(2)}</span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '1.2rem', fontWeight: 700, paddingTop: '0.5rem', borderTop: '1px solid var(--border-hairline)' }}>
                <span>Grand Total</span>
                <span>₹{Number(cart.totalAmount).toFixed(2)}</span>
              </div>
            </div>
            <button className="btn btn-primary" onClick={handleCheckout} disabled={checkingOut} style={{ width: '100%' }}>
              <CheckCircle size={15} /> {checkingOut ? 'Placing Order...' : 'Place BUY Order'}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
