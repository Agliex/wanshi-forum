<template>
  <nav class="sidebar">
    <div class="sidebar-title">全部版块</div>
    <ul class="board-list">
      <li>
        <RouterLink to="/" class="board-link">最新帖子</RouterLink>
      </li>
      <li v-for="board in boards" :key="board.id">
        <RouterLink :to="{ name: 'board', params: { id: board.id } }" class="board-link">
          {{ board.name }}
          <span class="count">{{ board.postCount }}</span>
        </RouterLink>
      </li>
    </ul>
    <el-skeleton v-if="loading" :rows="4" animated />
    <el-empty v-if="!loading && error" description="版块加载失败" :image-size="60" />
  </nav>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { apiBoards } from '@/api/board'
import type { Board } from '@/types/api'

const boards = ref<Board[]>([])
const loading = ref(true)
const error = ref(false)

onMounted(async () => {
  try {
    boards.value = await apiBoards()
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.sidebar {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
}
.sidebar-title {
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
}
.board-list {
  list-style: none;
  margin: 0;
  padding: 0;
}
.board-list li + li {
  margin-top: 4px;
}
.board-link {
  display: flex;
  justify-content: space-between;
  padding: 8px 10px;
  border-radius: 6px;
  color: #303133;
  text-decoration: none;
  font-size: 14px;
}
.board-link:hover,
.board-link.router-link-active {
  background: #ecf5ff;
  color: #409eff;
}
.count {
  color: #a8abb2;
  font-size: 12px;
}
</style>
