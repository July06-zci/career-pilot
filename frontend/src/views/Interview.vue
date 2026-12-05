<template>
  <div>
    <el-card class="start-card" shadow="never">
      <template #header>
        <span class="card-title">模拟面试</span>
        <span class="card-sub">AI 针对岗位出题并点评，最多 3 轮</span>
      </template>
      <el-row :gutter="12" align="middle">
        <el-col :span="10">
          <el-select v-model="jobId" placeholder="选择面试岗位" filterable style="width:100%"
            :disabled="!!interviewId">
            <el-option v-for="job in jobs" :key="job.id" :label="job.title" :value="job.id" />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-button v-if="!interviewId" type="primary" :loading="loading" @click="startInterview">
            开始面试
          </el-button>
          <el-tag v-else :type="status === 'FINISHED' ? 'success' : 'primary'" size="large">
            {{ status === 'FINISHED' ? '面试已结束' : '面试进行中' }} · 场次 #{{ interviewId }}
          </el-tag>
        </el-col>
        <el-col :span="6">
          <el-button @click="showHistoryDialog">历史面试</el-button>
          <el-button v-if="interviewId" @click="resetInterview">新建面试</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="chat-card" shadow="never" v-if="interviewId">
      <div class="chat-window" ref="chatWindow">
        <div v-for="msg in messages" :key="msg.id" class="chat-row"
          :class="msg.role === 'CANDIDATE' ? 'mine' : 'theirs'">
          <div class="avatar">{{ msg.role === 'CANDIDATE' ? '我' : 'AI' }}</div>
          <div class="bubble">
            <div class="bubble-label">{{ msg.role === 'CANDIDATE' ? '我的回答' : '面试官' }}</div>
            <div class="bubble-content" v-html="formatContent(msg.content)"></div>
            <div class="bubble-time">{{ msg.createdAt }}</div>
          </div>
        </div>
        <el-empty v-if="messages.length === 0" description="面试即将开始" />
      </div>

      <div class="chat-input" v-if="status !== 'FINISHED'">
        <el-input v-model="answer" type="textarea" :rows="3"
          placeholder="输入你的回答（手机号邮箱等隐私信息会自动脱敏）" />
        <div class="input-actions">
          <span class="round-tip">已回答 {{ answeredRounds }} / 3 轮</span>
          <el-button type="primary" :loading="loading" :disabled="!answer.trim()" @click="sendAnswer">
            提交回答
          </el-button>
        </div>
      </div>
      <div class="finished-tip" v-else>
        <el-result icon="success" title="面试已完成" sub-title="你可以在历史面试中回看完整对话" />
      </div>
    </el-card>

    <el-empty v-else description="选择岗位并开始一场模拟面试" />

    <el-dialog v-model="historyVisible" title="历史面试" width="600px">
      <el-table :data="historyList" stripe>
        <el-table-column label="场次" prop="id" width="90" />
        <el-table-column label="岗位编号" prop="jobId" width="110" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 'FINISHED' ? 'success' : 'primary'" size="small">
              {{ row.status === 'FINISHED' ? '已完成' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="开始时间" prop="createdAt" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openInterview(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="historyList.length === 0" description="暂无历史面试" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { jobApi, interviewApi } from '../api'

const jobs = ref([])
const jobId = ref(null)
const interviewId = ref(null)
const status = ref('')
const messages = ref([])
const answer = ref('')
const loading = ref(false)
const chatWindow = ref()
const historyVisible = ref(false)
const historyList = ref([])

const answeredRounds = computed(() => messages.value.filter(m => m.role === 'CANDIDATE').length)

function formatContent(content) {
  if (!content) return ''
  let text = content
  try {
    const cleaned = content.replace(/```json/g, '').replace(/```/g, '').trim()
    const obj = JSON.parse(cleaned)
    if (obj.questions?.length) {
      return obj.questions.map((q, i) =>
        `<div class="qa-item"><b>${i + 1}. ${escapeHtml(q.question)}</b>` +
        `<div class="qa-focus">考察点：${escapeHtml(q.focus || '—')}</div></div>`).join('') +
        (obj.framework ? `<div class="qa-framework">提示：${escapeHtml(obj.framework)}</div>` : '')
    }
    return escapeHtml(obj.content || obj.comment || obj.feedback || content)
  } catch (e) {
    return escapeHtml(content).replace(/\n/g, '<br>')
  }
}

function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, c =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]))
}

function scrollToBottom() {
  nextTick(() => {
    if (chatWindow.value) chatWindow.value.scrollTop = chatWindow.value.scrollHeight
  })
}

async function startInterview() {
  if (!jobId.value) {
    ElMessage.warning('请先选择岗位')
    return
  }
  loading.value = true
  try {
    const data = await interviewApi.start(jobId.value)
    applyView(data)
    ElMessage.success('面试已开始，第一题已生成')
  } finally {
    loading.value = false
  }
}

async function sendAnswer() {
  if (!answer.value.trim()) return
  loading.value = true
  try {
    const data = await interviewApi.answer(interviewId.value, answer.value)
    answer.value = ''
    applyView(data)
  } finally {
    loading.value = false
  }
}

function applyView(data) {
  interviewId.value = data.interviewId
  status.value = data.status
  messages.value = data.messages || []
  scrollToBottom()
}

function resetInterview() {
  interviewId.value = null
  status.value = ''
  messages.value = []
  answer.value = ''
}

async function showHistoryDialog() {
  historyList.value = await interviewApi.mine()
  historyVisible.value = true
}

async function openInterview(row) {
  const data = await interviewApi.history(row.id)
  applyView(data)
  historyVisible.value = false
}

onMounted(async () => {
  const data = await jobApi.list({ page: 1, size: 100 })
  jobs.value = data.records || []
})
</script>

<style scoped>
.start-card { margin-bottom: 16px; border: 1px solid #eef0f3; border-radius: 12px; }
.card-title { font-weight: 600; font-size: 15px; }
.card-sub { color: #9ca3af; font-size: 13px; margin-left: 12px; font-weight: 400; }
.chat-card { border: 1px solid #eef0f3; border-radius: 12px; }
.chat-window {
  height: 460px; overflow-y: auto; padding: 8px 16px;
  background: #fafbfc; border-radius: 8px;
}
.chat-row { display: flex; gap: 12px; margin: 16px 0; }
.chat-row.mine { flex-direction: row-reverse; }
.avatar {
  width: 36px; height: 36px; border-radius: 50%; flex-shrink: 0;
  display: grid; place-items: center; font-size: 12px; font-weight: 600; color: #fff;
  background: #2563eb;
}
.chat-row.mine .avatar { background: #10b981; }
.bubble {
  max-width: 72%; background: #fff; border: 1px solid #e6e8eb;
  border-radius: 10px; padding: 12px 14px;
}
.chat-row.mine .bubble { background: #f0fdf4; border-color: #dcfce7; }
.bubble-label { font-size: 12px; color: #9ca3af; margin-bottom: 8px; }
.bubble-content { font-size: 13px; line-height: 1.8; color: #374151; }
.bubble-time { font-size: 11px; color: #c0c4cc; margin-top: 8px; }
.qa-item { margin-bottom: 10px; }
.qa-focus { color: #6b7280; font-size: 12px; margin-top: 4px; }
.qa-framework { color: #2563eb; font-size: 12px; margin-top: 8px; }
.chat-input { margin-top: 16px; }
.input-actions { display: flex; align-items: center; justify-content: space-between; margin-top: 10px; }
.round-tip { color: #9ca3af; font-size: 13px; }
.finished-tip { margin-top: 16px; }
</style>
