<template>
  <!-- Not logged in: show Sign In / Register screen -->
  <AuthView
    v-if="!currentUser"
    @authenticated="onAuthenticated"
  />

  <!-- Logged in: show PackFlow app -->
  <div v-else class="app-shell">
    <!-- Top Bar (Mobile + Desktop) -->
    <header class="custom-top-bar">
      <div class="top-bar-left">
        <button
          type="button"
          class="top-menu-btn"
          title="Open Menu"
          aria-label="Open menu"
          @click="openDrawer"
        >
          <van-icon name="bars" size="21" color="#ffffff" />
        </button>
        <div class="top-bar-title">{{ currentTitle }}</div>
      </div>

      <!-- Desktop Quick Links -->
      <nav class="desktop-nav">
        <button
          type="button"
          class="desk-link"
          :class="{ active: activeTab === 'home' && homeFocusMode === 'NONE' }"
          @click="resetToAllHome"
        >
          Home
        </button>
        <button
          type="button"
          class="desk-link"
          :class="{ active: activeTab === 'search' }"
          @click="activeTab = 'search'"
        >
          Explore
        </button>
        <button
          type="button"
          class="desk-link"
          :class="{ active: activeTab === 'scan' }"
          @click="activeTab = 'scan'"
        >
          Scan
        </button>
        <button
          type="button"
          class="desk-link"
          :class="{ active: activeTab === 'requests' }"
          @click="activeTab = 'requests'"
        >
          Requests
        </button>
      </nav>

      <div class="top-bar-actions">
        <button
          type="button"
          class="top-icon-btn"
          title="Wishlist"
          @click="wishlistOpen = true"
        >
          <van-icon name="like-o" size="18" color="#ffffff" />
          <span v-if="wishlist.length > 0" class="badge-dot pink">{{ wishlist.length }}</span>
        </button>

        <button
          type="button"
          class="top-icon-btn"
          title="Cart / Stock Request"
          @click="activeTab = 'cart'"
        >
          <van-icon name="shopping-cart-o" size="19" color="#ffffff" />
          <span v-if="cartCount > 0" class="badge-dot">{{ cartCount }}</span>
        </button>

        <button
          type="button"
          class="top-icon-btn"
          title="Refresh"
          @click="handleRefresh"
        >
          <van-icon name="replay" size="18" color="#ffffff" :class="{ spinning: syncingMenu }" />
        </button>
      </div>
    </header>

    <!-- Main Screen Content -->
    <main class="app-content">
      <HomeView
        v-if="activeTab === 'home'"
        :key="`home-${refreshNonce}`"
        :external-category-id="externalCategoryId"
        :external-warehouse-id="externalWarehouseId"
        :external-stock-mode="externalStockMode"
        :home-focus-mode="homeFocusMode"
        :filter-tick="filterTick"
        :wishlist="wishlist"
        @open-scan="activeTab = 'scan'"
        @open-search="activeTab = 'search'"
        @open-cart="activeTab = 'cart'"
        @add-to-cart="addToCart"
        @toggle-wishlist="toggleWishlist"
        @reset-home="resetToAllHome"
        @select-category="selectCategoryFromMenu"
        @select-warehouse="selectWarehouseFromMenu"
      />
      <CatalogView
        v-else-if="activeTab === 'search'"
        :key="`search-${refreshNonce}`"
        @request-created="onRequestCreated"
        @add-to-cart="addToCart"
      />
      <ScanView
        v-else-if="activeTab === 'scan'"
        :key="`scan-${refreshNonce}`"
        @add-to-cart="addToCart"
      />
      <RequestCartView
        v-else-if="activeTab === 'cart'"
        :cart="cart"
        @update-qty="updateCartQty"
        @remove-item="removeFromCart"
        @request-submitted="onRequestSubmitted"
      />
      <RequestsView
        v-else-if="activeTab === 'requests'"
        :key="`requests-${refreshNonce}-${requestsNonce}`"
      />
      <ProfileView
        v-else-if="activeTab === 'profile'"
        :key="`profile-${refreshNonce}-${authNonce}`"
        :wishlist-count="wishlist.length"
        :cart-count="cartCount"
        @logout="onLogout"
        @open-requests="activeTab = 'requests'"
        @open-wishlist="wishlistOpen = true"
      />
    </main>

    <!-- Wishlist Bottom Sheet -->
    <van-popup
      v-model:show="wishlistOpen"
      position="bottom"
      round
      closeable
      :style="{ maxHeight: '80%' }"
    >
      <div class="wl-sheet">
        <div class="wl-head">
          <div class="wl-kicker">SAVED ITEMS</div>
          <h3 class="wl-title">My Wishlist ({{ wishlist.length }})</h3>
        </div>

        <van-empty
          v-if="wishlist.length === 0"
          description="No items saved in your wishlist yet"
          image-size="70"
        />

        <div v-else class="wl-list">
          <div
            v-for="item in wishlist"
            :key="item.productId"
            class="wl-card"
          >
            <div>
              <div class="wl-name">{{ item.name }}</div>
              <div class="wl-meta">
                SKU: {{ item.sku || '-' }} • {{ item.categoryName || 'General' }}
              </div>
              <div class="wl-price">Rs. {{ Number(item.unitPrice || 0).toLocaleString() }}</div>
            </div>
            <div class="wl-actions">
              <button
                type="button"
                class="wl-add-btn"
                @click="addWishlistItemToCart(item)"
              >
                Add
              </button>
              <button
                type="button"
                class="wl-remove-btn"
                @click="toggleWishlist({ id: item.productId })"
              >
                <van-icon name="delete-o" size="16" color="#ef4444" />
              </button>
            </div>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- Modern Top-Left Slide Drawer -->
    <van-popup
      v-model:show="drawerOpen"
      position="left"
      :style="{ width: '80%', maxWidth: '320px', height: '100%' }"
    >
      <div class="modern-drawer">
        <div class="md-header">
          <div class="md-brand-row">
            <span class="md-brand">packflow</span>
            <button
              type="button"
              class="md-close-btn"
              aria-label="Close menu"
              @click="drawerOpen = false"
            >
              ✕
            </button>
          </div>
          <div class="md-sub">Inventory & Marketplace</div>
        </div>

        <div class="md-body">
          <button
            type="button"
            class="md-nav-item"
            :class="{ active: activeTab === 'home' && homeFocusMode === 'NONE' }"
            @click="resetToAllHome"
          >
            <van-icon name="wap-home-o" size="19" />
            <span>Home</span>
          </button>

          <div class="md-accordion">
            <button
              type="button"
              class="md-nav-item expand-btn"
              :class="{ open: openGroup === 'categories' || homeFocusMode === 'CATEGORIES' }"
              @click="onClickCategoriesGroup"
            >
              <span class="md-left-group">
                <van-icon name="apps-o" size="19" />
                <span>Categories</span>
              </span>
              <span class="md-right-group">
                <span class="md-count">{{ categories.length }}</span>
                <van-icon :name="openGroup === 'categories' ? 'arrow-down' : 'arrow'" size="14" />
              </span>
            </button>

            <div v-if="openGroup === 'categories'" class="md-sub-list">
              <button
                type="button"
                class="md-sub-item"
                :class="{ active: homeFocusMode === 'CATEGORIES' && externalCategoryId === 'ALL' }"
                @click="openFullCategoriesHome"
              >
                All Categories
              </button>
              <button
                v-for="cat in categories"
                :key="cat.id"
                type="button"
                class="md-sub-item"
                :class="{ active: externalCategoryId === String(cat.id) }"
                @click="selectCategoryFromMenu(cat.id)"
              >
                {{ cat.name || cat.category_name || `Category #${cat.id}` }}
              </button>
            </div>
          </div>

          <div class="md-accordion">
            <button
              type="button"
              class="md-nav-item expand-btn"
              :class="{ open: openGroup === 'warehouses' || homeFocusMode === 'WAREHOUSES' }"
              @click="onClickWarehousesGroup"
            >
              <span class="md-left-group">
                <van-icon name="shop-o" size="19" />
                <span>Warehouses</span>
              </span>
              <span class="md-right-group">
                <span class="md-count">{{ warehouses.length }}</span>
                <van-icon :name="openGroup === 'warehouses' ? 'arrow-down' : 'arrow'" size="14" />
              </span>
            </button>

            <div v-if="openGroup === 'warehouses'" class="md-sub-list">
              <button
                v-for="wh in warehouses"
                :key="wh.id"
                type="button"
                class="md-sub-item"
                :class="{ active: externalWarehouseId === String(wh.id) }"
                @click="selectWarehouseFromMenu(wh.id)"
              >
                {{ wh.name || wh.warehouse_name || `Warehouse #${wh.id}` }}
              </button>
            </div>
          </div>

          <div class="md-accordion">
            <button
              type="button"
              class="md-nav-item expand-btn"
              :class="{ open: openGroup === 'stockActions' || homeFocusMode === 'STOCK_ACTIONS' }"
              @click="onClickStockActionsGroup"
            >
              <span class="md-left-group">
                <van-icon name="todo-list-o" size="19" />
                <span>Stock Actions</span>
              </span>
              <van-icon :name="openGroup === 'stockActions' ? 'arrow-down' : 'arrow'" size="14" />
            </button>

            <div v-if="openGroup === 'stockActions'" class="md-sub-list">
              <button
                type="button"
                class="md-sub-item"
                :class="{ active: externalStockMode === 'LOW_OR_OUT' }"
                @click="selectLowStockFromMenu"
              >
                Low & Out of Stock
              </button>
              <button
                type="button"
                class="md-sub-item"
                @click="goTabFromMenu('scan')"
              >
                Scan Barcode / SKU
              </button>
              <button
                type="button"
                class="md-sub-item"
                @click="goTabFromMenu('cart')"
              >
                Request Cart ({{ cartCount }})
              </button>
            </div>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- Bottom Navigation Bar (Mobile) -->
    <nav class="bottom-nav">
      <button
        type="button"
        class="nav-item"
        :class="{ active: activeTab === 'home' }"
        @click="resetToAllHome"
      >
        <van-icon name="wap-home-o" size="21" />
        <span>Home</span>
      </button>

      <button
        type="button"
        class="nav-item"
        :class="{ active: activeTab === 'search' }"
        @click="activeTab = 'search'"
      >
        <van-icon name="search" size="21" />
        <span>Explore</span>
      </button>

      <button
        type="button"
        class="nav-scan-btn"
        title="Scan Barcode / QR"
        @click="activeTab = 'scan'"
      >
        <van-icon name="scan" size="25" color="#ffffff" />
      </button>

      <button
        type="button"
        class="nav-item"
        :class="{ active: activeTab === 'requests' }"
        @click="activeTab = 'requests'"
      >
        <van-icon name="orders-o" size="21" />
        <span>Requests</span>
      </button>

      <button
        type="button"
        class="nav-item"
        :class="{ active: activeTab === 'profile' }"
        @click="activeTab = 'profile'"
      >
        <van-icon name="user-o" size="21" />
        <span>Account</span>
      </button>
    </nav>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { Toast } from 'vant'
