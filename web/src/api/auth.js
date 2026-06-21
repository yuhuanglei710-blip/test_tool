import request from '@/utils/request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function getInfo() {
  return request.get('/auth/getInfo')
}

export function getRouters() {
  return request.get('/auth/getRouters')
}

export function logout() {
  return request.post('/auth/logout')
}
