import { useEffect, useState } from 'react';
import { FileDown } from 'lucide-react';
import client, { downloadPdf } from '../api/client';
import { useToast } from '../context/ToastContext';

export default function OrdersPage() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const { showToast } = useToast();

  useEffect(() => {
    client
      .get('/orders')
      .then((res) => setOrders(res.data))
      .catch(() => showToast('Failed to load orders', 'error'))
      .finally(() => setLoading(false));
  }, [showToast]);

  const handleDownloadInvoice = async (orderId) => {
    try {
      await downloadPdf(`/orders/${orderId}/invoice/pdf`, `invoice-${orderId}.pdf`);
      showToast(`Downloaded invoice-${orderId}.pdf`, 'success');
    } catch {
      showToast('Failed to download PDF invoice', 'error');
    }
  };

  return (
    <div className="container" style={{ maxWidth: '960px' }}>
      <p className="label">Purchase History</p>
      <h1 style={{ fontSize: '2rem', marginBottom: '1.5rem' }}>Your Orders &amp; GST Invoices</h1>

      {loading ? (
        <div className="card"><div className="skeleton" style={{ height: '140px' }} /></div>
      ) : orders.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
          <h3>No orders yet</h3>
          <p style={{ color: 'var(--text-slate)', margin: 0 }}>Your completed purchases and GST invoices will appear here.</p>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {orders.map((order) => (
            <div key={order.id} className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', marginBottom: '1rem', paddingBottom: '0.75rem', borderBottom: '1px solid var(--border-hairline)' }}>
                <div>
                  <span className="badge badge-forest" style={{ marginRight: '0.5rem' }}>{order.status}</span>
                  <strong>Order #{order.id}</strong>
                  <span style={{ color: 'var(--text-slate)', fontSize: '0.85rem', marginLeft: '0.75rem' }}>
                    {new Date(order.createdAt).toLocaleString()}
                  </span>
                </div>
                <button className="btn btn-secondary" onClick={() => handleDownloadInvoice(order.id)}>
                  <FileDown size={15} /> Download GST Invoice (PDF)
                </button>
              </div>

              <div className="table-wrap" style={{ marginBottom: '0.85rem' }}>
                <table>
                  <thead>
                    <tr>
                      <th>Book</th>
                      <th>Qty</th>
                      <th>Effective Price</th>
                      <th>Discount</th>
                      <th>GST</th>
                      <th>Total</th>
                    </tr>
                  </thead>
                  <tbody>
                    {order.items.map((item, idx) => (
                      <tr key={idx}>
                        <td>{item.title}</td>
                        <td className="tabular-nums">{item.quantity}</td>
                        <td className="tabular-nums">₹{Number(item.unitEffectivePrice).toFixed(2)}</td>
                        <td className="tabular-nums">₹{Number(item.discountApplied).toFixed(2)}</td>
                        <td className="tabular-nums">{item.gstPercentage}% (₹{Number(item.lineGstAmount).toFixed(2)})</td>
                        <td className="tabular-nums" style={{ fontWeight: 600 }}>₹{Number(item.lineTotalAmount).toFixed(2)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              <div className="tabular-nums" style={{ display: 'flex', justifyContent: 'flex-end', gap: '1.5rem', fontSize: '0.9rem', flexWrap: 'wrap' }}>
                <span style={{ color: 'var(--text-slate)' }}>Base: ₹{Number(order.baseAmount).toFixed(2)}</span>
                <span style={{ color: 'var(--text-slate)' }}>CGST: ₹{Number(order.cgstAmount).toFixed(2)}</span>
                <span style={{ color: 'var(--text-slate)' }}>SGST: ₹{Number(order.sgstAmount).toFixed(2)}</span>
                <strong>Grand Total: ₹{Number(order.totalAmount).toFixed(2)}</strong>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
