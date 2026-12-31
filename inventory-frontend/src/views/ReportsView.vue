<template>
  <div>
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
      <el-breadcrumb-item>Reports</el-breadcrumb-item>
    </el-breadcrumb>

    <h2 style="margin: 20px 0 4px 0;">Inventory Reports</h2>
    <p style="color: #909399; margin: 0 0 20px 0;">
      Live stock valuation, low-stock alerts, and movement summary across warehouses
    </p>

    <!-- Summary Cards -->
    <el-row :gutter="16" style="margin-bottom: 20px;">
      <el-col :xs="24" :sm="8">
        <el-card shadow="hover">
          <div style="color: #909399; font-size: 13px;">Total Stock Value</div>
          <div style="font-size: 24px; font-weight: 700; margin-top: 6px; color: #303133;">
            Rs. {{ totalStockValue.toLocaleString() }}
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="8">
        <el-card shadow="hover">
          <div style="color: #909399; font-size: 13px;">Low Stock Items</div>
          <div style="font-size: 24px; font-weight: 700; margin-top: 6px; color: #f56c6c;">
            {{ lowStockRows.length }}
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="8">
        <el-card shadow="hover">
          <div style="color: #909399; font-size: 13px;">Total Recorded Movements</div>
          <div style="font-size: 24px; font-weight: 700; margin-top: 6px; color: #409eff;">
            {{ movements.length }}
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Warehouse Bar Chart Card -->
    <el-card shadow="hover" style="margin-bottom: 20px;">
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
        <div>
          <div style="font-weight: 600; font-size: 16px; color: #303133;">
            {{ chartMetric === 'QTY' ? 'Stock Quantity by Warehouse' : 'Stock Value by Warehouse' }}
          </div>
          <div
            style="
              display: flex;
              gap: 16px;
              align-items: center;
              font-size: 12px;
              color: #909399;
              margin-top: 4px;
            "
          >
            <span style="display: inline-flex; align-items: center; gap: 6px;">
              <span
                style="
                  width: 10px;
                  height: 10px;
                  border-radius: 2px;
                  background: #f56c6c;
                  display: inline-block;
                "
              ></span>
              Low Stock (Red)
            </span>
            <span style="display: inline-flex; align-items: center; gap: 6px;">
              <span
                style="
                  width: 10px;
                  height: 10px;
                  border-radius: 2px;
                  background: #67c23a;
                  display: inline-block;
                "
              ></span>
              Normal Stock (Green)
            </span>
          </div>
        </div>

        <el-radio-group v-model="chartMetric" size="small">
          <el-radio-button label="QTY">Quantity</el-radio-button>
          <el-radio-button label="VALUE">Stock Value (Rs.)</el-radio-button>
        </el-radio-group>
      </div>

      <div
        v-if="warehouseChartData.length === 0"
        style="color: #909399; font-size: 13px; padding: 24px 0;"
      >
        No data available to display bar chart.
      </div>

      <div
        v-else
        style="
          display: flex;
          align-items: flex-end;
          gap: 20px;
          min-height: 240px;
          padding: 20px 16px 8px 16px;
          border-bottom: 1px solid #e4e7ed;
          overflow-x: auto;
        "
      >
        <div
          v-for="item in warehouseChartData"
          :key="item.warehouseKey"
          style="
            flex: 1;
            min-width: 90px;
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 8px;
          "
        >
          <div
            :style="{
              fontSize: '12px',
              fontWeight: 700,
              color: item.hasLowStock ? '#f56c6c' : '#67c23a',
              textAlign: 'center',
            }"
          >
            {{
              chartMetric === 'QTY'
                ? `${item.totalQty.toLocaleString()}`
                : `Rs. ${item.totalValue.toLocaleString()}`
            }}
          </div>

          <div
            style="
              width: 100%;
              height: 165px;
              display: flex;
              align-items: flex-end;
              justify-content: center;
              background-color: #f8f9fb;
              border-radius: 8px 8px 0 0;
              padding: 0 12px;
            "
          >
            <div
              :style="{
                width: '100%',
                maxWidth: '54px',
                height: `${item.barPercent}%`,
                minHeight: item.metricVal > 0 ? '8px' : '0px',
                backgroundColor: item.hasLowStock ? '#f56c6c' : '#67c23a',
                borderRadius: '6px 6px 0 0',
                transition: 'height 0.3s ease, background-color 0.2s ease',
              }"
            ></div>
          </div>

          <div
            style="
              font-size: 13px;
              font-weight: 600;
              color: #303133;
              text-align: center;
              line-height: 1.3;
            "
          >
            {{ item.warehouseName }}
          </div>

          <el-tag size="small" :type="item.hasLowStock ? 'danger' : 'success'">
            {{ item.hasLowStock ? `${item.lowStockCount} Low` : 'Healthy' }}
          </el-tag>
        </div>
      </div>
    </el-card>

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
          <el-select v-model="reportType" style="width: 220px" @change="currentPage = 1">
            <el-option label="Stock Valuation Report" value="VALUATION" />
            <el-option label="Low Stock Alert Report" value="LOW_STOCK" />
          </el-select>

          <el-select
            v-model="selectedWarehouse"
            style="width: 220px"
            @change="handleFilterSubmit"
          >
            <el-option label="All Warehouses" value="ALL" />
            <el-option
              v-for="wh in warehouses"
              :key="wh.id"
              :label="wh.name"
              :value="wh.id"
            />
          </el-select>

          <el-button type="primary" @click="handleFilterSubmit">Search</el-button>
          <el-button @click="handleResetFilters">Reset</el-button>
        </div>

        <div style="display: flex; gap: 10px;">
          <el-button @click="refreshAll(true)" :loading="loading">Refresh</el-button>
          <el-button type="primary" @click="exportCsv">Export CSV</el-button>
        </div>
      </div>

      <el-table :data="paginatedReportRows" v-loading="loading" style="width: 100%">
        <el-table-column label="#" width="65">
          <template #default="{ $index }">
            {{ (currentPage - 1) * pageSize + $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="sku" label="SKU" width="150" />
        <el-table-column prop="productName" label="Product Name" />
        <el-table-column prop="warehouseName" label="Warehouse" width="200" />
        <el-table-column prop="quantity" label="Qty" width="100" />
        <el-table-column prop="reorderLevel" label="Reorder Level" width="130" />
        <el-table-column label="Unit Price" width="140">
          <template #default="{ row }">
            Rs. {{ Number(row.unitPrice || 0).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="Total Value" width="160">
          <template #default="{ row }">
            <strong>Rs. {{ Number(row.totalValue || 0).toLocaleString() }}</strong>
          </template>
        </el-table-column>
        <el-table-column label="Status" width="120">
          <template #default="{ row }">
            <el-tag :type="row.isLowStock ? 'danger' : 'success'">
              {{ row.isLowStock ? 'Low Stock' : 'Healthy' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <TablePagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="reportRows.length"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onActivated } from 'vue'
import { ElMessage } from 'element-plus'
import { getInventoryIndex } from '@/api/inventory'
import { getWarehouseStock } from '@/api/warehouseStock'
import { getWarehouses } from '@/api/warehouses'
import { getProducts } from '@/api/products'
import { getStockMovements } from '@/api/stockMovements'
import TablePagination from '@/components/TablePagination.vue'

const loading = ref(false)
const reportType = ref('VALUATION')
const selectedWarehouse = ref('ALL')
const submittedWarehouse = ref('ALL')
const chartMetric = ref('QTY')

const currentPage = ref(1)
const pageSize = ref(5)

const warehouses = ref([])
const products = ref([])
const stockItems = ref([])
const movements = ref([])

let isMountedOnce = false

const sameId = (a, b) => {
  if (a === null || a === undefined || b === null || b === undefined) return false
  return String(a).trim() === String(b).trim()
}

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

const extractList = (response) => {
  if (Array.isArray(response)) return response
  if (Array.isArray(response?.data)) return response.data

  const pageObj = response?.data?.data ?? response?.data
  if (Array.isArray(pageObj)) return pageObj

  const list = pageObj?.list || pageObj?.data || pageObj?.records || []
  return Array.isArray(list) ? list : []
}

const fromSettled = (settledResult) => {
  if (settledResult?.status === 'fulfilled') {
    return extractList(settledResult.value)
  }
  return []
}

const refreshAll = async (forceRefresh = false) => {
  loading.value = true
  try {
    const bridgeRes = await getInventoryIndex({ forceRefresh })
    const bridgeData = extractBridgePayload(bridgeRes)

    let nextWarehouses = Array.isArray(bridgeData.warehouses) ? bridgeData.warehouses : []
    let nextProducts = Array.isArray(bridgeData.products) ? bridgeData.products : []
    let nextStock = Array.isArray(bridgeData.warehouseStock) ? bridgeData.warehouseStock : []
    let nextMovements = Array.isArray(bridgeData.stockMovements) ? bridgeData.stockMovements : []

    if (!nextWarehouses.length || !nextProducts.length || !nextStock.length) {
      const [whRes, prodRes, stockRes, movRes] = await Promise.allSettled([
        getWarehouses({ page: 1, limit: 200 }),
        getProducts({ page: 1, limit: 200 }),
        getWarehouseStock({ page: 1, limit: 200 }),
        getStockMovements({ page: 1, limit: 200 }),
      ])

      const fallbackWh = fromSettled(whRes)
      const fallbackProd = fromSettled(prodRes)
      const fallbackStock = fromSettled(stockRes)
      const fallbackMov = fromSettled(movRes)

      if (fallbackWh.length) nextWarehouses = fallbackWh
      if (fallbackProd.length) nextProducts = fallbackProd
      if (fallbackStock.length) nextStock = fallbackStock
      if (fallbackMov.length) nextMovements = fallbackMov
    }

    warehouses.value = [...nextWarehouses].sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
    products.value = [...nextProducts].sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
    stockItems.value = [...nextStock].sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
    movements.value = [...nextMovements].sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
  } catch (err) {
    console.error('Failed to load report data:', err)
  } finally {
    loading.value = false
  }
}

const handleFilterSubmit = async () => {
  submittedWarehouse.value = selectedWarehouse.value
  currentPage.value = 1
  if (!stockItems.value.length) {
    await refreshAll(false)
  }
}

const handleResetFilters = async () => {
  reportType.value = 'VALUATION'
  selectedWarehouse.value = 'ALL'
  submittedWarehouse.value = 'ALL'
  chartMetric.value = 'QTY'
  currentPage.value = 1
  await refreshAll(false)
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

const enrichedRows = computed(() => {
  return [...stockItems.value]
    .sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
    .filter((row) => {
      const whId = row?.warehouse_id ?? row?.warehouseId
      if (submittedWarehouse.value !== 'ALL' && !sameId(whId, submittedWarehouse.value)) {
        return false
      }
      return true
    })
    .map((row) => {
      const whId = row?.warehouse_id ?? row?.warehouseId
      const prodId = row?.product_id ?? row?.productId

      const wh = warehouses.value.find((w) => sameId(w.id, whId))
      const prod = products.value.find((p) => sameId(p.id, prodId))

      const qty = Number(
        row?.quantity ??
          row?.stock_quantity ??
          row?.stockQuantity ??
          row?.available_quantity ??
          row?.availableQuantity ??
          0
      )
      const reorderLevel = Number(
        prod?.reorder_level ?? prod?.reorderLevel ?? prod?.min_stock ?? prod?.minStock ?? 0
      )
      const unitPrice = Number(
        prod?.unit_price ?? prod?.unitPrice ?? prod?.price ?? prod?.selling_price ?? 0
      )

      return {
        id: row?.id,
        warehouseId: whId,
        warehouseName: wh?.name || `Warehouse #${whId ?? '-'}`,
        sku: prod?.sku ?? prod?.product_sku ?? '-',
        productName: prod?.name ?? prod?.product_name ?? `Product #${prodId ?? '-'}`,
        quantity: Number.isFinite(qty) ? qty : 0,
        reorderLevel: Number.isFinite(reorderLevel) ? reorderLevel : 0,
        unitPrice: Number.isFinite(unitPrice) ? unitPrice : 0,
        totalValue: (Number.isFinite(qty) ? qty : 0) * (Number.isFinite(unitPrice) ? unitPrice : 0),
        isLowStock: (Number.isFinite(qty) ? qty : 0) <= (Number.isFinite(reorderLevel) ? reorderLevel : 0),
      }
    })
})

const lowStockRows = computed(() => {
  return enrichedRows.value.filter((item) => item.isLowStock)
})

const reportRows = computed(() => {
  if (reportType.value === 'LOW_STOCK') {
    return lowStockRows.value
  }
  return enrichedRows.value
})

const paginatedReportRows = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return reportRows.value.slice(start, start + pageSize.value)
})

const totalStockValue = computed(() => {
  return enrichedRows.value.reduce((sum, item) => sum + item.totalValue, 0)
})

const warehouseChartData = computed(() => {
  const map = new Map()

  for (const row of reportRows.value) {
    const key = String(row.warehouseId ?? row.warehouseName ?? 'unknown')
    if (!map.has(key)) {
      map.set(key, {
        warehouseKey: key,
        warehouseName: row.warehouseName || 'Unknown Warehouse',
        totalValue: 0,
        totalQty: 0,
        lowStockCount: 0,
      })
    }
    const entry = map.get(key)
    entry.totalValue += Number(row.totalValue || 0)
    entry.totalQty += Number(row.quantity || 0)
    if (row.isLowStock) {
      entry.lowStockCount += 1
    }
  }

  const list = Array.from(map.values()).map((entry) => ({
    ...entry,
    hasLowStock: entry.lowStockCount > 0,
    metricVal: chartMetric.value === 'VALUE' ? entry.totalValue : entry.totalQty,
  }))

  const maxVal = Math.max(...list.map((i) => i.metricVal), 0)

  return list
    .sort((a, b) => b.metricVal - a.metricVal)
    .map((entry) => ({
      ...entry,
      barPercent: maxVal > 0 ? Math.round((entry.metricVal / maxVal) * 100) : 0,
    }))
})

const exportCsv = () => {
  if (!reportRows.value.length) {
    ElMessage.warning('No rows to export')
    return
  }

  const headers = [
    'SKU',
    'Product Name',
    'Warehouse',
    'Quantity',
    'Reorder Level',
    'Unit Price',
    'Total Value',
    'Status',
  ]

  const lines = [
    headers.join(','),
    ...reportRows.value.map((r) =>
      [
        `"${r.sku}"`,
        `"${String(r.productName).replace(/"/g, '""')}"`,
        `"${String(r.warehouseName).replace(/"/g, '""')}"`,
        r.quantity,
        r.reorderLevel,
        r.unitPrice,
        r.totalValue,
        r.isLowStock ? 'Low Stock' : 'Healthy',
      ].join(',')
    ),
  ]

  const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.setAttribute('download', `inventory-${reportType.value.toLowerCase()}.csv`)
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)

  ElMessage.success('CSV report downloaded')
}
</script>