<template>
  <van-pull-refresh v-model="refreshing" @refresh="loadHomeData">
    <div class="pf-home" :class="{ 'full-focus': homeFocusMode !== 'NONE' }">
      <!-- MODE 1: Full Home View for Categories -->
      <template v-if="homeFocusMode === 'CATEGORIES'">
        <div class="pf-focus-header">
          <button type="button" class="pf-back-btn" @click="$emit('reset-home')">
            ← All Home
          </button>
          <div class="pf-focus-title-wrap">
            <span class="pf-focus-tag">CATEGORIES</span>
            <h2 class="pf-focus-title">{{ activeSectionTitle }}</h2>
          </div>
          <span class="pf-focus-pill">{{ filteredProducts.length }} items</span>
        </div>

        <div class="pf-cat-grid">
          <button
            type="button"
            class="pf-cat-card"
            :class="{ active: selectedCategory === 'ALL' }"
            @click="selectCategoryAndScroll('ALL')"
          >
            <div class="pf-cat-visual all-visual">
              <van-icon name="apps-o" size="24" color="#059669" />
            </div>
            <span class="pf-cat-title">All</span>
          </button>

          <button
            v-for="cat in categories"
            :key="cat.id"
            type="button"
            class="pf-cat-card"
            :class="{ active: selectedCategory === String(cat.id) }"
            @click="selectCategoryAndScroll(cat.id)"
          >
            <div
              class="pf-cat-visual"
              :style="{
                background: getCategoryTheme(cat.name || cat.category_name).bg,
                color: getCategoryTheme(cat.name || cat.category_name).color,
              }"
            >
              <img
                v-if="cat.image_url || cat.imageUrl || cat.image"
                :src="cat.image_url || cat.imageUrl || cat.image"
                :alt="cat.name || cat.category_name"
                class="pf-media-img"
              />
              <van-icon
                v-else
                :name="getCategoryTheme(cat.name || cat.category_name).icon"
                size="24"
              />
            </div>
            <span class="pf-cat-title">{{ cat.name || cat.category_name || `Category #${cat.id}` }}</span>
          </button>
        </div>
      </template>

      <!-- MODE 2: Full Home View for Warehouses & Their Stock -->
      <template v-else-if="homeFocusMode === 'WAREHOUSES'">
        <div class="pf-focus-header">
          <button type="button" class="pf-back-btn" @click="$emit('reset-home')">
            ← All Home
          </button>
          <div class="pf-focus-title-wrap">
            <span class="pf-focus-tag">WAREHOUSE STOCK</span>
            <h2 class="pf-focus-title">{{ activeSectionTitle }}</h2>
          </div>
          <span class="pf-focus-pill">{{ filteredProducts.length }} in stock</span>
        </div>

        <div class="pf-wh-menu-bar">
          <button
            type="button"
            class="pf-wh-menu-trigger"
            @click="showWarehouseMenu = true"
          >
            <van-icon name="shop-o" size="16" color="#059669" />
            <span class="pf-wh-menu-text">
              Warehouses: <strong>{{ selectedWarehouseName }}</strong>
            </span>
            <van-icon name="arrow-down" size="14" color="#475569" />
          </button>

          <button
            v-if="selectedWarehouseId !== 'ALL'"
            type="button"
            class="pf-wh-clear-btn"
            @click="selectedWarehouseId = 'ALL'"
          >
            Reset
          </button>
        </div>
      </template>

      <!-- MODE 3: Full Home View for Stock Actions -->
      <template v-else-if="homeFocusMode === 'STOCK_ACTIONS'">
        <div class="pf-focus-header">
          <button type="button" class="pf-back-btn" @click="$emit('reset-home')">
            ← All Home
          </button>
          <div class="pf-focus-title-wrap">
            <span class="pf-focus-tag">STOCK ACTIONS</span>
            <h2 class="pf-focus-title">Low & Out of Stock</h2>
          </div>
          <span class="pf-focus-pill">{{ filteredProducts.length }} alerts</span>
        </div>

        <div class="pf-action-strip">
          <button
            type="button"
            class="pf-action-pill active"
            @click="stockMode = 'LOW_OR_OUT'"
          >
            Low & Out of Stock
          </button>
          <button
            type="button"
            class="pf-action-pill"
            @click="$emit('open-scan')"
          >
            Scan Barcode / SKU
          </button>
          <button
            type="button"
            class="pf-action-pill"
            @click="$emit('open-cart')"
          >
            Request Cart
          </button>
        </div>
      </template>

      <!-- DEFAULT HOME VIEW -->
      <template v-else>
        <div class="pf-top-bar">
          <div class="pf-brand-row">
            <div class="pf-logo-badge">
              <van-icon name="bag-o" size="18" color="#ffffff" />
              <span>packflow</span>
            </div>
            <span class="pf-live-pill">{{ products.length }} items • Live Stock</span>
          </div>
        </div>

        <!-- Auto-Sliding Promotional Banner -->
        <div class="pf-banner-card" :style="{ background: currentSlide.gradient }">
          <div class="pf-banner-left">
            <span class="pf-banner-tag">{{ currentSlide.badge }}</span>
            <h2 class="pf-banner-title">{{ currentSlide.title }}</h2>
            <p class="pf-banner-sub">{{ currentSlide.subtitle }}</p>
            <button
              type="button"
              class="pf-banner-btn"
              @click="$emit('open-search')"
            >
              {{ currentSlide.cta }}
            </button>
          </div>

          <div class="pf-banner-right">
            <div class="pf-banner-orb"></div>
            <van-icon :name="currentSlide.icon" size="56" color="rgba(255,255,255,0.92)" />
          </div>

          <div class="pf-dots">
            <button
              v-for="(slide, idx) in banners"
              :key="slide.id"
              type="button"
              class="pf-dot"
              :class="{ active: idx === activeSlideIdx }"
              @click="activeSlideIdx = idx"
            />
          </div>
        </div>

        <!-- Shop by Categories -->
        <section class="pf-section">
          <div class="pf-section-head">
            <h3 class="pf-section-title">Shop by Categories</h3>
            <button type="button" class="pf-see-all" @click="selectCategoryAndScroll('ALL')">
              All ({{ categories.length }})
            </button>
          </div>

          <div class="pf-cat-grid">
            <button
              type="button"
              class="pf-cat-card"
              :class="{ active: selectedCategory === 'ALL' }"
              @click="selectCategoryAndScroll('ALL')"
            >
              <div class="pf-cat-visual all-visual">
                <van-icon name="apps-o" size="24" color="#059669" />
              </div>
              <span class="pf-cat-title">All</span>
            </button>

            <button
              v-for="cat in categories"
              :key="cat.id"
              type="button"
              class="pf-cat-card"
              :class="{ active: selectedCategory === String(cat.id) }"
              @click="selectCategoryAndScroll(cat.id)"
            >
              <div
                class="pf-cat-visual"
                :style="{
                  background: getCategoryTheme(cat.name || cat.category_name).bg,
                  color: getCategoryTheme(cat.name || cat.category_name).color,
                }"
              >
                <img
                  v-if="cat.image_url || cat.imageUrl || cat.image"
                  :src="cat.image_url || cat.imageUrl || cat.image"
                  :alt="cat.name || cat.category_name"
                  class="pf-media-img"
                />
                <van-icon
                  v-else
                  :name="getCategoryTheme(cat.name || cat.category_name).icon"
                  size="24"
                />
              </div>
              <span class="pf-cat-title">{{ cat.name || cat.category_name || `Category #${cat.id}` }}</span>
            </button>
          </div>
        </section>

        <!-- Compact Warehouses Menu Row -->
        <section v-if="warehouses.length > 0" class="pf-section">
          <div class="pf-wh-menu-bar">
            <button
              type="button"
              class="pf-wh-menu-trigger"
              @click="showWarehouseMenu = true"
            >
              <van-icon name="shop-o" size="16" color="#059669" />
              <span class="pf-wh-menu-text">
                Warehouses: <strong>{{ selectedWarehouseName }}</strong>
              </span>
              <span class="pf-wh-menu-meta">{{ warehouses.length }} branches</span>
              <van-icon name="arrow-down" size="14" color="#475569" />
            </button>

            <button
              v-if="selectedWarehouseId !== 'ALL'"
              type="button"
              class="pf-wh-clear-btn"
              @click="selectedWarehouseId = 'ALL'"
            >
              All
            </button>
          </div>
        </section>
      </template>

      <!-- Products Section (Auto-scroll target) -->
      <section ref="productsSectionRef" class="pf-section pf-products-anchor">
        <div v-if="homeFocusMode === 'NONE'" class="pf-section-head">
          <h3 class="pf-section-title">{{ activeSectionTitle }}</h3>
          <span class="pf-count-text">{{ filteredProducts.length }} items</span>
        </div>

        <van-empty
          v-if="!loading && filteredProducts.length === 0"
          description="No products found for this view"
          image-size="72"
        />

        <template v-else>
          <div class="pf-prod-grid" :class="{ 'full-grid': homeFocusMode !== 'NONE' }">
            <div
              v-for="prod in visibleProducts"
              :key="prod.id"
              class="pf-prod-card"
              @click="openProductModal(prod)"
            >
              <div
                class="pf-prod-visual"
                :style="{ background: getCategoryTheme(prod.categoryName).bg }"
              >
                <img
                  v-if="prod.imageUrl"
                  :src="prod.imageUrl"
                  :alt="prod.name"
                  class="pf-media-img"
                />
                <van-icon
                  v-else
                  :name="getCategoryTheme(prod.categoryName).icon"
                  size="38"
                  :color="getCategoryTheme(prod.categoryName).color"
                />

                <span class="pf-stock-badge" :class="prod.stockBadgeClass">
                  {{
                    homeFocusMode === 'WAREHOUSES' && prod.displayQty > 0
                      ? `${prod.displayQty} in WH`
                      : prod.stockBadgeText
                  }}
                </span>

                <button
                  type="button"
                  class="pf-wish-btn"
                  :class="{ saved: isWishlisted(prod.id) }"
                  aria-label="Toggle Wishlist"
                  @click.stop="toggleWishlist(prod)"
                >
                  <van-icon
                    :name="isWishlisted(prod.id) ? 'like' : 'like-o'"
                    size="15"
                    :color="isWishlisted(prod.id) ? '#e11d48' : '#334155'"
                  />
                </button>
              </div>

              <div class="pf-card-body">
                <div class="pf-meta-row">
                  <span class="pf-cat-label">{{ prod.categoryName }}</span>
                  <span class="pf-rating">⭐ {{ prod.rating }}</span>
                </div>

                <div class="pf-prod-name">{{ prod.name }}</div>

                <div class="pf-price-row">
                  <div>
                    <div class="pf-sale-price">{{ formatLkr(prod.discountedPrice) }}</div>
                    <div v-if="prod.discountPct > 0" class="pf-old-price">
                      {{ formatLkr(prod.unitPrice) }}
                    </div>
                  </div>

                  <button
                    type="button"
                    class="pf-add-btn"
                    :disabled="prod.displayQty <= 0"
                    @click.stop="quickAdd(prod)"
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
      </section>

      <!-- Warehouses Menu Popup -->
      <van-popup
        v-model:show="showWarehouseMenu"
        position="bottom"
        round
        closeable
      >
        <div class="pf-wh-sheet">
          <div class="pf-wh-sheet-title">Warehouses</div>
          <div class="pf-wh-sheet-sub">Select a branch warehouse to filter live stock</div>

          <div class="pf-wh-menu-list">
            <button
              type="button"
              class="pf-wh-menu-item"
              :class="{ active: selectedWarehouseId === 'ALL' }"
              @click="selectWarehouseFromMenu('ALL')"
            >
              <div class="pf-wh-item-left">
                <van-icon name="apps-o" size="17" />
                <span>All Warehouses</span>
              </div>
              <span class="pf-wh-item-badge">{{ totalAllWarehouseStock }} pcs</span>
            </button>

            <button
              v-for="wh in warehouses"
              :key="wh.id"
              type="button"
              class="pf-wh-menu-item"
              :class="{ active: String(selectedWarehouseId) === String(wh.id) }"
              @click="selectWarehouseFromMenu(wh.id)"
            >
              <div class="pf-wh-item-left">
                <van-icon name="shop-o" size="17" />
                <span>{{ wh.name || wh.warehouse_name || `Warehouse #${wh.id}` }}</span>
              </div>
              <span class="pf-wh-item-badge">{{ getWarehouseStockCount(wh.id) }} pcs</span>
            </button>
          </div>
        </div>
      </van-popup>

      <!-- Product Details Bottom Sheet -->
      <van-popup
        v-model:show="detailVisible"
        position="bottom"
        round
        closeable
        :style="{ maxHeight: '90%' }"
      >
        <div v-if="activeProduct" class="pf-detail-sheet">
          <div
            class="pf-detail-img-box"
            :style="{ background: getCategoryTheme(activeProduct.categoryName).bg }"
          >
            <img
              v-if="activeProduct.imageUrl"
              :src="activeProduct.imageUrl"
              :alt="activeProduct.name"
              class="pf-media-img"
            />
            <van-icon
              v-else
              :name="getCategoryTheme(activeProduct.categoryName).icon"
              size="56"
              :color="getCategoryTheme(activeProduct.categoryName).color"
            />
            <span class="pf-detail-cat-pill">{{ activeProduct.categoryName }}</span>
          </div>

          <div class="pf-detail-header">
            <div>
              <div class="pf-detail-sku">SKU: {{ activeProduct.sku }} • ⭐ {{ activeProduct.rating }}</div>
              <h3 class="pf-detail-title">{{ activeProduct.name }}</h3>
            </div>
            <div class="pf-detail-price-box">
              <div class="pf-sale-price large">{{ formatLkr(activeProduct.discountedPrice) }}</div>
              <div v-if="activeProduct.discountPct > 0" class="pf-old-price">
                {{ formatLkr(activeProduct.unitPrice) }} (-{{ activeProduct.discountPct }}%)
              </div>
            </div>
          </div>

          <p class="pf-detail-desc">
            {{
              activeProduct.description ||
              'Quality verified inventory item available across PackFlow branches with real-time warehouse stock tracking.'
            }}
          </p>

          <div class="pf-sub-heading">
            <span>Warehouse Stock Availability</span>
            <span class="pf-avail-pill" :class="{ out: activeProduct.totalQty <= 0 }">
              {{ activeProduct.totalQty <= 0 ? 'Out of Stock' : `${activeProduct.totalQty} pcs total` }}
            </span>
          </div>

          <div class="pf-wh-list">
            <div
              v-for="whRow in activeProduct.warehouseBreakdown"
              :key="whRow.warehouseId"
              class="pf-wh-row"
              :class="{
                selected: String(selectedDetailWhId) === String(whRow.warehouseId),
                empty: whRow.quantity <= 0,
              }"
              @click="selectedDetailWhId = whRow.warehouseId"
            >
              <div>
                <div class="pf-wh-name">{{ whRow.warehouseName }}</div>
                <div class="pf-wh-sub">{{ whRow.quantity <= 0 ? 'Out of Stock' : 'In Stock' }}</div>
              </div>
              <div class="pf-wh-qty" :class="{ zero: whRow.quantity <= 0 }">
                {{ whRow.quantity <= 0 ? 'Out of Stock' : `${whRow.quantity} pcs` }}
              </div>
            </div>
          </div>

          <div class="pf-qty-row">
            <span>Quantity</span>
            <van-stepper
              v-model="detailQty"
              min="1"
              :max="Math.max(1, chosenWhQty)"
              :disabled="chosenWhQty <= 0"
            />
          </div>

          <div class="pf-detail-cta-row">
            <button
              type="button"
              class="pf-secondary-cta"
              :disabled="chosenWhQty <= 0"
              @click="handleDetailAddToCart(false)"
            >
              {{ chosenWhQty <= 0 ? 'Out of Stock' : 'Add to Cart' }}
            </button>
            <button
              type="button"
              class="pf-primary-cta"
              :disabled="chosenWhQty <= 0"
              @click="handleDetailAddToCart(true)"
            >
              Buy Now
            </button>
          </div>

          <div v-if="relatedProducts.length > 0" class="pf-related-block">
            <div class="pf-sub-heading">
              <span>Related Products</span>
            </div>
            <div class="pf-related-grid">
              <div
                v-for="rel in relatedProducts"
                :key="rel.id"
                class="pf-related-card"
                @click="openProductModal(rel)"
              >
                <div class="pf-rel-name">{{ rel.name }}</div>
                <div class="pf-rel-price">{{ formatLkr(rel.discountedPrice) }}</div>
                <div class="pf-rel-stock" :class="{ out: rel.totalQty <= 0 }">
                  {{ rel.totalQty <= 0 ? 'Out of Stock' : `${rel.totalQty} in stock` }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </van-popup>
    </div>
  </van-pull-refresh>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { Toast } from 'vant'
import { fetchInventoryOverview, formatLkr } from '../api/inventoryApi'

const props = defineProps({
  externalCategoryId: { type: String, default: 'ALL' },
  externalWarehouseId: { type: String, default: 'ALL' },
  externalStockMode: { type: String, default: 'ALL' },
  homeFocusMode: { type: String, default: 'NONE' },
  filterTick: { type: Number, default: 0 },
  wishlist: { type: Array, default: () => [] },
})

const emit = defineEmits([
  'open-scan',
  'open-search',
  'open-cart',
  'add-to-cart',
  'toggle-wishlist',
  'reset-home',
  'select-category',
  'select-warehouse',
])

const loading = ref(false)
const refreshing = ref(false)

const categories = ref([])
const products = ref([])
const warehouses = ref([])
const warehouseStocks = ref([])

const selectedCategory = ref('ALL')
const selectedWarehouseId = ref('ALL')
const stockMode = ref('ALL')
const showWarehouseMenu = ref(false)

// Auto-scroll & Infinite scroll pagination state
const PAGE_SIZE = 8
const visibleCount = ref(PAGE_SIZE)
const productsSectionRef = ref(null)
const loadMoreSentinelRef = ref(null)
let loadMoreObserver = null

const banners = [
  {
    id: 1,
    badge: 'PACKFLOW SUPER SALE',
    title: 'Big Deals, Better Prices!',
    subtitle: 'Discover products you’ll love across live branches.',
    cta: 'Explore Items',
    icon: 'gift-card-o',
    gradient: 'linear-gradient(135deg, #7c3aed 0%, #c026d3 55%, #ec4899 100%)',
  },
  {
    id: 2,
    badge: 'PACKFLOW CATALOG',
    title: 'Fresh Stock Arrived!',
    subtitle: 'Browse categories & real-time warehouse availability.',
    cta: 'Explore Items',
    icon: 'shop-o',
    gradient: 'linear-gradient(135deg, #064e3b 0%, #059669 60%, #10b981 100%)',
  },
  {
    id: 3,
    badge: 'SMART INVENTORY',
    title: 'All Branches, One App',
    subtitle: 'Check stock levels and add items to your request cart.',
    cta: 'Explore Items',
    icon: 'apps-o',
    gradient: 'linear-gradient(135deg, #0f766e 0%, #059669 100%)',
  },
]

const activeSlideIdx = ref(0)
const currentSlide = computed(() => banners[activeSlideIdx.value] || banners[0])
let slideTimer = null

const detailVisible = ref(false)
const activeProduct = ref(null)
const selectedDetailWhId = ref(null)
const detailQty = ref(1)

watch(
  () => props.filterTick,
  () => {
    selectedCategory.value = props.externalCategoryId || 'ALL'
    selectedWarehouseId.value = props.externalWarehouseId || 'ALL'
    stockMode.value = props.externalStockMode || 'ALL'
  }
)

// Reset pagination whenever filters change
watch([selectedCategory, selectedWarehouseId, stockMode], () => {
  visibleCount.value = PAGE_SIZE
})

const scrollToProducts = async () => {
  await nextTick()
  productsSectionRef.value?.scrollIntoView({
    behavior: 'smooth',
    block: 'start',
  })
}

const selectCategoryAndScroll = async (categoryId) => {
  selectedCategory.value = categoryId === 'ALL' ? 'ALL' : String(categoryId)
  visibleCount.value = PAGE_SIZE
  await scrollToProducts()
}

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

const loadHomeData = async () => {
  loading.value = true
  try {
    const data = await fetchInventoryOverview()
    categories.value = Array.isArray(data?.categories) ? data.categories : []
    products.value = Array.isArray(data?.products) ? data.products : []
    warehouses.value = Array.isArray(data?.warehouses) ? data.warehouses : []
    warehouseStocks.value = Array.isArray(data?.warehouseStocks) ? data.warehouseStocks : []
    visibleCount.value = PAGE_SIZE
  } catch (err) {
    console.error('PackFlow load error:', err)
    Toast.fail('Failed to load inventory')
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
  loadHomeData()
  setupLoadMoreObserver()
  slideTimer = setInterval(() => {
    activeSlideIdx.value = (activeSlideIdx.value + 1) % banners.length
  }, 4000)
})

onBeforeUnmount(() => {
  if (slideTimer) clearInterval(slideTimer)
  if (loadMoreObserver) loadMoreObserver.disconnect()
})

const categoryMap = computed(() => {
  const map = new Map()
  for (const c of categories.value) {
    map.set(Number(c.id), c.name || c.category_name || `Category #${c.id}`)
  }
  return map
})

const warehouseNameMap = computed(() => {
  const map = new Map()
  for (const w of warehouses.value) {
    const label = w.name || w.warehouse_name || `Warehouse #${w.id}`
    map.set(Number(w.id), w.code ? `${label} (${w.code})` : label)
  }
  return map
})

const selectedWarehouseName = computed(() => {
  if (selectedWarehouseId.value === 'ALL') return 'All Warehouses'
  const wh = warehouses.value.find((w) => String(w.id) === String(selectedWarehouseId.value))
  return wh?.name || wh?.warehouse_name || `Warehouse #${selectedWarehouseId.value}`
})

const getWarehouseStockCount = (whId) => {
  return warehouseStocks.value
    .filter((ws) => Number(ws.warehouse_id ?? ws.warehouseId) === Number(whId))
    .reduce((sum, ws) => sum + Number(ws.quantity ?? ws.stock_quantity ?? ws.stockQuantity ?? ws.qty ?? 0), 0)
}

const totalAllWarehouseStock = computed(() =>
  warehouseStocks.value.reduce(
    (sum, ws) => sum + Number(ws.quantity ?? ws.stock_quantity ?? ws.stockQuantity ?? ws.qty ?? 0),
    0
  )
)

const selectWarehouseFromMenu = async (whId) => {
  stockMode.value = 'ALL'
  selectedWarehouseId.value = whId === 'ALL' ? 'ALL' : String(whId)
  showWarehouseMenu.value = false
  await scrollToProducts()
}

const enrichedProducts = computed(() => {
  return products.value.map((p, idx) => {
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

    for (const ws of rows) {
      const whId = Number(ws.warehouse_id ?? ws.warehouseId)
      const qty = Number(ws.quantity ?? ws.stock_quantity ?? ws.stockQuantity ?? ws.qty ?? 0)
      const current = whMap.get(whId) || {
        warehouseId: whId,
        warehouseName:
          ws.warehouse_name ||
          ws.warehouseName ||
          warehouseNameMap.value.get(whId) ||
          `Warehouse #${whId}`,
        quantity: 0,
      }
      current.quantity += qty
      whMap.set(whId, current)
    }

    const warehouseBreakdown = Array.from(whMap.values())
    const totalQty = warehouseBreakdown.reduce((sum, r) => sum + r.quantity, 0)
    const displayQty =
      selectedWarehouseId.value === 'ALL'
        ? totalQty
        : warehouseBreakdown.find((r) => String(r.warehouseId) === String(selectedWarehouseId.value))
            ?.quantity ?? 0

    const unitPrice = Number(p.unit_price ?? p.unitPrice ?? p.price ?? 0)
    const discountPct = Number(p.discount_pct ?? p.discountPct ?? 0)
    const discountedPrice =
      discountPct > 0 ? Math.max(0, Math.round(unitPrice * (1 - discountPct / 100))) : unitPrice
    const reorderLevel = Number(p.reorder_level ?? p.reorderLevel ?? 5)

    let stockBadgeText = 'In Stock'
    let stockBadgeClass = 'in'
    if (displayQty <= 0) {
      stockBadgeText = 'Out of Stock'
      stockBadgeClass = 'out'
    } else if (displayQty <= reorderLevel) {
      stockBadgeText = 'Low Stock'
      stockBadgeClass = 'low'
    }

    const rating = Number(p.rating ?? (4.4 + ((idx * 13) % 6) / 10)).toFixed(1)

    return {
      id: p.id,
      name: p.name || `Product #${p.id}`,
      sku: p.sku || '-',
      description: p.description || '',
      imageUrl: p.image_url || p.imageUrl || p.image || '',
      categoryId: String(p.category_id ?? p.categoryId ?? ''),
      categoryName: categoryMap.value.get(Number(p.category_id ?? p.categoryId)) || 'General',
      unitPrice,
      discountPct,
      discountedPrice,
      reorderLevel,
      totalQty,
      displayQty,
      stockBadgeText,
      stockBadgeClass,
      rating,
      warehouseBreakdown,
    }
  })
})

const activeSectionTitle = computed(() => {
  if (stockMode.value === 'LOW_OR_OUT' || props.homeFocusMode === 'STOCK_ACTIONS') {
    return 'Low & Out of Stock'
  }
  if (selectedWarehouseId.value !== 'ALL' || props.homeFocusMode === 'WAREHOUSES') {
    const wh = warehouses.value.find((w) => String(w.id) === String(selectedWarehouseId.value))
    return `${wh?.name || wh?.warehouse_name || 'Warehouse'} Stock`
  }
  if (selectedCategory.value !== 'ALL') {
    return categoryMap.value.get(Number(selectedCategory.value)) || 'Category Products'
  }
  if (props.homeFocusMode === 'CATEGORIES') {
    return 'All Category Products'
  }
  return 'Recommended For You'
})

const filteredProducts = computed(() => {
  return enrichedProducts.value.filter((item) => {
    if (selectedCategory.value !== 'ALL' && item.categoryId !== selectedCategory.value) {
      return false
    }
    if (selectedWarehouseId.value !== 'ALL' && item.displayQty <= 0) {
      return false
    }
    if (stockMode.value === 'LOW_OR_OUT' && item.displayQty > item.reorderLevel) {
      return false
    }
    return true
  })
})

const visibleProducts = computed(() =>
  filteredProducts.value.slice(0, visibleCount.value)
)

const hasMoreProducts = computed(() =>
  visibleCount.value < filteredProducts.value.length
)

const isWishlisted = (prodId) =>
  props.wishlist.some((w) => String(w.id ?? w.productId) === String(prodId))

const toggleWishlist = (prod) => {
  emit('toggle-wishlist', prod)
}

const quickAdd = (prod) => {
  if (prod.displayQty <= 0) return
  const targetWh =
    selectedWarehouseId.value !== 'ALL'
      ? prod.warehouseBreakdown.find((w) => String(w.warehouseId) === String(selectedWarehouseId.value))
      : prod.warehouseBreakdown.find((w) => w.quantity > 0) || prod.warehouseBreakdown[0]

  emit('add-to-cart', {
    productId: prod.id,
    productName: prod.name,
    sku: prod.sku,
    unitPrice: prod.discountedPrice,
    warehouseId: targetWh?.warehouseId ?? null,
    warehouseName: targetWh?.warehouseName || 'Default Warehouse',
    quantity: 1,
  })
}

const openProductModal = (prod) => {
  activeProduct.value = prod
  detailQty.value = 1
  const preferredWh =
    selectedWarehouseId.value !== 'ALL'
      ? Number(selectedWarehouseId.value)
      : prod.warehouseBreakdown.find((w) => w.quantity > 0)?.warehouseId ??
        prod.warehouseBreakdown[0]?.warehouseId ??
        null
  selectedDetailWhId.value = preferredWh
  detailVisible.value = true
}

const chosenWhQty = computed(() => {
  if (!activeProduct.value) return 0
  const row = activeProduct.value.warehouseBreakdown.find(
    (w) => String(w.warehouseId) === String(selectedDetailWhId.value)
  )
  return Number(row?.quantity ?? 0)
})

const handleDetailAddToCart = (buyNow) => {
  if (!activeProduct.value || chosenWhQty.value <= 0) return
  const whEntry = activeProduct.value.warehouseBreakdown.find(
    (w) => String(w.warehouseId) === String(selectedDetailWhId.value)
  )
  emit('add-to-cart', {
    productId: activeProduct.value.id,
    productName: activeProduct.value.name,
    sku: activeProduct.value.sku,
    unitPrice: activeProduct.value.discountedPrice,
    warehouseId: whEntry?.warehouseId ?? null,
    warehouseName: whEntry?.warehouseName || 'Default Warehouse',
    quantity: detailQty.value,
  })
  detailVisible.value = false
  if (buyNow) {
    emit('open-cart')
  }
}

const relatedProducts = computed(() => {
  if (!activeProduct.value) return []
  return enrichedProducts.value
    .filter(
      (p) =>
        String(p.id) !== String(activeProduct.value.id) &&
        p.categoryId === activeProduct.value.categoryId
    )
    .slice(0, 4)
})
</script>

<style scoped>
.pf-home {
  padding: 12px 12px 28px;
  max-width: 1120px;
  margin: 0 auto;
}

.pf-home.full-focus {
  max-width: 100%;
  padding: 14px 14px 32px;
}

.pf-products-anchor {
  scroll-margin-top: 72px;
}

.pf-scroll-sentinel {
  text-align: center;
  font-size: 12px;
  color: #64748b;
  padding: 16px 0 64px;
}

/* Full Focus Header */
.pf-focus-header {
  background: linear-gradient(135deg, #064e3b 0%, #059669 55%, #10b981 100%);
  color: #ffffff;
  border-radius: 18px;
  padding: 14px 16px;
  margin-bottom: 14px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  box-shadow: 0 8px 20px rgba(5, 150, 105, 0.2);
}

.pf-back-btn {
  border: 1px solid rgba(255, 255, 255, 0.35);
  background: rgba(255, 255, 255, 0.16);
  color: #ffffff;
  font-size: 12px;
  font-weight: 700;
  padding: 7px 13px;
  border-radius: 999px;
  cursor: pointer;
}

.pf-focus-title-wrap {
  flex: 1;
  min-width: 150px;
}

.pf-focus-tag {
  font-size: 10px;
  font-weight: 800;
  background: rgba(255, 255, 255, 0.2);
  padding: 2px 8px;
  border-radius: 999px;
}

.pf-focus-title {
  margin: 4px 0 0;
  font-size: 20px;
  font-weight: 900;
}

.pf-focus-pill {
  font-size: 12px;
  font-weight: 700;
  background: #ffffff;
  color: #047857;
  padding: 5px 12px;
  border-radius: 999px;
}

/* Compact Warehouses Menu Bar */
.pf-wh-menu-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
}

.pf-wh-menu-trigger {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  height: 44px;
  padding: 0 14px;
  border-radius: 14px;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  color: #0f172a;
  font-size: 13px;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04);
}

