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
        <el-table-column label="岗位" min-width="160">
          <template #default="{ row }">{{ jobTitles[row.jobId] || `岗位 #${row.jobId}` }}</template>
        </el-table-column>
        <el-table-column label="候选人ID" prop="candidateId" width="120" />
        <el-table-column label="简历版本" prop="resumeVersionId" width="110" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="投递时间" prop="createdAt" width="180" />
        <el-table-column label="更新状态" width="260">
          <template #default="{ row }">
            <el-select :model-value="row.status" placeholder="变更状态" size="small" style="width:150px"
              @change="v => updateStatus(row, v)">
              <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="AI 筛选" width="110">
          <template #default="{ row }">
            <el-button link type="primary" size="small" :loading="screeningId === row.id"
              @click="screen(row)">AI 评估</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && rows.length === 0" description="还没有收到投递" />
      <el-pagination class="pager" background layout="prev, pager, next"
        :total="total" :page-size="query.size" v-model:current-page="query.page"
        @current-change="loadData" />
    </el-card>
    <el-dialog v-model="screenVisible" title="AI 候选人评估" width="640px">
      <div class="screen-note">
        <el-icon><InfoFilled /></el-icon>
        评分基于候选人投递时冻结的能力快照，与求职者端看到的匹配评估使用同一套维度与证据。
      </div>
      <div v-if="screenParsed.score != null" class="screen-score">
        综合匹配分：<strong>{{ screenParsed.score }}</strong>
      </div>
      <div v-for="(d, i) in (screenParsed.dimensions || [])" :key="i" class="screen-dim">
        <div class="screen-dim-head">
          <span>{{ d.name }}</span>
          <el-progress :percentage="Number(d.score) || 0" :stroke-width="8" style="flex:1" />
        </div>
        <div class="screen-evidence">依据：{{ d.evidence }}</div>
      </div>
      <el-alert v-for="(g, i) in (screenParsed.gaps || [])" :key="'g'+i" :title="g"
        type="warning" :closable="false" show-icon class="screen-alert" />
      <el-alert v-for="(s, i) in (screenParsed.suggestions || [])" :key="'s'+i" :title="s"
        type="success" :closable="false" show-icon class="screen-alert" />
      <pre v-if="screenResult" class="screen-raw">{{ screenResult }}</pre>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { InfoFilled } from '@element-plus/icons-vue'
import { applicationApi, jobApi, screeningApi } from '../api'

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
const screeningId = ref(null)
const screenVisible = ref(false)
const screenResult = ref('')
const screenParsed = computed(() => {
  if (!screenResult.value) return {}
  try {
    const text = screenResult.value.replace(/```json/g, '').replace(/```/g, '').trim()
    return JSON.parse(text)
  } catch (e) {
    return {}
  }
})

async function screen(row) {
  screeningId.value = row.id
  try {
    const data = await screeningApi.screen(row.id)
    screenResult.value = data
    screenVisible.value = true
  } finally {
    screeningId.value = null
  }
}


async function loadData() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.status) params.status = query.status
    const data = await applicationApi.received(params)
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
    } catch (e) { /* 忽略 */ }
  }))
}

async function updateStatus(row, status) {
  await applicationApi.updateStatus(row.id, status)
  ElMessage.success('状态已更新')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.filter-card { margin-bottom: 16px; border: 1px solid #eef0f3; border-radius: 12px; }
.table-card { border: 1px solid #eef0f3; border-radius: 12px; }
.pager { margin-top: 16px; justify-content: center; }
.screen-note { display: flex; align-items: center; gap: 8px; color: #6b7280; font-size: 13px; background: #f8fafc; padding: 10px 14px; border-radius: 8px; margin-bottom: 16px; }
.screen-score { font-size: 15px; margin-bottom: 16px; }
.screen-score strong { color: #2563eb; font-size: 22px; }
.screen-dim { margin-bottom: 14px; }
.screen-dim-head { display: flex; align-items: center; gap: 14px; font-size: 13px; }
.screen-evidence { color: #9ca3af; font-size: 12px; margin: 5px 0 0 0; }
.screen-alert { margin-bottom: 8px; }
.screen-raw { background: #f8fafc; padding: 12px; border-radius: 8px; font-size: 11px; white-space: pre-wrap; word-break: break-all; color: #6b7280; margin-top: 12px; }

</style>
