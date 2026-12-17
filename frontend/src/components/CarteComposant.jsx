import { categorieParLibelle } from '../api/categories'
import { formaterPrix } from '../utils/format'
import styles from './CarteComposant.module.css'

export default function CarteComposant({ composant }) {
  const categorie = categorieParLibelle(composant.categorie)
  return (
    <article className={`carte ${styles.carte}`}>
      <div className={styles.tete}>
        <span>{categorie?.icone} {composant.categorie}</span>
      </div>
      <h3 className={styles.nom}>{composant.nom}</h3>
      <span className={styles.marque}>{composant.marque}</span>
      <span className={`${styles.prix} ${composant.prix == null ? styles.indispo : ''}`}>
        {formaterPrix(composant.prix)}
      </span>
    </article>
  )
}
