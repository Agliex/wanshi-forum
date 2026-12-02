import http from './http'
import type {
  AdminReport,
  AdminUser,
  Board,
  PageResponse,
  SiteStats
} from '@/types/api'

export function apiStats(): Promise<SiteStats> {
  return http.get('/stats') as unknown as Promise<SiteStats>
}

export function apiAdminReports(
  status: string | undefined,
  page = 0,
  size = 20
): Promise<PageResponse<AdminReport>> {
  return http.get('/admin/reports', {
    params: { status, page, size }
  }) as unknown as Promise<PageResponse<AdminReport>>
}

export function apiHandleReport(id: number, status: string): Promise<AdminReport> {
  return http.post(`/admin/reports/${id}/handle`, { status }) as unknown as Promise<AdminReport>
}

export interface BoardPayload {
  name: string
  slug: string
  description: string
  sortOrder: number
}

export function apiCreateBoard(payload: BoardPayload): Promise<Board> {
  return http.post('/admin/boards', payload) as unknown as Promise<Board>
}

export function apiUpdateBoard(id: number, payload: BoardPayload): Promise<Board> {
  return http.patch(`/admin/boards/${id}`, payload) as unknown as Promise<Board>
}

export function apiDeleteBoard(id: number): Promise<void> {
  return http.delete(`/admin/boards/${id}`) as unknown as Promise<void>
}

export function apiAdminUsers(page = 0, size = 20): Promise<PageResponse<AdminUser>> {
  return http.get('/admin/users', { params: { page, size } }) as unknown as Promise<
    PageResponse<AdminUser>
  >
}

export function apiMuteUser(id: number, muted: boolean): Promise<AdminUser> {
  return http.post(`/admin/users/${id}/mute`, { muted }) as unknown as Promise<AdminUser>
}
