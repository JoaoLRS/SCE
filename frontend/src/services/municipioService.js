import api from './api'

export default {
  async listar() {
    const response = await api.get('/municipios')
    return response.data
  },

  async buscarPorId(id) {
    const response = await api.get(`/municipios/${id}`)
    return response.data
  }
}
