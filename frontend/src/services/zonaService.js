import api from './api'

export default {
  async listar() {
    const response = await api.get('/zonas')
    return response.data
  },

  async buscarPorNumero(numero) {
    const response = await api.get(`/zonas/${numero}`)
    return response.data
  }
}
