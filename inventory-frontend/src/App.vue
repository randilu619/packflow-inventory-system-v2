<template>
  <el-container v-if="!isAuthRoute" style="height: 100vh">
    <el-aside
      :width="isCollapse ? '64px' : '220px'"
      style="background-color: #545c64; transition: width 0.2s"
    >
      <div style="padding: 22px; color: #fff; font-weight: bold; font-size: 16px">
        {{ isCollapse ? 'INV' : 'Inventory System' }}
      </div>
      <el-menu
        router
        :default-active="route.path"
        :collapse="isCollapse"
        active-text-color="#ffd04b"
        background-color="#545c64"
        text-color="#fff"
        style="border-right: none"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>Dashboard</span>
        </el-menu-item>

        <el-menu-item index="/categories">
          <el-icon><List /></el-icon>
          <span>Categories</span>
        </el-menu-item>

        <el-menu-item index="/products">
          <el-icon><Goods /></el-icon>
          <span>Products</span>
        </el-menu-item>

        <el-menu-item index="/warehouses">
          <el-icon><House /></el-icon>
          <span>Warehouses</span>
        </el-menu-item>

        <el-menu-item index="/warehouse-stock">
          <el-icon><Box /></el-icon>
          <span>Warehouse Stock</span>
        </el-menu-item>

        <el-menu-item index="/stock-movements">
          <el-icon><Van /></el-icon>
          <span>Stock Movements</span>
        </el-menu-item>

        <el-menu-item index="/reports">
          <el-icon><Histogram /></el-icon>
          <span>Reports</span>
        </el-menu-item>

        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <span>Settings</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header
        style="
          border-bottom: 1px solid #e4e7ed;
          display: flex;
          align-items: center;
          justify-content: space-between;
          background-color: #fff;
        "
      >
        <div style="display: flex; align-items: center; gap: 16px">
          <el-icon style="cursor: pointer" @click="isCollapse = !isCollapse"><Fold /></el-icon>
          <el-icon style="cursor: pointer" @click="handleRefresh"><Refresh /></el-icon>
        </div>

        <div style="display: flex; align-items: center; gap: 16px">
          <el-popover
            placement="bottom-end"
            :width="340"
            trigger="click"
            @show="handleAlertPopoverShow"
          >
            <template #reference>
              <el-badge
                :value="unreadLowStockAlerts.length"
                :hidden="unreadLowStockAlerts.length === 0"
                type="danger"
                style="cursor: pointer; display: flex; align-items: center"
                @click="handleBellClick"
              >
                <el-icon :size="18"><Bell /></el-icon>
              </el-badge>
            </template>

            <div>
              <div
                style="
                  display: flex;
                  justify-content: space-between;
                  align-items: center;
                  margin-bottom: 10px;
                "
              >
                <strong>Low Stock Alerts ({{ lowStockAlerts.length }})</strong>
                <el-button link type="primary" size="small" @click="goTo('/warehouse-stock')">
                  View Stock
                </el-button>
              </div>

              <div v-if="lowStockAlerts.length === 0" style="color: #909399; font-size: 13px">
                All items are above reorder level.
              </div>

              <div v-else style="max-height: 260px; overflow-y: auto">
                <div
                  v-for="alert in lowStockAlerts"
                  :key="getAlertFingerprint(alert)"
                  style="
                    padding: 8px;
                    border-bottom: 1px solid #f0f2f5;
                    cursor: pointer;
                    font-size: 13px;
                  "
                  @click="goTo('/warehouse-stock')"
                >
                  <div style="font-weight: 600; color: #303133">
                    {{ alert.productName }} ({{ alert.sku }})
                  </div>
                  <div style="color: #909399; font-size: 12px">
                    {{ alert.warehouseName }} — Qty:
                    <span style="color: #f56c6c; font-weight: 600">{{ alert.qty }}</span>
                    / Reorder: {{ alert.reorder }}
                  </div>
                </div>
              </div>
            </div>
          </el-popover>

          <el-popover
            :visible="showSearchDropdown"
            placement="bottom-end"
            :width="380"
            trigger="manual"
          >
            <template #reference>
              <div style="display: flex; align-items: center; gap: 8px">
                <el-input
                  v-model="globalSearchQuery"
                  placeholder="Search products, SKU, warehouse..."
                  :prefix-icon="Search"
                  clearable
                  style="width: 240px"
                  @focus="handleSearchFocus"
                  @blur="handleSearchBlur"
                  @keyup.enter="handleGlobalSearchSubmit"
                  @clear="handleGlobalSearchClear"
                />
                <el-button
                  type="primary"
                  size="small"
                  :loading="searchLoading"
                  @mousedown.prevent
                  @click="handleGlobalSearchSubmit"
                >
                  Search
                </el-button>
              </div>
            </template>

            <div v-if="searchLoading" style="color: #909399; font-size: 13px; padding: 6px 0">
              Searching server...
            </div>

            <div
              v-else-if="!hasSearchMatches"
              style="color: #909399; font-size: 13px; padding: 6px 0"
            >
              No matching records found for "{{ submittedGlobalQuery || globalSearchQuery }}"
            </div>

            <div v-else style="max-height: 320px; overflow-y: auto">
              <div v-if="searchResults.products.length" style="margin-bottom: 10px">
                <div style="font-size: 11px; font-weight: 700; color: #909399; margin-bottom: 4px">
                  PRODUCTS
                </div>
                <div
                  v-for="p in searchResults.products"
                  :key="'p-' + p.id"
                  style="padding: 6px 8px; cursor: pointer; border-radius: 4px"
                  @mousedown.prevent="goTo('/products')"
                >
                  <strong>{{ p.name }}</strong>
                  <span v-if="p.sku" style="color: #909399; font-size: 12px; margin-left: 6px">
                    ({{ p.sku }})
                  </span>
                </div>
              </div>

              <div v-if="searchResults.categories.length" style="margin-bottom: 10px">
                <div style="font-size: 11px; font-weight: 700; color: #909399; margin-bottom: 4px">
                  CATEGORIES
                </div>
                <div
                  v-for="c in searchResults.categories"
                  :key="'c-' + c.id"
                  style="padding: 6px 8px; cursor: pointer; border-radius: 4px"
                  @mousedown.prevent="goTo('/categories')"
                >
                  {{ c.name }}
                </div>
              </div>

              <div v-if="searchResults.warehouses.length" style="margin-bottom: 10px">
                <div style="font-size: 11px; font-weight: 700; color: #909399; margin-bottom: 4px">
                  WAREHOUSES
                </div>
                <div
                  v-for="w in searchResults.warehouses"
                  :key="'w-' + w.id"
                  style="padding: 6px 8px; cursor: pointer; border-radius: 4px"
                  @mousedown.prevent="goTo('/warehouses')"
                >
                  {{ w.name }}
                </div>
              </div>

              <div v-if="searchResults.movements.length">
                <div style="font-size: 11px; font-weight: 700; color: #909399; margin-bottom: 4px">
                  STOCK MOVEMENTS
                </div>
                <div
                  v-for="m in searchResults.movements"
                  :key="'m-' + m.id"
                  style="padding: 6px 8px; cursor: pointer; border-radius: 4px"
                  @mousedown.prevent="goTo('/stock-movements')"
                >
                  #{{ m.id }} — {{ m.movement_type ?? m.type }} ({{ m.quantity_delta ?? m.quantity ?? 0 }})
                </div>
              </div>
            </div>
          </el-popover>

          <el-dropdown>
            <span style="display: flex; align-items: center; gap: 8px; cursor: pointer">
              <el-avatar :size="28" />
              <span>Admin</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">Logout</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main style="background-color: #f5f7fa">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <router-view v-else />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import {
  DataBoard,
  List,
  Goods,
  House,
  Box,
  Setting,
  Van,
  Histogram,
  Fold,
  Refresh,
  Bell,
  Search,
  ArrowDown,
} from '@element-plus/icons-vue'
import { useGlobalSearchAndAlerts } from '@/composables/useGlobalSearchAndAlerts'

