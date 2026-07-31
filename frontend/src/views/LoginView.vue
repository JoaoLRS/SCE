<template>
  <div class="min-vh-100 d-flex align-items-center justify-content-center bg-dark py-5 px-3 position-relative overflow-hidden">
    <!-- Decorative background elements -->
    <div class="position-absolute top-0 start-0 w-100 h-100 opacity-25 bg-gradient"></div>
    <div class="position-absolute rounded-circle bg-primary opacity-25 filter-blur" style="width: 400px; height: 400px; top: -100px; left: -100px;"></div>
    <div class="position-absolute rounded-circle bg-info opacity-25 filter-blur" style="width: 300px; height: 300px; bottom: -50px; right: -50px;"></div>

    <div class="card glass-card border-0 shadow-lg p-4 p-md-5 position-relative z-index-top" style="max-width: 450px; width: 100%;">
      <div class="text-center mb-4">
        <div class="d-inline-flex align-items-center justify-content-center bg-primary text-white rounded-circle mb-3" style="width: 60px; height: 60px;">
          <i class="bi bi-geo-alt-fill fs-2"></i>
        </div>
        <h4 class="fw-bold mb-1 text-dark">SCE Pernambuco</h4>
        <p class="text-muted small">Sistema de Consulta Eleitoral</p>
      </div>

      <div v-if="errorMessage" class="alert alert-danger alert-dismissible fade show small" role="alert">
        <i class="bi bi-exclamation-triangle-fill me-1"></i> {{ errorMessage }}
        <button type="button" class="btn-close" @click="errorMessage = ''"></button>
      </div>

      <form @submit.prevent="handleLogin">
        <!-- CPF -->
        <div class="mb-3">
          <label class="form-label small fw-semibold text-secondary">CPF do Usuário</label>
          <div class="input-group">
            <span class="input-group-text bg-light border-end-0 text-muted"><i class="bi bi-person"></i></span>
            <input 
              type="text" 
              v-model="cpf" 
              class="form-control border-start-0 ps-0" 
              placeholder="Digite apenas os números (ex: 00000000000)" 
              required
              maxlength="14"
            />
          </div>
        </div>

        <!-- Senha -->
        <div class="mb-4">
          <label class="form-label small fw-semibold text-secondary">Senha</label>
          <div class="input-group">
            <span class="input-group-text bg-light border-end-0 text-muted"><i class="bi bi-lock"></i></span>
            <input 
              type="password" 
              v-model="senha" 
              class="form-control border-start-0 ps-0" 
              placeholder="Sua senha de acesso" 
              required
            />
          </div>
        </div>

        <button 
          type="submit" 
          class="btn btn-primary w-100 py-2 fw-semibold d-flex align-items-center justify-content-center gap-2 shadow-sm"
          :disabled="loading"
        >
          <span v-if="loading" class="spinner-border spinner-border-sm" role="status"></span>
          <span>{{ loading ? 'Autenticando...' : 'Entrar no Sistema' }}</span>
        </button>
      </form>

      <div class="mt-4 pt-3 border-top text-center">
        <div class="badge bg-light text-dark border p-2 text-wrap w-100">
          <i class="bi bi-info-circle text-primary me-1"></i>
          Acesso padrão Admin: <strong>CPF: 00000000000</strong> | <strong>Senha: 1234</strong>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import authService from '../services/authService'

const router = useRouter()
const cpf = ref('00000000000')
const senha = ref('1234')
const loading = ref(false)
const errorMessage = ref('')

const handleLogin = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const cleanCpf = cpf.value.replace(/\D/g, '')
    await authService.login(cleanCpf, senha.value)
    router.push('/')
  } catch (error) {
    if (error.response && error.response.data) {
      errorMessage.value = typeof error.response.data === 'string' 
        ? error.response.data 
        : (error.response.data.message || 'CPF ou senha incorretos.')
    } else {
      errorMessage.value = 'Não foi possível conectar ao servidor backend.'
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.filter-blur {
  filter: blur(80px);
}
</style>
