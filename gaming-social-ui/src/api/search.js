import api from './axios'
export const search = (q, limit=5) => api.get('/search', { params: { q, limit } })
