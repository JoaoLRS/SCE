import api from './api'

export default {
  async listar() {
    const response = await api.get('/zonas')
    return response.data
  },

  async buscarPorNumero(numero) {
    const response = await api.get(`/zonas/${numero}`)
    return response.data
  },

  async buscarMunicipios(numero) {
    const response = await api.get(`/zonas/${numero}/municipios`)
    return response.data
  },

  async buscarSecoes(numero) {
    const response = await api.get(`/zonas/${numero}/secoes`)
    return response.data
  },

  async buscarLocais(numero) {
    const response = await api.get(`/zonas/${numero}/locais`)
    return response.data
  }
}
