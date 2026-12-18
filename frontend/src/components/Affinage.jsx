import { useEffect, useState } from 'react'
import { affinerConfiguration, garderEchanges, lireEchanges } from '../api/client'
import styles from './Affinage.module.css'

export default function Affinage({ config, onChange }) {
  const [message, setMessage] = useState('')
  const [echanges, setEchanges] = useState(() => lireEchanges(config.reference))
  const [enCours, setEnCours] = useState(false)

  useEffect(() => garderEchanges(config.reference, echanges), [config.reference, echanges])

  async function envoyer(texte) {
    const demande = texte.trim()
    if (!demande || enCours) return
    setEnCours(true)
    try {
      const { config: nouvelle, reponse } = await affinerConfiguration(config, demande)
      onChange(nouvelle)
      setEchanges((e) => [...e, { demande, reponse }])
      setMessage('')
    } catch (err) {
      setEchanges((e) => [...e, { demande, reponse: err.detail ?? 'La demande a échoué. Réessaie.', erreur: true }])
    }
    setEnCours(false)
  }

  return (
    <div className={`carte ${styles.affinage}`}>
      <h2>Affiner ma config</h2>
      <p className={styles.aide}>Dis ce que tu veux changer : moins cher, une meilleure carte graphique, 200 € de plus…</p>
      <ul className={styles.echanges} aria-live="polite">
        {echanges.map((e, i) => (
          <li key={i}>
            <strong>{e.demande}</strong>
            <p className={e.erreur ? styles.erreur : undefined}>{e.reponse}</p>
          </li>
        ))}
      </ul>
      <form
        className={styles.saisie}
        onSubmit={(e) => {
          e.preventDefault()
          envoyer(message)
        }}
      >
        <input
          aria-label="Ce que tu veux changer"
          placeholder="Ex. : moins cher"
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
