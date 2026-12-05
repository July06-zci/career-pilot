<template>
  <div>
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="header-row">
          <span class="card-title">我的 AI 记录</span>
          <span class="card-sub">所有 AI 调用都有留痕，可追溯每次任务</span>
        </div>
      </template>
      <el-table :data="tasks" v-loading="loading" stripe>
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.taskType)" size="small">{{ typeLabel(row.taskType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="任务摘要" prop="inputRef" min-width="240" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SUCCESS' ? 'success' : row.status === 'FAILED' ? 'danger' : 'warning'" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="模型" prop="modelName" width="100" />
        <el-table-column label="耗时" width="100">
          <template #default="{ row }">{{ row.costMs != null ? row.costMs + 'ms' : '—' }}</template>
        </el-table-column>
        <el-table-column label="时间" prop="createdAt" width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button v-if="row.resultJson" link type="primary" size="small" @click="showResult(row)">查看结果</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && tasks.length === 0" description="还没有 AI 调用记录" />
    </el-card>

    <el-dialog v-model="resultVisible" title="AI 返回结果" width="640px">
      <pre class="result-json">{{ currentResult }}</pre>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { aiApi } from '../api'

const loading = ref(false)
const tasks = ref([])
const resultVisible = ref(false)
const currentResult = ref('')

const typeMap = {
  OPTIMIZE: ['primary', '简历优化'], MATCH: ['success', '岗位匹配'], INTERVIEW: ['warning', '模拟面试']
}
const typeTag = (t) => typeMap[t]?.[0] || 'info'
const typeLabel = (t) => typeMap[t]?.[1] || t
const statusLabel = (s) => ({ SUCCESS: '成功', FAILED: '失败', PENDING: '处理中' }[s] || s)

function showResult(row) {
  try {
    currentResult.value = JSON.stringify(JSON.parse(row.resultJson), null, 2)
  } catch (e) {
    currentResult.value = row.resultJson
  }
  resultVisible.value = true
}

onMounted(async () => {
  loading.value = true
  try {
    tasks.value = await aiApi.tasks()
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.table-card { border: 1px solid #eef0f3; border-radius: 12px; }
.card-title { font-weight: 600; font-size: 15px; }
.card-sub { color: #9ca3af; font-size: 13px; margin-left: 12px; font-weight: 400; }
.header-row { display: flex; align-items: center; }
.result-json {
  background: #f8fafc; padding: 16px; border-radius: 8px; font-size: 12px;
  white-space: pre-wrap; word-break: break-all; max-height: 60vh; overflow-y: auto;
}
</style>
