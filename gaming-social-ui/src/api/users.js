import api from './axios'
export const getMe             = ()     => api.get('/users/me')
export const getUser           = id     => api.get(`/users/${id}`)
export const getUserByUsername = u      => api.get(`/users/username/${u}`)
export const updateProfile     = data   => api.put('/users/me', data)
export const followUser        = id     => api.post(`/users/${id}/follow`)
export const unfollowUser      = id     => api.delete(`/users/${id}/follow`)
export const getFollowers      = (id,p) => api.get(`/users/${id}/followers`, { params: p })
export const getFollowing      = (id,p) => api.get(`/users/${id}/following`, { params: p })
