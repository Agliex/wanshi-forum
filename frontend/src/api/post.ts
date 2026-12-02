import http from './http'
import type { PageResponse, PostDetail, PostSummary, Reply } from '@/types/api'

export interface PostPayload {
  boardId: number
  title: string
  contentMd: string
  tags: string[]
}

export interface PostUpdatePayload {
  title: string
  contentMd: string
  tags: string[]
}

export function apiPostsByBoard(
  boardId: number,
  page = 0,
  size = 20
): Promise<PageResponse<PostSummary>> {
  return http.get(`/boards/${boardId}/posts`, {
    params: { page, size }
  }) as unknown as Promise<PageResponse<PostSummary>>
}

export function apiLatestPosts(page = 0, size = 10): Promise<PageResponse<PostSummary>> {
  return http.get('/posts', { params: { page, size } }) as unknown as Promise<PageResponse<PostSummary>>
}

export function apiPostDetail(id: number): Promise<PostDetail> {
  return http.get(`/posts/${id}`) as unknown as Promise<PostDetail>
}

export function apiCreatePost(payload: PostPayload): Promise<PostDetail> {
  return http.post('/posts', payload) as unknown as Promise<PostDetail>
}

export function apiUpdatePost(id: number, payload: PostUpdatePayload): Promise<PostDetail> {
  return http.patch(`/posts/${id}`, payload) as unknown as Promise<PostDetail>
}

export function apiDeletePost(id: number): Promise<void> {
  return http.delete(`/posts/${id}`) as unknown as Promise<void>
}

export function apiReplies(
  postId: number,
  page = 0,
  size = 20
): Promise<PageResponse<Reply>> {
  return http.get(`/posts/${postId}/replies`, {
    params: { page, size }
  }) as unknown as Promise<PageResponse<Reply>>
}

export function apiCreateReply(postId: number, contentMd: string): Promise<Reply> {
  return http.post(`/posts/${postId}/replies`, { contentMd }) as unknown as Promise<Reply>
}

export function apiDeleteReply(id: number): Promise<void> {
  return http.delete(`/replies/${id}`) as unknown as Promise<void>
}

export function apiPreviewMarkdown(contentMd: string): Promise<{ html: string }> {
  return http.post('/markdown/preview', { contentMd }) as unknown as Promise<{ html: string }>
}

export function apiSearch(
  q: string,
  page = 0,
  size = 20
): Promise<PageResponse<PostSummary>> {
  return http.get('/search', { params: { q, page, size } }) as unknown as Promise<
    PageResponse<PostSummary>
  >
}

export function apiLikePost(id: number): Promise<{ liked: boolean; likeCount: number }> {
  return http.post(`/posts/${id}/like`) as unknown as Promise<{
    liked: boolean
    likeCount: number
  }>
}

export function apiUnlikePost(id: number): Promise<{ liked: boolean; likeCount: number }> {
  return http.delete(`/posts/${id}/like`) as unknown as Promise<{
    liked: boolean
    likeCount: number
  }>
}

export function apiPinPost(id: number, pinned: boolean): Promise<PostDetail> {
  return http.patch(`/posts/${id}/pin`, { pinned }) as unknown as Promise<PostDetail>
}

export function apiFeaturePost(id: number, featured: boolean): Promise<PostDetail> {
  return http.patch(`/posts/${id}/feature`, { featured }) as unknown as Promise<PostDetail>
}
