<template>
  <div class="profile-page">
    <el-card v-if="profile" class="profile-card">
      <div class="profile-head">
        <div class="avatar">{{ profile.nickname.slice(0, 1) }}</div>
        <div class="info">
          <h1>
            {{ profile.nickname }}
            <el-tag v-if="profile.role !== 'USER'" size="small" type="warning">
              {{ profile.role === 'ADMIN' ? '管理员' : '版主' }}
            </el-tag>
          </h1>
          <div class="username">@{{ profile.username }}</div>
          <div class="meta">
            {{ profile.postCount }} 篇帖子 · {{ profile.replyCount }} 条回复 · 加入于
            {{ formatJoinDate(profile.joinedAt) }}
          </div>
        </div>
      </div>
    </el-card>

    <h2>TA 的帖子</h2>
    <el-skeleton v-if="loading" :rows="4" animated />
    <el-empty v-else-if="posts.length === 0" description="还没有发过帖子" />
    <ul v-else class="post-list">
      <li v-for="post in posts" :key="post.id" class="post-item">
        <RouterLink :to="{ name: 'post-detail', params: { id: post.id } }" class="post-title">
          {{ post.title }}
        </RouterLink>
        <div class="post-meta">
          {{ post.boardName }} · {{ formatRelativeTime(post.createdAt) }} ·
          {{ post.replyCount }} 回复 · {{ post.likeCount }} 赞
        </div>
      </li>
    </ul>

    <Pagination
      v-if="pageData && pageData.totalPages > 1"
      :page="pageData.page"
      :size="pageData.size"
      :total="pageData.total"
      :total-pages="pageData.totalPages"
      @change="loadPosts"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { apiUserPosts, apiUserProfile } from '@/api/user'
import Pagination from '@/components/common/Pagination.vue'
import { formatRelativeTime } from '@/utils/format'
import type { PageResponse, PostSummary, UserProfile } from '@/types/api'

const route = useRoute()
const profile = ref<UserProfile | null>(null)
const posts = ref<PostSummary[]>([])
const pageData = ref<PageResponse<PostSummary> | null>(null)
const loading = ref(true)

function formatJoinDate(iso: string): string {
  return new Date(iso).toLocaleDateString('zh-CN')
}

async function loadPosts(page = 0) {
  const username = String(route.params.username)
  const response = await apiUserPosts(username, page, 20)
  pageData.value = response
  posts.value = response.items
}

async function loadAll() {
  loading.value = true
  try {
    profile.value = await apiUserProfile(String(route.params.username))
    await loadPosts(0)
  } finally {
    loading.value = false
  }
}

watch(
  () => route.params.username,
  () => loadAll()
)

onMounted(loadAll)
</script>

<style scoped>
.profile-card {
  margin-bottom: 20px;
}
.profile-head {
  display: flex;
  align-items: center;
  gap: 16px;
}
.avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}
.info h1 {
  margin: 0 0 4px;
  font-size: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.username {
  color: #909399;
  font-size: 13px;
}
.meta {
  color: #909399;
  font-size: 12px;
  margin-top: 6px;
}
h2 {
  font-size: 17px;
  margin: 0 0 12px;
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
  padding: 14px 16px;
  border-bottom: 1px solid #f2f3f5;
}
.post-item:last-child {
  border-bottom: none;
}
.post-title {
  color: #303133;
  text-decoration: none;
}
.post-title:hover {
  color: #409eff;
}
.post-meta {
  margin-top: 6px;
  color: #909399;
  font-size: 12px;
}
</style>
