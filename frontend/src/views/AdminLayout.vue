<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="aside">
      <div class="logo">📢 管理后台</div>
      <el-menu :default-active="activeMenu" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item index="/admin/dashboard"><el-icon><DataAnalysis /></el-icon>仪表盘</el-menu-item>
        <el-menu-item index="/admin/activities"><el-icon><Calendar /></el-icon>活动管理</el-menu-item>
        <el-menu-item index="/admin/registrations"><el-icon><Document /></el-icon>报名管理</el-menu-item>
        <el-menu-item index="/admin/users"><el-icon><User /></el-icon>用户管理</el-menu-item>
        <el-menu-item index="/admin/notifications"><el-icon><Bell /></el-icon>通知公告</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="right">
          <router-link to="/home" class="link">← 返回前台</router-link>
          <el-dropdown @command="onCommand">
            <span class="user">
              <el-avatar :size="30">{{ userStore.user?.nickname?.charAt(0) || 'A' }}</el-avatar>
              <span>{{ userStore.user?.nickname || 'Admin' }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>
<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeMenu = computed(() => route.path)
const titles = {
  '/admin/dashboard': '仪表盘',
  '/admin/activities': '活动管理',
  '/admin/registrations': '报名管理',
  '/admin/users': '用户管理',
  '/admin/notifications': '通知公告'
}
const currentTitle = computed(() => titles[route.path] || '')

function onCommand(cmd) {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>
<style scoped>
.admin-layout { height: 100vh; }
.aside { background: #304156; }
.logo { color: #fff; text-align: center; padding: 20px 0; font-size: 18px; font-weight: bold; border-bottom: 1px solid #1f2d3d; }
.header { background: #fff; display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #ebeef5; padding: 0 24px; }
.header .link { color: #409eff; text-decoration: none; margin-right: 16px; }
.user { display: flex; align-items: center; gap: 8px; cursor: pointer; color: #606266; }
.main { background: #f5f7fa; padding: 20px; }
</style>
