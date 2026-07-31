import api from './api'

export default {
  async listar() {
    const response = await api.get('/municipios')
    return response.data
  },

  async buscarPorId(id) {
    const response = await api.get(`/municipios/${id}`)
    return response.data
  },

  async buscarZonas(codTse) {
    const response = await api.get(`/municipios/${codTse}/zonas`)
    return response.data
  },

  async buscarSecoes(codTse) {
    const response = await api.get(`/municipios/${codTse}/secoes`)
    return response.data
  },

  async buscarLocais(codTse) {
    const response = await api.get(`/municipios/${codTse}/locais`)
    return response.data
  }
}