.pf-wh-menu-trigger:active {
  background: #f0fdf4;
  border-color: #059669;
}

.pf-wh-menu-text {
  flex: 1;
  min-width: 0;
  text-align: left;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #334155;
}

.pf-wh-menu-text strong {
  color: #047857;
  font-weight: 800;
}

.pf-wh-menu-meta {
  font-size: 11px;
  font-weight: 700;
  color: #64748b;
  white-space: nowrap;
}

.pf-wh-clear-btn {
  height: 44px;
  padding: 0 14px;
  border-radius: 14px;
  border: 1px solid #059669;
  background: #ecfdf5;
  color: #047857;
  font-size: 12px;
  font-weight: 800;
  white-space: nowrap;
  cursor: pointer;
}

/* Warehouses Bottom Sheet Menu */
.pf-wh-sheet {
  padding: 18px 16px 24px;
}

.pf-wh-sheet-title {
  font-size: 17px;
  font-weight: 800;
  color: #0f172a;
}

.pf-wh-sheet-sub {
  font-size: 12px;
  color: #64748b;
  margin-top: 2px;
  margin-bottom: 12px;
}

.pf-wh-menu-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.pf-wh-menu-item {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 14px;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  color: #0f172a;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.pf-wh-menu-item.active {
  border-color: #059669;
  background: #059669;
  color: #ffffff;
}

