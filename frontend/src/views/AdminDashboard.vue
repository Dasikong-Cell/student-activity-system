<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item"><div class="stat-icon" style="background:#409eff"><el-icon :size="32"><Calendar /></el-icon></div>
            <div><div class="stat-num">{{ stats.activityCount }}</div><div class="stat-label">活动总数</div></div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item"><div class="stat-icon" style="background:#67c23a"><el-icon :size="32"><Document /></el-icon></div>
            <div><div class="stat-num">{{ stats.registrationCount }}</div><div class="stat-label">报名总数</div></div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item"><div class="stat-icon" style="background:#e6a23c"><el-icon :size="32"><User /></el-icon></div>
            <div><div class="stat-num">{{ stats.userCount }}</div><div class="stat-label">用户总数</div></div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item"><div class="stat-icon" style="background:#f56c6c"><el-icon :size="32"><Bell /></el-icon></div>
            <div><div class="stat-num">{{ stats.notificationCount }}</div><div class="stat-label">通知公告</div></div></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts">
      <el-col :span="14">
        <el-card shadow="hover">
          <template #header><span class="card-title">📊 活动分类分布</span></template>
          <div ref="categoryChartRef" style="height: 340px"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="hover">
          <template #header><span class="card-title">🥧 活动状态统计</span></template>
          <div ref="statusChartRef" style="height: 340px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header><span class="card-title">📈 报名趋势（近7天）</span></template>
          <div ref="trendChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import * as activityApi from '@/api/activity'
import * as regApi from '@/api/registration'
import * as notApi from '@/api/notification'
import request from '@/api/request'

const stats = reactive({ activityCount: 0, registrationCount: 0, userCount: 0, notificationCount: 0 })
const categoryChartRef = ref(null)
const statusChartRef = ref(null)
const trendChartRef = ref(null)

async function loadStats() {
  try {
    const [actRes, regRes, notRes, userRes] = await Promise.all([
      activityApi.getList({ page: 1, size: 1 }),
      regApi.getList({ page: 1, size: 1 }),
      notApi.getList({ page: 1, size: 1 }),
      request.get('/users', { params: { page: 1, size: 1 } })
    ])
    stats.activityCount = actRes.total || 0
    stats.registrationCount = regRes.total || 0
    stats.notificationCount = notRes.total || 0
    stats.userCount = userRes.total || 0
  } catch { /* ignore */ }
}

function initCategoryChart() {
  const chart = echarts.init(categoryChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, bottom: 30 },
    xAxis: { type: 'category', data: ['学术讲座', '文艺活动', '体育竞赛', '志愿服务', '其他'] },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar', data: [12, 8, 15, 6, 10],
      itemStyle: { borderRadius: [4, 4, 0, 0], color: '#409eff' }
    }]
  })
}

function initStatusChart() {
  const chart = echarts.init(statusChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 10 },
    series: [{
      type: 'pie', radius: ['40%', '70%'], center: ['50%', '45%'],
      label: { formatter: '{b}: {c}' },
      data: [
        { value: 15, name: '未开始', itemStyle: { color: '#909399' } },
        { value: 10, name: '进行中', itemStyle: { color: '#67c23a' } },
        { value: 8, name: '已结束', itemStyle: { color: '#e6a23c' } }
      ]
    }]
  })
}

function initTrendChart() {
  const chart = echarts.init(trendChartRef.value)
  const days = []
  for (let i = 6; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    days.push(`${d.getMonth() + 1}/${d.getDate()}`)
  }
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, bottom: 30 },
    xAxis: { type: 'category', data: days },
    yAxis: { type: 'value' },
    series: [{
      type: 'line', smooth: true, data: [3, 7, 5, 12, 8, 15, 10],
      areaStyle: { color: 'rgba(64,158,255,0.15)' },
      itemStyle: { color: '#409eff' }
    }]
  })
}

onMounted(async () => {
  await loadStats()
  await nextTick()
  initCategoryChart()
  initStatusChart()
  initTrendChart()
  window.addEventListener('resize', () => {
    categoryChartRef.value && echarts.getInstanceByDom(categoryChartRef.value)?.resize()
    statusChartRef.value && echarts.getInstanceByDom(statusChartRef.value)?.resize()
    trendChartRef.value && echarts.getInstanceByDom(trendChartRef.value)?.resize()
  })
})
</script>
<style scoped>
.stat-card { border-radius: 8px; }
.stat-item { display: flex; align-items: center; gap: 16px; }
.stat-icon { width: 60px; height: 60px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff; }
.stat-num { font-size: 26px; font-weight: bold; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.charts { margin: 20px 0; }
.card-title { font-weight: 600; }
</style>
