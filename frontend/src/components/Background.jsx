export default function Background() {
  return (
    <div className="noise pointer-events-none fixed inset-0 z-0 overflow-hidden">
      {/* Base */}
      <div className="absolute inset-0 bg-asphalt" />
      {/* Sun rays top-left */}
      <div className="sun-rays absolute -left-40 -top-40 h-[600px] w-[600px] rounded-full" />
      {/* Charcoal panel right */}
      <div className="absolute right-0 top-0 h-full w-1/3 bg-charcoal opacity-40" />
      {/* Vertical kanji watermarks */}
      <div className="vertical-text absolute right-4 top-24 select-none font-display text-6xl text-crimson opacity-10 md:text-8xl">
        夜露死苦
      </div>
      <div className="vertical-text absolute left-2 bottom-24 select-none font-display text-6xl text-gold opacity-10 md:text-8xl">
        暴走族
      </div>
      {/* Seigaiha wave line-art watermark (bottom) */}
      <svg
        className="absolute bottom-0 left-0 w-full opacity-[0.07]"
        viewBox="0 0 1200 160"
        preserveAspectRatio="none"
        xmlns="http://www.w3.org/2000/svg"
      >
        <g fill="none" stroke="#F4F4F0" strokeWidth="2">
          {Array.from({ length: 12 }).map((_, i) => (
            <path
              key={i}
              d={`M${i * 100} 120 Q ${i * 100 + 25} 60 ${i * 100 + 50} 120 T ${i * 100 + 100} 120`}
            />
          ))}
          {Array.from({ length: 12 }).map((_, i) => (
            <path
              key={`b${i}`}
              d={`M${i * 100 + 50} 160 Q ${i * 100 + 75} 100 ${i * 100 + 100} 160`}
            />
          ))}
        </g>
      </svg>
    </div>
  )
}
