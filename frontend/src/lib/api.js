const API_BASE = import.meta.env.VITE_API_BASE || ''

async function request(path, options = {}) {
  const res = await fetch(`${API_BASE}${path}`, options)
  const data = await res.json().catch(() => ({}))
  if (!res.ok) {
    throw new Error(data.erro || data.message || `Erro ${res.status}`)
  }
  return data
}

export function executarOrdenacao(algoritmo, elementos) {
  return request('/api/ordenacao/executar', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ algoritmo, elementos })
  })
}

export function buscarCidades() {
  return request('/api/cidades')
}

export function buscarInfo() {
  return request('/api/info')
}

export function calcularRota({ origem, destino, algoritmo, tolerancia = '1.0' }) {
  const params = new URLSearchParams({ origem, destino, algoritmo, tolerancia })
  return request(`/api/rota?${params}`)
}
