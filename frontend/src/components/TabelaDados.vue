<template>
  <div class="card border-0 shadow-sm rounded-3">
    <div class="card-header bg-white border-bottom border-light py-3 d-flex align-items-center justify-content-between">
      <h6 class="mb-0 fw-bold">{{ titulo }}</h6>
      <span class="badge bg-light text-dark border">{{ items.length }} registros</span>
    </div>
    <div class="card-body p-0">
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
          <thead class="table-light">
            <tr>
              <th v-for="col in colunas" :key="col.key" class="fw-semibold text-muted small py-3">
                {{ col.label }}
              </th>
              <th v-if="$slots.acoes" class="fw-semibold text-muted small py-3 text-end">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading">
              <td :colspan="colunas.length + ($slots.acoes ? 1 : 0)" class="text-center py-4 text-muted">
                <div class="spinner-border spinner-border-sm text-primary me-2"></div>
                Carregando dados...
              </td>
            </tr>
            <tr v-else-if="items.length === 0">
              <td :colspan="colunas.length + ($slots.acoes ? 1 : 0)" class="text-center py-4 text-muted">
                Nenhum registro encontrado.
              </td>
            </tr>
            <tr v-else v-for="(item, index) in items" :key="item.id || index">
              <td v-for="col in colunas" :key="col.key">
                <slot :name="'col-' + col.key" :item="item">
                  {{ item[col.key] }}
                </slot>
              </td>
              <td v-if="$slots.acoes" class="text-end">
                <slot name="acoes" :item="item"></slot>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  titulo: {
    type: String,
    default: 'Listagem de Dados'
  },
  colunas: {
    type: Array,
    required: true
  },
  items: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})
</script>
