import { useEffect, useState } from 'react'

// Temporaire : sert à choisir la police des titres en essayant dans l'appli.
export const POLICES_TITRES = [
  'Chakra Petch',
  'Space Grotesk',
  'Archivo',
  'Oxanium',
  'Sora',
  'Exo 2',
  'Bai Jamjuree',
  'Russo One',
]

const CLE = 'crevure-police-titres'

function lire() {
  try {
    return localStorage.getItem(CLE) ?? POLICES_TITRES[0]
  } catch {
    return POLICES_TITRES[0]
  }
}

export function usePoliceTitres() {
  const [police, setPolice] = useState(lire)

  useEffect(() => {
    document.documentElement.style.setProperty('--police-titres', `'${police}', sans-serif`)
    try {
      localStorage.setItem(CLE, police)
    } catch {
      // police non mémorisée, sans conséquence
    }
  }, [police])

  return [police, setPolice]
}