const route = useRoute()
const router = useRouter()

const isCollapse = ref(false)
const searchFocused = ref(false)
const dropdownOpen = ref(false)
const isAuthRoute = computed(() => route.path === '/login')

const SEEN_LOW_STOCK_KEY = 'inventory_seen_low_stock_alerts_v1'

const loadSeenAlerts = () => {
  try {
    const parsed = JSON.parse(localStorage.getItem(SEEN_LOW_STOCK_KEY) || '[]')
    return Array.isArray(parsed) ? parsed : []
  } catch (_) {
    return []
  }
}

const seenAlertFingerprints = ref(loadSeenAlerts())

const {
  globalSearchQuery,
  submittedGlobalQuery,
  searchLoading,
  lowStockAlerts,
  searchResults,
  refreshInventoryCache,
  runServerGlobalSearch,
  clearGlobalSearch,
} = useGlobalSearchAndAlerts()

const getAlertFingerprint = (alert) => {
  if (!alert) return ''
  if (alert.key) return `${alert.key}::qty=${alert.qty ?? 0}::reorder=${alert.reorder ?? 0}`
  return [
    alert.warehouseName ?? '',
    alert.productName ?? '',
    alert.sku ?? '',
    `qty=${alert.qty ?? 0}`,
    `reorder=${alert.reorder ?? 0}`,
  ].join('|')
}

