import http from './http'

export function listUsers(page = 0, size = 20) {
  return http.get('/admin/users', { params: { page, size } })
}

export function updateUserStatus(id, enabled) {
  return http.put(`/admin/users/${id}/status`, { enabled })
}
