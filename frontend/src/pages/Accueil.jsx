import { useEffect, useMemo, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { CATEGORIES, categorieParLibelle } from '../api/categories'
import { demanderConseil, listerComposants } from '../api/client'
import CarteComposant from '../components/CarteComposant'
import GenerationEnCours from '../components/GenerationEnCours'
import Icone from '../components/Icone'
import { formaterPrix } from '../utils/format'
import styles from './Accueil.module.css'

const BUDGETS = [600, 1000, 1500, 2500]

function prixMedian(pieces) {
  const triees = [...pieces].sort((a, b) => a.prix - b.prix)
  return triees[Math.floor(triees.length / 2)]
}

export default function Accueil() {
  const navigate = useNavigate()
  const pieceAjoutee = useLocation().state?.ajouter
  const codeAjoute = pieceAjoutee && categorieParLibelle(pieceAjoutee.categorie)?.code
  const [mode, setMode] = useState(codeAjoute ? 'pieces' : 'budget')
  const [budget, setBudget] = useState(1000)
  const [composants, setComposants] = useState([])
  const [choix, setChoix] = useState(codeAjoute ? { [codeAjoute]: String(pieceAjoutee.id) } : {})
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

  const selection = useMemo(
    () => CATEGORIES.map((cat) => parCategorie[cat.libelle]).filter(Boolean).map(prixMedian),
    [parCategorie],
  )

  const piecesChoisies = Object.values(choix).filter(Boolean).map(Number)
  const detailChoisies = piecesChoisies.map((id) => composants.find((c) => c.id === id)).filter(Boolean)
  const totalImpose = detailChoisies.reduce((total, c) => total + (c.prix ?? 0), 0)

  const peutEnvoyer = budget > 0 && (mode === 'budget' || piecesChoisies.length > 0)

  function ajouter(composant) {
    const code = categorieParLibelle(composant.categorie)?.code
    if (!code) return
    setMode('pieces')
    setChoix({ ...choix, [code]: String(composant.id) })
  }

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
    <div className={styles.page}>
      <aside className={styles.colonne}>
        <form className={`carte ${styles.configurateur}`} onSubmit={envoyer}>
          <div className={styles.tete}>
            <p className="surtitre">Configurateur assisté</p>
            <h1 className={styles.titre}>Ton PC, monté pièce par pièce</h1>
            <p className={styles.intro}>
              Donne un budget ou les pièces que tu as déjà. On complète avec des pièces du catalogue,
              compatibles entre elles, et l'IA t'explique ses choix.
            </p>
          </div>

          <div className={styles.onglets} role="tablist">
            <button
              type="button"
              role="tab"
              aria-selected={mode === 'budget'}
              className={`${styles.onglet} ${mode === 'budget' ? styles.ongletActif : ''}`}
              onClick={() => setMode('budget')}
            >
              J'ai un budget
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={mode === 'pieces'}
              className={`${styles.onglet} ${mode === 'pieces' ? styles.ongletActif : ''}`}
              onClick={() => setMode('pieces')}
            >
              J'ai déjà des pièces
            </button>
          </div>

          <div className={styles.corps}>
            <label className={styles.label} htmlFor="budget">
              {mode === 'budget' ? 'Budget total' : 'Budget restant pour compléter'}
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
              <span className={styles.devise}>€ TTC</span>
            </div>
            <div className={styles.raccourcis}>
              {BUDGETS.map((b) => (
                <button
                  type="button"
                  key={b}
                  className={`${styles.raccourci} ${Number(budget) === b ? styles.raccourciActif : ''}`}
                  onClick={() => setBudget(b)}
                >
                  {b.toLocaleString('fr-FR')} €
                </button>
              ))}
            </div>

            {mode === 'pieces' && (
              <div className={styles.pieces}>
                {CATEGORIES.map((cat) => (
                  <label key={cat.code} className={styles.piece}>
                    <span><Icone nom={cat.code} taille={16} /> {cat.libelle}</span>
                    <select
                      value={choix[cat.code] ?? ''}
                      onChange={(e) => setChoix({ ...choix, [cat.code]: e.target.value })}
                    >
                      <option value="">L'IA choisit</option>
                      {(parCategorie[cat.libelle] ?? []).map((c) => (
                        <option key={c.id} value={c.id}>
                          {c.nom} · {formaterPrix(c.prix)}
                        </option>
                      ))}
                    </select>
                  </label>
                ))}
              </div>
            )}

            {erreur && <p className={styles.erreur} role="alert">{erreur}</p>}

            <button className={`btn btn-principal ${styles.generer}`} disabled={!peutEnvoyer}>
              Générer ma configuration
            </button>
            <ul className={styles.garanties}>
              <li>Uniquement des pièces réelles du catalogue</li>
              <li>Compatibilité et total vérifiés par la boutique</li>
              <li>Chaque choix expliqué en français</li>
            </ul>
          </div>
        </form>

        {mode === 'pieces' && (
          <section className={`carte ${styles.choisies}`} aria-label="Pièces déjà choisies">
            <div className={styles.choisiesTete}>
              <h2>Pièces déjà choisies</h2>
              <span className={styles.compte}>{detailChoisies.length} pièce(s)</span>
            </div>
            {detailChoisies.length === 0 ? (
              <p className={styles.vide}>Choisis au moins une pièce : on complète le reste.</p>
            ) : (
              detailChoisies.map((c) => (
                <div key={c.id} className={styles.choisie}>
                  <div className="vignette">
                    {c.imageUrl
                      ? <img src={c.imageUrl} alt="" className={styles.miniature} />
                      : <Icone nom={c.type ?? categorieParLibelle(c.categorie)?.code} taille={28} />}
                  </div>
                  <div className={styles.choisieInfos}>
                    <div className={styles.choisieNom}>{c.nom}</div>
                    <div className={styles.choisieCat}>{c.categorie} · {c.marque}</div>
                  </div>
                  <span className="prix">{formaterPrix(c.prix)}</span>
                </div>
              ))
            )}
            <div className={styles.choisiesTotal}>
              <span>Déjà dépensé</span>
              <span className="prix">{formaterPrix(totalImpose)}</span>
            </div>
          </section>
        )}
      </aside>

      <section className={styles.catalogue}>
        <div className={styles.catalogueTete}>
          <div>
            <h2>Dans le catalogue</h2>
            <p>Une pièce de milieu de gamme par catégorie</p>
          </div>
          <Link to="/catalogue">Tout voir</Link>
        </div>
        <div className="grille-produits">
          {selection.map((c) => {
            const dejaAjoutee = piecesChoisies.includes(c.id)
            return (
              <CarteComposant
                key={c.id}
                composant={c}
                action={
                  <button
                    type="button"
                    className="btn btn-contour"
                    onClick={() => ajouter(c)}
                    disabled={dejaAjoutee}
                  >
                    {dejaAjoutee ? 'Ajoutée' : 'Ajouter'}
                  </button>
                }
              />
            )
          })}
        </div>
      </section>
    </div>
  )
}
