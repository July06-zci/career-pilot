import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('cp_token') || '',
    username: localStorage.getItem('cp_username') || '',
    roles: JSON.parse(localStorage.getItem('cp_roles') || '[]')
  }),
  getters: {
    isCandidate: (state) => state.roles.includes('CANDIDATE'),
    isRecruiter: (state) => state.roles.includes('RECRUITER')
  },
  actions: {
    setLogin(data) {
      this.token = data.token
      this.username = data.username
      this.roles = data.roles
      localStorage.setItem('cp_token', data.token)
      localStorage.setItem('cp_username', data.username)
      localStorage.setItem('cp_roles', JSON.stringify(data.roles))
    },
    logout() {
      this.token = ''
      this.username = ''
      this.roles = []
      localStorage.removeItem('cp_token')
      localStorage.removeItem('cp_username')
      localStorage.removeItem('cp_roles')
    }
  }
})
