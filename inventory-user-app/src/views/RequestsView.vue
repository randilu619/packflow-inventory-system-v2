<template>
  <div class="pf-requests-page">
    <van-tabs
      v-model:active="activeStatusTab"
      color="#059669"
      title-active-color="#059669"
      sticky
    >
      <van-tab title="All" name="ALL" />
      <van-tab title="Pending" name="Pending" />
      <van-tab title="Approved" name="Approved" />
      <van-tab title="Picked Up" name="Picked Up" />
    </van-tabs>

    <div class="pf-requests-body">
      <van-empty
        v-if="filteredRequests.length === 0"
        description="No stock requests found"
        image-size="88"
      />

      <template v-else>
        <div v-for="req in visibleRequests" :key="req.id" class="pf-req-card">
          <div class="pf-req-top">
            <div class="pf-req-id-wrap">
              <div class="pf-req-icon">
                <van-icon name="orders-o" size="18" color="#059669" />
              </div>
              <div>
                <div class="pf-req-code">{{ req.code }}</div>
                <div class="pf-req-date">{{ req.createdAt }}</div>
              </div>
            </div>

            <span class="pf-status-pill" :class="statusClass(req.status)">
              {{ req.status }}
            </span>
          </div>

          <div class="pf-req-meta-grid">
            <div class="pf-meta-cell">
              <span class="pf-m-label">Warehouse</span>
              <strong class="pf-m-val">{{ req.warehouseName }}</strong>
            </div>
            <div class="pf-meta-cell">
              <span class="pf-m-label">Method</span>
              <strong class="pf-m-val">{{ req.fulfillmentMethod }}</strong>
            </div>
            <div class="pf-meta-cell">
              <span class="pf-m-label">Units</span>
              <strong class="pf-m-val">{{ req.items?.length || 0 }} items ({{ req.totalUnits }} pcs)</strong>
            </div>
            <div class="pf-meta-cell">
              <span class="pf-m-label">Total Value</span>
              <strong class="pf-m-val emerald">{{ formatLkr(req.totalAmount) }}</strong>
            </div>
          </div>

          <div v-if="req.items && req.items.length > 0" class="pf-req-items-list">
            <div v-for="(it, i) in req.items" :key="i" class="pf-req-item-row">
              <span class="pf-it-name">{{ it.productName }} <small>({{ it.sku }})</small></span>
              <strong class="pf-it-qty">× {{ it.quantity }}</strong>
            </div>
          </div>

          <div class="pf-req-actions">
            <button
              type="button"
              class="pf-qr-btn"
              @click="openQrModal(req)"
            >
              <van-icon name="qr" size="15" />
              <span>Pickup QR</span>
            </button>

            <div class="pf-step-btns">
              <button
                v-if="req.status === 'Pending'"
                type="button"
                class="pf-action-btn approve"
                @click="updateStatus(req.id, 'Approved')"
              >
                Approve
              </button>
              <button
                v-if="req.status === 'Approved'"
                type="button"
                class="pf-action-btn pickup"
                @click="updateStatus(req.id, 'Picked Up')"
              >
                Mark Picked Up
              </button>
            </div>
          </div>
        </div>

        <!-- Infinite Scroll Trigger Sentinel -->
        <div ref="loadMoreSentinelRef" class="pf-scroll-sentinel">
          <span v-if="hasMoreRequests">Loading more requests...</span>
          <span v-else-if="filteredRequests.length > PAGE_SIZE">All requests loaded</span>
        </div>
      </template>
    </div>

    <!-- Modern Pickup QR Code Popup -->
    <van-popup
      v-model:show="showQrPopup"
      round
      closeable
      :style="{ width: '88%', maxWidth: '360px' }"
    >
      <div v-if="qrRequest" class="pf-qr-sheet">
        <div class="pf-qr-kicker">PACKFLOW PASS</div>
        <div class="pf-qr-title">Warehouse Pickup Pass</div>
        <div class="pf-qr-sub">{{ qrRequest.code }} • {{ qrRequest.warehouseName }}</div>

        <svg class="pf-qr-svg" viewBox="0 0 120 120" width="156" height="156" aria-label="Pickup QR Code">
          <rect width="120" height="120" fill="#ffffff" />
          <rect x="10" y="10" width="28" height="28" fill="none" stroke="#0f172a" stroke-width="5" />
          <rect x="19" y="19" width="10" height="10" fill="#059669" />
          <rect x="82" y="10" width="28" height="28" fill="none" stroke="#0f172a" stroke-width="5" />
          <rect x="91" y="19" width="10" height="10" fill="#059669" />
          <rect x="10" y="82" width="28" height="28" fill="none" stroke="#0f172a" stroke-width="5" />
          <rect x="19" y="91" width="10" height="10" fill="#059669" />
          <g v-for="(cell, idx) in qrMatrix" :key="idx">
            <rect
              v-if="cell.filled"
              :x="cell.x"
              :y="cell.y"
              width="7"
              height="7"
              fill="#0f172a"
            />
          </g>
        </svg>

        <div class="pf-qr-payload">{{ qrPayloadText }}</div>
        <div class="pf-qr-note">
          Show this pass at <strong>{{ qrRequest.warehouseName }}</strong> to collect
          <strong>{{ qrRequest.totalUnits }} pcs</strong>.
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { Toast } from 'vant'
import { formatLkr } from '../api/inventoryApi'

