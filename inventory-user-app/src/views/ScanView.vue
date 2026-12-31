<template>
  <div class="scan-page">
    <!-- Camera Preview / Scanner Frame -->
    <div class="scanner-box">
      <div class="scanner-frame">
        <span class="corner tl"></span>
        <span class="corner tr"></span>
        <span class="corner bl"></span>
        <span class="corner br"></span>
        <div class="scan-line"></div>
        <div class="scanner-hint">
          <van-icon name="scan" size="34" color="#10b981" />
          <p>Align Barcode / QR Code inside the frame</p>
        </div>
      </div>

      <!-- Manual SKU Lookup Bar -->
      <div class="manual-lookup">
        <van-search
          v-model="skuInput"
          placeholder="Enter SKU (e.g. 3300, 001, 12345)..."
          shape="round"
          show-action
          @search="lookupBySku"
        >
          <template #action>
            <div class="search-action-btn" @click="lookupBySku">Find</div>
          </template>
        </van-search>

        <!-- Quick Sample SKUs from Backend -->
        <div v-if="sampleSkus.length > 0" class="quick-sku-row">
          <span class="quick-label">Quick test:</span>
          <button
            v-for="item in sampleSkus"
            :key="item.id"
            type="button"
            class="sku-chip"
            @click="selectQuickSku(item.sku)"
          >
            {{ item.sku }}
          </button>
        </div>
      </div>
    </div>

    <!-- Bottom Overlay Card when SKU Matched -->
    <div v-if="matchedProduct" class="result-overlay">
      <div class="overlay-head">
        <div>
          <div class="overlay-sku">SKU: {{ matchedProduct.sku }}</div>
          <div class="overlay-name">{{ matchedProduct.name }}</div>
          <div class="overlay-price">{{ formatLkr(matchedProduct.unitPrice) }}</div>
        </div>
        <button type="button" class="close-btn" @click="matchedProduct = null">
          <van-icon name="cross" size="18" color="#64748b" />
        </button>
      </div>

      <div class="overlay-total">
        <span>Total Available Stock:</span>
        <van-tag :type="matchedProduct.totalQty > 0 ? 'success' : 'danger'" size="medium">
          {{ matchedProduct.totalQty }} pcs
        </van-tag>
      </div>

      <div class="overlay-wh-list">
        <div
          v-for="row in matchedProduct.warehouseBreakdown"
          :key="row.warehouseId"
          class="overlay-wh-row"
          :class="{ active: String(chosenWarehouseId) === String(row.warehouseId) }"
          @click="chosenWarehouseId = row.warehouseId"
        >
          <span>{{ row.warehouseName }}</span>
          <strong :class="{ zero: row.quantity <= 0 }">{{ row.quantity }} pcs</strong>
        </div>
      </div>

      <div class="overlay-actions">
        <van-stepper v-model="requestQty" min="1" :max="999" />
        <van-button
          round
          type="success"
          icon="shopping-cart-o"
          class="add-btn"
          @click="handleAddToCart"
        >
          Add to Request
        </van-button>
      </div>
    </div>

    <!-- Empty Hint when no match yet -->
    <div v-else-if="searched && !matchedProduct" class="not-found-card">
      <van-icon name="warning-o" size="22" color="#dc2626" />
      <span>No product found for SKU "{{ lastQuery }}"</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Toast } from 'vant'
import { fetchInventoryOverview, formatLkr } from '../api/inventoryApi'

const emit = defineEmits(['add-to-cart'])

const products = ref([])
const warehouses = ref([])
const warehouseStocks = ref([])

const skuInput = ref('')
const lastQuery = ref('')
const searched = ref(false)
const matchedProduct = ref(null)
const chosenWarehouseId = ref(null)
const requestQty = ref(1)

const loadScanData = async () => {
  try {
    const data = await fetchInventoryOverview()
    products.value = Array.isArray(data?.products) ? data.products : []
    warehouses.value = Array.isArray(data?.warehouses) ? data.warehouses : []
    warehouseStocks.value = Array.isArray(data?.warehouseStocks) ? data.warehouseStocks : []
  } catch (err) {
    console.error('Scan data load error:', err)
    Toast.fail('Failed to load products')
  }
}

onMounted(() => {
  loadScanData()
})

const sampleSkus = computed(() =>
  products.value
    .filter((p) => p.sku)
    .slice(0, 5)
    .map((p) => ({ id: p.id, sku: p.sku }))
)

const warehouseNameMap = computed(() => {
  const map = new Map()
  for (const w of warehouses.value) {
    const label = w.name || w.warehouse_name || `Warehouse #${w.id}`
    map.set(Number(w.id), w.code ? `${label} (${w.code})` : label)
  }
  return map
})

const buildProductMatch = (p) => {
  const pid = Number(p.id)
  const rowsForProduct = warehouseStocks.value.filter(
    (ws) => Number(ws.product_id ?? ws.productId) === pid
  )

  const breakdownMap = new Map()
  for (const w of warehouses.value) {
    breakdownMap.set(Number(w.id), {
      warehouseId: w.id,
      warehouseName: warehouseNameMap.value.get(Number(w.id)) || `Warehouse #${w.id}`,
      quantity: 0,
    })
  }

  for (const ws of rowsForProduct) {
    const whId = Number(ws.warehouse_id ?? ws.warehouseId)
    const qty = Number(ws.quantity ?? ws.stock_quantity ?? ws.stockQuantity ?? ws.qty ?? 0)
    const current = breakdownMap.get(whId) || {
      warehouseId: whId,
      warehouseName:
        ws.warehouse_name ||
        ws.warehouseName ||
        warehouseNameMap.value.get(whId) ||
        `Warehouse #${whId}`,
      quantity: 0,
    }
    current.quantity += qty
    breakdownMap.set(whId, current)
  }

  const warehouseBreakdown = Array.from(breakdownMap.values())
  const totalQty = warehouseBreakdown.reduce((sum, r) => sum + r.quantity, 0)

  return {
    id: p.id,
    name: p.name || `Product #${p.id}`,
    sku: p.sku || '-',
    unitPrice: Number(p.unit_price ?? p.unitPrice ?? p.price ?? 0),
    totalQty,
    warehouseBreakdown,
  }
}

