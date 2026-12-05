<template>
  <div>
    <el-card class="form-card" shadow="never">
      <template #header>
        <span class="card-title">AI 简历优化</span>
        <span class="card-sub">只润色你的真实经历，每条建议都给出理由</span>
      </template>
      <el-form label-position="top">
        <el-form-item label="目标岗位">
          <el-input v-model="targetJob" placeholder="例如：Java 后端工程师" size="large" />
        </el-form-item>
        <el-form-item label="你的原始经历">
          <el-input v-model="experience" type="textarea" :rows="6"
            placeholder="描述一段真实的工作或项目经历，例如：负责订单系统的开发，优化了查询性能..." />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" :icon="MagicStick" @click="optimize">
            开始优化
          </el-button>
          <span class="quota-tip">每次调用计入每日 AI 额度（10 次/天）</span>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="result" class="result-card" shadow="never">
      <template #header><span class="card-title">优化结果</span></template>

      <div class="result-block">
        <h4>优化版本</h4>
        <div class="optimized-text">{{ parsed.optimized || '—' }}</div>
      </div>

      <div class="result-block" v-if="parsed.reasons?.length">
        <h4>修改理由</h4>
        <ul class="reason-list">
          <li v-for="(r, i) in parsed.reasons" :key="i">{{ r }}</li>
        </ul>
      </div>

      <div class="result-block" v-if="parsed.factsToVerify?.length">
        <h4>需要你核实的事实</h4>
        <el-alert v-for="(f, i) in parsed.factsToVerify" :key="i" :title="f"
          type="warning" :closable="false" show-icon class="verify-alert" />
      </div>

      <div class="result-block">
        <h4>原始返回</h4>
        <el-collapse>
          <el-collapse-item title="查看 AI 原始 JSON">
            <pre class="raw-json">{{ result }}</pre>
          </el-collapse-item>
        </el-collapse>
      </div>
    </el-card>

    <el-empty v-if="!result && !loading" description="填写经历后点击「开始优化」查看结果" />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'
import { aiApi } from '../api'

const targetJob = ref('Java 后端工程师')
const experience = ref('')
const loading = ref(false)
const result = ref('')

const parsed = computed(() => {
  if (!result.value) return {}
  try {
    const text = result.value.replace(/```json/g, '').replace(/```/g, '').trim()
    return JSON.parse(text)
  } catch (e) {
    return { optimized: result.value }
  }
})

async function optimize() {
  if (!experience.value.trim()) {
    ElMessage.warning('请先填写你的经历')
    return
  }
  loading.value = true
  try {
    result.value = await aiApi.optimize({
      targetJob: targetJob.value,
      experience: experience.value
    })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.form-card, .result-card { margin-bottom: 16px; border: 1px solid #eef0f3; border-radius: 12px; }
.card-title { font-weight: 600; font-size: 15px; }
.card-sub { color: #9ca3af; font-size: 13px; margin-left: 12px; font-weight: 400; }
.quota-tip { color: #b0b5bd; font-size: 12px; margin-left: 12px; }
.result-block { margin-bottom: 22px; }
.result-block h4 { font-size: 14px; margin-bottom: 10px; color: #374151; }
.optimized-text {
  background: #f0fdf4; border-left: 3px solid #16a34a; padding: 14px 16px;
  border-radius: 0 8px 8px 0; line-height: 1.8; color: #1f2937;
}
.reason-list { padding-left: 20px; line-height: 2; color: #4b5563; }
.verify-alert { margin-bottom: 8px; }
.raw-json {
  background: #f8fafc; padding: 14px; border-radius: 8px; font-size: 12px;
  white-space: pre-wrap; word-break: break-all; color: #4b5563;
}
</style>