import { useAuthStore } from './stores/auth'
import { clearAppAuthTokens, fetchInventoryOverview } from './api/inventoryApi'
import AuthView from './views/AuthView.vue'
import HomeView from './views/HomeView.vue'
import CatalogView from './views/CatalogView.vue'
import ScanView from './views/ScanView.vue'
import RequestCartView from './views/RequestCartView.vue'
import RequestsView from './views/RequestsView.vue'
import ProfileView from './views/ProfileView.vue'

const WISHLIST_KEY = 'packflow_wishlist_v1'

const authStore = useAuthStore()
const currentUser = computed(() => authStore.user)

const activeTab = ref('home')
const refreshNonce = ref(0)
const requestsNonce = ref(0)
const authNonce = ref(0)
const cart = ref([])
const wishlist = ref([])
const wishlistOpen = ref(false)

const drawerOpen = ref(false)
const syncingMenu = ref(false)
const categories = ref([])
const warehouses = ref([])
const openGroup = ref(null)

const homeFocusMode = ref('NONE')
const externalCategoryId = ref('ALL')
const externalWarehouseId = ref('ALL')
const externalStockMode = ref('ALL')
const filterTick = ref(0)

const titles = {
  home: 'packflow',
  search: 'Explore Products',
  scan: 'Barcode / QR Scanner',
  cart: 'Cart & Checkout',
  requests: 'My Requests',
  profile: 'My Account',
}

