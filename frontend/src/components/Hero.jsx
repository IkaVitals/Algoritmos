import Hanko from './Hanko.jsx'

export default function Hero() {
  return (
    <section id="topo" className="relative z-10 mx-auto max-w-7xl px-4 py-16 md:px-8 md:py-24">
      <div className="flex flex-wrap items-start gap-8">
        <div className="min-w-0 flex-1">
          <p className="mb-3 font-mono text-xs uppercase tracking-[0.3em] text-gold">
            // Roteamento fluvial · Amazonas · Java 21
          </p>
          <h1 className="font-display text-5xl leading-[0.9] text-offwhite sm:text-6xl md:text-8xl lg:text-9xl">
            ROTA<span className="text-crimson">FLUVIAL</span>
          </h1>
          <p className="mt-4 max-w-2xl font-heading text-xl text-chrome md:text-2xl">
            Roteamento fluvial com implementação própria de algoritmos: framework
            de estruturas de dados construído do zero +{' '}
            <span className="text-gold">A*</span> com heurística de{' '}
            <span className="text-gold">Haversine</span>, sobre a rede hidrográfica BHO6.
          </p>

          <div className="mt-8 flex flex-wrap gap-3">
            <a
              href="#ordenacao"
              className="brutal inline-flex items-center gap-2 bg-crimson px-6 py-3 font-heading text-sm font-bold uppercase tracking-widest text-offwhite transition-transform hover:-translate-x-0.5 hover:-translate-y-0.5"
            >
              Ver ordenação
            </a>
            <a
              href="#rota"
              className="inline-flex items-center gap-2 border-2 border-offwhite bg-charcoal px-6 py-3 font-heading text-sm font-bold uppercase tracking-widest text-offwhite shadow-brutal transition-transform hover:-translate-x-0.5 hover:-translate-y-0.5"
            >
              Calcular rota
            </a>
          </div>
        </div>

        <div className="flex flex-row gap-3 md:flex-col">
          <Hanko kanji="暴" size="lg" />
          <Hanko kanji="走" size="lg" className="bg-charcoal text-gold" />
          <Hanko kanji="族" size="lg" className="bg-gold text-asphalt" />
        </div>
      </div>

      <div className="checker mt-10 h-4 w-full opacity-40" />
    </section>
  )
}
