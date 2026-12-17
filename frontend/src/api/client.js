import { COMPOSANTS_FICTIFS, conseilFictif, genererReference } from './mock'

// VITE_MOCK=true force les données fictives (pratique sans backend).
const FORCER_MOCK = import.meta.env.VITE_MOCK === 'true'

async function appeler(url, options) {
  const reponse = await fetch(url, options)
  if (!reponse.ok) {
    const probleme = await reponse.json().catch(() => null)
    const erreur = new Error(probleme?.detail ?? `Erreur ${reponse.status}`)
    erreur.status = reponse.status
    erreur.detail = probleme?.detail
    throw erreur
  }
  return reponse.json()
}

// Le back renvoie une page Spring : { content, page: { totalElements, ... } }.
// On récupère tout d'un coup pour filtrer côté front, en attendant `?type=`.
export async function listerComposants() {
  if (FORCER_MOCK) return { composants: COMPOSANTS_FICTIFS, simule: true }
  try {
    const donnees = await appeler('/api/composants?size=2000')
    return { composants: donnees.content, simule: false }
  } catch {
    return { composants: COMPOSANTS_FICTIFS, simule: true }
  }
}

export async function lireComposant(id) {
  const [composant, caracteristiques] = await Promise.all([
    appeler(`/api/composants/${id}`),
    appeler(`/api/composants/${id}/caracteristiques`),
  ])
  return { composant, caracteristiques }
}

export function lireAvis(id) {
  return appeler(`/api/composants/${id}/avis`)
}

// Format de réponse proposé : { reference, budget, pieces: [ComposantDto + impose], prixTotal, explication }
// `budget` = budget total de la config (en mode compléter : budget restant + prix des pièces imposées).
export async function demanderConseil({ budget, pieces = [] }) {
  const corps = pieces.length ? { budget, pieces } : { budget }
  const url = pieces.length ? '/api/conseil/completer' : '/api/conseil/budget'
  let resultat
  if (FORCER_MOCK) {
    resultat = await conseilFictif(corps)
  } else {
    try {
      resultat = await appeler(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(corps),
      })
    } catch (e) {
      if (e.status && e.status !== 404 && e.status !== 405) throw e
      // Simulation sur le même catalogue que celui affiché, pour garder les bons identifiants.
      const { composants } = await listerComposants()
      resultat = await conseilFictif(corps, composants)
    }
  }
  resultat.reference ??= genererReference()
  sessionStorage.setItem(`config-${resultat.reference}`, JSON.stringify(resultat))
  return resultat
}

// Le back revérifie la configuration envoyée, et garde les demandes précédentes en session.
export async function affinerConfiguration(config, message) {
  const resultat = await appeler(`/api/conseil/${config.reference}/affiner`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      message,
      budget: config.budget,
      pieces: config.pieces.map((p) => Number(p.id)),
      imposees: config.pieces.filter((p) => p.impose).map((p) => Number(p.id)),
    }),
  })
  // le mot de l'IA est à réécrire dès que les pièces changent
  const ids = (c) => c.pieces.map((p) => Number(p.id)).sort().join()
  const motPerime = config.motPerime || ids(config) !== ids(resultat)
  const nouvelle = { ...resultat, explication: config.explication, motPerime }
  garderConfiguration(nouvelle)
  return { config: nouvelle, reponse: resultat.explication }
}

// Pas encore de route pour relire une config : on la garde dans le navigateur.
export function lireConfiguration(reference) {
  const brut = sessionStorage.getItem(`config-${reference}`)
  return brut ? JSON.parse(brut) : null
}

// Les échanges avec l'IA suivent la configuration, pour les retrouver en revenant sur la page.
export function lireEchanges(reference) {
  const brut = sessionStorage.getItem(`echanges-${reference}`)
  return brut ? JSON.parse(brut) : []
}

export function garderEchanges(reference, echanges) {
  sessionStorage.setItem(`echanges-${reference}`, JSON.stringify(echanges))
}

export function garderConfiguration(config) {
  sessionStorage.setItem(`config-${config.reference}`, JSON.stringify(config))
}

export async function demanderMot(config) {
  const { texte } = await appeler('/api/conseil/mot', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      budget: config.budget,
      pieces: config.pieces.map((p) => Number(p.id)),
      imposees: config.pieces.filter((p) => p.impose).map((p) => Number(p.id)),
    }),
  })
  return texte
}
