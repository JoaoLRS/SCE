<template>
  <div id="app-container" class="d-flex flex-column min-vh-100">
    <NavBar v-if="showNavBar" />
    <main class="flex-grow-1">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import NavBar from './components/NavBar.vue'

const route = useRoute()
const showNavBar = computed(() => route.path !== '/login')
</script>

<style>
#app-container {
  background-color: #f8fafc;
}
</style>
