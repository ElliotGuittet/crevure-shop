import { useState } from 'react'

export default function Prompt() {
  const [prompt, setPrompt] = useState('')
  const [reponse, setReponse] = useState('')
  const [enCours, setEnCours] = useState(false)

  function envoyer(e) {
    e.preventDefault()
    setEnCours(true)
    setReponse('')
    fetch('/api/ia/prompt', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ prompt }),
    })
      .then((r) => {
        if (!r.ok) throw new Error(`Erreur ${r.status}`)
        return r.json()
      })
      .then((donnees) => setReponse(donnees.reponse))
      .catch((err) => setReponse(err.message))
      .finally(() => setEnCours(false))
  }

  return (
    <section className="prompt">
      <form onSubmit={envoyer}>
        <input value={prompt} onChange={(e) => setPrompt(e.target.value)} placeholder="Pose ta question au modèle" />
        <button disabled={enCours || !prompt.trim()}>{enCours ? 'Réponse en cours…' : 'Envoyer'}</button>
      </form>
      {reponse && <p className="reponse">{reponse}</p>}
    </section>
  )
}
