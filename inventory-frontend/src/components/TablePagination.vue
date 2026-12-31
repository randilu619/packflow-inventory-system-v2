<template>
  <div
    v-if="total > 0"
    style="
      display: flex;
      justify-content: flex-start;
      align-items: center;
      margin-top: 16px;
      flex-wrap: wrap;
      gap: 12px;
    "
  >
    <el-pagination
      :current-page="currentPage"
      :page-size="pageSize"
      :page-sizes="pageSizes"
      :total="total"
      background
      layout="total, sizes, prev, pager, next, jumper"
      @update:current-page="$emit('update:currentPage', $event)"
      @update:page-size="handleSizeChange"
    />
  </div>
</template>

<script setup>
const props = defineProps({
  total: {
    type: Number,
    required: true,
    default: 0,
  },
  currentPage: {
    type: Number,
    required: true,
    default: 1,
  },
  pageSize: {
    type: Number,
    required: true,
    default: 5,
  },
  pageSizes: {
    type: Array,
    default: () => [5, 10, 20, 50],
  },
})

const emit = defineEmits(['update:currentPage', 'update:pageSize'])

const handleSizeChange = (newSize) => {
  emit('update:pageSize', newSize)
  emit('update:currentPage', 1)
}
</script>