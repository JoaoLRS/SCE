<template>
  <div class="container-fluid py-4 px-4">
    <!-- Header -->
    <div class="d-flex align-items-center justify-content-between mb-4">
      <div>
        <h4 class="fw-bold mb-1"><i class="bi bi-box-seam text-danger me-2"></i>Consulta de Seções Eleitorais</h4>
        <p class="text-muted small mb-0">Consulte as Seções Eleitorais de Pernambuco, zonas, municípios e eleitores aptos.</p>
      </div>
      <span class="badge bg-danger fs-6 px-3 py-2 shadow-sm">Seções Eleitorais</span>
    </div>

    <!-- Filter Bar -->
    <div class="card border-0 shadow-sm rounded-3 mb-4">
      <div class="card-body p-3">
        <div class="row g-3 align-items-center">
          <div class="col-12 col-md-5">
            <select v-model="filtroMunicipio" @change="carregarSecoes(0)" class="form-select form-select-sm">
              <option value="">Todos os municípios</option>
              <option v-for="m in municipios" :key="m.codTse" :value="m.codTse">{{ m.nome }}</option>
            </select>
          </div>
          <div class="col-12 col-md-4">
            <select v-model="filtroZona" @change="carregarSecoes(0)" class="form-select form-select-sm">
              <option value="">Todas as Zonas Eleitorais</option>
              <option v-for="z in zonas" :key="z.numero" :value="z.numero">Zona {{ z.numero }} (Sede: {{ z.municipioSede || 'N/A' }})</option>
            </select>
          </div>
          <div class="col-12 col-md-3 text-md-end">
            <button @click="limparFiltros" class="btn btn-outline-secondary btn-sm w-100">Limpar Filtros</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Table -->
    <div class="card border-0 shadow-sm rounded-3">
      <div class="card-body p-0">
        <TabelaDados :colunas="colunas" :items="secoes" :loading="loading" titulo="Listagem de Seções Eleitorais">
          <template #col-numero="{ item }">
            <span class="badge bg-danger fw-bold px-3 py-1 fs-7">Seção {{ item.numero }}</span>
          </template>

          <template #col-zonaNumero="{ item }">
            <span class="badge bg-warning text-dark fw-semibold" v-if="item.zonaNumero">Zona {{ item.zonaNumero }}</span>
            <span class="text-muted small" v-else>N/A</span>
          </template>

          <template #col-poloNumero="{ item }">
            <span class="badge bg-success" v-if="item.poloNumero">Polo {{ item.poloNumero }}</span>
            <span class="text-muted small" v-else>N/A</span>
          </template>

          <template #col-aptos="{ item }">
            <span class="fw-bold text-primary">{{ item.aptos || 0 }} eleitores</span>
          </template>
        </TabelaDados>

        <!-- Pagination Controls -->
        <div class="d-flex align-items-center justify-content-between p-3 border-top bg-light" v-if="totalPages > 1">
          <span class="small text-muted">Página <strong>{{ currentPage + 1 }}</strong> de <strong>{{ totalPages }}</strong></span>
          <div class="d-flex gap-2">
            <button @click="carregarSecoes(currentPage - 1)" :disabled="currentPage === 0" class="btn btn-outline-primary btn-sm">
              <i class="bi bi-chevron-left me-1"></i> Anterior
            </button>
            <button @click="carregarSecoes(currentPage + 1)" :disabled="currentPage + 1 >= totalPages" class="btn btn-outline-primary btn-sm">
              Próxima <i class="bi bi-chevron-right ms-1"></i>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import TabelaDados from '../components/TabelaDados.vue'
import secaoService from '../services/secaoService'
import municipioService from '../services/municipioService'
import zonaService from '../services/zonaService'

const secoes = ref([])
const municipios = ref([])
const zonas = ref([])

const filtroMunicipio = ref('')
const filtroZona = ref('')

const loading = ref(false)
const currentPage = ref(0)
const totalPages = ref(1)

const colunas = [
  { key: 'numero', label: 'Número da Seção' },
  { key: 'municipioNome', label: 'Município' },
  { key: 'zonaNumero', label: 'Zona Eleitoral' },
  { key: 'poloNumero', label: 'Polo' },
  { key: 'aptos', label: 'Eleitores Aptos' }
]

const carregarSecoes = async (page = 0) => {
  loading.value = true
  currentPage.value = page
  try {
    const params = { page, size: 15 }
    if (filtroMunicipio.value) params.municipioId = filtroMunicipio.value
    if (filtroZona.value) params.zonaNumero = filtroZona.value

    const data = await secaoService.listar(params)
    if (data && data.content) {
      secoes.value = data.content
      totalPages.value = data.totalPages || 1
    } else {
      secoes.value = Array.isArray(data) ? data : []
      totalPages.value = 1
    }
  } catch (e) {
    console.error('Erro ao carregar seções:', e)
  } finally {
    loading.value = false
  }
}

const carregarAuxiliares = async () => {
  try {
    const [munRes, zonasRes] = await Promise.all([
      municipioService.listar().catch(() => []),
      zonaService.listar().catch(() => [])
    ])
    municipios.value = (munRes || []).sort((a, b) => (a.nome || '').localeCompare(b.nome || '', 'pt-BR'))
    zonas.value = zonasRes || []
  } catch (e) {
    console.error('Erro ao carregar filtros auxiliares:', e)
  }
}

const limparFiltros = () => {
  filtroMunicipio.value = ''
  filtroZona.value = ''
  carregarSecoes(0)
}

onMounted(() => {
  carregarAuxiliares()
  carregarSecoes(0)
})
</script>