.pf-wh-item-left {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.pf-wh-item-left span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pf-wh-item-badge {
  font-size: 11px;
  font-weight: 800;
  padding: 3px 9px;
  border-radius: 999px;
  background: #ecfdf5;
  color: #047857;
  white-space: nowrap;
}

.pf-wh-menu-item.active .pf-wh-item-badge {
  background: rgba(255, 255, 255, 0.22);
  color: #ffffff;
}

/* Stock Actions Strip */
.pf-action-strip {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 6px;
  margin-bottom: 14px;
}

.pf-action-pill {
  border: 1px solid #059669;
  background: #ffffff;
  color: #047857;
  font-size: 12px;
  font-weight: 700;
  padding: 7px 14px;
  border-radius: 999px;
  white-space: nowrap;
  cursor: pointer;
}

.pf-action-pill.active {
  background: #059669;
  color: #ffffff;
}

.pf-top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.pf-brand-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pf-logo-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: linear-gradient(135deg, #7c3aed 0%, #ec4899 100%);
  color: #ffffff;
  font-weight: 800;
  font-size: 14px;
  padding: 5px 11px;
  border-radius: 999px;
  letter-spacing: 0.3px;
}

.pf-live-pill {
  font-size: 11px;
  font-weight: 700;
  color: #047857;
  background: #ecfdf5;
  padding: 4px 10px;
  border-radius: 999px;
}

/* Promotional Banner */
.pf-banner-card {
  position: relative;
  border-radius: 22px;
  padding: 20px 18px 28px;
  color: #ffffff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  overflow: hidden;
  margin-bottom: 18px;
  box-shadow: 0 10px 24px rgba(124, 58, 237, 0.22);
  transition: background 0.4s ease;
}

.pf-banner-left {
  max-width: 68%;
  z-index: 2;
}

.pf-banner-tag {
  display: inline-block;
  font-size: 10px;
  font-weight: 800;
  background: rgba(255, 255, 255, 0.22);
  padding: 3px 9px;
  border-radius: 999px;
  letter-spacing: 0.4px;
}

.pf-banner-title {
  margin: 8px 0 4px;
  font-size: 20px;
  font-weight: 900;
  line-height: 1.2;
}

@media (min-width: 768px) {
  .pf-banner-title {
    font-size: 26px;
  }
}

.pf-banner-sub {
  margin: 0 0 12px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.92);
}

