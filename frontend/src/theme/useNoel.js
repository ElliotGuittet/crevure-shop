import { useEffect, useState } from 'react'

const CLE = 'crevure-noel'

// Noël est activé par défaut ; seul un choix « non » mémorisé le retire.
function lire() {
  try {
    return localStorage.getItem(CLE) !== 'non'
  } catch {
    return true
  }
}

export function useNoel() {
  const [noel, setNoel] = useState(lire)

  useEffect(() => {
    document.documentElement.toggleAttribute('data-noel', noel)
    try {
      localStorage.setItem(CLE, noel ? 'oui' : 'non')
    } catch {
      // choix non mémorisé, sans conséquence
    }
  }, [noel])

  return [noel, () => setNoel((n) => !n)]
}
