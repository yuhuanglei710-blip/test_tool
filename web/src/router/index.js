import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/request'
import { useUserStore } from '@/store/user'
import { getRouters } from '@/api/auth'

// 所有页面组件（按需动态匹配）
const viewModules = import.meta.glob('../views/**/*.vue')

// 静态路由
const constantRoutes = [
  { path: '/login', component: () => import('../views/login.vue'), meta: { hidden: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes
})

function resolveComponent(componentPath) {
  if (!componentPath) return undefined
  const key = `../views/${componentPath}.vue`
  return viewModules[key] || (() => import('../views/error/404.vue'))
}

// 将后端菜单树扁平化为 Layout 下的子路由
function flattenRoutes(menus, parentPath = '') {
  const routes = []
  for (const m of menus) {
    const fullPath = m.path.startsWith('/')
      ? m.path
      : `${parentPath}/${m.path}`.replace(/\/+/g, '/')
    if (m.component) {
      routes.push({
        path: fullPath.replace(/^\//, ''),
        component: resolveComponent(m.component),
        meta: { title: m.meta?.title, icon: m.meta?.icon }
      })
    }
    if (m.children && m.children.length) {
      routes.push(...flattenRoutes(m.children, fullPath))
    }
  }
  return routes
}

let routesLoaded = false

async function ensureDynamicRoutes() {
  if (routesLoaded) return
  const res = await getRouters()
  const dynamic = flattenRoutes(res.data || [])
  const layout = {
    path: '/',
    component: () => import('../layout/index.vue'),
    redirect: dynamic.length ? '/' + dynamic[0].path : '/login',
    children: dynamic
  }
  router.addRoute(layout)
  // 暴露给布局菜单使用
  router.menuTree = res.data || []
  routesLoaded = true
}

export function resetRoutes() {
  routesLoaded = false
}

router.beforeEach(async (to, from, next) => {
  const token = getToken()
  if (to.path === '/login') {
    return next()
  }
  if (!token) {
    return next('/login')
  }
  const userStore = useUserStore()
  try {
    if (!userStore.userInfo) {
      await userStore.loadInfo()
    }
    await ensureDynamicRoutes()
    if (!routesLoaded) return next('/login')
    // addRoute 后需要重新进入以匹配
    if (to.matched.length === 0) {
      return next({ ...to, replace: true })
    }
    next()
  } catch (e) {
    userStore.reset()
    next('/login')
  }
})

export default router
