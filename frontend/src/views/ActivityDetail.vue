<template>
      <div class="detail" v-loading="loading">
      <el-card v-if="detail" shadow="never">
        <div class="head">
          <h2>{{ detail.title }}</h2>
          <div class="head-right">
            <el-tag v-if="detail.needReview == 1" type="warning" size="large">需审核</el-tag>
            <el-tag :type="statusTag(detail.status)" size="large">{{ statusText(detail.status) }}</el-tag>
          </div>
        </div>
        <el-divider style="margin: 12px 0" />
        <el-descriptions :column="2" border>
          <el-descriptions-item label="活动分类">{{ detail.category || '未分类' }}</el-descriptions-item>
          <el-descriptions-item label="活动地点">{{ detail.location }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDate(detail.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatDate(detail.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="报名开始">
            {{ formatDate(detail.registrationStartTime) || '不限' }}
          </el-descriptions-item>
          <el-descriptions-item label="报名截止">
            {{ formatDate(detail.registrationEndTime) || '不限' }}
          </el-descriptions-item>
          <el-descriptions-item label="报名人数">
            {{ detail.currentParticipants || 0 }} / {{ detail.maxParticipants || '不限' }}
          </el-descriptions-item>
          <el-descriptions-item label="是否审核">
            {{ detail.needReview == 1 ? '需管理员审核' : '报名即通过' }}
          </el-descriptions-item>
          <el-descriptions-item label="签到方式">
            <template v-if="detail.checkinLat && detail.checkinLng">
              <el-tag type="success" size="small">📍 位置签到</el-tag>
              <span class="meta">有效范围 {{ detail.checkinRadius || 200 }} 米</span>
            </template>
            <el-tag v-else type="info" size="small">自由签到</el-tag>
          </el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <h4>活动详情</h4>
        <div class="content">{{ detail.description || '暂无描述' }}</div>

        <div class="actions">
          <el-button v-if="!myReg && canRegister" type="primary" size="large" @click="onRegister" :loading="submitting">立即报名</el-button>
          <el-tag v-else-if="myReg && myReg.status === 'approved'" type="success" size="large">✅ 已报名 · 待签到</el-tag>
          <el-button v-if="myReg && myReg.status === 'approved'" type="success" size="large" @click="onCheckin" :loading="submitting">签到</el-button>
          <el-tag v-else-if="myReg && myReg.status === 'pending'" type="warning" size="large">⏳ 报名审核中</el-tag>
          <el-tag v-else-if="myReg && myReg.status === 'rejected'" type="danger" size="large">
            ❌ 报名已驳回
            <span v-if="myReg.rejectReason" class="reject-reason">（{{ myReg.rejectReason }}）</span>
          </el-tag>
          <el-tag v-else-if="myReg && myReg.status === 'checked_in'" type="success" size="large">🎉 已签到</el-tag>
          <el-tag v-else-if="myReg && myReg.status === 'cancelled'" type="info" size="large">已取消</el-tag>
          <el-tag v-else-if="detail.status === 'ended'" type="info" size="large">活动已结束</el-tag>
          <el-tag v-else-if="detail.status === 'offline'" type="info" size="large">活动已下架</el-tag>
          <el-tag v-else-if="detail.status === 'full'" type="danger" size="large">报名已满</el-tag>
          <el-button @click="goBack">返回列表</el-button>
        </div>
      </el-card>
    </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getDetail, register as actRegister } from '@/api/activity'
import { getMy, checkin, cancel } from '@/api/registration'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const detail = ref(null)
const myReg = ref(null)

const canRegister = computed(() => {
  if (!detail.value) return false
  if (['ended', 'offline', 'full', 'cancelled'].includes(detail.value.status)) return false
  if (detail.value.maxParticipants && detail.value.currentParticipants >= detail.value.maxParticipants) return false
  const now = dayjs()
  if (detail.value.registrationEndTime && now.isAfter(dayjs(detail.value.registrationEndTime))) return false
  if (detail.value.registrationStartTime && now.isBefore(dayjs(detail.value.registrationStartTime))) return false
  return true
})

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '' }
function statusText(s) { return { upcoming: '未开始', ongoing: '进行中', ended: '已结束', full: '名额已满', offline: '已下架' }[s] || s }
function statusTag(s) { return { upcoming: 'info', ongoing: 'success', ended: 'warning', full: 'danger', offline: 'info' }[s] || '' }
function goBack() { router.push('/activities') }

async function loadData() {
  loading.value = true
  try {
    detail.value = await getDetail(route.params.id)
    const regList = await getMy({ page: 1, size: 100 })
    const records = regList.records || regList.list || []
    myReg.value = records.find(r => r.activityId == route.params.id) || null
  } finally { loading.value = false }
}

async function onRegister() {
  try {
    await ElMessageBox.confirm('确认报名此活动？', '提示', { type: 'warning' })
  } catch { return }
  submitting.value = true
  try {
    await actRegister(route.params.id)
    ElMessage.success('报名成功！')
    loadData()
  } finally { submitting.value = false }
}

async function onCheckin() {
  submitting.value = true
  let lat, lng
  const needLocation = detail.value?.checkinLat && detail.value?.checkinLng
  if (needLocation) {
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
      submitting.value = false
      ElMessage.error('定位失败：' + (e.message || '请开启浏览器定位权限'))
      return
    }
  }
  try {
    await checkin(myReg.value.id, lat, lng)
    ElMessage.success('签到成功！')
    loadData()
  } finally { submitting.value = false }
}

onMounted(loadData)
</script>
<style scoped>
.detail { max-width: 900px; margin: 0 auto; }
.head { display: flex; justify-content: space-between; align-items: center; }
.head h2 { margin: 0; color: #303133; }
.head-right { display: flex; gap: 8px; }
.content { line-height: 1.8; color: #606266; }
.actions { display: flex; gap: 12px; margin-top: 24px; padding-top: 24px; border-top: 1px solid #ebeef5; flex-wrap: wrap; align-items: center; }
.reject-reason { font-size: 12px; }
.meta { margin-left: 8px; font-size: 12px; color: #606266; }
</style>
