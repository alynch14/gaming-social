import api from './axios'
export const getAll            = ()   => api.get('/achievements')
export const getUserAchievements = uid => api.get(`/achievements/user/${uid}`)
