import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { apiLogin, apiMe, apiRegister, type RegisterPayload } from '@/api/auth'
import { tokenStorage } from '@/api/http'
import type { User } from '@/types/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(tokenStorage.get())
  const user = ref<User | null>(parseStoredUser())

  const isLoggedIn = computed(() => token.value.length > 0)

  function persist(nextToken: string, nextUser: User) {
    token.value = nextToken
    user.value = nextUser
    tokenStorage.set(nextToken)
    sessionStorage.setItem(tokenStorage.getUserKey(), JSON.stringify(nextUser))
  }

  async function login(username: string, password: string) {
    const response = await apiLogin({ username, password })
    persist(response.token, response.user)
  }

  async function register(payload: RegisterPayload) {
    const response = await apiRegister(payload)
    persist(response.token, response.user)
  }

  function logout() {
    token.value = ''
    user.value = null
    tokenStorage.clear()
  }

  async function refreshMe() {
    if (!token.value) {
      return
    }
    try {
      user.value = await apiMe()
      sessionStorage.setItem(tokenStorage.getUserKey(), JSON.stringify(user.value))
    } catch {
      logout()
    }
  }

  return { token, user, isLoggedIn, login, register, logout, refreshMe }
})

function parseStoredUser(): User | null {
  const raw = sessionStorage.getItem(tokenStorage.getUserKey())
  if (!raw) {
    return null
  }
  try {
    return JSON.parse(raw) as User
  } catch {
    return null
  }
}
