<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="brand">
        <div class="brand-icon">C</div>
        <h1>职引 · CareerPilot</h1>
        <p>AI 智能求职招聘平台</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="handleLogin">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large"
            prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleLogin">
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="footer">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
      
    </div>
    <div class="auth-side">
      <div class="side-content">
        <h2>让 AI 帮你看清每一份机会</h2>
        <ul>
          <li>可解释的岗位匹配 · 不只看分数，更看证据</li>
          <li>AI 简历优化 · 每一条建议都有理由</li>
          <li>模拟面试 · 实时点评，针对性提升</li>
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
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await authApi.login(form)
    store.setLogin(data)
    ElMessage.success(`欢迎回来，${data.username}`)
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page { min-height: 100vh; display: flex; background: #fff; }
.auth-card { width: 480px; padding: 8vh 60px; display: flex; flex-direction: column; justify-content: center; }
.brand { margin-bottom: 40px; }
.brand-icon {
  width: 48px; height: 48px; border-radius: 12px; background: #2563eb;
  color: #fff; display: grid; place-items: center; font-size: 26px; font-weight: 700; margin-bottom: 18px;
}
.brand h1 { font-size: 26px; color: #1f2937; margin-bottom: 8px; }
.brand p { color: #9ca3af; font-size: 14px; }
.submit-btn { width: 100%; }
.footer { text-align: center; color: #6b7280; font-size: 14px; margin-top: 8px; }
.footer a { color: #2563eb; text-decoration: none; font-weight: 500; }
.demo-tip { text-align: center; color: #b0b5bd; font-size: 12px; margin-top: 20px; }
.auth-side {
  flex: 1; background: #2563eb; display: flex; align-items: center;
  padding: 0 12%; color: #fff;
}
.side-content h2 { font-size: 32px; margin-bottom: 32px; font-weight: 600; }
.side-content ul { list-style: none; line-height: 2.4; font-size: 16px; opacity: 0.92; }
.side-content li::before { content: '✓'; margin-right: 12px; font-weight: 700; }
</style>
