// Les prix du dataset sont en dollars (PCPartPicker, juillet 2025).
const formateur = new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'USD' })

export function formaterPrix(prix) {
  return prix == null ? 'Prix indisponible' : formateur.format(Number(prix))
}
