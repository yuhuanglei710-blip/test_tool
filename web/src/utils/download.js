// 将 axios blob 响应触发浏览器下载
export function downloadBlob(response, fallbackName) {
  const blob = new Blob([response.data])
  let fileName = fallbackName
  const disposition = response.headers?.['content-disposition']
  if (disposition) {
    const match = disposition.match(/filename\*=utf-8''([^;]+)/i)
    if (match) fileName = decodeURIComponent(match[1])
  }
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = fileName
  a.click()
  window.URL.revokeObjectURL(url)
}
