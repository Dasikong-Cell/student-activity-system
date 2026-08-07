<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <div class="logo">📢 学生会活动报名系统</div>
      <el-form :model="form" :rules="rules" ref="formRef" @submit.prevent="onSubmit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名 / 学号" size="large" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password :prefix-icon="Lock" />
        </el-form-item>
        <el-button type="primary" size="large" class="btn" :loading="loading" @click="onSubmit">登 录</el-button>
        <div class="links">
          <span class="tip">提示：学生可用学号登录</span>
          <router-link to="/register">没有账号？去注册</router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名或学号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await login(form)
    userStore.setAuth(data.token, data.user)
    ElMessage.success('登录成功，欢迎回来！')
    if (data.user?.role === 'admin') {
      router.push('/admin/dashboard')
    } else {
      router.push('/home')
    }
  } finally { loading.value = false }
}
</script>
<style scoped>
.login-wrap { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.login-card { width: 420px; border-radius: 12px; }
.logo { font-size: 20px; font-weight: bold; text-align: center; margin-bottom: 24px; }
.btn { width: 100%; }
.links { text-align: center; margin-top: 12px; display: flex; flex-direction: column; gap: 4px; }
.tip { font-size: 12px; color: #909399; }
</style>
