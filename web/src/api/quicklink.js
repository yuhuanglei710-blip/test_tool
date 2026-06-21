import request from '@/utils/request'

// 链接
export function pageLinks(params) {
  return request.get('/quicklink/link/page', { params })
}
export function allLinks() {
  return request.get('/quicklink/link/all')
}
export function addLink(data) {
  return request.post('/quicklink/link', data)
}
export function updateLink(data) {
  return request.put('/quicklink/link', data)
}
export function deleteLink(id) {
  return request.delete(`/quicklink/link/${id}`)
}

// 账号
export function accountsByLink(linkId) {
  return request.get(`/quicklink/account/byLink/${linkId}`)
}
export function addAccount(data) {
  return request.post('/quicklink/account', data)
}
export function updateAccount(data) {
  return request.put('/quicklink/account', data)
}
export function deleteAccount(id) {
  return request.delete(`/quicklink/account/${id}`)
}
export function revealPassword(id) {
  return request.get(`/quicklink/account/${id}/password`)
}
