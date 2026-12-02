<template>
  <div class="admin-page">
    <h1>管理后台</h1>

    <el-tabs v-model="tab" @tab-change="onTabChange">
      <el-tab-pane label="举报处理" name="reports">
        <div class="toolbar">
          <el-select v-model="reportStatus" style="width: 160px" @change="loadReports(0)">
            <el-option label="待处理" value="PENDING" />
            <el-option label="全部" value="" />
            <el-option label="已解决" value="RESOLVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
          <span class="hint">共 {{ reportPage?.total ?? 0 }} 条</span>
        </div>

        <el-table :data="reports" stripe>
          <el-table-column prop="id" label="#" width="60" />
          <el-table-column prop="targetLabel" label="举报对象" min-width="200" show-overflow-tooltip />
          <el-table-column label="类型" width="80">
            <template #default="{ row }">{{ row.targetType === 'POST' ? '帖子' : '回复' }}</template>
          </el-table-column>
          <el-table-column prop="reporterNickname" label="举报人" width="110" />
          <el-table-column label="原因" width="100">
            <template #default="{ row }">{{ reasonText(row.reason) }}</template>
          </el-table-column>
          <el-table-column prop="detail" label="说明" min-width="140" show-overflow-tooltip />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <template v-if="row.status === 'PENDING'">
                <el-button link type="success" @click="handle(row, 'RESOLVED')">已解决</el-button>
                <el-button link type="info" @click="handle(row, 'REJECTED')">驳回</el-button>
              </template>
              <span v-else class="hint">{{ row.handlerNickname }}</span>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-if="reportPage && reportPage.totalPages > 1"
          class="pager"
          layout="prev, pager, next"
          :current-page="reportPage.page + 1"
          :page-size="reportPage.size"
          :total="reportPage.total"
          @current-change="loadReports"
        />
      </el-tab-pane>

      <el-tab-pane label="版块管理" name="boards">
        <div class="toolbar">
          <el-button type="primary" @click="openBoardDialog()">新增版块</el-button>
        </div>
        <el-table :data="boards" stripe>
          <el-table-column prop="id" label="#" width="60" />
          <el-table-column prop="name" label="名称" width="140" />
          <el-table-column prop="slug" label="标识" width="120" />
          <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
          <el-table-column prop="postCount" label="帖子数" width="90" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openBoardDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="removeBoard(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="用户管理" name="users">
        <el-table :data="users" stripe>
          <el-table-column prop="id" label="#" width="60" />
          <el-table-column prop="username" label="用户名" width="140" />
          <el-table-column prop="nickname" label="昵称" width="140" />
          <el-table-column prop="role" label="角色" width="100" />
          <el-table-column prop="postCount" label="帖子" width="80" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'" size="small">
                {{ row.status === 'ACTIVE' ? '正常' : '禁言中' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.role !== 'ADMIN'"
                link
                :type="row.status === 'ACTIVE' ? 'danger' : 'success'"
                @click="toggleMute(row)"
              >
                {{ row.status === 'ACTIVE' ? '禁言' : '解禁' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="boardDialog" :title="editingBoardId ? '编辑版块' : '新增版块'" width="460px">
      <el-form label-position="top">
        <el-form-item label="名称">
          <el-input v-model="boardForm.name" maxlength="30" />
        </el-form-item>
        <el-form-item label="标识（英文）">
          <el-input v-model="boardForm.slug" maxlength="30" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="boardForm.description" maxlength="200" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="boardForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="boardDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveBoard">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  apiAdminReports,
  apiAdminUsers,
  apiCreateBoard,
  apiDeleteBoard,
  apiHandleReport,
  apiMuteUser,
  apiUpdateBoard
} from '@/api/admin'
import { apiBoards } from '@/api/board'
import { formatRelativeTime } from '@/utils/format'
import type { AdminReport, AdminUser, Board, PageResponse } from '@/types/api'

const tab = ref('reports')
const reports = ref<AdminReport[]>([])
const reportPage = ref<PageResponse<AdminReport> | null>(null)
const reportStatus = ref('PENDING')
const boards = ref<Board[]>([])
const users = ref<AdminUser[]>([])
const boardDialog = ref(false)
const editingBoardId = ref<number | null>(null)
const saving = ref(false)
const boardForm = reactive({ name: '', slug: '', description: '', sortOrder: 0 })

async function loadReports(page = 0) {
  const response = await apiAdminReports(reportStatus.value || undefined, page, 20)
  reportPage.value = response
  reports.value = response.items
}

async function loadBoards() {
  boards.value = await apiBoards()
}

async function loadUsers() {
  const response = await apiAdminUsers(0, 50)
  users.value = response.items
}

function onTabChange(name: string) {
  if (name === 'boards') {
    loadBoards()
  } else if (name === 'users') {
    loadUsers()
  } else {
    loadReports(0)
  }
}

async function handle(row: AdminReport, status: string) {
  await apiHandleReport(row.id, status)
  ElMessage.success(status === 'RESOLVED' ? '已标记为已解决' : '已驳回')
  await loadReports(reportPage.value?.page ?? 0)
}

function openBoardDialog(board?: Board) {
  editingBoardId.value = board?.id ?? null
  boardForm.name = board?.name ?? ''
  boardForm.slug = board?.slug ?? ''
  boardForm.description = board?.description ?? ''
  boardForm.sortOrder = board?.id ?? 0
  boardDialog.value = true
}

async function saveBoard() {
  if (!boardForm.name.trim() || !boardForm.slug.trim()) {
    ElMessage.warning('名称与标识不能为空')
    return
  }
  saving.value = true
  try {
    if (editingBoardId.value) {
      await apiUpdateBoard(editingBoardId.value, { ...boardForm })
      ElMessage.success('已保存')
    } else {
      await apiCreateBoard({ ...boardForm })
      ElMessage.success('已新增')
    }
    boardDialog.value = false
    await loadBoards()
  } finally {
    saving.value = false
  }
}

async function removeBoard(board: Board) {
  try {
    await ElMessageBox.confirm(`确定删除版块「${board.name}」？`, '删除版块', { type: 'warning' })
  } catch {
    return
  }
  await apiDeleteBoard(board.id)
  ElMessage.success('已删除')
  await loadBoards()
}

async function toggleMute(user: AdminUser) {
  const mute = user.status === 'ACTIVE'
  await apiMuteUser(user.id, mute)
  ElMessage.success(mute ? '已禁言' : '已解禁')
  await loadUsers()
}

function reasonText(reason: string): string {
  return { SPAM: '垃圾内容', ABUSE: '辱骂攻击', AD: '广告推销', OTHER: '其他' }[reason] ?? reason
}

function statusText(status: string): string {
  return { PENDING: '待处理', RESOLVED: '已解决', REJECTED: '已驳回' }[status] ?? status
}

function statusType(status: string): 'warning' | 'success' | 'info' {
  if (status === 'PENDING') return 'warning'
  if (status === 'RESOLVED') return 'success'
  return 'info'
}

onMounted(() => loadReports(0))
</script>

<style scoped>
.admin-page h1 {
  font-size: 20px;
  margin: 0 0 14px;
}
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}
.hint {
  color: #909399;
  font-size: 12px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
