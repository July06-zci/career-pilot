import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '工作台' } },
      { path: 'jobs', name: 'Jobs', component: () => import('../views/Jobs.vue'), meta: { title: '岗位广场', role: 'CANDIDATE' } },
      { path: 'applications', name: 'MyApplications', component: () => import('../views/MyApplications.vue'), meta: { title: '我的投递', role: 'CANDIDATE' } },
      { path: 'resume', name: 'Resume', component: () => import('../views/Resume.vue'), meta: { title: '我的简历', role: 'CANDIDATE' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { title: '能力画像', role: 'CANDIDATE' } },
      { path: 'ai-optimize', name: 'AiOptimize', component: () => import('../views/AiOptimize.vue'), meta: { title: 'AI 简历优化', role: 'CANDIDATE' } },
      { path: 'ai-match', name: 'AiMatch', component: () => import('../views/AiMatch.vue'), meta: { title: 'AI 岗位匹配', role: 'CANDIDATE' } },
      { path: 'interview', name: 'Interview', component: () => import('../views/Interview.vue'), meta: { title: '模拟面试', role: 'CANDIDATE' } },
      { path: 'ai-tasks', name: 'AiTasks', component: () => import('../views/AiTasks.vue'), meta: { title: 'AI 记录', role: 'CANDIDATE' } },
      { path: 'hr/company', name: 'Company', component: () => import('../views/Company.vue'), meta: { title: '我的企业', role: 'RECRUITER' } },
      { path: 'hr/jobs', name: 'HrJobs', component: () => import('../views/HrJobs.vue'), meta: { title: '岗位管理', role: 'RECRUITER' } },
      { path: 'hr/applications', name: 'HrApplications', component: () => import('../views/HrApplications.vue'), meta: { title: '候选人管理', role: 'RECRUITER' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const store = useUserStore()
  if (to.meta.public) {
    if (store.token && (to.name === 'Login' || to.name === 'Register')) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }
  if (!store.token) {
    next('/login')
    return
  }
  if (to.meta.role) {
    const has = to.meta.role === 'CANDIDATE' ? store.isCandidate : store.isRecruiter
    if (!has) {
      next('/dashboard')
      return
    }
  }
  next()
})

export default router
