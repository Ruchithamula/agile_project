import axios from 'axios';
import toast from 'react-hot-toast';

const api = axios.create({
  baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8080',
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// ── Request interceptor: attach JWT ────────────────────────────────────────
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('tf_token');
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
  },
  (error) => Promise.reject(error)
);

// ── Response interceptor: unwrap data, handle 401 ─────────────────────────
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      const { status, data } = error.response;

      if (status === 401) {
        localStorage.removeItem('tf_token');
        localStorage.removeItem('tf_user');
        // Avoid toast spam on login page
        if (!window.location.pathname.includes('/login')) {
          toast.error('Session expired. Please log in again.');
          window.location.href = '/login';
        }
      } else if (status === 403) {
        toast.error(data?.message || 'You do not have permission to do that.');
      } else if (status === 404) {
        // Let the caller handle 404
      } else if (status >= 500) {
        toast.error('Server error. Please try again shortly.');
      }
    } else if (error.code === 'ECONNABORTED') {
      toast.error('Request timed out. Check your connection.');
    } else if (!error.response) {
      toast.error('Cannot reach server. Is the backend running?');
    }

    return Promise.reject(error);
  }
);

export default api;
