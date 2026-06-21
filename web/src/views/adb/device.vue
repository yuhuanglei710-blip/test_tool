<template>
  <AgentGuard>
    <div class="adb-page">
      <el-card shadow="never" class="mb">
        <div class="toolbar">
          <el-button type="primary" :icon="Refresh" @click="loadDevices">刷新设备</el-button>
          <el-input v-model="connectAddr" placeholder="IP:Port 网络连接" style="width: 200px" />
          <el-button :icon="Link" @click="doConnect">连接</el-button>
          <el-select v-model="serial" placeholder="选择设备" style="width: 260px" @change="loadApps">
            <el-option v-for="d in devices" :key="d.serial"
              :label="`${d.model || d.serial} (${d.serial} / ${d.status})`" :value="d.serial"
              :disabled="d.status !== 'device'" />
          </el-select>
        </div>
        <el-descriptions v-if="currentDevice" :column="4" border size="small" class="mt">
          <el-descriptions-item label="序列号">{{ currentDevice.serial }}</el-descriptions-item>
          <el-descriptions-item label="型号">{{ currentDevice.model || '—' }}</el-descriptions-item>
          <el-descriptions-item label="Android">{{ currentDevice.androidVersion || '—' }}</el-descriptions-item>
          <el-descriptions-item label="连接">{{ currentDevice.connectType }}</el-descriptions-item>
        </el-descriptions>
        <el-empty v-if="devices.length === 0" description="未发现设备，请用 USB 连接手机并开启 USB 调试" :image-size="60" />
      </el-card>

      <el-row v-if="serial" :gutter="16">
        <el-col :span="14">
          <el-card shadow="never">
            <template #header>
              <div class="card-header">
                <span>已安装应用</span>
                <span>
                  <el-checkbox v-model="includeSystem" @change="loadApps">含系统应用</el-checkbox>
                  <el-input v-model="appFilter" placeholder="搜索应用名称或包名" size="small" style="width: 180px; margin-left: 8px" clearable />
                </span>
              </div>
            </template>
            <el-table :data="pagedApps" height="420" v-loading="appsLoading" size="small">
              <el-table-column label="应用" min-width="220">
                <template #default="{ row }">
                  <div class="app-cell">
                    <el-avatar :size="24" shape="square" :src="row.iconAvailable ? appIconUrl(serial, row.packageName) : ''" class="app-icon">
                      <el-icon><Box /></el-icon>
                    </el-avatar>
                    <span class="app-name">{{ row.appName || row.packageName }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="类型" width="70">
                <template #default="{ row }">
                  <el-tag size="small" :type="row.system ? 'info' : 'success'" effect="plain">
                    {{ row.system ? '系统' : '第三方' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120">
                <template #default="{ row }">
                  <div class="op-cell">
                    <el-button text type="primary" size="small" @click="op('start', row)">启动</el-button>
                    <el-button text size="small" @click="openDetail(row)">详情</el-button>
                  </div>
                </template>
              </el-table-column>
            </el-table>
            <div class="pager">
              <el-pagination
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="filteredApps.length"
                layout="total, prev, pager, next"
                small
                @current-change="onPageChange"
              />
            </div>
          </el-card>
        </el-col>

        <el-col :span="10">
          <el-card shadow="never" class="mb">
            <template #header>拖拽安装 APK 到当前设备</template>
            <el-upload drag :auto-upload="false" :show-file-list="false" :on-change="onApkChosen" accept=".apk">
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">将 APK 拖到此处，或<em>点击选择</em></div>
            </el-upload>
            <div v-if="installing" class="installing"><el-icon class="is-loading"><Loading /></el-icon> 安装中…</div>
          </el-card>
          <el-card shadow="never">
            <template #header>
              <div class="card-header"><span>实时截图</span>
                <el-button size="small" :icon="Camera" @click="shot">截图</el-button>
              </div>
            </template>
            <el-image v-if="shotUrl" :src="shotUrl" fit="contain" style="max-height: 360px; width: 100%" />
            <el-empty v-else description="点击截图查看当前屏幕" :image-size="60" />
          </el-card>
        </el-col>
      </el-row>

      <el-dialog v-model="detailVisible" title="应用详情" width="480">
        <el-descriptions v-if="detailRow" :column="1" size="small" border>
          <el-descriptions-item label="应用名称">{{ detailRow.appName || '—' }}</el-descriptions-item>
          <el-descriptions-item label="包名">
            <span class="pkg-text">{{ detailRow.packageName }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="版本">{{ detailRow.versionName || '—' }}（{{ detailRow.versionCode ?? '—' }}）</el-descriptions-item>
          <el-descriptions-item label="minSdk / targetSdk">{{ detailRow.minSdkVersion || '—' }} / {{ detailRow.targetSdkVersion || '—' }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ detailRow.system ? '系统应用' : '第三方应用' }}</el-descriptions-item>
        </el-descriptions>
        <template #footer>
          <el-button type="primary" @click="op('start', detailRow)">启动</el-button>
          <el-button type="warning" @click="op('stop', detailRow)">停止</el-button>
          <el-button type="warning" @click="op('clear', detailRow)">清数据</el-button>
          <el-button type="danger" @click="uninstallFromDetail">卸载</el-button>
        </template>
      </el-dialog>
    </div>
  </AgentGuard>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Link, UploadFilled, Camera, Loading, Box } from '@element-plus/icons-vue'
import AgentGuard from './AgentGuard.vue'
import {
  listDevices, listApps, uninstallApp, clearApp, startApp, stopApp,
  installApk, connectDevice, screenshotUrl, fetchAppMeta, appIconUrl
} from '@/api/agent'

const devices = ref([])
const serial = ref('')
const apps = ref([])
const appsLoading = ref(false)
const includeSystem = ref(false)
const appFilter = ref('')
const connectAddr = ref('')
const installing = ref(false)
const shotUrl = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const detailVisible = ref(false)
const detailRow = ref(null)

const currentDevice = computed(() => devices.value.find((d) => d.serial === serial.value))
const filteredApps = computed(() => {
  const kw = appFilter.value.trim().toLowerCase()
  if (!kw) return apps.value
  return apps.value.filter(
    (a) => a.packageName.toLowerCase().includes(kw) || (a.appName && a.appName.toLowerCase().includes(kw))
  )
})
// 真正的懒加载：只对“当前这一页”发请求，而不是一次性把全部应用都拉一遍图标/名称
const pagedApps = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredApps.value.slice(start, start + pageSize.value)
})

