<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="brand">
        <div class="brand-icon">C</div>
        <h1>创建账号</h1>
        <p>选择你的身份，开始使用职引</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3-64 位字符" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="6-64 位字符" size="large"
            prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="11 位手机号" size="large" prefix-icon="Iphone" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="选填" size="large" prefix-icon="Message" />
        </el-form-item>
        <el-form-item label="注册身份" prop="roleCode">
          <el-radio-group v-model="form.roleCode" size="large">
            <el-radio-button value="CANDIDATE">我是求职者</el-radio-button>
            <el-radio-button value="RECRUITER">我是招聘方</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleRegister">
            注册并登录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="footer">已有账号？<router-link to="/login">返回登录</router-link></div>
    </div>
    <div class="auth-side">
      <div class="side-content">
        <h2>一个平台，两种视角</h2>
        <ul>
          <li>求职者：找岗位、投简历、AI 助你提升</li>
          <li>招聘方：发岗位、收简历、高效筛人才</li>
          <li>可解释的 AI 决策，让每一步都有依据</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const store = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '', password: '', phone: '', email: '', roleCode: 'CANDIDATE'
})

const rules = {
  username: [{ required: true, min: 3, max: 64, message: '用户名需 3-64 位', trigger: 'blur' }],
  password: [{ required: true, min: 6, max: 64, message: '密码需 6-64 位', trigger: 'blur' }],
  phone: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请选择身份', trigger: 'change' }]
}

async function handleRegister() {
  await formRef.value.validate()
  loading.value = true
  try {
    const payload = { ...form }
    if (!payload.email) delete payload.email
    await authApi.register(payload)
    const data = await authApi.login({ username: form.username, password: form.password })
    store.setLogin(data)
    ElMessage.success('注册成功，欢迎加入职引')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page { min-height: 100vh; display: flex; background: #fff; }
.auth-card { width: 480px; padding: 5vh 60px; display: flex; flex-direction: column; justify-content: center; }
.brand { margin-bottom: 28px; }
.brand-icon {
  width: 48px; height: 48px; border-radius: 12px; background: #2563eb;
  color: #fff; display: grid; place-items: center; font-size: 26px; font-weight: 700; margin-bottom: 18px;
}
.brand h1 { font-size: 26px; color: #1f2937; margin-bottom: 8px; }
.brand p { color: #9ca3af; font-size: 14px; }
.submit-btn { width: 100%; }
.footer { text-align: center; color: #6b7280; font-size: 14px; margin-top: 8px; }
.footer a { color: #2563eb; text-decoration: none; font-weight: 500; }
.auth-side {
  flex: 1; background: #2563eb; display: flex; align-items: center;
  padding: 0 12%; color: #fff;
}
.side-content h2 { font-size: 32px; margin-bottom: 32px; font-weight: 600; }
.side-content ul { list-style: none; line-height: 2.4; font-size: 16px; opacity: 0.92; }
.side-content li::before { content: '✓'; margin-right: 12px; font-weight: 700; }
</style>
