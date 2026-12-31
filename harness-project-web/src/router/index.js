import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录 - Harness工程管理系统' }
  },
  {
    path: '/',
    name: 'MainLayout',
    component: () => import('../views/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '控制台 - Harness工程管理系统' }
      },
      {
        path: '/users',
        name: 'UserManagement',
        component: () => import('../views/UserManagement.vue'),
        meta: { title: '用户管理 - Harness工程管理系统' }
      },
      {
        path: '/policies',
        name: 'WorkflowPolicyManagement',
        component: () => import('../views/WorkflowPolicyManagement.vue'),
        meta: { title: '流程策略管理 - Harness工程管理系统' }
      },
      {
        path: '/risks',
        name: 'RiskRecordManagement',
        component: () => import('../views/RiskRecordManagement.vue'),
        meta: { title: '风险管理 - Harness工程管理系统' }
      },
      {
        path: '/audit-logs',
        name: 'AuditLogView',
        component: () => import('../views/AuditLogView.vue'),
        meta: { title: '审计日志 - Harness工程管理系统' }
      },
      {
        path: '/constraints',
        name: 'BehaviorConstraintManagement',
        component: () => import('../views/BehaviorConstraintManagement.vue'),
        meta: { title: '行为约束 - Harness工程管理系统' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = to.meta.title
  }

  // 检查登录状态
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router