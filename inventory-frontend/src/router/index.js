import { createRouter, createWebHistory } from 'vue-router'
import { useAdminAuthStore } from '../stores/auth'
import LoginView from '../views/LoginView.vue'
import DashboardView from '../views/DashboardView.vue'
import CategoriesView from '../views/CategoriesView.vue'
import ProductView from '../views/ProductView.vue'
import WarehousesView from '../views/WarehousesView.vue'
import WarehouseStockView from '../views/WarehouseStockView.vue'
import StockMovementsView from '../views/StockMovementsView.vue'
import ReportsView from '../views/ReportsView.vue'
import SettingsView from '../views/SettingsView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/dashboard' },
    { path: '/login', name: 'login', component: LoginView, meta: { guestOnly: true } },
    { path: '/dashboard', name: 'dashboard', component: DashboardView, meta: { requiresAuth: true } },
    { path: '/categories', name: 'categories', component: CategoriesView, meta: { requiresAuth: true } },
    { path: '/products', name: 'products', component: ProductView, meta: { requiresAuth: true } },
    { path: '/warehouses', name: 'warehouses', component: WarehousesView, meta: { requiresAuth: true } },
    { path: '/warehouse-stock', name: 'warehouse-stock', component: WarehouseStockView, meta: { requiresAuth: true } },
    { path: '/stock-movements', name: 'stock-movements', component: StockMovementsView, meta: { requiresAuth: true } },
    { path: '/reports', name: 'reports', component: ReportsView, meta: { requiresAuth: true } },
    { path: '/settings', name: 'settings', component: SettingsView, meta: { requiresAuth: true } },
    { path: '/:pathMatch(.*)*', redirect: '/dashboard' },
  ],
})

router.beforeEach(async (to) => {
  const authStore = useAdminAuthStore()
  const hasToken = Boolean(
    authStore.accessToken || localStorage.getItem('admin_access_token')
  )

  if (to.meta.requiresAuth) {
    if (!hasToken) {
      authStore.clearSession()
      return { path: '/login', query: { redirect: to.fullPath } }
    }

    const isValid = await authStore.verifySession()
    if (!isValid) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    return true
  }

  if (to.meta.guestOnly && hasToken) {
    const isValid = await authStore.verifySession()
    if (!isValid) {
      return true
    }
    const redirect =
      typeof to.query.redirect === 'string' && to.query.redirect.startsWith('/')
        ? to.query.redirect
        : '/dashboard'
    return redirect
  }

  return true
})

export default router