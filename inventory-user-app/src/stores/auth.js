import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const TOKEN_KEY = 'packflow_auth_token'
const USER_KEY = 'packflow_auth_user'

const USER_SCOPED_STORAGE_KEYS = [
  'inventory_user_requests_v1',
  'inventory_user_cart_v1',
  'packflow_cart_v1',
  'packflow_draft_request_v1',
]

export const useAuthStore = defineStore('auth', () => {
  const token = ref('')
  const user = ref(null)

  const isAuthenticated = computed(() => Boolean(token.value && user.value))

  const clearUserData = () => {
    for (const key of USER_SCOPED_STORAGE_KEYS) {
      localStorage.removeItem(key)
    }
  }

  const restoreSession = () => {
    try {
      const savedToken = localStorage.getItem(TOKEN_KEY) || ''
      const savedUserRaw = localStorage.getItem(USER_KEY)
      const savedUser = savedUserRaw ? JSON.parse(savedUserRaw) : null

      if (savedToken && savedUser) {
        token.value = savedToken
        user.value = savedUser
      } else {
        token.value = ''
        user.value = null
      }
    } catch (err) {
      console.error('Failed to restore auth session:', err)
      token.value = ''
      user.value = null
    }
  }

  const setSession = ({ newToken, newUser }) => {
    clearUserData()

    token.value = newToken || ''
    user.value = newUser || null

    if (token.value) {
      localStorage.setItem(TOKEN_KEY, token.value)
    } else {
      localStorage.removeItem(TOKEN_KEY)
    }

    if (user.value) {
      localStorage.setItem(USER_KEY, JSON.stringify(user.value))
    } else {
      localStorage.removeItem(USER_KEY)
    }
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
    clearUserData()
  }

  restoreSession()

  return {
    token,
    user,
    isAuthenticated,
    setSession,
    restoreSession,
    logout,
    clearUserData,
  }
})