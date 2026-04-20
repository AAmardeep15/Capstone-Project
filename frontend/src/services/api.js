import axios from 'axios'

// ── Axios instance with JWT interceptor ──────────────────────────────────────
const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

// Attach token to every request automatically
api.interceptors.request.use(config => {
  const token = localStorage.getItem('fcd_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Global response error handling (401 → force logout)
api.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('fcd_token')
      localStorage.removeItem('fcd_user')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

// ── Auth API ─────────────────────────────────────────────────────────────────
export const authAPI = {
  register: (data)  => api.post('/auth/register', data),
  login:    (data)  => api.post('/auth/login', data),
}

// ── Users API ─────────────────────────────────────────────────────────────────
export const usersAPI = {
  getAll:      ()           => api.get('/users'),
  getMe:       ()           => api.get('/users/me'),
  getById:     (id)         => api.get(`/users/${id}`),
  update:      (id, data)   => api.put(`/users/${id}`, data),
  delete:      (id)         => api.delete(`/users/${id}`),
  search:      (query)      => api.get(`/users/search?query=${encodeURIComponent(query)}`),
  blacklist:   (id, status) => api.patch(`/users/${id}/blacklist?blacklisted=${status}`),
}

// ── Transactions API ──────────────────────────────────────────────────────────
export const transactionsAPI = {
  create:        (data)       => api.post('/transactions', data),
  getAll:        ()           => api.get('/transactions'),
  getMy:         ()           => api.get('/transactions/my'),
  getById:       (id)         => api.get(`/transactions/${id}`),
  getByUser:     (userId)     => api.get(`/transactions/user/${userId}`),
  getSuspicious: ()           => api.get('/transactions/suspicious'),
  getByStatus:   (status)     => api.get(`/transactions/status/${status}`),
  getByRef:      (ref)        => api.get(`/transactions/ref/${ref}`),
}

// ── Fraud API ─────────────────────────────────────────────────────────────────
export const fraudAPI = {
  getAllFlags:         ()          => api.get('/fraud/flags'),
  getFlagsByTxn:      (txnId)     => api.get(`/fraud/flags/transaction/${txnId}`),
  reviewFlag:         (id, notes) => api.patch(`/fraud/flags/${id}/review?notes=${encodeURIComponent(notes)}`),
  addBlacklist:       (data)      => api.post('/fraud/blacklist', data),
  removeBlacklist:    (account)   => api.delete(`/fraud/blacklist/${account}`),
  getBlacklist:       ()          => api.get('/fraud/blacklist'),
  getDashboardStats:  ()          => api.get('/fraud/dashboard'),
}

export default api
