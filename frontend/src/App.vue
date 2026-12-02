<template>
  <div class="app">
    <AppHeader />
    <div class="app-body">
      <aside class="app-sidebar">
        <BoardSidebar />
      </aside>
      <main class="app-content">
        <RouterView />
      </main>
    </div>
    <footer class="app-footer">万事论坛 · v0.1 · Scrum Sprint 1 增量</footer>
  </div>
</template>

<script setup lang="ts">
import { RouterView } from 'vue-router'
import AppHeader from '@/components/layout/AppHeader.vue'
import BoardSidebar from '@/components/layout/BoardSidebar.vue'
</script>

<style scoped>
.app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.app-body {
  flex: 1;
  display: flex;
  gap: 20px;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 16px 40px;
  box-sizing: border-box;
}
.app-sidebar {
  width: 220px;
  flex-shrink: 0;
}
.app-content {
  flex: 1;
  min-width: 0;
}
.app-footer {
  padding: 16px;
  text-align: center;
  color: #909399;
  font-size: 12px;
}
@media (max-width: 860px) {
  .app-sidebar {
    display: none;
  }
}
</style>
