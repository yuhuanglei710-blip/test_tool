<template>
  <AgentGuard ref="guard">
    <div class="adb-page">
      <el-alert v-if="!bundletoolReady" type="warning" :closable="false" show-icon class="mb"
        title="未配置 bundletool"
        description="AAB 转换需要 bundletool。请下载其 jar 并通过 BUNDLETOOL_PATH 环境变量指定后重启本地代理。" />

      <el-card shadow="never" class="mb">
        <div class="toolbar">
          <el-upload :auto-upload="false" :show-file-list="false" :on-change="onConvert" accept=".aab"
            :disabled="!bundletoolReady || converting">
            <el-button type="primary" :icon="RefreshRight" :disabled="!bundletoolReady" :loading="converting">
              上传 AAB 转 APK
            </el-button>
          </el-upload>
          <el-input v-model="outputDir" placeholder="存储目录，留空使用默认目录" style="width: 320px" clearable />
          <el-button @click="pickOutputDir">选择目录</el-button>
          <el-button :icon="Refresh" @click="load">刷新历史</el-button>
          <el-select v-model="serial" placeholder="安装到设备" style="width: 220px">
            <el-option v-for="d in devices" :key="d.serial" :label="d.model || d.serial"
              :value="d.serial" :disabled="d.status !== 'device'" />
          </el-select>
        </div>
        <div v-if="converting" class="hint"><el-icon class="is-loading"><Loading /></el-icon> 转换中，AAB 较大时请耐心等待…</div>
      </el-card>

      <el-card shadow="never">
        <template #header>转换历史</template>
        <el-table :data="rows" v-loading="loading" border>
          <el-table-column prop="fileName" label="产物 APK" min-width="200" show-overflow-tooltip />
          <el-table-column prop="packageName" label="包名" min-width="200" show-overflow-tooltip />
          <el-table-column label="大小" width="110">
            <template #default="{ row }">{{ fmtSize(row.size) }}</template>
          </el-table-column>
          <el-table-column label="转换时间" width="180">
            <template #default="{ row }">{{ fmtTime(row.convertTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button text type="primary" size="small" @click="openDetail(row)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="rows.length === 0" description="暂无转换记录" />
      </el-card>

      <el-dialog v-model="detailVisible" title="转换产物详情" width="520px">
        <el-descriptions v-if="detailRow" :column="1" border>
          <el-descriptions-item label="文件名">{{ detailRow.fileName }}</el-descriptions-item>
          <el-descriptions-item label="包名">{{ detailRow.packageName || '未知' }}</el-descriptions-item>
          <el-descriptions-item label="大小">{{ fmtSize(detailRow.size) }}</el-descriptions-item>
          <el-descriptions-item label="转换时间">{{ fmtTime(detailRow.convertTime) }}</el-descriptions-item>
          <el-descriptions-item label="存储路径">{{ detailRow.path }}</el-descriptions-item>
        </el-descriptions>
        <template #footer>
          <el-button @click="openContainingFolder(detailRow)">打开所在文件夹</el-button>
          <el-button @click="download(detailRow)">下载</el-button>
          <el-button type="primary" @click="install(detailRow)">安装到设备</el-button>
          <el-button type="danger" @click="remove(detailRow)">删除</el-button>
        </template>
      </el-dialog>
    </div>
  </AgentGuard>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, RefreshRight, Loading } from '@element-plus/icons-vue'
import AgentGuard from './AgentGuard.vue'
import {
  convertAab, aabHistory, installAabOutput, aabDownloadUrl, deleteAabOutput,
  listDevices, checkAgentOnline, chooseDir, openFolder
} from '@/api/agent'

const guard = ref()
const rows = ref([])
const devices = ref([])
const serial = ref('')
const loading = ref(false)
const converting = ref(false)
const env = ref(null)
const outputDir = ref('')
const detailVisible = ref(false)
const detailRow = ref(null)

const bundletoolReady = computed(() => env.value?.bundletoolAvailable)

async function load() {
  loading.value = true
  try {
    env.value = await checkAgentOnline()
    rows.value = (await aabHistory()).data
    devices.value = (await listDevices()).data
    if (!serial.value && devices.value.some((d) => d.status === 'device')) {
      serial.value = devices.value.find((d) => d.status === 'device').serial
    }
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function pickOutputDir() {
  try {
    const path = (await chooseDir(outputDir.value)).data
    if (path) outputDir.value = path
  } catch (e) {
    ElMessage.error(e.message || '选择目录失败')
  }
}

async function onConvert(file) {
  converting.value = true
  try {
    await convertAab(file.raw, outputDir.value)
    ElMessage.success('转换成功')
    load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    converting.value = false
  }
}

function openDetail(row) {
  detailRow.value = row
  detailVisible.value = true
}

async function install(row) {
  if (!serial.value) return ElMessage.warning('请先选择目标设备')
  try {
    await installAabOutput(serial.value, row.path)
    ElMessage.success('安装成功')
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function download(row) {
  window.open(aabDownloadUrl(row.path), '_blank')
}

async function openContainingFolder(row) {
  try {
    await openFolder(row.path)
  } catch (e) {
    ElMessage.error(e.message || '打开文件夹失败')
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除 ${row.fileName}？文件将被一并删除，不可恢复。`, '提示', { type: 'warning' })
    await deleteAabOutput(row.path)
    ElMessage.success('已删除')
    detailVisible.value = false
    load()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '删除失败')
  }
}

function fmtSize(n) {
  if (n > 1024 * 1024) return (n / 1024 / 1024).toFixed(1) + ' MB'
  if (n > 1024) return (n / 1024).toFixed(1) + ' KB'
  return n + ' B'
}
function fmtTime(ms) {
  return new Date(ms).toLocaleString()
}

load()
</script>

<style scoped>
.adb-page { padding: 16px; }
.mb { margin-bottom: 16px; }
.hint { margin-top: 8px; color: #e6a23c; }
</style>
