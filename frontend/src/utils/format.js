// Affichage en euros. Les montants de la base sont affichés tels quels, sans conversion.
const formateur = new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' })

export function formaterPrix(prix) {
  return prix == null ? 'Prix indisponible' : formateur.format(Number(prix))
}
