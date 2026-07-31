<template>
  <div class="mapa-container position-relative w-100 h-100">
    <div id="leaflet-map" class="w-100 h-100 rounded-3 shadow-sm"></div>

    <div v-if="loading" class="position-absolute top-50 start-50 translate-middle glass-card px-4 py-3 text-center z-index-top shadow-lg">
      <div class="spinner-border text-primary mb-2" role="status"></div>
      <div class="fw-semibold">Atualizando marcadores no mapa...</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, watch, onBeforeUnmount } from 'vue'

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
  tipoFiltro: {
    type: String,
    default: 'LOCAIS'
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

const getIconForType = (type) => {
  const L = window.L
  if (!L) return null

  let color = 'blue'
  if (type === 'POLOS') color = 'green'
  else if (type === 'ZONAS') color = 'orange'
  else if (type === 'SECOES') color = 'red'

  return L.icon({
    iconUrl: `https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-${color}.png`,
    shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/0.7.7/images/marker-shadow.png',
    iconSize: [25, 41],
    iconAnchor: [12, 41],
    popupAnchor: [1, -34],
    shadowSize: [41, 41]
  })
}

const initMap = () => {
  const L = window.L
  if (!L) return

  // Center on Pernambuco (Lat: -8.0476, Lng: -34.8770)
  map = L.map('leaflet-map', {
    center: [-8.0476, -34.8770],
    zoom: 8,
    zoomControl: true
  })

  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors | SCE PE'
  }).addTo(map)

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

  const bounds = []
  const icon = getIconForType(props.tipoFiltro)

  // Render Locais de Votação
  if (props.tipoFiltro === 'LOCAIS' || props.tipoFiltro === 'SECOES') {
    if (props.locais && props.locais.length > 0) {
      props.locais.forEach(local => {
        if (local.latitude && local.longitude) {
          const lat = parseFloat(local.latitude)
          const lng = parseFloat(local.longitude)

          if (!isNaN(lat) && !isNaN(lng)) {
            bounds.push([lat, lng])
            const marker = L.marker([lat, lng], { icon })
            
            const popupContent = `
              <div class="p-1">
                <h6 class="fw-bold mb-1 text-primary"><i class="bi bi-geo-alt-fill me-1"></i>${local.nome || 'Local de Votação'}</h6>
                <div class="small text-muted mb-1"><strong>Código:</strong> ${local.codigo || local.id} | <strong>Município:</strong> ${local.municipio || 'PE'}</div>
                <div class="small mb-1"><strong>Endereço:</strong> ${local.endereco || 'Não informado'}</div>
                <div class="small mb-1"><strong>Bairro / CEP:</strong> ${local.bairro || '-'}, CEP ${local.cep || 'N/A'}</div>
                <div class="d-flex gap-2 mt-2">
                  <span class="badge bg-secondary">Seções: ${local.secoesCount || 0}</span>
                  <span class="badge bg-primary">Eleitores Aptos: ${local.totalAptos || 0}</span>
                </div>
              </div>
            `
            marker.bindPopup(popupContent)
            markersGroup.addLayer(marker)
          }
        }
      })
    }
  } 
  // Render Polos
  else if (props.tipoFiltro === 'POLOS') {
    if (props.polos && props.polos.length > 0) {
      props.polos.forEach(polo => {
        // Find a representative location in the polo or sede
        const poloLocais = props.locais.filter(l => l.poloNumero === polo.numero || (l.municipio && polo.municipioSede && l.municipio === polo.municipioSede))
        const refLocal = poloLocais[0] || props.locais[0]

        if (refLocal && refLocal.latitude && refLocal.longitude) {
          const lat = parseFloat(refLocal.latitude)
          const lng = parseFloat(refLocal.longitude)
          if (!isNaN(lat) && !isNaN(lng)) {
            bounds.push([lat, lng])
            const marker = L.marker([lat, lng], { icon })

            const popupContent = `
              <div class="p-1">
                <h6 class="fw-bold mb-1 text-success"><i class="bi bi-building me-1"></i>Polo ${polo.numero} — ${polo.municipioSede || 'Sede'}</h6>
                <div class="small text-muted mb-1"><strong>Município Sede:</strong> ${polo.municipioSede || 'N/A'}</div>
                <div class="small mb-1"><strong>Municípios Atendidos:</strong> ${polo.municipios ? polo.municipios.length : 0}</div>
              </div>
            `
            marker.bindPopup(popupContent)
            markersGroup.addLayer(marker)
          }
        }
      })
    }
  } 
  // Render Zonas
  else if (props.tipoFiltro === 'ZONAS') {
    if (props.zonas && props.zonas.length > 0) {
      props.zonas.forEach(zona => {
        const zonaLocais = props.locais.filter(l => l.zonaNumero === zona.numero)
        const refLocal = zonaLocais[0]

        if (refLocal && refLocal.latitude && refLocal.longitude) {
          const lat = parseFloat(refLocal.latitude)
          const lng = parseFloat(refLocal.longitude)
          if (!isNaN(lat) && !isNaN(lng)) {
            bounds.push([lat, lng])
            const marker = L.marker([lat, lng], { icon })

            const popupContent = `
              <div class="p-1">
                <h6 class="fw-bold mb-1 text-warning"><i class="bi bi-compass me-1"></i>Zona Eleitoral ${zona.numero}</h6>
                <div class="small text-muted mb-1"><strong>Município Sede:</strong> ${zona.municipioSede || 'N/A'}</div>
                <div class="small mb-1"><strong>Locais de Votação:</strong> ${zonaLocais.length}</div>
              </div>
            `
            marker.bindPopup(popupContent)
            markersGroup.addLayer(marker)
          }
        }
      })
    }
  }

  if (bounds.length > 0 && map) {
    map.fitBounds(bounds, { padding: [50, 50], maxZoom: 13 })
  }
}

watch([() => props.locais, () => props.tipoFiltro], () => {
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
  min-height: 550px;
}
</style>
