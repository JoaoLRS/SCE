<template>
  <div class="mapa-container position-relative w-100 h-100">
    <div id="leaflet-map" class="w-100 h-100 rounded-3 shadow-sm"></div>

    <div v-if="loading" class="position-absolute top-50 start-50 translate-middle glass-card px-4 py-3 text-center z-index-top">
      <div class="spinner-border text-primary mb-2" role="status"></div>
      <div class="fw-semibold">Carregando dados do mapa...</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, watch, ref, onBeforeUnmount } from 'vue'

const props = defineProps({
  locais: {
    type: Array,
    default: () => []
  },
  polos: {
    type: Array,
    default: () => []
  },
  zonas: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})

let map = null
let markersGroup = null

onMounted(async () => {
  if (typeof window.L === 'undefined') {
    // Dynamically load Leaflet & MarkerCluster if CDN script tag is present or load via bundle
    await loadLeafletScripts()
  }
  initMap()
  renderMarkers()
})

const loadLeafletScripts = () => {
  return new Promise((resolve) => {
    if (window.L && window.L.markerClusterGroup) {
      return resolve()
    }
    const scriptL = document.createElement('script')
    scriptL.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'
    scriptL.onload = () => {
      const scriptMC = document.createElement('script')
      scriptMC.src = 'https://unpkg.com/leaflet.markercluster@1.5.3/dist/leaflet.markercluster.js'
      scriptMC.onload = resolve
      document.head.appendChild(scriptMC)
    }
    document.head.appendChild(scriptL)
  })
}

const initMap = () => {
  const L = window.L
  if (!L) return

  // Centered in Pernambuco (Recife/Central PE)
  map = L.map('leaflet-map', {
    center: [-8.0476, -34.8770],
    zoom: 8,
    zoomControl: true
  })

  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors'
  }).addTo(map)

  // Add Marker Cluster Group if available
  if (L.markerClusterGroup) {
    markersGroup = L.markerClusterGroup({
      chunkedLoading: true,
      maxClusterRadius: 50
    })
    map.addLayer(markersGroup)
  } else {
    markersGroup = L.layerGroup().addTo(map)
  }
}

const renderMarkers = () => {
  const L = window.L
  if (!L || !markersGroup) return

  markersGroup.clearLayers()

  if (!props.locais || props.locais.length === 0) return

  const bounds = []

  props.locais.forEach(local => {
    if (local.latitude && local.longitude) {
      const lat = parseFloat(local.latitude)
      const lng = parseFloat(local.longitude)

      if (!isNaN(lat) && !isNaN(lng)) {
        bounds.push([lat, lng])

        const marker = L.marker([lat, lng])
        
        const popupContent = `
          <div class="p-1">
            <h6 class="fw-bold mb-1 text-primary">${local.nome || 'Local de Votação'}</h6>
            <div class="small text-muted mb-1"><i class="bi bi-geo-alt me-1"></i>Código: ${local.codigo || local.id}</div>
            <div class="small mb-1"><strong>Endereço:</strong> ${local.endereco || 'Não informado'}, ${local.bairro || ''}</div>
            <div class="small mb-1"><strong>CEP:</strong> ${local.cep || 'N/A'}</div>
            <div class="badge bg-secondary">Seções: ${local.secoes ? local.secoes.length : 0}</div>
          </div>
        `
        marker.bindPopup(popupContent)
        markersGroup.addLayer(marker)
      }
    }
  })

  if (bounds.length > 0 && map) {
    map.fitBounds(bounds, { padding: [50, 50], maxZoom: 14 })
  }
}

watch(() => props.locais, () => {
  renderMarkers()
}, { deep: true })

onBeforeUnmount(() => {
  if (map) {
    map.remove()
  }
})
</script>

<style scoped>
.z-index-top {
  z-index: 1000;
}
.mapa-container {
  min-height: 500px;
}
</style>
