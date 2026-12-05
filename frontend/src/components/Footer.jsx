import Hanko from './Hanko.jsx'

export default function Footer() {
  return (
    <footer className="relative z-10 border-t-2 border-crimson bg-charcoal">
      <div className="hazard-gold h-2 w-full" />
      <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-6 px-4 py-10 md:flex-row md:px-8">
        <div className="text-center md:text-left">
          <p className="font-display text-2xl tracking-wider text-offwhite">
            HIDRO<span className="text-crimson">WAZE</span>
          </p>
          <p className="mt-2 max-w-md font-mono text-xs leading-relaxed text-chrome">
            Framework de estruturas de dados + A* com Haversine sobre a rede
            hidrográfica BHO6 (ANA/SNIRH). Projeto de estudo — TCC-HidroWaze.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <Hanko kanji="極" size="md" />
          <Hanko kanji="道" size="md" className="bg-charcoal text-gold" />
          <span className="vertical-text select-none font-display text-sm text-chrome">
            夜露死苦
          </span>
        </div>
      </div>
      <div className="border-t-2 border-offwhite/10 py-3 text-center font-mono text-[10px] uppercase tracking-widest text-chrome">
        © 2026 HidroWaze — Amazonas, Brasil
      </div>
    </footer>
  )
}
