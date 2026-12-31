<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAdminAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAdminAuthStore()

const activeTab = ref('signin')
const loading = ref(false)
const loginFormRef = ref()
const registerFormRef = ref()

const loginForm = reactive({
  username: '',
  password: '',
})

const registerForm = reactive({
  fullName: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: '',
  role: 'ADMIN',
})

const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/
const phoneRegex = /^[0-9+\-\s]{9,15}$/
const strongPasswordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,}$/

const validateUsername = (rule, value, callback) => {
  const val = (value || '').trim()
  if (!val) {
    callback(new Error('Please enter your email or phone number'))
  } else if (!emailRegex.test(val) && !phoneRegex.test(val)) {
    callback(new Error('Enter a valid email or phone number'))
  } else {
    callback()
  }
}

const validateStrongPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Please enter a password'))
  } else if (!strongPasswordRegex.test(value)) {
    callback(new Error('Min 8 chars with uppercase, lowercase, number & symbol'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('Please confirm your password'))
  } else if (value !== registerForm.password) {
    callback(new Error('Passwords do not match'))
  } else {
    callback()
  }
}

const loginRules = {
  username: [{ required: true, validator: validateUsername, trigger: ['blur', 'change'] }],
  password: [
    { required: true, message: 'Please enter your password', trigger: ['blur', 'change'] },
    { min: 6, message: 'Password must be at least 6 characters', trigger: 'blur' },
  ],
}

const registerRules = {
  fullName: [
    { required: true, message: 'Please enter your full name', trigger: 'blur' },
    { min: 2, message: 'Full name must be at least 2 characters', trigger: 'blur' },
  ],
  email: [
    { required: true, message: 'Please enter your email', trigger: 'blur' },
    { pattern: emailRegex, message: 'Please enter a valid email address', trigger: ['blur', 'change'] },
  ],
  phone: [
    { pattern: /^$|^[0-9+\-\s]{9,15}$/, message: 'Enter a valid phone number', trigger: 'blur' },
  ],
  password: [{ required: true, validator: validateStrongPassword, trigger: ['blur', 'change'] }],
  confirmPassword: [{ required: true, validator: validateConfirmPassword, trigger: ['blur', 'change'] }],
  role: [{ required: true, message: 'Please select a role', trigger: 'change' }],
}

function handleTabChange() {
  loginFormRef.value?.clearValidate()
  registerFormRef.value?.clearValidate()
}

async function submitLogin() {
  const valid = await loginFormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await auth.login(loginForm.username.trim(), loginForm.password)
    ElMessage.success('Login successful')
    const redirect =
      typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/')
        ? route.query.redirect
        : '/dashboard'
    await router.replace(redirect)
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || 'Login failed')
    console.error('Login failed:', e)
  } finally {
    loading.value = false
  }
}

async function submitRegister() {
  const valid = await registerFormRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const emailNormalized = registerForm.email.trim().toLowerCase()
    await auth.register({
      fullName: registerForm.fullName.trim(),
      email: emailNormalized,
      phone: registerForm.phone.trim() || null,
      password: registerForm.password,
      role: registerForm.role,
    })
    ElMessage.success('Account created! Please sign in.')
    loginForm.username = emailNormalized
    loginForm.password = ''
    registerFormRef.value?.resetFields()
    registerForm.role = 'ADMIN'
    activeTab.value = 'signin'
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || 'Registration failed')
    console.error('Registration failed:', e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-overlay">
    <el-card class="auth-card" shadow="always">
      <div class="header">
        <h2>Inventory System</h2>
        <p>{{ activeTab === 'signin' ? 'Sign in to manage stock & warehouses' : 'Create a new admin account' }}</p>
      </div>

      <el-tabs v-model="activeTab" stretch @tab-change="handleTabChange">
        <el-tab-pane label="Sign In" name="signin">
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            label-position="top"
            @submit.prevent="submitLogin"
          >
            <el-form-item label="Email or Phone" prop="username">
              <el-input v-model="loginForm.username" placeholder="admin@example.com or 0771234567" clearable />
            </el-form-item>

            <el-form-item label="Password" prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="Enter password" show-password />
            </el-form-item>

            <el-button type="primary" size="large" class="submit-btn" :loading="loading" native-type="submit">
              Sign In
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="Sign Up" name="signup">
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            label-position="top"
            @submit.prevent="submitRegister"
          >
            <el-form-item label="Full Name" prop="fullName">
              <el-input v-model="registerForm.fullName" placeholder="Enter full name" clearable />
            </el-form-item>

            <el-form-item label="Email" prop="email">
              <el-input v-model="registerForm.email" placeholder="admin@example.com" clearable />
            </el-form-item>

            <el-form-item label="Phone (optional)" prop="phone">
              <el-input v-model="registerForm.phone" placeholder="0771234567" clearable />
            </el-form-item>

            <el-form-item label="Password" prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="Min 8 chars, A-z, 0-9 & symbol" show-password />
            </el-form-item>

            <el-form-item label="Confirm Password" prop="confirmPassword">
              <el-input v-model="registerForm.confirmPassword" type="password" placeholder="Re-enter password" show-password />
            </el-form-item>

            <el-form-item label="Role" prop="role">
              <el-select v-model="registerForm.role" class="full-width">
                <el-option label="ADMIN" value="ADMIN" />
                <el-option label="MANAGER" value="MANAGER" />
              </el-select>
            </el-form-item>

            <el-button type="primary" size="large" class="submit-btn" :loading="loading" native-type="submit">
              Sign Up
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.auth-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f3f4f6;
  padding: 20px;
  overflow-y: auto;
}

.auth-card {
  width: 100%;
  max-width: 440px;
  border-radius: 12px;
  margin: auto;
}

.header {
  text-align: center;
  margin-bottom: 12px;
}

.header h2 {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 700;
}

.header p {
  margin: 0;
  color: #6b7280;
  font-size: 13px;
}

.submit-btn,
.full-width {
  width: 100%;
  margin-top: 4px;
}
</style>