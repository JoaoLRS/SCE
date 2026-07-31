import api from './api'

export default {
  async listar(params = {}) {
    const response = await api.get('/secoes', { params })
    return response.data
  }
}
