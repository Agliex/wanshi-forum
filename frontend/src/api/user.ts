import http from './http'
import type { PageResponse, PostSummary, UserProfile } from '@/types/api'

export function apiUserProfile(username: string): Promise<UserProfile> {
  return http.get(`/users/${username}`) as unknown as Promise<UserProfile>
}

export function apiUserPosts(
  username: string,
  page = 0,
  size = 20
): Promise<PageResponse<PostSummary>> {
  return http.get(`/users/${username}/posts`, {
    params: { page, size }
  }) as unknown as Promise<PageResponse<PostSummary>>
}
