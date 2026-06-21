<template>
  <!-- 目录（有子菜单） -->
  <el-sub-menu v-if="hasChildren" :index="fullPath">
    <template #title>
      <el-icon v-if="menu.meta?.icon"><component :is="menu.meta.icon" /></el-icon>
      <span>{{ menu.meta?.title }}</span>
    </template>
    <SidebarItem v-for="c in menu.children" :key="c.path" :menu="c" :base="fullPath" />
  </el-sub-menu>

  <!-- 叶子菜单 -->
  <el-menu-item v-else :index="fullPath">
    <el-icon v-if="menu.meta?.icon"><component :is="menu.meta.icon" /></el-icon>
    <template #title>{{ menu.meta?.title }}</template>
  </el-menu-item>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  menu: { type: Object, required: true },
  base: { type: String, default: '' }
})

const hasChildren = computed(() => props.menu.children && props.menu.children.length > 0)

const fullPath = computed(() => {
  const p = props.menu.path
  if (p.startsWith('/')) return p
  return `${props.base}/${p}`.replace(/\/+/g, '/')
})
</script>
