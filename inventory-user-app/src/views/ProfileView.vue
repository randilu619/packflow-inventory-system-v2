<template>
  <div class="pf-profile-page">
    <div class="pf-hero-card">
      <div class="pf-avatar">{{ userInitials }}</div>
      <h2 class="pf-hero-name">{{ displayName }}</h2>
      <span class="pf-hero-role">{{ displayAccountType }}</span>
    </div>

    <div class="pf-details-card">
      <div class="pf-section-label">Profile Details</div>

      <div class="pf-info-item">
        <div class="pf-icon-box">
          <van-icon name="user-o" size="18" color="#059669" />
        </div>
        <div class="pf-info-text">
          <div class="pf-label">Full Name</div>
          <div class="pf-value">{{ displayName }}</div>
        </div>
      </div>

      <div class="pf-info-item">
        <div class="pf-icon-box">
          <van-icon name="envelop-o" size="18" color="#059669" />
        </div>
        <div class="pf-info-text">
          <div class="pf-label">Email / Phone</div>
          <div class="pf-value">{{ displayIdentifier }}</div>
        </div>
      </div>

      <div class="pf-info-item">
        <div class="pf-icon-box">
          <van-icon name="manager-o" size="18" color="#059669" />
        </div>
        <div class="pf-info-text">
          <div class="pf-label">Account Type</div>
          <div class="pf-value">{{ displayAccountType }}</div>
        </div>
      </div>

      <div v-if="displayLoggedInAt" class="pf-info-item">
        <div class="pf-icon-box">
          <van-icon name="clock-o" size="18" color="#059669" />
        </div>
        <div class="pf-info-text">
          <div class="pf-label">Signed In</div>
          <div class="pf-value muted">{{ displayLoggedInAt }}</div>
        </div>
      </div>
    </div>

    <button
      type="button"
      class="pf-signout-btn"
      :disabled="signingOut"
      @click="showSignOutDialog = true"
    >
      {{ signingOut ? 'Signing Out...' : 'Sign Out' }}
    </button>

    <van-dialog
      v-model:show="showSignOutDialog"
      title="Sign Out"
      message="Are you sure you want to sign out of your account?"
      show-cancel-button
      confirm-button-text="Sign Out"
      cancel-button-text="Cancel"
      confirm-button-color="#dc2626"
      :before-close="handleConfirmSignOut"
      class="pf-signout-dialog"
    />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()

const signingOut = ref(false)
const showSignOutDialog = ref(false)

const displayName = computed(
  () => authStore.user?.fullName || authStore.user?.name || 'PackFlow User'
)

const displayIdentifier = computed(
  () => authStore.user?.identifier || authStore.user?.email || authStore.user?.phone || '-'
)

const displayAccountType = computed(
  () => authStore.user?.accountType || authStore.user?.role || 'Branch Requester'
)

const displayLoggedInAt = computed(() => {
  const iso = authStore.user?.loggedInAt
  if (!iso) return ''
  const dt = new Date(iso)
  if (Number.isNaN(dt.getTime())) return ''
  return dt.toLocaleString()
})

const userInitials = computed(() => {
  const parts = String(displayName.value || '')
    .trim()
    .split(/\s+/)
    .filter(Boolean)
  if (parts.length === 0) return 'PF'
  if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase()
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
})

const handleConfirmSignOut = async (action) => {
  if (action !== 'confirm') return true
  if (signingOut.value) return false

  signingOut.value = true
  try {
    authStore.logout()
    sessionStorage.clear()
    window.location.hash = '#/login'
  } catch {
    // ignore storage errors
  } finally {
    signingOut.value = false
  }

  return true
}
</script>

<style scoped>
.pf-profile-page {
  background: #f4f6f9;
  padding: 16px 16px 90px;
  max-width: 640px;
  margin: 0 auto;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.pf-hero-card {
  background: linear-gradient(135deg, #064e3b 0%, #059669 55%, #10b981 100%);
  border-radius: 22px;
  padding: 24px 18px 20px;
  text-align: center;
  color: #ffffff;
  box-shadow: 0 10px 24px rgba(5, 150, 105, 0.22);
}

.pf-avatar {
  width: 68px;
  height: 68px;
  margin: 0 auto 10px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.22);
  border: 2px solid rgba(255, 255, 255, 0.65);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: 800;
  color: #ffffff;
}

.pf-hero-name {
  margin: 0;
  font-size: 20px;
  font-weight: 800;
}

.pf-hero-role {
  display: inline-block;
  margin-top: 8px;
  font-size: 12px;
  font-weight: 700;
  color: #065f46;
  background: #ecfdf5;
  padding: 4px 14px;
  border-radius: 999px;
}

.pf-details-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 16px 16px 6px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 6px 18px rgba(15, 23, 42, 0.05);
}

.pf-section-label {
  font-size: 12px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.6px;
  color: #059669;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f1f5f9;
}

.pf-info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 0;
  border-bottom: 1px solid #f1f5f9;
}

.pf-info-item:last-child {
  border-bottom: none;
}

.pf-icon-box {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  background: #ecfdf5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.pf-info-text {
  flex: 1;
  min-width: 0;
}

.pf-label {
  font-size: 11px;
  font-weight: 600;
  color: #64748b;
  margin-bottom: 2px;
}

.pf-value {
  font-size: 14px;
  font-weight: 700;
  color: #0f172a;
  word-break: break-word;
}

.pf-value.muted {
  font-size: 13px;
  font-weight: 600;
  color: #475569;
}

.pf-signout-btn {
  width: 100%;
  height: 46px;
  border-radius: 999px;
  border: 1.5px solid #fca5a5;
  background: #ffffff;
  color: #dc2626;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 6px 16px rgba(220, 38, 38, 0.08);
}

.pf-signout-btn:active {
  background: #fef2f2;
}

:deep(.pf-signout-dialog) {
  border-radius: 20px;
  overflow: hidden;
}
</style>