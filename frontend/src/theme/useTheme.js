import { useEffect, useState } from 'react'

const CLE = 'crevure-theme'

// localStorage peut être indisponible (navigation privée, iframe) : on retombe sur le thème sombre.
function lire() {
  try {
    return localStorage.getItem(CLE) ?? 'sombre'
  } catch {
    return 'sombre'
  }
}

export function useTheme() {
  const [theme, setTheme] = useState(lire)

  useEffect(() => {
    document.documentElement.dataset.ambiance = theme
    try {
      localStorage.setItem(CLE, theme)
    } catch {
      // thème non mémorisé, sans conséquence
    }
  }, [theme])

  return [theme, () => setTheme((t) => (t === 'sombre' ? 'clair' : 'sombre'))]
}
