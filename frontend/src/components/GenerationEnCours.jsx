import { useEffect, useState } from 'react'
import styles from './GenerationEnCours.module.css'

// Étapes du parcours IA décrit dans CLAUDE.md. Le front ne reçoit pas l'avancement réel :
// on fait défiler les étapes pour rendre l'attente lisible.
const ETAPES = [
  'Recherche des pièces compatibles dans le catalogue',
  "L'IA choisit les pièces et prépare son explication",
  'Vérification des prix et de la compatibilité',
]

export default function GenerationEnCours() {
  const [courante, setCourante] = useState(0)

  useEffect(() => {
    const minuteur = setInterval(() => setCourante((i) => Math.min(i + 1, ETAPES.length - 1)), 4000)
    return () => clearInterval(minuteur)
  }, [])

  return (
    <div className={`carte ${styles.boite}`} role="status" aria-live="polite">
      <p className="surtitre">Montage en cours</p>
      <h2>On assemble ton PC…</h2>
      <div className={styles.barre}><div className={styles.curseur} /></div>
      <ol className={styles.etapes}>
        {ETAPES.map((etape, i) => (
          <li
            key={etape}
            className={`${styles.etape} ${i < courante ? styles.faite : ''} ${i === courante ? styles.courante : ''}`}
          >
            <span className={styles.marque}>{i < courante ? 'OK' : i === courante ? '…' : '—'}</span> {etape}
          </li>
        ))}
      </ol>
      <p className={styles.note}>Le modèle tourne sur processeur : compte jusqu'à une minute.</p>
    </div>
  )
}
