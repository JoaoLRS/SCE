import api from './api'

export default {
  async login(cpf, senha) {
    const response = await api.post('/auth/login', { cpf, senha })
    if (response.data) {
      localStorage.setItem('sce_user', JSON.stringify(response.data))
    }
    return response.data
  },

  async logout() {
    try {
      await api.post('/auth/logout')
    } catch (e) {
      // Ignore network errors on logout
    } finally {
      localStorage.removeItem('sce_user')
    }
  },

  async getMe() {
    const response = await api.get('/auth/me')
    if (response.data) {
      localStorage.setItem('sce_user', JSON.stringify(response.data))
    }
    return response.data
  },

  getCurrentUser() {
    const userStr = localStorage.getItem('sce_user')
    if (!userStr) return null
    try {
      return JSON.parse(userStr)
    } catch (e) {
      return null
    }
  },

  isAuthenticated() {
    return !!this.getCurrentUser()
  },

  isAdmin() {
    const user = this.getCurrentUser()
    return user && (user.role === 'ADMIN' || user.role === 'ADMINISTRADOR')
  }
}
