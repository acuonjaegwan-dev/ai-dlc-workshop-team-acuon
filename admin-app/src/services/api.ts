import axios from 'axios';

export const api = axios.create({ baseURL: '', timeout: 10000, headers: { 'Content-Type': 'application/json' } });

api.interceptors.request.use(config => {
  const saved = localStorage.getItem('admin_auth');
  if (saved) {
    const { token } = JSON.parse(saved);
    if (token) config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('admin_auth');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);
