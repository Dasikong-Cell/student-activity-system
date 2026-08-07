<template>
  <div class="admin-registrations">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <span class="title">报名管理</span>
          <el-select v-model="exportActivityId" placeholder="选活动导出Excel" clearable style="width:220px" @change="onExport" :loading="exporting">
            <el-option v-for="a in activities" :key="a.id" :label="a.title" :value="a.id" />
          </el-select>
        </div>
      </template>

      <el-form :inline="true" :model="query" class="filter">
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:140px" @change="loadData">
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
            <el-option label="已签到" value="checked_in" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动">
          <el-select v-model="query.activityId" placeholder="全部活动" clearable style="width:200px" @change="loadData">
            <el-option v-for="a in activities" :key="a.id" :label="a.title" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="onReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="activityTitle" label="活动名称" min-width="180" />
        <el-table-column prop="userStudentNo" label="学号" width="120">
          <template #default="{ row }">{{ row.userStudentNo || '-' }}</template>
        </el-table-column>
        <el-table-column prop="userNickname" label="姓名" width="100" />
        <el-table-column prop="userDepartment" label="院系/专业" width="160">
          <template #default="{ row }">
            <div class="sm">{{ row.userDepartment || '-' }}</div>
            <div class="sm">{{ row.userMajor || '' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="驳回原因" min-width="140">
          <template #default="{ row }">
            <span v-if="row.status === 'rejected' && row.rejectReason" class="reject-flag">{{ row.rejectReason }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="报名时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="checkinTime" label="签到时间" width="170">
          <template #default="{ row }">{{ formatDate(row.checkinTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" v-if="row.status === 'pending'" @click="onApprove(row)">通过</el-button>
            <el-button size="small" type="danger" v-if="row.status === 'pending'" @click="onReject(row)">驳回</el-button>
            <el-button size="small" type="primary" v-if="row.status === 'approved'" @click="onCheckin(row)">签到</el-button>
            <el-button size="small" type="warning" v-if="row.status === 'approved' || row.status === 'pending'" @click="onCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" v-model:current-page="query.page" v-model:page-size="query.size"
        :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next"
        @size-change="loadData" @current-change="loadData" />
    </el-card>

    <el-dialog v-model="rejectVisible" title="驳回报名" width="420px">
      <p class="confirm-text">确认驳回「{{ rejectTarget?.userNickname }}」对「{{ rejectTarget?.activityTitle }}」的报名？</p>
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入驳回原因（可选）" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="rejecting" @click="doReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import * as regApi from '@/api/registration'
import * as actApi from '@/api/activity'

const list = ref([]); const total = ref(0); const loading = ref(false)
const activities = ref([]); const exporting = ref(false); const exportActivityId = ref(null)
const query = reactive({ page: 1, size: 10, activityId: null, status: '' })

const rejectVisible = ref(false); const rejectTarget = ref(null); const rejectReason = ref(''); const rejecting = ref(false)

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-' }
function statusText(s) { return { pending: '待审核', approved: '已通过', rejected: '已驳回', cancelled: '已取消', checked_in: '已签到' }[s] || s }
function statusTag(s) { return { pending: 'warning', approved: 'success', rejected: 'danger', cancelled: 'info', checked_in: 'success' }[s] || '' }

async function loadActivities() {
  try {
    const res = await actApi.getList({ page: 1, size: 100 })
    activities.value = res.records || res.list || []
  } catch { /* ignore */ }
}

async function loadData() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.activityId) delete params.activityId
    list.value = await regApi.getList(params)
    total.value = list.value.total || 0
    list.value = list.value.records || list.value.list || []
  } finally { loading.value = false }
}
function onReset() { query.activityId = null; query.status = ''; query.page = 1; loadData() }

async function onApprove(row) {
  await regApi.approve(row.id)
  ElMessage.success('已通过')
  loadData()
}
function onReject(row) {
  rejectTarget.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}
async function doReject() {
  rejecting.value = true
  try {
    await regApi.reject(rejectTarget.value.id, rejectReason.value)
    ElMessage.success('已驳回')
    rejectVisible.value = false
    loadData()
  } finally { rejecting.value = false }
}
async function onCheckin(row) {
  await regApi.checkin(row.id, null, null)
  ElMessage.success('签到成功')
  loadData()
}
async function onCancel(row) {
  try { await ElMessageBox.confirm('确认取消此报名？', '提示', { type: 'warning' }) } catch { return }
  await regApi.update(row.id, { status: 'cancelled' })
  ElMessage.success('已取消')
  loadData()
}
async function onExport(activityId) {
  if (!activityId) return
  exporting.value = true
  try {
    const { blob, filename } = await regApi.exportExcel(activityId)
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url; a.download = filename
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败')
  } finally {
    exporting.value = false
    exportActivityId.value = null
  }
}

onMounted(async () => { await loadActivities(); loadData() })
</script>
<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 16px; font-weight: 600; }
.filter { margin-bottom: 0; }
.pager { margin-top: 16px; justify-content: flex-end; display: flex; }
.sm { font-size: 12px; color: #606266; line-height: 1.5; }
.reject-flag { color: #f56c6c; }
.confirm-text { margin-bottom: 12px; }
</style>
