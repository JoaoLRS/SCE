<template>
  <div class="row g-4">
    <div class="col-12">
      <div class="card border-0 shadow-sm rounded-3">
        <div class="card-header bg-white border-bottom py-3">
          <h5 class="fw-bold mb-0 text-dark"><i class="bi bi-file-earmark-arrow-up text-primary me-2"></i>Importação de Dados Eleitorais</h5>
          <small class="text-muted">Faça o upload dos arquivos CSV (Polos, Zonas, Seções) e JSON (Locais de Votação).</small>
        </div>
        <div class="card-body p-4">
          
          <div v-if="mensagem" :class="['alert', isErro ? 'alert-danger' : 'alert-success', 'alert-dismissible', 'fade', 'show']" role="alert">
            <i :class="['bi', isErro ? 'bi-exclamation-triangle-fill' : 'bi-check-circle-fill', 'me-2']"></i>
            {{ mensagem }}
            <button type="button" class="btn-close" @click="mensagem = ''"></button>
          </div>

          <div class="row g-4">
            <!-- 1. Polos Sede CSV -->
            <div class="col-12 col-md-6">
              <div class="border rounded-3 p-3 bg-light h-100">
                <div class="d-flex align-items-center justify-content-between mb-2">
                  <h6 class="fw-bold mb-0"><i class="bi bi-building text-primary me-2"></i>1. Polos-Sede (.csv)</h6>
                  <span class="badge bg-secondary">CSV</span>
                </div>
                <p class="small text-muted mb-3">Arquivo `polos-sede.csv` contendo o código e município sede.</p>
                <div class="mb-3">
                  <input type="file" ref="filePolos" accept=".csv" class="form-control form-control-sm" />
                </div>
                <button @click="uploadPolos" :disabled="loadingPolos" class="btn btn-primary btn-sm w-100">
                  <span v-if="loadingPolos" class="spinner-border spinner-border-sm me-1"></span>
                  Enviar Polos
                </button>
              </div>
            </div>

            <!-- 2. Zonas Sedes CSV -->
            <div class="col-12 col-md-6">
              <div class="border rounded-3 p-3 bg-light h-100">
                <div class="d-flex align-items-center justify-content-between mb-2">
                  <h6 class="fw-bold mb-0"><i class="bi bi-compass text-primary me-2"></i>2. Zonas Eleitorais (.csv)</h6>
                  <span class="badge bg-secondary">CSV</span>
                </div>
                <p class="small text-muted mb-3">Arquivo `zona-sedes.csv` contendo as zonas e abrangência.</p>
                <div class="mb-3">
                  <input type="file" ref="fileZonas" accept=".csv" class="form-control form-control-sm" />
                </div>
                <button @click="uploadZonas" :disabled="loadingZonas" class="btn btn-primary btn-sm w-100">
                  <span v-if="loadingZonas" class="spinner-border spinner-border-sm me-1"></span>
                  Enviar Zonas
                </button>
              </div>
            </div>

            <!-- 3. Seções CSV -->
            <div class="col-12 col-md-6">
              <div class="border rounded-3 p-3 bg-light h-100">
                <div class="d-flex align-items-center justify-content-between mb-2">
                  <h6 class="fw-bold mb-0"><i class="bi bi-box-seam text-primary me-2"></i>3. Seções Eleitorais (.csv)</h6>
                  <span class="badge bg-secondary">CSV</span>
                </div>
                <p class="small text-muted mb-3">Arquivo `secao.csv` com dados de aptos e seções por zona.</p>
                <div class="mb-3">
                  <input type="file" ref="fileSecoes" accept=".csv" class="form-control form-control-sm" />
                </div>
                <button @click="uploadSecoes" :disabled="loadingSecoes" class="btn btn-primary btn-sm w-100">
                  <span v-if="loadingSecoes" class="spinner-border spinner-border-sm me-1"></span>
                  Enviar Seções
                </button>
              </div>
            </div>

            <!-- 4. Locais de Votação JSON -->
            <div class="col-12 col-md-6">
              <div class="border rounded-3 p-3 bg-light h-100 border-primary">
                <div class="d-flex align-items-center justify-content-between mb-2">
                  <h6 class="fw-bold mb-0 text-primary"><i class="bi bi-geo-alt text-primary me-2"></i>4. Locais de Votação (.json)</h6>
                  <span class="badge bg-warning text-dark">JSON (Georreferenciado)</span>
                </div>
                <p class="small text-muted mb-3">Arquivo `locaisJSON.json` com latitude, longitude e locais.</p>
                <div class="mb-3">
                  <input type="file" ref="fileLocais" accept=".json" class="form-control form-control-sm" />
                </div>
                <button @click="uploadLocais" :disabled="loadingLocais" class="btn btn-success btn-sm w-100 fw-semibold">
                  <span v-if="loadingLocais" class="spinner-border spinner-border-sm me-1"></span>
                  Enviar Locais de Votação (JSON)
                </button>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import importacaoService from '../services/importacaoService'

const filePolos = ref(null)
const fileZonas = ref(null)
const fileSecoes = ref(null)
const fileLocais = ref(null)

const loadingPolos = ref(false)
const loadingZonas = ref(false)
const loadingSecoes = ref(false)
const loadingLocais = ref(false)

const mensagem = ref('')
const isErro = ref(false)

const setFeedback = (msg, erro = false) => {
  mensagem.value = msg
  isErro.value = erro
}

const uploadPolos = async () => {
  const file = filePolos.value?.files[0]
  if (!file) return setFeedback('Selecione o arquivo de Polos (.csv).', true)

  loadingPolos.value = true
  try {
    const res = await importacaoService.importarPolos(file)
    setFeedback(res.mensagem || 'Importação de polos realizada com sucesso!')
  } catch (e) {
    setFeedback(e.response?.data?.message || 'Erro ao importar polos.', true)
  } finally {
    loadingPolos.value = false
  }
}

const uploadZonas = async () => {
  const file = fileZonas.value?.files[0]
  if (!file) return setFeedback('Selecione o arquivo de Zonas (.csv).', true)

  loadingZonas.value = true
  try {
    const res = await importacaoService.importarZonas(file)
    setFeedback(res.mensagem || 'Importação de zonas realizada com sucesso!')
  } catch (e) {
    setFeedback(e.response?.data?.message || 'Erro ao importar zonas.', true)
  } finally {
    loadingZonas.value = false
  }
}

const uploadSecoes = async () => {
  const file = fileSecoes.value?.files[0]
  if (!file) return setFeedback('Selecione o arquivo de Seções (.csv).', true)

  loadingSecoes.value = true
  try {
    const res = await importacaoService.importarSecoes(file)
    setFeedback(res.mensagem || 'Importação de seções realizada com sucesso!')
  } catch (e) {
    setFeedback(e.response?.data?.message || 'Erro ao importar seções.', true)
  } finally {
    loadingSecoes.value = false
  }
}

const uploadLocais = async () => {
  const file = fileLocais.value?.files[0]
  if (!file) return setFeedback('Selecione o arquivo de Locais (.json).', true)

  loadingLocais.value = true
  try {
    const res = await importacaoService.importarLocais(file)
    setFeedback(res.mensagem || 'Importação de locais de votação realizada com sucesso!')
  } catch (e) {
    setFeedback(e.response?.data?.message || 'Erro ao importar locais de votação.', true)
  } finally {
    loadingLocais.value = false
  }
}
</script>
