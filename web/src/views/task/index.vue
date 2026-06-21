<template>
  <div class="page-container">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="标题" clearable style="width: 160px" @keyup.enter="load" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option v-for="s in statusOpts" :key="s.value" :label="s.label" :value="s.value" />
      </el-select>
      <el-radio-group v-model="query.onlyMine" @change="load">
        <el-radio-button :value="true">我的任务</el-radio-button>
        <el-radio-button :value="false">全部任务</el-radio-button>
      </el-radio-group>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <el-button type="success" :icon="Plus" @click="openDialog()">新增任务</el-button>
      <el-button :icon="Download" @click="doExport">导出 Excel</el-button>
    </div>

    <el-table :data="rows" border v-loading="loading">
      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="project" label="项目" width="120" />
      <el-table-column label="优先级" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="priorityType(row.priority)">{{ priorityLabel(row.priority) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag size="small" :type="statusType(row.status)" effect="plain">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="进度" width="160">
        <template #default="{ row }"><el-progress :percentage="row.progress || 0" /></template>
      </el-table-column>
      <el-table-column prop="deadline" label="截止" width="120" />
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑任务' : '新增任务'" width="560px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="项目"><el-input v-model="form.project" placeholder="如 SlotX" /></el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="form.priority">
            <el-option label="低" value="0" /><el-option label="中" value="1" /><el-option label="高" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option v-for="s in statusOpts" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="进度"><el-slider v-model="form.progress" /></el-form-item>
        <el-form-item label="截止日期"><el-date-picker v-model="form.deadline" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="关联链接"><el-input v-model="form.refLinks" placeholder="Jira / 用例地址" /></el-form-item>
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
import { pageTasks, addTask, updateTask, deleteTask, exportTasks } from '@/api/workbench'
import { downloadBlob } from '@/utils/download'

const statusOpts = [
  { value: 'todo', label: '待办' }, { value: 'doing', label: '进行中' },
  { value: 'done', label: '已完成' }, { value: 'blocked', label: '阻塞' }
]
const statusLabel = (v) => statusOpts.find((s) => s.value === v)?.label || v
const statusType = (v) => ({ todo: 'info', doing: 'warning', done: 'success', blocked: 'danger' }[v] || 'info')
const priorityLabel = (v) => ({ '0': '低', '1': '中', '2': '高' }[v] || v)
const priorityType = (v) => ({ '0': 'info', '1': 'warning', '2': 'danger' }[v] || 'info')

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '', onlyMine: true })

async function load() {
  loading.value = true
  try {
    const res = await pageTasks(query)
    rows.value = res.data.rows
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const dialog = ref(false)
const defaults = () => ({ id: null, title: '', project: '', priority: '1', status: 'todo', progress: 0, deadline: null, description: '', refLinks: '' })
const form = reactive(defaults())
function openDialog(row) {
  Object.assign(form, defaults(), row || {})
  dialog.value = true
}
async function save() {
  if (!form.title) return ElMessage.warning('请填写标题')
  if (form.id) await updateTask(form)
  else await addTask(form)
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}
async function remove(id) {
  await deleteTask(id)
  ElMessage.success('已删除')
  load()
}
async function doExport() {
  const res = await exportTasks({ status: query.status, onlyMine: query.onlyMine })
  downloadBlob(res, '任务列表.xlsx')
}

onMounted(load)
</script>

<style scoped>
.pager { margin-top: 12px; justify-content: flex-end; }
</style>
