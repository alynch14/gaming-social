import api from './axios'
export const sendRequest    = id  => api.post(`/friendships/request/${id}`)
export const acceptRequest  = id  => api.put(`/friendships/${id}/accept`)
export const declineRequest = id  => api.delete(`/friendships/${id}/decline`)
export const blockUser      = id  => api.post(`/friendships/block/${id}`)
export const removeFriend   = id  => api.delete(`/friendships/remove/${id}`)
export const getPending     = ()  => api.get('/friendships/pending')
export const getFriends     = ()  => api.get('/friendships')
