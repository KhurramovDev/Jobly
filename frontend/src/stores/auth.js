import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authService } from '../services'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('jobly_token') || null)
  const user = ref(JSON.parse(localStorage.getItem('jobly_user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ROLE_ADMIN')
  const isEmployer = computed(() => user.value?.role === 'ROLE_EMPLOYER')
  const isSeeker = computed(() => user.value?.role === 'ROLE_SEEKER')

  async function login(credentials) {
    const res = await authService.login(credentials)
    token.value = res.data.token
    user.value = { id: res.data.id, email: res.data.email, role: res.data.role }
    localStorage.setItem('jobly_token', res.data.token)
    localStorage.setItem('jobly_user', JSON.stringify(user.value))
    return res.data
  }

  async function register(data) {
    return authService.register(data)
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem('jobly_token')
    localStorage.removeItem('jobly_user')
  }

  return { token, user, isLoggedIn, isAdmin, isEmployer, isSeeker, login, register, logout }
})
