import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
})

const TOKEN_KEYS = [
  'app_access_token',
  'app_refresh_token',
  'accessToken',
  'access_token',
  'token',
]

const getStoredToken = () => {
  try {
    return (
      localStorage.getItem('app_access_token') ||
      localStorage.getItem('accessToken') ||
      localStorage.getItem('access_token') ||
      localStorage.getItem('token') ||
      ''
    )
  } catch (_) {
    return ''
  }
}

export const clearAppAuthTokens = () => {
  try {
    for (const key of TOKEN_KEYS) {
      localStorage.removeItem(key)
    }
  } catch (_) {
    // ignore storage errors
  }
}

let unauthorizedNotified = false

const handleUnauthorized = () => {
  clearAppAuthTokens()
  if (!unauthorizedNotified) {
    unauthorizedNotified = true
    window.dispatchEvent(new CustomEvent('app:unauthorized'))
    setTimeout(() => {
      unauthorizedNotified = false
    }, 500)
  }
}

api.interceptors.request.use(
  (config) => {
    const token = getStoredToken()
    if (token) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error?.response?.status === 401) {
      handleUnauthorized()
    }
    return Promise.reject(error)
  }
)

const unwrapPageList = (res) => {
  const payload = res?.data
  if (!payload) return []
  if (Array.isArray(payload)) return payload

  const dataObj = payload.data
  if (Array.isArray(dataObj)) return dataObj

  if (dataObj && typeof dataObj === 'object') {
    for (const key of ['list', 'records', 'rows', 'content', 'items', 'data', 'result']) {
      if (Array.isArray(dataObj[key])) return dataObj[key]
    }
  }

  for (const key of ['list', 'records', 'rows', 'content', 'items', 'result']) {
    if (Array.isArray(payload[key])) return payload[key]
  }

  return []
}

export const formatLkr = (value) => {
  const num = Number(value ?? 0)
  if (Number.isNaN(num)) return 'Rs. 0.00'
  return `Rs. ${num.toLocaleString('en-LK', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })}`
}

const postIndex = async (path) => {
  try {
    const res = await api.post(path, { page: 1, limit: 200 })
    return { ok: true, unauthorized: false, list: unwrapPageList(res) }
  } catch (err) {
    const status = err?.response?.status
    if (status === 401) {
      handleUnauthorized()
      return { ok: false, unauthorized: true, list: [] }
    }
    console.error(`Failed request: ${path}`, err)
    return { ok: false, unauthorized: false, list: [] }
  }
}

const normalizeWarehouse = (w, fallbackIndex) => {
  const id = w?.id ?? w?.warehouse_id ?? w?.warehouseId ?? fallbackIndex + 1
  const looksLikeCategory =
    w?.category_name != null ||
    w?.categoryName != null ||
    w?.category_id != null ||
    w?.categoryId != null

  const rawName =
    w?.warehouse_name ??
    w?.warehouseName ??
    w?.title ??
    (!looksLikeCategory ? w?.name : null)

  const name = rawName && String(rawName).trim() ? String(rawName).trim() : `Warehouse #${id}`
  const code = w?.warehouse_code ?? w?.warehouseCode ?? w?.code ?? ''
  const address = w?.address ?? w?.location ?? ''

  return {
    ...w,
    id,
    name,
    code,
    address,
  }
}

export const fetchInventoryOverview = async () => {
  const endpoints = [
    { key: 'products', path: '/app/Products/index' },
    { key: 'categories', path: '/app/Categories/index' },
    { key: 'rawWarehouses', path: '/app/Warehouses/index' },
    { key: 'warehouseStocks', path: '/app/WarehouseStock/index' },
    { key: 'stockMovements', path: '/app/StockMovements/index' },
  ]

  const results = {
    products: [],
    categories: [],
    rawWarehouses: [],
    warehouseStocks: [],
    stockMovements: [],
  }

  for (const ep of endpoints) {
    const resp = await postIndex(ep.path)
    if (resp.unauthorized) {
      // Token expired / Redis key deleted: stop calling remaining endpoints
      return {
        unauthorized: true,
        products: [],
        categories: [],
        warehouses: [],
        warehouseStocks: [],
        stockMovements: [],
      }
    }
    results[ep.key] = resp.list
  }

  const { products, categories, rawWarehouses, warehouseStocks, stockMovements } = results

  let warehouses = Array.isArray(rawWarehouses)
    ? rawWarehouses.map((w, idx) => normalizeWarehouse(w, idx))
    : []

  if (warehouses.length === 0) {
    const whMap = new Map()
    for (const row of warehouseStocks) {
      const whId = row?.warehouse_id ?? row?.warehouseId
      if (whId != null && !whMap.has(Number(whId))) {
        whMap.set(Number(whId), {
          id: whId,
          name: row?.warehouse_name ?? row?.warehouseName ?? `Warehouse #${whId}`,
          code: row?.warehouse_code ?? row?.warehouseCode ?? '',
          address: '',
        })
      }
    }
    warehouses = Array.from(whMap.values())
  }

  return {
    unauthorized: false,
    products,
    categories,
    warehouses,
    warehouseStocks,
    stockMovements,
  }
}

export default api