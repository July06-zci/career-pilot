<template>
  <div>
    <div class="hero">
      <div>
        <h2>你好，{{ store.username }} </h2>
        <p>{{ store.isRecruiter ? '开启今天的招聘工作，高效发现合适的人才。' : '今天也离理想的工作更近一步。' }}</p>
      </div>
      <el-button type="primary" :icon="store.isRecruiter ? 'Plus' : 'Search'" @click="goPrimary">
        {{ store.isRecruiter ? '发布岗位' : '浏览岗位' }}
      </el-button>
    </div>

    <el-row :gutter="16" class="stats">
      <template v-if="store.isCandidate">
        <el-col :span="6" v-for="item in candidateStats" :key="item.title">
          <el-card class="stat-card" shadow="never">
            <div class="stat-icon" :style="{ background: item.bg, color: item.color }">
              <el-icon :size="22"><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-title">{{ item.title }}</div>
          </el-card>
        </el-col>
      </template>
      <template v-else>
        <el-col :span="8" v-for="item in recruiterStats" :key="item.title">
          <el-card class="stat-card" shadow="never">
            <div class="stat-icon" :style="{ background: item.bg, color: item.color }">
              <el-icon :size="22"><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-title">{{ item.title }}</div>
          </el-card>
        </el-col>
      </template>
    </el-row>

    <el-card class="feature-card" shadow="never">
      <template #header><span class="card-title">为什么选择职引</span></template>
      <el-row :gutter="24">
        <el-col :span="8" v-for="f in features" :key="f.title">
          <div class="feature">
            <div class="feature-icon"><el-icon :size="20"><component :is="f.icon" /></el-icon></div>
            <h4>{{ f.title }}</h4>
            <p>{{ f.desc }}</p>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { applicationApi, jobApi, aiApi, resumeApi, interviewApi } from '../api'
import { Files, Document, MagicStick, Mic, Briefcase, UserFilled, Clock, Aim } from '@element-plus/icons-vue'

const store = useUserStore()
const router = useRouter()
const candidateStats = ref([
  { title: '我的投递', value: '—', icon: Files, bg: '#dbeafe', color: '#2563eb' },
  { title: '可用简历版本', value: '—', icon: Document, bg: '#dcfce7', color: '#16a34a' },
  { title: 'AI 调用次数', value: '—', icon: MagicStick, bg: '#fef3c7', color: '#d97706' },
  { title: '模拟面试', value: '—', icon: Mic, bg: '#ede9fe', color: '#7c3aed' }
])
const recruiterStats = ref([
  { title: '在招岗位', value: '—', icon: Briefcase, bg: '#dbeafe', color: '#2563eb' },
  { title: '收到的投递', value: '—', icon: UserFilled, bg: '#dcfce7', color: '#16a34a' },
  { title: '待处理投递', value: '—', icon: Clock, bg: '#fef3c7', color: '#d97706' }
])

const features = [
  { title: '可解释的匹配', icon: Aim, desc: '不只看匹配分数，更给出每一分的依据和差距分析。' },
  { title: 'AI 简历优化', icon: MagicStick, desc: '基于真实经历润色表达，每条建议都说明理由。' },
  { title: '模拟面试', icon: Mic, desc: '针对岗位出题并实时点评，帮你发现准备盲区。' }
]

function goPrimary() {
  router.push(store.isRecruiter ? '/hr/jobs' : '/jobs')
}

onMounted(async () => {
  try {
    if (store.isCandidate) {
      const [apps, versions, tasks, interviews] = await Promise.all([
        applicationApi.mine({ page: 1, size: 1 }),
        resumeApi.versions().catch(() => ({ total: 0 })),
        aiApi.tasks().catch(() => []),
        interviewApi.mine().catch(() => [])
      ])
      candidateStats.value[0].value = apps.total ?? 0
      candidateStats.value[1].value = versions.total ?? 0
      candidateStats.value[2].value = tasks.length ?? 0
      candidateStats.value[3].value = interviews.length ?? 0
    } else {
      const [jobs, apps] = await Promise.all([
        jobApi.list({ page: 1, size: 1 }),
        applicationApi.received({ page: 1, size: 1 })
      ])
      recruiterStats.value[0].value = jobs.total ?? 0
      recruiterStats.value[1].value = apps.total ?? 0
      recruiterStats.value[2].value = '—'
    }
  } catch (e) {
    // 概览数据失败不影响页面展示
  }
})
</script>

<style scoped>
.hero {
  background: #fff; border-radius: 12px; padding: 28px 32px; margin-bottom: 20px;
  display: flex; align-items: center; justify-content: space-between;
  border: 1px solid #eef0f3;
}
.hero h2 { font-size: 22px; margin-bottom: 6px; }
.hero p { color: #9ca3af; font-size: 14px; }
.stats { margin-bottom: 20px; }
.stat-card { border: 1px solid #eef0f3; border-radius: 12px; }
.stat-icon { width: 44px; height: 44px; border-radius: 10px; display: grid; place-items: center; margin-bottom: 14px; }
.stat-value { font-size: 28px; font-weight: 600; color: #1f2937; line-height: 1.2; }
.stat-title { color: #9ca3af; font-size: 13px; margin-top: 6px; }
.feature-card { border: 1px solid #eef0f3; border-radius: 12px; }
.card-title { font-weight: 600; }
.feature { text-align: center; padding: 12px 8px; }
.feature-icon {
  width: 44px; height: 44px; border-radius: 50%; background: #eff6ff; color: #2563eb;
  display: grid; place-items: center; margin: 0 auto 12px;
}
.feature h4 { font-size: 15px; margin-bottom: 8px; }
.feature p { color: #9ca3af; font-size: 13px; line-height: 1.6; }
</style>
