<template>
  <div class="board-page">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ name: 'home' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>{{ board?.name ?? '版块' }}</el-breadcrumb-item>
    </el-breadcrumb>

    <section class="board-head">
      <div>
        <h1>{{ board?.name ?? '版块' }}</h1>
        <p>{{ board?.description }}</p>
      </div>
      <div class="board-actions">
        <el-tag effect="plain">{{ board?.postCount ?? 0 }} 篇帖子</el-tag>
        <el-button type="primary" @click="goCreate">发帖</el-button>
      </div>
    </section>

    <el-skeleton v-if="loading" :rows="6" animated />
    <el-empty v-else-if="posts.length === 0" description="这个版块还没有帖子" />
    <ul v-else class="post-list">
      <li v-for="post in posts" :key="post.id" class="post-item">
        <div class="post-main">
          <div class="post-title">
            <el-tag v-if="post.pinned" size="small" type="danger" effect="plain">置顶</el-tag>
            <el-tag v-if="post.featured" size="small" type="warning" effect="plain">精华</el-tag>
            <RouterLink :to="{ name: 'post-detail', params: { id: post.id } }" class="post-link">
              {{ post.title }}
            </RouterLink>
          </div>
          <div class="post-meta">
            {{ post.authorNickname }} 发布于 {{ formatRelativeTime(post.createdAt) }}
          </div>
        </div>
        <div class="post-stats">
          <span>{{ post.replyCount }} 回复</span>
          <span>{{ post.viewCount }} 浏览</span>
        </div>
      </li>
    </ul>

    <Pagination
      v-if="pageData"
      :page="pageData.page"
      :size="pageData.size"
      :total="pageData.total"
      :total-pages="pageData.totalPages"
      @change="loadPage"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { apiBoard } from '@/api/board'
import { apiPostsByBoard } from '@/api/post'
import Pagination from '@/components/common/Pagination.vue'
import { useAuthStore } from '@/stores/auth'
import { formatRelativeTime } from '@/utils/format'
import type { Board, PageResponse, PostSummary } from '@/types/api'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const boardId = ref(Number(route.params.id))
const board = ref<Board | null>(null)
const posts = ref<PostSummary[]>([])
const pageData = ref<PageResponse<PostSummary> | null>(null)
const loading = ref(true)

async function loadBoard() {
  try {
    board.value = await apiBoard(boardId.value)
  } catch {
    ElMessage.error('版块不存在')
  }
}

async function loadPage(page = 0) {
  loading.value = true
  try {
    const response = await apiPostsByBoard(boardId.value, page, 20)
    pageData.value = response
    posts.value = response.items
  } finally {
    loading.value = false
  }
}

async function loadAll() {
  await Promise.all([loadBoard(), loadPage(0)])
}

function goCreate() {
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: `/posts/new?boardId=${boardId.value}` } })
    return
  }
  router.push({ name: 'post-new', query: { boardId: boardId.value } })
}

watch(
  () => route.params.id,
  (id) => {
    boardId.value = Number(id)
    loadAll()
  }
)

onMounted(loadAll)
</script>

<style scoped>
.board-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  margin: 14px 0 18px;
}
.board-head h1 {
  margin: 0 0 6px;
  font-size: 22px;
}
.board-head p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}
.board-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}
.post-link {
  color: #303133;
  text-decoration: none;
}
.post-link:hover {
  color: #409eff;
}
.post-list {
  list-style: none;
  margin: 0;
  padding: 0;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}
.post-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  border-bottom: 1px solid #f2f3f5;
}
.post-item:last-child {
  border-bottom: none;
}
.post-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  color: #303133;
  margin-bottom: 6px;
}
.post-meta {
  color: #909399;
  font-size: 12px;
}
.post-stats {
  display: flex;
  gap: 12px;
  color: #a8abb2;
  font-size: 12px;
  white-space: nowrap;
}
</style>
