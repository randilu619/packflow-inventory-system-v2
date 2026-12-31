<template>
  <div>
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
      <el-breadcrumb-item>Categories</el-breadcrumb-item>
    </el-breadcrumb>

    <h2 style="margin: 20px 0 4px 0;">Categories</h2>
    <p style="color: #909399; margin: 0 0 20px 0;">
      Manage product categories for your inventory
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
            placeholder="Search category name..."
            style="width: 260px"
            clearable
            @keyup.enter="handleSearchSubmit"
            @clear="handleResetSearch"
          />
          <el-button type="primary" @click="handleSearchSubmit">Search</el-button>
          <el-button @click="handleResetSearch">Reset</el-button>
        </div>

        <el-button type="primary" @click="openAddDialog">+ Add Category</el-button>
      </div>

      <el-table :data="paginatedCategories" v-loading="loading" style="width: 100%">
        <el-table-column label="#" width="65">
          <template #default="{ $index }">
            {{ (currentPage - 1) * pageSize + $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column label="Image" width="85">
          <template #default="{ row }">
            <img
              v-if="resolveImageUrl(row.image_url || row.imageUrl)"
              :src="resolveImageUrl(row.image_url || row.imageUrl)"
              alt="Category"
              class="table-thumb"
            />
            <span v-else class="no-image-text">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="Category Name" width="220" />
        <el-table-column prop="description" label="Description" />
        <el-table-column label="Created At" width="190">
          <template #default="{ row }">
            {{ formatDateTime(row.created_at ?? row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="180">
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
        :total="categories.length"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? 'Edit Category' : 'Add Category'"
      width="450px"
      @closed="resetPreviewBlob"
    >
      <el-form :model="categoryForm" label-width="110px">
        <el-form-item label="Category Name">
          <el-input v-model="categoryForm.name" placeholder="Enter category name" />
        </el-form-item>
        <el-form-item label="Description">
          <el-input
            v-model="categoryForm.description"
            type="textarea"
            :rows="3"
            placeholder="Enter description"
          />
        </el-form-item>
        <el-form-item label="Image">
          <div class="upload-hint">Image size cannot exceed 500KB</div>
          <div class="upload-box-row">
            <div v-if="activePreviewUrl" class="preview-card">
              <img :src="activePreviewUrl" alt="Category preview" class="preview-img" />
              <button type="button" class="remove-btn" @click="clearCategoryImage">×</button>
            </div>
            <label class="upload-plus-box" :class="{ 'is-uploading': uploadingImage }">
              <input
                type="file"
                accept="image/png,image/jpeg,image/webp,image/gif"
                class="hidden-file-input"
                :disabled="uploadingImage"
                @change="handleCategoryImageChange"
              />
              <span class="plus-icon">{{ uploadingImage ? '...' : '+' }}</span>
            </label>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="saving" :disabled="uploadingImage" @click="handleSave">
          Save
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onActivated, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { uploadFile, extractUploadedUrl, resolveImageUrl } from '@/api/upload'
import {
  getCategories,
  addCategory,
  updateCategory,
  deleteCategory,
} from '../api/categories'
import TablePagination from '@/components/TablePagination.vue'

const searchQuery = ref('')
const submittedSearchQuery = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const saving = ref(false)
const uploadingImage = ref(false)

const currentPage = ref(1)
const pageSize = ref(5)

const categories = ref([])
const localPreviewBlobUrl = ref('')
let isMountedOnce = false

const categoryForm = ref({
  id: null,
  name: '',
  description: '',
  image_url: '',
})

const activePreviewUrl = computed(() => {
  return localPreviewBlobUrl.value || resolveImageUrl(categoryForm.value.image_url)
})

const resetPreviewBlob = () => {
  if (localPreviewBlobUrl.value) {
    URL.revokeObjectURL(localPreviewBlobUrl.value)
    localPreviewBlobUrl.value = ''
  }
}

onBeforeUnmount(() => {
  resetPreviewBlob()
})

const extractList = (response) => {
  if (Array.isArray(response)) return response
  if (Array.isArray(response?.data)) return response.data

  const pageObj = response?.data?.data ?? response?.data
  if (Array.isArray(pageObj)) return pageObj

  const list = pageObj?.list ?? pageObj?.data ?? pageObj?.records ?? []
  return Array.isArray(list) ? list : []
}

const formatDateTime = (val) => {
  if (!val) return '-'
  if (typeof val === 'number') {
    const d = new Date(val)
    return isNaN(d.getTime()) ? String(val) : d.toISOString().replace('T', ' ').slice(0, 16)
  }
  return String(val).replace('T', ' ').slice(0, 16)
}

const buildCategoriesPayload = () => {
  const payload = {
    page: 1,
    limit: 200,
  }
  if (submittedSearchQuery.value) {
    payload.name = submittedSearchQuery.value
  }
  return payload
}

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await getCategories(buildCategoriesPayload())
    categories.value = extractList(res).sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
  } catch (err) {
    console.error('Failed to load categories:', err)
  } finally {
    loading.value = false
  }
}

const paginatedCategories = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return categories.value.slice(start, start + pageSize.value)
})

const handleSearchSubmit = async () => {
  submittedSearchQuery.value = searchQuery.value.trim()
  currentPage.value = 1
  await loadCategories()
}

const handleResetSearch = async () => {
  searchQuery.value = ''
  submittedSearchQuery.value = ''
  currentPage.value = 1
  await loadCategories()
}

onMounted(async () => {
  await loadCategories()
  isMountedOnce = true
})

onActivated(async () => {
  if (isMountedOnce) {
    await loadCategories()
  }
})

const openAddDialog = () => {
  resetPreviewBlob()
  isEdit.value = false
  categoryForm.value = {
    id: null,
    name: '',
    description: '',
    image_url: '',
  }
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  resetPreviewBlob()
  isEdit.value = true
  const rawUrl = row.image_url ?? row.imageUrl ?? ''
  categoryForm.value = {
    id: row.id,
    name: row.name,
    description: row.description,
    image_url: resolveImageUrl(rawUrl) ? rawUrl : '',
  }
  dialogVisible.value = true
}

const handleCategoryImageChange = async (event) => {
  const file = event.target.files?.[0]
  if (!file) return

  if (file.size > 500 * 1024) {
    ElMessage.warning('Image size cannot exceed 500KB')
    event.target.value = ''
    return
  }

  resetPreviewBlob()
  localPreviewBlobUrl.value = URL.createObjectURL(file)

  uploadingImage.value = true
  try {
    const res = await uploadFile(file)
    const uploadedUrl = extractUploadedUrl(res)
    const resolvedUrl = resolveImageUrl(uploadedUrl)

    if (resolvedUrl) {
      categoryForm.value.image_url = uploadedUrl
      ElMessage.success('Image uploaded')
    } else if (uploadedUrl) {
      categoryForm.value.image_url = ''
      ElMessage.warning('Local preview shown; backend returned dead CDN URL so it will not be saved')
    } else {
      ElMessage.error(res?.message || res?.msg || 'Failed to get image URL')
    }
  } catch (err) {
    console.error('Category image upload failed:', err)
    ElMessage.error('Image upload failed')
  } finally {
    uploadingImage.value = false
    event.target.value = ''
  }
}

const clearCategoryImage = () => {
  resetPreviewBlob()
  categoryForm.value.image_url = ''
}

const handleSave = async () => {
  if (!categoryForm.value.name.trim()) {
    ElMessage.warning('Please enter a category name')
    return
  }

  const safeImageUrl = resolveImageUrl(categoryForm.value.image_url) ? categoryForm.value.image_url : null

  const payload = {
    name: categoryForm.value.name,
    description: categoryForm.value.description,
    image_url: safeImageUrl,
  }

  saving.value = true
  try {
    if (isEdit.value) {
      await updateCategory({
        id: categoryForm.value.id,
        ...payload,
      })
      ElMessage.success('Category updated')
    } else {
      await addCategory(payload)
      ElMessage.success('Category added')
    }

    resetPreviewBlob()
    dialogVisible.value = false
    await loadCategories()
  } catch (err) {
    console.error('Save category failed:', err)
  } finally {
    saving.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`Delete "${row.name}"?`, 'Confirm', {
    type: 'warning',
  })
    .then(async () => {
      await deleteCategory(row.id)
      ElMessage.success('Category deleted')
      await loadCategories()
    })
    .catch(() => {})
}
</script>

<style scoped>
.table-thumb {
  width: 38px;
  height: 38px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
  display: block;
}
.no-image-text {
  color: #9ca3af;
}
.upload-hint {
  font-size: 12px;
  color: #b91c1c;
  line-height: 1.3;
  margin-bottom: 8px;
}
.upload-box-row {
  display: flex;
  align-items: center;
  gap: 10px;
}
.preview-card {
  position: relative;
  width: 78px;
  height: 78px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  overflow: hidden;
}
.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.remove-btn {
  position: absolute;
  top: 2px;
  right: 4px;
  width: 18px;
  height: 18px;
  border: none;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.65);
  color: #fff;
  cursor: pointer;
  line-height: 16px;
  font-size: 13px;
}
.upload-plus-box {
  width: 78px;
  height: 78px;
  border: 1px dashed #cbd5e1;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  background: #fafafa;
}
.upload-plus-box:hover {
  border-color: #409eff;
}
.hidden-file-input {
  display: none;
}
.plus-icon {
  font-size: 24px;
  color: #64748b;
}
</style>