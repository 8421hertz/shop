import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUser = (newUser) => {
    user.value = newUser
    localStorage.setItem('user', JSON.stringify(newUser))
  }

  const login = async (username, password) => {
    const res = await api.login({ username, password })
    if (res.code === 200) {
      setToken(res.data.token)
      setUser(res.data.user)
      return true
    }
    throw new Error(res.message)
  }

  const register = async (data) => {
    const res = await api.register(data)
    if (res.code === 200) {
      return true
    }
    throw new Error(res.message)
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const fetchUserInfo = async () => {
    if (!token.value) return
    try {
      const res = await api.getUserInfo()
      if (res.code === 200) {
        setUser(res.data)
      }
    } catch (error) {
      logout()
    }
  }

  const recharge = async (amount) => {
    const res = await api.recharge(amount)
    if (res.code === 200) {
      await fetchUserInfo()
      return true
    }
    throw new Error(res.message)
  }

  return {
    token,
    user,
    isLoggedIn,
    login,
    register,
    logout,
    fetchUserInfo,
    recharge
  }
})

