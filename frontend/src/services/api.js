import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_URL || '/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  },
  withCredentials: true
})

// Request interceptor to attach authentication info if stored in localStorage
api.interceptors.request.use((config) => {
  const userStr = localStorage.getItem('sce_user')
  if (userStr) {
    try {
      const user = JSON.parse(userStr)
      if (user && user.cpf) {
        // Pass CPF header for stateless session simulation or auth tracing if backend uses it
        config.headers['X-User-CPF'] = user.cpf
      }
    } catch (e) {
      // ignore parse error
    }
  }
  return config;
}, (error) => {
  return Promise.reject(error);
})

// Response interceptor for handling 401 unauthenticated requests
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('sce_user')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

export default api
