import api from './api'

export default {
  async listar(params = {}) {
    const response = await api.get('/locais', { params })
    return response.data
  },

  async buscarPorId(id) {
    const response = await api.get(`/locais/${id}`)
    return response.data
  }
}
