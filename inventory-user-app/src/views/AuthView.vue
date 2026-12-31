<template>
  <div class="auth-page">
    <div class="auth-hero">
      <div class="hero-icon-wrap">
        <van-icon name="bag-o" size="34" color="#ffffff" />
      </div>
      <h1 class="hero-title">packflow</h1>
      <p class="hero-subtitle">
        {{ mode === 'login' ? 'Sign in to manage & request stock' : 'Create your packflow account to get started' }}
      </p>
    </div>

    <div class="auth-card">
      <div class="mode-switch">
        <button
          type="button"
          class="switch-btn"
          :class="{ active: mode === 'login' }"
          @click="mode = 'login'"
        >
          Sign In
        </button>
        <button
          type="button"
          class="switch-btn"
          :class="{ active: mode === 'register' }"
          @click="mode = 'register'"
        >
          Register
        </button>
      </div>

      <form v-if="mode === 'login'" class="auth-form" @submit.prevent="handleLogin">
        <van-cell-group inset class="form-group">
          <van-field
            v-model="loginForm.identifier"
            label="Email / Phone"
            placeholder="email@example.com or 07X..."
            clearable
          />
          <van-field
            v-model="loginForm.password"
            type="password"
            label="Password"
            placeholder="Enter password"
            clearable
          />
        </van-cell-group>

        <van-button
          round
          block
          type="primary"
          native-type="submit"
          class="submit-btn"
          :loading="submitting"
        >
          Sign In
        </van-button>

        <p class="switch-hint">
          Don't have an account?
          <button type="button" class="link-btn" @click="mode = 'register'">
            Register here
          </button>
        </p>
      </form>

      <form v-else class="auth-form" @submit.prevent="handleRegister">
        <van-cell-group inset class="form-group">
          <van-field
            v-model="registerForm.fullName"
            label="Full Name"
            placeholder="e.g. Branch Staff"
            clearable
          />
          <van-field
            v-model="registerForm.identifier"
            label="Email / Phone"
            placeholder="email@example.com or 07X..."
            clearable
          />
          <van-field
            v-model="registerForm.password"
            type="password"
            label="Password"
            placeholder="Min 4 characters"
            clearable
          />
          <van-field
            v-model="registerForm.confirmPassword"
            type="password"
            label="Confirm"
            placeholder="Re-enter password"
            clearable
          />
          <van-field
            :model-value="registerForm.accountType"
            label="Account Type"
            readonly
            is-link
            @click="showRolePicker = true"
          />
        </van-cell-group>

        <van-button
          round
          block
          type="primary"
          native-type="submit"
          class="submit-btn"
          :loading="submitting"
        >
          Create Account
        </van-button>

        <p class="switch-hint">
          Already registered?
          <button type="button" class="link-btn" @click="mode = 'login'">
            Sign In
          </button>
        </p>
      </form>
    </div>

    <van-popup v-model:show="showRolePicker" position="bottom" round teleport="body">
      <div class="role-sheet">
        <div class="role-sheet-header">
          <button type="button" class="role-cancel" @click="showRolePicker = false">
            Cancel
          </button>
          <span class="role-title">Select Account Type</span>
          <span class="role-spacer" />
        </div>
        <button
          v-for="role in roleColumns"
          :key="role.value"
          type="button"
          class="role-option"
          :class="{ active: registerForm.accountType === role.value }"
          @click="selectRole(role.value)"
        >
          {{ role.text }}
        </button>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Toast } from 'vant'
import { useAuthStore } from '../stores/auth'
import { loginUser, registerUser } from '../api/authApi'

const emit = defineEmits(['authenticated'])
const authStore = useAuthStore()

const mode = ref('login')
const submitting = ref(false)
const showRolePicker = ref(false)

const roleColumns = [
  { text: 'Branch Requester', value: 'Branch Requester' },
  { text: 'Sales Rep', value: 'Sales Rep' },
  { text: 'Retail Customer', value: 'Retail Customer' },
]

const loginForm = ref({
  identifier: '',
  password: '',
})

const registerForm = ref({
  fullName: '',
  identifier: '',
  password: '',
  confirmPassword: '',
  accountType: 'Branch Requester',
})

const selectRole = (roleValue) => {
  registerForm.value.accountType = roleValue
  showRolePicker.value = false
}

const buildSessionUser = (apiUser, fallback) => ({
  id: apiUser?.id ?? null,
  name: apiUser?.fullName || apiUser?.name || fallback.fullName || 'PackFlow User',
  fullName: apiUser?.fullName || apiUser?.name || fallback.fullName || 'PackFlow User',
  email: apiUser?.email || fallback.email || null,
  phone: apiUser?.phone || fallback.phone || null,
  identifier: apiUser?.email || apiUser?.phone || fallback.identifier || '-',
  role: apiUser?.role || fallback.accountType || 'Branch Requester',
  accountType: apiUser?.role || fallback.accountType || 'Branch Requester',
  loggedInAt: new Date().toISOString(),
})

