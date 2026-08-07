<template>
      <div class="my-reg">
      <el-card shadow="never">
        <template #header>
          <div class="header">
            <span class="title">我的报名记录</span>
            <el-select v-model="query.status" placeholder="全部状态" clearable style="width:160px" @change="loadData">
              <el-option label="待审核" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="已驳回" value="rejected" />
              <el-option label="已签到" value="checked_in" />
              <el-option label="已取消" value="cancelled" />
            </el-select>
          </div>
        </template>
        <el-table :data="list" stripe v-loading="loading">
          <el-table-column prop="activityTitle" label="活动名称" min-width="200" />
          <el-table-column prop="activityCategory" label="分类" width="100">
            <template #default="{ row }">{{ row.activityCategory || '-' }}</template>
          </el-table-column>
          <el-table-column prop="activityStartTime" label="活动时间" width="180">
            <template #default="{ row }">{{ formatDate(row.activityStartTime) }}</template>
          </el-table-column>
          <el-table-column prop="activityLocation" label="地点" width="140" />
          <el-table-column prop="status" label="报名状态" width="100">
            <template #default="{ row }">
              <el-tag :type="regStatusTag(row.status)">{{ regStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="报名时间" width="170">
            <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="goDetail(row.activityId)">查看活动</el-button>
              <el-button v-if="row.status === 'pending' || row.status === 'approved'" size="small" type="primary" @click="onCheckin(row)">签到</el-button>
              <el-button v-if="row.status === 'pending' || row.status === 'approved'" size="small" type="danger" @click="onCancel(row)">取消</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          class="pager"
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </el-card>
    </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getMy, cancel, checkin } from '@/api/registration'

const router = useRouter()
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, status: '' })

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-' }
function regStatusText(s) { return { pending: '待审核', approved: '已通过', rejected: '已驳回', cancelled: '已取消', checked_in: '已签到' }[s] || s }
function regStatusTag(s) { return { pending: 'warning', approved: 'success', rejected: 'danger', cancelled: 'info', checked_in: 'success' }[s] || '' }
function goDetail(id) { router.push(`/activities/${id}`) }

async function loadData() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.status) delete params.status
    const res = await getMy(params)
    list.value = res.records || res.list || []
    total.value = res.total || 0
  } finally { loading.value = false }
}

async function onCancel(row) {
  try { await ElMessageBox.confirm('确认取消此报名？', '提示', { type: 'warning' }) } catch { return }
  await cancel(row.id)
  ElMessage.success('已取消')
  loadData()
}

async function onCheckin(row) {
  let lat, lng
  try {
    const pos = await new Promise((resolve, reject) => {
      if (!navigator.geolocation) { reject(new Error('浏览器不支持定位')); return }
      navigator.geolocation.getCurrentPosition(resolve, reject, {
        enableHighAccuracy: true, timeout: 10000
      })
    })
    lat = pos.coords.latitude
    lng = pos.coords.longitude
  } catch (e) {
    // 定位失败也继续，由后端根据活动配置决定是否拒绝
  }
  await checkin(row.id, lat, lng)
  ElMessage.success('签到成功')
  loadData()
}

onMounted(loadData)
</script>
<style scoped>
.my-reg { max-width: 1200px; margin: 0 auto; }
.header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 16px; font-weight: 600; }
.pager { margin-top: 24px; justify-content: flex-end; display: flex; }
</style>
