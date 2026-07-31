import api from './api'

export default {
  async importarPolos(file) {
    const formData = new FormData()
    formData.append('file', file)
    const response = await api.post('/importacao/polos', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    return response.data
  },

  async importarZonas(file) {
    const formData = new FormData()
    formData.append('file', file)
    const response = await api.post('/importacao/zonas', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    return response.data
  },

  async importarSecoes(file) {
    const formData = new FormData()
    formData.append('file', file)
    const response = await api.post('/importacao/secoes', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    return response.data
  },

  async importarLocais(file) {
    const formData = new FormData()
    formData.append('file', file)
    const response = await api.post('/importacao/locais', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    return response.data
  }
}
