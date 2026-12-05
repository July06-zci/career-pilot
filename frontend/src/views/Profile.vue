<template>
  <div>
    <el-card class="form-card" shadow="never">
      <template #header>
        <div class="header-row">
          <span class="card-title">我的能力画像</span>
          <el-tag v-if="form.skills" type="success" size="small">已填写</el-tag>
          <el-tag v-else type="warning" size="small">待完善</el-tag>
        </div>
      </template>

      <el-alert type="info" :closable="false" class="tip">
        这份结构化画像会用于 AI 岗位匹配和 HR 筛选。投递时会被冻结成快照——HR 看到的是你投递那一刻的能力，事后修改不影响已投递的记录。
      </el-alert>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="profile-form">
        <el-form-item label="技能栈" prop="skills">
          <el-input v-model="form.skills" type="textarea" :rows="5"
            placeholder="例如：5 年 Java 开发经验，熟悉 Spring Boot、MySQL、Redis、微服务，主导过高并发订单系统" />
        </el-form-item>
        <el-form-item label="工作年限" prop="experienceYears">
          <el-input-number v-model="form.experienceYears" :min="0" :max="60" style="width:180px" />
          <span class="field-tip">年</span>
        </el-form-item>
        <el-form-item label="项目亮点">
          <el-input v-model="form.highlightProject" type="textarea" :rows="3"
            placeholder="描述一个最能代表你能力的项目，例如：主导订单系统重构，QPS 从 500 提升到 3000" />
        </el-form-item>
        <el-form-item label="期望岗位">
          <el-input v-model="form.expectedRole" placeholder="例如：Java 后端工程师 / 高级 Java 工程师"
            style="max-width:420px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" :icon="EditPen" @click="save">保存画像</el-button>
          <span class="save-tip">保存后即可用于 AI 匹配和 HR 筛选</span>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { EditPen } from '@element-plus/icons-vue'
import { profileApi } from '../api'

const formRef = ref()
const saving = ref(false)
const form = reactive({
  skills: '',
  experienceYears: 0,
  highlightProject: '',
  expectedRole: ''
})
const rules = {
  skills: [{ required: true, message: '请填写技能栈', trigger: 'blur' }],
  experienceYears: [
    { required: true, message: '请填写工作年限', trigger: 'blur' },
    { type: 'number', min: 0, max: 60, message: '年限需在 0-60 之间', trigger: 'blur' }
  ]
}

async function load() {
  try {
    const data = await profileApi.mine()
    if (data) {
      Object.assign(form, {
        skills: data.skills || '',
        experienceYears: data.experienceYears ?? 0,
        highlightProject: data.highlightProject || '',
        expectedRole: data.expectedRole || ''
      })
    }
  } catch (e) { /* 没填画像是正常状态 */ }
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    await profileApi.save({ ...form })
    ElMessage.success('画像已保存，AI 匹配和 HR 筛选将使用这份能力')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.form-card { border: 1px solid #eef0f3; border-radius: 12px; }
.header-row { display: flex; align-items: center; gap: 12px; }
.card-title { font-weight: 600; font-size: 15px; }
.tip { margin-bottom: 20px; }
.profile-form { max-width: 680px; }
.field-tip { margin-left: 8px; color: #9ca3af; font-size: 13px; }
.save-tip { margin-left: 12px; color: #9ca3af; font-size: 13px; }
</style>
