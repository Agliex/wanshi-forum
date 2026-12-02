<template>
  <div class="editor-page">
    <h1>{{ editingId ? '编辑帖子' : '发布新帖' }}</h1>

    <el-form label-position="top" class="editor-form">
      <el-form-item label="版块">
        <el-select v-model="boardId" placeholder="选择版块" :disabled="!!editingId" style="width: 240px">
          <el-option v-for="board in boards" :key="board.id" :label="board.name" :value="board.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="标题">
        <el-input v-model="title" maxlength="100" show-word-limit placeholder="4-100 字，写清楚问题或主题" />
      </el-form-item>

      <el-form-item label="标签（最多 3 个，回车创建）">
        <el-select
          v-model="tags"
          multiple
          filterable
          allow-create
          default-first-option
          :multiple-limit="3"
          placeholder="例如：Vue、期末复习"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="正文（支持 Markdown，右侧实时预览）">
        <div class="editor-grid">
          <el-input
            v-model="content"
            type="textarea"
            :rows="20"
            maxlength="20000"
            show-word-limit
            placeholder="支持 **加粗**、`代码`、> 引用、- 列表、```代码块```"
          />
          <div class="preview markdown-body" v-html="previewDisplay"></div>
        </div>
      </el-form-item>

      <div class="actions">
        <el-button type="primary" :loading="saving" @click="save">
          {{ editingId ? '保存修改' : '发布' }}
        </el-button>
        <el-button @click="router.back()">取消</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { apiBoards } from '@/api/board'
import { apiCreatePost, apiPostDetail, apiPreviewMarkdown, apiUpdatePost } from '@/api/post'
import type { Board } from '@/types/api'

const route = useRoute()
const router = useRouter()

const editingId = computed(() => (route.params.id ? Number(route.params.id) : null))

const boards = ref<Board[]>([])
const boardId = ref<number | null>(null)
const title = ref('')
const tags = ref<string[]>([])
const content = ref('')
const previewHtml = ref('')
const previewDisplay = computed(() => previewHtml.value || '<p class="hint">预览区</p>')
const saving = ref(false)
let previewTimer: number | undefined

async function loadBoards() {
  boards.value = await apiBoards()
  if (!editingId.value && !boardId.value && boards.value.length > 0) {
    const queryBoard = Number(route.query.boardId)
    boardId.value = queryBoard || boards.value[0].id
  }
}

async function loadPost() {
  if (!editingId.value) {
    return
  }
  const detail = await apiPostDetail(editingId.value)
  boardId.value = detail.boardId
  title.value = detail.title
  tags.value = [...detail.tags]
  content.value = detail.contentMd
}

async function refreshPreview() {
  if (!content.value.trim()) {
    previewHtml.value = ''
    return
  }
  try {
    const response = await apiPreviewMarkdown(content.value)
    previewHtml.value = response.html
  } catch {
    // 预览失败不阻塞编辑
  }
}

watch(content, () => {
  window.clearTimeout(previewTimer)
  previewTimer = window.setTimeout(refreshPreview, 400)
})

async function save() {
  if (!boardId.value) {
    ElMessage.warning('请选择版块')
    return
  }
  if (title.value.trim().length < 4) {
    ElMessage.warning('标题至少 4 个字')
    return
  }
  if (content.value.trim().length < 10) {
    ElMessage.warning('正文至少 10 个字')
    return
  }
  saving.value = true
  try {
    const detail = editingId.value
      ? await apiUpdatePost(editingId.value, {
          title: title.value.trim(),
          contentMd: content.value,
          tags: tags.value
        })
      : await apiCreatePost({
          boardId: boardId.value,
          title: title.value.trim(),
          contentMd: content.value,
          tags: tags.value
        })
    ElMessage.success(editingId.value ? '已保存' : '发布成功')
    router.replace({ name: 'post-detail', params: { id: detail.id } })
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await loadBoards()
  await loadPost()
})

onBeforeUnmount(() => window.clearTimeout(previewTimer))
</script>

<style scoped>
.editor-page {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 24px;
}
.editor-page h1 {
  margin: 0 0 18px;
  font-size: 20px;
}
.editor-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  width: 100%;
}
.preview {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 12px;
  min-height: 200px;
  max-height: 520px;
  overflow: auto;
  background: #fafafa;
}
.hint {
  color: #c0c4cc;
}
.actions {
  display: flex;
  gap: 10px;
}
@media (max-width: 960px) {
  .editor-grid {
    grid-template-columns: 1fr;
  }
}
</style>
