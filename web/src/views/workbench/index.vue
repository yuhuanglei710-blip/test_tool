<template>
  <div class="page-container">
    <h2 class="welcome">你好，{{ userStore.userInfo?.nickname }} 👋</h2>

    <el-row :gutter="16">
      <el-col :span="6" v-for="card in cards" :key="card.key">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-num" :style="{ color: card.color }">{{ stat[card.key] || 0 }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="quick" shadow="never">
      <template #header>
        <div class="card-header">
          <span>快捷链接</span>
          <el-button text type="primary" @click="$router.push('/quicklink')">管理</el-button>
        </div>
      </template>
      <div v-for="(group, cat) in groupedLinks" :key="cat" class="link-group">
        <div class="cat">{{ cat }}</div>
        <div class="links">
          <el-link
            v-for="l in group"
            :key="l.id"
            type="primary"
            :href="l.url"
            target="_blank"
            class="link-item"
          >
            <el-icon><Link /></el-icon>{{ l.name }}
          </el-link>
        </div>
      </div>
      <el-empty v-if="links.length === 0" description="暂无快捷链接" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { taskStat } from '@/api/workbench'
import { allLinks } from '@/api/quicklink'

const userStore = useUserStore()
const stat = ref({})
const links = ref([])

const cards = [
  { key: 'total', label: '我的任务总数', color: '#409EFF' },
  { key: 'doing', label: '进行中', color: '#E6A23C' },
  { key: 'todo', label: '待办', color: '#909399' },
  { key: 'done', label: '已完成', color: '#67C23A' }
]

const groupedLinks = computed(() => {
  const g = {}
  for (const l of links.value) {
    const cat = l.category || '未分类'
    ;(g[cat] = g[cat] || []).push(l)
  }
  return g
})

onMounted(async () => {
  stat.value = (await taskStat()).data
  links.value = (await allLinks()).data
})
</script>

<style scoped lang="scss">
.welcome { margin: 0 0 16px; color: #303133; }
.stat-card { text-align: center; }
.stat-num { font-size: 30px; font-weight: 700; }
.stat-label { color: #909399; margin-top: 6px; }
.quick { margin-top: 16px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.link-group { margin-bottom: 12px; }
.cat { color: #909399; font-size: 13px; margin-bottom: 6px; }
.links { display: flex; flex-wrap: wrap; gap: 16px; }
.link-item { font-size: 14px; }
</style>
