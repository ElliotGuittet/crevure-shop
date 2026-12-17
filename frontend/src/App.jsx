import { useEffect, useState } from 'react'
import Prompt from './Prompt'

const TAILLE_PAGE = 50

function formaterPrix(prix) {
  return prix == null ? '—' : `${Number(prix).toFixed(2)} $`
}

export default function App() {
  const [page, setPage] = useState(0)
  const [resultat, setResultat] = useState(null)
  const [erreur, setErreur] = useState(null)

  useEffect(() => {
    fetch(`/api/composants?page=${page}&size=${TAILLE_PAGE}`)
      .then((reponse) => {
        if (!reponse.ok) throw new Error(`Erreur ${reponse.status}`)
        return reponse.json()
      })
      .then((donnees) => {
        setErreur(null)
        setResultat(donnees)
      })
      .catch((e) => setErreur(e.message))
  }, [page])

  if (erreur) return <main><h1>Crevure Shop</h1><p className="erreur">Impossible de charger les composants : {erreur}</p></main>
  if (!resultat) return <main><h1>Crevure Shop</h1><p>Chargement…</p></main>

  const { content: composants, page: infos } = resultat

  return (
    <main>
      <h1>Crevure Shop</h1>
      <Prompt />
      <p>{infos.totalElements} composants</p>
      <table>
        <thead>
          <tr><th>Catégorie</th><th>Marque</th><th>Nom</th><th>Prix</th></tr>
        </thead>
        <tbody>
          {composants.map((c) => (
            <tr key={c.id}>
              <td>{c.categorie}</td><td>{c.marque}</td><td>{c.nom}</td><td className="prix">{formaterPrix(c.prix)}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {infos.totalPages > 1 && (
        <nav>
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>Précédent</button>
          <span>Page {page + 1} / {infos.totalPages}</span>
          <button disabled={page + 1 >= infos.totalPages} onClick={() => setPage(page + 1)}>Suivant</button>
        </nav>
      )}
    </main>
  )
}
