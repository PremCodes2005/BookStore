import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import Navbar from './components/Navbar';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import BooksPage from './pages/BooksPage';
import BookDetailPage from './pages/BookDetailPage';
import CartPage from './pages/CartPage';
import OrdersPage from './pages/OrdersPage';
import RentalsPage from './pages/RentalsPage';
import SellBookPage from './pages/SellBookPage';
import AdminPage from './pages/AdminPage';

function ProtectedRoute({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" replace />;
}

function StaffRoute({ children }) {
  const { user, hasAnyAuthority } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  const allowed = hasAnyAuthority([
    'BOOK_CREATE',
    'BOOK_UPDATE',
    'BOOK_DELETE',
    'SELL_APPROVE',
    'SALES_DASHBOARD_READ',
    'REPORT_EXPORT',
  ]);
  return allowed ? children : <Navigate to="/books" replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>
          <Navbar />
          <Routes>
            <Route path="/" element={<Navigate to="/books" replace />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/books" element={<BooksPage />} />
            <Route path="/books/:id" element={<BookDetailPage />} />
            <Route path="/cart" element={<ProtectedRoute><CartPage /></ProtectedRoute>} />
            <Route path="/orders" element={<ProtectedRoute><OrdersPage /></ProtectedRoute>} />
            <Route path="/rentals" element={<ProtectedRoute><RentalsPage /></ProtectedRoute>} />
            <Route path="/sell" element={<ProtectedRoute><SellBookPage /></ProtectedRoute>} />
            <Route path="/admin" element={<StaffRoute><AdminPage /></StaffRoute>} />
          </Routes>
        </AuthProvider>
      </ToastProvider>
    </BrowserRouter>
  );
}
