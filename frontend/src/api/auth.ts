import http from './http'
import type { AuthResponse, User } from '@/types/api'

export interface RegisterPayload {
  username: string
  password: string
  nickname: string
}

export interface LoginPayload {
  username: string
  password: string
}

export function apiRegister(payload: RegisterPayload): Promise<AuthResponse> {
  return http.post('/auth/register', payload) as unknown as Promise<AuthResponse>
}

export function apiLogin(payload: LoginPayload): Promise<AuthResponse> {
  return http.post('/auth/login', payload) as unknown as Promise<AuthResponse>
}

export function apiMe(): Promise<User> {
  return http.get('/auth/me') as unknown as Promise<User>
}
