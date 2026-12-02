import http from './http'
import type { NotificationPage } from '@/types/api'

export function apiNotifications(page = 0, size = 20): Promise<NotificationPage> {
  return http.get('/notifications', { params: { page, size } }) as unknown as Promise<NotificationPage>
}

export function apiUnreadCount(): Promise<{ count: number }> {
  return http.get('/notifications/unread-count') as unknown as Promise<{ count: number }>
}

export function apiMarkAllRead(): Promise<{ ok: boolean }> {
  return http.post('/notifications/read-all') as unknown as Promise<{ ok: boolean }>
}

export function apiMarkRead(id: number): Promise<{ ok: boolean }> {
  return http.post(`/notifications/${id}/read`) as unknown as Promise<{ ok: boolean }>
}
