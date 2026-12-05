<template>
  <div>
    <el-card v-if="company" shadow="never" class="company-card">
      <template #header><span class="card-title">我的企业</span></template>
      <div class="company-info">
        <div class="company-avatar">{{ company.name?.charAt(0) }}</div>
        <div>
          <h3>{{ company.name }}</h3>
          <p>企业编号 {{ company.id }} · 状态：{{ company.status === 1 ? '已认证' : '待认证' }}</p>
        </div>
      </div>
      <el-alert type="info" :closable="false" class="tip">
        企业名称用于展示在你发布的岗位上。认证功能后续开放。
      </el-alert>
    </el-card>

    <el-card v-else shadow="never" class="company-card">
      <template #header><span class="card-title">创建企业</span></template>
      <el-empty description="你还没有创建企业，创建后才能发布岗位">
        <el-button type="primary" @click="dialogVisible = true">立即创建</el-button>
      </el-empty>
    </el-card>

    <el-dialog v-model="dialogVisible" title="创建企业" width="460px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="企业名称" prop="name">
          <el-input v-model="form.name" placeholder="例如：星辰科技有限公司" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="create">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { companyApi } from '../api'

const company = ref(null)
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({ name: '' })
const rules = {
  name: [{ required: true, min: 2, max: 100, message: '企业名称需 2-100 位', trigger: 'blur' }]
}

async function load() {
  try {
    company.value = await companyApi.mine()
  } catch (e) {
    company.value = null
  }
}

async function create() {
  await formRef.value.validate()
  saving.value = true
  try {
    await companyApi.create({ name: form.name })
    ElMessage.success('企业创建成功')
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.card-title { font-weight: 600; font-size: 15px; }
.company-card { border: 1px solid #eef0f3; border-radius: 12px; }
.company-info { display: flex; align-items: center; gap: 18px; margin-bottom: 20px; }
.company-avatar {
  width: 64px; height: 64px; border-radius: 14px; background: #eff6ff; color: #2563eb;
  display: grid; place-items: center; font-size: 28px; font-weight: 600;
}
.company-info h3 { font-size: 18px; margin-bottom: 6px; }
.company-info p { color: #9ca3af; font-size: 13px; }
.tip { margin-top: 12px; }
</style>
