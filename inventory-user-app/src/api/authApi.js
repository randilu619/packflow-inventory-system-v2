const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8082').replace(/\/$/, '')
const AUTH_PREFIX = (import.meta.env.VITE_APP_AUTH_PREFIX || '/api/auth').replace(/\/$/, '')

const TOKEN_KEY = 'app_access_token'
const REFRESH_TOKEN_KEY = 'app_refresh_token'

export const getStoredToken = () => localStorage.getItem(TOKEN_KEY) || ''
export const getStoredRefreshToken = () => localStorage.getItem(REFRESH_TOKEN_KEY) || ''

export const setAuthTokens = ({ token, accessToken, refreshToken } = {}) => {
  const resolvedToken = accessToken || token
  if (resolvedToken) localStorage.setItem(TOKEN_KEY, resolvedToken)
  if (refreshToken) localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken)
}

export const clearAuthTokens = () => {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(REFRESH_TOKEN_KEY)
}

const parseResponse = async (res) => {
  const data = await res.json().catch(() => ({}))
  if (!res.ok) {
    if (res.status === 401) {
      clearAuthTokens()
    }
    const err = new Error(data?.message || data?.error || data?.msg || `Request failed (${res.status})`)
    err.status = res.status
    err.data = data
    throw err
  }
  return data
}

export async function registerUser({ fullName, email, phone, password, role }) {
  const res = await fetch(`${API_BASE_URL}${AUTH_PREFIX}/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      fullName: fullName?.trim(),
      email: email?.trim() || null,
      phone: phone?.trim() || null,
      password,
      role: role || 'Branch Requester',
    }),
  })
  return parseResponse(res)
}

export async function loginUser({ identifier, password }) {
  const res = await fetch(`${API_BASE_URL}${AUTH_PREFIX}/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      identifier: identifier?.trim(),
      password,
    }),
  })
  const data = await parseResponse(res)
  const payload = data?.data ?? data
  setAuthTokens({
    accessToken: payload?.accessToken || payload?.token,
    refreshToken: payload?.refreshToken,
  })
  return data
}

export async function fetchCurrentUser(token = getStoredToken()) {
  const res = await fetch(`${API_BASE_URL}${AUTH_PREFIX}/me`, {
    method: 'GET',
    headers: {
      Authorization: `Bearer ${token}`,
    },
  })
  return parseResponse(res)
}

export async function logoutUser(token = getStoredToken()) {
  try {
    if (token) {
      await fetch(`${API_BASE_URL}${AUTH_PREFIX}/logout`, {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${token}`,
        },
      })
    }
  } finally {
    clearAuthTokens()
  }
}