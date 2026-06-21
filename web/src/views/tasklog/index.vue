<template>
  <div class="page-container">
    <div class="toolbar">
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始"
        end-placeholder="结束"
        value-format="YYYY-MM-DD"
        @change="load"
      />
      <el-input v-model="query.keyword" placeholder="内容关键字" clearable style="width: 180px" @keyup.enter="load" />
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <el-button type="success" :icon="Plus" @click="openDialog()">记一笔</el-button>
      <el-button :icon="Download" @click="doExport">导出 Excel</el-button>
    </div>

    <el-table :data="rows" border v-loading="loading">
      <el-table-column prop="logDate" label="日期" width="120" />
      <el-table-column prop="content" label="工作内容" min-width="300" show-overflow-tooltip />
      <el-table-column prop="hours" label="工时" width="80" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除？" @confirm="remove(row.id)">
            <template #reference><el-button text type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="pager" layout="total, prev, pager, next" :total="total"
      :page-size="query.pageSize" :current-page="query.pageNum"
      @current-change="(p) => { query.pageNum = p; load() }" />

    <el-dialog v-model="dialog" :title="form.id ? '编辑记录' : '新增工作记录'" width="520px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="日期"><el-date-picker v-model="form.logDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="工作内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="工时"><el-input-number v-model="form.hours" :min="0" :step="0.5" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus, Download } from '@element-plus/icons-vue'
import { pageLogs, addLog, updateLog, deleteLog, exportLogs } from '@/api/workbench'
import { downloadBlob } from '@/utils/download'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const dateRange = ref([])
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', startDate: '', endDate: '' })

async function load() {
  query.startDate = dateRange.value?.[0] || ''
  query.endDate = dateRange.value?.[1] || ''
  loading.value = true
  try {
    const res = await pageLogs(query)
    rows.value = res.data.rows
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const dialog = ref(false)
const defaults = () => ({ id: null, content: '', logDate: new Date().toISOString().slice(0, 10), hours: null })
const form = reactive(defaults())
function openDialog(row) {
  Object.assign(form, defaults(), row || {})
  dialog.value = true
}
async function save() {
  if (!form.content) return ElMessage.warning('请填写工作内容')
  if (form.id) await updateLog(form)
  else await addLog(form)
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}
async function remove(id) {
  await deleteLog(id)
  ElMessage.success('已删除')
  load()
}
async function doExport() {
  const res = await exportLogs({ keyword: query.keyword, startDate: query.startDate, endDate: query.endDate })
  downloadBlob(res, '工作记录.xlsx')
}

onMounted(load)
</script>

<style scoped>
.pager { margin-top: 12px; justify-content: flex-end; }
</style>
