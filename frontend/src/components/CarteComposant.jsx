import { categorieParLibelle } from '../api/categories'
import { formaterPrix } from '../utils/format'
import Icone from './Icone'
import styles from './CarteComposant.module.css'

export default function CarteComposant({ composant, badges = [], etiquette = null, action = null }) {
  const code = composant.type ?? categorieParLibelle(composant.categorie)?.code
  return (
    <article className={styles.ligne}>
      <div className="vignette"><Icone nom={code} taille={36} /></div>
      <div className={styles.infos}>
        <div className={styles.cat}>{composant.categorie} · {composant.marque}</div>
        <h3 className={styles.nom}>{composant.nom}</h3>
        {(etiquette || badges.length > 0) && (
          <div className={styles.badges}>
            {etiquette && <span className="badge badge-accent">{etiquette}</span>}
            {badges.map((b) => <span key={b} className="badge">{b}</span>)}
          </div>
        )}
      </div>
      <div className={styles.droite}>
        <span className={`prix ${styles.prix} ${composant.prix == null ? styles.indispo : ''}`}>
          {formaterPrix(composant.prix)}
        </span>
        {action}
      </div>
    </article>
  )
}
