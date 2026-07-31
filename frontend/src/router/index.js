import { createRouter, createWebHistory } from 'vue-router'
import authService from '../services/authService'
import LoginView from '../views/LoginView.vue'
import HomeView from '../views/HomeView.vue'
import MunicipiosView from '../views/MunicipiosView.vue'
import PolosView from '../views/PolosView.vue'
import ZonasView from '../views/ZonasView.vue'
import SecoesView from '../views/SecoesView.vue'
import AdminView from '../views/AdminView.vue'
import UsuariosView from '../views/UsuariosView.vue'
import ImportacaoView from '../views/ImportacaoView.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: LoginView,
    meta: { public: true }
  },
  {
    path: '/',
    name: 'Home',
    component: HomeView,
    meta: { requiresAuth: true }
  },
  {
    path: '/municipios',
    name: 'Municipios',
    component: MunicipiosView,
    meta: { requiresAuth: true }
  },
  {
    path: '/polos',
    name: 'Polos',
    component: PolosView,
    meta: { requiresAuth: true }
  },
  {
    path: '/zonas',
    name: 'Zonas',
    component: ZonasView,
    meta: { requiresAuth: true }
  },
  {
    path: '/secoes',
    name: 'Secoes',
    component: SecoesView,
    meta: { requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: AdminView,
    redirect: '/admin/importacao',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'importacao',
        name: 'AdminImportacao',
        component: ImportacaoView
      },
      {
        path: 'usuarios',
        name: 'AdminUsuarios',
        component: UsuariosView
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const isAuth = authService.isAuthenticated()
  const isAdmin = authService.isAdmin()

  if (to.meta.requiresAuth && !isAuth) {
    return next('/login')
  }

  if (to.meta.requiresAdmin && !isAdmin) {
    return next('/')
  }

  if (to.path === '/login' && isAuth) {
    return next('/')
  }

  next()
})

export default router
