<template>
  <div class="row g-4">
    <div class="col-12">
      <div class="card border-0 shadow-sm rounded-3">
        <div class="card-header bg-white border-bottom py-3 d-flex align-items-center justify-content-between">
          <div>
            <h5 class="fw-bold mb-0 text-dark"><i class="bi bi-people text-primary me-2"></i>Gestão de Usuários</h5>
            <small class="text-muted">Cadastre e controle as permissões de acesso ao SCE Pernambuco.</small>
          </div>
          <button @click="abrirModalNovo" class="btn btn-primary btn-sm d-flex align-items-center gap-1 shadow-sm">
            <i class="bi bi-person-plus-fill"></i> Novo Usuário
          </button>
        </div>
        <div class="card-body p-0">
          <div v-if="mensagem" :class="['alert', isErro ? 'alert-danger' : 'alert-success', 'm-3', 'alert-dismissible']">
            {{ mensagem }}
            <button type="button" class="btn-close" @click="mensagem = ''"></button>
          </div>

          <TabelaDados :colunas="colunas" :items="usuarios" :loading="loading" titulo="Usuários Cadastrados">
            <template #col-role="{ item }">
              <span :class="['badge', item.role === 'ADMIN' ? 'bg-danger' : 'bg-primary']">
                {{ item.role }}
              </span>
            </template>
            <template #col-cpf="{ item }">
              <span class="font-monospace fw-semibold">{{ item.cpf }}</span>
            </template>
            <template #acoes="{ item }">
              <button 
                @click="excluirUsuario(item)" 
                class="btn btn-outline-danger btn-sm p-1 px-2"
                :disabled="item.cpf === '00000000000'"
                title="Excluir Usuário"
              >
                <i class="bi bi-trash"></i>
              </button>
            </template>
          </TabelaDados>
        </div>
      </div>
    </div>

    <!-- Modal Modal Novo Usuário -->
    <div v-if="exibirModal" class="modal fade show d-block" style="background: rgba(0,0,0,0.5);" tabindex="-1">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg rounded-3">
          <div class="modal-header bg-primary text-white">
            <h5 class="modal-title fw-bold fs-6"><i class="bi bi-person-plus me-2"></i>Novo Usuário</h5>
            <button type="button" class="btn-close btn-close-white" @click="exibirModal = false"></button>
          </div>
          <form @submit.prevent="salvarUsuario">
            <div class="modal-body p-4">
              <div class="mb-3">
                <label class="form-label small fw-semibold">Nome Completo</label>
                <input type="text" v-model="novoUsuario.nome" class="form-control form-control-sm" required />
              </div>
              <div class="mb-3">
                <label class="form-label small fw-semibold">CPF (apenas números)</label>
                <input type="text" v-model="novoUsuario.cpf" class="form-control form-control-sm" required maxlength="11" />
              </div>
              <div class="mb-3">
                <label class="form-label small fw-semibold">E-mail</label>
                <input type="email" v-model="novoUsuario.email" class="form-control form-control-sm" required />
              </div>
              <div class="mb-3">
                <label class="form-label small fw-semibold">Senha</label>
                <input type="password" v-model="novoUsuario.senha" class="form-control form-control-sm" required />
              </div>
              <div class="row">
                <div class="col-6 mb-3">
                  <label class="form-label small fw-semibold">Estado</label>
                  <input type="text" v-model="novoUsuario.estado" class="form-control form-control-sm" readonly />
                </div>
                <div class="col-6 mb-3">
                  <label class="form-label small fw-semibold">Perfil (Role)</label>
                  <select v-model="novoUsuario.role" class="form-select form-select-sm">
                    <option value="USER">Usuário Comum</option>
                    <option value="ADMIN">Administrador</option>
                  </select>
                </div>
              </div>
            </div>
            <div class="modal-footer bg-light">
              <button type="button" class="btn btn-secondary btn-sm" @click="exibirModal = false">Cancelar</button>
              <button type="submit" class="btn btn-primary btn-sm px-3" :disabled="salvando">
                {{ salvando ? 'Salvando...' : 'Cadastrar Usuário' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import TabelaDados from '../components/TabelaDados.vue'
import usuarioService from '../services/usuarioService'

const usuarios = ref([])
const loading = ref(false)
const salvando = ref(false)
const exibirModal = ref(false)

const mensagem = ref('')
const isErro = ref(false)

const colunas = [
  { key: 'nome', label: 'Nome' },
  { key: 'cpf', label: 'CPF' },
  { key: 'email', label: 'E-mail' },
  { key: 'estado', label: 'UF' },
  { key: 'role', label: 'Perfil' }
]

const novoUsuario = reactive({
  nome: '',
  cpf: '',
  email: '',
  senha: '',
  estado: 'PE',
  role: 'USER'
})

const carregarUsuarios = async () => {
  loading.value = true
  try {
    const data = await usuarioService.listar()
    usuarios.value = data || []
  } catch (e) {
    mensagem.value = 'Não foi possível carregar os usuários.'
    isErro.value = true
  } finally {
    loading.value = false
  }
}

const abrirModalNovo = () => {
  novoUsuario.nome = ''
  novoUsuario.cpf = ''
  novoUsuario.email = ''
  novoUsuario.senha = ''
  novoUsuario.estado = 'PE'
  novoUsuario.role = 'USER'
  exibirModal.value = true
}

const salvarUsuario = async () => {
  salvando.value = true
  try {
    await usuarioService.criar({ ...novoUsuario })
    exibirModal.value = false
    mensagem.value = 'Usuário cadastrado com sucesso!'
    isErro.value = false
    carregarUsuarios()
  } catch (e) {
    mensagem.value = e.response?.data?.message || 'Erro ao salvar usuário.'
    isErro.value = true
  } finally {
    salvando.value = false
  }
}

const excluirUsuario = async (usuario) => {
  if (!confirm(`Deseja realmente excluir o usuário ${usuario.nome}?`)) return
  try {
    await usuarioService.deletar(usuario.id)
    mensagem.value = 'Usuário removido com sucesso.'
    isErro.value = false
    carregarUsuarios()
  } catch (e) {
    mensagem.value = 'Erro ao excluir usuário.'
    isErro.value = true
  }
}

onMounted(() => {
  carregarUsuarios()
})
</script>
