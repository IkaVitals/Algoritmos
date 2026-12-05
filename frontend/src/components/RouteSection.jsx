import { useEffect, useState } from 'react'
import { Navigation, Loader2, Waves } from 'lucide-react'
import { buscarCidades, buscarInfo, calcularRota } from '../lib/api.js'
import RouteMap from './RouteMap.jsx'

export default function RouteSection() {
  const [cidades, setCidades] = useState([])
  const [info, setInfo] = useState(null)
  const [origem, setOrigem] = useState('Lábrea')
  const [destino, setDestino] = useState('Manaus')
  const [algoritmo, setAlgoritmo] = useState('astar')
  const [tolerancia, setTolerancia] = useState('0.1')
  const [route, setRoute] = useState(null)
  const [carregando, setCarregando] = useState(false)
  const [erro, setErro] = useState('')

  useEffect(() => {
    Promise.all([buscarCidades(), buscarInfo()])
      .then(([c, i]) => {
        setCidades(c)
        setInfo(i)
        if (c.length) {
          setOrigem(c[0].nome)
          setDestino(c[1]?.nome || c[0].nome)
        }
      })
      .catch((e) => setErro(e.message))
  }, [])

  async function aoCalcular() {
    setCarregando(true)
    setErro('')
    try {
      const r = await calcularRota({ origem, destino, algoritmo, tolerancia })
      setRoute(r)
    } catch (e) {
      setErro(e.message)
      setRoute(null)
    } finally {
      setCarregando(false)
    }
  }

  return (
    <section id="rota" className="relative z-10 mx-auto max-w-7xl scroll-mt-24 px-4 py-16 md:px-8">
      <div className="mb-8 flex items-center gap-4">
        <h2 className="font-display text-4xl text-offwhite md:text-5xl">
          ROTA <span className="text-crimson">A*</span> + DOUGLAS-PEUCKER
        </h2>
        <span className="vertical-text select-none font-display text-lg text-chrome">疾走</span>
      </div>

      {info && (
        <p className="mb-6 font-mono text-xs uppercase tracking-widest text-chrome">
          Grafo carregado:{' '}
          <span className="text-gold">{info.nos.toLocaleString('pt-BR')}</span> nós ·{' '}
          <span className="text-gold">{info.arestas.toLocaleString('pt-BR')}</span> trechos (BHO6/ANA)
        </p>
      )}

      <div className="grid gap-6 lg:grid-cols-[340px_1fr]">
        <aside className="brutal h-fit border-2 border-offwhite bg-charcoal p-5">
          <div className="flex items-center justify-between border-b-2 border-offwhite/20 pb-3">
            <span className="font-heading text-sm font-bold uppercase tracking-widest text-gold">
              Navegação
            </span>
            <Navigation className="h-5 w-5 text-gold" />
          </div>

          <label className="mt-4 block font-mono text-xs uppercase tracking-widest text-chrome">Origem</label>
          <select
            value={origem}
            onChange={(e) => setOrigem(e.target.value)}
            className="mt-2 w-full border-2 border-offwhite/30 bg-asphalt px-3 py-2 font-heading text-sm uppercase text-offwhite focus:border-crimson focus:outline-none"
          >
            {cidades.map((c) => (
              <option key={c.nome} value={c.nome}>
                {c.nome}
              </option>
            ))}
          </select>

          <label className="mt-4 block font-mono text-xs uppercase tracking-widest text-chrome">Destino</label>
          <select
            value={destino}
            onChange={(e) => setDestino(e.target.value)}
            className="mt-2 w-full border-2 border-offwhite/30 bg-asphalt px-3 py-2 font-heading text-sm uppercase text-offwhite focus:border-crimson focus:outline-none"
          >
            {cidades.map((c) => (
              <option key={c.nome} value={c.nome}>
                {c.nome}
              </option>
            ))}
          </select>

          <label className="mt-4 block font-mono text-xs uppercase tracking-widest text-chrome">Algoritmo</label>
          <div className="mt-2 grid grid-cols-2 gap-2">
            {[
              ['astar', 'A*'],
              ['dijkstra', 'Dijkstra']
            ].map(([id, label]) => (
              <button
                key={id}
                onClick={() => setAlgoritmo(id)}
                className={`border-2 px-3 py-2 font-heading text-sm font-bold uppercase ${
                  algoritmo === id
                    ? 'border-gold bg-gold text-asphalt'
                    : 'border-offwhite/30 text-offwhite hover:border-gold'
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          <label className="mt-4 block font-mono text-xs uppercase tracking-widest text-chrome">
            Tolerância (km) Douglas-Peucker
          </label>
          <input
            type="number"
            step="0.1"
            min="0"
            value={tolerancia}
            onChange={(e) => setTolerancia(e.target.value)}
            className="mt-2 w-full border-2 border-offwhite/30 bg-asphalt px-3 py-2 font-heading text-sm uppercase text-offwhite focus:border-crimson focus:outline-none"
          />

          <button
            onClick={aoCalcular}
            disabled={carregando}
            className="brutal mt-6 inline-flex w-full items-center justify-center gap-2 bg-crimson px-4 py-3 font-heading text-sm font-bold uppercase tracking-widest text-offwhite disabled:opacity-60"
          >
            {carregando ? <Loader2 className="h-5 w-5 animate-spin" /> : <Waves className="h-5 w-5" />}
            {carregando ? 'Calculando...' : 'Calcular rota'}
          </button>

          {erro && (
            <p className="mt-3 border-2 border-crimson bg-crimson/10 p-2 font-mono text-xs text-crimson">{erro}</p>
          )}

          {route && (
            <div className="mt-5 space-y-2 border-t-2 border-offwhite/20 pt-4 font-mono text-sm">
              <div className="flex justify-between">
                <span className="text-chrome">Algoritmo</span>
                <span className="text-offwhite">{route.algoritmo}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-chrome">Distância</span>
                <span className="font-bold text-crimson">{route.distanciaKm.toLocaleString('pt-BR', { maximumFractionDigits: 2 })} km</span>
              </div>
              <div className="flex justify-between">
                <span className="text-chrome">Nós expandidos</span>
                <span className="text-gold">{route.nosExpandidos.toLocaleString('pt-BR')}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-chrome">Tempo</span>
                <span className="text-offwhite">{route.tempoMs} ms</span>
              </div>
              <div className="flex justify-between">
                <span className="text-chrome">Pontos na rota</span>
                <span className="text-offwhite">{route.caminho.length}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-chrome">Pontos simplificados</span>
                <span className="text-gold">{(route.caminhoSimplificado || []).length}</span>
              </div>
            </div>
          )}
        </aside>

        <RouteMap route={route} origem={origem} destino={destino} />
      </div>
    </section>
  )
}