.pf-banner-btn {
  border: none;
  background: #ffffff;
  color: #1e1b4b;
  font-weight: 800;
  font-size: 12px;
  padding: 8px 16px;
  border-radius: 999px;
  cursor: pointer;
}

.pf-banner-right {
  position: relative;
  width: 86px;
  height: 86px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pf-banner-orb {
  position: absolute;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.16);
}

.pf-dots {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 6px;
}

.pf-dot {
  width: 7px;
  height: 7px;
  border-radius: 999px;
  border: none;
  background: rgba(255, 255, 255, 0.45);
  padding: 0;
  cursor: pointer;
}

.pf-dot.active {
  width: 20px;
  background: #ffffff;
}

/* Sections */
.pf-section {
  margin-bottom: 18px;
}

.pf-section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.pf-section-title {
  margin: 0;
  font-size: 15px;
  font-weight: 800;
  color: #0f172a;
}

.pf-see-all {
  border: none;
  background: transparent;
  color: #059669;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
}

.pf-count-text {
  font-size: 12px;
  color: #64748b;
}

/* Clean Grid Categories */
.pf-cat-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 16px;
}

@media (min-width: 640px) {
  .pf-cat-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

@media (min-width: 960px) {
  .pf-cat-grid {
    grid-template-columns: repeat(6, minmax(0, 1fr));
  }
}

.pf-cat-card {
  border: 1px solid #e2e8f0;
  background: #ffffff;
  border-radius: 16px;
  padding: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7px;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04);
}

