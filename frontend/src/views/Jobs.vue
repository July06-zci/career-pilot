<template>
  <div>
    <el-card class="filter-card" shadow="never">
      <el-row :gutter="12" align="middle">
        <el-col :span="9">
          <el-input v-model="query.keyword" placeholder="搜索岗位标题" clearable
            prefix-icon="Search" @keyup.enter="loadJobs" />
        </el-col>
        <el-col :span="7">
          <el-input v-model="query.city" placeholder="城市" clearable prefix-icon="Location" />
        </el-col>
        <el-col :span="8">
          <el-button type="primary" @click="loadJobs">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-col>
      </el-row>
    </el-card>

    <div class="job-list" v-loading="loading">
      <el-card v-for="job in jobs" :key="job.id" class="job-card" shadow="hover">
        <div class="job-top">
          <div class="job-title-row">
            <h3>{{ job.title }}</h3>
            <span class="salary">{{ salaryText(job) }}</span>
          </div>
          <div class="job-meta">
            <span><el-icon><Location /></el-icon> {{ job.city || '不限' }}</span>
            <span><el-icon><Timer /></el-icon> {{ job.experience || '不限经验' }}</span>
          </div>
        </div>
        <p class="job-desc">{{ job.description }}</p>
        <div class="job-bottom">
          <el-button type="primary" size="small" @click="openApply(job)">立即投递</el-button>
          <el-button size="small" @click="openMatch(job)">AI 匹配分析</el-button>
          <span class="job-id">岗位编号 {{ job.id }}</span>
        </div>
      </el-card>
      <el-empty v-if="!loading && jobs.length === 0" description="没有找到符合条件的岗位" />
    </div>

    <el-pagination class="pager" background layout="prev, pager, next"
      :total="total" :page-size="query.size" v-model:current-page="query.page"
      @current-change="loadJobs" />

    <!-- 投递弹窗 -->
    <el-dialog v-model="applyVisible" title="确认投递" width="480px">
      <div v-if="applyJob" class="apply-info">
        <p><strong>岗位：</strong>{{ applyJob.title }}</p>
        <p><strong>城市：</strong>{{ applyJob.city || '不限' }}</p>
        <p class="tip">将使用你的当前简历版本投递，如还没有简历请先到「我的简历」上传。</p>
      </div>
      <template #footer>
        <el-button @click="applyVisible = false">取消</el-button>
        <el-button type="primary" :loading="applyLoading" @click="confirmApply">确认投递</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { jobApi, applicationApi } from '../api'
import { Search, Location, Timer } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const jobs = ref([])
const total = ref(0)
const query = reactive({ keyword: '', city: '', page: 1, size: 8 })

const applyVisible = ref(false)
const applyJob = ref(null)
const applyLoading = ref(false)

function salaryText(job) {
  if (!job.salaryMin && !job.salaryMax) return '薪资面议'
  // 数据库存的是"元"（如 15000），除以 1000 转成 K；兼容已按 K 存的值（<1000）
  const toK = (v) => {
    if (!v) return ''
    const k = v >= 1000 ? Math.round(v / 1000 * 10) / 10 : v
    return `${k}K`
  }
  const min = toK(job.salaryMin)
  const max = toK(job.salaryMax)
  return min && max ? `${min}-${max}` : (min || max)
}

async function loadJobs() {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.keyword) params.keyword = query.keyword
    if (query.city) params.city = query.city
    const data = await jobApi.list(params)
    jobs.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.keyword = ''
  query.city = ''
  query.page = 1
  loadJobs()
}

function openApply(job) {
  applyJob.value = job
  applyVisible.value = true
}

async function confirmApply() {
  applyLoading.value = true
  try {
    await applicationApi.apply(applyJob.value.id)
    ElMessage.success('投递成功')
    applyVisible.value = false
  } finally {
    applyLoading.value = false
  }
}

function openMatch(job) {
  router.push({ path: '/ai-match', query: { jobId: job.id, title: job.title } })
}

onMounted(loadJobs)
</script>

<style scoped>
.filter-card { margin-bottom: 16px; border: 1px solid #eef0f3; border-radius: 12px; }
.job-list { display: flex; flex-direction: column; gap: 12px; }
.job-card { border: 1px solid #eef0f3; border-radius: 12px; }
.job-title-row { display: flex; align-items: baseline; justify-content: space-between; }
.job-title-row h3 { font-size: 17px; }
.salary { color: #e11d48; font-weight: 600; font-size: 16px; }
.job-meta { display: flex; gap: 18px; color: #9ca3af; font-size: 13px; margin-top: 8px; }
.job-meta span { display: inline-flex; align-items: center; gap: 4px; }
.job-desc {
  color: #6b7280; font-size: 13px; line-height: 1.7; margin: 14px 0;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.job-bottom { display: flex; align-items: center; gap: 10px; }
.job-id { margin-left: auto; color: #c0c4cc; font-size: 12px; }
.apply-info p { margin-bottom: 12px; }
.apply-info .tip { color: #e11d48; font-size: 13px; background: #fef2f2; padding: 10px; border-radius: 6px; }
.pager { margin-top: 20px; justify-content: center; }
</style>
