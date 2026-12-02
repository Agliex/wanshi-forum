import { beforeEach, describe, expect, it, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'

vi.mock('@/api/auth', () => ({
  apiLogin: vi.fn(async () => ({
    token: 'test-token',
    user: { id: 1, username: 'alice', nickname: '爱丽丝', role: 'USER' }
  })),
  apiRegister: vi.fn(),
  apiMe: vi.fn()
}))

import { useAuthStore } from './auth'

describe('auth store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    sessionStorage.clear()
  })

  it('starts logged out', () => {
    const store = useAuthStore()
    expect(store.isLoggedIn).toBe(false)
    expect(store.user).toBeNull()
  })

  it('persists token and user after login', async () => {
    const store = useAuthStore()
    await store.login('alice', 'demo1234')

    expect(store.isLoggedIn).toBe(true)
    expect(store.user?.nickname).toBe('爱丽丝')
    expect(sessionStorage.getItem('wanshi_token')).toBe('test-token')
    expect(sessionStorage.getItem('wanshi_user')).toContain('alice')
  })

  it('clears state after logout', async () => {
    const store = useAuthStore()
    await store.login('alice', 'demo1234')
    store.logout()

    expect(store.isLoggedIn).toBe(false)
    expect(store.user).toBeNull()
    expect(sessionStorage.getItem('wanshi_token')).toBeNull()
  })
})
