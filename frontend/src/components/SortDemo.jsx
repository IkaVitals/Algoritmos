import { useEffect, useRef, useState } from 'react'
import { Play, Pause, SkipForward, RotateCcw, Dices, Zap } from 'lucide-react'
import { executarOrdenacao } from '../lib/api.js'

const ALGORITMOS = [
  { id: 'bubble', nome: 'Bubble Sort' },
  { id: 'selection', nome: 'Selection Sort' },
  { id: 'insertion', nome: 'Insertion Sort' }
]

function gerarArray(n) {
  return Array.from({ length: n }, () => Math.floor(Math.random() * 90) + 5)
}

export default function SortDemo() {
  const [algoritmo, setAlgoritmo] = useState('bubble')
  const [tamanho, setTamanho] = useState(20)
  const [elementos, setElementos] = useState(() => gerarArray(20))
  const [resultado, setResultado] = useState(null)
  const [passo, setPasso] = useState(0)
  const [rodando, setRodando] = useState(false)
  const [velocidade, setVelocidade] = useState(60)
  const [erro, setErro] = useState('')
  const timer = useRef(null)

  useEffect(() => {
    if (!rodando || !resultado) return
    timer.current = setInterval(() => {
      setPasso((p) => {
        if (p >= resultado.passos.length) {
          setRodando(false)
          return p
        }
        return p + 1
      })
    }, velocidade)
    return () => clearInterval(timer.current)
  }, [rodando, velocidade, resultado])

  function aoGerar() {
    setElementos(gerarArray(tamanho))
    setResultado(null)
    setPasso(0)
    setRodando(false)
    setErro('')
  }

  async function aoOrdenar() {
    try {
      setErro('')
      const res = await executarOrdenacao(algoritmo, elementos)
      setResultado(res)
      setPasso(0)
      setRodando(true)
    } catch (e) {
      setErro(e.message)
    }
  }

  function aoMudarTamanho(novo) {
    setTamanho(novo)
    setElementos(gerarArray(novo))
    setResultado(null)
    setPasso(0)
    setRodando(false)
  }

  const total = resultado ? resultado.passos.length : 0
  const progresso = total > 0 ? Math.min(passo / total, 1) : 0
  const passoAtual = resultado
    ? passo < resultado.passos.length
      ? resultado.passos[passo]
      : null
    : null
  const estadoAtual = resultado
    ? passo < resultado.passos.length
      ? resultado.passos[passo].estado
      : resultado.estadoFinal
    : elementos

  const max = Math.max(...estadoAtual, 1)

  return (
    <section id="ordenacao" className="relative z-10 mx-auto max-w-7xl scroll-mt-24 px-4 py-16 md:px-8">
      <div className="mb-8 flex items-center gap-4">
        <h2 className="font-display text-4xl text-offwhite md:text-5xl">
          ORDENAÇÃO <span className="text-crimson">NO FRAMEWORK</span>
        </h2>
        <span className="vertical-text select-none font-display text-lg text-chrome">暴走</span>
      </div>

      <div className="grid gap-6 lg:grid-cols-[320px_1fr]">
        {/* Painel de controle */}
        <aside className="brutal h-fit border-2 border-offwhite bg-charcoal p-5">
          <div className="flex items-center justify-between border-b-2 border-offwhite/20 pb-3">
            <span className="font-heading text-sm font-bold uppercase tracking-widest text-gold">
              Controle
            </span>
            <Zap className="h-5 w-5 text-gold" />
          </div>

          <label className="mt-4 block font-mono text-xs uppercase tracking-widest text-chrome">
            Algoritmo
          </label>
          <div className="mt-2 grid grid-cols-1 gap-2">
            {ALGORITMOS.map((a) => (
              <button
                key={a.id}
                onClick={() => {
                  setAlgoritmo(a.id)
                  setResultado(null)
                  setPasso(0)
                  setRodando(false)
                }}
                className={`border-2 px-3 py-2 text-left font-heading text-sm font-semibold uppercase tracking-wider transition-colors ${
                  algoritmo === a.id
                    ? 'border-crimson bg-crimson text-offwhite'
                    : 'border-offwhite/30 text-offwhite hover:border-crimson'
                }`}
              >
                {a.nome}
              </button>
            ))}
          </div>

          <label className="mt-5 block font-mono text-xs uppercase tracking-widest text-chrome">
            Tamanho do vetor
          </label>
          <div className="mt-2 flex gap-2">
            {[10, 20, 30].map((n) => (
              <button
                key={n}
                onClick={() => aoMudarTamanho(n)}
                className={`flex-1 border-2 px-3 py-2 font-mono text-sm ${
                  tamanho === n
                    ? 'border-gold bg-gold text-asphalt'
                    : 'border-offwhite/30 text-offwhite hover:border-gold'
                }`}
              >
                {n}
              </button>
            ))}
          </div>

          <label className="mt-5 block font-mono text-xs uppercase tracking-widest text-chrome">
            Velocidade — {velocidade}ms/passo
          </label>
          <input
            type="range"
            min="10"
            max="300"
            step="10"
            value={velocidade}
            onChange={(e) => setVelocidade(Number(e.target.value))}
            className="mt-2 w-full accent-[#E60012]"
          />

          <div className="mt-6 grid grid-cols-2 gap-2">
            <button
              onClick={aoGerar}
              className="inline-flex items-center justify-center gap-2 border-2 border-offwhite bg-charcoal px-3 py-3 font-heading text-xs font-bold uppercase tracking-widest text-offwhite hover:bg-offwhite hover:text-asphalt"
            >
              <Dices className="h-4 w-4" /> Gerar
            </button>
            <button
              onClick={aoOrdenar}
              disabled={rodando}
              className="brutal inline-flex items-center justify-center gap-2 bg-crimson px-3 py-3 font-heading text-xs font-bold uppercase tracking-widest text-offwhite disabled:opacity-50"
            >
              <Zap className="h-4 w-4" /> Ordenar
            </button>
          </div>

          {erro && (
            <p className="mt-3 border-2 border-crimson bg-crimson/10 p-2 font-mono text-xs text-crimson">
              {erro}
            </p>
          )}
        </aside>

        {/* Visualização */}
        <div className="brutal flex flex-col border-2 border-offwhite bg-asphalt p-5">
          <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
            <span className="font-mono text-xs uppercase tracking-widest text-chrome">
              Estrutura: <span className="text-gold">Vetor&lt;Integer&gt;</span>
            </span>
            <div className="flex items-center gap-2">
              <button
                onClick={() => {
                  if (!resultado) return
                  setRodando((r) => !r)
                }}
                className="inline-flex items-center gap-1 border-2 border-gold bg-charcoal px-3 py-1.5 font-heading text-xs font-bold uppercase text-gold hover:bg-gold hover:text-asphalt"
              >
                {rodando ? <Pause className="h-4 w-4" /> : <Play className="h-4 w-4" />}
                {rodando ? 'Pausar' : 'Play'}
              </button>
              <button
                onClick={() => {
                  if (!resultado) return
                  setRodando(false)
                  setPasso((p) => Math.min(p + 1, resultado.passos.length))
                }}
                className="inline-flex items-center gap-1 border-2 border-offwhite/40 px-3 py-1.5 font-heading text-xs font-bold uppercase text-offwhite hover:border-offwhite"
              >
                <SkipForward className="h-4 w-4" /> Passo
              </button>
              <button
                onClick={() => {
                  setRodando(false)
                  setPasso(0)
                }}
                className="inline-flex items-center gap-1 border-2 border-offwhite/40 px-3 py-1.5 font-heading text-xs font-bold uppercase text-offwhite hover:border-offwhite"
              >
                <RotateCcw className="h-4 w-4" /> Reset
              </button>
            </div>
          </div>

          {/* Barras */}
          <div className="flex h-64 items-end gap-1 overflow-hidden border-2 border-charcoal bg-charcoal/50 p-3">
            {estadoAtual.map((valor, i) => {
              const emFoco = passoAtual && passoAtual.indices.includes(i)
              const trocando = passoAtual && passoAtual.operacao === 'trocar' && emFoco
              const comparando = passoAtual && passoAtual.operacao === 'comparar' && emFoco
              return (
                <div
                  key={i}
                  style={{ height: `${(valor / max) * 100}%` }}
                  className={`flex-1 transition-all duration-75 ${
                    trocando
                      ? 'bg-crimson'
                      : comparando
                        ? 'bg-gold'
                        : 'bg-chrome/60'
                  }`}
                  title={String(valor)}
                />
              )
            })}
          </div>

          {/* Tachometer progress */}
          <div className="mt-4">
            <div className="mb-1 flex justify-between font-mono text-[10px] uppercase tracking-widest text-chrome">
              <span>
                Passo {resultado ? Math.min(passo, total) : 0}/{total || 0}
              </span>
              <span>{Math.round(progresso * 100)}%</span>
            </div>
            <div className="tacho-track h-4 w-full">
              <div className="tacho-fill h-full" style={{ width: `${progresso * 100}%` }} />
            </div>
          </div>

          {/* Métricas */}
          {resultado && (
            <div className="mt-4 grid grid-cols-3 gap-3 border-t-2 border-offwhite/20 pt-4">
              <div className="border-2 border-crimson bg-charcoal p-3 text-center">
                <div className="font-display text-2xl text-crimson">{resultado.comparacoes}</div>
                <div className="font-mono text-[10px] uppercase tracking-widest text-chrome">Comparações</div>
              </div>
              <div className="border-2 border-gold bg-charcoal p-3 text-center">
                <div className="font-display text-2xl text-gold">{resultado.trocas}</div>
                <div className="font-mono text-[10px] uppercase tracking-widest text-chrome">Trocas</div>
              </div>
              <div className="border-2 border-offwhite bg-charcoal p-3 text-center">
                <div className="font-display text-2xl text-offwhite">{total}</div>
                <div className="font-mono text-[10px] uppercase tracking-widest text-chrome">Passos</div>
              </div>
            </div>
          )}

          {/* Log da operação atual */}
          {passoAtual && (
            <p className="mt-3 font-mono text-xs text-chrome">
              <span className="text-crimson">[</span>
              {passoAtual.operacao.toUpperCase()}
              <span className="text-crimson">]</span> índices {passoAtual.indices.join(' e ')}
              {'  '}→ estado: [{passoAtual.estado.join(', ')}]
            </p>
          )}
        </div>
      </div>
    </section>
  )
}
