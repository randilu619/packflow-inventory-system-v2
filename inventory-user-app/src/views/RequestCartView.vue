<template>
  <div class="pf-cart-page">
    <van-empty
      v-if="!cart || cart.length === 0"
      description="Your request cart is empty"
      image-size="90"
    />

    <template v-else>
      <!-- Header -->
      <div class="pf-page-head">
        <h2 class="pf-page-title">Request Cart</h2>
        <span class="pf-count-pill">{{ cart.length }} items</span>
      </div>

      <!-- Selected Items List -->
      <div class="pf-cart-list">
        <div
          v-for="(item, idx) in cart"
          :key="`${item.productId}-${item.warehouseId}-${idx}`"
          class="pf-cart-card"
        >
          <div class="pf-card-main">
            <!-- Thumbnail / Icon -->
            <div class="pf-item-thumb">
              <img
                v-if="item.imageUrl"
                :src="item.imageUrl"
                :alt="item.productName"
                class="pf-media-img"
              />
              <van-icon v-else name="bag-o" size="24" color="#059669" />
            </div>

            <div class="pf-item-info">
              <div class="pf-item-top">
                <div class="pf-cart-title">{{ item.productName }}</div>
                <button
                  type="button"
                  class="pf-remove-btn"
                  aria-label="Remove item"
                  @click="$emit('remove-item', idx)"
                >
                  <van-icon name="delete-o" size="16" color="#ef4444" />
                </button>
              </div>

              <div class="pf-cart-meta">
                SKU: {{ item.sku }} • {{ formatLkr(item.unitPrice) }} each
              </div>

              <div class="pf-cart-wh-line">
                <span class="pf-wh-tag">
                  <van-icon name="shop-o" size="12" />
                  {{ getEffectiveWarehouseName(item) }}
                </span>
                <span
                  class="pf-avail-pill"
                  :class="{ low: getAvailableQty(item) < item.quantity }"
                >
                  {{ getAvailableQty(item) }} pcs left
                </span>
              </div>
            </div>
          </div>

          <div v-if="getAvailableQty(item) < item.quantity" class="pf-stock-warn">
            <van-icon name="warning-o" size="13" />
            Requested qty ({{ item.quantity }}) exceeds available stock ({{ getAvailableQty(item) }} pcs).
          </div>

          <div class="pf-cart-bottom">
            <div class="pf-qty-controls">
              <button
                type="button"
                class="pf-qty-btn"
                @click="$emit('update-qty', { index: idx, delta: -1 })"
              >
                −
              </button>
              <span class="pf-qty-val">{{ item.quantity }}</span>
              <button
                type="button"
                class="pf-qty-btn"
                @click="$emit('update-qty', { index: idx, delta: 1 })"
              >
                +
              </button>
            </div>
            <div class="pf-line-total">
              {{ formatLkr(Number(item.unitPrice || 0) * Number(item.quantity || 0)) }}
            </div>
          </div>
        </div>
      </div>

      <!-- Warehouse & Fulfillment Settings -->
      <div class="pf-card-box">
        <div class="pf-box-heading">
          <van-icon name="logistics" size="16" color="#059669" />
          <span>Pickup Warehouse & Notes</span>
        </div>

        <div class="pf-field-list">
          <van-field
            v-model="selectedWarehouseLabel"
            is-link
            readonly
            label="Warehouse"
            placeholder="Select pickup warehouse"
            @click="showWhPicker = true"
          />

          <van-field
            v-model="fulfillmentMethod"
            is-link
            readonly
            label="Method"
            @click="showMethodPicker = true"
          />

          <van-field
            v-model="requesterNote"
            label="Note"
            type="textarea"
            rows="2"
            autosize
            placeholder="Optional note or branch reference..."
          />
        </div>
      </div>

      <!-- Request Summary -->
      <div class="pf-summary-card">
        <div class="pf-box-heading">
          <van-icon name="balance-list-o" size="16" color="#059669" />
          <span>Request Summary</span>
        </div>

        <div class="pf-summary-row">
          <span>Total Line Items</span>
          <strong>{{ cart.length }}</strong>
        </div>
        <div class="pf-summary-row">
          <span>Total Units</span>
          <strong>{{ totalUnits }} pcs</strong>
        </div>
        <div class="pf-summary-row total">
          <span>Estimated Value</span>
          <strong>{{ formatLkr(totalAmount) }}</strong>
        </div>

        <button
          type="button"
          class="pf-submit-btn"
          :disabled="submitting"
          @click="submitRequest"
        >
          {{ submitting ? 'Submitting...' : 'Submit Stock Request' }}
        </button>
      </div>
    </template>

    <!-- Warehouse Picker -->
    <van-popup v-model:show="showWhPicker" position="bottom" round>
      <van-picker
        show-toolbar
        title="Select Warehouse"
        :columns="warehouseColumns"
        @confirm="onConfirmWarehouse"
        @cancel="showWhPicker = false"
      />
    </van-popup>

    <!-- Method Picker -->
    <van-popup v-model:show="showMethodPicker" position="bottom" round>
      <van-picker
        show-toolbar
        title="Pickup / Delivery Method"
        :columns="methodColumns"
        @confirm="onConfirmMethod"
        @cancel="showMethodPicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { Toast } from 'vant'
