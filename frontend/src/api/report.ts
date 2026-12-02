import http from './http'
import type { AdminReport } from '@/types/api'

export interface ReportPayload {
  targetType: 'POST' | 'REPLY'
  targetId: number
  reason: 'SPAM' | 'ABUSE' | 'AD' | 'OTHER'
  detail?: string
}

export function apiCreateReport(payload: ReportPayload): Promise<AdminReport> {
  return http.post('/reports', payload) as unknown as Promise<AdminReport>
}
