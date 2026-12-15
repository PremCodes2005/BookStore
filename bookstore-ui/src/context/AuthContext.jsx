import { createContext, useContext, useState } from 'react';
import client from '../api/client';

const AuthContext = createContext(null);

function decodeJwtPayload(token) {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(window.atob(base64));
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('bookstore_user');
    return saved ? JSON.parse(saved) : null;
  });

  const login = async (username, password) => {
    const { data } = await client.post('/auth/login', { username, password });
    const claims = decodeJwtPayload(data.token);
    const authorities = data.roles || claims?.roles || [];
    const userObj = {
      username: data.username || claims?.sub,
      authorities,
    };
    localStorage.setItem('bookstore_token', data.token);
    localStorage.setItem('bookstore_user', JSON.stringify(userObj));
    setUser(userObj);
    return userObj;
  };

  const register = async (username, password) => {
    const { data } = await client.post('/auth/register', { username, password });
    return data;
  };

  const logout = () => {
    localStorage.removeItem('bookstore_token');
    localStorage.removeItem('bookstore_user');
    setUser(null);
  };

  const hasAuthority = (authority) => {
    return Boolean(user?.authorities?.includes(authority));
  };

  const hasAnyAuthority = (list) => {
    return list.some((auth) => hasAuthority(auth));
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout, hasAuthority, hasAnyAuthority }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
