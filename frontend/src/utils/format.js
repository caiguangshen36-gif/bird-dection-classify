const STATUS_LABELS = {
  SUCCESS: '成功',
  FAILED: '失败',
  PROCESSING: '处理中',
  PENDING: '待处理',
}

export function statusLabel(status) {
  return STATUS_LABELS[status] || status || '—'
}

export function statusClass(status) {
  if (status === 'SUCCESS') return 'status-success'
  if (status === 'FAILED') return 'status-failed'
  return ''
}

export function formatTime(value) {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return String(value).replace('T', ' ').slice(0, 16)
  }
  const pad = (number) => String(number).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

export function formatConfidence(value) {
  if (value === null || value === undefined || value === '') return '—'
  const number = Number(value)
  if (!Number.isFinite(number)) return '—'
  return `${Math.round(number * 1000) / 10}%`
}

export function formatDuration(value) {
  if (value === null || value === undefined || value === '') return '—'
  return `${value} ms`
}
