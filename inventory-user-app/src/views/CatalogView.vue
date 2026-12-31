<template>
  <van-pull-refresh v-model="refreshing" @refresh="loadCatalog">
    <div class="pf-catalog">
      <!-- Modern Search Bar -->
      <div class="pf-search-wrap">
        <van-search
          v-model="searchQuery"
          placeholder="Search product name, SKU or category..."
          shape="round"
          clearable
          background="transparent"
          class="pf-search-input"
        />
      </div>

      <!-- Category Filter Chips -->
      <div class="pf-cat-strip">
        <button
          type="button"
          class="pf-cat-pill"
          :class="{ active: selectedCategory === 'ALL' }"
          @click="selectedCategory = 'ALL'"
        >
          All ({{ products.length }})
        </button>
        <button
          v-for="cat in categories"
          :key="cat.id"
          type="button"
          class="pf-cat-pill"
          :class="{ active: selectedCategory === String(cat.id) }"
          @click="selectedCategory = String(cat.id)"
        >
          {{ cat.name || cat.category_name || `Category #${cat.id}` }}
        </button>
      </div>

      <!-- Result Count Header -->
      <div class="pf-result-head">
        <h3 class="pf-result-title">
          {{ selectedCategory === 'ALL' ? 'All Products' : activeCategoryName }}
        </h3>
        <span class="pf-result-count">{{ filteredProducts.length }} items</span>
      </div>

      <!-- Empty State -->
      <van-empty
        v-if="!loading && filteredProducts.length === 0"
        description="No matching products found"
        image-size="80"
      />

      <!-- Modern Responsive Product Grid -->
      <template v-else>
        <div class="pf-prod-grid">
          <div
            v-for="item in visibleProducts"
            :key="item.id"
            class="pf-prod-card"
            @click="openQuickRequest(item)"
          >
            <!-- Product Image / Themed Icon Visual -->
            <div
              class="pf-prod-visual"
              :style="{ background: getCategoryTheme(item.categoryName).bg }"
            >
              <img
                v-if="item.imageUrl"
                :src="item.imageUrl"
                :alt="item.name"
                class="pf-media-img"
              />
              <van-icon
                v-else
                :name="getCategoryTheme(item.categoryName).icon"
                size="38"
                :color="getCategoryTheme(item.categoryName).color"
              />

              <span class="pf-stock-badge" :class="item.statusClass">
                {{ item.statusLabel }}
              </span>
            </div>

            <!-- Card Body -->
            <div class="pf-card-body">
              <div class="pf-meta-row">
                <span class="pf-cat-label">{{ item.categoryName }}</span>
                <span class="pf-sku-text">{{ item.sku }}</span>
              </div>

              <div class="pf-prod-name">{{ item.name }}</div>

              <div class="pf-stock-line">
                Stock: <strong>{{ item.totalQty }}</strong> pcs
              </div>

              <div class="pf-price-row">
                <div class="pf-sale-price">{{ formatLkr(item.unitPrice) }}</div>

                <button
                  type="button"
                  class="pf-add-btn"
                  :disabled="item.totalQty <= 0"
                  @click.stop="openQuickRequest(item)"
                >
                  <van-icon name="plus" size="14" color="#ffffff" />
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Infinite Scroll Trigger Sentinel -->
        <div ref="loadMoreSentinelRef" class="pf-scroll-sentinel">
          <span v-if="hasMoreProducts">Loading more products...</span>
          <span v-else-if="filteredProducts.length > PAGE_SIZE">All products loaded</span>
        </div>
      </template>

      <!-- Modern Warehouse & Qty Picker Popup -->
      <van-popup
        v-model:show="showRequestPopup"
        position="bottom"
        round
        closeable
        :style="{ maxHeight: '88%' }"
      >
        <div v-if="targetProduct" class="pf-popup-box">
          <div class="pf-popup-hero">
            <div
              class="pf-popup-thumb"
              :style="{ background: getCategoryTheme(targetProduct.categoryName).bg }"
            >
              <img
                v-if="targetProduct.imageUrl"
                :src="targetProduct.imageUrl"
                :alt="targetProduct.name"
                class="pf-media-img"
              />
              <van-icon
                v-else
                :name="getCategoryTheme(targetProduct.categoryName).icon"
                size="30"
                :color="getCategoryTheme(targetProduct.categoryName).color"
              />
            </div>

            <div class="pf-popup-meta">
              <div class="pf-popup-cat">{{ targetProduct.categoryName }}</div>
              <div class="pf-popup-title">{{ targetProduct.name }}</div>
              <div class="pf-popup-sub">
                SKU: {{ targetProduct.sku }} • <strong>{{ formatLkr(targetProduct.unitPrice) }}</strong>
              </div>
            </div>
          </div>

          <div class="pf-popup-label">
            <span>Select Warehouse</span>
            <span class="pf-total-pill" :class="{ out: targetProduct.totalQty <= 0 }">
              {{ targetProduct.totalQty <= 0 ? 'Out of Stock' : `${targetProduct.totalQty} pcs total` }}
            </span>
          </div>

          <div class="pf-wh-choice-list">
            <div
              v-for="wh in targetProduct.warehouseBreakdown"
              :key="wh.warehouseId"
              class="pf-wh-choice-row"
              :class="{
                selected: String(chosenWarehouseId) === String(wh.warehouseId),
                empty: wh.quantity <= 0,
              }"
              @click="chosenWarehouseId = wh.warehouseId"
            >
              <div>
                <div class="pf-wh-name">{{ wh.warehouseName }}</div>
                <div class="pf-wh-status">{{ wh.quantity <= 0 ? 'Out of Stock' : 'Available' }}</div>
              </div>
              <strong class="pf-wh-qty" :class="{ out: wh.quantity <= 0 }">
                {{ wh.quantity <= 0 ? '0 pcs' : `${wh.quantity} pcs` }}
              </strong>
            </div>
          </div>

          <div class="pf-qty-row">
            <span>Quantity</span>
            <van-stepper
              v-model="qty"
              min="1"
              :max="Math.max(1, chosenWhQty)"
              :disabled="chosenWhQty <= 0"
            />
          </div>

          <button
            type="button"
            class="pf-confirm-btn"
            :disabled="chosenWhQty <= 0"
            @click="confirmAddToRequest"
          >
            {{ chosenWhQty <= 0 ? 'Out of Stock in Selected Warehouse' : 'Add to Request Cart' }}
          </button>
        </div>
      </van-popup>
    </div>
  </van-pull-refresh>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { Toast } from 'vant'
