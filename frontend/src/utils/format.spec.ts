import { describe, expect, it } from 'vitest'
import { formatRelativeTime } from './format'

const now = new Date('2026-12-02T10:00:00Z')

describe('formatRelativeTime', () => {
  it('returns empty string for empty input', () => {
    expect(formatRelativeTime('', now)).toBe('')
    expect(formatRelativeTime(null, now)).toBe('')
  })

  it('returns 刚刚 within one minute', () => {
    expect(formatRelativeTime('2026-12-02T09:59:30Z', now)).toBe('刚刚')
  })

  it('returns minutes within one hour', () => {
    expect(formatRelativeTime('2026-12-02T09:30:00Z', now)).toBe('30 分钟前')
  })

  it('returns hours within one day', () => {
    expect(formatRelativeTime('2026-12-02T03:00:00Z', now)).toBe('7 小时前')
  })

  it('returns days within 30 days', () => {
    expect(formatRelativeTime('2026-11-28T10:00:00Z', now)).toBe('4 天前')
  })

  it('returns absolute date beyond 30 days', () => {
    expect(formatRelativeTime('2026-01-05T10:00:00Z', now)).toBe('2026-01-05')
  })
})
