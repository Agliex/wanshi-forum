<template>
  <header class="header">
    <div class="header-inner">
      <RouterLink to="/" class="brand">万事论坛</RouterLink>

      <div class="search">
        <el-input
          v-model="keyword"
          placeholder="搜索帖子"
          clearable
          @keyup.enter="onSearch"
        >
          <template #append>
            <el-button @click="onSearch">搜索</el-button>
          </template>
        </el-input>
      </div>

      <div class="actions">
        <template v-if="auth.isLoggedIn">
          <RouterLink v-if="auth.user?.role === 'ADMIN'" :to="{ name: 'admin' }" class="admin-link">
            后台
          </RouterLink>
          <RouterLink :to="{ name: 'notifications' }" class="notif-link">
            通知
            <span v-if="unread > 0" class="badge">{{ unread > 99 ? '99+' : unread }}</span>
          </RouterLink>
          <el-dropdown @command="onCommand">
            <span class="nickname">{{ auth.user?.nickname }}</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人主页</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button text @click="go('login')">登录</el-button>
          <el-button type="primary" @click="go('register')">注册</el-button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { apiUnreadCount } from '@/api/notification'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const keyword = ref('')
const unread = ref(0)
let timer: number | undefined

function go(name: 'login' | 'register') {
  router.push({ name })
}

function onSearch() {
  const q = keyword.value.trim()
  if (q) {
    router.push({ name: 'search', query: { q } })
  }
}

function onCommand(command: string) {
  if (command === 'logout') {
    auth.logout()
    unread.value = 0
    router.push({ name: 'home' })
  }
  if (command === 'profile' && auth.user) {
    router.push({ name: 'profile', params: { username: auth.user.username } })
  }
}

async function refreshUnread() {
  if (!auth.isLoggedIn) {
    unread.value = 0
    return
  }
  try {
    const response = await apiUnreadCount()
    unread.value = response.count
  } catch {
    // 轮询失败静默处理
  }
}

watch(() => route.fullPath, refreshUnread)
watch(() => auth.isLoggedIn, refreshUnread)

onMounted(() => {
  refreshUnread()
  timer = window.setInterval(refreshUnread, 60_000)
})

onBeforeUnmount(() => window.clearInterval(timer))
</script>

<style scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
.header-inner {
  height: 60px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
  display: flex;
  align-items: center;
  gap: 24px;
}
.brand {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  text-decoration: none;
  white-space: nowrap;
}
.search {
  flex: 1;
  max-width: 420px;
}
.actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 16px;
}
.notif-link {
  position: relative;
  color: #606266;
  font-size: 14px;
  text-decoration: none;
}
.admin-link {
  color: #606266;
  font-size: 14px;
  text-decoration: none;
}
.badge {
  position: absolute;
  top: -8px;
  right: -20px;
  background: #f56c6c;
  color: #fff;
  border-radius: 10px;
  font-size: 11px;
  line-height: 16px;
  padding: 0 5px;
}
.nickname {
  color: #606266;
  font-size: 14px;
  cursor: pointer;
}
@media (max-width: 720px) {
  .search {
    display: none;
  }
}
</style>
