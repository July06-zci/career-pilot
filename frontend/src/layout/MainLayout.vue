<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo" @click="$router.push('/dashboard')">
        <span class="logo-icon">C</span>
        <span class="logo-text">职引 <small>CareerPilot</small></span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        class="menu"
        background-color="#f7f8fa"
        text-color="#4a4d52"
        active-text-color="#2563eb"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon><span>工作台</span>
        </el-menu-item>

        <template v-if="store.isCandidate">
          <div class="menu-group">求职中心</div>
          <el-menu-item index="/jobs">
            <el-icon><Search /></el-icon><span>岗位广场</span>
          </el-menu-item>
          <el-menu-item index="/applications">
            <el-icon><Files /></el-icon><span>我的投递</span>
          </el-menu-item>
          <el-menu-item index="/resume">
            <el-icon><Document /></el-icon><span>我的简历</span>
          </el-menu-item>
          <el-menu-item index="/profile">
            <el-icon><User /></el-icon><span>能力画像</span>
          </el-menu-item>


          <div class="menu-group">AI 助手</div>
          <el-menu-item index="/ai-optimize">
            <el-icon><MagicStick /></el-icon><span>简历优化</span>
          </el-menu-item>
          <el-menu-item index="/ai-match">
            <el-icon><Aim /></el-icon><span>岗位匹配</span>
          </el-menu-item>
          <el-menu-item index="/interview">
            <el-icon><Mic /></el-icon><span>模拟面试</span>
          </el-menu-item>
          <el-menu-item index="/ai-tasks">
            <el-icon><Clock /></el-icon><span>AI 记录</span>
          </el-menu-item>
        </template>

        <template v-if="store.isRecruiter">
          <div class="menu-group">招聘中心</div>
          <el-menu-item index="/hr/company">
            <el-icon><OfficeBuilding /></el-icon><span>我的企业</span>
          </el-menu-item>
          <el-menu-item index="/hr/jobs">
            <el-icon><Briefcase /></el-icon><span>岗位管理</span>
          </el-menu-item>
          <el-menu-item index="/hr/applications">
            <el-icon><UserFilled /></el-icon><span>候选人管理</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="breadcrumb">{{ $route.meta.title || '工作台' }}</div>
        <div class="header-right">
          <el-tag size="small" :type="store.isRecruiter ? 'warning' : 'success'" effect="light">
            {{ store.isRecruiter ? '招聘方' : '求职者' }}
          </el-tag>
          <span class="username">{{ store.username }}</span>
          <el-button text @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'
import {
  DataBoard, Search, Files, Document, MagicStick, Aim, Mic, Clock, User,
  Briefcase, UserFilled, OfficeBuilding
} from '@element-plus/icons-vue'

const store = useUserStore()
const router = useRouter()

function handleLogout() {
  ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
    confirmButtonText: '确定退出',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    store.logout()
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #f7f8fa; border-right: 1px solid #e6e8eb; }
.logo {
  height: 64px; display: flex; align-items: center; gap: 10px;
  padding: 0 20px; cursor: pointer; border-bottom: 1px solid #e6e8eb;
}
.logo-icon {
  width: 32px; height: 32px; border-radius: 8px; background: #2563eb;
  color: #fff; display: grid; place-items: center; font-weight: 700; font-size: 18px;
}
.logo-text { font-size: 17px; font-weight: 600; color: #1f2937; }
.logo-text small { font-size: 11px; font-weight: 400; color: #9ca3af; margin-left: 2px; }
.menu { border-right: none; }
.menu-group {
  padding: 18px 20px 6px; font-size: 11px; color: #9ca3af;
  letter-spacing: 1px; font-weight: 600;
}
.header {
  background: #fff; border-bottom: 1px solid #e6e8eb;
  display: flex; align-items: center; justify-content: space-between;
}
.breadcrumb { font-size: 16px; font-weight: 600; }
.header-right { display: flex; align-items: center; gap: 14px; }
.username { color: #4a4d52; font-size: 14px; }
.main { background: #f5f7fa; padding: 24px; overflow-y: auto; }
</style>
