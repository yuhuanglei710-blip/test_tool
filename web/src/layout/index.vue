<template>
  <el-container class="app-wrapper">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon><Tools /></el-icon>
        <span class="logo-text">测试工具平台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        unique-opened
      >
        <SidebarItem v-for="m in menuTree" :key="m.path" :menu="m" base="" />
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="navbar">
        <div class="left">
          <template v-if="!agentOnline">
            <el-icon class="agent-dot off"><Connection /></el-icon>
            <span class="agent-text">本地代理：离线</span>
          </template>
        </div>
        <el-dropdown @command="onCommand">
          <span class="user">
            <el-icon><UserFilled /></el-icon>
            {{ userStore.userInfo?.nickname || userStore.userInfo?.username }}
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item disabled>角色：{{ userStore.roles.join(', ') }}</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <keep-alive>
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { checkAgentOnline } from '@/api/agent'
import { resetRoutes } from '@/router'
import SidebarItem from './SidebarItem.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const agentOnline = ref(false)

const menuTree = computed(() => router.menuTree || [])
const activeMenu = computed(() => route.path)

async function onCommand(cmd) {
  if (cmd === 'logout') {
    await userStore.logout()
    resetRoutes()
    router.push('/login')
  }
}

onMounted(async () => {
  agentOnline.value = await checkAgentOnline()
  // 周期性探测本地代理在线状态
  setInterval(async () => {
    agentOnline.value = await checkAgentOnline()
  }, 15000)
})
</script>

<style scoped lang="scss">
.app-wrapper { height: 100vh; }
.sidebar {
  background: #304156;
  overflow-x: hidden;
  :deep(.el-menu) { border-right: none; }
}
.logo {
  height: 56px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  padding: 0 16px;
  font-weight: 600;
  background: #2b3a4d;
  .logo-text { white-space: nowrap; }
}
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  .left { display: flex; align-items: center; gap: 6px; color: #666; font-size: 13px; }
  .agent-dot.on { color: #67c23a; }
  .agent-dot.off { color: #c0c4cc; }
  .user { display: flex; align-items: center; gap: 4px; cursor: pointer; color: #333; }
}
.main { background: #f0f2f5; padding: 0; }
</style>
