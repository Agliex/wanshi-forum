<template>
  <div class="search-page">
    <h1>搜索帖子</h1>

    <el-input
      v-model="keyword"
      placeholder="搜索标题或正文关键词"
      size="large"
      clearable
      @keyup.enter="doSearch"
    >
      <template #append>
        <el-button @click="doSearch">搜索</el-button>
      </template>
    </el-input>

    <div v-if="searched" class="summary">
      关键词「{{ currentQuery }}」共 {{ pageData?.total ?? 0 }} 条结果
    </div>

    <el-skeleton v-if="loading" :rows="4" animated />
    <el-empty v-else-if="searched && items.length === 0" description="没有找到相关内容" />
    <ul v-else-if="items.length" class="post-list">
      <li v-for="post in items" :key="post.id" class="post-item">
        <div class="post-main">
          <RouterLink :to="{ name: 'post-detail', params: { id: post.id } }" class="post-title">
            <el-tag v-if="post.pinned" size="small" type="danger" effect="plain">置顶</el-tag>
            <el-tag v-if="post.featured" size="small" type="warning" effect="plain">精华</el-tag>
            {{ post.title }}
          </RouterLink>
          <div class="post-meta">
            {{ post.boardName }} · {{ post.authorNickname }} · {{ formatRelativeTime(post.createdAt) }}
          </div>
        </div>
        <div class="post-stats">
          <span>{{ post.replyCount }} 回复</span>
          <span>{{ post.likeCount }} 赞</span>
        </div>
      </li>
    </ul>

    <Pagination
      v-if="pageData && pageData.totalPages > 1"
      :page="pageData.page"
      :size="pageData.size"
      :total="pageData.total"
      :total-pages="pageData.totalPages"
      @change="load"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { apiSearch } from '@/api/post'
import Pagination from '@/components/common/Pagination.vue'
import { formatRelativeTime } from '@/utils/format'
import type { PageResponse, PostSummary } from '@/types/api'

const route = useRoute()
const router = useRouter()

const keyword = ref('')
const currentQuery = ref('')
const items = ref<PostSummary[]>([])
const pageData = ref<PageResponse<PostSummary> | null>(null)
const loading = ref(false)
const searched = ref(false)

async function load(page = 0) {
  const q = currentQuery.value
  if (!q) {
    return
  }
  loading.value = true
  try {
    const response = await apiSearch(q, page, 20)
    pageData.value = response
    items.value = response.items
  } finally {
    loading.value = false
  }
}

function doSearch() {
  const q = keyword.value.trim()
  if (!q) {
    return
  }
  router.push({ name: 'search', query: { q } })
}

function readFromRoute() {
  const q = typeof route.query.q === 'string' ? route.query.q : ''
  keyword.value = q
  currentQuery.value = q
  searched.value = !!q
  if (q) {
    load(0)
  }
}

watch(
  () => route.query.q,
  () => readFromRoute()
)

onMounted(readFromRoute)
</script>

<style scoped>
.search-page h1 {
  font-size: 20px;
  margin: 0 0 16px;
}
.summary {
  margin: 14px 0;
  color: #909399;
  font-size: 13px;
}
.post-list {
  list-style: none;
  margin: 10px 0 0;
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
  color: #303133;
  font-size: 15px;
  margin-bottom: 6px;
  text-decoration: none;
}
.post-title:hover {
  color: #409eff;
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
