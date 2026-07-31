<template>
  <div class="container py-4">
    <!-- Admin Header -->
    <div class="card border-0 bg-dark text-white shadow-sm rounded-3 mb-4">
      <div class="card-body p-4 d-flex align-items-center justify-content-between flex-wrap gap-3">
        <div>
          <h4 class="fw-bold mb-1"><i class="bi bi-shield-lock-fill text-warning me-2"></i>Painel do Administrador</h4>
          <p class="text-muted mb-0 small">Gerencie a carga de dados eleitorais e os usuários com acesso ao sistema.</p>
        </div>
        <div class="d-flex gap-2">
          <router-link to="/admin/importacao" class="btn btn-outline-light btn-sm" active-class="btn-primary text-white border-primary">
            <i class="bi bi-cloud-upload me-1"></i> Carga de Dados
          </router-link>
          <router-link to="/admin/usuarios" class="btn btn-outline-light btn-sm" active-class="btn-primary text-white border-primary">
            <i class="bi bi-people me-1"></i> Usuários
          </router-link>
        </div>
      </div>
    </div>

    <!-- Admin Subviews -->
    <router-view />
  </div>
</template>

<script setup>
</script>
