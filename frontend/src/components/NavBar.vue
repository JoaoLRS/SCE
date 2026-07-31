<template>
  <nav class="navbar navbar-expand-lg navbar-dark bg-dark px-3 shadow-sm border-bottom border-secondary">
    <div class="container-fluid">
      <router-link class="navbar-brand d-flex align-items-center gap-2 fw-bold text-white" to="/">
        <i class="bi bi-geo-alt-fill text-primary"></i>
        <span>SCE <span class="badge bg-primary fs-7">PE</span></span>
      </router-link>

      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarContent">
        <span class="navbar-toggler-icon"></span>
      </button>

      <div class="collapse navbar-collapse" id="navbarContent">
        <ul class="navbar-nav me-auto mb-2 mb-lg-0">
          <li class="nav-item">
            <router-link class="nav-link" active-class="active fw-semibold" to="/">
              <i class="bi bi-map me-1"></i> Mapa Eleitoral
            </router-link>
          </li>
          <li v-if="isAdmin" class="nav-item">
            <router-link class="nav-link" active-class="active fw-semibold" to="/admin/importacao">
              <i class="bi bi-cloud-upload me-1"></i> Importação de Dados
            </router-link>
          </li>
          <li v-if="isAdmin" class="nav-item">
            <router-link class="nav-link" active-class="active fw-semibold" to="/admin/usuarios">
              <i class="bi bi-people me-1"></i> Gestão de Usuários
            </router-link>
          </li>
        </ul>

        <div class="d-flex align-items-center gap-3" v-if="currentUser">
          <div class="text-white text-end d-none d-md-block">
            <div class="fw-semibold text-truncate" style="max-width: 180px;">{{ currentUser.nome }}</div>
            <div class="small text-muted">CPF: {{ currentUser.cpf }} | {{ currentUser.estado || 'PE' }}</div>
          </div>
          <span class="badge bg-info text-dark" v-if="isAdmin">ADMIN</span>
          <button @click="handleLogout" class="btn btn-outline-danger btn-sm d-flex align-items-center gap-1">
            <i class="bi bi-box-arrow-right"></i> Sair
          </button>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import authService from '../services/authService'

const router = useRouter()
const currentUser = computed(() => authService.getCurrentUser())
const isAdmin = computed(() => authService.isAdmin())

const handleLogout = async () => {
  await authService.logout()
  router.push('/login')
}
</script>
