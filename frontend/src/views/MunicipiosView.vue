<template>
  <div class="container-fluid py-4 px-4">
    <!-- Header -->
    <div class="d-flex align-items-center justify-content-between mb-4">
      <div>
        <h4 class="fw-bold mb-1"><i class="bi bi-building text-primary me-2"></i>Consulta de Municípios</h4>
        <p class="text-muted small mb-0">Consulte os municípios do estado de Pernambuco, códigos TSE, polos e zonas de abrangência.</p>
      </div>
      <span class="badge bg-primary fs-6 px-3 py-2 shadow-sm">{{ municipios.length }} Municípios Cadastrados</span>
    </div>

    <!-- Search & Filter bar -->
    <div class="card border-0 shadow-sm rounded-3 mb-4">
      <div class="card-body p-3">
        <div class="row g-3">
          <div class="col-12 col-md-6">
            <div class="input-group">
              <span class="input-group-text bg-light text-muted"><i class="bi bi-search"></i></span>
              <input 
                ref="searchInput"
                type="text" 
                v-model="termoBusca" 
                class="form-control" 
                placeholder="Buscar por nome do município ou código TSE (ex: 25313)..." 
              />
            </div>
          </div>
          <div class="col-12 col-md-6 text-md-end">
            <button @click="resetBusca" class="btn btn-outline-secondary btn-sm">Limpar Busca</button>
          </div>
        </div>
      </div>
    </div>

    <div class="row g-4">
      <!-- Left Column: Table List -->
      <div class="col-12 col-lg-7">
        <TabelaDados :colunas="colunas" :items="municipiosFiltrados" :loading="loading" titulo="Municípios de Pernambuco">
          <template #col-codTse="{ item }">
            <span class="font-monospace fw-semibold text-primary">{{ item.codTse }}</span>
          </template>

          <template #col-numeroPolo="{ item }">
            <span class="badge bg-success" v-if="item.numeroPolo">Polo {{ item.numeroPolo }}</span>
            <span class="text-muted small" v-else>Sem Polo</span>
          </template>

          <template #acoes="{ item }">
            <button @click="selecionarMunicipio(item)" class="btn btn-sm btn-outline-primary px-3">
              <i class="bi bi-eye-fill me-1"></i> Detalhes
            </button>
          </template>
        </TabelaDados>
      </div>

      <!-- Right Column: Detail Card -->
      <div class="col-12 col-lg-5">
        <div class="card border-0 shadow-sm rounded-3 sticky-top" style="top: 20px;" v-if="municipioSelecionado">
          <div class="card-header bg-primary text-white py-3">
            <h5 class="card-title fw-bold mb-0"><i class="bi bi-geo-alt me-2"></i>{{ municipioSelecionado.nome || ('Município TSE ' + municipioSelecionado.codTse) }}</h5>
            <small class="opacity-75">Código TSE: {{ municipioSelecionado.codTse }}</small>
          </div>
          <div class="card-body p-4">
            <div class="mb-3 p-3 bg-light rounded-3">
              <div class="d-flex justify-content-between align-items-center">
                <span class="fw-semibold">Polo-Sede Vinculado:</span>
                <span class="badge bg-success fs-6" v-if="municipioSelecionado.numeroPolo">Polo {{ municipioSelecionado.numeroPolo }}</span>
                <span class="text-muted" v-else>Não informado</span>
              </div>
            </div>

            <!-- Zonas do Município -->
            <h6 class="fw-bold text-secondary mb-2"><i class="bi bi-compass me-1"></i>Zonas Eleitorais ({{ zonasDoMunicipio.length }})</h6>
            <div v-if="loadingDetalhes" class="spinner-border spinner-border-sm text-primary mb-3"></div>
            <div v-else-if="zonasDoMunicipio.length === 0" class="small text-muted mb-3">Nenhuma zona cadastrada.</div>
            <div v-else class="d-flex flex-wrap gap-2 mb-4">
              <span v-for="z in zonasDoMunicipio" :key="z.numero" class="badge bg-warning text-dark px-3 py-2 fs-7 shadow-sm">
                Zona {{ z.numero }} <span v-if="z.municipioSedeNome">(Sede: {{ z.municipioSedeNome }})</span>
              </span>
            </div>

            <!-- Locais de Votação -->
            <h6 class="fw-bold text-secondary mb-2"><i class="bi bi-geo-alt me-1"></i>Locais de Votação ({{ locaisDoMunicipio.length }})</h6>
            <div v-if="loadingDetalhes" class="spinner-border spinner-border-sm text-primary"></div>
            <div v-else-if="locaisDoMunicipio.length === 0" class="small text-muted">Nenhum local cadastrado para este município.</div>
            <div v-else class="list-group list-group-flush custom-select-scroll border rounded-3" style="max-height: 250px;">
              <div v-for="l in locaisDoMunicipio" :key="l.id" class="list-group-item list-group-item-action py-2 px-3">
                <div class="fw-semibold small text-primary">{{ l.nome }}</div>
                <div class="small text-muted">{{ l.bairro }} | {{ l.totalSecoes || 0 }} seções | {{ l.totalAptos || 0 }} aptos</div>
              </div>
            </div>
          </div>
        </div>

        <!-- Initial Placeholder Card -->
        <div v-else class="card border-0 shadow-sm rounded-3 text-center p-5 bg-white">
          <i class="bi bi-info-circle text-muted fs-1 mb-2"></i>
          <h6 class="fw-bold text-secondary">Selecione um Município</h6>
          <p class="small text-muted mb-0">Clique no botão "Detalhes" em qualquer município da lista para visualizar suas zonas eleitorais e locais de votação.</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import TabelaDados from '../components/TabelaDados.vue'
