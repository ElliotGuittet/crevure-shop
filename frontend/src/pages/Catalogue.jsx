import { useEffect, useMemo, useState } from 'react'
import { CATEGORIES } from '../api/categories'
import { listerComposants } from '../api/client'
import CarteComposant from '../components/CarteComposant'
import styles from './Catalogue.module.css'

export default function Catalogue() {
  const [composants, setComposants] = useState(null)
  const [simule, setSimule] = useState(false)
  const [categorie, setCategorie] = useState('')
  const [recherche, setRecherche] = useState('')
  const [marque, setMarque] = useState('')
  const [tri, setTri] = useState('prix-asc')
  const [avecPrix, setAvecPrix] = useState(true)

  useEffect(() => {
    listerComposants().then(({ composants, simule }) => {
      setComposants(composants)
      setSimule(simule)
    })
  }, [])

  const marques = useMemo(
    () => [...new Set((composants ?? []).map((c) => c.marque).filter(Boolean))].sort(),
    [composants],
  )

  const affiches = useMemo(() => {
    const terme = recherche.trim().toLowerCase()
    return (composants ?? [])
      .filter((c) => !categorie || c.categorie === categorie)
      .filter((c) => !marque || c.marque === marque)
      .filter((c) => !avecPrix || c.prix != null)
      .filter((c) => !terme || `${c.marque} ${c.nom}`.toLowerCase().includes(terme))
      .sort((a, b) => {
        if (tri === 'nom') return a.nom.localeCompare(b.nom)
        const pa = a.prix ?? Infinity
        const pb = b.prix ?? Infinity
        return tri === 'prix-asc' ? pa - pb : pb - pa
      })
  }, [composants, categorie, marque, recherche, tri, avecPrix])

  return (
    <>
      <div className={styles.entete}>
        <h1>Catalogue</h1>
        <p>Toutes les pièces parmi lesquelles l'IA fait ses choix.</p>
      </div>
      {simule && (
        <p className="bandeau-simule">⚠️ Backend injoignable : affichage des données fictives.</p>
      )}

      <div className={styles.filtres}>
        <input
          className={styles.recherche}
          type="search"
          placeholder="Rechercher une pièce…"
          value={recherche}
          onChange={(e) => setRecherche(e.target.value)}
        />
        <select value={marque} onChange={(e) => setMarque(e.target.value)}>
          <option value="">Toutes les marques</option>
          {marques.map((m) => <option key={m}>{m}</option>)}
        </select>
        <select value={tri} onChange={(e) => setTri(e.target.value)}>
          <option value="prix-asc">Prix croissant</option>
          <option value="prix-desc">Prix décroissant</option>
          <option value="nom">Nom</option>
        </select>
        <label className={styles.case}>
          <input type="checkbox" checked={avecPrix} onChange={(e) => setAvecPrix(e.target.checked)} />
          Avec prix seulement
        </label>
      </div>

      <div className={styles.puces}>
        <button
          className={`${styles.puce} ${!categorie ? styles.puceActive : ''}`}
          onClick={() => setCategorie('')}
        >
          Tout
        </button>
        {CATEGORIES.map((cat) => (
          <button
            key={cat.code}
            className={`${styles.puce} ${categorie === cat.libelle ? styles.puceActive : ''}`}
            onClick={() => setCategorie(cat.libelle)}
          >
            {cat.icone} {cat.libelle}
          </button>
        ))}
      </div>

      {composants == null ? (
        <p>Chargement…</p>
      ) : (
        <>
          <p className={styles.compte}>{affiches.length} pièce(s)</p>
          <div className={styles.grille}>
            {affiches.map((c) => <CarteComposant key={c.id} composant={c} />)}
          </div>
        </>
      )}
    </>
  )
}
