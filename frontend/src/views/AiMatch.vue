<template>
  <div>
    <el-card class="form-card" shadow="never">
      <template #header>
        <span class="card-title">AI 岗位匹配分析</span>
        <span class="card-sub">不只看分数，更告诉你匹配与差距的依据</span>
      </template>
      <el-form label-position="top">
        <el-form-item label="目标岗位">
          <el-select v-model="jobId" placeholder="选择一个在招岗位" size="large" filterable
            style="width:100%" @change="onJobChange">
            <el-option v-for="job in jobs" :key="job.id" :label="job.title" :value="job.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="能力来源">
          <div v-if="profile" class="profile-preview">
            <div><strong>{{ profile.expectedRole || '未填期望岗位' }}</strong> · {{ profile.experienceYears ?? 0 }} 年经验</div>
            <div class="preview-skills">{{ profile.skills }}</div>
            <router-link to="/profile" class="edit-link">修改画像 →</router-link>
          </div>
          <el-alert v-else type="warning" :closable="false" show-icon>
            你还没有填写能力画像，请先
            <router-link to="/profile" class="edit-link">填写能力画像</router-link>
            再开始匹配。
          </el-alert>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" :icon="Aim" @click="match">开始匹配分析</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="result" class="result-card" shadow="never">
      <template #header><span class="card-title">匹配分析结果</span></template>
      <div class="score-row">
        <div class="score-circle">
          <div class="score-value">{{ parsed.score ?? '—' }}</div>
          <div class="score-label">综合匹配分</div>
        </div>
        <div class="score-note">
          <el-icon><InfoFilled /></el-icon>
          分数由 AI 根据岗位要求与你的技能客观评估，下方展示每个维度的具体依据。
        </div>
      </div>

      <div class="block" v-if="parsed.dimensions?.length">
        <h4>分维度评估</h4>
        <div v-for="(d, i) in parsed.dimensions" :key="i" class="dimension">
          <div class="dim-head">
            <span class="dim-name">{{ d.name }}</span>
            <el-progress :percentage="Number(d.score) || 0" :stroke-width="10"
              :color="progressColor(d.score)" style="flex:1" />
          </div>
          <div class="dim-evidence"><el-icon><Document /></el-icon> {{ d.evidence }}</div>
        </div>
      </div>

      <el-row :gutter="16" v-if="parsed.gaps?.length || parsed.suggestions?.length">
        <el-col :span="12">
          <div class="block">
            <h4>差距分析</h4>
            <el-alert v-for="(g, i) in parsed.gaps" :key="i" :title="g"
              type="warning" :closable="false" show-icon class="alert-item" />
          </div>
        </el-col>
        <el-col :span="12">
          <div class="block">
            <h4>提升建议</h4>
            <el-alert v-for="(s, i) in parsed.suggestions" :key="i" :title="s"
              type="success" :closable="false" show-icon class="alert-item" />
          </div>
        </el-col>
      </el-row>

      <el-collapse class="raw-collapse">
        <el-collapse-item title="查看 AI 原始 JSON">
          <pre class="raw-json">{{ result }}</pre>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <el-empty v-if="!result && !loading" description="选择岗位并填写技能后开始分析" />
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Aim } from '@element-plus/icons-vue'
import { aiApi, jobApi, profileApi } from '../api'

const route = useRoute()
const jobs = ref([])
const jobId = ref(null)
const skills = ref('')
const loading = ref(false)
const result = ref('')
const profile = ref(null)

const parsed = computed(() => {
  if (!result.value) return {}
  try {
    const text = result.value.replace(/```json/g, '').replace(/```/g, '').trim()
    return JSON.parse(text)
  } catch (e) {
    return {}
  }
})

function progressColor(score) {
  const s = Number(score) || 0
  if (s >= 80) return '#16a34a'
  if (s >= 60) return '#2563eb'
  return '#f59e0b'
}

function onJobChange() {}

async function match() {
  if (!jobId.value) {
    ElMessage.warning('请先选择岗位')
    return
  }
  if (!profile.value) {
    ElMessage.warning('请先填写能力画像')
    return
  }
  loading.value = true
  try {
    result.value = await aiApi.match({ jobId: jobId.value, skills: '' })
  } finally {
    loading.value = false
  }
}


onMounted(async () => {
  const [jobData, profileData] = await Promise.all([
    jobApi.list({ page: 1, size: 100 }),
    profileApi.mine().catch(() => null)
  ])
  jobs.value = jobData.records || []
  profile.value = profileData
  if (route.query.jobId) {
    jobId.value = Number(route.query.jobId)
  }
})

</script>

<style scoped>
.form-card, .result-card { margin-bottom: 16px; border: 1px solid #eef0f3; border-radius: 12px; }
.card-title { font-weight: 600; font-size: 15px; }
.card-sub { color: #9ca3af; font-size: 13px; margin-left: 12px; font-weight: 400; }
.score-row { display: flex; align-items: center; gap: 28px; margin-bottom: 24px; }
.score-circle {
  width: 120px; height: 120px; border-radius: 50%; background: #eff6ff;
  border: 6px solid #2563eb; display: flex; flex-direction: column;
  align-items: center; justify-content: center; flex-shrink: 0;
}
.score-value { font-size: 36px; font-weight: 700; color: #2563eb; }
.score-label { color: #6b7280; font-size: 12px; }
.score-note {
  display: flex; align-items: center; gap: 8px; color: #6b7280;
  font-size: 13px; background: #f8fafc; padding: 12px 16px; border-radius: 8px;
}
.block { margin-bottom: 22px; }
.block h4 { font-size: 14px; margin-bottom: 12px; color: #374151; }
.dimension { margin-bottom: 14px; }
.dim-head { display: flex; align-items: center; gap: 16px; }
.dim-name { width: 90px; font-size: 13px; color: #374151; flex-shrink: 0; }
.dim-evidence {
  display: flex; align-items: center; gap: 6px; margin: 6px 0 0 106px;
  color: #9ca3af; font-size: 12px;
}
.alert-item { margin-bottom: 8px; }
.raw-collapse { margin-top: 10px; }
.raw-json {
  background: #f8fafc; padding: 14px; border-radius: 8px; font-size: 12px;
  white-space: pre-wrap; word-break: break-all; color: #4b5563;
}
.profile-preview { background: #f8fafc; border: 1px solid #eef0f3; border-radius: 8px; padding: 14px 16px; width: 100%; line-height: 1.8; }
.preview-skills { color: #6b7280; font-size: 13px; margin: 6px 0; }
.edit-link { color: #2563eb; font-size: 13px; text-decoration: none; }

</style>