import { fetchInventoryOverview, formatLkr } from '../api/inventoryApi'

const props = defineProps({
  cart: {
    type: Array,
    default: () => [],
  },
})

const emit = defineEmits(['update-qty', 'remove-item', 'request-submitted'])

const STORAGE_KEY = 'inventory_user_requests_v1'

const warehouses = ref([])
const warehouseStocks = ref([])

const selectedWarehouseId = ref(null)
const selectedWarehouseLabel = ref('')
const fulfillmentMethod = ref('Warehouse Pickup')
const requesterNote = ref('')
const submitting = ref(false)

const showWhPicker = ref(false)
const showMethodPicker = ref(false)

const methodColumns = ['Warehouse Pickup', 'Branch Delivery']

const loadStockRef = async () => {
  try {
    const data = await fetchInventoryOverview()
    warehouses.value = Array.isArray(data?.warehouses) ? data.warehouses : []
    warehouseStocks.value = Array.isArray(data?.warehouseStocks) ? data.warehouseStocks : []

    if (!selectedWarehouseId.value && warehouses.value.length > 0) {
      const first = warehouses.value[0]
      selectedWarehouseId.value = first.id
      selectedWarehouseLabel.value = first.name || first.warehouse_name || `Warehouse #${first.id}`
    }
  } catch (err) {
    console.error('Cart stock load error:', err)
  }
}

onMounted(() => {
  loadStockRef()
})

watch(
  () => props.cart,
  (list) => {
    if (Array.isArray(list) && list.length > 0 && !selectedWarehouseId.value) {
      const firstItemWh = list[0].warehouseId
      if (firstItemWh != null) {
        selectedWarehouseId.value = firstItemWh
        selectedWarehouseLabel.value = list[0].warehouseName || `Warehouse #${firstItemWh}`
      }
    }
  },
  { immediate: true, deep: true }
)

const warehouseColumns = computed(() =>
  warehouses.value.map((w) => w.name || w.warehouse_name || `Warehouse #${w.id}`)
)

const getEffectiveWarehouseId = (item) => selectedWarehouseId.value ?? item.warehouseId

const getEffectiveWarehouseName = (item) => {
  if (selectedWarehouseLabel.value) return selectedWarehouseLabel.value
  return item.warehouseName || 'Default Warehouse'
}

const getAvailableQty = (item) => {
  const pid = Number(item.productId)
  const whId = getEffectiveWarehouseId(item)

  const matchingRows = warehouseStocks.value.filter((ws) => {
    const sameProd = Number(ws.product_id ?? ws.productId) === pid
    if (!sameProd) return false
    if (whId == null) return true
    return Number(ws.warehouse_id ?? ws.warehouseId) === Number(whId)
  })

  return matchingRows.reduce(
    (sum, r) => sum + Number(r.quantity ?? r.stock_quantity ?? r.stockQuantity ?? r.qty ?? 0),
    0
  )
}

const onConfirmWarehouse = (value, index) => {
  const wh = warehouses.value[index]
  if (wh) {
    selectedWarehouseId.value = wh.id
    selectedWarehouseLabel.value =
      typeof value === 'string' ? value : wh.name || wh.warehouse_name || `Warehouse #${wh.id}`
  }
  showWhPicker.value = false
}

const onConfirmMethod = (value) => {
  fulfillmentMethod.value = typeof value === 'string' ? value : String(value)
  showMethodPicker.value = false
}

const totalUnits = computed(() =>
  props.cart.reduce((sum, item) => sum + Number(item.quantity || 0), 0)
)

const totalAmount = computed(() =>
  props.cart.reduce(
    (sum, item) => sum + Number(item.unitPrice || 0) * Number(item.quantity || 0),
    0
  )
)

