import api from './axios'
export const addGame       = data     => api.post('/library', data)
export const updateGame    = (id,d)   => api.put(`/library/${id}`, d)
export const removeGame    = id       => api.delete(`/library/${id}`)
export const getLibrary    = (uid,p)  => api.get(`/library/user/${uid}`, { params: p })
export const getStats      = uid      => api.get(`/library/user/${uid}/stats`)
