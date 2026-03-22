import api from './axios'
export const getTopByXp = (limit=50) => api.get('/leaderboards/xp', { params: { limit } })