const submitRequest = () => {
  if (!props.cart || props.cart.length === 0) {
    Toast('Add at least one item')
    return
  }

  submitting.value = true
  try {
    const existingRaw = localStorage.getItem(STORAGE_KEY)
    const existingList = existingRaw ? JSON.parse(existingRaw) : []

    const reqCode = `REQ-${Math.floor(1000 + Math.random() * 9000)}`
    const newRequest = {
      id: Date.now(),
      code: reqCode,
      status: 'Pending',
      warehouseId: selectedWarehouseId.value,
      warehouseName: selectedWarehouseLabel.value || 'Main Warehouse',
      fulfillmentMethod: fulfillmentMethod.value,
      note: requesterNote.value.trim(),
      createdAt: new Date().toLocaleString(),
      totalUnits: totalUnits.value,
      totalAmount: totalAmount.value,
      items: props.cart.map((c) => ({ ...c })),
    }

    existingList.unshift(newRequest)
    localStorage.setItem(STORAGE_KEY, JSON.stringify(existingList))
    Toast.success(`Submitted ${reqCode}`)
    requesterNote.value = ''
    emit('request-submitted', newRequest)
  } catch (err) {
    console.error('Submit request error:', err)
    Toast.fail('Could not submit request')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.pf-cart-page {
  padding: 14px 12px 28px;
  max-width: 960px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.pf-page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.pf-page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
  color: #0f172a;
}

.pf-count-pill {
  font-size: 11px;
  font-weight: 700;
  color: #047857;
  background: #ecfdf5;
  padding: 4px 10px;
  border-radius: 999px;
}

.pf-cart-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.pf-cart-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 12px;
  border: 1px solid #f1f5f9;
  box-shadow: 0 4px 14px rgba(15, 23, 42, 0.05);
}

.pf-card-main {
  display: flex;
  gap: 12px;
}

.pf-item-thumb {
  width: 66px;
  height: 66px;
  border-radius: 14px;
  background: #ecfdf5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
}

.pf-media-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pf-item-info {
  flex: 1;
  min-width: 0;
}

.pf-item-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
}

.pf-cart-title {
  font-size: 14px;
  font-weight: 700;
  color: #0f172a;
  line-height: 1.25;
}

.pf-remove-btn {
  border: none;
  background: #fef2f2;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
}

.pf-cart-meta {
  font-size: 11px;
  color: #64748b;
  margin-top: 3px;
}

.pf-cart-wh-line {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 6px;
  margin-top: 6px;
}

.pf-wh-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  font-weight: 600;
  color: #334155;
}

.pf-avail-pill {
  font-size: 10px;
  font-weight: 700;
  background: #ecfdf5;
  color: #047857;
  padding: 2px 8px;
  border-radius: 999px;
}

.pf-avail-pill.low {
  background: #fef2f2;
  color: #dc2626;
}

.pf-stock-warn {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #b91c1c;
  background: #fef2f2;
  padding: 7px 10px;
  border-radius: 10px;
}

.pf-cart-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #f1f5f9;
}

.pf-qty-controls {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 999px;
  padding: 2px 4px;
}

.pf-qty-btn {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: none;
  background: #ffffff;
  font-size: 15px;
  font-weight: 700;
  color: #0f172a;
  cursor: pointer;
  box-shadow: 0 1px 4px rgba(15, 23, 42, 0.08);
}

.pf-qty-val {
  font-size: 13px;
  font-weight: 800;
  min-width: 20px;
  text-align: center;
  color: #0f172a;
}

.pf-line-total {
  font-size: 15px;
  font-weight: 800;
  color: #059669;
  font-variant-numeric: tabular-nums;
}

.pf-card-box,
.pf-summary-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 14px;
  border: 1px solid #f1f5f9;
  box-shadow: 0 4px 14px rgba(15, 23, 42, 0.05);
}

.pf-box-heading {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 14px;
  font-weight: 800;
  color: #0f172a;
  margin-bottom: 10px;
}

.pf-field-list {
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  overflow: hidden;
}

.pf-summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #475569;
  padding: 6px 0;
}

.pf-summary-row.total {
  border-top: 1px solid #f1f5f9;
  margin-top: 6px;
  padding-top: 10px;
  font-size: 16px;
  color: #0f172a;
}

.pf-summary-row.total strong {
  color: #059669;
  font-weight: 900;
}

.pf-submit-btn {
  width: 100%;
  margin-top: 14px;
  border: none;
  background: linear-gradient(135deg, #047857 0%, #059669 55%, #10b981 100%);
  color: #ffffff;
  font-size: 14px;
  font-weight: 800;
  padding: 13px;
  border-radius: 999px;
  cursor: pointer;
  box-shadow: 0 6px 16px rgba(5, 150, 105, 0.25);
}

.pf-submit-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}
</style>