import request from '@/utils/request'

// 任务
export function pageTasks(params) {
  return request.get('/workbench/task/page', { params })
}
export function taskStat() {
  return request.get('/workbench/task/stat')
}
export function addTask(data) {
  return request.post('/workbench/task', data)
}
export function updateTask(data) {
  return request.put('/workbench/task', data)
}
export function deleteTask(id) {
  return request.delete(`/workbench/task/${id}`)
}
export function exportTasks(params) {
  return request.get('/workbench/task/export', { params, responseType: 'blob' })
}

// 工作记录
export function pageLogs(params) {
  return request.get('/workbench/log/page', { params })
}
export function addLog(data) {
  return request.post('/workbench/log', data)
}
export function updateLog(data) {
  return request.put('/workbench/log', data)
}
export function deleteLog(id) {
  return request.delete(`/workbench/log/${id}`)
}
export function exportLogs(params) {
  return request.get('/workbench/log/export', { params, responseType: 'blob' })
}
