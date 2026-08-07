<template>
  <div class="admin-activities">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <span class="title">活动管理</span>
          <el-button type="primary" @click="onAdd" :icon="Plus">新建活动</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="query" class="filter">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="搜索活动名称" clearable style="width:200px" @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:140px" @change="loadData">
            <el-option label="未开始" value="upcoming" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="ended" />
            <el-option label="名额已满" value="full" />
            <el-option label="已下架" value="offline" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="onReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="活动名称" min-width="200" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">{{ row.category || '-' }}</template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="140" />
        <el-table-column prop="startTime" label="活动时间" width="160">
          <template #default="{ row }">{{ formatDate(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="报名时间" width="230">
          <template #default="{ row }">
            <div v-if="row.registrationStartTime || row.registrationEndTime">
              <div class="sm">{{ formatDate(row.registrationStartTime) }} ~</div>
              <div class="sm">{{ formatDate(row.registrationEndTime) }}</div>
            </div>
            <span v-else class="gray">未设置</span>
          </template>
        </el-table-column>
        <el-table-column prop="needReview" label="审核" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.needReview == 1" type="warning" size="small">需审核</el-tag>
            <el-tag v-else type="info" size="small">免审</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="currentParticipants" label="报名" width="90">
          <template #default="{ row }">{{ row.currentParticipants || 0 }}/{{ row.maxParticipants || '∞' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="onEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" v-if="row.status === 'upcoming' || row.status === 'ongoing' || row.status === 'full'" @click="onOffline(row)">下架</el-button>
            <el-button size="small" type="success" v-if="row.status === 'offline'" @click="onPublish(row)">发布</el-button>
            <el-button size="small" type="primary" @click="onQr(row)">签到码</el-button>
            <el-button size="small" :icon="Download" @click="onExport(row)">导出</el-button>
            <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pager" v-model:current-page="query.page" v-model:page-size="query.size"
        :page-sizes="[10, 20, 50]" :total="total" layout="total, sizes, prev, pager, next"
        @size-change="loadData" @current-change="loadData" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑活动' : '新建活动'" width="720px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="活动名称" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" style="width:100%">
            <el-option label="学术讲座" value="学术讲座" />
            <el-option label="文艺活动" value="文艺活动" />
            <el-option label="体育竞赛" value="体育竞赛" />
            <el-option label="志愿服务" value="志愿服务" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动地点" prop="location"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="位置签到">
          <el-switch v-model="form.enableLocationCheckin" :active-value="1" :inactive-value="0" active-text="开启" inactive-text="关闭" />
        </el-form-item>
        <template v-if="form.enableLocationCheckin == 1">
          <el-form-item label="签到点纬度">
            <el-input v-model.number="form.checkinLat" placeholder="例如：39.9087" />
          </el-form-item>
          <el-form-item label="签到点经度">
            <el-input v-model.number="form.checkinLng" placeholder="例如：116.3975" />
          </el-form-item>
          <el-form-item label="有效范围(米)">
            <el-input-number v-model="form.checkinRadius" :min="10" :max="5000" />
          </el-form-item>
          <el-form-item label="获取当前位置">
            <el-button size="small" @click="autoDetect" :loading="detecting">📍 用我当前位置</el-button>
            <span class="tip" v-if="form.checkinLat"> ({{ form.checkinLat }}, {{ form.checkinLng }})</span>
          </el-form-item>
        </template>
        <el-form-item label="名额上限"><el-input-number v-model="form.maxParticipants" :min="1" :max="9999" /></el-form-item>
        <el-form-item label="是否需要审核">
          <el-switch v-model="form.needReview" :active-value="1" :inactive-value="0" active-text="需审核" inactive-text="免审核" />
        </el-form-item>
        <el-form-item label="活动开始" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="活动结束" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="报名开始">
          <el-date-picker v-model="form.registrationStartTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" placeholder="留空则不限" />
        </el-form-item>
        <el-form-item label="报名截止">
          <el-date-picker v-model="form.registrationEndTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" placeholder="留空则不限" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="未开始" value="upcoming" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="ended" />
            <el-option label="已下架" value="offline" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动详情" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="onSubmit">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="qrDialogVisible" title="签到二维码" width="460px">
      <div class="qr-box">
        <div class="qr-token" v-if="currentQr">{{ currentQr.qrToken }}</div>
        <div v-else class="qr-empty">暂无签到码，请先生成</div>
        <el-button type="primary" :loading="qrLoading" @click="onGenerateQr(currentQr)">
          {{ currentQr?.qrToken ? '重新生成' : '生成签到码' }}
        </el-button>
        <div class="qr-tip">签到码用于活动现场扫码签到，每次生成会刷新</div>
      </div>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { getList, create, update, remove, offline, publish, generateQr } from '@/api/activity'
import { exportExcel } from '@/api/registration'

