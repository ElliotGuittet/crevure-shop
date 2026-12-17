// Données de démonstration, reprises de R__donnees_fictives.sql.
// Servent quand le backend ne répond pas ou que la route n'existe pas encore.
import { CATEGORIES, categorieParLibelle } from './categories'

const lib = (code) => CATEGORIES.find((c) => c.code === code).libelle

export const COMPOSANTS_FICTIFS = [
  [1, 'cpu', 'AMD', 'Ryzen 5 7600', 199.99],
  [2, 'cpu', 'AMD', 'Ryzen 7 7800X3D', 449.0],
  [3, 'cpu', 'Intel', 'Core i5-14400F', 189.5],
  [4, 'motherboard', 'MSI', 'B650 Gaming Plus WiFi', 179.99],
  [5, 'motherboard', 'ASUS', 'Prime B760M-A', 129.0],
  [6, 'video-card', 'NVIDIA', 'GeForce RTX 4060', 299.99],
  [7, 'video-card', 'AMD', 'Radeon RX 7800 XT', 499.0],
  [8, 'memory', 'Corsair', 'Vengeance DDR5 32 Go 6000', 109.99],
  [9, 'memory', 'Kingston', 'Fury Beast DDR5 16 Go 5600', 54.99],
  [10, 'internal-hard-drive', 'Samsung', '990 EVO 1 To', 89.99],
  [11, 'internal-hard-drive', 'Crucial', 'P3 Plus 2 To', 119.0],
  [12, 'power-supply', 'Corsair', 'RM750e 750 W', 99.99],
  [13, 'case', 'Fractal', 'Pop Air', 79.99],
  [14, 'cpu-cooler', 'Thermalright', 'Peerless Assassin 120', 39.9],
  [15, 'video-card', 'NVIDIA', 'GeForce RTX 4070 Super', null],
].map(([id, code, marque, nom, prix]) => ({ id, categorie: lib(code), marque, nom, prix }))

const attendre = (ms) => new Promise((r) => setTimeout(r, ms))

// Identifiant local : crypto.randomUUID() n'existe pas en HTTP hors localhost (cas de la VM).
export function genererReference() {
  return `${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 10)}`
}

// Simulation naïve : pour chaque catégorie, la pièce la plus chère qui rentre encore dans le budget.
// Ce n'est PAS la logique du back : juste de quoi faire vivre l'écran en attendant l'API.
// `catalogue` est la liste affichée à l'utilisateur (base réelle ou données fictives),
// pour que les identifiants des pièces imposées correspondent.
export async function conseilFictif({ budget, pieces = [] }, catalogue = COMPOSANTS_FICTIFS) {
  await attendre(2500)
  const imposees = catalogue.filter((c) => pieces.includes(c.id))
  let reste = budget
  const choisies = imposees.map((c) => ({ ...c, impose: true }))
  for (const cat of CATEGORIES) {
    if (choisies.some((c) => categorieParLibelle(c.categorie)?.code === cat.code)) continue
    const candidates = catalogue
      .filter((c) => c.categorie === cat.libelle && c.prix != null && c.prix <= reste)
      .sort((a, b) => b.prix - a.prix)
    if (candidates.length) {
      choisies.push({ ...candidates[0], impose: false })
      reste -= candidates[0].prix
    }
  }
  const prixTotal = choisies.reduce((s, c) => s + (c.prix ?? 0), 0)
  return {
    reference: genererReference(),
    // Budget total de la config : budget restant saisi + prix des pièces imposées.
    budget: budget + imposees.reduce((s, c) => s + (c.prix ?? 0), 0),
    pieces: choisies,
    prixTotal,
    explication:
      "Réponse simulée par le front : l'API de conseil n'est pas encore disponible. " +
      "Quand elle le sera, l'explication du modèle s'affichera ici.",
    simulee: true,
  }
}
