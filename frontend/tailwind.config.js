/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        asphalt: '#0A0A0C',
        charcoal: '#141418',
        crimson: '#E60012',
        gold: '#FFB800',
        offwhite: '#F4F4F0',
        chrome: '#A0A5B1'
      },
      fontFamily: {
        display: ['Anton', 'Oswald', 'sans-serif'],
        heading: ['Oswald', 'sans-serif'],
        mono: ['"JetBrains Mono"', 'monospace']
      },
      boxShadow: {
        brutal: '4px 4px 0 0 #E60012',
        brutalLg: '8px 8px 0 0 #E60012',
        brutalGold: '4px 4px 0 0 #FFB800',
        brutalWhite: '4px 4px 0 0 #F4F4F0'
      }
    }
  },
  plugins: []
}
