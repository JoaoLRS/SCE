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
          <label class="form-label small fw-semibold">Estado</label>
          <select v-model="filtros.estado" class="form-select form-select-sm" disabled>
            <option value="PE">Pernambuco (PE)</option>
          </select>
        </div>

        <!-- Tipo de Pesquisa -->
        <div class="mb-3">
          <label class="form-label small fw-semibold">Tipo de Pesquisa</label>
          <select v-model="filtros.tipo" class="form-select form-select-sm">
            <option value="LOCAIS">Locais de Votação</option>
            <option value="POLOS">Polos-Sede</option>
            <option value="ZONAS">Zonas Eleitorais</option>
            <option value="SECOES">Seções Eleitorais</option>
          </select>
        </div>

        <!-- Município Select -->
        <div class="mb-3" v-if="municipios.length > 0">
          <label class="form-label small fw-semibold">Município</label>
          <select v-model="filtros.municipioId" class="form-select form-select-sm">
            <option value="">Todos os municípios</option>
            <option v-for="m in municipios" :key="m.codTse || m.id" :value="m.codTse || m.id">
              {{ m.nome }}
            </option>
          </select>
        </div>

        <!-- Busca por texto -->
        <div class="mb-3">
          <label class="form-label small fw-semibold">Termo de Busca</label>
          <input 
            type="text" 
            v-model="filtros.termo" 
            class="form-control form-control-sm" 
            placeholder="Nome, código, bairro ou endereço..." 
          />
        </div>

        <button type="submit" class="btn btn-primary btn-sm w-100 fw-semibold d-flex align-items-center justify-content-center gap-2">
          <i class="bi bi-search"></i> Aplicar Filtro
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted, ref } from 'vue'
import municipioService from '../services/municipioService'

const emit = defineEmits(['filtrar'])

const municipios = ref([])

const filtros = reactive({
  estado: 'PE',
  tipo: 'LOCAIS',
  municipioId: '',
  termo: ''
})

onMounted(async () => {
  try {
    const data = await municipioService.listar()
    municipios.value = data || []
  } catch (e) {
    // Ignore error if API is not populated yet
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
