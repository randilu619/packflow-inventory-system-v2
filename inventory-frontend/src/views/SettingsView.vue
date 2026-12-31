<template>
  <div>
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
      <el-breadcrumb-item>Settings</el-breadcrumb-item>
    </el-breadcrumb>

    <h2 style="margin: 20px 0 4px 0;">System Settings</h2>
    <p style="color: #909399; margin: 0 0 20px 0;">
      Configure default reorder thresholds and stock validation rules
    </p>

    <el-card shadow="hover" style="max-width: 720px;">
      <el-form :model="settingsForm" label-width="190px">
        <el-divider content-position="left">Inventory Rules</el-divider>

        <el-form-item label="Default Reorder Level">
          <el-input-number v-model="settingsForm.defaultReorderLevel" :min="0" :max="10000" />
        </el-form-item>

        <el-form-item label="Prevent Negative Stock">
          <el-switch v-model="settingsForm.preventNegativeStock" />
        </el-form-item>

        <el-form-item style="margin-top: 24px;">
          <el-button type="primary" @click="saveSettings">Save Settings</el-button>
          <el-button @click="resetDefaults">Reset Defaults</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const STORAGE_KEY = 'inventory_app_settings_v1'

const defaultSettings = () => ({
  defaultReorderLevel: 5,
  preventNegativeStock: true,
})

const settingsForm = ref(defaultSettings())

onMounted(() => {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (raw) {
      settingsForm.value = {
        ...defaultSettings(),
        ...JSON.parse(raw),
      }
    }
  } catch (err) {
    console.error('Failed to read saved settings:', err)
  }
})

const saveSettings = () => {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(settingsForm.value))
    ElMessage.success('Settings saved')
  } catch (err) {
    console.error('Failed to save settings:', err)
    ElMessage.error('Could not save settings')
  }
}

const resetDefaults = () => {
  settingsForm.value = defaultSettings()
  localStorage.setItem(STORAGE_KEY, JSON.stringify(settingsForm.value))
  ElMessage.info('Default settings restored')
}
</script>