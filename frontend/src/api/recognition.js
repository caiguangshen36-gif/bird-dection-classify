import http from './http'

export function recognize(file) {
  const form = new FormData()
  form.append('file', file)
  return http.post('/recognitions', form, { timeout: 120000 })
}

export function listRecords({ page = 0, size = 10, status, speciesName, startTime, endTime } = {}) {
  const params = { page, size }
  if (status) params.status = status
  if (speciesName) params.speciesName = speciesName
  if (startTime) params.startTime = startTime
  if (endTime) params.endTime = endTime
  return http.get('/recognitions', { params })
}

export function deleteRecord(id) {
  return http.delete(`/recognitions/${id}`)
}

export function retryRecord(id) {
  return http.post(`/recognitions/${id}/retry`)
}

export function getRecord(id) {
  return http.get(`/recognitions/${id}`)
}

export async function fetchRecordImage(id) {
  const blob = await http.get(`/recognitions/${id}/image`, {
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
