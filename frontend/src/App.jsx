import { BrowserRouter, HashRouter, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import Accueil from './pages/Accueil'
import Catalogue from './pages/Catalogue'
import FichePiece from './pages/FichePiece'
import Resultat from './pages/Resultat'
import Prompt from './Prompt'

// HashRouter seulement pour l'aperçu statique (VITE_ROUTEUR_HASH=true), BrowserRouter sinon.
const Routeur = import.meta.env.VITE_ROUTEUR_HASH === 'true' ? HashRouter : BrowserRouter

export default function App() {
  return (
    <Routeur>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<Accueil />} />
          <Route path="catalogue" element={<Catalogue />} />
          <Route path="composant/:id" element={<FichePiece />} />
          <Route path="config/:reference" element={<Resultat />} />
          {/* Barre de test Spring AI / Ollama (PR #11), gardée hors du menu. */}
          <Route path="test-ia" element={<Prompt />} />
        </Route>
      </Routes>
    </Routeur>
  )
}
