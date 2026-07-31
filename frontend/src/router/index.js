import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/LoginView.vue'),
    meta: { requiresAuth: false, title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: '/home',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/home/HomeView.vue'),
        meta: { title: '首页', icon: 'HomeFilled', roles: ['ADMIN', 'MARKET', 'VIEWER'] }
      },
      {
        path: 'archive',
        name: 'Archive',
        component: () => import('../views/archive/ArchiveView.vue'),
        meta: { title: '档案管理', icon: 'Files', roles: ['ADMIN', 'MARKET'] }
      },
      {
        path: 'archive/detail/:id',
        name: 'ArchiveDetail',
        component: () => import('../views/archive/ArchiveDetailView.vue'),
        meta: { title: '档案详情', roles: ['ADMIN', 'MARKET', 'VIEWER'], hidden: true }
      },
      {
        path: 'product',
        name: 'Product',
        component: () => import('../views/product/ProductView.vue'),
        meta: { title: '产品管理', icon: 'Goods', roles: ['ADMIN', 'MARKET'] }
      },
      {
        path: 'project',
        name: 'Project',
        component: () => import('../views/project/ProjectView.vue'),
        meta: { title: '项目管理', icon: 'Folder', roles: ['ADMIN', 'MARKET'] }
      },
      {
        path: 'log',
        name: 'Log',
        component: () => import('../views/log/LogView.vue'),
        meta: { title: '日志中心', icon: 'DocumentCopy', roles: ['ADMIN'] }
      },
      {
        path: 'system/user',
        name: 'User',
        component: () => import('../views/system/UserView.vue'),
        meta: { title: '用户管理', icon: 'User', roles: ['ADMIN'] }
      },
      {
        path: 'system/backup',
        name: 'Backup',
        component: () => import('../views/system/BackupView.vue'),
        meta: { title: '备份管理', icon: 'Coin', roles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ left: 0, top: 0 })
})

/**
 * 从 Pinia store 安全读取用户角色编码
 */
function getRoleCode() {
  try {
    const userStore = useUserStore()
    return userStore.userInfo?.roleCode || ''
  } catch {
    return ''
  }
}

// 全局前置守卫：鉴权 + 角色校验
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title
    ? `${to.meta.title} - 产品项目档案管理系统`
    : '产品项目档案管理系统'

  const userStore = useUserStore()
  const token = userStore.token
  const isAuthRequired = to.meta.requiresAuth !== false

  // 不需要认证的页面（如登录页）
  if (!isAuthRequired) {
    // 已登录用户访问登录页，重定向到首页
    if (token && to.path === '/login') {
      next('/home')
      return
    }
    next()
    return
  }

  // 需要认证但未登录 → 跳转登录页
  if (!token) {
    next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
    return
  }

  // 角色权限校验（从 Pinia store 读取）
  const roleCode = getRoleCode()
  const roles = to.meta.roles

  // 如果有角色限制但用户角色不匹配，重定向到首页
  // 注意：如果角色为空（刚登录但状态未同步），放行到 /home，不强制登出
  if (roles && roles.length && roleCode && !roles.includes(roleCode)) {
    if (to.path === '/home') {
      next()
      return
    }
    next('/home')
    return
  }

  next()
})

export default router
