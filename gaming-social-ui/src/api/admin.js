import api from './axios'

// Dashboard
export const getStats        = ()           => api.get('/admin/stats')

// User management
export const getAllUsers      = (params)     => api.get('/admin/users', { params })
export const searchUsers     = (q, params)  => api.get('/admin/users/search', { params: { q, ...params } })
export const getAdminUser    = (id)         => api.get(`/admin/users/${id}`)
export const updateUserRole  = (id, role)   => api.put(`/admin/users/${id}/role`, { role })
export const banUser         = (id)         => api.put(`/admin/users/${id}/ban`)
export const unbanUser       = (id)         => api.put(`/admin/users/${id}/unban`)
export const deleteUser      = (id)         => api.delete(`/admin/users/${id}`)

// Game submissions
export const getPendingSubmissions = (params) => api.get('/admin/game-submissions', { params })
export const getAllSubmissions      = (params) => api.get('/admin/game-submissions/all', { params })
export const approveSubmission     = (id, note) => api.put(`/admin/game-submissions/${id}/approve`, { reviewNote: note })
export const rejectSubmission      = (id, note) => api.put(`/admin/game-submissions/${id}/reject`,  { reviewNote: note })

// Game catalog management
export const updateGame = (id, data) => api.put(`/admin/games/${id}`, data)
export const deleteGame = (id)       => api.delete(`/admin/games/${id}`)
