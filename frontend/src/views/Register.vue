<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <div class="logo">📢 学生会活动报名系统</div>
      <h3 class="title">用户注册</h3>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="form.studentNo" placeholder="请输入学号（登录账号之一）" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码（至少6位）" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="院系" prop="department">
          <el-select v-model="form.department" placeholder="请选择院系" style="width:100%" clearable>
            <el-option label="计算机学院" value="计算机学院" />
            <el-option label="数学学院" value="数学学院" />
            <el-option label="物理学院" value="物理学院" />
            <el-option label="外语学院" value="外语学院" />
            <el-option label="经济管理学院" value="经济管理学院" />
            <el-option label="机械工程学院" value="机械工程学院" />
            <el-option label="电子信息学院" value="电子信息学院" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="form.major" placeholder="请输入专业" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-button type="primary" size="large" class="btn" :loading="loading" @click="onSubmit">注 册</el-button>
        <div class="links">
          <router-link to="/login">已有账号？去登录</router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', studentNo: '', password: '', confirmPassword: '', nickname: '', department: '', major: '', email: '' })
const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) return callback(new Error('两次密码不一致'))
  callback()
}
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, { validator: validateConfirm, trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}
async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await register({
      username: form.username,
      studentNo: form.studentNo,
      password: form.password,
      nickname: form.nickname,
      department: form.department,
      major: form.major,
      email: form.email
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally { loading.value = false }
}
</script>
<style scoped>
.login-wrap { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.login-card { width: 480px; border-radius: 12px; }
.logo { font-size: 20px; font-weight: bold; text-align: center; margin-bottom: 8px; }
.title { text-align: center; margin-bottom: 20px; color: #606266; }
.btn { width: 100%; margin-top: 8px; }
.links { text-align: center; margin-top: 12px; }
</style>
