import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { api } from '@/api/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 1)

  function setToken(t) {
    token.value = t
    localStorage.setItem('token', t)
  }

  function setUser(u) {
    user.value = u
    localStorage.setItem('user', JSON.stringify(u))
  }

  async function login(username, password) {
    const res = await api.post('/api/auth/login', { username, password })
    if (res.data.code === 200) {
      setToken(res.data.data.token)
      setUser(res.data.data.user)
      return { success: true }
    }
    return { success: false, message: res.data.message }
  }

  async function register(data) {
    const res = await api.post('/api/auth/register', data)
    return res.data
  }

  async function fetchUserInfo() {
    if (!token.value) return
    try {
      const res = await api.get('/api/user/me')
      if (res.data.code === 200) {
        setUser(res.data.data)
      }
    } catch (e) {
      logout()
    }
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return { token, user, isLoggedIn, isAdmin, login, register, logout, fetchUserInfo, setUser }
})
