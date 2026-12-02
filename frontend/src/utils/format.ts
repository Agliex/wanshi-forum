/**
 * 相对时间：刚刚 / N 分钟前 / N 小时前 / N 天前 / yyyy-MM-dd
 */
export function formatRelativeTime(iso: string | null | undefined, now: Date = new Date()): string {
  if (!iso) {
    return ''
  }
  const target = new Date(iso)
  if (Number.isNaN(target.getTime())) {
    return ''
  }
  const diffMs = now.getTime() - target.getTime()
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diffMs < minute) {
    return '刚刚'
  }
  if (diffMs < hour) {
    return `${Math.floor(diffMs / minute)} 分钟前`
  }
  if (diffMs < day) {
    return `${Math.floor(diffMs / hour)} 小时前`
  }
  if (diffMs < 30 * day) {
    return `${Math.floor(diffMs / day)} 天前`
  }
  const year = target.getFullYear()
  const month = String(target.getMonth() + 1).padStart(2, '0')
  const dayOfMonth = String(target.getDate()).padStart(2, '0')
  return `${year}-${month}-${dayOfMonth}`
}

export function formatDateTime(iso: string | null | undefined): string {
  if (!iso) {
    return ''
  }
  const target = new Date(iso)
  if (Number.isNaN(target.getTime())) {
    return ''
  }
  const year = target.getFullYear()
  const month = String(target.getMonth() + 1).padStart(2, '0')
  const day = String(target.getDate()).padStart(2, '0')
  const hour = String(target.getHours()).padStart(2, '0')
  const minute = String(target.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}
