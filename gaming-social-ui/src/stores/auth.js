import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '@/api/auth'
import { getMe } from '@/api/users'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || null)
  const user  = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn  = computed(() => !!token.value)
  const currentUser = computed(() => user.value)
  const userId      = computed(() => user.value?.id)
  const isAdmin     = computed(() => user.value?.role === 'ADMIN')

  async function login(credentials) {
    const { data } = await authApi.login(credentials)
    token.value = data.data.token
    user.value  = data.data
    localStorage.setItem('token', token.value)
    localStorage.setItem('user', JSON.stringify(user.value))
    return data.data
  }

  async function register(payload) {
    const { data } = await authApi.register(payload)
    token.value = data.data.token
    user.value  = data.data
    localStorage.setItem('token', token.value)
    localStorage.setItem('user', JSON.stringify(user.value))
    return data.data   // caller checks .isNewUser to trigger tutorial
  }

  async function refreshUser() {
    if (!token.value) return
    const { data } = await getMe()
    user.value = data.data
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  function logout() {
    token.value = null
    user.value  = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return { token, user, isLoggedIn, currentUser, userId, isAdmin, login, register, logout, refreshUser }
})
