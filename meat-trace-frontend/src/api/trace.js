import request from './request'

export function listTraceCodes() {
  return request.get('/trace/codes')
}

export function createTraceCode(data) {
  return request.post('/trace/codes', data)
}

export function deleteTraceCode(code) {
  return request.delete(`/trace/codes/${encodeURIComponent(code)}`)
}

export function getTraceDetail(code) {
  return request.get(`/trace/${encodeURIComponent(code)}`)
}