const currentTitle = computed(() => titles[activeTab.value] || 'packflow')
const cartCount = computed(() => cart.value.reduce((s, i) => s + Number(i.quantity || 0), 0))

const saveWishlist = () => {
  try {
    localStorage.setItem(WISHLIST_KEY, JSON.stringify(wishlist.value))
  } catch {
    // ignore storage errors
  }
}

const toggleWishlist = (prod) => {
  const id = prod?.id ?? prod?.productId
  const idx = wishlist.value.findIndex((w) => String(w.productId) === String(id))
  if (idx >= 0) {
    wishlist.value.splice(idx, 1)
    Toast('Removed from Wishlist')
  } else {
    wishlist.value.push({
      id,
      productId: id,
      name: prod.name || `Product #${id}`,
      sku: prod.sku || '-',
      unitPrice: Number(prod.discountedPrice ?? prod.unitPrice ?? 0),
      categoryName: prod.categoryName || 'General',
    })
    Toast.success('Saved to Wishlist')
  }
  saveWishlist()
}

const addWishlistItemToCart = (item) => {
  addToCart({
    productId: item.productId,
    productName: item.name,
    sku: item.sku,
    unitPrice: item.unitPrice,
    warehouseId: null,
    warehouseName: 'Default Warehouse',
    quantity: 1,
  })
}

