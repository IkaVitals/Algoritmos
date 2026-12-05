import Background from './components/Background.jsx'
import Header from './components/Header.jsx'
import Hero from './components/Hero.jsx'
import DataStructures from './components/DataStructures.jsx'
import SortDemo from './components/SortDemo.jsx'
import RouteSection from './components/RouteSection.jsx'
import Footer from './components/Footer.jsx'

export default function App() {
  return (
    <div className="relative min-h-screen">
      <Background />
      <Header />
      <main className="relative">
        <Hero />
        <DataStructures />
        <SortDemo />
        <RouteSection />
      </main>
      <Footer />
    </div>
  )
}
