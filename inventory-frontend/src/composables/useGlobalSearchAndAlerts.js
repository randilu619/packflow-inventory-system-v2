import { ref, computed } from 'vue'
import { getInventoryIndex } from '@/api/inventory'

const globalSearchQuery = ref('')
const submittedGlobalQuery = ref('')
const searchLoading = ref(false)

const products = ref([])
const categories = ref([])
const warehouses = ref([])
const stockItems = ref([])
const movements = ref([])

const searchResults = ref({
  products: [],
  categories: [],
  warehouses: [],
  movements: [],
})

let isRefreshingCache = false
let lastCacheRefreshAt = 0
const CACHE_TTL_MS = 15000

const extractBridgePayload = (res) => {
  let curr = res?.data ?? res
  for (let i = 0; i < 4; i++) {
    if (!curr || typeof curr !== 'object') break
    if (
      Array.isArray(curr.categories) ||
      Array.isArray(curr.products) ||
      Array.isArray(curr.warehouses) ||
      Array.isArray(curr.warehouseStock) ||
      Array.isArray(curr.stockMovements)
    ) {
      return curr
    }
    curr = curr.data
  }
  return {}
}

const sameId = (a, b) => {
  if (a === null || a === undefined || b === null || b === undefined) return false
  return String(a).trim() === String(b).trim()
}

export function useGlobalSearchAndAlerts() {
  const refreshInventoryCache = async (force = false) => {
    const now = Date.now()
    if (isRefreshingCache) return
    if (!force && lastCacheRefreshAt > 0 && now - lastCacheRefreshAt < CACHE_TTL_MS) {
      return
    }

    isRefreshingCache = true
    try {
      const res = await getInventoryIndex({ forceRefresh: Boolean(force) })
      const payload = extractBridgePayload(res)

      products.value = Array.isArray(payload.products) ? payload.products : []
      categories.value = Array.isArray(payload.categories) ? payload.categories : []
      warehouses.value = Array.isArray(payload.warehouses) ? payload.warehouses : []
      stockItems.value = Array.isArray(payload.warehouseStock) ? payload.warehouseStock : []
      movements.value = Array.isArray(payload.stockMovements) ? payload.stockMovements : []

      lastCacheRefreshAt = Date.now()
    } catch (err) {
      console.error('Failed to refresh inventory cache via bridge index:', err)
    } finally {
      isRefreshingCache = false
    }
  }

  const runServerGlobalSearch = async (rawQuery = globalSearchQuery.value) => {
    const q = String(rawQuery || '').trim().toLowerCase()
    submittedGlobalQuery.value = String(rawQuery || '').trim()

    if (!q) {
      searchResults.value = {
        products: [],
        categories: [],
        warehouses: [],
        movements: [],
      }
      return
    }

    searchLoading.value = true
    try {
      if (
        products.value.length === 0 &&
        categories.value.length === 0 &&
        warehouses.value.length === 0 &&
        movements.value.length === 0
      ) {
        await refreshInventoryCache(false)
      }

      const matchedProducts = products.value.filter((p) => {
        const name = String(p?.name ?? p?.product_name ?? '').toLowerCase()
        const sku = String(p?.sku ?? p?.product_sku ?? '').toLowerCase()
        const desc = String(p?.description ?? '').toLowerCase()
        return name.includes(q) || sku.includes(q) || desc.includes(q)
      })

      const matchedCategories = categories.value.filter((c) => {
        const name = String(c?.name ?? c?.category_name ?? '').toLowerCase()
        const desc = String(c?.description ?? '').toLowerCase()
        return name.includes(q) || desc.includes(q)
      })

      const matchedWarehouses = warehouses.value.filter((w) => {
        const name = String(w?.name ?? w?.warehouse_name ?? '').toLowerCase()
        const code = String(w?.code ?? '').toLowerCase()
        const loc = String(w?.location ?? '').toLowerCase()
        return name.includes(q) || code.includes(q) || loc.includes(q)
      })

      const matchedMovements = movements.value.filter((m) => {
        const refCode = String(m?.reference_code ?? m?.referenceCode ?? '').toLowerCase()
        const note = String(m?.note ?? '').toLowerCase()
        const type = String(m?.movement_type ?? m?.movementType ?? '').toLowerCase()
        const prod = products.value.find((p) => sameId(p.id, m?.product_id ?? m?.productId))
        const wh = warehouses.value.find((w) => sameId(w.id, m?.warehouse_id ?? m?.warehouseId))
        const prodText = `${prod?.name ?? ''} ${prod?.sku ?? ''}`.toLowerCase()
        const whText = `${wh?.name ?? ''} ${wh?.code ?? ''}`.toLowerCase()
        return (
          refCode.includes(q) ||
          note.includes(q) ||
          type.includes(q) ||
          prodText.includes(q) ||
          whText.includes(q)
        )
      })

      searchResults.value = {
        products: matchedProducts.slice(0, 20),
        categories: matchedCategories.slice(0, 20),
        warehouses: matchedWarehouses.slice(0, 20),
        movements: matchedMovements.slice(0, 20),
      }
    } catch (err) {
      console.error('Global search failed:', err)
    } finally {
      searchLoading.value = false
    }
  }

  const clearGlobalSearch = () => {
    globalSearchQuery.value = ''
    submittedGlobalQuery.value = ''
    searchResults.value = {
      products: [],
      categories: [],
      warehouses: [],
      movements: [],
    }
  }

  const lowStockAlerts = computed(() => {
    return stockItems.value
      .map((row, idx) => {
        const whId = row.warehouse_id ?? row.warehouseId
        const prodId = row.product_id ?? row.productId
        const wh = warehouses.value.find((w) => sameId(w.id, whId))
        const prod = products.value.find((p) => sameId(p.id, prodId))

        const qty = Number(row.quantity ?? row.stock_quantity ?? row.available_quantity ?? 0)
        const reorder = Number(prod?.reorder_level ?? prod?.reorderLevel ?? 0)

        return {
          key: row.id ?? `${prodId}-${whId}-${idx}`,
          productName: prod?.name ?? (prodId ? `Product #${prodId}` : 'Item'),
          sku: prod?.sku ?? '-',
          warehouseName: wh?.name ?? (whId ? `Warehouse #${whId}` : '-'),
          qty,
          reorder,
          isLow: qty <= reorder,
        }
      })
      .filter((item) => item.isLow)
  })

  return {
    globalSearchQuery,
    submittedGlobalQuery,
    searchLoading,
    lowStockAlerts,
    searchResults,
    refreshInventoryCache,
    runServerGlobalSearch,
    clearGlobalSearch,
  }
}