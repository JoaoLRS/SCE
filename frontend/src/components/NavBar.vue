<template>
  <nav class="navbar navbar-expand-lg navbar-dark bg-dark px-3 shadow-sm border-bottom border-secondary">
    <div class="container-fluid">
      <router-link class="navbar-brand d-flex align-items-center gap-2 fw-bold text-white me-4" to="/">
        <i class="bi bi-geo-alt-fill text-primary"></i>
        <span>SCE <span class="badge bg-primary fs-7">PE</span></span>
      </router-link>

      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarContent">
        <span class="navbar-toggler-icon"></span>
      </button>

      <div class="collapse navbar-collapse" id="navbarContent">
        <ul class="navbar-nav me-auto mb-2 mb-lg-0 gap-1">
          <!-- 1. Mapa Eleitoral -->
          <li class="nav-item">
            <router-link class="nav-link px-2" active-class="active fw-bold text-primary" to="/">
              <i class="bi bi-map me-1"></i> Mapa Eleitoral
            </router-link>
          </li>

          <!-- 2. Dropdown Município -->
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle px-2" href="#" id="dropMunicipio" role="button" data-bs-toggle="dropdown" aria-expanded="false">
              <i class="bi bi-building me-1"></i> Município
            </a>
            <ul class="dropdown-menu shadow" aria-labelledby="dropMunicipio">
              <li>
                <router-link class="dropdown-item" to="/municipios">
                  <i class="bi bi-list-ul me-2 text-primary"></i>Listar Municípios
                </router-link>
              </li>
              <li>
                <router-link class="dropdown-item" to="/municipios?focus=codigo">
                  <i class="bi bi-search me-2 text-primary"></i>Consultar Município por Código
                </router-link>
              </li>
              <li>
                <router-link class="dropdown-item" to="/municipios?focus=zonas">
                  <i class="bi bi-geo me-2 text-primary"></i>Consultar Zona / Seção do Município
                </router-link>
              </li>
            </ul>
          </li>

          <!-- 3. Dropdown Zona Eleitoral -->
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle px-2" href="#" id="dropZona" role="button" data-bs-toggle="dropdown" aria-expanded="false">
              <i class="bi bi-compass me-1"></i> Zona Eleitoral
            </a>
            <ul class="dropdown-menu shadow" aria-labelledby="dropZona">
              <li>
                <router-link class="dropdown-item" to="/zonas">
                  <i class="bi bi-compass-fill me-2 text-warning"></i>Consultar Zona por Número
                </router-link>
              </li>
              <li>
                <router-link class="dropdown-item" to="/secoes">
                  <i class="bi bi-box-seam me-2 text-danger"></i>Consultar Seção por Zona
                </router-link>
              </li>
            </ul>
          </li>

          <!-- 4. Dropdown Polo -->
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle px-2" href="#" id="dropPolo" role="button" data-bs-toggle="dropdown" aria-expanded="false">
              <i class="bi bi-diagram-3 me-1"></i> Polo
            </a>
            <ul class="dropdown-menu shadow" aria-labelledby="dropPolo">
              <li>
                <router-link class="dropdown-item" to="/polos">
                  <i class="bi bi-diagram-3-fill me-2 text-success"></i>Consultar Detalhes do Polo
                </router-link>
              </li>
              <li>
                <router-link class="dropdown-item" to="/polos?focus=municipio">
                  <i class="bi bi-building-check me-2 text-success"></i>Polo de um Município
                </router-link>
              </li>
              <li>
                <router-link class="dropdown-item" to="/polos?focus=zona">
                  <i class="bi bi-compass me-2 text-success"></i>Polo de uma Zona
                </router-link>
              </li>
            </ul>
          </li>

          <!-- 5. Admin Actions -->
          <li v-if="isAdmin" class="nav-item dropdown">
            <a class="nav-link dropdown-toggle px-2 text-warning" href="#" id="dropAdmin" role="button" data-bs-toggle="dropdown" aria-expanded="false">
              <i class="bi bi-shield-lock me-1"></i> Administração
            </a>
            <ul class="dropdown-menu shadow" aria-labelledby="dropAdmin">
              <li>
                <router-link class="dropdown-item text-dark" to="/admin/importacao">
                  <i class="bi bi-cloud-upload me-2 text-warning"></i>Carga de Dados (CSVs/JSON)
                </router-link>
              </li>
              <li>
                <router-link class="dropdown-item text-dark" to="/admin/usuarios">
                  <i class="bi bi-people me-2 text-warning"></i>Gestão de Usuários
                </router-link>
              </li>
            </ul>
          </li>
        </ul>

        <div class="d-flex align-items-center gap-3 ms-auto" v-if="currentUser">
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
