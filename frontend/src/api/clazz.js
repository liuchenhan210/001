import request from './request'

export function getClazzes(params) {
  return request.get('/clazzes', { params })
}

export function getClazz(id) {
  return request.get(`/clazzes/${id}`)
}

export function createClazz(data) {
  return request.post('/clazzes', data)
}

export function updateClazz(id, data) {
  return request.put(`/clazzes/${id}`, data)
}

export function deleteClazz(id) {
  return request.delete(`/clazzes/${id}`)
}

export function getClazzesByMajor(majorId) {
  return request.get(`/clazzes/major/${majorId}`)
}
