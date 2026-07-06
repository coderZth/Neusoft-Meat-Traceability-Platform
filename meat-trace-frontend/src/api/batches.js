import request from './request'

export function listBatches(type) {
  return request.get(`/batches/${type}`)
}

export function createBatch(type, data) {
  return request.post(`/batches/${type}`, data)
}

export function importBatches(type, data) {
  return request.post(`/batches/${type}/import`, data)
}

export function updateBatch(type, code, data) {
  return request.put(`/batches/${type}/${encodeURIComponent(code)}`, data)
}

export function deleteBatch(type, code) {
  return request.delete(`/batches/${type}/${encodeURIComponent(code)}`)
}
