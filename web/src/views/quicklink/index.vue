<template>
  <div class="page-container">
    <div class="toolbar">
      <el-input v-model="query.name" placeholder="名称" clearable style="width: 180px" @keyup.enter="load" />
      <el-input v-model="query.category" placeholder="分类" clearable style="width: 140px" @keyup.enter="load" />
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <el-button type="success" :icon="Plus" @click="openLinkDialog()">新增链接</el-button>
    </div>

    <el-table :data="rows" border v-loading="loading">
      <el-table-column prop="name" label="名称" min-width="140">
        <template #default="{ row }">
          <el-tag v-if="row.isTop === 1" size="small" type="danger" effect="plain">置顶</el-tag>
          {{ row.name }}
        </template>
      </el-table-column>
      <el-table-column prop="url" label="地址" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <el-link type="primary" :href="row.url" target="_blank">{{ row.url }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" :icon="Key" @click="openAccounts(row)">账号</el-button>
          <el-button text type="primary" :icon="CopyDocument" @click="copy(row.url)">复制链接</el-button>
          <el-button text type="primary" @click="openLinkDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除该链接？" @confirm="removeLink(row.id)">
            <template #reference><el-button text type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pager"
      layout="total, prev, pager, next"
      :total="total"
      :page-size="query.pageSize"
      :current-page="query.pageNum"
      @current-change="(p) => { query.pageNum = p; load() }"
    />

    <!-- 链接编辑 -->
    <el-dialog v-model="linkDialog" :title="linkForm.id ? '编辑链接' : '新增链接'" width="480px">
      <el-form :model="linkForm" label-width="70px">
        <el-form-item label="名称"><el-input v-model="linkForm.name" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="linkForm.url" placeholder="https://" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="linkForm.category" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="linkForm.remark" /></el-form-item>
        <el-form-item label="置顶"><el-switch v-model="linkForm.isTop" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="linkForm.sort" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="linkDialog = false">取消</el-button>
        <el-button type="primary" @click="saveLink">保存</el-button>
      </template>
    </el-dialog>

    <!-- 账号抽屉 -->
    <el-drawer v-model="accDrawer" :title="`「${current?.name}」的账号`" size="560px">
      <div class="toolbar">
        <el-button type="success" :icon="Plus" size="small" @click="openAccDialog()">新增账号</el-button>
      </div>
      <el-table :data="accounts" border size="small">
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column label="密码" width="150">
          <template #default="{ row }">
            <span v-if="!row.revealed">{{ row.hasPassword ? '••••••' : '—' }}</span>
            <span v-else class="pwd">{{ row.plain }}</span>
          </template>
        </el-table-column>
        <el-table-column label="可见" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.isShared ? 'success' : 'info'" effect="plain">
              {{ row.isShared ? '共享' : '私有' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="toggleReveal(row)">
              {{ row.revealed ? '隐藏' : '查看' }}
            </el-button>
            <el-button text type="primary" size="small" :icon="CopyDocument" @click="copyPwd(row)">复制</el-button>
            <template v-if="row.canEdit">
              <el-button text type="primary" size="small" @click="openAccDialog(row)">编辑</el-button>
              <el-popconfirm title="删除该账号？" @confirm="removeAccount(row.id)">
                <template #reference><el-button text type="danger" size="small">删除</el-button></template>
              </el-popconfirm>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="accounts.length === 0" description="暂无可见账号" />
    </el-drawer>

    <!-- 账号编辑 -->
    <el-dialog v-model="accDialog" :title="accForm.id ? '编辑账号' : '新增账号'" width="460px" append-to-body>
      <el-form :model="accForm" label-width="80px">
        <el-form-item label="账号"><el-input v-model="accForm.username" /></el-form-item>
        <el-form-item label="密码">
          <el-input v-model="accForm.password" type="password" show-password
            :placeholder="accForm.id ? '留空则不修改' : ''" />
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="accForm.remark" placeholder="如二级验证方式" /></el-form-item>
        <el-form-item label="共享给团队"><el-switch v-model="accForm.isShared" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="accDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAccount">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus, Key, CopyDocument } from '@element-plus/icons-vue'
import {
  pageLinks, addLink, updateLink, deleteLink,
  accountsByLink, addAccount, updateAccount, deleteAccount, revealPassword
} from '@/api/quicklink'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, name: '', category: '' })

async function load() {
  loading.value = true
  try {
    const res = await pageLinks(query)
    rows.value = res.data.rows
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

// ---- 链接 CRUD ----
const linkDialog = ref(false)
const linkForm = reactive({ id: null, name: '', url: '', category: '', remark: '', isTop: 0, sort: 0 })
function openLinkDialog(row) {
  Object.assign(linkForm, { id: null, name: '', url: '', category: '', remark: '', isTop: 0, sort: 0 }, row || {})
  linkDialog.value = true
}
async function saveLink() {
  if (linkForm.id) await updateLink(linkForm)
  else await addLink(linkForm)
  ElMessage.success('保存成功')
  linkDialog.value = false
  load()
}
async function removeLink(id) {
  await deleteLink(id)
  ElMessage.success('已删除')
  load()
}

// ---- 复制 ----
async function copy(text) {
  await navigator.clipboard.writeText(text)
  ElMessage.success('已复制')
}

// ---- 账号 ----
const accDrawer = ref(false)
const current = ref(null)
const accounts = ref([])

async function openAccounts(row) {
  current.value = row
  accDrawer.value = true
  await loadAccounts()
}
async function loadAccounts() {
  const res = await accountsByLink(current.value.id)
  accounts.value = res.data.map((a) => ({ ...a, revealed: false, plain: '' }))
}
async function toggleReveal(row) {
  if (row.revealed) {
    row.revealed = false
    return
  }
  const res = await revealPassword(row.id)
  row.plain = res.data.password
  row.revealed = true
}
async function copyPwd(row) {
  const res = await revealPassword(row.id)
  await navigator.clipboard.writeText(res.data.password)
  ElMessage.success('密码已复制')
}

const accDialog = ref(false)
const accForm = reactive({ id: null, linkId: null, username: '', password: '', remark: '', isShared: 0 })
function openAccDialog(row) {
  Object.assign(accForm,
    { id: null, linkId: current.value.id, username: '', password: '', remark: '', isShared: 0 },
    row ? { ...row, password: '' } : {})
  accForm.linkId = current.value.id
  accDialog.value = true
}
async function saveAccount() {
  if (accForm.id) await updateAccount(accForm)
  else await addAccount(accForm)
  ElMessage.success('保存成功')
  accDialog.value = false
  loadAccounts()
}
async function removeAccount(id) {
  await deleteAccount(id)
  ElMessage.success('已删除')
  loadAccounts()
}

onMounted(load)
</script>

<style scoped>
.pager { margin-top: 12px; justify-content: flex-end; }
.pwd { font-family: monospace; color: #e6a23c; }
</style>
