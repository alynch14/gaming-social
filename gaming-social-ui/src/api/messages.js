import api from './axios'
export const sendMessage        = (rid,d) => api.post(`/messages/send/${rid}`, d)
export const getConversation    = uid     => api.get(`/messages/conversation/${uid}`)
export const getConversations   = ()      => api.get('/messages/conversations')
export const getUnreadCount     = ()      => api.get('/messages/unread-count')