const loadMenuData = async () => {
  if (!currentUser.value) return
  syncingMenu.value = true
  try {
    const data = await fetchInventoryOverview()
    if (data?.unauthorized) {
      onLogout()
      return
    }
    categories.value = Array.isArray(data?.categories) ? data.categories : []
    warehouses.value = Array.isArray(data?.warehouses) ? data.warehouses : []
  } catch (err) {
    console.error('Menu load error:', err)
  } finally {
    syncingMenu.value = false
  }
}

const openDrawer = () => {
  drawerOpen.value = true
  if (categories.value.length === 0 || warehouses.value.length === 0) {
    loadMenuData()
  }
}

const handleRefresh = () => {
  refreshNonce.value += 1
  loadMenuData()
}

const resetToAllHome = () => {
  homeFocusMode.value = 'NONE'
  externalCategoryId.value = 'ALL'
  externalWarehouseId.value = 'ALL'
  externalStockMode.value = 'ALL'
  filterTick.value += 1
  activeTab.value = 'home'
  drawerOpen.value = false
}

const onClickCategoriesGroup = () => {
  openGroup.value = openGroup.value === 'categories' ? null : 'categories'
  homeFocusMode.value = 'CATEGORIES'
  externalCategoryId.value = 'ALL'
  externalWarehouseId.value = 'ALL'
  externalStockMode.value = 'ALL'
  filterTick.value += 1
  activeTab.value = 'home'
}

const openFullCategoriesHome = () => {
  homeFocusMode.value = 'CATEGORIES'
  externalCategoryId.value = 'ALL'
  externalWarehouseId.value = 'ALL'
  externalStockMode.value = 'ALL'
  filterTick.value += 1
  activeTab.value = 'home'
  drawerOpen.value = false
}

const selectCategoryFromMenu = (catId) => {
  homeFocusMode.value = 'CATEGORIES'
  externalCategoryId.value = String(catId)
  externalWarehouseId.value = 'ALL'
  externalStockMode.value = 'ALL'
  filterTick.value += 1
  activeTab.value = 'home'
  drawerOpen.value = false
}

const onClickWarehousesGroup = () => {
  openGroup.value = openGroup.value === 'warehouses' ? null : 'warehouses'
  homeFocusMode.value = 'WAREHOUSES'
  externalCategoryId.value = 'ALL'
  externalStockMode.value = 'ALL'
  if (warehouses.value.length > 0 && externalWarehouseId.value === 'ALL') {
    externalWarehouseId.value = String(warehouses.value[0].id)
  }
  filterTick.value += 1
  activeTab.value = 'home'
}

const selectWarehouseFromMenu = (whId) => {
  homeFocusMode.value = 'WAREHOUSES'
  externalWarehouseId.value = String(whId)
  externalCategoryId.value = 'ALL'
  externalStockMode.value = 'ALL'
  filterTick.value += 1
  activeTab.value = 'home'
  drawerOpen.value = false
}