import { fetchInventoryOverview, formatLkr } from '../api/inventoryApi'

const emit = defineEmits(['add-to-cart', 'request-created'])

const loading = ref(false)
const refreshing = ref(false)

const categories = ref([])
const products = ref([])
const warehouses = ref([])
const warehouseStocks = ref([])

const searchQuery = ref('')
const selectedCategory = ref('ALL')

// Infinite scroll pagination
const PAGE_SIZE = 8
const visibleCount = ref(PAGE_SIZE)
const loadMoreSentinelRef = ref(null)
let loadMoreObserver = null

const showRequestPopup = ref(false)
const targetProduct = ref(null)
const chosenWarehouseId = ref(null)
const qty = ref(1)

watch([searchQuery, selectedCategory], () => {
  visibleCount.value = PAGE_SIZE
})

const getCategoryTheme = (name) => {
  const n = String(name || '').toLowerCase()
  if (n.includes('wood') || n.includes('furn') || n.includes('home') || n.includes('chair')) {
    return { icon: 'home-o', bg: '#fef3c7', color: '#b45309' }
  }
  if (n.includes('cosmetic') || n.includes('beauty') || n.includes('cream') || n.includes('soap')) {
    return { icon: 'gem-o', bg: '#fce7f3', color: '#be185d' }
  }
  if (n.includes('elec') || n.includes('phone') || n.includes('tech')) {
    return { icon: 'phone-o', bg: '#e0f2fe', color: '#0369a1' }
  }
  if (n.includes('fash') || n.includes('cloth') || n.includes('dress') || n.includes('shoe')) {
    return { icon: 'bag-o', bg: '#f3e8ff', color: '#7e22ce' }
  }
  if (n.includes('drink') || n.includes('food') || n.includes('groc')) {
    return { icon: 'smile-o', bg: '#dcfce7', color: '#15803d' }
  }
  return { icon: 'goods-collect-o', bg: '#ecfdf5', color: '#059669' }
}

