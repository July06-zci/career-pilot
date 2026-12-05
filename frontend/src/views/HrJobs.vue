<template>
  <div>
    <el-card class="toolbar" shadow="never">
      <el-button type="primary" :icon="Plus" @click="openCreate">发布岗位</el-button>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="jobs" v-loading="loading" stripe>
        <el-table-column label="岗位标题" prop="title" min-width="180" />
        <el-table-column label="城市" prop="city" width="110" />
        <el-table-column label="薪资" width="140">
          <template #default="{ row }">{{ salaryText(row) }}</template>
        </el-table-column>
        <el-table-column label="经验" prop="experience" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '在招' : '已下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" prop="createdAt" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && jobs.length === 0" description="还没有发布岗位" />
      <el-pagination class="pager" background layout="prev, pager, next"
        :total="total" :page-size="query.size" v-model:current-page="query.page"
        @current-change="loadJobs" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑岗位' : '发布岗位'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="岗位标题" prop="title">
          <el-input v-model="form.title" placeholder="例如：Java 后端工程师" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="城市">
              <el-input v-model="form.city" placeholder="例如：深圳" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经验要求">
              <el-input v-model="form.experience" placeholder="例如：3-5年" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="最低薪资（K）">
              <el-input-number v-model="form.salaryMin" :min="0" :max="1000000" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最高薪资（K）">
              <el-input-number v-model="form.salaryMax" :min="0" :max="1000000" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="岗位描述">
          <el-input v-model="form.description" type="textarea" :rows="5" placeholder="岗位职责与任职要求" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { jobApi } from '../api'

const loading = ref(false)
const jobs = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10 })
const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const formRef = ref()
const form = reactive({ title: '', city: '', experience: '', salaryMin: null, salaryMax: null, description: '' })

const rules = {
  title: [{ required: true, message: '请输入岗位标题', trigger: 'blur' }]
}

function salaryText(job) {
  if (!job.salaryMin && !job.salaryMax) return '面议'
  return `${job.salaryMin || ''}${job.salaryMin && job.salaryMax ? '-' : ''}${job.salaryMax || ''}K`
}

async function loadJobs() {
  loading.value = true
  try {
    const data = await jobApi.list(query)
    jobs.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function resetForm() {
  editingId.value = null
  Object.assign(form, { title: '', city: '', experience: '', salaryMin: null, salaryMax: null, description: '' })
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    title: row.title, city: row.city, experience: row.experience,
    salaryMin: row.salaryMin, salaryMax: row.salaryMax, description: row.description
  })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await jobApi.update(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await jobApi.create(payload)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadJobs()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除岗位「${row.title}」吗？`, '提示', { type: 'warning' })
  await jobApi.delete(row.id)
  ElMessage.success('已删除')
  loadJobs()
}

onMounted(loadJobs)
</script>

<style scoped>
.toolbar { margin-bottom: 16px; border: 1px solid #eef0f3; border-radius: 12px; }
.table-card { border: 1px solid #eef0f3; border-radius: 12px; }
.pager { margin-top: 16px; justify-content: center; }
</style>
