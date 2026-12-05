import { useEffect, useRef } from 'react'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

export default function RouteMap({ route, origem, destino }) {
  const containerRef = useRef(null)
  const mapRef = useRef(null)
  const layerRef = useRef(null)
  const markersRef = useRef(null)

  useEffect(() => {
    if (mapRef.current) return
    const AMAZONAS_BOUNDS = L.latLngBounds([[-10.5, -74.5], [3.0, -55.5]])
    const map = L.map(containerRef.current, {
      attributionControl: true,
      maxBounds: AMAZONAS_BOUNDS,
      maxBoundsViscosity: 0.8,
      minZoom: 5,
      zoomSnap: 0.25
    })
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap contributors'
    }).addTo(map)
    map.fitBounds(AMAZONAS_BOUNDS)
    mapRef.current = map
    return () => {
      map.remove()
      mapRef.current = null
    }
  }, [])

  useEffect(() => {
    const map = mapRef.current
    if (!map || !route) return

    if (layerRef.current) {
      map.removeLayer(layerRef.current)
      layerRef.current = null
    }
    if (markersRef.current) {
      markersRef.current.forEach((m) => map.removeLayer(m))
      markersRef.current = []
    }

    const caminho = route.caminhoSimplificado && route.caminhoSimplificado.length
      ? route.caminhoSimplificado
      : route.caminho
    const coords = caminho.map((n) => [n.latitude, n.longitude])
    if (coords.length) {
      layerRef.current = L.polyline(coords, {
        color: '#E60012',
        weight: 4,
        opacity: 0.9
      }).addTo(map)

      const primeiro = coords[0]
      const ultimo = coords[coords.length - 1]
      const marcadores = []
      marcadores.push(
        L.circleMarker(primeiro, {
          radius: 9,
          color: '#F4F4F0',
          weight: 3,
          fillColor: '#E60012',
          fillOpacity: 1
        })
          .addTo(map)
          .bindPopup(`<b>${origem}</b><br/>${primeiro[1].toFixed(4)}, ${primeiro[0].toFixed(4)}`)
      )
      marcadores.push(
        L.circleMarker(ultimo, {
          radius: 9,
          color: '#0A0A0C',
          weight: 3,
          fillColor: '#FFB800',
          fillOpacity: 1
        })
          .addTo(map)
          .bindPopup(`<b>${destino}</b><br/>${ultimo[1].toFixed(4)}, ${ultimo[0].toFixed(4)}`)
      )
      markersRef.current = marcadores
      map.fitBounds(L.latLngBounds(coords), { padding: [30, 30] })
    }
  }, [route, origem, destino])

  return (
    <div
      ref={containerRef}
      className="h-[420px] w-full border-2 border-offwhite shadow-brutal md:h-[520px]"
    />
  )
}
