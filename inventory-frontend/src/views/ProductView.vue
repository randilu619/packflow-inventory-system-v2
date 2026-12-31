<template>
  <div>
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
      <el-breadcrumb-item>Products</el-breadcrumb-item>
    </el-breadcrumb>

    <h2 style="margin: 20px 0 4px 0;">Products</h2>
    <p style="color: #909399; margin: 0 0 20px 0;">
      Manage products, SKUs, pricing, and reorder levels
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
            placeholder="Search by SKU or product name..."
            style="width: 260px"
            clearable
            @keyup.enter="handleSearchSubmit"
            @clear="handleResetSearch"
          />
          <el-select
            v-model="selectedCategory"
            style="width: 200px"
            @change="handleSearchSubmit"
          >
            <el-option label="All Categories" value="ALL" />
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
          <el-button type="primary" @click="handleSearchSubmit">Search</el-button>
          <el-button @click="handleResetSearch">Reset</el-button>
        </div>

        <el-button type="primary" @click="openAddDialog">+ Add Product</el-button>
      </div>

      <el-table :data="paginatedProducts" v-loading="loading" style="width: 100%">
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
              alt="Product"
              class="table-thumb"
            />
            <span v-else class="no-image-text">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sku" label="SKU" width="150" />
        <el-table-column prop="name" label="Product Name" />
        <el-table-column label="Category" width="190">
          <template #default="{ row }">
            {{ getCategoryName(row.category_id ?? row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column label="Price" width="130">
          <template #default="{ row }">
            Rs. {{ Number(row.unit_price ?? row.price ?? 0).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="Reorder Level" width="130">
          <template #default="{ row }">
            {{ row.reorder_level ?? row.reorderLevel ?? 0 }}
          </template>
        </el-table-column>
        <el-table-column label="Status" width="110">
          <template #default="{ row }">
            <el-tag :type="(row.status ?? 1) === 1 ? 'success' : 'info'">
              {{ (row.status ?? 1) === 1 ? 'Active' : 'Inactive' }}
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
        :total="filteredProducts.length"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? 'Edit Product' : 'Add Product'"
      width="480px"
      @closed="resetPreviewBlob"
    >
      <el-form :model="productForm" label-width="125px">
        <el-form-item label="SKU">
          <el-input v-model="productForm.sku" placeholder="e.g. PROD-SAREE-04" />
        </el-form-item>
        <el-form-item label="Product Name">
          <el-input v-model="productForm.name" placeholder="Enter product name" />
        </el-form-item>
        <el-form-item label="Category">
          <el-select v-model="productForm.category_id" placeholder="Select category" style="width: 100%">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="Price (Rs.)">
          <el-input-number v-model="productForm.unit_price" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Reorder Level">
          <el-input-number v-model="productForm.reorder_level" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="productForm.status" style="width: 100%">
            <el-option label="Active" :value="1" />
            <el-option label="Inactive" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="Image">
          <div class="upload-hint">Image size cannot exceed 500KB</div>
          <div class="upload-box-row">
            <div v-if="activePreviewUrl" class="preview-card">
              <img :src="activePreviewUrl" alt="Product preview" class="preview-img" />
              <button type="button" class="remove-btn" @click="clearProductImage">×</button>
            </div>
            <label class="upload-plus-box" :class="{ 'is-uploading': uploadingImage }">
              <input
                type="file"
                accept="image/png,image/jpeg,image/webp,image/gif"
                class="hidden-file-input"
                :disabled="uploadingImage"
                @change="handleProductImageChange"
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
import { addProduct, updateProduct, deleteProduct } from '@/api/products'
import { getInventoryIndex, evictInventoryCache } from '@/api/inventory'
import TablePagination from '@/components/TablePagination.vue'

const searchQuery = ref('')
const submittedSearchQuery = ref('')
const selectedCategory = ref('ALL')
const dialogVisible = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const saving = ref(false)
const uploadingImage = ref(false)

const currentPage = ref(1)
const pageSize = ref(5)

const categories = ref([])
const products = ref([])
const localPreviewBlobUrl = ref('')
let isMountedOnce = false

const productForm = ref({
  id: null,
  sku: '',
  name: '',
  category_id: null,
  unit_price: 0,
  reorder_level: 5,
  status: 1,
  image_url: '',
})

const activePreviewUrl = computed(() => {
  return localPreviewBlobUrl.value || resolveImageUrl(productForm.value.image_url)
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

const extractBridgePayload = (res) => {
  let curr = res?.data ?? res
  for (let i = 0; i < 4; i++) {
    if (!curr || typeof curr !== 'object') break
    if (
      Array.isArray(curr.categories) ||
      Array.isArray(curr.products) ||
      Array.isArray(curr.warehouses) ||
      Array.isArray(curr.warehouseStock) ||
      Array.isArray(curr.stockMovements)
    ) {
      return curr
    }
    curr = curr.data
  }
  return {}
}

const sameId = (a, b) => {
  if (a === null || a === undefined || b === null || b === undefined) return false
  return String(a).trim() === String(b).trim()
}

const refreshAll = async (forceRefresh = false) => {
  loading.value = true
  try {
    const res = await getInventoryIndex({ forceRefresh })
    const data = extractBridgePayload(res)

    categories.value = Array.isArray(data.categories) ? data.categories : []
    products.value = Array.isArray(data.products) ? data.products : []
  } catch (err) {
    console.error('Failed to load products via bridge index:', err)
  } finally {
    loading.value = false
  }
}

const filteredProducts = computed(() => {
  const kw = submittedSearchQuery.value.trim().toLowerCase()
  return products.value
    .filter((row) => {
      const catId = row?.category_id ?? row?.categoryId
      if (selectedCategory.value !== 'ALL' && !sameId(catId, selectedCategory.value)) {
        return false
      }

      if (!kw) return true

      const name = String(row?.name ?? row?.product_name ?? '').toLowerCase()
      const sku = String(row?.sku ?? row?.product_sku ?? '').toLowerCase()
      return name.includes(kw) || sku.includes(kw)
    })
    .sort((a, b) => Number(a?.id ?? 0) - Number(b?.id ?? 0))
})

const paginatedProducts = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredProducts.value.slice(start, start + pageSize.value)
})

const handleSearchSubmit = () => {
  submittedSearchQuery.value = searchQuery.value.trim()
  currentPage.value = 1
}

const handleResetSearch = () => {
  searchQuery.value = ''
  submittedSearchQuery.value = ''
  selectedCategory.value = 'ALL'
  currentPage.value = 1
}

onMounted(async () => {
  await refreshAll(false)
  isMountedOnce = true
})

onActivated(async () => {
  if (isMountedOnce) {
    await refreshAll(false)
  }
})

const getCategoryName = (categoryId) => {
  if (categoryId === null || categoryId === undefined) return '-'
  const found = categories.value.find((c) => sameId(c.id, categoryId))
  return found?.name || String(categoryId)
}

const openAddDialog = () => {
  resetPreviewBlob()
  isEdit.value = false
  productForm.value = {
    id: null,
    sku: '',
    name: '',
    category_id: categories.value[0]?.id ?? null,
    unit_price: 0,
    reorder_level: 5,
    status: 1,
    image_url: '',
  }
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  resetPreviewBlob()
  isEdit.value = true
  const rawUrl = row.image_url ?? row.imageUrl ?? ''
  productForm.value = {
    id: row.id,
    sku: row.sku || '',
    name: row.name || '',
    category_id: row.category_id ?? row.categoryId ?? null,
    unit_price: row.unit_price ?? row.price ?? 0,
    reorder_level: row.reorder_level ?? row.reorderLevel ?? 5,
    status: row.status ?? 1,
    image_url: resolveImageUrl(rawUrl) ? rawUrl : '',
  }
  dialogVisible.value = true
}

const handleProductImageChange = async (event) => {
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
      productForm.value.image_url = uploadedUrl
      ElMessage.success('Image uploaded')
    } else if (uploadedUrl) {
      productForm.value.image_url = ''
      ElMessage.warning('Local preview shown; backend returned dead CDN URL so it will not be saved')
    } else {
      ElMessage.error(res?.message || res?.msg || 'Failed to get image URL')
    }
  } catch (err) {
    console.error('Product image upload failed:', err)
    ElMessage.error('Image upload failed')
  } finally {
    uploadingImage.value = false
    event.target.value = ''
  }
}

const clearProductImage = () => {
  resetPreviewBlob()
  productForm.value.image_url = ''
}

const handleSave = async () => {
  if (!productForm.value.sku.trim() || !productForm.value.name.trim()) {
    ElMessage.warning('Please enter SKU and product name')
    return
  }

  const safeImageUrl = resolveImageUrl(productForm.value.image_url) ? productForm.value.image_url : null

  const payload = {
    sku: productForm.value.sku,
    name: productForm.value.name,
    category_id: productForm.value.category_id,
    unit_price: productForm.value.unit_price,
    reorder_level: productForm.value.reorder_level,
    status: productForm.value.status,
    image_url: safeImageUrl,
  }

  saving.value = true
  try {
    if (isEdit.value) {
      await updateProduct({
        id: productForm.value.id,
        ...payload,
      })
      ElMessage.success('Product updated')
    } else {
      await addProduct(payload)
      ElMessage.success('Product added')
    }

    resetPreviewBlob()
    dialogVisible.value = false
    try {
      await evictInventoryCache()
    } catch (_) {}
    await refreshAll(true)
  } catch (err) {
    console.error('Save product failed:', err)
  } finally {
    saving.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`Delete "${row.name}"?`, 'Confirm', {
    type: 'warning',
  })
    .then(async () => {
      await deleteProduct(row.id)
      ElMessage.success('Product deleted')
      try {
        await evictInventoryCache()
      } catch (_) {}
      await refreshAll(true)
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