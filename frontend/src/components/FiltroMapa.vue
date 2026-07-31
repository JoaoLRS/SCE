<template>
  <div class="card border-0 shadow-sm rounded-3">
    <div class="card-header bg-white border-bottom border-light fw-bold py-3 d-flex align-items-center justify-content-between">
      <span><i class="bi bi-funnel text-primary me-2"></i>Filtros de Pesquisa</span>
      <button @click="resetFiltros" class="btn btn-link btn-sm text-decoration-none text-muted p-0">Limpar</button>
    </div>
    <div class="card-body">
      <form @submit.prevent="aplicarFiltros">
        <!-- Estado -->
        <div class="mb-3">
          <label class="form-label small fw-semibold text-secondary">Estado</label>
          <select v-model="filtros.estado" class="form-select form-select-sm bg-light" disabled>
            <option value="PE">Pernambuco (PE)</option>
          </select>
        </div>

        <!-- Tipo de Pesquisa -->
        <div class="mb-3">
          <label class="form-label small fw-semibold text-secondary">Tipo de Pesquisa</label>
          <select v-model="filtros.tipo" @change="aplicarFiltros" class="form-select form-select-sm fw-semibold">
            <option value="LOCAIS">📍 Locais de Votação</option>
            <option value="POLOS">🏛️ Polos-Sede</option>
            <option value="ZONAS">🗳️ Zonas Eleitorais</option>
            <option value="SECOES">📋 Seções Eleitorais</option>
          </select>
        </div>

        <!-- Município Select -->
        <div class="mb-3">
          <label class="form-label small fw-semibold text-secondary">Município</label>
          <select v-model="filtros.municipioId" @change="aplicarFiltros" class="form-select form-select-sm">
            <option value="">Todos os municípios (Pernambuco)</option>
            <option v-for="m in municipiosOrdenados" :key="m.codTse || m.id" :value="m.codTse || m.id">
              {{ m.nome }}
            </option>
          </select>
        </div>

        <!-- Busca por texto -->
        <div class="mb-3">
          <label class="form-label small fw-semibold text-secondary">Termo de Busca</label>
          <div class="input-group input-group-sm">
            <span class="input-group-text bg-light text-muted"><i class="bi bi-search"></i></span>
            <input 
              type="text" 
              v-model="filtros.termo" 
              @keyup.enter="aplicarFiltros"
              class="form-control" 
              placeholder="Nome, código, bairro..." 
            />
          </div>
        </div>

        <button type="submit" class="btn btn-primary btn-sm w-100 fw-semibold d-flex align-items-center justify-content-center gap-2 shadow-sm">
          <i class="bi bi-funnel-fill"></i> Aplicar Filtro
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted, ref, computed } from 'vue'
import municipioService from '../services/municipioService'

const emit = defineEmits(['filtrar'])

const municipios = ref([])

const filtros = reactive({
  estado: 'PE',
  tipo: 'LOCAIS',
  municipioId: '',
  termo: ''
})

const municipiosOrdenados = computed(() => {
  return [...municipios.value]
    .filter(m => m && m.nome && m.nome.trim() !== '')
    .sort((a, b) => (a.nome || '').localeCompare(b.nome || '', 'pt-BR'))
})

onMounted(async () => {
  try {
    const data = await municipioService.listar()
    municipios.value = data || []
  } catch (e) {
    console.error('Erro ao carregar lista de municípios para filtro:', e)
  }
})

const aplicarFiltros = () => {
  emit('filtrar', { ...filtros })
}

const resetFiltros = () => {
  filtros.estado = 'PE'
  filtros.tipo = 'LOCAIS'
  filtros.municipioId = ''
  filtros.termo = ''
  aplicarFiltros()
}
</script>
