<template>
  <div>
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
      <el-breadcrumb-item>Warehouse Stock</el-breadcrumb-item>
    </el-breadcrumb>

    <h2 style="margin: 20px 0 4px 0;">Warehouse Stock</h2>
    <p style="color: #909399; margin: 0 0 20px 0;">
      Monitor stock quantities across warehouses, reorder levels, and low-stock alerts
    </p>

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
        <div style="display: flex; gap: 10px; align-items: center; flex-wrap: wrap;">
          <el-input
            v-model="searchQuery"
            placeholder="Search by SKU or product name..."
            style="width: 260px"
            clearable
            @keyup.enter="handleSearchSubmit"
            @clear="handleResetSearch"
          />
          <el-select
            v-model="selectedWarehouse"
            style="width: 220px"
            @change="handleSearchSubmit"
          >
            <el-option label="All Warehouses" value="ALL" />
            <el-option
              v-for="wh in warehouses"
              :key="wh.id"
              :label="wh.name"
              :value="wh.id"
            />
          </el-select>
          <el-button type="primary" @click="handleSearchSubmit">Search</el-button>
          <el-button @click="handleResetSearch">Reset</el-button>
        </div>
      </div>

      <el-table :data="paginatedStockItems" v-loading="loading" style="width: 100%">
        <el-table-column label="#" width="65">
          <template #default="{ $index }">
            {{ (currentPage - 1) * pageSize + $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column label="Warehouse" width="200">
          <template #default="{ row }">
            {{ getWarehouseName(row.warehouse_id ?? row.warehouseId) }}
          </template>
        </el-table-column>
        <el-table-column label="SKU" width="150">
          <template #default="{ row }">
            {{ getProductInfo(row.product_id ?? row.productId).sku }}
          </template>
        </el-table-column>
        <el-table-column label="Product Name">
          <template #default="{ row }">
            {{ getProductInfo(row.product_id ?? row.productId).name }}
          </template>
        </el-table-column>
        <el-table-column label="Quantity" width="110">
          <template #default="{ row }">
            {{ getQty(row) }}
          </template>
        </el-table-column>
        <el-table-column label="Reorder Level" width="135">
          <template #default="{ row }">
            {{ getReorderLevel(row.product_id ?? row.productId) }}
          </template>
        </el-table-column>
        <el-table-column label="Stock Status" width="130">
          <template #default="{ row }">
            <el-tag
              :type="
                getQty(row) <= getReorderLevel(row.product_id ?? row.productId)
                  ? 'danger'
                  : 'success'
              "
            >
              {{
                getQty(row) <= getReorderLevel(row.product_id ?? row.productId)
                  ? 'Low Stock'
                  : 'In Stock'
              }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="140">
          <template #default="{ row }">
            <el-button size="small" type="primary" plain @click="openAdjustDialog(row)">
              Adjust Stock
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <TablePagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="filteredStockItems.length"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      title="Adjust Stock Quantity"
      width="420px"
    >
      <el-form :model="adjustForm" label-width="125px">
        <el-form-item label="Warehouse">
          <el-input :model-value="adjustForm.warehouseName" disabled />
        </el-form-item>
        <el-form-item label="Product">
          <el-input :model-value="adjustForm.productName" disabled />
        </el-form-item>
        <el-form-item label="New Quantity">
          <el-input-number v-model="adjustForm.quantity" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleAdjustSave">Update</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onActivated } from 'vue'
import { ElMessage } from 'element-plus'
import { updateWarehouseStock } from '@/api/warehouseStock'
import { getInventoryIndex, evictInventoryCache } from '@/api/inventory'
import TablePagination from '@/components/TablePagination.vue'

const searchQuery = ref('')
const submittedSearchQuery = ref('')
const selectedWarehouse = ref('ALL')
const dialogVisible = ref(false)
const loading = ref(false)

const currentPage = ref(1)
const pageSize = ref(5)

const warehouses = ref([])
const products = ref([])
const stockItems = ref([])

let isMountedOnce = false

const adjustForm = ref({
  id: null,
  warehouse_id: null,
  product_id: null,
  warehouseName: '',
  productName: '',
  quantity: 0,
  rawRow: null,
})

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

const refreshAll = async (forceRefresh = false) => {
  loading.value = true
  try {
    const res = await getInventoryIndex({ forceRefresh })
    const data = extractBridgePayload(res)

    warehouses.value = Array.isArray(data.warehouses) ? data.warehouses : []
    products.value = Array.isArray(data.products) ? data.products : []
    stockItems.value = Array.isArray(data.warehouseStock) ? data.warehouseStock : []
  } catch (err) {
    console.error('Failed to load warehouse stock via bridge index:', err)
  } finally {
    loading.value = false
  }
}

const filteredStockItems = computed(() => {
  const kw = submittedSearchQuery.value.trim().toLowerCase()
  return stockItems.value
    .filter((row) => {
      const whId = row?.warehouse_id ?? row?.warehouseId
      if (selectedWarehouse.value !== 'ALL' && !sameId(whId, selectedWarehouse.value)) {
        return false
      }

      if (!kw) return true

      const prodId = row?.product_id ?? row?.productId
      const prodInfo = getProductInfo(prodId)
      const whName = getWarehouseName(whId)

      return (
        prodInfo.sku.toLowerCase().includes(kw) ||
        prodInfo.name.toLowerCase().includes(kw) ||
        whName.toLowerCase().includes(kw)
      )
    })
    .sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
})

const paginatedStockItems = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredStockItems.value.slice(start, start + pageSize.value)
})

const handleSearchSubmit = () => {
  submittedSearchQuery.value = searchQuery.value.trim()
  currentPage.value = 1
}

const handleResetSearch = () => {
  searchQuery.value = ''
  submittedSearchQuery.value = ''
  selectedWarehouse.value = 'ALL'
  currentPage.value = 1
}

onMounted(async () => {
  await refreshAll(false)
  isMountedOnce = true
})

onActivated(async () => {
  if (isMountedOnce) {
    await refreshAll(false)
  }
})

const getWarehouseName = (warehouseId) => {
  if (warehouseId === null || warehouseId === undefined) return '-'
  const found = warehouses.value.find((w) => sameId(w.id, warehouseId))
  return found?.name || `Warehouse #${warehouseId}`
}

const getProductInfo = (productId) => {
  if (productId === null || productId === undefined) {
    return { sku: '-', name: '-' }
  }
  const found = products.value.find((p) => sameId(p.id, productId))
  if (!found) {
    return { sku: '-', name: `Product #${productId}` }
  }
  const sku = found.sku ?? found.product_sku ?? found.productSku ?? found.code ?? '-'
  const name = found.name ?? found.product_name ?? found.productName ?? `Product #${productId}`
  return { sku: sku || '-', name: name || `Product #${productId}` }
}

const getReorderLevel = (productId) => {
  const found = products.value.find((p) => sameId(p.id, productId))
  return Number(found?.reorder_level ?? found?.reorderLevel ?? 0)
}

const getQty = (row) => {
  return Number(
    row.quantity ??
      row.stock_quantity ??
      row.stockQuantity ??
      row.available_quantity ??
      row.availableQuantity ??
      0
  )
}

const openAdjustDialog = (row) => {
  const whId = row.warehouse_id ?? row.warehouseId
  const prodId = row.product_id ?? row.productId
  const prod = getProductInfo(prodId)

  adjustForm.value = {
    id: row.id,
    warehouse_id: whId,
    product_id: prodId,
    warehouseName: getWarehouseName(whId),
    productName: prod.name,
    quantity: getQty(row),
    rawRow: { ...row },
  }
  dialogVisible.value = true
}

const handleAdjustSave = async () => {
  try {
    const base = adjustForm.value.rawRow || {}
    await updateWarehouseStock({
      ...base,
      id: adjustForm.value.id,
      warehouse_id: adjustForm.value.warehouse_id,
      product_id: adjustForm.value.product_id,
      quantity: adjustForm.value.quantity,
    })
    ElMessage.success('Stock quantity updated')
    dialogVisible.value = false
    try {
      await evictInventoryCache()
    } catch (_) {}
    await refreshAll(true)
  } catch (err) {
    console.error('Update stock failed:', err)
  }
}
</script>