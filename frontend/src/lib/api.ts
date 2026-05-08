import axios from 'axios';
import Cookies from 'js-cookie';

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = Cookies.get('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export const authApi = {
  register: (data: { username: string; email: string; password: string; fullName?: string }) =>
    api.post('/admin/auth/register', data),
  login: (data: { username: string; password: string }) =>
    api.post('/admin/auth/login', data),
  logout: () => {
    Cookies.remove('token');
  },
};

export const articleApi = {
  getPublished: (page = 0, size = 10) =>
    api.get(`/articles?page=${page}&size=${size}`),
  getById: (id: number) => api.get(`/articles/${id}`),
  getByCategory: (categoryId: number, page = 0, size = 10) =>
    api.get(`/articles/category/${categoryId}?page=${page}&size=${size}`),
  getByCategorySlug: (slug: string, page = 0, size = 10) =>
    api.get(`/articles/category/${slug}?page=${page}&size=${size}`),
};

export const articleAdminApi = {
  getAll: (page = 0, size = 10) =>
    api.get(`/admin/articles?page=${page}&size=${size}`),
  getById: (id: number) => api.get(`/admin/articles/${id}`),
  getByStatus: (status: string, page = 0, size = 10) =>
    api.get(`/admin/articles/status/${status}?page=${page}&size=${size}`),
  create: (data: any) => api.post('/admin/articles', data),
  update: (id: number, data: any) => api.put(`/admin/articles/${id}`, data),
  delete: (id: number) => api.delete(`/admin/articles/${id}`),
};

export const categoryApi = {
  getAll: () => api.get('/categories'),
  getRoot: () => api.get('/categories/root'),
  getById: (id: number) => api.get(`/categories/${id}`),
  getBySlug: (slug: string) => api.get(`/categories/${slug}`),
};

export const categoryAdminApi = {
  getAll: () => api.get('/admin/categories'),
  getById: (id: number) => api.get(`/admin/categories/${id}`),
  create: (data: any) => api.post('/admin/categories', data),
  update: (id: number, data: any) => api.put(`/admin/categories/${id}`, data),
  delete: (id: number) => api.delete(`/admin/categories/${id}`),
};

export const tagApi = {
  getAll: () => api.get('/tags'),
  getById: (id: number) => api.get(`/tags/${id}`),
  getBySlug: (slug: string) => api.get(`/tags/${slug}`),
};

export const tagAdminApi = {
  getAll: () => api.get('/admin/tags'),
  getById: (id: number) => api.get(`/admin/tags/${id}`),
  create: (data: any) => api.post('/admin/tags', data),
  update: (id: number, data: any) => api.put(`/admin/tags/${id}`, data),
  delete: (id: number) => api.delete(`/admin/tags/${id}`),
};

export const dashboardApi = {
  getStats: () => api.get('/admin/dashboard/stats'),
  getRecentActivity: () => api.get('/admin/dashboard/recent-activity'),
  getPopular: () => api.get('/admin/dashboard/popular'),
};

export default api;