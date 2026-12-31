<template>
  <div>
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
      <el-breadcrumb-item>Warehouses</el-breadcrumb-item>
    </el-breadcrumb>

    <h2 style="margin: 20px 0 4px 0;">Warehouses</h2>
    <p style="color: #909399; margin: 0 0 20px 0;">
      Manage storage locations, warehouse codes, and assigned managers
    </p>

    <el-card shadow="hover">
      <div
        style="
          display: flex;
          justify-content: space-between;
          align-items: center;
          gap: 12px;
          flex-wrap: wrap;
          margin-bottom: 16px;
        "
      >
        <div style="display: flex; gap: 10px; align-items: center; flex-wrap: wrap;">
          <el-input
            v-model="searchQuery"
            placeholder="Search by code or warehouse name..."
            style="width: 280px"
            clearable
            @keyup.enter="handleSearchSubmit"
            @clear="handleResetSearch"
          />
          <el-button type="primary" @click="handleSearchSubmit">Search</el-button>
          <el-button @click="handleResetSearch">Reset</el-button>
        </div>

        <el-button type="primary" @click="openAddDialog">+ Add Warehouse</el-button>
      </div>

      <el-table :data="paginatedWarehouses" v-loading="loading" style="width: 100%">
        <el-table-column label="#" width="65">
          <template #default="{ $index }">
            {{ (currentPage - 1) * pageSize + $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="code" label="Code" width="140" />
        <el-table-column prop="name" label="Warehouse Name" width="220" />
        <el-table-column prop="location" label="Location" width="170" />

        <el-table-column label="Status" width="110">
          <template #default="{ row }">
            <el-tag
              :type="
                row.status === 1 || row.status === 'Active' ? 'success' : 'info'
              "
            >
              {{ row.status === 1 || row.status === 'Active' ? 'Active' : 'Inactive' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="170">
          <template #default="{ row }">
            <el-button size="small" type="primary" plain @click="openEditDialog(row)">
              Edit
            </el-button>
            <el-button size="small" type="danger" plain @click="handleDelete(row)">
              Delete
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <TablePagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="warehouses.length"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? 'Edit Warehouse' : 'Add Warehouse'"
      width="460px"
    >
      <el-form :model="warehouseForm" label-width="125px">
        <el-form-item label="Code">
          <el-input v-model="warehouseForm.code" placeholder="e.g. WH-CMB-01" />
        </el-form-item>
        <el-form-item label="Warehouse Name">
          <el-input v-model="warehouseForm.name" placeholder="Enter warehouse name" />
        </el-form-item>
        <el-form-item label="Location">
          <el-input v-model="warehouseForm.location" placeholder="Enter city/area" />
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="warehouseForm.status" style="width: 100%">
            <el-option label="Active" :value="1" />
            <el-option label="Inactive" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSave">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onActivated } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getWarehouses,
  addWarehouse,
  updateWarehouse,
  deleteWarehouse,
} from '@/api/warehouses'
import TablePagination from '@/components/TablePagination.vue'

const searchQuery = ref('')
const submittedSearchQuery = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const loading = ref(false)

const currentPage = ref(1)
const pageSize = ref(5)

const warehouses = ref([])
let isMountedOnce = false

const warehouseForm = ref({
  id: null,
  code: '',
  name: '',
  location: '',
  manager: '',
  status: 1,
})

const buildWarehousesPayload = () => {
  const payload = {
    page: 1,
    limit: 200,
  }
  if (submittedSearchQuery.value) {
    payload.code = submittedSearchQuery.value
    payload.name = submittedSearchQuery.value
  }
  return payload
}

const loadWarehouses = async () => {
  loading.value = true
  try {
    const response = await getWarehouses(buildWarehousesPayload())
    const pageObj = response?.data?.data ?? response?.data
    const list =
      pageObj?.list ||
      pageObj?.data ||
      pageObj?.records ||
      (Array.isArray(pageObj) ? pageObj : [])

    warehouses.value = Array.isArray(list)
      ? [...list].sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
      : []
  } catch (err) {
    console.error('Failed to load warehouses:', err)
  } finally {
    loading.value = false
  }
}

const paginatedWarehouses = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return warehouses.value.slice(start, start + pageSize.value)
})

const handleSearchSubmit = async () => {
  submittedSearchQuery.value = searchQuery.value.trim()
  currentPage.value = 1
  await loadWarehouses()
}

const handleResetSearch = async () => {
  searchQuery.value = ''
  submittedSearchQuery.value = ''
  currentPage.value = 1
  await loadWarehouses()
}

onMounted(async () => {
  await loadWarehouses()
  isMountedOnce = true
})

onActivated(async () => {
  if (isMountedOnce) {
    await loadWarehouses()
  }
})

const openAddDialog = () => {
  isEdit.value = false
  warehouseForm.value = {
    id: null,
    code: '',
    name: '',
    location: '',
    manager: '',
    status: 1,
  }
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  warehouseForm.value = {
    id: row.id,
    code: row.code || '',
    name: row.name || '',
    location: row.location || '',
    manager: row.manager || '',
    status: row.status === 'Inactive' || row.status === 0 ? 0 : 1,
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!warehouseForm.value.code.trim() || !warehouseForm.value.name.trim()) {
    ElMessage.warning('Please enter warehouse code and name')
    return
  }

  const payload = {
    code: warehouseForm.value.code,
    name: warehouseForm.value.name,
    location: warehouseForm.value.location,
    manager: warehouseForm.value.manager,
    status: warehouseForm.value.status,
  }

  try {
    if (isEdit.value) {
      await updateWarehouse({
        id: warehouseForm.value.id,
        ...payload,
      })
      ElMessage.success('Warehouse updated')
    } else {
      await addWarehouse(payload)
      ElMessage.success('Warehouse added')
    }

    dialogVisible.value = false
    await loadWarehouses()
  } catch (err) {
    console.error('Save warehouse failed:', err)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`Delete "${row.name}"?`, 'Confirm', {
    type: 'warning',
  })
    .then(async () => {
      await deleteWarehouse(row.id)
      ElMessage.success('Warehouse deleted')
      await loadWarehouses()
    })
    .catch(() => {})
}
</script>