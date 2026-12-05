<template>
  <div>
    <el-card class="filter-card" shadow="never">
      <el-row :gutter="12" align="middle">
        <el-col :span="6">
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width:100%">
            <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column label="岗位" min-width="180">
          <template #default="{ row }">{{ jobTitles[row.jobId] || `岗位 #${row.jobId}` }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="简历版本" prop="resumeVersionId" width="110" />
        <el-table-column label="投递时间" prop="createdAt" width="180" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="showHistory(row)">查看历程</el-button>
            <el-button v-if="row.status === 'PENDING'" link type="danger" size="small"
              @click="withdraw(row)">撤回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination class="pager" background layout="prev, pager, next"
        :total="total" :page-size="query.size" v-model:current-page="query.page"
        @current-change="loadData" />
    </el-card>

    <el-drawer v-model="historyVisible" title="投递历程" size="420px">
      <el-timeline>
        <el-timeline-item v-for="(h, i) in history" :key="i" :timestamp="h.createdAt" placement="top">
          {{ h.fromStatus || '—' }} → {{ h.toStatus }} {{ h.note ? `（${h.note}）` : '' }}
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="history.length === 0" description="暂无历程记录" />
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { applicationApi, jobApi } from '../api'

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const jobTitles = ref({})
const query = reactive({ status: '', page: 1, size: 10 })
const statusOptions = [
  { value: 'PENDING', label: '待查看' }, { value: 'VIEWED', label: '已查看' },
  { value: 'SCREENING', label: '筛选中' }, { value: 'INTERVIEW', label: '面试中' },
  { value: 'OFFERED', label: '已录用' }, { value: 'REJECTED', label: '未通过' },
  { value: 'WITHDRAWN', label: '已撤回' }
]
const statusMap = {
  PENDING: ['info', '待查看'], VIEWED: ['primary', '已查看'], SCREENING: ['warning', '筛选中'],
  INTERVIEW: ['warning', '面试中'], OFFERED: ['success', '已录用'],
  REJECTED: ['danger', '未通过'], WITHDRAWN: ['info', '已撤回']
}
const statusType = (s) => statusMap[s]?.[0] || 'info'
const statusLabel = (s) => statusMap[s]?.[1] || s

async function loadData() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status) params.status = query.status
    const data = await applicationApi.mine(params)
    rows.value = data.records || []
    total.value = data.total || 0
    await loadJobTitles()
  } finally {
    loading.value = false
  }
}

async function loadJobTitles() {
  const ids = [...new Set(rows.value.map(r => r.jobId))]
  await Promise.all(ids.map(async (id) => {
    if (jobTitles.value[id]) return
    try {
      const job = await jobApi.get(id)
      jobTitles.value[id] = job.title
    } catch (e) { /* 忽略单个岗位查询失败 */ }
  }))
}

async function withdraw(row) {
  await ElMessageBox.confirm('确定撤回这条投递吗？', '提示', { type: 'warning' })
  await applicationApi.withdraw(row.id)
  ElMessage.success('已撤回')
  loadData()
}

const historyVisible = ref(false)
const history = ref([])
async function showHistory(row) {
  history.value = await applicationApi.history(row.id)
  historyVisible.value = true
}

onMounted(loadData)
</script>

<style scoped>
.filter-card { margin-bottom: 16px; border: 1px solid #eef0f3; border-radius: 12px; }
.table-card { border: 1px solid #eef0f3; border-radius: 12px; }
.pager { margin-top: 16px; justify-content: center; }
</style>
