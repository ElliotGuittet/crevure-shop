import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { categorieParLibelle } from '../api/categories'
import { lireAvis, lireComposant } from '../api/client'
import Icone from '../components/Icone'
import { formaterPrix } from '../utils/format'
import styles from './FichePiece.module.css'

export default function FichePiece() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [fiche, setFiche] = useState(null)
  const [erreur, setErreur] = useState(null)
  const [avisRecu, setAvisRecu] = useState(null)

  useEffect(() => {
    let actif = true
    lireAvis(id)
      .then((resultat) => actif && setAvisRecu({ id, ...resultat }))
      .catch(() => actif && setAvisRecu({ id, texte: null, ia: false }))
    lireComposant(id)
      .then((resultat) => actif && setFiche(resultat))
      .catch((err) => actif && setErreur(err.status === 404 ? 'Cette pièce n’existe pas.' : err.message))
    return () => {
      actif = false
    }
  }, [id])

  if (erreur) {
    return (
      <div className={`carte ${styles.vide}`}>
        <h1>Pièce introuvable</h1>
        <p>{erreur}</p>
        <Link to="/catalogue" className="btn">Retour au catalogue</Link>
      </div>
    )
  }
  if (!fiche) return <p>Chargement…</p>

  const { composant, caracteristiques } = fiche
  const avis = avisRecu?.id === id ? avisRecu : null
  const code = composant.type ?? categorieParLibelle(composant.categorie)?.code

  return (
    <>
      <nav className={styles.fil} aria-label="Fil d'Ariane">
        <Link to="/catalogue">Catalogue</Link>
        <span aria-hidden="true">/</span>
        <Link to={`/catalogue?categorie=${encodeURIComponent(composant.categorie)}`}>{composant.categorie}</Link>
      </nav>

      <div className={styles.page}>
        <div className={styles.visuel}>
          {composant.imageUrl
            ? <img src={composant.imageUrl} alt={composant.nom} className={styles.photo} />
            : <Icone nom={code} taille={120} />}
        </div>

        <section className={styles.infos}>
          <p className="surtitre">{composant.categorie} · {composant.marque}</p>
          <h1 className={styles.nom}>{composant.nom}</h1>
          <div className={`prix ${styles.prix}`}>{formaterPrix(composant.prix)}</div>
          <div className={styles.actions}>
            <button
              type="button"
              className="btn btn-principal"
              onClick={() => navigate('/', { state: { ajouter: composant } })}
            >
              Ajouter à ma config
            </button>
            <button type="button" className="btn" onClick={() => navigate(-1)}>Retour</button>
          </div>

          <div className={styles.avis} aria-live="polite">
            <h2>Le mot de l'IA</h2>
            {avis === null && <p className={styles.attente}>L'IA rédige son avis…</p>}
            {avis?.texte && <p>{avis.texte}</p>}
            {avis && !avis.ia && <p className={styles.note}>L'IA n'a pas répondu à temps : résumé écrit par la boutique.</p>}
          </div>

          <h2 className={styles.titreFiche}>Caractéristiques</h2>
          <dl className={styles.fiche}>
            {caracteristiques.map((c) => (
              <div key={c.libelle} className={styles.ligne}>
                <dt>{c.libelle}</dt>
                <dd>{c.valeur}</dd>
              </div>
            ))}
          </dl>
        </section>
      </div>
    </>
  )
}