const STORAGE_KEY = 'inventory_user_requests_v1'

const activeStatusTab = ref('ALL')
const requests = ref([])
const showQrPopup = ref(false)
const qrRequest = ref(null)

// Infinite scroll pagination
const PAGE_SIZE = 8
const visibleCount = ref(PAGE_SIZE)
const loadMoreSentinelRef = ref(null)
let loadMoreObserver = null

watch(activeStatusTab, () => {
  visibleCount.value = PAGE_SIZE
})

const loadRequests = () => {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    requests.value = raw ? JSON.parse(raw) : []
    visibleCount.value = PAGE_SIZE
  } catch (err) {
    console.error('Failed to read requests:', err)
    requests.value = []
  }
}

const setupLoadMoreObserver = () => {
  if (loadMoreObserver) loadMoreObserver.disconnect()
  if (!loadMoreSentinelRef.value) return

  loadMoreObserver = new IntersectionObserver(
    (entries) => {
      if (entries[0]?.isIntersecting && hasMoreRequests.value) {
        visibleCount.value += PAGE_SIZE
      }
    },
    { root: null, rootMargin: '160px', threshold: 0.01 }
  )
  loadMoreObserver.observe(loadMoreSentinelRef.value)
}

watch(loadMoreSentinelRef, () => {
  setupLoadMoreObserver()
})

onMounted(() => {
  loadRequests()
  setupLoadMoreObserver()
})

onBeforeUnmount(() => {
  if (loadMoreObserver) loadMoreObserver.disconnect()
})

const filteredRequests = computed(() => {
  if (activeStatusTab.value === 'ALL') return requests.value
  return requests.value.filter((r) => r.status === activeStatusTab.value)
})

const visibleRequests = computed(() =>
  filteredRequests.value.slice(0, visibleCount.value)
)

const hasMoreRequests = computed(() =>
  visibleCount.value < filteredRequests.value.length
)

const statusClass = (status) => {
  if (status === 'Approved') return 'approved'
  if (status === 'Picked Up') return 'picked'
  return 'pending'
}

const updateStatus = (id, nextStatus) => {
  const target = requests.value.find((r) => r.id === id)
  if (!target) return
  target.status = nextStatus
  localStorage.setItem(STORAGE_KEY, JSON.stringify(requests.value))
  Toast.success(`Status: ${nextStatus}`)
}

const openQrModal = (req) => {
  qrRequest.value = req
  showQrPopup.value = true
}

const qrPayloadText = computed(() => {
  if (!qrRequest.value) return ''
  return `${qrRequest.value.code}|WH:${qrRequest.value.warehouseId ?? 'NA'}|QTY:${qrRequest.value.totalUnits}`
})

