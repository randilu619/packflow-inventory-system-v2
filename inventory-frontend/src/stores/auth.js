import { defineStore } from 'pinia'
import http from '../api/http'

let verifyInFlight = null

export const useAdminAuthStore = defineStore('adminAuth', {
  state: () => ({
    accessToken: localStorage.getItem('admin_access_token') || '',
    refreshToken: localStorage.getItem('admin_refresh_token') || '',
    role: localStorage.getItem('admin_role') || '',
  }),
  getters: {
    isAuthenticated: (s) => Boolean(s.accessToken),
  },
  actions: {
    clearSession() {
      this.accessToken = ''
      this.refreshToken = ''
      this.role = ''
      localStorage.removeItem('admin_access_token')
      localStorage.removeItem('admin_refresh_token')
      localStorage.removeItem('admin_role')
    },
    setSession(payload) {
      const root = payload?.data ?? payload ?? {}
      const data = root?.data ?? root ?? {}
      const user = data.user ?? root.user ?? {}

      const accessToken =
        data.accessToken ||
        data.token ||
        data.access_token ||
        root.accessToken ||
        root.token ||
        ''

      const refreshToken =
        data.refreshToken ||
        data.refresh_token ||
        root.refreshToken ||
        this.refreshToken ||
        ''

      const role =
        data.role ||
        user.role ||
        root.role ||
        'ADMIN'

      this.accessToken = accessToken
      this.refreshToken = refreshToken
      this.role = role

      if (accessToken) {
        localStorage.setItem('admin_access_token', accessToken)
      } else {
        localStorage.removeItem('admin_access_token')
      }

      if (refreshToken) {
        localStorage.setItem('admin_refresh_token', refreshToken)
      } else {
        localStorage.removeItem('admin_refresh_token')
      }

      localStorage.setItem('admin_role', role)
    },
    async login(username, password) {
      const res = await http.post('/admin/auth/login', { username, password })
      this.setSession(res)
      return res?.data ?? res
    },
    async register(payload) {
      const res = await http.post('/admin/auth/register', payload)
      return res?.data ?? res
    },
    async refreshSession() {
      const rt = this.refreshToken || localStorage.getItem('admin_refresh_token') || ''
      if (!rt) {
        this.clearSession()
        return false
      }
      try {
        const res = await http.request({
          url: '/admin/auth/refresh',
          method: 'post',
          data: { refreshToken: rt },
          silentError: true,
        })
        this.setSession(res)
        return true
      } catch {
        this.clearSession()
        return false
      }
    },
    async verifySession() {
      const token = this.accessToken || localStorage.getItem('admin_access_token') || ''
      if (!token) {
        this.clearSession()
        return false
      }

      if (verifyInFlight) {
        return verifyInFlight
      }

      verifyInFlight = (async () => {
        try {
          await http.request({
            url: '/admin/auth/me',
            method: 'get',
            headers: { Authorization: `Bearer ${token}` },
            silentError: true,
          })
          return true
        } catch (err) {
          const status = err?.response?.status
          if (status === 401 || status === 403 || status === 404) {
            return await this.refreshSession()
          }
          this.clearSession()
          return false
        } finally {
          verifyInFlight = null
        }
      })()

      return verifyInFlight
    },
    async logout() {
      try {
        await http.request({
          url: '/admin/auth/logout',
          method: 'post',
          data: { refreshToken: this.refreshToken },
          silentError: true,
        })
      } finally {
        this.clearSession()
      }
    },
  },
})