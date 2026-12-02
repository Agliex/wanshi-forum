<template>
  <div class="post-page">
    <el-skeleton v-if="loading" :rows="8" animated />
    <template v-else-if="post">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ name: 'home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ name: 'board', params: { id: post.boardId } }">
          {{ post.boardName }}
        </el-breadcrumb-item>
        <el-breadcrumb-item>正文</el-breadcrumb-item>
      </el-breadcrumb>

      <article class="post-card">
        <header>
          <h1>{{ post.title }}</h1>
          <div class="meta">
            <el-tag v-if="post.pinned" type="danger" effect="plain" size="small">置顶</el-tag>
            <el-tag v-if="post.featured" type="warning" effect="plain" size="small">精华</el-tag>
            <RouterLink
              class="author"
              :to="{ name: 'profile', params: { username: post.authorUsername } }"
            >
              {{ post.authorNickname }}
            </RouterLink>
            <span>·</span>
            <span>{{ formatRelativeTime(post.createdAt) }}</span>
            <span>·</span>
            <span>{{ post.viewCount }} 浏览</span>
            <span>·</span>
            <span>{{ post.replyCount }} 回复</span>
            <span>·</span>
            <span>{{ post.likeCount }} 赞</span>
          </div>
          <div v-if="post.tags.length" class="tags">
            <el-tag v-for="tag in post.tags" :key="tag" size="small" type="info" effect="plain">
              {{ tag }}
            </el-tag>
          </div>
        </header>

        <div class="markdown-body" v-html="post.contentHtml"></div>

        <div class="post-actions">
          <el-button :type="post.liked ? 'danger' : 'default'" @click="toggleLike">
            {{ post.liked ? '已赞' : '点赞' }} {{ post.likeCount }}
          </el-button>
          <template v-if="isModerator">
            <el-button size="small" @click="togglePin">
              {{ post.pinned ? '取消置顶' : '置顶' }}
            </el-button>
            <el-button size="small" @click="toggleFeature">
              {{ post.featured ? '取消精华' : '加精' }}
            </el-button>
          </template>
          <template v-if="isOwner">
            <el-button size="small" @click="router.push({ name: 'post-edit', params: { id: post.id } })">
              编辑
            </el-button>
            <el-button size="small" type="danger" plain @click="onDeletePost">删除</el-button>
          </template>
          <el-button v-if="auth.isLoggedIn" size="small" @click="openReport('POST', post.id)">
            举报
          </el-button>
        </div>
      </article>

      <section class="replies">
        <h2>回复（{{ pageData?.total ?? post.replyCount }}）</h2>

        <el-empty v-if="replies.length === 0" description="还没有回复，来抢沙发" :image-size="70" />
        <div v-for="reply in replies" :key="reply.id" class="reply-item">
          <div class="floor">#{{ reply.floorNo }}</div>
          <div class="reply-body">
            <div class="reply-meta">
              {{ reply.authorNickname }} · {{ formatRelativeTime(reply.createdAt) }}
            </div>
            <div class="markdown-body" v-html="reply.contentHtml"></div>
          </div>
          <el-button
            v-if="auth.isLoggedIn"
            text
            type="warning"
            size="small"
            @click="openReport('REPLY', reply.id)"
          >
            举报
          </el-button>
          <el-button
            v-if="canDeleteReply(reply)"
            text
            type="danger"
            size="small"
            @click="onDeleteReply(reply)"
          >
            删除
          </el-button>
        </div>

        <Pagination
          v-if="pageData"
          :page="pageData.page"
          :size="pageData.size"
          :total="pageData.total"
          :total-pages="pageData.totalPages"
          @change="loadReplies"
        />

        <div class="reply-editor">
          <template v-if="auth.isLoggedIn">
            <el-input
              v-model="replyText"
              type="textarea"
              :rows="3"
              maxlength="5000"
              show-word-limit
              placeholder="写下你的回复，支持 Markdown"
            />
            <div class="reply-actions">
              <el-button type="primary" :loading="submitting" @click="submitReply">发表回复</el-button>
            </div>
          </template>
          <el-alert v-else type="info" :closable="false" title="登录后参与讨论">
            <el-button link type="primary" @click="goLogin">去登录</el-button>
          </el-alert>
        </div>
      </section>
    </template>

    <el-dialog v-model="reportDialog" title="举报内容" width="420px">
      <el-form label-position="top">
        <el-form-item label="举报原因">
          <el-select v-model="reportReason" style="width: 100%">
            <el-option label="垃圾内容" value="SPAM" />
            <el-option label="辱骂攻击" value="ABUSE" />
            <el-option label="广告推销" value="AD" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="补充说明（选填）">
          <el-input
            v-model="reportDetail"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportDialog = false">取消</el-button>
        <el-button type="primary" :loading="reporting" @click="submitReport">提交举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  apiCreateReply,
  apiDeletePost,
  apiDeleteReply,
  apiFeaturePost,
  apiLikePost,
  apiPinPost,
  apiPostDetail,
  apiReplies,
  apiUnlikePost
} from '@/api/post'
import Pagination from '@/components/common/Pagination.vue'
import { apiCreateReport } from '@/api/report'
import { useAuthStore } from '@/stores/auth'
import { formatRelativeTime } from '@/utils/format'
import type { PageResponse, PostDetail, Reply } from '@/types/api'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const post = ref<PostDetail | null>(null)
const replies = ref<Reply[]>([])
const pageData = ref<PageResponse<Reply> | null>(null)
const loading = ref(true)
const submitting = ref(false)
const replyText = ref('')

