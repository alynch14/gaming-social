import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as notifApi from '@/api/notifications'

export const useNotificationStore = defineStore('notifications', () => {
  const unreadCount = ref(0)
  const notifications = ref([])

  async function fetchUnreadCount() {
    try {
      const { data } = await notifApi.getUnreadCount()
      unreadCount.value = data.data
    } catch {}
  }

  async function fetchNotifications(params = {}) {
    const { data } = await notifApi.getNotifications(params)
    notifications.value = data.data.content
    return data.data
  }

  async function markRead(id) {
    await notifApi.markAsRead(id)
    const n = notifications.value.find(x => x.id === id)
    if (n) { n.isRead = true; unreadCount.value = Math.max(0, unreadCount.value - 1) }
  }

  async function markAllRead() {
    await notifApi.markAllAsRead()
    notifications.value.forEach(n => n.isRead = true)
    unreadCount.value = 0
  }

  function addLive(notification) {
    notifications.value.unshift(notification)
    unreadCount.value++
  }

  return { unreadCount, notifications, fetchUnreadCount, fetchNotifications, markRead, markAllRead, addLive }
})
