<template>
  <div class="home">
    <section class="hero">
      <h1>万事论坛</h1>
      <p>版块 · 发帖 · 回复 · 搜索 · 通知 · 治理，一个属于你们的讨论区。</p>
      <div class="hero-actions">
        <el-button type="primary" @click="goBoard(boards[0]?.id)">浏览版块</el-button>
        <el-button v-if="!auth.isLoggedIn" @click="router.push({ name: 'register' })">加入讨论</el-button>
      </div>
    </section>

    <section class="section">
      <h2>版块</h2>
      <div class="board-grid">
        <RouterLink
          v-for="board in boards"
          :key="board.id"
          :to="{ name: 'board', params: { id: board.id } }"
          class="board-card"
        >
          <div class="board-name">{{ board.name }}</div>
          <div class="board-desc">{{ board.description }}</div>
          <div class="board-count">{{ board.postCount }} 篇帖子</div>
        </RouterLink>
      </div>
      <el-skeleton v-if="loadingBoards" :rows="3" animated />
    </section>

    <section class="section">
      <div class="section-head">
        <h2>最新帖子</h2>
        <span class="hint">按发布时间排序</span>
      </div>
      <el-skeleton v-if="loadingPosts" :rows="5" animated />
      <el-empty v-else-if="posts.length === 0" description="还没有帖子，等待第一篇" />
      <ul v-else class="post-list">
        <li v-for="post in posts" :key="post.id" class="post-item">
          <div class="post-main">
            <RouterLink :to="{ name: 'post-detail', params: { id: post.id } }" class="post-title">
              {{ post.title }}
            </RouterLink>
            <span class="post-meta">
              <el-tag v-if="post.pinned" size="small" type="danger" effect="plain">置顶</el-tag>
              <el-tag v-if="post.featured" size="small" type="warning" effect="plain">精华</el-tag>
              {{ post.boardName }} · {{ post.authorNickname }}
            </span>
          </div>
          <div class="post-stats">
            <span>{{ post.replyCount }} 回复</span>
            <span>{{ post.viewCount }} 浏览</span>
            <span>{{ formatRelativeTime(post.createdAt) }}</span>
          </div>
        </li>
      </ul>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { apiBoards } from '@/api/board'
import { apiLatestPosts } from '@/api/post'
import { useAuthStore } from '@/stores/auth'
import { formatRelativeTime } from '@/utils/format'
import type { Board, PostSummary } from '@/types/api'

const auth = useAuthStore()
const router = useRouter()

const boards = ref<Board[]>([])
const posts = ref<PostSummary[]>([])
const loadingBoards = ref(true)
const loadingPosts = ref(true)

function goBoard(id?: number) {
  if (id) {
    router.push({ name: 'board', params: { id } })
  }
}

onMounted(async () => {
  try {
    boards.value = await apiBoards()
  } finally {
    loadingBoards.value = false
  }
  try {
    const page = await apiLatestPosts(0, 10)
    posts.value = page.items
  } finally {
    loadingPosts.value = false
  }
})
</script>

<style scoped>
.hero {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: #fff;
  border-radius: 12px;
  padding: 32px;
}
.hero h1 {
  margin: 0 0 8px;
  font-size: 28px;
}
.hero p {
  margin: 0 0 20px;
  opacity: 0.9;
}
.section {
  margin-top: 28px;
}
.section h2 {
  font-size: 18px;
  margin: 0 0 14px;
}
.section-head {
  display: flex;
  align-items: baseline;
  gap: 10px;
}
.hint {
  color: #909399;
  font-size: 12px;
}
.board-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 14px;
}
.board-card {
  display: block;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  text-decoration: none;
  color: inherit;
  transition: box-shadow 0.2s;
}
.board-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.board-name {
  font-weight: 600;
  margin-bottom: 6px;
}
.board-desc {
  color: #606266;
  font-size: 13px;
  min-height: 36px;
}
.board-count {
  margin-top: 10px;
  color: #909399;
  font-size: 12px;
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
  display: block;
  color: #303133;
  font-size: 15px;
  margin-bottom: 6px;
  text-decoration: none;
}
.post-meta {
  display: flex;
  align-items: center;
  gap: 8px;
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
