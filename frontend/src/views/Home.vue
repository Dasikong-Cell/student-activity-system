<template>
  <div class="home">
    <el-row :gutter="20" class="stats">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background:#409eff"><el-icon :size="28"><Calendar /></el-icon></div>
            <div class="stat-info"><div class="stat-num">{{ stats.activityCount || 0 }}</div><div class="stat-label">活动总数</div></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background:#67c23a"><el-icon :size="28"><User /></el-icon></div>
            <div class="stat-info"><div class="stat-num">{{ stats.hotCount || 0 }}</div><div class="stat-label">进行中</div></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background:#e6a23c"><el-icon :size="28"><Star /></el-icon></div>
            <div class="stat-info"><div class="stat-num">{{ stats.upcomingCount || 0 }}</div><div class="stat-label">即将开始</div></div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-icon" style="background:#f56c6c"><el-icon :size="28"><Bell /></el-icon></div>
            <div class="stat-info"><div class="stat-num">{{ myRegCount }}</div><div class="stat-label">我的报名</div></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>🔥 最新活动</span>
              <router-link to="/activities">查看全部 →</router-link>
            </div>
          </template>
          <el-empty v-if="!loading && activities.length === 0" description="暂无活动" />
          <el-row v-else :gutter="16">
            <el-col :span="12" v-for="act in activities" :key="act.id" style="margin-bottom:16px">
              <el-card shadow="hover" class="activity-card" @click="goDetail(act.id)">
                <div class="act-title">{{ act.title }}</div>
                <div class="act-meta">
                  <el-tag :type="statusTag(act.status)" size="small">{{ statusText(act.status) }}</el-tag>
                  <el-tag v-if="act.needReview == 1" type="warning" size="small">需审核</el-tag>
                  <el-tag v-if="act.checkinLat != null" type="success" size="small">📍位置签到</el-tag>
                </div>
                <div class="act-info"><el-icon><Location /></el-icon> {{ act.location || '地点待定' }}</div>
                <div class="act-info"><el-icon><Clock /></el-icon> {{ formatDate(act.startTime) }}</div>
                <div class="act-bottom">
                  <span>👥 {{ act.currentParticipants || 0 }}{{ act.maxParticipants ? '/' + act.maxParticipants : '' }}</span>
                  <el-button type="primary" size="small">查看详情</el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" style="margin-bottom:20px">
          <template #header>
            <div class="card-header"><span>📢 通知公告</span></div>
          </template>
          <el-empty v-if="notifications.length === 0" description="暂无公告" />
          <div v-else class="notice-list">
            <div class="notice-item" v-for="n in notifications" :key="n.id">
              <div class="notice-title">{{ n.title }}</div>
              <div class="notice-content">{{ n.content }}</div>
              <div class="notice-time">{{ formatDate(n.createdAt) }}</div>
            </div>
          </div>
        </el-card>
        <el-card shadow="hover">
          <template #header><div class="card-header"><span>📅 我的待办</span></div></template>
          <el-empty v-if="myPending.length === 0" description="暂无待办报名" />
          <div v-else class="notice-list">
            <div class="notice-item" v-for="r in myPending" :key="r.id">
              <div class="notice-title">{{ r.activityTitle }}</div>
              <div class="notice-content">
                状态：
                <el-tag :type="regTag(r.status)" size="small">{{ regText(r.status) }}</el-tag>
              </div>
              <div class="notice-time">报名时间 {{ formatDate(r.createdAt) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import * as activityApi from '@/api/activity'
import * as notificationApi from '@/api/notification'
import * as regApi from '@/api/registration'

const router = useRouter()
const loading = ref(false)
const activities = ref([])
const notifications = ref([])
const myPending = ref([])
const myRegCount = ref(0)
const stats = reactive({ activityCount: 0, hotCount: 0, upcomingCount: 0 })

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '' }
function statusText(s) { return { upcoming: '未开始', ongoing: '进行中', ended: '已结束', full: '名额已满', offline: '已下架' }[s] || s }
function statusTag(s) { return { upcoming: 'info', ongoing: 'success', ended: 'warning', full: 'danger', offline: 'info' }[s] || '' }
function regText(s) { return { pending: '待审核', approved: '已通过', rejected: '已驳回', checked_in: '已签到', cancelled: '已取消' }[s] || s }
function regTag(s) { return { pending: 'warning', approved: 'success', rejected: 'danger', checked_in: 'primary', cancelled: 'info' }[s] || '' }
function goDetail(id) { router.push(`/activities/${id}`) }

onMounted(async () => {
  loading.value = true
  try {
    const [actRes, notRes, myRes] = await Promise.all([
      activityApi.getList({ page: 1, size: 6 }),
      notificationApi.getList({ page: 1, size: 5 }).catch(() => ({ list: [] })),
      regApi.getMy({ page: 1, size: 20 }).catch(() => ({ records: [] }))
    ])
    activities.value = actRes.records || []
    notifications.value = notRes.records || notRes.list || []
    myPending.value = (myRes.records || []).filter(r => r.status !== 'cancelled')
    myRegCount.value = myPending.value.length
    stats.activityCount = actRes.total || activities.value.length
    stats.hotCount = activities.value.filter(a => a.status === 'ongoing').length
    stats.upcomingCount = activities.value.filter(a => a.status === 'upcoming').length
  } catch (e) { console.error(e) }
  loading.value = false
})
</script>
<style scoped>
.home { max-width: 1200px; margin: 0 auto; }
.stats { margin-bottom: 20px; }
.stat-card { border-radius: 8px; }
.stat-item { display: flex; align-items: center; gap: 16px; }
.stat-icon { width: 56px; height: 56px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff; }
.stat-num { font-size: 24px; font-weight: bold; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 2px; }
.card-header { display: flex; justify-content: space-between; align-items: center; font-size: 16px; font-weight: 600; }
.card-header a { font-size: 13px; color: #409eff; text-decoration: none; }
.activity-card { cursor: pointer; transition: all .3s; }
.activity-card:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0,0,0,.1); }
.act-title { font-weight: 600; font-size: 16px; margin-bottom: 8px; color: #303133; }
.act-meta { display: flex; align-items: center; gap: 6px; margin-bottom: 8px; flex-wrap: wrap; }
.act-info { font-size: 13px; color: #606266; margin-bottom: 6px; display: flex; align-items: center; gap: 4px; }
.act-bottom { display: flex; justify-content: space-between; align-items: center; color: #909399; font-size: 13px; }
.notice-list .notice-item { padding: 12px 0; border-bottom: 1px dashed #ebeef5; }
.notice-list .notice-item:last-child { border-bottom: none; }
.notice-title { font-weight: 600; color: #303133; margin-bottom: 4px; }
.notice-content { font-size: 13px; color: #606266; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.notice-time { font-size: 12px; color: #909399; margin-top: 6px; }
</style>
