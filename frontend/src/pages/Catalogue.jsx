import { useEffect, useMemo, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { CATEGORIES } from '../api/categories'
import { listerComposants } from '../api/client'
import CarteComposant from '../components/CarteComposant'
import Icone from '../components/Icone'
import styles from './Catalogue.module.css'

export default function Catalogue() {
  const [composants, setComposants] = useState(null)
  const [simule, setSimule] = useState(false)
  const [parametres, setParametres] = useSearchParams()
  const [marque, setMarque] = useState('')
  const [tri, setTri] = useState('prix-asc')
  const [avecPrix, setAvecPrix] = useState(true)

  const categorie = parametres.get('categorie') ?? ''
  const recherche = parametres.get('q') ?? ''

  function changerParametre(cle, valeur) {
    const suivants = new URLSearchParams(parametres)
    if (valeur) suivants.set(cle, valeur)
    else suivants.delete(cle)
    setParametres(suivants, { replace: true })
  }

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
        <p className="surtitre">Catalogue</p>
        <h1>{categorie || 'Toutes les pièces'}</h1>
        <p>Les pièces parmi lesquelles le configurateur fait ses choix.</p>
      </div>
      {simule && (
        <p className="bandeau-simule">Backend injoignable : affichage des données fictives.</p>
      )}

      <div className={styles.filtres}>
        <label className={styles.masque} htmlFor="recherche-catalogue">Rechercher</label>
        <input
          id="recherche-catalogue"
          className={styles.recherche}
          type="search"
          placeholder="Rechercher une pièce…"
          value={recherche}
          onChange={(e) => changerParametre('q', e.target.value)}
        />
        <select value={marque} onChange={(e) => setMarque(e.target.value)} aria-label="Marque">
          <option value="">Toutes les marques</option>
          {marques.map((m) => <option key={m}>{m}</option>)}
        </select>
        <select value={tri} onChange={(e) => setTri(e.target.value)} aria-label="Tri">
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
          onClick={() => changerParametre('categorie', '')}
        >
          Tout
        </button>
        {CATEGORIES.map((cat) => (
          <button
            key={cat.code}
            className={`${styles.puce} ${categorie === cat.libelle ? styles.puceActive : ''}`}
            onClick={() => changerParametre('categorie', cat.libelle)}
          >
            <Icone nom={cat.code} taille={18} /> {cat.libelle}
          </button>
        ))}
      </div>

      {composants == null ? (
        <p>Chargement…</p>
      ) : (
        <>
          <p className={styles.compte}>{affiches.length} pièce(s)</p>
          <div className="grille-produits">
            {affiches.map((c) => <CarteComposant key={c.id} composant={c} />)}
          </div>
        </>
      )}
    </>
  )
}
