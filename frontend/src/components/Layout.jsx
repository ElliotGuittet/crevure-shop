import { useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { CATEGORIES } from '../api/categories'
import { POLICES_TITRES, usePoliceTitres } from '../theme/usePoliceTitres'
import { useTheme } from '../theme/useTheme'
import Icone from './Icone'
import styles from './Layout.module.css'

const classeLien = ({ isActive }) => `${styles.lien} ${isActive ? styles.actif : ''}`

export default function Layout() {
  const [theme, basculerTheme] = useTheme()
  const [police, setPolice] = usePoliceTitres()
  const [recherche, setRecherche] = useState('')
  const navigate = useNavigate()

  function chercher(e) {
    e.preventDefault()
    const terme = recherche.trim()
    navigate(terme ? `/catalogue?q=${encodeURIComponent(terme)}` : '/catalogue')
  }

  return (
    <>
      <div className={styles.essaiPolice}>
        <label htmlFor="police-titres">Police des titres (essai)</label>
        <select id="police-titres" value={police} onChange={(e) => setPolice(e.target.value)}>
          {POLICES_TITRES.map((p) => <option key={p}>{p}</option>)}
        </select>
      </div>
      <header className={styles.entete}>
        <div className={styles.barre}>
          <Link to="/" className={styles.logo}>
            CREVURE<span className={styles.barreOblique}>/</span>SHOP
          </Link>
          <form className={styles.recherche} role="search" onSubmit={chercher}>
            <Icone nom="loupe" taille={18} />
            <label htmlFor="recherche-globale" className={styles.masque}>Rechercher une pièce</label>
            <input
              id="recherche-globale"
              type="search"
              placeholder="Rechercher : RTX 5060, Ryzen 5, 32 Go…"
              value={recherche}
              onChange={(e) => setRecherche(e.target.value)}
            />
          </form>
          <nav className={styles.nav} aria-label="Principal">
            <NavLink to="/" end className={classeLien}>Configurateur</NavLink>
            <NavLink to="/catalogue" className={classeLien}>Catalogue</NavLink>
          </nav>
          <button className="btn" onClick={basculerTheme} aria-label="Changer de thème">
            {theme === 'sombre' ? 'Thème clair' : 'Thème sombre'}
          </button>
        </div>
        <nav className={styles.categories} aria-label="Catégories">
          <div className={styles.categoriesDefilent}>
            {CATEGORIES.map((cat) => (
              <Link key={cat.code} to={`/catalogue?categorie=${encodeURIComponent(cat.libelle)}`} className={styles.categorie}>
                <Icone nom={cat.code} taille={20} />
                {cat.libelle}
              </Link>
            ))}
          </div>
        </nav>
      </header>
      <main className={styles.contenu}>
        <Outlet />
      </main>
      <footer className={styles.pied}>
        Boutique fictive · Projet de formation · Prix en euros TTC relevés chez TopAchat
      </footer>
    </>
  )
}
