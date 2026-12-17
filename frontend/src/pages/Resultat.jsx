import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { CATEGORIES, ordreCategorie } from '../api/categories'
import { lireConfiguration } from '../api/client'
import { formaterPrix } from '../utils/format'
import styles from './Resultat.module.css'

export default function Resultat() {
  const { reference } = useParams()
  const [config] = useState(() => lireConfiguration(reference))
  const [copie, setCopie] = useState(false)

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

  function copierLien() {
    navigator.clipboard.writeText(window.location.href).then(() => {
      setCopie(true)
      setTimeout(() => setCopie(false), 2000)
    })
  }

  return (
    <>
      {config.simulee && (
        <p className="bandeau-simule">
          ⚠️ Config simulée par le front : l'API de conseil du back n'est pas encore branchée.
        </p>
      )}
      <div className={styles.entete}>
        <div>
          <h1>Ta config est prête 🎉</h1>
          <p>{pieces.length} pièces · référence {reference.slice(0, 8)}</p>
        </div>
        <div className={styles.boutons}>
          <button className="btn" onClick={copierLien}>{copie ? '✓ Lien copié' : '🔗 Copier le lien'}</button>
          <Link to="/" className="btn">↻ Nouvelle config</Link>
        </div>
      </div>

      <div className={styles.grille}>
        <section className={`carte ${styles.liste}`}>
          {pieces.map((p) => {
            const cat = CATEGORIES.find((c) => c.libelle === p.categorie)
            return (
              <div key={p.id} className={styles.ligne}>
                <div className={styles.icone}>{cat?.icone ?? '🔧'}</div>
                <div>
                  <div className={styles.cat}>
                    {p.categorie}
                    {p.impose && <span className="badge badge-accent">Ton choix</span>}
                  </div>
                  <div className={styles.nom}>{p.marque} {p.nom}</div>
                </div>
                <div className={styles.prix}>{formaterPrix(p.prix)}</div>
              </div>
            )
          })}
          {manquantes.map((cat) => (
            <div key={cat.code} className={`${styles.ligne} ${styles.manque}`}>
              <div className={styles.icone}>{cat.icone}</div>
              <div>
                <div className={styles.cat}>{cat.libelle}</div>
                <div className={styles.nom}>Aucune pièce dans le budget</div>
              </div>
              <div />
            </div>
          ))}
        </section>

        <aside className={styles.cote}>
          <div className={`carte ${styles.total}`}>
            <div className={styles.detailBudget}>Prix total</div>
            <div className={`${styles.montant} texte-degrade`}>{formaterPrix(config.prixTotal)}</div>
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
          <div className={`carte ${styles.explication}`}>
            <h3>💬 Le mot de l'IA</h3>
            <p>{config.explication}</p>
          </div>
        </aside>
      </div>
    </>
  )
}
