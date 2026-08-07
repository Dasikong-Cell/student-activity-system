import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { title: '登录' } },
  { path: '/register', component: () => import('@/views/Register.vue'), meta: { title: '注册' } },
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    redirect: '/home',
    meta: { requiresAuth: true },
    children: [
      { path: 'home', component: () => import('@/views/Home.vue') },
      { path: 'activities', component: () => import('@/views/ActivityList.vue') },
      { path: 'activities/:id', component: () => import('@/views/ActivityDetail.vue') },
      { path: 'my-registrations', component: () => import('@/views/MyRegistrations.vue') }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/views/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: 'dashboard', component: () => import('@/views/AdminDashboard.vue') },
      { path: 'activities', component: () => import('@/views/AdminActivities.vue') },
      { path: 'registrations', component: () => import('@/views/AdminRegistrations.vue') },
      { path: 'users', component: () => import('@/views/AdminUsers.vue') },
      { path: 'notifications', component: () => import('@/views/AdminNotifications.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, _, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 学生会活动报名系统` : '学生会活动报名系统'
  const store = useUserStore()
  if (to.meta.requiresAuth && !store.isLogin) return next('/login')
  if (to.meta.requiresAdmin && !store.isAdmin) return next('/')
  if (to.path.startsWith('/admin') && store.isLogin && !store.isAdmin) return next('/')
  next()
})

export default router
