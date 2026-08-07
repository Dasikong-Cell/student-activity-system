<template>
      <div class="activity-list">
      <el-card shadow="never" class="filter-card">
        <el-form :inline="true" :model="query" class="filter-form">
          <el-form-item label="关键词">
            <el-input v-model="query.keyword" placeholder="搜索活动名称" clearable @keyup.enter="loadData" style="width: 220px" />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="query.category" placeholder="全部分类" clearable style="width: 160px">
              <el-option label="学术讲座" value="学术讲座" />
              <el-option label="文艺活动" value="文艺活动" />
              <el-option label="体育竞赛" value="体育竞赛" />
              <el-option label="志愿服务" value="志愿服务" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 160px">
              <el-option label="未开始" value="upcoming" />
              <el-option label="进行中" value="ongoing" />
              <el-option label="已结束" value="ended" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="loadData">搜索</el-button>
            <el-button :icon="Refresh" @click="onReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-row :gutter="16" class="grid">
        <el-col :span="8" v-for="act in list" :key="act.id">
          <el-card shadow="hover" class="act-card" @click="goDetail(act.id)">
            <div class="act-header">
              <el-tag :type="statusTag(act.status)" size="small">{{ statusText(act.status) }}</el-tag>
              <el-tag type="info" size="small">{{ act.category || '未分类' }}</el-tag>
            </div>
            <div class="act-title">{{ act.title }}</div>
            <div class="act-desc">{{ act.description }}</div>
            <el-divider style="margin: 8px 0" />
            <div class="act-footer">
              <div class="item"><el-icon><Clock /></el-icon> {{ formatDate(act.startTime) }}</div>
              <div class="item"><el-icon><Location /></el-icon> {{ act.location }}</div>
              <div class="item"><el-icon><User /></el-icon> {{ act.currentParticipants || 0 }}/{{ act.maxParticipants || '∞' }}</div>
            </div>
            <el-button type="primary" class="detail-btn" @click.stop="goDetail(act.id)">查看详情</el-button>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-if="!loading && list.length === 0" description="暂无活动" />

      <el-pagination
        class="pager"
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :page-sizes="[6, 12, 24]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Refresh } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { getList } from '@/api/activity'

const router = useRouter()
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 6, keyword: '', category: '', status: '' })

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '' }
function statusText(s) { return { upcoming: '未开始', ongoing: '进行中', ended: '已结束' }[s] || s }
function statusTag(s) { return { upcoming: 'info', ongoing: 'success', ended: 'warning' }[s] || '' }
function goDetail(id) { router.push(`/activities/${id}`) }

async function loadData() {
  loading.value = true
  try {
    const res = await getList(query)
    list.value = res.records || res.list || []
    total.value = res.total || 0
  } finally { loading.value = false }
}
function onReset() {
  query.keyword = ''; query.category = ''; query.status = ''; query.page = 1
  loadData()
}
onMounted(loadData)
</script>
<style scoped>
.activity-list { max-width: 1200px; margin: 0 auto; }
.filter-card { margin-bottom: 16px; }
.filter-form { margin-bottom: 0; }
.grid { min-height: 200px; }
.act-card { margin-bottom: 16px; cursor: pointer; transition: all .3s; }
.act-card:hover { transform: translateY(-3px); box-shadow: 0 6px 20px rgba(0,0,0,.1); }
.act-header { display: flex; gap: 8px; margin-bottom: 12px; }
.act-title { font-size: 16px; font-weight: 600; color: #303133; margin-bottom: 8px; }
.act-desc { font-size: 13px; color: #606266; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; line-height: 1.6; }
.act-footer { display: flex; flex-direction: column; gap: 6px; font-size: 13px; color: #909399; }
.act-footer .item { display: flex; align-items: center; gap: 4px; }
.detail-btn { width: 100%; margin-top: 12px; }
.pager { margin-top: 24px; justify-content: center; display: flex; }
</style>