const lookupBySku = () => {
  const q = skuInput.value.trim().toLowerCase()
  if (!q) {
    Toast('Enter a SKU code')
    return
  }

  searched.value = true
  lastQuery.value = skuInput.value.trim()

  const found = products.value.find(
    (p) =>
      String(p.sku || '').toLowerCase() === q ||
      String(p.name || '').toLowerCase().includes(q)
  )

  if (!found) {
    matchedProduct.value = null
    return
  }

  const enriched = buildProductMatch(found)
  matchedProduct.value = enriched
  requestQty.value = 1
  chosenWarehouseId.value =
    enriched.warehouseBreakdown.find((w) => w.quantity > 0)?.warehouseId ??
    enriched.warehouseBreakdown[0]?.warehouseId ??
    null
}

const selectQuickSku = (sku) => {
  skuInput.value = String(sku)
  lookupBySku()
}

const handleAddToCart = () => {
  if (!matchedProduct.value) return
  const whEntry = matchedProduct.value.warehouseBreakdown.find(
    (w) => String(w.warehouseId) === String(chosenWarehouseId.value)
  )
  emit('add-to-cart', {
    productId: matchedProduct.value.id,
    productName: matchedProduct.value.name,
    sku: matchedProduct.value.sku,
    unitPrice: matchedProduct.value.unitPrice,
    warehouseId: whEntry?.warehouseId ?? null,
    warehouseName: whEntry?.warehouseName || 'Default Warehouse',
    quantity: requestQty.value,
  })
}
</script>

<style scoped>
.scan-page {
  padding: 12px;
  max-width: 960px;
  margin: 0 auto;
}

.scanner-box {
  background: #0f172a;
  border-radius: 16px;
  padding: 20px 14px 14px;
  color: #ffffff;
}

.scanner-frame {
  position: relative;
  height: 210px;
  margin: 0 auto 14px;
  max-width: 300px;
  border-radius: 14px;
  background: rgba(15, 23, 42, 0.75);
  border: 1px dashed rgba(16, 185, 129, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.corner {
  position: absolute;
  width: 24px;
  height: 24px;
  border: 3px solid #10b981;
}
.tl { top: 8px; left: 8px; border-right: none; border-bottom: none; }
.tr { top: 8px; right: 8px; border-left: none; border-bottom: none; }
.bl { bottom: 8px; left: 8px; border-right: none; border-top: none; }
.br { bottom: 8px; right: 8px; border-left: none; border-top: none; }

.scan-line {
  position: absolute;
  left: 14px;
  right: 14px;
  height: 2px;
  background: #10b981;
  box-shadow: 0 0 10px #10b981;
  animation: sweep 2s ease-in-out infinite;
}

@keyframes sweep {
  0% { top: 20px; }
  50% { top: 185px; }
  100% { top: 20px; }
}

.scanner-hint {
  text-align: center;
  z-index: 2;
}

.scanner-hint p {
  margin: 8px 0 0;
  font-size: 12px;
  color: #cbd5e1;
}

.manual-lookup {
  background: #ffffff;
  border-radius: 12px;
  padding: 6px 8px 10px;
}

.search-action-btn {
  color: #059669;
  font-weight: 700;
  padding: 0 6px;
}

.quick-sku-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  padding: 4px 8px 0;
}

.quick-label {
  font-size: 11px;
  color: #64748b;
}

.sku-chip {
  border: 1px solid #bbf7d0;
  background: #f0fdf4;
  color: #047857;
  border-radius: 999px;
  padding: 3px 10px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
}

.result-overlay {
  margin-top: 14px;
  background: #ffffff;
  border-radius: 14px;
  padding: 14px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 6px 18px rgba(15, 23, 42, 0.08);
}

.overlay-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.overlay-sku {
  font-size: 11px;
  color: #64748b;
}

.overlay-name {
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
  margin-top: 2px;
}

.overlay-price {
  font-size: 14px;
  font-weight: 700;
  color: #059669;
  margin-top: 2px;
}

.close-btn {
  border: none;
  background: #f1f5f9;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.overlay-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #f1f5f9;
  font-size: 13px;
  font-weight: 600;
  color: #334155;
}

.overlay-wh-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-top: 10px;
}

.overlay-wh-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 10px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  font-size: 12px;
  cursor: pointer;
}

.overlay-wh-row.active {
  border-color: #059669;
  background: #f0fdf4;
}

.overlay-wh-row strong {
  color: #059669;
}

.overlay-wh-row strong.zero {
  color: #dc2626;
}

.overlay-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 14px;
}

.add-btn {
  flex: 1;
}

.not-found-card {
  margin-top: 14px;
  background: #fef2f2;
  color: #b91c1c;
  border: 1px solid #fecaca;
  border-radius: 12px;
  padding: 12px 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
}
</style>