import http from './http'

export function getMyStats(granularity = 'day') {
  return http.get('/statistics', { params: { granularity } })
}

export function getGlobalStats(granularity = 'day') {
  return http.get('/admin/statistics', { params: { granularity } })
}
