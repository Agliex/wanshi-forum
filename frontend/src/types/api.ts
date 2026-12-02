export interface User {
  id: number
  username: string
  nickname: string
  role: 'USER' | 'MODERATOR' | 'ADMIN'
}

export interface AuthResponse {
  token: string
  user: User
}

export interface Board {
  id: number
  name: string
  slug: string
  description: string
  postCount: number
}

export interface PostSummary {
  id: number
  boardId: number
  boardName: string
  title: string
  authorNickname: string
  replyCount: number
  viewCount: number
  likeCount: number
  pinned: boolean
  featured: boolean
  lastReplyAt: string
  createdAt: string
}

export interface PostDetail {
  id: number
  boardId: number
  boardName: string
  title: string
  contentMd: string
  contentHtml: string
  authorNickname: string
  authorUsername: string
  replyCount: number
  viewCount: number
  likeCount: number
  liked: boolean
  pinned: boolean
  featured: boolean
  tags: string[]
  createdAt: string
  updatedAt?: string
}

export interface Reply {
  id: number
  floorNo: number
  authorNickname: string
  authorUsername: string
  contentHtml: string
  createdAt: string
}

export interface PageResponse<T> {
  items: T[]
  page: number
  size: number
  total: number
  totalPages: number
}

export interface ApiError {
  code: string
  message: string
  details?: Record<string, string>
}

export interface NotificationItem {
  id: number
  type: 'REPLY'
  postId: number
  postTitle: string
  replyId?: number
  actorNickname: string
  read: boolean
  createdAt: string
}

export interface NotificationPage {
  items: NotificationItem[]
  page: number
  size: number
  total: number
  totalPages: number
  unreadCount: number
}

export interface UserProfile {
  id: number
  username: string
  nickname: string
  role: 'USER' | 'MODERATOR' | 'ADMIN'
  postCount: number
  replyCount: number
  joinedAt: string
}

export interface SiteStats {
  todayPosts: number
  totalPosts: number
  totalUsers: number
  totalReplies: number
  pendingReports: number
  hotPosts: PostSummary[]
}

export interface AdminReport {
  id: number
  targetType: 'POST' | 'REPLY'
  targetId: number
  targetLabel: string
  reporterNickname: string
  reason: string
  detail?: string
  status: 'PENDING' | 'RESOLVED' | 'REJECTED'
  createdAt: string
  handlerNickname?: string
  handledAt?: string
}

export interface AdminUser {
  id: number
  username: string
  nickname: string
  role: 'USER' | 'MODERATOR' | 'ADMIN'
  status: 'ACTIVE' | 'MUTED' | 'BANNED'
  postCount: number
  createdAt: string
}
