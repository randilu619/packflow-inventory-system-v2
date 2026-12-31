<template>
  <div>
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
      <el-breadcrumb-item>Stock Movements</el-breadcrumb-item>
    </el-breadcrumb>

    <h2 style="margin: 20px 0 4px 0;">Stock Movements</h2>
    <p style="color: #909399; margin: 0 0 20px 0;">
      Track stock IN, OUT, and adjustment history across all warehouses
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
            placeholder="Search reference or note..."
            style="width: 240px"
            clearable
            @keyup.enter="handleSearchSubmit"
            @clear="handleResetSearch"
          />
          <el-select
            v-model="selectedWarehouse"
            style="width: 200px"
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
          <el-select
            v-model="selectedType"
            style="width: 170px"
            @change="handleSearchSubmit"
          >
            <el-option label="All Types" value="ALL" />
            <el-option label="IN" value="IN" />
            <el-option label="OUT" value="OUT" />
            <el-option label="TRANSFER_IN" value="TRANSFER_IN" />
            <el-option label="TRANSFER_OUT" value="TRANSFER_OUT" />
            <el-option label="ADJUSTMENT" value="ADJUSTMENT" />
          </el-select>
          <el-button type="primary" @click="handleSearchSubmit">Search</el-button>
          <el-button @click="handleResetSearch">Reset</el-button>
        </div>

        <el-button type="primary" @click="openAddDialog">+ Record Movement</el-button>
      </div>

      <el-table :data="paginatedMovements" v-loading="loading" style="width: 100%">
        <el-table-column label="#" width="65">
          <template #default="{ $index }">
            {{ (currentPage - 1) * pageSize + $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column label="Date" width="130">
          <template #default="{ row }">
            {{ formatDate(row.created_at ?? row.createdAt ?? row.date) }}
          </template>
        </el-table-column>
        <el-table-column label="Warehouse" width="220">
          <template #default="{ row }">
            {{ getWarehouseName(row) }}
          </template>
        </el-table-column>
        <el-table-column label="Product Name">
          <template #default="{ row }">
            {{ getProductName(row) }}
          </template>
        </el-table-column>
        <el-table-column label="Type" width="140">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(getMovementType(row))">
              {{ getMovementType(row) || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Quantity" width="120">
          <template #default="{ row }">
            <span
              :style="{
                fontWeight: 600,
                color: isOutType(getMovementType(row)) ? '#F56C6C' : '#67C23A',
              }"
            >
              {{ isOutType(getMovementType(row)) ? '-' : '+' }}{{ getQuantity(row) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="Reference / Note">
          <template #default="{ row }">
            {{ formatReferenceOrNote(row) }}
          </template>
        </el-table-column>
      </el-table>

      <TablePagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="filteredMovements.length"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="Record Stock Movement" width="460px">
      <el-form :model="movementForm" label-width="120px">
        <el-form-item label="Warehouse">
          <el-select v-model="movementForm.warehouse_id" style="width: 100%">
            <el-option
              v-for="wh in warehouses"
              :key="wh.id"
              :label="wh.name"
              :value="wh.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="Product">
          <el-select
            v-model="movementForm.product_id"
            placeholder="Select a product"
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
        <el-form-item label="Type">
          <el-select v-model="movementForm.type" style="width: 100%">
            <el-option label="IN (Stock Received)" value="IN" />
            <el-option label="OUT (Stock Issued)" value="OUT" />
            <el-option label="ADJUSTMENT (Stock Correction)" value="ADJUSTMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="Quantity">
          <el-input-number v-model="movementForm.quantity" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Note">
          <el-input v-model="movementForm.note" placeholder="e.g. Supplier delivery / Order #104" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSave">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onActivated } from 'vue'
import { ElMessage } from 'element-plus'
import {
  addStockIn,
  removeStockOut,
  addStockMovement,
} from '@/api/stockMovements'
import { getInventoryIndex, evictInventoryCache } from '@/api/inventory'
import TablePagination from '@/components/TablePagination.vue'

const searchQuery = ref('')
const submittedSearchQuery = ref('')
const selectedWarehouse = ref('ALL')
const selectedType = ref('ALL')
const dialogVisible = ref(false)
const loading = ref(false)

const currentPage = ref(1)
const pageSize = ref(5)

const warehouses = ref([])
const products = ref([])
const movements = ref([])

let isMountedOnce = false

const movementForm = ref({
  warehouse_id: null,
  product_id: null,
  type: 'IN',
  quantity: 1,
  note: '',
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

const getMovementType = (row) => {
  return row?.movement_type ?? row?.movementType ?? row?.type ?? ''
}

const isOutType = (type) => {
  return type === 'OUT' || type === 'TRANSFER_OUT'
}

const getQuantity = (row) => {
  const val =
    row?.quantity_delta ??
    row?.quantityDelta ??
    row?.quantity ??
    row?.qty ??
    row?.change_quantity ??
    row?.changeQuantity ??
    row?.movement_quantity ??
    row?.movementQuantity ??
    0
  const num = Number(val)
  return Number.isFinite(num) ? Math.abs(num) : 0
}

const refreshAll = async (forceRefresh = false) => {
  loading.value = true
  try {
    const res = await getInventoryIndex({ forceRefresh })
    const data = extractBridgePayload(res)

    warehouses.value = Array.isArray(data.warehouses) ? data.warehouses : []
    products.value = Array.isArray(data.products) ? data.products : []
    movements.value = Array.isArray(data.stockMovements) ? data.stockMovements : []
  } catch (err) {
    console.error('Failed to load stock movements via bridge index:', err)
  } finally {
    loading.value = false
  }
}

const filteredMovements = computed(() => {
  const kw = submittedSearchQuery.value.trim().toLowerCase()
  return movements.value
    .filter((row) => {
      const whId = row?.warehouse_id ?? row?.warehouseId
      if (selectedWarehouse.value !== 'ALL' && !sameId(whId, selectedWarehouse.value)) {
        return false
      }

      const type = String(getMovementType(row))
      if (selectedType.value !== 'ALL' && type !== selectedType.value) {
        return false
      }

      if (!kw) return true

      const refCode = String(row?.reference_code ?? row?.referenceCode ?? row?.reference ?? '').toLowerCase()
      const note = String(row?.note ?? row?.remark ?? '').toLowerCase()
      const prodName = getProductName(row).toLowerCase()
      const whName = getWarehouseName(row).toLowerCase()

      return (
        refCode.includes(kw) ||
        note.includes(kw) ||
        prodName.includes(kw) ||
        whName.includes(kw)
      )
    })
    .sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
})

const paginatedMovements = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredMovements.value.slice(start, start + pageSize.value)
})

const handleSearchSubmit = () => {
  submittedSearchQuery.value = searchQuery.value.trim()
  currentPage.value = 1
}

const handleResetSearch = () => {
  searchQuery.value = ''
  submittedSearchQuery.value = ''
  selectedWarehouse.value = 'ALL'
  selectedType.value = 'ALL'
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

const formatProductOptionLabel = (prod) => {
  const name = prod?.name ?? prod?.product_name ?? prod?.productName ?? `Product #${prod?.id}`
  const sku = prod?.sku ? ` (${prod.sku})` : ''
  return `${name}${sku}`
}

const getWarehouseName = (row) => {
  const warehouseId = row?.warehouse_id ?? row?.warehouseId
  if (warehouseId === null || warehouseId === undefined) return '-'
  const found = warehouses.value.find((w) => sameId(w.id, warehouseId))
  if (found && found.name) {
    return `${found.name} (#${warehouseId})`
  }
  return `Warehouse #${warehouseId}`
}

const getProductName = (row) => {
  const productId = row?.product_id ?? row?.productId
  if (productId !== null && productId !== undefined) {
    const found = products.value.find((p) => sameId(p.id, productId))
    if (found && found.name) {
      return found.name
    }
    return `Product #${productId}`
  }
  return row?.product_name ?? row?.productName ?? '-'
}

const formatReferenceOrNote = (row) => {
  const refCode = row?.reference_code ?? row?.referenceCode ?? row?.reference ?? ''
  const note = row?.note ?? row?.remark ?? ''
  if (refCode && note) return `${refCode} — ${note}`
  return refCode || note || '-'
}

const formatDate = (val) => {
  if (!val) return '-'
  if (typeof val === 'number') {
    const d = new Date(val)
    return isNaN(d.getTime()) ? String(val) : d.toISOString().slice(0, 10)
  }
  return String(val).slice(0, 10)
}

const getTypeTag = (type) => {
  if (type === 'IN' || type === 'TRANSFER_IN') return 'success'
  if (type === 'OUT' || type === 'TRANSFER_OUT') return 'danger'
  return 'warning'
}

const openAddDialog = () => {
  movementForm.value = {
    warehouse_id: warehouses.value[0]?.id ?? null,
    product_id: products.value[0]?.id ?? null,
    type: 'IN',
    quantity: 1,
    note: '',
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!movementForm.value.warehouse_id || !movementForm.value.product_id) {
    ElMessage.warning('Please select warehouse and product')
    return
  }

  const trimmedNote = movementForm.value.note.trim() || 'Manual stock movement'
  const payload = {
    warehouse_id: movementForm.value.warehouse_id,
    product_id: movementForm.value.product_id,
    movement_type: movementForm.value.type,
    quantity_delta: movementForm.value.quantity,
    quantity: movementForm.value.quantity,
    note: trimmedNote,
    reference_code: trimmedNote,
  }

  try {
    let res
    if (movementForm.value.type === 'IN') {
      res = await addStockIn(payload)
    } else if (movementForm.value.type === 'OUT') {
      res = await removeStockOut(payload)
    } else {
      res = await addStockMovement(payload)
    }

    if (res?.status && res.status !== 200) {
      ElMessage.error(res.msg || 'Failed to record stock movement')
      return
    }

    ElMessage.success('Stock movement recorded')
    dialogVisible.value = false
    try {
      await evictInventoryCache()
    } catch (_) {}
    await refreshAll(true)
  } catch (err) {
    console.error('Save stock movement failed:', err)
  }
}
</script>