const unreadLowStockAlerts = computed(() => {
  const seenSet = new Set(seenAlertFingerprints.value)
  return (lowStockAlerts.value || []).filter(
    (alert) => !seenSet.has(getAlertFingerprint(alert))
  )
})

const markCurrentAlertsAsSeen = () => {
  const currentKeys = (lowStockAlerts.value || []).map(getAlertFingerprint).filter(Boolean)
  if (!currentKeys.length) return
  const merged = Array.from(new Set([...seenAlertFingerprints.value, ...currentKeys]))
  seenAlertFingerprints.value = merged
  try {
    localStorage.setItem(SEEN_LOW_STOCK_KEY, JSON.stringify(merged))
  } catch (_) {}
}

const handleBellClick = async () => {
  await refreshInventoryCache(true)
  markCurrentAlertsAsSeen()
}

const handleAlertPopoverShow = () => {
  markCurrentAlertsAsSeen()
}

onMounted(() => {
  if (!isAuthRoute.value && localStorage.getItem('admin_access_token')) {
    refreshInventoryCache()
  }
})

const hasSearchMatches = computed(() => {
  const r = searchResults.value
  return (
    r.products.length > 0 ||
    r.categories.length > 0 ||
    r.warehouses.length > 0 ||
    r.movements.length > 0
  )
})

const showSearchDropdown = computed(() => {
  return dropdownOpen.value && submittedGlobalQuery.value.trim().length > 0
})

const handleSearchFocus = () => {
  searchFocused.value = true
  if (submittedGlobalQuery.value.trim().length > 0) {
    dropdownOpen.value = true
  }
}

const handleGlobalSearchSubmit = async () => {
  dropdownOpen.value = true
  await runServerGlobalSearch(globalSearchQuery.value)
}

const handleGlobalSearchClear = () => {
  dropdownOpen.value = false
  clearGlobalSearch()
}

const handleSearchBlur = () => {
  setTimeout(() => {
    searchFocused.value = false
    dropdownOpen.value = false
  }, 180)
}

const goTo = (path) => {
  searchFocused.value = false
  dropdownOpen.value = false
  clearGlobalSearch()
  router.push(path)
}

const handleRefresh = () => {
  window.location.reload()
}

const handleLogout = async () => {
  const accessToken = localStorage.getItem('admin_access_token')
  const refreshToken = localStorage.getItem('admin_refresh_token')

  try {
    await axios.post(
      'http://localhost:8082/admin/auth/logout',
      { refreshToken },
      accessToken ? { headers: { Authorization: `Bearer ${accessToken}` } } : undefined
    )
  } catch (_) {}

  localStorage.removeItem('admin_access_token')
  localStorage.removeItem('admin_refresh_token')
  localStorage.removeItem('admin_role')
  localStorage.removeItem('token')
  dropdownOpen.value = false
  router.push('/login')
}
</script>