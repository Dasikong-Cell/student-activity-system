<template>
  <div class="admin-users">
    <el-card shadow="never">
      <template #header>
        <div class="header"><span class="title">用户管理</span></div>
      </template>

      <el-form :inline="true" :model="query" class="filter">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="搜索用户名/昵称" clearable style="width:200px" @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" placeholder="全部" clearable style="width:140px" @change="loadData">
            <el-option label="管理员" value="admin" />
            <el-option label="学生" value="student" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="onReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="nickname" label="昵称" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'warning' : 'info'">{{ row.role === 'admin' ? '管理员' : '学生' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="onToggleRole(row)">切换角色</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="onToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" v-model:current-page="query.page" v-model:page-size="query.size"
        :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next"
        @size-change="loadData" @current-change="loadData" />
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import request from '@/api/request'

const list = ref([]); const total = ref(0); const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', role: '' })

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-' }

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/users', { params: query })
    list.value = res.records || res.list || []
    total.value = res.total || 0
  } finally { loading.value = false }
}
function onReset() { query.keyword = ''; query.role = ''; query.page = 1; loadData() }

async function onToggleRole(row) {
  const newRole = row.role === 'admin' ? 'student' : 'admin'
  await request.put(`/users/${row.id}`, { role: newRole })
  ElMessage.success('角色已更新')
  loadData()
}
async function onToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  await request.put(`/users/${row.id}`, { status: newStatus })
  ElMessage.success('状态已更新')
  loadData()
}
async function onDelete(row) {
  try { await ElMessageBox.confirm(`确认删除用户 "${row.username}"？`, '提示', { type: 'warning' }) } catch { return }
  await request.delete(`/users/${row.id}`)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 16px; font-weight: 600; }
.filter { margin-bottom: 0; }
.pager { margin-top: 16px; justify-content: flex-end; display: flex; }
</style>
