<template>
  <div class="pagination" v-if="totalPages > 1">
    <el-pagination
      background
      layout="prev, pager, next, total"
      :current-page="page + 1"
      :page-size="size"
      :total="total"
      @current-change="onChange"
    />
  </div>
</template>

<script setup lang="ts">
const props = defineProps<{
  page: number
  size: number
  total: number
  totalPages: number
}>()

const emit = defineEmits<{ (event: 'change', page: number): void }>()

function onChange(current: number) {
  emit('change', current - 1)
}
</script>

<style scoped>
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
