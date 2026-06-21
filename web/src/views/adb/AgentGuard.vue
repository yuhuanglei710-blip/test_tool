<template>
  <div class="page-container">
    <el-alert
      v-if="online"
      type="success"
      :closable="false"
      title="本地代理在线"
      description="已检测到本机 127.0.0.1:9527 的设备代理，可进行设备操作。"
      show-icon
      style="margin-bottom: 12px"
    />
    <template v-if="online">
      <slot />
    </template>

    <el-result v-else icon="warning" title="未检测到本地设备代理">
      <template #sub-title>
        <div class="guide">
          <p>ADB 设备操作需要在<strong>你自己的电脑</strong>上运行轻量级「本地代理」。设备物理连接在哪台电脑，就由那台电脑的代理处理。</p>
          <el-steps :active="4" align-center style="margin: 16px 0">
            <el-step title="安装 adb" description="Android Platform Tools 并加入 PATH" />
            <el-step title="下载代理" description="从 GitLab 获取 agent 包" />
            <el-step title="启动代理" description="java -jar test-tool-agent.jar" />
            <el-step title="自动联通" description="本页将自动检测并启用" />
          </el-steps>
          <p class="muted">代理仅监听 127.0.0.1:9527，不对局域网开放。启动后本页每 15 秒自动重试。</p>
        </div>
      </template>
      <template #extra>
        <el-button type="primary" :loading="checking" @click="recheck">重新检测</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, onActivated, onDeactivated } from 'vue'
import { checkAgentOnline } from '@/api/agent'

const online = ref(false)
const checking = ref(false)
let timer = null

async function recheck() {
  checking.value = true
  try {
    online.value = !!(await checkAgentOnline())
  } finally {
    checking.value = false
  }
}

function startPolling() {
  stopPolling()
  recheck()
  timer = setInterval(recheck, 15000)
}
function stopPolling() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

// 普通挂载 + keep-alive 激活时启动；失活/卸载时停止，避免定时器泄漏
onMounted(startPolling)
onActivated(startPolling)
onDeactivated(stopPolling)
onUnmounted(stopPolling)

defineExpose({ online })
</script>

<style scoped>
.guide { max-width: 640px; margin: 0 auto; text-align: left; color: #606266; }
.muted { color: #909399; font-size: 13px; }
</style>
