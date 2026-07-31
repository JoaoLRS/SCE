import api from './api'

export default {
  async listar() {
    const response = await api.get('/polos')
    return response.data
  },

  async buscarPorNumero(numero) {
    const response = await api.get(`/polos/${numero}`)
    return response.data
  },

  async buscarMunicipios(numero) {
    const response = await api.get(`/polos/${numero}/municipios`)
    return response.data
  },

  async buscarPorMunicipio(codTse) {
    const response = await api.get(`/polos/por-municipio/${codTse}`)
    return response.data
  },

  async buscarPorZona(numeroZona) {
    const response = await api.get(`/polos/por-zona/${numeroZona}`)
    return response.data
  }
}
