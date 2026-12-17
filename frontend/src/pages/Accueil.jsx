import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { CATEGORIES } from '../api/categories'
import { demanderConseil, listerComposants } from '../api/client'
import GenerationEnCours from '../components/GenerationEnCours'
import { formaterPrix } from '../utils/format'
import styles from './Accueil.module.css'

const BUDGETS = [600, 1000, 1500, 2500]

export default function Accueil() {
  const navigate = useNavigate()
  const [mode, setMode] = useState('budget')
  const [budget, setBudget] = useState(1000)
  const [composants, setComposants] = useState([])
  const [choix, setChoix] = useState({})
  const [enCours, setEnCours] = useState(false)
  const [erreur, setErreur] = useState(null)

  useEffect(() => {
    listerComposants().then(({ composants }) => setComposants(composants))
  }, [])

  const parCategorie = useMemo(() => {
    const groupes = {}
    for (const c of composants) {
      if (c.prix == null) continue
      ;(groupes[c.categorie] ??= []).push(c)
    }
    return groupes
  }, [composants])

  const piecesChoisies = Object.values(choix).filter(Boolean).map(Number)
  const totalImpose = piecesChoisies
    .map((id) => composants.find((c) => c.id === id)?.prix ?? 0)
    .reduce((a, b) => a + b, 0)

  const peutEnvoyer = budget > 0 && (mode === 'budget' || piecesChoisies.length > 0)

  async function envoyer(e) {
    e.preventDefault()
    setEnCours(true)
    setErreur(null)
    try {
      const resultat = await demanderConseil({
        budget: Number(budget),
        pieces: mode === 'pieces' ? piecesChoisies : [],
      })
      navigate(`/config/${resultat.reference}`)
    } catch (err) {
      setErreur(err.status === 400 && err.detail
        ? err.detail
        : `L'IA n'a pas pu générer de configuration (${err.message}). Réessaie dans un instant.`)
      setEnCours(false)
    }
  }

  if (enCours) return <GenerationEnCours />

  return (
    <>
      <section className={styles.hero}>
        <h1 className={styles.titre}>
          Ton PC sur mesure, <span className="texte-degrade">conseillé par l'IA</span>
        </h1>
        <p className={styles.sousTitre}>
          Donne ton budget, ou les pièces que tu as déjà choisies : notre IA complète la config
          avec des pièces réelles et compatibles, et t'explique ses choix.
        </p>
      </section>

      <form className={`carte ${styles.formulaire}`} onSubmit={envoyer}>
        <div className={styles.onglets} role="tablist">
          <button
            type="button"
            role="tab"
            aria-selected={mode === 'budget'}
            className={`${styles.onglet} ${mode === 'budget' ? styles.ongletActif : ''}`}
            onClick={() => setMode('budget')}
          >
            💰 J'ai un budget
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={mode === 'pieces'}
            className={`${styles.onglet} ${mode === 'pieces' ? styles.ongletActif : ''}`}
            onClick={() => setMode('pieces')}
          >
            🧩 J'ai déjà des pièces
          </button>
        </div>

        <label className={styles.label} htmlFor="budget">
          {mode === 'budget' ? 'Ton budget total' : 'Budget restant pour compléter'}
        </label>
        <div className={styles.champBudget}>
          <input
            id="budget"
            type="number"
            min="1"
            step="1"
            value={budget}
            onChange={(e) => setBudget(e.target.value)}
          />
          <span className={styles.devise}>€</span>
        </div>
        <div className={styles.raccourcis}>
          {BUDGETS.map((b) => (
            <button
              type="button"
              key={b}
              className={`${styles.raccourci} ${Number(budget) === b ? styles.raccourciActif : ''}`}
              onClick={() => setBudget(b)}
            >
              {formaterPrix(b)}
            </button>
          ))}
        </div>

        {mode === 'pieces' && (
          <>
            <div className={styles.pieces}>
              {CATEGORIES.map((cat) => (
                <label key={cat.code} className={styles.piece}>
                  <span>{cat.icone} {cat.libelle}</span>
                  <select
                    value={choix[cat.code] ?? ''}
                    onChange={(e) => setChoix({ ...choix, [cat.code]: e.target.value })}
                  >
                    <option value="">L'IA choisit</option>
                    {(parCategorie[cat.libelle] ?? []).map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.marque} {c.nom} · {formaterPrix(c.prix)}
                      </option>
                    ))}
                  </select>
                </label>
              ))}
            </div>
            <p className={styles.recap}>
              {piecesChoisies.length
                ? `${piecesChoisies.length} pièce(s) imposée(s) pour ${formaterPrix(totalImpose)}.`
                : 'Choisis au moins une pièce : l’IA complète le reste.'}
            </p>
          </>
        )}

        {erreur && <p className={styles.erreur}>{erreur}</p>}

        <div className={styles.actions}>
          <button className="btn btn-principal" disabled={!peutEnvoyer}>
            ✨ Générer ma config
          </button>
        </div>
      </form>

      <section className={styles.atouts}>
        <div className={`carte ${styles.atout}`}>
          <h3>🔍 Pièces réelles</h3>
          <p>L'IA choisit uniquement dans notre catalogue, jamais de pièce inventée.</p>
        </div>
        <div className={`carte ${styles.atout}`}>
          <h3>🧮 Prix vérifiés</h3>
          <p>Le total est recalculé à partir de la base, pas par le modèle.</p>
        </div>
        <div className={`carte ${styles.atout}`}>
          <h3>💬 Choix expliqués</h3>
          <p>Chaque config arrive avec une explication en français.</p>
        </div>
      </section>
    </>
  )
}
