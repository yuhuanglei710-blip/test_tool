import axios from 'axios'

// 本地代理（每位成员本机运行，仅监听 127.0.0.1）。与中心后端是不同的地址。
export const AGENT_BASE = 'http://127.0.0.1:9527'

const agent = axios.create({
  baseURL: AGENT_BASE,
  timeout: 300000
})

// 统一解包 R 结构
agent.interceptors.response.use(
  (resp) => {
    if (resp.config.responseType === 'blob') return resp
    if (resp.data && resp.data.code !== 200) {
      return Promise.reject(new Error(resp.data.msg || '代理操作失败'))
    }
    return resp.data
  },
  (err) => Promise.reject(err)
)

/** 探测本地代理是否在线，返回环境能力或 false */
export async function checkAgentOnline() {
  try {
    const res = await agent.get('/health', { timeout: 2000 })
    return res.code === 200 ? res.data : false
  } catch (e) {
    return false
  }
}

// ---- 设备 / 应用 ----
export const listDevices = () => agent.get('/adb/devices')
export const listApps = (serial, includeSystem = false) =>
  agent.get('/adb/apps', { params: { serial, includeSystem } })
export const uninstallApp = (serial, pkg) => agent.post('/adb/uninstall', null, { params: { serial, pkg } })
export const clearApp = (serial, pkg) => agent.post('/adb/clear', null, { params: { serial, pkg } })
export const startApp = (serial, pkg) => agent.post('/adb/start', null, { params: { serial, pkg } })
export const stopApp = (serial, pkg) => agent.post('/adb/stop', null, { params: { serial, pkg } })
export const connectDevice = (address) => agent.post('/adb/connect', null, { params: { address } })
export const disconnectDevice = (address) => agent.post('/adb/disconnect', null, { params: { address } })
export const screenshotUrl = (serial) => `${AGENT_BASE}/adb/screenshot?serial=${encodeURIComponent(serial)}`
export const fetchAppMeta = (serial, pkg) =>
  agent.get('/adb/apps/meta', { params: { serial, pkg } })
export const appIconUrl = (serial, pkg) =>
  `${AGENT_BASE}/adb/apps/icon?serial=${encodeURIComponent(serial)}&pkg=${encodeURIComponent(pkg)}`

export function installApk(serial, file) {
  const fd = new FormData()
  fd.append('file', file)
  return agent.post(`/adb/install?serial=${encodeURIComponent(serial)}`, fd)
}

// ---- 安装包仓库 ----
export const listPackages = () => agent.get('/pkg/list')
export function uploadPackage(file) {
  const fd = new FormData()
  fd.append('file', file)
  return agent.post('/pkg/upload', fd)
}
export const deletePackage = (fileName) => agent.delete(`/pkg/${encodeURIComponent(fileName)}`)
export const installPackage = (serial, fileName) =>
  agent.post('/pkg/install', null, { params: { serial, fileName } })
export const downloadPackageUrl = (fileName) => `${AGENT_BASE}/pkg/download/${encodeURIComponent(fileName)}`

// ---- AAB 转换（产物以绝对路径 path 为唯一标识，可自选存储目录） ----
export function convertAab(file, outputDir) {
  const fd = new FormData()
  fd.append('file', file)
  if (outputDir) fd.append('outputDir', outputDir)
  return agent.post('/aab/convert', fd)
}
export const aabHistory = () => agent.get('/aab/history')
export const installAabOutput = (serial, path) =>
  agent.post('/aab/install', null, { params: { serial, path } })
export const aabDownloadUrl = (path) => `${AGENT_BASE}/aab/download?path=${encodeURIComponent(path)}`
export const deleteAabOutput = (path) => agent.delete('/aab/output', { params: { path } })

// ---- 系统交互（原生目录选择 / 在文件管理器中定位文件，均在本机弹出） ----
export const chooseDir = (initial) => agent.get('/system/choose-dir', { params: { initial } })
export const openFolder = (path) => agent.post('/system/open-folder', null, { params: { path } })
