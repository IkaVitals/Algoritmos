import { useState } from 'react'
import { Anchor, Menu, X } from 'lucide-react'

const NAV = [
  ['#estruturas', 'Estruturas'],
  ['#ordenacao', 'Ordenação'],
  ['#rota', 'Rota A*']
]

export default function Header() {
  const [aberto, setAberto] = useState(false)

  return (
    <header className="relative z-20 border-b-2 border-crimson bg-asphalt/90 backdrop-blur">
      <div className="hazard h-2 w-full" />
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-3 md:px-8">
        <a href="#topo" className="group flex items-center gap-3">
          <span className="grid h-10 w-10 place-items-center border-2 border-crimson bg-charcoal shadow-brutal">
            <Anchor className="h-5 w-5 text-crimson" strokeWidth={2.5} />
          </span>
          <span className="glitch font-display text-2xl tracking-wider text-offwhite md:text-3xl">
            ROTA<span className="text-crimson">FLUVIAL</span>
          </span>
        </a>

        <nav className="hidden items-center gap-1 md:flex">
          {NAV.map(([href, label]) => (
            <a
              key={href}
              href={href}
              className="border-2 border-transparent px-4 py-2 font-heading text-sm font-semibold uppercase tracking-widest text-offwhite transition-colors hover:border-crimson hover:bg-crimson hover:text-offwhite"
            >
              {label}
            </a>
          ))}
        </nav>

        <span className="vertical-text hidden select-none font-display text-sm text-gold md:block">
          夜露死苦
        </span>

        <button
          type="button"
          aria-label={aberto ? 'Fechar menu' : 'Abrir menu'}
          onClick={() => setAberto((v) => !v)}
          className="grid h-10 w-10 place-items-center border-2 border-offwhite bg-charcoal text-offwhite md:hidden"
        >
          {aberto ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
        </button>
      </div>

      {aberto && (
        <nav className="border-t-2 border-crimson bg-charcoal px-4 py-3 md:hidden">
          {NAV.map(([href, label]) => (
            <a
              key={href}
              href={href}
              onClick={() => setAberto(false)}
              className="block border-2 border-transparent px-4 py-3 font-heading text-sm font-semibold uppercase tracking-widest text-offwhite hover:border-crimson hover:bg-crimson hover:text-offwhite"
            >
              {label}
            </a>
          ))}
        </nav>
      )}
    </header>
  )
}
