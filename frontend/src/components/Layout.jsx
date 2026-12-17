import { Link, NavLink, Outlet } from 'react-router-dom'
import { useTheme } from '../theme/useTheme'
import styles from './Layout.module.css'

const classeLien = ({ isActive }) => `${styles.lien} ${isActive ? styles.actif : ''}`

export default function Layout() {
  const [theme, basculerTheme] = useTheme()

  return (
    <>
      <header className={styles.entete}>
        <div className={styles.barre}>
          <Link to="/" className={styles.logo}>
            <span className="texte-degrade">Crevure</span> Shop
          </Link>
          <nav className={styles.nav}>
            <NavLink to="/" end className={classeLien}>Configurer</NavLink>
            <NavLink to="/catalogue" className={classeLien}>Catalogue</NavLink>
          </nav>
          <button
            className={styles.theme}
            onClick={basculerTheme}
            title={theme === 'sombre' ? 'Passer en thème clair' : 'Passer en thème sombre'}
            aria-label="Changer de thème"
          >
            {theme === 'sombre' ? '☀️' : '🌙'}
          </button>
        </div>
      </header>
      <main className={styles.contenu}>
        <Outlet />
      </main>
      <footer className={styles.pied}>
        Boutique fictive · Projet de formation · Prix en dollars (PCPartPicker, juillet 2025)
      </footer>
    </>
  )
}
