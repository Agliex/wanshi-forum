<template>
  <header class="header">
    <div class="header-inner">
      <RouterLink to="/" class="brand">万事论坛</RouterLink>

      <div class="search">
        <el-input v-model="keyword" placeholder="搜索帖子（Sprint 3 上线）" disabled />
      </div>

      <div class="actions">
        <template v-if="auth.isLoggedIn">
          <span class="nickname">{{ auth.user?.nickname }}</span>
          <el-button text @click="onLogout">退出</el-button>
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
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const keyword = ref('')

function go(name: 'login' | 'register') {
  router.push({ name })
}

function onLogout() {
  auth.logout()
  router.push({ name: 'home' })
}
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
  gap: 8px;
}
.nickname {
  color: #606266;
  font-size: 14px;
}
@media (max-width: 720px) {
  .search {
    display: none;
  }
}
</style>
