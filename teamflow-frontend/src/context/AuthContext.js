import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import api from '../api/axios';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser]       = useState(null);
  const [token, setToken]     = useState(() => localStorage.getItem('tf_token'));
  const [loading, setLoading] = useState(true);

  // Bootstrap: load stored user on mount
  useEffect(() => {
    const stored = localStorage.getItem('tf_user');
    if (stored && token) {
      try { setUser(JSON.parse(stored)); } catch { logout(); }
    }
    setLoading(false);
  }, []); // eslint-disable-line

  const login = useCallback((authData) => {
    localStorage.setItem('tf_token', authData.accessToken);
    localStorage.setItem('tf_user', JSON.stringify({
      id:       authData.userId,
      username: authData.username,
      email:    authData.email,
      fullName: authData.fullName,
      role:     authData.role,
    }));
    setToken(authData.accessToken);
    setUser({
      id:       authData.userId,
      username: authData.username,
      email:    authData.email,
      fullName: authData.fullName,
      role:     authData.role,
    });
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('tf_token');
    localStorage.removeItem('tf_user');
    setToken(null);
    setUser(null);
  }, []);

  const updateUser = useCallback((updatedUser) => {
    const merged = { ...user, ...updatedUser };
    localStorage.setItem('tf_user', JSON.stringify(merged));
    setUser(merged);
  }, [user]);

  const isAdmin = user?.role === 'ADMIN';

  return (
    <AuthContext.Provider value={{ user, token, loading, isAdmin, login, logout, updateUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
