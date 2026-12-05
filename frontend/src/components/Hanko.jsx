export default function Hanko({ kanji = '極', label = 'OK', size = 'md', className = '' }) {
  const sizes = {
    sm: 'h-8 w-8 text-xs',
    md: 'h-12 w-12 text-sm',
    lg: 'h-20 w-20 text-2xl'
  }
  return (
    <div className={`hanko ${sizes[size]} ${className}`} title={label}>
      {kanji}
    </div>
  )
}