.pf-cat-card.active {
  border-color: #059669;
  background: #f0fdf4;
  box-shadow: 0 6px 14px rgba(5, 150, 105, 0.14);
}

.pf-cat-visual {
  width: 100%;
  height: 68px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.all-visual {
  background: #ecfdf5;
}

.pf-cat-title {
  font-size: 12px;
  font-weight: 700;
  color: #1e293b;
  text-align: center;
  line-height: 1.2;
  word-break: break-word;
}

.pf-cat-card.active .pf-cat-title {
  color: #047857;
}

/* Products Grid */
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

.pf-prod-grid.full-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

@media (min-width: 640px) {
  .pf-prod-grid.full-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (min-width: 960px) {
  .pf-prod-grid.full-grid {
    grid-template-columns: repeat(5, minmax(0, 1fr));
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
  background: rgba(255, 255, 255, 0.92);
}

.pf-stock-badge.in { color: #059669; }
.pf-stock-badge.low { color: #d97706; }
.pf-stock-badge.out { color: #dc2626; }

.pf-wish-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: none;
  background: rgba(255, 255, 255, 0.94);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 2px 6px rgba(15, 23, 42, 0.08);
}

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
  font-size: 10px;
  color: #64748b;
}

.pf-cat-label {
  font-weight: 700;
  text-transform: uppercase;
}

.pf-rating {
  font-weight: 700;
  color: #d97706;
}

.pf-prod-name {
  margin-top: 3px;
  font-size: 13px;
  font-weight: 700;
  color: #0f172a;
  line-height: 1.25;
}

.pf-price-row {
  margin-top: auto;
  padding-top: 8px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.pf-sale-price {
  font-size: 13px;
  font-weight: 800;
  color: #059669;
  font-variant-numeric: tabular-nums;
}

.pf-sale-price.large {
  font-size: 17px;
}

.pf-old-price {
  font-size: 11px;
  color: #94a3b8;
  text-decoration: line-through;
  font-variant-numeric: tabular-nums;
}

.pf-add-btn {
  border: none;
  background: #059669;
  color: #ffffff;
  font-size: 11px;
  font-weight: 700;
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
  color: #475569;
  cursor: not-allowed;
}

/* Detail Sheet */
.pf-detail-sheet {
  padding: 16px;
}

.pf-detail-img-box {
  height: 155px;
  border-radius: 16px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  margin-bottom: 12px;
}

.pf-detail-cat-pill {
  position: absolute;
  bottom: 10px;
  left: 10px;
  background: rgba(255, 255, 255, 0.92);
  color: #0f172a;
  font-size: 11px;
  font-weight: 700;
  padding: 4px 10px;
  border-radius: 999px;
}

.pf-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 10px;
}

.pf-detail-sku {
  font-size: 11px;
  color: #64748b;
}

.pf-detail-title {
  margin: 2px 0 0;
  font-size: 18px;
  font-weight: 800;
  color: #0f172a;
}

.pf-detail-price-box {
  text-align: right;
}

.pf-detail-desc {
  margin: 8px 0 0;
  font-size: 12px;
  color: #475569;
  line-height: 1.45;
}

.pf-sub-heading {
  margin: 14px 0 8px;
  font-size: 13px;
  font-weight: 800;
  color: #0f172a;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pf-avail-pill {
  font-size: 11px;
  font-weight: 700;
  color: #059669;
  background: #ecfdf5;
  padding: 3px 9px;
  border-radius: 999px;
}

.pf-avail-pill.out {
  color: #dc2626;
  background: #fef2f2;
}

.pf-wh-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.pf-wh-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  cursor: pointer;
}

.pf-wh-row.selected {
  border-color: #059669;
  background: #f0fdf4;
}

.pf-wh-row.empty {
  opacity: 0.78;
}

.pf-wh-name {
  font-size: 13px;
  font-weight: 700;
  color: #0f172a;
}

.pf-wh-sub {
  font-size: 11px;
  color: #64748b;
}

.pf-wh-qty {
  font-size: 12px;
  font-weight: 800;
  color: #059669;
}

.pf-wh-qty.zero {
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

.pf-detail-cta-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: 14px;
}

.pf-secondary-cta {
  border: 1px solid #059669;
  background: #ecfdf5;
  color: #047857;
  font-weight: 800;
  font-size: 13px;
  padding: 11px;
  border-radius: 999px;
  cursor: pointer;
}

.pf-primary-cta {
  border: none;
  background: #059669;
  color: #ffffff;
  font-weight: 800;
  font-size: 13px;
  padding: 11px;
  border-radius: 999px;
  cursor: pointer;
}

.pf-secondary-cta:disabled,
.pf-primary-cta:disabled {
  background: #e2e8f0;
  border-color: #e2e8f0;
  color: #64748b;
  cursor: not-allowed;
}

.pf-related-block {
  margin-top: 16px;
}

.pf-related-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
}

.pf-related-card {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 10px;
  cursor: pointer;
}

.pf-rel-name {
  font-size: 12px;
  font-weight: 700;
  color: #0f172a;
}

.pf-rel-price {
  font-size: 12px;
  font-weight: 800;
  color: #059669;
  margin-top: 2px;
}

.pf-rel-stock {
  font-size: 10px;
  color: #64748b;
  margin-top: 2px;
}

.pf-rel-stock.out {
  color: #dc2626;
  font-weight: 700;
}
</style>