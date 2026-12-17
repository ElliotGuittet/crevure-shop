import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { CATEGORIES, ordreCategorie } from '../api/categories'
import { demanderMot, garderConfiguration, lireConfiguration } from '../api/client'
import Affinage from '../components/Affinage'
import CarteComposant from '../components/CarteComposant'
import Icone from '../components/Icone'
import { formaterPrix } from '../utils/format'
import styles from './Resultat.module.css'

function caracteristiques(piece) {
  if (!piece.resume) return []
  return piece.type === 'case' ? [piece.resume] : piece.resume.split(', ').filter(Boolean)
}

export default function Resultat() {
  const { reference } = useParams()
  const [config, setConfig] = useState(() => lireConfiguration(reference))

  // Après un changement de pièces, l’IA réécrit son mot ; une réponse devenue périmée est ignorée.
  useEffect(() => {
    if (!config?.motPerime) return
    let actif = true
    const terminer = (explication) => {
      if (!actif) return
      const maj = { ...config, explication, motPerime: false }
      garderConfiguration(maj)
      setConfig(maj)
    }
    demanderMot(config).then(terminer, () => terminer(config.explication))
    return () => {
      actif = false
    }
  }, [config])

  if (!config) {
    return (
      <div className={`carte ${styles.vide}`}>
        <h2>Config introuvable</h2>
        <p>Ce lien ne correspond à aucune configuration connue.</p>
        <Link to="/" className="btn btn-principal">Générer une config</Link>
      </div>
    )
  }

  const pieces = [...config.pieces].sort((a, b) => ordreCategorie(a.categorie) - ordreCategorie(b.categorie))
  const manquantes = CATEGORIES.filter(
    (cat) => cat.obligatoire && !pieces.some((p) => p.categorie === cat.libelle),
  )
  const ratio = config.budget ? Math.min(config.prixTotal / config.budget, 1) : 0
  const depasse = config.budget && config.prixTotal > config.budget

  return (
    <>
      {config.simulee && (
        <p className="bandeau-simule">
          Config simulée par le front : l'API de conseil du back n'est pas joignable.
        </p>
      )}
      <div className={styles.entete}>
        <div>
          <p className="surtitre">Configuration {reference.slice(0, 8)}</p>
          <h1>Ta config est prête</h1>
          <p>{pieces.length} pièces compatibles entre elles</p>
        </div>
        <div className={`carte ${styles.total}`}>
          <div className={styles.detailBudget}>Prix total</div>
          <div className={`prix ${styles.montant}`}>{formaterPrix(config.prixTotal)}</div>
          {config.budget && (
            <>
              <div className={styles.jauge}>
                <div
                  className={`${styles.remplissage} ${depasse ? styles.depasse : ''}`}
                  style={{ width: `${ratio * 100}%` }}
                />
              </div>
              <div className={styles.detailBudget}>
                {depasse
                  ? `Dépasse le budget de ${formaterPrix(config.prixTotal - config.budget)}`
                  : `${formaterPrix(config.budget - config.prixTotal)} restants sur ${formaterPrix(config.budget)}`}
              </div>
            </>
          )}
        </div>
        <Link to="/" className="btn">Nouvelle config</Link>
      </div>

      <div className={styles.grille}>
        <section className={`grille-produits ${styles.pieces}`} aria-label="Pièces de la configuration">
          {pieces.map((p) => (
            <CarteComposant
              key={p.id}
              composant={p}
              etiquette={p.impose ? 'Ton choix' : null}
              badges={caracteristiques(p)}
            />
          ))}
          {manquantes.map((cat) => (
            <div key={cat.code} className={styles.manque}>
              <div className="vignette"><Icone nom={cat.code} taille={36} /></div>
              <div>
                <div className={styles.cat}>{cat.libelle}</div>
                <div>Aucune pièce dans le budget</div>
              </div>
            </div>
          ))}
        </section>

        <aside className={styles.cote}>
          {!config.simulee && <Affinage config={config} onChange={setConfig} />}
          <div className={`carte ${styles.explication}`}>
            <h2>Le mot de l'IA</h2>
            <p aria-live="polite">
              {config.motPerime ? 'L’IA met à jour son mot…' : config.explication?.replaceAll('**', '')}
            </p>
          </div>
        </aside>
      </div>
    </>
  )
}