const list = ref([]); const total = ref(0); const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', status: '' })
const dialogVisible = ref(false); const isEdit = ref(false); const submitting = ref(false)
const formRef = ref()
const form = reactive({
  id: null, title: '', category: '学术讲座', location: '',
  maxParticipants: 50, needReview: 0,
  startTime: '', endTime: '',
  registrationStartTime: '', registrationEndTime: '',
  status: 'upcoming', description: '',
  enableLocationCheckin: 0, checkinLat: null, checkinLng: null, checkinRadius: 200
})
const rules = {
  title: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  location: [{ required: true, message: '请输入地点', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const qrDialogVisible = ref(false); const currentQr = ref(null); const qrLoading = ref(false)
const detecting = ref(false)

function formatDate(d) { return d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-' }
function statusText(s) {
  return { upcoming: '未开始', ongoing: '进行中', ended: '已结束', full: '名额已满', offline: '已下架', cancelled: '已取消' }[s] || s
}
function statusTag(s) {
  return { upcoming: 'info', ongoing: 'success', ended: 'warning', full: 'danger', offline: 'info', cancelled: 'info' }[s] || ''
}

async function loadData() {
  loading.value = true
  try {
    const res = await getList(query)
    list.value = res.records || res.list || []
    total.value = res.total || 0
  } finally { loading.value = false }
}
function onReset() { query.keyword = ''; query.status = ''; query.page = 1; loadData() }

function autoDetect() {
  if (!navigator.geolocation) { ElMessage.error('当前浏览器不支持定位'); return }
  detecting.value = true
  navigator.geolocation.getCurrentPosition(
    pos => {
      form.checkinLat = pos.coords.latitude
      form.checkinLng = pos.coords.longitude
      detecting.value = false
      ElMessage.success('已获取当前位置')
    },
    err => { detecting.value = false; ElMessage.error('定位失败：' + err.message) },
    { enableHighAccuracy: true, timeout: 8000 }
  )
}

function onAdd() {
  isEdit.value = false
  Object.assign(form, {
    id: null, title: '', category: '学术讲座', location: '',
    maxParticipants: 50, needReview: 0,
    startTime: '', endTime: '',
    registrationStartTime: '', registrationEndTime: '',
    status: 'upcoming', description: '',
    enableLocationCheckin: 0, checkinLat: null, checkinLng: null, checkinRadius: 200
  })
  dialogVisible.value = true
}
function onEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  form.enableLocationCheckin = (row.checkinLat != null && row.checkinLng != null) ? 1 : 0
  dialogVisible.value = true
}
async function onSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const payload = { ...form }
    if (payload.enableLocationCheckin != 1) {
      payload.checkinLat = null
      payload.checkinLng = null
    }
    delete payload.enableLocationCheckin
    if (isEdit.value) { await update(payload.id, payload) } else { await create(payload) }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    loadData()
  } finally { submitting.value = false }
}
async function onDelete(row) {
  try { await ElMessageBox.confirm(`确认删除活动 "${row.title}"？`, '提示', { type: 'warning' }) } catch { return }
  await remove(row.id)
  ElMessage.success('删除成功')
  loadData()
}
async function onOffline(row) {
  try { await ElMessageBox.confirm(`确认下架活动 "${row.title}"？`, '提示', { type: 'warning' }) } catch { return }
  await offline(row.id)
  ElMessage.success('已下架')
  loadData()
}
async function onPublish(row) {
  try { await ElMessageBox.confirm(`确认重新发布活动 "${row.title}"？`, '提示', { type: 'warning' }) } catch { return }
  await publish(row.id)
  ElMessage.success('已发布')
  loadData()
}
async function onQr(row) {
  currentQr.value = row
  qrDialogVisible.value = true
}
async function onGenerateQr(row) {
  qrLoading.value = true
  try {
    const res = await generateQr(row.id)
    currentQr.value = res
    const idx = list.value.findIndex(a => a.id === row.id)
    if (idx >= 0) list.value[idx].qrToken = res.qrToken
    ElMessage.success('签到码已生成')
  } finally { qrLoading.value = false }
}
async function onExport(row) {
  try {
    const { blob, filename } = await exportExcel(row.id)
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url; a.download = filename
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

onMounted(loadData)
</script>
<style scoped>
.header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 16px; font-weight: 600; }
.filter { margin-bottom: 0; }
.pager { margin-top: 16px; justify-content: flex-end; display: flex; }
.sm { font-size: 12px; color: #606266; line-height: 1.5; }
.gray { color: #c0c4cc; }
.qr-box { text-align: center; padding: 20px; }
.qr-token { font-family: monospace; font-size: 18px; font-weight: bold; color: #409eff; padding: 20px; background: #f0f7ff; border-radius: 8px; letter-spacing: 4px; word-break: break-all; }
.qr-empty { color: #909399; padding: 20px; }
.qr-tip { font-size: 12px; color: #909399; margin-top: 12px; }
.tip { font-size: 12px; color: #67c23a; margin-left: 8px; }
</style>
