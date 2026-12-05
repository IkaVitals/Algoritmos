import { Layers, List, ListOrdered, Server, Users, Rows3 } from 'lucide-react'

const STRUCTURES = [
  {
    name: 'Vetor',
    desc: 'Array dinâmico redimensionável. Base de tudo — é sobre ele que os algoritmos de ordenação atuam.',
    kanji: '配列',
    Icon: Rows3,
    accent: 'text-crimson'
  },
  {
    name: 'ListaLigada',
    desc: 'Nós encadeados com ponteiro para o próximo. Inserção/remoção no início em O(1).',
    kanji: '繋',
    Icon: List,
    accent: 'text-gold'
  },
  {
    name: 'ListaDuplamenteLigada',
    desc: 'Cada nó aponta para anterior e próximo. Base da Pilha do framework.',
    kanji: '双',
    Icon: ListOrdered,
    accent: 'text-crimson'
  },
  {
    name: 'Pilha',
    desc: 'LIFO — empilha no topo, desempilha do topo. Construída sobre a lista duplamente ligada.',
    kanji: '積',
    Icon: Layers,
    accent: 'text-gold'
  },
  {
    name: 'Fila',
    desc: 'FIFO — enfileira no fim, desenfileira do início. Construída sobre a lista ligada.',
    kanji: '列',
    Icon: Server,
    accent: 'text-crimson'
  },
  {
    name: 'Conjunto',
    desc: 'Coleção sem duplicatas. Usa a lista ligada internamente e rejeita repetidos.',
    kanji: '集',
    Icon: Users,
    accent: 'text-gold'
  }
]

export default function DataStructures() {
  return (
    <section id="estruturas" className="relative z-10 mx-auto max-w-7xl scroll-mt-24 px-4 py-16 md:px-8">
      <div className="mb-8 flex items-center gap-4">
        <h2 className="font-display text-4xl text-offwhite md:text-5xl">
          O <span className="text-crimson">FRAMEWORK</span>
        </h2>
        <span className="vertical-text select-none font-display text-lg text-chrome">
          極道
        </span>
      </div>

      <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
        {STRUCTURES.map(({ name, desc, kanji, Icon, accent }) => (
          <article
            key={name}
            className="brutal group relative overflow-hidden border-2 border-offwhite bg-charcoal p-5 transition-transform hover:-translate-y-1"
          >
            <span className="absolute -right-2 -top-2 select-none font-display text-7xl text-crimson opacity-10 group-hover:opacity-20">
              {kanji}
            </span>
            <div className="flex items-center justify-between">
              <Icon className={`h-7 w-7 ${accent}`} strokeWidth={2} />
              <span className="font-mono text-[10px] uppercase tracking-widest text-chrome">
                Estrutura de dados
              </span>
            </div>
            <h3 className="mt-3 font-display text-2xl tracking-wide text-offwhite">{name}</h3>
            <p className="mt-2 font-mono text-sm leading-relaxed text-chrome">{desc}</p>
          </article>
        ))}
      </div>
    </section>
  )
}