watch(pagedApps, (list) => queueAppMetaFetch(serial.value, list))

async function loadDevices() {
  try {
    const res = await listDevices()
    devices.value = res.data
    if (!serial.value && devices.value.some((d) => d.status === 'device')) {
      serial.value = devices.value.find((d) => d.status === 'device').serial
      loadApps()
    }
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function loadApps() {
  if (!serial.value) return
  appsLoading.value = true
  currentPage.value = 1
  try {
    apps.value = (await listApps(serial.value, includeSystem.value)).data
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    appsLoading.value = false
  }
}

function onPageChange() {
  queueAppMetaFetch(serial.value, pagedApps.value)
}

// 每页最多 pageSize 条，小并发即可，不会再像之前那样一次性触发上百个 pull 请求
const META_CONCURRENCY = 3
function queueAppMetaFetch(forSerial, list) {
  let cursor = 0
  const next = () => {
    if (forSerial !== serial.value) return // 已切换设备，放弃旧队列
    if (cursor >= list.length) return
    const row = list[cursor++]
    loadAppMeta(row).finally(next)
  }
  for (let i = 0; i < META_CONCURRENCY; i++) next()
}

async function loadAppMeta(row) {
  if (row.appName !== undefined) return // 已加载过或正在加载
  row.appName = null // 标记“加载中”，避免重复触发
  try {
    const meta = (await fetchAppMeta(serial.value, row.packageName)).data
    Object.assign(row, meta)
  } catch (e) {
    row.appName = row.packageName
    row.iconAvailable = false
  }
}

function openDetail(row) {
  detailRow.value = row
  detailVisible.value = true
  loadAppMeta(row)
}

async function doConnect() {
  try {
    const res = await connectDevice(connectAddr.value)
    ElMessage.success(res.data || '已发送连接')
    loadDevices()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function op(action, row) {
  const labels = { start: '启动', stop: '停止', clear: '清除数据', uninstall: '卸载' }
  if (['clear', 'uninstall'].includes(action)) {
    await ElMessageBox.confirm(`确认${labels[action]} ${row.packageName}？`, '提示', { type: 'warning' })
  }
  const fn = { start: startApp, stop: stopApp, clear: clearApp, uninstall: uninstallApp }[action]
  try {
    await fn(serial.value, row.packageName)
    ElMessage.success(`${labels[action]}成功`)
    if (action === 'uninstall') loadApps()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function uninstallFromDetail() {
  try {
    await op('uninstall', detailRow.value)
    detailVisible.value = false
  } catch (e) {
    // 用户取消确认框，留在详情弹窗即可
  }
}

async function onApkChosen(file) {
  installing.value = true
  try {
    await installApk(serial.value, file.raw)
    ElMessage.success('安装成功')
    loadApps()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    installing.value = false
  }
}

function shot() {
  // 加时间戳避免缓存
  shotUrl.value = screenshotUrl(serial.value) + '&t=' + Date.now()
}

loadDevices()
</script>

<style scoped lang="scss">
.adb-page { padding: 16px; }
.mb { margin-bottom: 16px; }
.mt { margin-top: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.installing { margin-top: 8px; color: #e6a23c; }
.app-cell { display: flex; align-items: center; gap: 8px; overflow: hidden; }
.app-icon { flex: none; background: #f2f3f5; }
.app-name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.pkg-text { word-break: break-all; }
.op-cell { display: flex; align-items: center; flex-wrap: nowrap; white-space: nowrap; }
.pager { margin-top: 10px; display: flex; justify-content: flex-end; }
</style>
