import { Link } from 'react-router-dom'
import { categorieParLibelle } from '../api/categories'
import { formaterPrix } from '../utils/format'
import Icone from './Icone'
import styles from './CarteComposant.module.css'

export default function CarteComposant({ composant, badges = [], etiquette = null, action = null }) {
  const code = composant.type ?? categorieParLibelle(composant.categorie)?.code
  return (
    <article className={styles.tuile}>
      <Link to={`/composant/${composant.id}`} className={styles.visuel} aria-hidden="true" tabIndex={-1}>
        {composant.imageUrl
          ? <img src={composant.imageUrl} alt="" loading="lazy" className={styles.photo} />
          : <Icone nom={code} taille={48} />}
        {etiquette && <span className={`badge badge-accent ${styles.etiquette}`}>{etiquette}</span>}
      </Link>
      <div className={styles.infos}>
        <div className={styles.cat}>{composant.categorie} · {composant.marque}</div>
        <h3 className={styles.nom} title={composant.nom}>
          <Link to={`/composant/${composant.id}`}>{composant.nom}</Link>
        </h3>
        {badges.length > 0 && (
          <div className={styles.badges}>
            {badges.map((b) => <span key={b} className="badge">{b}</span>)}
          </div>
        )}
      </div>
      <div className={styles.pied}>
        <span className={`prix ${styles.prix} ${composant.prix == null ? styles.indispo : ''}`}>
          {formaterPrix(composant.prix)}
        </span>
        {action}
      </div>
    </article>
  )
}
