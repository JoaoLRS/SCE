<template>
  <div class="container-fluid py-3 px-4 h-100">
    <!-- Header Banner -->
    <div class="row mb-3">
      <div class="col-12">
        <div class="card border-0 bg-primary text-white shadow-sm rounded-3">
          <div class="card-body p-3 d-flex align-items-center justify-content-between flex-wrap gap-2">
            <div>
              <h5 class="mb-0 fw-bold"><i class="bi bi-geo-alt me-2"></i>Consulta Eleitoral — Estado de Pernambuco</h5>
              <small class="opacity-75">Navegue pelo mapa, consulte locais de votação, polos-sede e zonas eleitorais.</small>
            </div>
            <div class="d-flex align-items-center gap-2">
              <span class="badge bg-white text-primary px-3 py-2 fw-semibold shadow-sm">
                <i class="bi bi-pin-map me-1"></i> Estado: Pernambuco (PE)
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Main Content: Map + Sidebar Filters -->
    <div class="row g-3">
      <!-- Sidebar Filters -->
      <div class="col-12 col-lg-3">
        <FiltroMapa @filtrar="carregarDados" />

        <!-- Summary Stat Box -->
        <div class="card border-0 shadow-sm rounded-3 mt-3">
          <div class="card-body">
            <h6 class="fw-bold mb-3 text-secondary">Resumo do Filtro</h6>
            <div class="d-flex justify-content-between align-items-center mb-2">
              <span class="small text-muted">Locais Exibidos:</span>
              <span class="badge bg-primary rounded-pill">{{ locais.length }}</span>
            </div>
            <div class="d-flex justify-content-between align-items-center mb-2">
              <span class="small text-muted">Polos:</span>
              <span class="badge bg-success rounded-pill">{{ polos.length }}</span>
            </div>
            <div class="d-flex justify-content-between align-items-center mb-2">
              <span class="small text-muted">Zonas Eleitorais:</span>
              <span class="badge bg-warning text-dark rounded-pill">{{ zonas.length }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Map Container -->
      <div class="col-12 col-lg-9">
        <div class="card border-0 shadow-sm rounded-3 overflow-hidden h-100" style="min-height: 600px;">
          <div class="card-body p-0 position-relative h-100">
            <MapaEleitoral 
              :locais="locais" 
              :polos="polos" 
              :zonas="zonas" 
              :tipoFiltro="tipoFiltro"
              :loading="loading" 
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import MapaEleitoral from '../components/MapaEleitoral.vue'
import FiltroMapa from '../components/FiltroMapa.vue'
import localService from '../services/localService'
import poloService from '../services/poloService'
import zonaService from '../services/zonaService'

const locais = ref([])
const polos = ref([])
const zonas = ref([])
const tipoFiltro = ref('LOCAIS')
const loading = ref(false)

const carregarDados = async (filtros = {}) => {
  loading.value = true
  if (filtros.tipo) {
    tipoFiltro.value = filtros.tipo
  }

  try {
    const params = {}
    if (filtros.municipioId) params.municipioId = filtros.municipioId
    if (filtros.termo) params.termo = filtros.termo

    const [locaisRes, polosRes, zonasRes] = await Promise.allSettled([
      localService.listar(params),
      poloService.listar(),
      zonaService.listar()
    ])

    locais.value = locaisRes.status === 'fulfilled' ? (locaisRes.value || []) : []
    polos.value = polosRes.status === 'fulfilled' ? (polosRes.value || []) : []
    zonas.value = zonasRes.status === 'fulfilled' ? (zonasRes.value || []) : []
  } catch (e) {
    console.error('Erro ao carregar dados do mapa:', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  carregarDados()
})
</script>
