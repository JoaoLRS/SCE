<template>
  <div class="container-fluid py-4 px-4">
    <!-- Header -->
    <div class="d-flex align-items-center justify-content-between mb-4">
      <div>
        <h4 class="fw-bold mb-1"><i class="bi bi-diagram-3 text-success me-2"></i>Consulta de Polos-Sede</h4>
        <p class="text-muted small mb-0">Consulte os Polos Eleitorais de Pernambuco, municípios sede e abrangência regional.</p>
      </div>
      <span class="badge bg-success fs-6 px-3 py-2 shadow-sm">{{ polos.length }} Polos-Sede</span>
    </div>

    <!-- Quick Search Tools Card (CEPE Feature) -->
    <div class="row g-3 mb-4">
      <div class="col-12 col-md-6">
        <div class="card border-0 shadow-sm rounded-3 bg-light">
          <div class="card-body p-3">
            <h6 class="fw-bold mb-2 text-dark"><i class="bi bi-search me-1 text-primary"></i>Consultar Polo por Município</h6>
            <div class="d-flex gap-2">
              <select v-model="municipioBuscaPolo" class="form-select form-select-sm">
                <option value="">Selecione um município...</option>
                <option v-for="m in municipios" :key="m.codTse" :value="m.codTse">{{ m.nome }}</option>
              </select>
              <button @click="buscarPoloDoMunicipio" class="btn btn-primary btn-sm px-3" :disabled="!municipioBuscaPolo">Consultar</button>
            </div>
            <div v-if="resultadoPoloMunicipio" class="mt-2 small alert alert-success p-2 mb-0">
              <i class="bi bi-check-circle-fill me-1"></i> O município pertence ao <strong>Polo {{ resultadoPoloMunicipio.numero }}</strong> (Sede: {{ resultadoPoloMunicipio.municipioSede || resultadoPoloMunicipio.municipioSedeNome || 'PE' }})
            </div>
          </div>
        </div>
      </div>

      <div class="col-12 col-md-6">
        <div class="card border-0 shadow-sm rounded-3 bg-light">
          <div class="card-body p-3">
            <h6 class="fw-bold mb-2 text-dark"><i class="bi bi-search me-1 text-warning"></i>Consultar Polo por Zona Eleitoral</h6>
            <div class="d-flex gap-2">
              <select v-model="zonaBuscaPolo" class="form-select form-select-sm">
                <option value="">Selecione uma zona...</option>
                <option v-for="z in zonas" :key="z.numero" :value="z.numero">Zona {{ z.numero }}</option>
              </select>
              <button @click="buscarPoloDaZona" class="btn btn-warning text-dark btn-sm px-3 fw-semibold" :disabled="!zonaBuscaPolo">Consultar</button>
            </div>
            <div v-if="resultadoPoloZona" class="mt-2 small alert alert-warning p-2 mb-0">
              <i class="bi bi-check-circle-fill me-1"></i> A Zona pertence ao <strong>Polo {{ resultadoPoloZona.numero }}</strong> (Sede: {{ resultadoPoloZona.municipioSede || resultadoPoloZona.municipioSedeNome || 'PE' }})
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Polos Grid Cards -->
    <div class="row g-4">
      <div v-if="loading" class="col-12 text-center py-5 text-muted">
        <div class="spinner-border text-success mb-2" role="status"></div>
        <div>Carregando polos-sede...</div>
      </div>

      <div v-else-if="polos.length === 0" class="col-12 text-center py-5 text-muted">
        Nenhum polo-sede encontrado. Importe os arquivos CSV no painel de administração.
      </div>

      <div v-else v-for="polo in polos" :key="polo.numero" class="col-12 col-md-6 col-lg-4">
        <div class="card border-0 shadow-sm rounded-3 h-100 card-polo-hover">
          <div class="card-header bg-white border-bottom border-light py-3 d-flex align-items-center justify-content-between">
            <h5 class="fw-bold mb-0 text-success"><i class="bi bi-diagram-3 me-2"></i>Polo {{ polo.numero }}</h5>
            <span class="badge bg-success">Sede: {{ polo.municipioSede || polo.municipioSedeNome || 'PE' }}</span>
          </div>
          <div class="card-body">
            <div class="mb-3">
              <span class="small text-muted d-block mb-1">Municípios Abrangidos:</span>
              <div class="d-flex flex-wrap gap-1">
                <span v-for="m in polo.municipios" :key="m.codTse || m.id" class="badge bg-light text-dark border">
                  {{ m.nome }}
                </span>
                <span v-if="!polo.municipios || polo.municipios.length === 0" class="small text-muted">Nenhum cadastrado</span>
              </div>
            </div>

            <div class="border-top pt-2 mt-3 d-flex justify-content-between text-muted small">
              <span>Total de Municípios: <strong>{{ polo.municipios ? polo.municipios.length : 0 }}</strong></span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import poloService from '../services/poloService'
import municipioService from '../services/municipioService'
import zonaService from '../services/zonaService'

const polos = ref([])
const municipios = ref([])
const zonas = ref([])

const loading = ref(false)
const municipioBuscaPolo = ref('')
const zonaBuscaPolo = ref('')

const resultadoPoloMunicipio = ref(null)
const resultadoPoloZona = ref(null)

const carregarDados = async () => {
  loading.value = true
  try {
    const [polosRes, munRes, zonasRes] = await Promise.all([
      poloService.listar().catch(() => []),
      municipioService.listar().catch(() => []),
      zonaService.listar().catch(() => [])
    ])
    polos.value = (polosRes || []).sort((a, b) => a.numero - b.numero)
    municipios.value = (munRes || []).filter(m => m.nome).sort((a, b) => (a.nome || '').localeCompare(b.nome || '', 'pt-BR'))
    zonas.value = zonasRes || []

    // Fetch municipalities list for each polo if needed
    for (const polo of polos.value) {
      if (!polo.municipios || polo.municipios.length === 0) {
        try {
          const mList = await poloService.buscarMunicipios(polo.numero)
          polo.municipios = mList || []
        } catch (e) {
          polo.municipios = []
        }
      }
    }
  } catch (e) {
    console.error('Erro ao carregar polos:', e)
  } finally {
    loading.value = false
  }
}

const buscarPoloDoMunicipio = async () => {
  if (!municipioBuscaPolo.value) return
  resultadoPoloMunicipio.value = null
  try {
    const res = await poloService.buscarPorMunicipio(municipioBuscaPolo.value)
    resultadoPoloMunicipio.value = res
  } catch (e) {
    alert('Não foi possível localizar o polo deste município.')
  }
}

const buscarPoloDaZona = async () => {
  if (!zonaBuscaPolo.value) return
  resultadoPoloZona.value = null
  try {
    const res = await poloService.buscarPorZona(zonaBuscaPolo.value)
    resultadoPoloZona.value = res
  } catch (e) {
    alert('Não foi possível localizar o polo desta zona.')
  }
}

onMounted(() => {
  carregarDados()
})
</script>

<style scoped>
.card-polo-hover {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.card-polo-hover:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 20px rgba(0,0,0,0.08) !important;
}
</style>
