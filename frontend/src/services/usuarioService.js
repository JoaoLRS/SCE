import api from './api'

export default {
  async listar() {
    const response = await api.get('/usuarios')
    return response.data
  },

  async buscarPorId(id) {
    const response = await api.get(`/usuarios/${id}`)
    return response.data
  },

  async criar(usuarioData) {
    const response = await api.post('/usuarios', usuarioData)
    return response.data
  },

  async atualizar(id, usuarioData) {
    const response = await api.put(`/usuarios/${id}`, usuarioData)
    return response.data
  },

  async deletar(id) {
    const response = await api.delete(`/usuarios/${id}`)
    return response.data
  }
}
