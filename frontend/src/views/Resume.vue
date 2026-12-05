<template>
  <div>
    <el-card class="upload-card" shadow="never">
      <template #header><span class="card-title">上传简历</span></template>
      <el-upload
        class="uploader"
        :action="uploadUrl"
        :headers="uploadHeaders"
        :show-file-list="false"
        :before-upload="beforeUpload"
        :on-success="onUploadSuccess"
        :on-error="onUploadError"
        accept=".pdf,.doc,.docx"
      >
        <el-button type="primary" :icon="Upload">选择 PDF / Word 文件</el-button>
        <div class="upload-tip">支持 PDF、DOC、DOCX，单个文件不超过 10MB。每次上传生成一个新版本。</div>
      </el-upload>
    </el-card>

    <el-card class="version-card" shadow="never">
      <template #header>
        <div class="header-row">
          <span class="card-title">简历版本</span>
          <el-tag v-if="currentVersionNo" type="success" size="small">当前使用：版本 {{ currentVersionNo }}</el-tag>
        </div>
      </template>
      <el-table :data="versions" v-loading="loading" stripe>
        <el-table-column label="版本号" prop="versionNo" width="100" />
        <el-table-column label="来源" prop="source" min-width="140" />
        <el-table-column label="上传时间" prop="createdAt" width="180" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.versionNo === currentVersionNo" type="success" size="small">当前使用</el-tag>
            <el-tag v-else type="info" size="small">历史版本</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button v-if="row.versionNo !== currentVersionNo" link type="primary" size="small"
              @click="setCurrent(row)">设为当前</el-button>
            <el-button link size="small" @click="download(row)">下载</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && versions.length === 0" description="还没有简历，先上传一份吧" />
      <el-pagination class="pager" background layout="prev, pager, next"
        :total="total" :page-size="query.size" v-model:current-page="query.page"
        @current-change="loadVersions" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { resumeApi } from '../api'

const loading = ref(false)
const versions = ref([])
const total = ref(0)
const currentVersionNo = ref(null)
const query = reactive({ page: 1, size: 10 })

const uploadUrl = '/api/resumes/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('cp_token')}`
}))

function beforeUpload(file) {
  const ok = ['application/pdf', 'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document'].includes(file.type)
  if (!ok) {
    ElMessage.error('仅支持 PDF / DOC / DOCX 格式')
    return false
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 10MB')
    return false
  }
  return true
}

function onUploadSuccess() {
  ElMessage.success('上传成功，已生成新版本')
  loadVersions()
  loadCurrent()
}

function onUploadError() {
  ElMessage.error('上传失败，请重试')
}

async function loadVersions() {
  loading.value = true
  try {
    const data = await resumeApi.versions({ page: query.page, size: query.size })
    versions.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function loadCurrent() {
  try {
    const resume = await resumeApi.mine()
    currentVersionNo.value = resume?.currentVersion ?? null
  } catch (e) {
    currentVersionNo.value = null
  }
}

async function setCurrent(row) {
  await resumeApi.setCurrent(row.id)
  ElMessage.success('已设为当前版本')
  await Promise.all([loadCurrent(), loadVersions()])
}

async function download(row) {
  try {
    await resumeApi.download(row.id, `简历版本${row.versionNo}`)
  } catch (e) {
    ElMessage.error('下载失败')
  }
}

onMounted(() => {
  loadVersions().catch(() => {})
  loadCurrent().catch(() => {})
})
</script>

<style scoped>
.card-title { font-weight: 600; }
.upload-card, .version-card { margin-bottom: 16px; border: 1px solid #eef0f3; border-radius: 12px; }
.upload-tip { color: #9ca3af; font-size: 13px; margin-top: 12px; }
.header-row { display: flex; align-items: center; gap: 12px; }
.pager { margin-top: 16px; justify-content: center; }
</style>
