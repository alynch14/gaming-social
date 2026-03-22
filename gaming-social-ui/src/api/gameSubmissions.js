import api from './axios'
export const submitGame       = (data)   => api.post('/game-submissions', data)
export const getMySubmissions = (params) => api.get('/game-submissions/my', { params })