const reportDialog = ref(false)
const reportReason = ref<'SPAM' | 'ABUSE' | 'AD' | 'OTHER'>('SPAM')
const reportDetail = ref('')
const reporting = ref(false)
const reportTarget = ref<{ type: 'POST' | 'REPLY'; id: number }>({ type: 'POST', id: 0 })

const isOwner = computed(() => {
  if (!post.value || !auth.user) {
    return false
  }
  return auth.user.username === post.value.authorUsername || auth.user.role === 'ADMIN'
})

const isModerator = computed(() => {
  return auth.user?.role === 'MODERATOR' || auth.user?.role === 'ADMIN'
})

function canDeleteReply(reply: Reply): boolean {
  if (!auth.user) {
    return false
  }
  return auth.user.username === reply.authorUsername || auth.user.role === 'ADMIN'
}

async function loadPost() {
  loading.value = true
  try {
    post.value = await apiPostDetail(Number(route.params.id))
  } catch {
    post.value = null
  } finally {
    loading.value = false
  }
}

async function loadReplies(page = 0) {
  const response = await apiReplies(Number(route.params.id), page, 20)
  pageData.value = response
  replies.value = response.items
}

async function loadAll() {
  await loadPost()
  if (post.value) {
    await loadReplies(0)
  }
}

async function submitReply() {
  const content = replyText.value.trim()
  if (content.length < 2) {
    ElMessage.warning('回复至少 2 个字')
    return
  }
  submitting.value = true
  try {
    await apiCreateReply(Number(route.params.id), content)
    replyText.value = ''
    ElMessage.success('回复成功')
    const lastPage = pageData.value ? Math.floor(pageData.value.total / 20) : 0
    await loadReplies(lastPage)
    if (post.value) {
      post.value.replyCount += 1
    }
  } finally {
    submitting.value = false
  }
}

async function onDeletePost() {
  try {
    await ElMessageBox.confirm('删除后帖子将不可见，确定删除？', '删除帖子', { type: 'warning' })
  } catch {
    return
  }
  await apiDeletePost(Number(route.params.id))
  ElMessage.success('已删除')
  router.replace({ name: 'home' })
}

async function onDeleteReply(reply: Reply) {
  try {
    await ElMessageBox.confirm('确定删除这条回复？', '删除回复', { type: 'warning' })
  } catch {
    return
  }
  await apiDeleteReply(reply.id)
  ElMessage.success('已删除')
  await loadReplies(pageData.value?.page ?? 0)
}

async function toggleLike() {
  if (!post.value) {
    return
  }
  if (!auth.isLoggedIn) {
    goLogin()
    return
  }
  const response = post.value.liked
    ? await apiUnlikePost(post.value.id)
    : await apiLikePost(post.value.id)
  post.value.liked = response.liked
  post.value.likeCount = response.likeCount
}

async function togglePin() {
  if (!post.value) {
    return
  }
  post.value = await apiPinPost(post.value.id, !post.value.pinned)
}

async function toggleFeature() {
  if (!post.value) {
    return
  }
  post.value = await apiFeaturePost(post.value.id, !post.value.featured)
}

function openReport(type: 'POST' | 'REPLY', id: number) {
  reportTarget.value = { type, id }
  reportReason.value = 'SPAM'
  reportDetail.value = ''
  reportDialog.value = true
}

async function submitReport() {
  reporting.value = true
  try {
    await apiCreateReport({
      targetType: reportTarget.value.type,
      targetId: reportTarget.value.id,
      reason: reportReason.value,
      detail: reportDetail.value || undefined
    })
    ElMessage.success('举报已提交，等待管理员处理')
    reportDialog.value = false
  } finally {
    reporting.value = false
  }
}

function goLogin() {
  router.push({ name: 'login', query: { redirect: route.fullPath } })
}

watch(
  () => route.params.id,
  () => loadAll()
)

onMounted(loadAll)
</script>

<style scoped>
.post-card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 24px;
  margin: 14px 0 18px;
}
.post-card h1 {
  margin: 0 0 10px;
  font-size: 24px;
  line-height: 1.4;
}
.meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #909399;
  font-size: 13px;
  flex-wrap: wrap;
}
.tags {
  display: flex;
  gap: 6px;
  margin-top: 10px;
}
.author {
  color: #606266;
  text-decoration: none;
}
.author:hover {
  color: #409eff;
}
.post-actions {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f2f3f5;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.replies {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px 24px 24px;
}
.replies h2 {
  font-size: 17px;
  margin: 0 0 16px;
}
.reply-item {
  display: flex;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px solid #f5f6f7;
}
.floor {
  width: 44px;
  color: #a8abb2;
  font-size: 13px;
  flex-shrink: 0;
}
.reply-body {
  flex: 1;
  min-width: 0;
}
.reply-meta {
  color: #909399;
  font-size: 12px;
  margin-bottom: 6px;
}
.reply-editor {
  margin-top: 22px;
}
.reply-actions {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
}
</style>
