import http from './http'

export function listUsers({ page = 0, size = 20, username } = {}) {
  const params = { page, size }
  if (username) params.username = username
  return http.get('/admin/users', { params })
}

export function updateUserStatus(id, enabled) {
  return http.put(`/admin/users/${id}/status`, { enabled })
}

export function listAdminRecords(params = {}) {
  return http.get('/admin/recognitions', { params })
}

export function deleteAdminRecord(id) {
  return http.delete(`/admin/recognitions/${id}`)
}

export function getAdminRecord(id) {
  return http.get(`/admin/recognitions/${id}`)
}

export async function fetchAdminRecordImage(id) {
  const blob = await http.get(`/admin/recognitions/${id}/image`, {
    responseType: 'blob',
    timeout: 30000,
    imageRequest: true,
  })
  const type = blob?.type || ''
  if (!(blob instanceof Blob) || type.includes('json') || type.startsWith('text/')) {
    throw new Error('原图暂时无法读取')
  }
  return blob
}

export function listAdminSpecies(params = {}) {
  return http.get('/admin/species', { params })
}

export function createSpecies(payload) {
  return http.post('/admin/species', payload)
}

export function updateSpecies(id, payload) {
  return http.put(`/admin/species/${id}`, payload)
}

export function updateSpeciesStatus(id, enabled) {
  return http.put(`/admin/species/${id}/status`, { enabled })
}

export function deleteSpecies(id) {
  return http.delete(`/admin/species/${id}`)
}

export function clearSpecies() {
  return http.delete('/admin/species', { params: { confirm: 'all' } })
}

export function importSpecies() {
  return http.post('/admin/species/import')
}

export function checkSpeciesConsistency() {
  return http.get('/admin/species/consistency')
}

export function uploadSpeciesImage(id, file) {
  const form = new FormData()
  form.append('file', file)
  return http.post(`/admin/species/${id}/image`, form)
}

export function listOperationLogs(page = 0, size = 20) {
  return http.get('/admin/operation-logs', { params: { page, size } })
}

export function listClsModels() {
  return http.get('/admin/models')
}

export function activateClsModel(key) {
  return http.post(`/admin/models/${key}/activate`)
}
