import axios from 'axios'
import { ElMessage } from 'element-plus'

const rawBase = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8082')
  .replace(/\/+$/, '')
  .replace(/\/app$/, '')

const baseURL = `${rawBase}/`
const authBaseURL = rawBase

const http = axios.create({
  baseURL,
  timeout: 30000,
})

function isAuthEndpoint(url = '') {
  return (
    url.startsWith('/admin/auth/') ||
    url.startsWith('admin/auth/') ||
    url.includes('/admin/auth/')
  )
}

function isLoginEndpoint(url = '') {
  return url.includes('/admin/auth/login') || url.includes('/admin/auth/register')
}

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('admin_access_token')
  if (token && !isAuthEndpoint(config.url || '')) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let isRefreshing = false
let queue = []
let isRedirecting = false

function flushQueue(error, token = null) {
  queue.forEach((item) => (error ? item.reject(error) : item.resolve(token)))
  queue = []
}

export function clearAdminSession() {
  localStorage.removeItem('admin_access_token')
  localStorage.removeItem('admin_refresh_token')
  localStorage.removeItem('admin_role')
}

export function redirectToLoginOnce() {
  clearAdminSession()
  if (isRedirecting) return
  isRedirecting = true

  const currentPath = window.location.pathname || ''
  if (currentPath !== '/login') {
    const redirect = encodeURIComponent(window.location.pathname + window.location.search)
    window.location.replace(`/login?redirect=${redirect}`)
  } else {
    isRedirecting = false
  }
}

http.interceptors.response.use(
  (response) => response.data,
  async (error) => {
    const original = error.config || {}
    const status = error.response?.status
    const url = original.url || ''

    // Login / register වලදී එන 400/401/423 error message එක user ට පෙන්වන්න
    if (status === 401 && isLoginEndpoint(url)) {
      clearAdminSession()
      const msg =
        error.response?.data?.error ||
        error.response?.data?.message ||
        error.response?.data?.msg ||
        'Invalid credentials'
      if (!original.silentError) {
        ElMessage.error(msg)
      }
      return Promise.reject(error)
    }

    // Refresh හෝ /me check එකට 401 ආවොත් retry නොකර එවෙලේම /login
    if (status === 401 && (url.includes('/admin/auth/refresh') || url.includes('/admin/auth/me'))) {
      flushQueue(error, null)
      redirectToLoginOnce()
      return Promise.reject(error)
    }

    if (
      status === 401 &&
      original &&
      !original._retry &&
      !isAuthEndpoint(url)
    ) {
      const refreshToken = localStorage.getItem('admin_refresh_token')
      if (!refreshToken) {
        redirectToLoginOnce()
        return Promise.reject(error)
      }

      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          queue.push({
            resolve: (newToken) => {
              original.headers = original.headers || {}
              original.headers.Authorization = `Bearer ${newToken}`
              resolve(http(original))
            },
            reject,
          })
        })
      }

      original._retry = true
      isRefreshing = true

      try {
        const { data } = await axios.post(`${authBaseURL}/admin/auth/refresh`, {
          refreshToken,
        })
        const payload = data?.data ?? data
        const newAccess = payload?.accessToken || payload?.token || ''
        const newRefresh = payload?.refreshToken || refreshToken

        if (!newAccess) {
          throw new Error('Missing accessToken in refresh response')
        }

        localStorage.setItem('admin_access_token', newAccess)
        localStorage.setItem('admin_refresh_token', newRefresh)
        if (payload?.role) {
          localStorage.setItem('admin_role', payload.role)
        }

        flushQueue(null, newAccess)
        original.headers = original.headers || {}
        original.headers.Authorization = `Bearer ${newAccess}`
        return http(original)
      } catch (refreshError) {
        flushQueue(refreshError, null)
        redirectToLoginOnce()
        return Promise.reject(refreshError)
      } finally {
        isRefreshing = false
      }
    }

    if (status === 401 && !original.silentError) {
      redirectToLoginOnce()
      return Promise.reject(error)
    }

    const message =
      error.response?.data?.error ||
      error.response?.data?.message ||
      error.response?.data?.msg ||
      (status === 401 ? 'Unauthorized' : null) ||
      error.message ||
      'Server connection failed'

    if (!original.silentError) {
      ElMessage.error(message)
    }
    return Promise.reject(error)
  }
)

export const get = (url, params) => http.get(url, { params })

export const post = (url, params) => http.post(url, params)

export default http