<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="header-left">
        <router-link to="/home" class="brand">📢 学生会活动报名系统</router-link>
        <el-menu mode="horizontal" :default-active="activeMenu" class="nav" router>
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/activities">活动列表</el-menu-item>
          <el-menu-item index="/my-registrations">我的报名</el-menu-item>
        </el-menu>
      </div>
      <div class="header-right">
        <router-link v-if="userStore.isAdmin" to="/admin/dashboard">
          <el-button type="warning" size="small">管理后台</el-button>
        </router-link>
        <el-dropdown @command="onCommand">
          <span class="user-info">
            <el-avatar :size="32" :style="{ backgroundColor: '#409eff' }">{{ userStore.user?.nickname?.charAt(0) || 'U' }}</el-avatar>
            <span class="nickname">{{ userStore.user?.nickname || userStore.user?.username }}</span>
            <el-icon><ArrowDown /></el-icon>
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
</template>
<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeMenu = computed(() => route.path)

function onCommand(cmd) {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>
<style scoped>
.layout { height: 100vh; }
.header {
  display: flex; align-items: center; justify-content: space-between;
  background: #fff; border-bottom: 1px solid #ebeef5; padding: 0 24px;
}
.header-left { display: flex; align-items: center; gap: 24px; }
.brand { font-size: 18px; font-weight: bold; color: #303133; text-decoration: none; }
.nav { border-bottom: none !important; }
.header-right { display: flex; align-items: center; gap: 16px; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.nickname { color: #606266; }
.main { background: #f5f7fa; padding: 24px; }
</style>
