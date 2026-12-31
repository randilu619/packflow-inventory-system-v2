<template>
  <div>
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
      <el-breadcrumb-item>Dashboard</el-breadcrumb-item>
    </el-breadcrumb>

    <div
      style="
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 12px;
        flex-wrap: wrap;
        margin: 20px 0 4px 0;
      "
    >
      <div>
        <h2 style="margin: 0;">Dashboard</h2>
        <p style="color: #909399; margin: 4px 0 0 0;">
          Real-time inventory overview, warehouse distribution, and recent stock movements
        </p>
      </div>
      <div style="display: flex; gap: 10px; align-items: center;">
        <el-button type="primary" @click="openTransferDialog">Transfer Stock</el-button>
        <el-button :loading="loading" @click="loadDashboard(true)">Refresh Data</el-button>
      </div>
    </div>

    <el-row :gutter="16" style="margin: 20px 0;">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover">
          <div style="color: #909399; font-size: 13px;">Total Categories</div>
          <div style="font-size: 28px; font-weight: 700; margin: 8px 0;">{{ categories.length }}</div>
          <div style="color: #909399; font-size: 12px;">Across departments</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover">
          <div style="color: #909399; font-size: 13px;">Total Products</div>
          <div style="font-size: 28px; font-weight: 700; margin: 8px 0;">{{ products.length }}</div>
          <div style="color: #909399; font-size: 12px;">Active catalog items</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover">
          <div style="color: #909399; font-size: 13px;">Total Warehouses</div>
          <div style="font-size: 28px; font-weight: 700; margin: 8px 0;">{{ warehouses.length }}</div>
          <div style="color: #909399; font-size: 12px;">Active storage locations</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover">
          <div style="color: #909399; font-size: 13px;">Low Stock Alerts</div>
          <div style="font-size: 28px; font-weight: 700; color: #f56c6c; margin: 8px 0;">
            {{ lowStockCount }}
          </div>
          <div style="color: #909399; font-size: 12px;">Items below reorder point</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover">
      <div
        style="
          display: flex;
          justify-content: space-between;
          align-items: center;
          gap: 12px;
          flex-wrap: wrap;
          margin-bottom: 16px;
        "
      >
        <h3 style="margin: 0;">Recent Stock Movements</h3>
        <div style="display: flex; gap: 10px; align-items: center; flex-wrap: wrap;">
          <el-input
            v-model="searchQuery"
            placeholder="Search by SKU, Product or Warehouse..."
            style="width: 240px"
            clearable
            @keyup.enter="handleMovementSearch"
          />
          <el-select v-model="selectedType" style="width: 190px">
            <el-option label="All Movement Types" value="ALL" />
            <el-option label="IN" value="IN" />
            <el-option label="OUT" value="OUT" />
            <el-option label="TRANSFER_IN" value="TRANSFER_IN" />
            <el-option label="TRANSFER_OUT" value="TRANSFER_OUT" />
            <el-option label="ADJUSTMENT" value="ADJUSTMENT" />
          </el-select>
          <el-button type="primary" :loading="movementsLoading" @click="handleMovementSearch">
            Search
          </el-button>
          <el-button @click="handleMovementReset">Reset</el-button>
        </div>
      </div>

      <el-table :data="paginatedMovements" v-loading="loading || movementsLoading" style="width: 100%">
        <el-table-column label="#" width="65">
          <template #default="{ $index }">
            {{ (currentPage - 1) * pageSize + $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column label="Date & Time" width="170">
          <template #default="{ row }">
            {{ formatDate(row.created_at ?? row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="Product SKU" width="130">
          <template #default="{ row }">
            {{ getProductInfo(row.product_id ?? row.productId).sku }}
          </template>
        </el-table-column>
        <el-table-column label="Product Name">
          <template #default="{ row }">
            {{ getProductInfo(row.product_id ?? row.productId).name }}
          </template>
        </el-table-column>
        <el-table-column label="Warehouse" width="200">
          <template #default="{ row }">
            {{ getWarehouseName(row.warehouse_id ?? row.warehouseId) }}
          </template>
        </el-table-column>
        <el-table-column label="Movement Type" width="150">
          <template #default="{ row }">
            <el-tag :type="getMovementTagType(row.movement_type ?? row.movementType)">
              {{ row.movement_type ?? row.movementType ?? '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Quantity" width="110">
          <template #default="{ row }">
            <span
              :style="{
                color: getMovementQty(row) >= 0 ? '#67c23a' : '#f56c6c',
                fontWeight: 600,
              }"
            >
              {{ getMovementQty(row) > 0 ? `+${getMovementQty(row)}` : getMovementQty(row) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="Reference">
          <template #default="{ row }">
            {{ row.reference_code ?? row.referenceCode ?? row.note ?? '-' }}
          </template>
        </el-table-column>
      </el-table>

      <TablePagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="stockMovements.length"
      />
    </el-card>

    <el-dialog v-model="transferDialogVisible" title="Transfer Stock Between Warehouses" width="480px">
      <el-form :model="transferForm" label-width="135px">
        <el-form-item label="From Warehouse">
          <el-select
            v-model="transferForm.from_warehouse_id"
            placeholder="Select source warehouse"
            style="width: 100%"
          >
            <el-option
              v-for="wh in warehouses"
              :key="wh.id"
              :label="wh.name"
              :value="wh.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="To Warehouse">
          <el-select
            v-model="transferForm.to_warehouse_id"
            placeholder="Select destination warehouse"
            style="width: 100%"
          >
            <el-option
              v-for="wh in warehouses"
              :key="wh.id"
              :label="wh.name"
              :value="wh.id"
              :disabled="sameId(wh.id, transferForm.from_warehouse_id)"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="Product">
          <el-select
            v-model="transferForm.product_id"
            placeholder="Select product"
            style="width: 100%"
          >
            <el-option
              v-for="prod in products"
              :key="prod.id"
              :label="formatProductOptionLabel(prod)"
              :value="prod.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="Quantity">
          <el-input-number v-model="transferForm.quantity" :min="1" style="width: 100%" />
        </el-form-item>

        <el-form-item label="Reference / Note">
          <el-input
            v-model="transferForm.note"
            placeholder="e.g. Branch replenishment / TRF-101"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="transferDialogVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="transferSubmitting" @click="handleTransferSave">
          Confirm Transfer
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onActivated } from 'vue'
import { ElMessage } from 'element-plus'
import { getInventoryIndex, evictInventoryCache } from '@/api/inventory'
import { getStockMovements, addStockIn, removeStockOut } from '@/api/stockMovements'
import TablePagination from '@/components/TablePagination.vue'

const loading = ref(false)
const movementsLoading = ref(false)
const searchQuery = ref('')
const selectedType = ref('ALL')

const currentPage = ref(1)
const pageSize = ref(5)

const transferDialogVisible = ref(false)
const transferSubmitting = ref(false)

const categories = ref([])
const products = ref([])
const warehouses = ref([])
const warehouseStock = ref([])
const stockMovements = ref([])

let isMountedOnce = false

const transferForm = ref({
  from_warehouse_id: null,
  to_warehouse_id: null,
  product_id: null,
  quantity: 1,
  note: '',
})

const sameId = (a, b) => {
  if (a === null || a === undefined || b === null || b === undefined) return false
  return String(a).trim() === String(b).trim()
}

const sortByIdAsc = (list) => {
  return [...list].sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
}

const extractPayload = (res) => {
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

const extractList = (response) => {
  if (Array.isArray(response)) return response
  if (Array.isArray(response?.data)) return response.data
  const pageObj = response?.data?.data ?? response?.data
  if (Array.isArray(pageObj)) return pageObj
  const list = pageObj?.list ?? pageObj?.data ?? pageObj?.records ?? []
  return Array.isArray(list) ? list : []
}

const paginatedMovements = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return stockMovements.value.slice(start, start + pageSize.value)
})

const loadDashboard = async (forceRefresh = false) => {
  loading.value = true
  try {
    const res = await getInventoryIndex({ forceRefresh })
    const data = extractPayload(res)

    categories.value = Array.isArray(data.categories) ? data.categories : []
    products.value = Array.isArray(data.products) ? data.products : []
    warehouses.value = Array.isArray(data.warehouses) ? data.warehouses : []
    warehouseStock.value = Array.isArray(data.warehouseStock) ? data.warehouseStock : []
    stockMovements.value = Array.isArray(data.stockMovements)
      ? sortByIdAsc(data.stockMovements)
      : []
  } catch (err) {
    console.error('Failed to load bridge inventory index:', err)
  } finally {
    loading.value = false
  }
}

const fetchMovementsFromBackend = async () => {
  movementsLoading.value = true
  try {
    const kw = searchQuery.value.trim()
    const payload = {
      page: 1,
      limit: 200,
    }
    if (kw) {
      payload.keyword = kw
      payload.query = kw
      payload.productName = kw
      payload.sku = kw
      payload.warehouseName = kw
      payload.reference_code = kw
    }
    if (selectedType.value !== 'ALL') {
      payload.movement_type = selectedType.value
      payload.movementType = selectedType.value
      payload.type = selectedType.value
    }

    const res = await getStockMovements(payload)
    const list = extractList(res)

    if (Array.isArray(list) && list.length > 0) {
      stockMovements.value = sortByIdAsc(list)
      currentPage.value = 1
      return
    }

    const bridgeRes = await getInventoryIndex({ forceRefresh: true })
    const bridgeData = extractPayload(bridgeRes)
    const allMovements = Array.isArray(bridgeData.stockMovements) ? bridgeData.stockMovements : []
    const lowerKw = kw.toLowerCase()

    const filtered = allMovements.filter((row) => {
      const type = String(row.movement_type ?? row.movementType ?? row.type ?? '').trim()
      if (selectedType.value !== 'ALL' && type !== selectedType.value) {
        return false
      }
      if (!lowerKw) return true

      const prod = getProductInfo(row.product_id ?? row.productId)
      const whName = getWarehouseName(row.warehouse_id ?? row.warehouseId)
      const refText = String(row.reference_code ?? row.referenceCode ?? row.note ?? '')

      return (
        String(prod.sku).toLowerCase().includes(lowerKw) ||
        String(prod.name).toLowerCase().includes(lowerKw) ||
        String(whName).toLowerCase().includes(lowerKw) ||
        refText.toLowerCase().includes(lowerKw)
      )
    })

    stockMovements.value = sortByIdAsc(filtered)
    currentPage.value = 1
  } catch (err) {
    console.error('Failed to search stock movements from backend:', err)
    ElMessage.error('Failed to search stock movements from server')
  } finally {
    movementsLoading.value = false
  }
}

const handleMovementSearch = async () => {
  await fetchMovementsFromBackend()
}

const handleMovementReset = async () => {
  searchQuery.value = ''
  selectedType.value = 'ALL'
  currentPage.value = 1
  await loadDashboard(true)
}

onMounted(async () => {
  await loadDashboard(false)
  isMountedOnce = true
})

onActivated(async () => {
  if (isMountedOnce) {
    await loadDashboard(false)
  }
})

const formatProductOptionLabel = (prod) => {
  const name = prod?.name ?? prod?.product_name ?? prod?.productName ?? `Product #${prod?.id}`
  const sku = prod?.sku ? ` (${prod.sku})` : ''
  return `${name}${sku}`
}

const getProductInfo = (productId) => {
  if (productId === null || productId === undefined) return { sku: '-', name: '-' }
  const found = products.value.find((p) => sameId(p.id, productId))
  if (!found) return { sku: '-', name: `Product #${productId}` }
  return {
    sku: found.sku ?? found.product_sku ?? '-',
    name: found.name ?? found.product_name ?? `Product #${productId}`,
  }
}

const getWarehouseName = (warehouseId) => {
  if (warehouseId === null || warehouseId === undefined) return '-'
  const found = warehouses.value.find((w) => sameId(w.id, warehouseId))
  return found?.name || `Warehouse #${warehouseId}`
}

const getMovementQty = (row) => {
  const val = row?.quantity_delta ?? row?.quantityDelta ?? row?.quantity ?? 0
  const num = Number(val)
  return Number.isNaN(num) ? 0 : num
}

const lowStockCount = computed(() => {
  return warehouseStock.value.filter((row) => {
    const prodId = row.product_id ?? row.productId
    const prod = products.value.find((p) => sameId(p.id, prodId))
    const reorder = Number(prod?.reorder_level ?? prod?.reorderLevel ?? 0)
    const qty = Number(row.quantity ?? row.stock_quantity ?? 0)
    return qty <= reorder
  }).length
})

const getMovementTagType = (type) => {
  if (type === 'IN' || type === 'TRANSFER_IN') return 'success'
  if (type === 'OUT' || type === 'TRANSFER_OUT') return 'danger'
  return 'warning'
}

const formatDate = (val) => {
  if (!val) return '-'
  const d = new Date(val)
  if (Number.isNaN(d.getTime())) return String(val)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

const openTransferDialog = () => {
  const firstWhId = warehouses.value[0]?.id ?? null
  const secondWh = warehouses.value.find((w) => !sameId(w.id, firstWhId))
  transferForm.value = {
    from_warehouse_id: firstWhId,
    to_warehouse_id: secondWh?.id ?? null,
    product_id: products.value[0]?.id ?? null,
    quantity: 1,
    note: '',
  }
  transferDialogVisible.value = true
}

const isOkResponse = (res) => {
  if (!res) return false
  if (res.status !== undefined && res.status !== 200) return false
  if (res.code !== undefined && res.code !== 200 && res.code !== 0) return false
  return true
}

const handleTransferSave = async () => {
  const { from_warehouse_id, to_warehouse_id, product_id, quantity, note } = transferForm.value

  if (!from_warehouse_id || !to_warehouse_id || !product_id) {
    ElMessage.warning('Please select source warehouse, destination warehouse, and product')
    return
  }

  if (sameId(from_warehouse_id, to_warehouse_id)) {
    ElMessage.warning('Source and destination warehouses must be different')
    return
  }

  const qty = Number(quantity)
  if (!qty || qty <= 0) {
    ElMessage.warning('Please enter a valid quantity')
    return
  }

  const trimmedNote = note.trim() || `Transfer #${from_warehouse_id} -> #${to_warehouse_id}`

  transferSubmitting.value = true
  try {
    const outRes = await removeStockOut({
      warehouse_id: from_warehouse_id,
      product_id,
      movement_type: 'TRANSFER_OUT',
      quantity: qty,
      quantity_delta: qty,
      note: trimmedNote,
      reference_code: trimmedNote,
    })

    if (!isOkResponse(outRes)) {
      ElMessage.error(outRes?.msg || 'Failed to deduct stock from source warehouse')
      return
    }

    const inRes = await addStockIn({
      warehouse_id: to_warehouse_id,
      product_id,
      movement_type: 'TRANSFER_IN',
      quantity: qty,
      quantity_delta: qty,
      note: trimmedNote,
      reference_code: trimmedNote,
    })

    if (!isOkResponse(inRes)) {
      ElMessage.error(inRes?.msg || 'Failed to add stock to destination warehouse')
      return
    }

    ElMessage.success('Stock transferred successfully')
    transferDialogVisible.value = false
    try {
      await evictInventoryCache()
    } catch (_) {}
    await loadDashboard(true)
  } catch (err) {
    console.error('Stock transfer failed:', err)
  } finally {
    transferSubmitting.value = false
  }
}
</script>