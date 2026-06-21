<template>
  <AgentGuard>
    <div class="adb-page">
      <el-card shadow="never" class="mb">
        <div class="toolbar">
          <el-upload :auto-upload="false" :show-file-list="false" :on-change="onUpload" accept=".apk,.aab">
            <el-button type="success" :icon="Upload">上传安装包</el-button>
          </el-upload>
          <el-button :icon="Refresh" @click="load">刷新</el-button>
          <el-select v-model="serial" placeholder="安装到设备" style="width: 240px">
            <el-option v-for="d in devices" :key="d.serial"
              :label="`${d.model || d.serial}`" :value="d.serial" :disabled="d.status !== 'device'" />
          </el-select>
        </div>
        <div v-if="uploading" class="hint"><el-icon class="is-loading"><Loading /></el-icon> 上传中…</div>
      </el-card>

      <el-card shadow="never">
        <template #header>本地安装包仓库（永久保留，重启可查）</template>
        <el-table :data="rows" v-loading="loading" border>
          <el-table-column prop="fileName" label="文件名" min-width="240" show-overflow-tooltip />
          <el-table-column label="类型" width="80">
            <template #default="{ row }"><el-tag size="small">{{ row.type }}</el-tag></template>
          </el-table-column>
          <el-table-column label="大小" width="110">
            <template #default="{ row }">{{ fmtSize(row.size) }}</template>
          </el-table-column>
          <el-table-column label="时间" width="170">
            <template #default="{ row }">{{ fmtTime(row.lastModified) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="240">
            <template #default="{ row }">
              <el-button text type="primary" size="small" :disabled="row.type !== 'APK'" @click="install(row)">
                安装到设备
              </el-button>
              <el-button text type="primary" size="small" @click="download(row)">下载</el-button>
              <el-popconfirm title="确认删除该安装包？" @confirm="remove(row)">
                <template #reference><el-button text type="danger" size="small">删除</el-button></template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="rows.length === 0" description="仓库为空，上传 APK/AAB 以便复用" />
      </el-card>
    </div>
  </AgentGuard>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, Refresh, Loading } from '@element-plus/icons-vue'
import AgentGuard from './AgentGuard.vue'
import {
  listPackages, uploadPackage, deletePackage, installPackage, downloadPackageUrl, listDevices
} from '@/api/agent'

const rows = ref([])
const devices = ref([])
const serial = ref('')
const loading = ref(false)
const uploading = ref(false)

async function load() {
  loading.value = true
  try {
    rows.value = (await listPackages()).data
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

async function onUpload(file) {
  uploading.value = true
  try {
    await uploadPackage(file.raw)
    ElMessage.success('已入库')
    load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    uploading.value = false
  }
}

async function install(row) {
  if (!serial.value) return ElMessage.warning('请先选择目标设备')
  try {
    await installPackage(serial.value, row.fileName)
    ElMessage.success('安装成功')
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function download(row) {
  window.open(downloadPackageUrl(row.fileName), '_blank')
}

async function remove(row) {
  await deletePackage(row.fileName)
  ElMessage.success('已删除')
  load()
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
