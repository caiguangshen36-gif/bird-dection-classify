import http from './http'

export function listSpecies(keyword = '', page = 0, size = 20) {
  const params = { page, size }
  if (keyword) params.keyword = keyword
  return http.get('/species', { params })
}

export function getSpecies(id) {
  return http.get(`/species/${id}`)
}