const handleLogin = async () => {
  const identifier = loginForm.value.identifier.trim().toLowerCase()
  const password = loginForm.value.password

  if (!identifier || !password) {
    Toast.fail('Please enter email/phone and password')
    return
  }

  submitting.value = true
  try {
    const res = await loginUser({ identifier, password })
    const newToken = res?.token || res?.accessToken || ''
    const newUser = buildSessionUser(res?.user || res?.data || res, {
      identifier,
      email: identifier.includes('@') ? identifier : null,
      phone: identifier.includes('@') ? null : identifier,
    })

    authStore.setSession({ newToken, newUser })
    Toast.success(`Welcome back, ${newUser.fullName}!`)
    emit('authenticated', newUser)
  } catch (err) {
    Toast.fail(err?.message || 'Invalid credentials or server error')
  } finally {
    submitting.value = false
  }
}

const handleRegister = async () => {
  const fullName = registerForm.value.fullName.trim()
  const identifier = registerForm.value.identifier.trim().toLowerCase()
  const password = registerForm.value.password
  const confirmPassword = registerForm.value.confirmPassword

  if (!fullName || !identifier || !password) {
    Toast.fail('Please fill all required fields')
    return
  }
  if (password.length < 4) {
    Toast.fail('Password must be at least 4 characters')
    return
  }
  if (password !== confirmPassword) {
    Toast.fail('Passwords do not match')
    return
  }

  const isEmail = identifier.includes('@')
  submitting.value = true
  try {
    await registerUser({
      fullName,
      email: isEmail ? identifier : null,
      phone: isEmail ? null : identifier,
      password,
      role: registerForm.value.accountType,
    })

    // Auto-login නොවී Login (Sign In) tab එකට මාරු කිරීම
    loginForm.value.identifier = identifier
    loginForm.value.password = ''

    registerForm.value = {
      fullName: '',
      identifier: '',
      password: '',
      confirmPassword: '',
      accountType: 'Branch Requester',
    }

    mode.value = 'login'
    Toast.success('Account created! Please sign in.')
  } catch (err) {
    Toast.fail(err?.message || 'Registration failed')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #064e3b 0%, #059669 32%, #f4f6f9 32%, #f4f6f9 100%);
  padding: 36px 16px 28px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.auth-hero {
  text-align: center;
  color: #ffffff;
  margin-bottom: 22px;
}

.hero-icon-wrap {
  width: 66px;
  height: 66px;
  margin: 0 auto 12px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(4, 120, 87, 0.28);
}

.hero-title {
  margin: 0;
  font-size: 26px;
  font-weight: 900;
  letter-spacing: 0.4px;
}

.hero-subtitle {
  margin: 6px 0 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.92);
}

.auth-card {
  width: 100%;
  max-width: 420px;
  background: #ffffff;
  border-radius: 18px;
  padding: 18px 14px 22px;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.08);
  box-sizing: border-box;
}

.mode-switch {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px;
  background: #f1f5f9;
  padding: 4px;
  border-radius: 12px;
  margin-bottom: 16px;
}

.switch-btn {
  border: none;
  background: transparent;
  padding: 9px 12px;
  border-radius: 9px;
  font-size: 14px;
  font-weight: 600;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s ease;
}

.switch-btn.active {
  background: #ffffff;
  color: #059669;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.08);
}

.form-group {
  margin: 0 0 18px !important;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  overflow: hidden;
}

.submit-btn {
  background: linear-gradient(135deg, #047857 0%, #059669 55%, #10b981 100%) !important;
  border: none !important;
  height: 44px;
  font-size: 15px;
  font-weight: 700;
  box-shadow: 0 6px 14px rgba(5, 150, 105, 0.28);
}

.switch-hint {
  margin: 14px 0 0;
  text-align: center;
  font-size: 13px;
  color: #64748b;
}

.link-btn {
  border: none;
  background: transparent;
  color: #059669;
  font-weight: 700;
  cursor: pointer;
  padding: 0 4px;
}

.role-sheet {
  padding: 12px 16px 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.role-sheet-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
}

.role-title {
  font-size: 14px;
  font-weight: 700;
  color: #0f172a;
}

.role-cancel,
.role-spacer {
  width: 56px;
  border: none;
  background: transparent;
  color: #64748b;
  font-size: 13px;
  text-align: left;
  cursor: pointer;
}

.role-option {
  width: 100%;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  color: #0f172a;
  font-size: 14px;
  font-weight: 600;
  text-align: center;
  cursor: pointer;
}

.role-option.active {
  border-color: #059669;
  background: #ecfdf5;
  color: #065f46;
}
</style>