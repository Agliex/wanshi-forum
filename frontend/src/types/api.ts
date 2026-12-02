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