const loadCatalog = async () => {
  loading.value = true
  try {
    const data = await fetchInventoryOverview()
    categories.value = Array.isArray(data?.categories) ? data.categories : []
    products.value = Array.isArray(data?.products) ? data.products : []
    warehouses.value = Array.isArray(data?.warehouses) ? data.warehouses : []
    warehouseStocks.value = Array.isArray(data?.warehouseStocks) ? data.warehouseStocks : []
    visibleCount.value = PAGE_SIZE
  } catch (err) {
    console.error('Catalog load error:', err)
    Toast.fail('Failed to load catalog')
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

const setupLoadMoreObserver = () => {
  if (loadMoreObserver) loadMoreObserver.disconnect()
  if (!loadMoreSentinelRef.value) return

  loadMoreObserver = new IntersectionObserver(
    (entries) => {
      if (entries[0]?.isIntersecting && hasMoreProducts.value) {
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
  loadCatalog()
  setupLoadMoreObserver()
})

onBeforeUnmount(() => {
  if (loadMoreObserver) loadMoreObserver.disconnect()
})

const categoryMap = computed(() => {
  const map = new Map()
  for (const c of categories.value) {
    map.set(Number(c.id), c.name || c.category_name || `Category #${c.id}`)
  }
  return map
})

const activeCategoryName = computed(() => {
  if (selectedCategory.value === 'ALL') return 'All Products'
  return categoryMap.value.get(Number(selectedCategory.value)) || 'Category'
})

const warehouseNameMap = computed(() => {
  const map = new Map()
  for (const w of warehouses.value) {
    const label = w.name || w.warehouse_name || `Warehouse #${w.id}`
    map.set(Number(w.id), w.code ? `${label} (${w.code})` : label)
  }
  return map
})

const enrichedProducts = computed(() => {
  return products.value.map((p) => {
    const pid = Number(p.id)
    const rows = warehouseStocks.value.filter(
      (ws) => Number(ws.product_id ?? ws.productId) === pid
    )

    const whMap = new Map()
    for (const w of warehouses.value) {
      whMap.set(Number(w.id), {
        warehouseId: w.id,
        warehouseName: warehouseNameMap.value.get(Number(w.id)) || `Warehouse #${w.id}`,
        quantity: 0,
      })
    }

    for (const r of rows) {
      const whId = Number(r.warehouse_id ?? r.warehouseId)
      const q = Number(r.quantity ?? r.stock_quantity ?? r.stockQuantity ?? r.qty ?? 0)
      const existing = whMap.get(whId) || {
        warehouseId: whId,
        warehouseName:
          r.warehouse_name ||
          r.warehouseName ||
          warehouseNameMap.value.get(whId) ||
          `Warehouse #${whId}`,
        quantity: 0,
      }
      existing.quantity += q
      whMap.set(whId, existing)
    }

    const warehouseBreakdown = Array.from(whMap.values())
    const totalQty = warehouseBreakdown.reduce((sum, x) => sum + x.quantity, 0)
    const reorderLevel = Number(p.reorder_level ?? p.reorderLevel ?? 5)

    let statusLabel = 'In Stock'
    let statusClass = 'in'
    if (totalQty <= 0) {
      statusLabel = 'Out of Stock'
      statusClass = 'out'
    } else if (totalQty <= reorderLevel) {
      statusLabel = 'Low Stock'
      statusClass = 'low'
    }

    return {
      id: p.id,
      name: p.name || `Product #${p.id}`,
      sku: p.sku || '-',
      imageUrl: p.image_url || p.imageUrl || p.image || '',
      categoryId: String(p.category_id ?? p.categoryId ?? ''),
      categoryName: categoryMap.value.get(Number(p.category_id ?? p.categoryId)) || 'General',
      unitPrice: Number(p.unit_price ?? p.unitPrice ?? p.price ?? 0),
      totalQty,
      statusLabel,
      statusClass,
      warehouseBreakdown,
    }
  })
})

const filteredProducts = computed(() => {
  const kw = searchQuery.value.trim().toLowerCase()
  return enrichedProducts.value.filter((item) => {
    const catOk = selectedCategory.value === 'ALL' || item.categoryId === selectedCategory.value
    if (!catOk) return false
    if (!kw) return true
    return (
      String(item.name).toLowerCase().includes(kw) ||
      String(item.sku).toLowerCase().includes(kw) ||
      String(item.categoryName).toLowerCase().includes(kw)
    )
  })
})

const visibleProducts = computed(() =>
  filteredProducts.value.slice(0, visibleCount.value)
)

const hasMoreProducts = computed(() =>
  visibleCount.value < filteredProducts.value.length
)

const openQuickRequest = (item) => {
  targetProduct.value = item
  qty.value = 1
  chosenWarehouseId.value =
    item.warehouseBreakdown.find((w) => w.quantity > 0)?.warehouseId ??
    item.warehouseBreakdown[0]?.warehouseId ??
    null
  showRequestPopup.value = true
}

const chosenWhQty = computed(() => {
  if (!targetProduct.value) return 0
  const wh = targetProduct.value.warehouseBreakdown.find(
    (w) => String(w.warehouseId) === String(chosenWarehouseId.value)
  )
  return Number(wh?.quantity ?? 0)
})

const confirmAddToRequest = () => {
  if (!targetProduct.value || chosenWhQty.value <= 0) return
  const wh = targetProduct.value.warehouseBreakdown.find(
    (w) => String(w.warehouseId) === String(chosenWarehouseId.value)
  )
  emit('add-to-cart', {
    productId: targetProduct.value.id,
    productName: targetProduct.value.name,
    sku: targetProduct.value.sku,
    unitPrice: targetProduct.value.unitPrice,
    warehouseId: wh?.warehouseId ?? null,
    warehouseName: wh?.warehouseName || 'Default Warehouse',
    quantity: qty.value,
  })
  emit('request-created')
  showRequestPopup.value = false
}
</script>

<style scoped>
.pf-catalog {
  padding: 12px 12px 28px;
  max-width: 1120px;
  margin: 0 auto;
}

.pf-scroll-sentinel {
  text-align: center;
  font-size: 12px;
  color: #64748b;
  padding: 16px 0 64px;
}

.pf-search-wrap {
  margin-bottom: 10px;
}

.pf-search-input {
  padding: 0;
}

:deep(.van-search__content) {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04);
}

.pf-cat-strip {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 10px;
  margin-bottom: 4px;
}

.pf-cat-strip::-webkit-scrollbar {
  height: 4px;
}

.pf-cat-pill {
  border: 1px solid #e2e8f0;
  background: #ffffff;
  color: #334155;
  border-radius: 999px;
  padding: 6px 14px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.2s ease;
}

.pf-cat-pill.active {
  background: #059669;
  border-color: #059669;
  color: #ffffff;
  box-shadow: 0 4px 10px rgba(5, 150, 105, 0.22);
}

.pf-result-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 4px 2px 10px;
}

.pf-result-title {
  margin: 0;
  font-size: 15px;
  font-weight: 800;
  color: #0f172a;
}

.pf-result-count {
  font-size: 12px;
  font-weight: 600;
  color: #64748b;
}

/* Modern Responsive Grid */
.pf-prod-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

@media (min-width: 640px) {
  .pf-prod-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (min-width: 960px) {
  .pf-prod-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

.pf-prod-card {
  background: #ffffff;
  border-radius: 16px;
  border: 1px solid #f1f5f9;
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.05);
  overflow: hidden;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.pf-prod-card:active {
  transform: scale(0.98);
}

.pf-prod-visual {
  height: 126px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.pf-media-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pf-stock-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  font-size: 10px;
  font-weight: 700;
  padding: 3px 8px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 2px 6px rgba(15, 23, 42, 0.08);
}

.pf-stock-badge.in { color: #059669; }
.pf-stock-badge.low { color: #d97706; }
.pf-stock-badge.out { color: #dc2626; }

.pf-card-body {
  padding: 10px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.pf-meta-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 6px;
  font-size: 10px;
  color: #64748b;
}

.pf-cat-label {
  font-weight: 700;
  text-transform: uppercase;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pf-sku-text {
  font-weight: 600;
  color: #94a3b8;
  white-space: nowrap;
}

.pf-prod-name {
  margin-top: 4px;
  font-size: 13px;
  font-weight: 700;
  color: #0f172a;
  line-height: 1.25;
}

.pf-stock-line {
  margin-top: 3px;
  font-size: 11px;
  color: #64748b;
}

.pf-price-row {
  margin-top: auto;
  padding-top: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pf-sale-price {
  font-size: 14px;
  font-weight: 800;
  color: #059669;
  font-variant-numeric: tabular-nums;
}

.pf-add-btn {
  border: none;
  background: #059669;
  color: #ffffff;
  border-radius: 999px;
  width: 28px;
  height: 28px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.pf-add-btn:disabled {
  background: #cbd5e1;
  cursor: not-allowed;
}

/* Bottom Sheet Popup */
.pf-popup-box {
  padding: 18px 16px 24px;
}

.pf-popup-hero {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.pf-popup-thumb {
  width: 68px;
  height: 68px;
  border-radius: 14px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.pf-popup-meta {
  flex: 1;
  min-width: 0;
}

.pf-popup-cat {
  font-size: 10px;
  font-weight: 800;
  text-transform: uppercase;
  color: #059669;
}

.pf-popup-title {
  font-size: 17px;
  font-weight: 800;
  color: #0f172a;
  margin-top: 2px;
}

.pf-popup-sub {
  font-size: 12px;
  color: #64748b;
  margin-top: 2px;
}

.pf-popup-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  font-weight: 800;
  color: #0f172a;
  margin-bottom: 8px;
}

.pf-total-pill {
  font-size: 11px;
  font-weight: 700;
  color: #059669;
  background: #ecfdf5;
  padding: 3px 9px;
  border-radius: 999px;
}

.pf-total-pill.out {
  color: #dc2626;
  background: #fef2f2;
}

.pf-wh-choice-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
}

.pf-wh-choice-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  cursor: pointer;
}

.pf-wh-choice-row.selected {
  border-color: #059669;
  background: #f0fdf4;
}

.pf-wh-choice-row.empty {
  opacity: 0.72;
}

.pf-wh-name {
  font-size: 13px;
  font-weight: 700;
  color: #0f172a;
}

.pf-wh-status {
  font-size: 11px;
  color: #64748b;
}

.pf-wh-qty {
  font-size: 12px;
  font-weight: 800;
  color: #059669;
}

.pf-wh-qty.out {
  color: #dc2626;
}

.pf-qty-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 14px;
  font-size: 13px;
  font-weight: 700;
  color: #0f172a;
}

.pf-confirm-btn {
  width: 100%;
  margin-top: 16px;
  border: none;
  background: #059669;
  color: #ffffff;
  font-size: 14px;
  font-weight: 800;
  padding: 12px;
  border-radius: 999px;
  cursor: pointer;
}

.pf-confirm-btn:disabled {
  background: #cbd5e1;
  color: #475569;
  cursor: not-allowed;
}
</style>