import municipioService from '../services/municipioService'

const route = useRoute()
const searchInput = ref(null)

const municipios = ref([])
const termoBusca = ref('')
const loading = ref(false)
const loadingDetalhes = ref(false)

const municipioSelecionado = ref(null)
const zonasDoMunicipio = ref([])
const locaisDoMunicipio = ref([])

const colunas = [
  { key: 'codTse', label: 'Código TSE' },
  { key: 'nome', label: 'Nome do Município' },
  { key: 'numeroPolo', label: 'Polo-Sede' }
]

const municipiosFiltrados = computed(() => {
  if (!termoBusca.value) return municipios.value
  const t = termoBusca.value.toLowerCase()
  return municipios.value.filter(m => 
    (m.nome && m.nome.toLowerCase().includes(t)) || 
    (m.codTse && String(m.codTse).includes(t))
  )
})

const carregarMunicipios = async () => {
  loading.value = true
  try {
    const data = await municipioService.listar()
    municipios.value = (data || []).sort((a, b) => (a.nome || '').localeCompare(b.nome || '', 'pt-BR'))
    
    // Auto select first or requested focus
    if (route.query.focus === 'zonas' && municipios.value.length > 0) {
      const recife = municipios.value.find(m => m.codTse === 25313) || municipios.value[0]
      selecionarMunicipio(recife)
    } else if (route.query.focus === 'codigo' && searchInput.value) {
      setTimeout(() => searchInput.value.focus(), 100)
    }
  } catch (e) {
    console.error('Erro ao carregar municípios:', e)
  } finally {
    loading.value = false
  }
}

const selecionarMunicipio = async (m) => {
  municipioSelecionado.value = m
  loadingDetalhes.value = true
  try {
    const [zonas, locais] = await Promise.all([
      municipioService.buscarZonas(m.codTse).catch(() => []),
      municipioService.buscarLocais(m.codTse).catch(() => [])
    ])
    zonasDoMunicipio.value = zonas || []
    locaisDoMunicipio.value = locais || []
  } catch (e) {
    console.error('Erro ao carregar detalhes do município:', e)
  } finally {
    loadingDetalhes.value = false
  }
}

const resetBusca = () => {
  termoBusca.value = ''
}

watch(() => route.query.focus, (newFocus) => {
  if (newFocus === 'codigo' && searchInput.value) {
    searchInput.value.focus()
  } else if (newFocus === 'zonas' && municipios.value.length > 0) {
    const recife = municipios.value.find(m => m.codTse === 25313) || municipios.value[0]
    selecionarMunicipio(recife)
  }
})

onMounted(() => {
  carregarMunicipios()
})
</script>