const qrMatrix = computed(() => {
  const seedText = qrPayloadText.value || 'REQ-0000'
  let hash = 2166136261
  for (let i = 0; i < seedText.length; i += 1) {
    hash ^= seedText.charCodeAt(i)
    hash = Math.imul(hash, 16777619)
  }

  const cells = []
  for (let r = 0; r < 8; r += 1) {
    for (let c = 0; c < 8; c += 1) {
      const x = 46 + c * 8
      const y = 14 + r * 12
      if (x > 105 && y < 44) continue
      if (x < 42 && y > 78) continue
      const bit = ((hash >>> ((r * 8 + c) % 24)) + r * 3 + c) % 2 === 0
      cells.push({ x, y, filled: bit })
    }
  }
  return cells
})
</script>

<style scoped>
.pf-requests-page {
  max-width: 960px;
  margin: 0 auto;
}

.pf-requests-body {
  padding: 12px 12px 28px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.pf-scroll-sentinel {
  text-align: center;
  font-size: 12px;
  color: #64748b;
  padding: 12px 0 64px;
}

.pf-req-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 14px;
  border: 1px solid #f1f5f9;
  box-shadow: 0 4px 14px rgba(15, 23, 42, 0.05);
}

.pf-req-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.pf-req-id-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
}

.pf-req-icon {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: #ecfdf5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.pf-req-code {
  font-size: 15px;
  font-weight: 800;
  color: #0f172a;
}

.pf-req-date {
  font-size: 11px;
  color: #64748b;
  margin-top: 1px;
}

.pf-status-pill {
  font-size: 11px;
  font-weight: 700;
  padding: 4px 10px;
  border-radius: 999px;
}

.pf-status-pill.pending {
  background: #fef3c7;
  color: #b45309;
}

.pf-status-pill.approved {
  background: #e0f2fe;
  color: #0369a1;
}

.pf-status-pill.picked {
  background: #dcfce7;
  color: #15803d;
}

.pf-req-meta-grid {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid #f1f5f9;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.pf-meta-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.pf-m-label {
  font-size: 10px;
  font-weight: 600;
  color: #64748b;
  text-transform: uppercase;
}

.pf-m-val {
  font-size: 12px;
  font-weight: 700;
  color: #0f172a;
}

.pf-m-val.emerald {
  color: #059669;
  font-variant-numeric: tabular-nums;
}

.pf-req-items-list {
  margin-top: 10px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 8px 10px;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.pf-req-item-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #334155;
}

.pf-it-name small {
  color: #64748b;
}

.pf-it-qty {
  color: #0f172a;
}

.pf-req-actions {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.pf-qr-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: 1px solid #059669;
  background: #ecfdf5;
  color: #047857;
  font-size: 12px;
  font-weight: 700;
  padding: 6px 12px;
  border-radius: 999px;
  cursor: pointer;
}

.pf-step-btns {
  display: flex;
  gap: 6px;
}

.pf-action-btn {
  border: none;
  font-size: 12px;
  font-weight: 700;
  padding: 6px 13px;
  border-radius: 999px;
  cursor: pointer;
}

.pf-action-btn.approve {
  background: #e0f2fe;
  color: #0369a1;
}

.pf-action-btn.pickup {
  background: #059669;
  color: #ffffff;
}

/* QR Popup */
.pf-qr-sheet {
  padding: 20px 18px 22px;
  text-align: center;
}

.pf-qr-kicker {
  display: inline-block;
  font-size: 10px;
  font-weight: 800;
  color: #059669;
  background: #ecfdf5;
  padding: 3px 10px;
  border-radius: 999px;
  letter-spacing: 0.5px;
}

.pf-qr-title {
  margin-top: 8px;
  font-size: 17px;
  font-weight: 800;
  color: #0f172a;
}

.pf-qr-sub {
  font-size: 12px;
  color: #64748b;
  margin-top: 2px;
}

.pf-qr-svg {
  margin: 14px auto 10px;
  display: block;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 8px;
  background: #ffffff;
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.06);
}

.pf-qr-payload {
  font-size: 11px;
  font-family: monospace;
  font-weight: 700;
  color: #047857;
  background: #ecfdf5;
  display: inline-block;
  padding: 5px 12px;
  border-radius: 999px;
}

.pf-qr-note {
  font-size: 12px;
  color: #475569;
  margin-top: 10px;
  line-height: 1.45;
}
</style>