const onClickStockActionsGroup = () => {
  openGroup.value = openGroup.value === 'stockActions' ? null : 'stockActions'
  homeFocusMode.value = 'STOCK_ACTIONS'
  externalCategoryId.value = 'ALL'
  externalWarehouseId.value = 'ALL'
  externalStockMode.value = 'LOW_OR_OUT'
  filterTick.value += 1
  activeTab.value = 'home'
}

const selectLowStockFromMenu = () => {
  homeFocusMode.value = 'STOCK_ACTIONS'
  externalCategoryId.value = 'ALL'
  externalWarehouseId.value = 'ALL'
  externalStockMode.value = 'LOW_OR_OUT'
  filterTick.value += 1
  activeTab.value = 'home'
  drawerOpen.value = false
}

const goTabFromMenu = (tabName) => {
  activeTab.value = tabName
  drawerOpen.value = false
}

const handleUnauthorizedEvent = () => {
  if (!currentUser.value) return
  onLogout()
}

onMounted(() => {
  window.addEventListener('app:unauthorized', handleUnauthorizedEvent)

  if (currentUser.value) {
    loadMenuData()
  }
  try {
    const savedWishlist = localStorage.getItem(WISHLIST_KEY)
    if (savedWishlist) {
      wishlist.value = JSON.parse(savedWishlist)
    }
  } catch {
    wishlist.value = []
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('app:unauthorized', handleUnauthorizedEvent)
})

const onAuthenticated = () => {
  authNonce.value += 1
  activeTab.value = 'home'
  cart.value = []
  loadMenuData()
}

const onLogout = () => {
  authStore.logout()
  clearAppAuthTokens()
  cart.value = []
  wishlist.value = []
  localStorage.removeItem(WISHLIST_KEY)
  categories.value = []
  warehouses.value = []
  drawerOpen.value = false
  wishlistOpen.value = false
  openGroup.value = null
  homeFocusMode.value = 'NONE'
  activeTab.value = 'home'
}

const addToCart = (item) => {
  const existing = cart.value.find(
    (c) => String(c.productId) === String(item.productId) && String(c.warehouseId) === String(item.warehouseId)
  )
  if (existing) {
    existing.quantity += Number(item.quantity || 1)
  } else {
    cart.value.push({
      productId: item.productId,
      productName: item.productName,
      sku: item.sku,
      unitPrice: Number(item.unitPrice || 0),
      warehouseId: item.warehouseId,
      warehouseName: item.warehouseName,
      quantity: Number(item.quantity || 1),
    })
  }
  Toast.success('Added to cart')
}

const updateCartQty = ({ index, delta }) => {
  const row = cart.value[index]
  if (!row) return
  const next = row.quantity + delta
  if (next <= 0) {
    cart.value.splice(index, 1)
  } else {
    row.quantity = next
  }
}

const removeFromCart = (index) => {
  cart.value.splice(index, 1)
}

const onRequestSubmitted = () => {
  cart.value = []
  requestsNonce.value += 1
  activeTab.value = 'requests'
}

const onRequestCreated = () => {
  requestsNonce.value += 1
}
</script>

<style>
body {
  margin: 0;
  background-color: #f4f6f9;
  font-family: -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Helvetica, Segoe UI, Arial, sans-serif;
}

.app-shell {
  min-height: 100vh;
  background-color: #f4f6f9;
  padding-bottom: 72px;
}

.custom-top-bar {
  position: sticky;
  top: 0;
  z-index: 99;
  height: 54px;
  padding: 0 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #047857 0%, #059669 55%, #10b981 100%);
  box-shadow: 0 2px 10px rgba(5, 150, 105, 0.24);
}

.top-bar-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.top-menu-btn {
  width: 34px;
  height: 34px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.14);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.top-menu-btn:active {
  background: rgba(255, 255, 255, 0.28);
}

.top-bar-title {
  color: #ffffff;
  font-size: 17px;
  font-weight: 800;
  letter-spacing: 0.3px;
}

.desktop-nav {
  display: none;
  align-items: center;
  gap: 6px;
}

.desk-link {
  border: none;
  background: transparent;
  color: rgba(255, 255, 255, 0.88);
  font-size: 13px;
  font-weight: 700;
  padding: 7px 14px;
  border-radius: 999px;
  cursor: pointer;
}

.desk-link.active,
.desk-link:hover {
  background: rgba(255, 255, 255, 0.2);
  color: #ffffff;
}

@media (min-width: 768px) {
  .desktop-nav {
    display: flex;
  }
}

.top-bar-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.top-icon-btn {
  position: relative;
  width: 34px;
  height: 34px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.16);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.spinning {
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.badge-dot {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 17px;
  height: 17px;
  padding: 0 4px;
  border-radius: 10px;
  background: #ef4444;
  border: 2px solid #059669;
  color: #ffffff;
  font-size: 10px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.badge-dot.pink {
  background: #ec4899;
}

/* Wishlist Sheet */
.wl-sheet {
  padding: 16px 14px 24px;
}

.wl-kicker {
  font-size: 10px;
  font-weight: 800;
  color: #ec4899;
}

.wl-title {
  margin: 2px 0 12px;
  font-size: 18px;
  font-weight: 800;
  color: #0f172a;
}

.wl-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.wl-card {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.wl-name {
  font-size: 14px;
  font-weight: 700;
  color: #0f172a;
}

.wl-meta {
  font-size: 11px;
  color: #64748b;
  margin-top: 2px;
}

.wl-price {
  font-size: 13px;
  font-weight: 800;
  color: #059669;
  margin-top: 4px;
}

.wl-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.wl-add-btn {
  border: none;
  background: #059669;
  color: #ffffff;
  font-size: 12px;
  font-weight: 700;
  padding: 7px 14px;
  border-radius: 999px;
  cursor: pointer;
}

.wl-remove-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px solid #fecaca;
  background: #fef2f2;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

/* Modern Drawer */
.modern-drawer {
  height: 100%;
  background: #ffffff;
  display: flex;
  flex-direction: column;
}

.md-header {
  padding: 20px 16px 14px;
  border-bottom: 1px solid #f1f5f9;
}

.md-brand-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.md-brand {
  font-size: 20px;
  font-weight: 900;
  color: #047857;
  letter-spacing: 0.3px;
}

.md-close-btn {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: none;
  background: #f1f5f9;
  color: #334155;
  font-size: 13px;
  cursor: pointer;
}

.md-sub {
  margin-top: 2px;
  font-size: 11px;
  color: #64748b;
}

.md-body {
  padding: 10px 12px 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.md-nav-item {
  width: 100%;
  border: none;
  background: transparent;
  padding: 11px 12px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  cursor: pointer;
  text-align: left;
}

.md-nav-item:hover,
.md-nav-item.active {
  background: #ecfdf5;
  color: #047857;
  font-weight: 700;
}

.md-nav-item.expand-btn {
  justify-content: space-between;
}

.md-nav-item.expand-btn.open {
  background: #f8fafc;
  color: #047857;
  font-weight: 700;
}

.md-left-group {
  display: inline-flex;
  align-items: center;
  gap: 12px;
}

.md-right-group {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.md-count {
  font-size: 11px;
  font-weight: 700;
  color: #059669;
  background: #ecfdf5;
  padding: 2px 7px;
  border-radius: 999px;
}

.md-sub-list {
  margin: 2px 0 6px 26px;
  padding-left: 10px;
  border-left: 2px solid #d1fae5;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.md-sub-item {
  width: 100%;
  border: none;
  background: transparent;
  padding: 8px 10px;
  border-radius: 9px;
  font-size: 13px;
  font-weight: 500;
  color: #475569;
  text-align: left;
  cursor: pointer;
}

.md-sub-item:hover,
.md-sub-item.active {
  background: #f0fdf4;
  color: #047857;
  font-weight: 700;
}

.bottom-nav {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 60px;
  background: #ffffff;
  border-top: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: space-around;
  z-index: 99;
  box-shadow: 0 -2px 12px rgba(15, 23, 42, 0.06);
}

.nav-item {
  border: none;
  background: transparent;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  color: #64748b;
  font-size: 11px;
  cursor: pointer;
  padding: 4px 10px;
}

.nav-item.active {
  color: #059669;
  font-weight: 700;
}

.nav-scan-btn {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  border: 3px solid #ffffff;
  background: linear-gradient(135deg, #047857 0%, #10b981 100%);
  box-shadow: 0 4px 12px rgba(5, 150, 105, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: -18px;
  cursor: pointer;
}
</style>