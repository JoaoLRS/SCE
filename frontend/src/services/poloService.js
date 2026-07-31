import api from './api'

export default {
  async listar() {
    const response = await api.get('/polos')
    return response.data
  },

  async buscarPorNumero(numero) {
    const response = await api.get(`/polos/${numero}`)
    return response.data
  }
}
