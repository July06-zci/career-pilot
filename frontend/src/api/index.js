import request from './request'

// 认证 
export const authApi = {
  register: (data) => request.post('/auth/register', data),
  login: (data) => request.post('/auth/login', data)
}

// 企业 
export const companyApi = {
  mine: () => request.get('/companies/mine', { silent: true }),
  create: (data) => request.post('/companies', data)
}

// 岗位 
export const jobApi = {
  list: (params) => request.get('/jobs', { params }),
  get: (id) => request.get(`/jobs/${id}`),
  create: (data) => request.post('/jobs', data),
  update: (id, data) => request.put(`/jobs/${id}`, data),
  delete: (id) => request.delete(`/jobs/${id}`)
}

// 投递 
export const applicationApi = {
  apply: (jobId, resumeVersionId) =>
    request.post(`/applications/jobs/${jobId}`, null, {
      params: resumeVersionId ? { resumeVersionId } : {}
    }),
  mine: (params) => request.get('/applications/mine', { params }),
  withdraw: (id) => request.post(`/applications/${id}/withdraw`),
  received: (params) => request.get('/applications/received', { params }),
  updateStatus: (id, status) => request.patch(`/applications/${id}/status`, { status }),
  history: (id) => request.get(`/applications/${id}/history`)
}

// 简历 
export const resumeApi = {
  upload: (file) => {
    const form = new FormData()
    form.append('file', file)
    return request.post('/resumes/upload', form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  mine: () => request.get('/resumes/mine', { silent: true }),
  versions: () => request.get('/resumes/versions', { silent: true }),
  setCurrent: (id) => request.post(`/resumes/versions/${id}/current`),
  download: async (id, filename) => {
    const token = localStorage.getItem('cp_token')
    const res = await fetch(`/api/resumes/versions/${id}/download`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    if (!res.ok) throw new Error('下载失败')
    const blob = await res.blob()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = filename || 'resume'
    a.click()
    URL.revokeObjectURL(url)
  }
}

// AI 
export const aiApi = {
  optimize: (data) => request.post('/ai/optimize', data),
  match: (data) => request.post('/ai/match', data),
  tasks: () => request.get('/ai/tasks')
}

// 模拟面试 
export const interviewApi = {
  start: (jobId) => request.post('/ai/interviews/start', { jobId }),
  answer: (interviewId, answer) => request.post('/ai/interviews/answer', { interviewId, answer }),
  history: (id) => request.get(`/ai/interviews/${id}`),
  mine: () => request.get('/ai/interviews/mine')
}

// 能力画像
export const profileApi = {
  mine: () => request.get('/profile', { silent: true }),
  save: (data) => request.post('/profile', data)
}

// HR 筛选
export const screeningApi = {
  screen: (applicationId) => request.post('/hr/screening/screen', { applicationId })
}

