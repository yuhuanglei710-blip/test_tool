import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getInfo, logout as logoutApi } from '@/api/auth'
import { setToken, clearToken } from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const roles = ref([])
  const permissions = ref([])

  async function login(form) {
    const res = await loginApi(form)
    setToken(res.data.token)
  }

  async function loadInfo() {
    const res = await getInfo()
    userInfo.value = res.data
    roles.value = res.data.roles || []
    permissions.value = res.data.permissions || []
    return res.data
  }

  async function logout() {
    try {
      await logoutApi()
    } catch (e) {
      /* ignore */
    }
    reset()
  }

  function reset() {
    clearToken()
    userInfo.value = null
    roles.value = []
    permissions.value = []
  }

  function hasPermission(perm) {
    return roles.value.includes('admin') || permissions.value.includes(perm)
  }

  return { userInfo, roles, permissions, login, loadInfo, logout, reset, hasPermission }
})
