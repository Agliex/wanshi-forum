<template>
  <div class="notifications-page">
    <div class="header">
      <h1>通知</h1>
      <el-button v-if="unread > 0" size="small" @click="markAll">全部已读</el-button>
    </div>

    <el-skeleton v-if="loading" :rows="4" animated />
    <el-empty v-else-if="items.length === 0" description="还没有通知" />
    <ul v-else class="notification-list">
      <li
        v-for="item in items"
        :key="item.id"
        class="notification-item"
        :class="{ unread: !item.read }"
        @click="open(item)"
      >
        <span class="dot" v-if="!item.read"></span>
        <div class="content">
          <div class="text">
            <strong>{{ item.actorNickname }}</strong> 回复了你的帖子
            <span class="title">「{{ item.postTitle }}」</span>
          </div>
          <div class="time">{{ formatRelativeTime(item.createdAt) }}</div>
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
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiMarkAllRead, apiMarkRead, apiNotifications } from '@/api/notification'
import Pagination from '@/components/common/Pagination.vue'
import { formatRelativeTime } from '@/utils/format'
import type { NotificationItem, NotificationPage } from '@/types/api'

const router = useRouter()
const items = ref<NotificationItem[]>([])
const pageData = ref<NotificationPage | null>(null)
const loading = ref(true)
const unread = ref(0)

async function load(page = 0) {
  loading.value = true
  try {
    const response = await apiNotifications(page, 20)
    pageData.value = response
    items.value = response.items
    unread.value = response.unreadCount
  } finally {
    loading.value = false
  }
}

async function open(item: NotificationItem) {
  if (!item.read) {
    await apiMarkRead(item.id)
    item.read = true
    unread.value = Math.max(0, unread.value - 1)
  }
  router.push({ name: 'post-detail', params: { id: item.postId } })
}

async function markAll() {
  await apiMarkAllRead()
  items.value.forEach((item) => (item.read = true))
  unread.value = 0
}

onMounted(() => load(0))
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}
.header h1 {
  font-size: 20px;
  margin: 0;
}
.notification-list {
  list-style: none;
  margin: 0;
  padding: 0;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}
.notification-item {
  display: flex;
  gap: 10px;
  padding: 14px 16px;
  border-bottom: 1px solid #f2f3f5;
  cursor: pointer;
}
.notification-item:last-child {
  border-bottom: none;
}
.notification-item.unread {
  background: #f4f8ff;
}
.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #f56c6c;
  margin-top: 8px;
  flex-shrink: 0;
}
.content {
  flex: 1;
  min-width: 0;
}
.text {
  font-size: 14px;
  color: #303133;
}
.title {
  color: #409eff;
}
.time {
  margin-top: 6px;
  color: #a8abb2;
  font-size: 12px;
}
</style>
