import http from './http'
import type { Board } from '@/types/api'

export function apiBoards(): Promise<Board[]> {
  return http.get('/boards') as unknown as Promise<Board[]>
}

export function apiBoard(id: number): Promise<Board> {
  return http.get(`/boards/${id}`) as unknown as Promise<Board>
}
