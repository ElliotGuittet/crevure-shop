import { useState } from 'react'
import { affinerConfiguration } from '../api/client'
import styles from './Affinage.module.css'

const EXEMPLES = ['Moins cher', 'Une meilleure carte graphique']

export default function Affinage({ config, onChange }) {
  const [message, setMessage] = useState('')
  const [echanges, setEchanges] = useState([])
  const [enCours, setEnCours] = useState(false)

  async function envoyer(texte) {
    const demande = texte.trim()
    if (!demande || enCours) return
    setEnCours(true)
    try {
      const resultat = await affinerConfiguration(config, demande)
      onChange(resultat)
      setEchanges((e) => [...e, { demande, reponse: resultat.explication }])
      setMessage('')
    } catch (err) {
      setEchanges((e) => [...e, { demande, reponse: err.detail ?? 'La demande a échoué. Réessaie.', erreur: true }])
    }
    setEnCours(false)
  }

  return (
    <div className={`carte ${styles.affinage}`}>
      <h2>Affiner ma config</h2>
      <ul className={styles.echanges} aria-live="polite">
        {echanges.map((e, i) => (
          <li key={i}>
            <strong>{e.demande}</strong>
            <p className={e.erreur ? styles.erreur : undefined}>{e.reponse}</p>
          </li>
        ))}
      </ul>
      <div className={styles.exemples}>
        {EXEMPLES.map((exemple) => (
          <button key={exemple} type="button" className="btn" disabled={enCours} onClick={() => envoyer(exemple)}>
            {exemple}
          </button>
        ))}
      </div>
      <form
        className={styles.saisie}
        onSubmit={(e) => {
          e.preventDefault()
          envoyer(message)
        }}
      >
        <input
          aria-label="Ce que tu veux changer"
          placeholder="Ex. : encore moins cher"
          maxLength={200}
          value={message}
          onChange={(e) => setMessage(e.target.value)}
        />
        <button className="btn btn-principal" disabled={enCours || !message.trim()}>
          {enCours ? 'En cours…' : 'Envoyer'}
        </button>
      </form>
    </div>
  )
}
