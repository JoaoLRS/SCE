<template>
  <div class="container-fluid py-4 px-4">
    <!-- Header -->
    <div class="d-flex align-items-center justify-content-between mb-4">
      <div>
        <h4 class="fw-bold mb-1"><i class="bi bi-compass text-warning me-2"></i>Consulta de Zonas Eleitorais</h4>
        <p class="text-muted small mb-0">Consulte as Zonas Eleitorais de Pernambuco, município sede e jurisdição de municípios.</p>
      </div>
      <span class="badge bg-warning text-dark fs-6 px-3 py-2 shadow-sm">{{ zonas.length }} Zonas Eleitorais</span>
    </div>

    <!-- Search Bar -->
    <div class="card border-0 shadow-sm rounded-3 mb-4">
      <div class="card-body p-3">
        <div class="row g-3">
          <div class="col-12 col-md-6">
            <div class="input-group">
              <span class="input-group-text bg-light text-muted"><i class="bi bi-search"></i></span>
              <input 
                type="text" 
                v-model="termoBusca" 
                class="form-control" 
                placeholder="Buscar por número da zona ou município sede..." 
              />
            </div>
          </div>
          <div class="col-12 col-md-6 text-md-end">
            <button @click="termoBusca = ''" class="btn btn-outline-secondary btn-sm">Limpar Busca</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Zonas Table and Details Panel -->
    <div class="row g-4">
      <div class="col-12 col-lg-7">
        <TabelaDados :colunas="colunas" :items="zonasFiltradas" :loading="loading" titulo="Zonas Eleitorais Cadastradas">
          <template #col-numero="{ item }">
            <span class="badge bg-warning text-dark fw-bold px-3 py-1 fs-7">Zona {{ item.numero }}</span>
          </template>

          <template #col-municipioSede="{ item }">
            <span class="fw-semibold text-dark">{{ item.municipioSede || item.municipioSedeNome || 'PE' }}</span>
          </template>

          <template #acoes="{ item }">
            <button @click="selecionarZona(item)" class="btn btn-sm btn-outline-warning text-dark px-3 fw-semibold">
              <i class="bi bi-eye-fill me-1"></i> Detalhes
            </button>
          </template>
        </TabelaDados>
      </div>

      <!-- Right Column: Zona Details -->
      <div class="col-12 col-lg-5">
        <div class="card border-0 shadow-sm rounded-3 sticky-top" style="top: 20px;" v-if="zonaSelecionada">
          <div class="card-header bg-warning text-dark py-3">
            <h5 class="card-title fw-bold mb-0"><i class="bi bi-compass me-2"></i>Zona Eleitoral {{ zonaSelecionada.numero }}</h5>
            <small class="opacity-75">Município Sede: {{ zonaSelecionada.municipioSede || zonaSelecionada.municipioSedeNome || 'PE' }}</small>
          </div>
          <div class="card-body p-4">
            <!-- Locais da Zona -->
            <h6 class="fw-bold text-secondary mb-2"><i class="bi bi-geo-alt me-1"></i>Locais de Votação ({{ locaisDaZona.length }})</h6>
            <div v-if="loadingDetalhes" class="spinner-border spinner-border-sm text-warning"></div>
            <div v-else-if="locaisDaZona.length === 0" class="small text-muted mb-3">Nenhum local vinculado a esta zona.</div>
            <div v-else class="list-group list-group-flush custom-select-scroll border rounded-3 mb-4" style="max-height: 250px;">
              <div v-for="l in locaisDaZona" :key="l.id" class="list-group-item py-2 px-3">
                <div class="fw-semibold small text-primary">{{ l.nome }}</div>
                <div class="small text-muted">{{ l.bairro }} | {{ l.totalSecoes || l.secoesCount || 0 }} seções | {{ l.totalAptos || 0 }} aptos</div>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="card border-0 shadow-sm rounded-3 text-center p-5 bg-white">
          <i class="bi bi-info-circle text-muted fs-1 mb-2"></i>
          <h6 class="fw-bold text-secondary">Selecione uma Zona Eleitoral</h6>
          <p class="small text-muted mb-0">Clique em "Detalhes" em qualquer Zona da lista para ver seus locais de votação e jurisdição.</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import TabelaDados from '../components/TabelaDados.vue'
import zonaService from '../services/zonaService'

const zonas = ref([])
const termoBusca = ref('')
const loading = ref(false)
const loadingDetalhes = ref(false)

const zonaSelecionada = ref(null)
const locaisDaZona = ref([])

const colunas = [
  { key: 'numero', label: 'Zona Eleitoral' },
  { key: 'municipioSede', label: 'Município Sede' }
]

const zonasFiltradas = computed(() => {
  if (!termoBusca.value) return zonas.value
  const t = termoBusca.value.toLowerCase()
  return zonas.value.filter(z => 
    String(z.numero).includes(t) || 
    (z.municipioSede && z.municipioSede.toLowerCase().includes(t)) ||
    (z.municipioSedeNome && z.municipioSedeNome.toLowerCase().includes(t))
  )
})

const carregarZonas = async () => {
  loading.value = true
  try {
    const data = await zonaService.listar()
    zonas.value = (data || []).sort((a, b) => a.numero - b.numero)
  } catch (e) {
    console.error('Erro ao carregar zonas:', e)
  } finally {
    loading.value = false
  }
}

const selecionarZona = async (z) => {
  zonaSelecionada.value = z
  loadingDetalhes.value = true
  try {
    const locais = await zonaService.buscarLocais(z.numero).catch(() => [])
    locaisDaZona.value = locais || []
  } catch (e) {
    console.error('Erro ao carregar detalhes da zona:', e)
  } finally {
    loadingDetalhes.value = false
  }
}

onMounted(() => {
  carregarZonas()
})
</script>
