// Reprend la table `categorie` du schéma V1 (code, libellé, obligatoire, ordre).
// Le backend renvoie aujourd'hui le libellé dans `ComposantDto.categorie`.
export const CATEGORIES = [
  { code: 'cpu', libelle: 'Processeur', obligatoire: true },
  { code: 'cpu-cooler', libelle: 'Refroidissement', obligatoire: true },
  { code: 'motherboard', libelle: 'Carte mère', obligatoire: true },
  { code: 'memory', libelle: 'Mémoire vive', obligatoire: true },
  { code: 'internal-hard-drive', libelle: 'Stockage', obligatoire: true },
  { code: 'video-card', libelle: 'Carte graphique', obligatoire: false },
  { code: 'case', libelle: 'Boîtier', obligatoire: true },
  { code: 'power-supply', libelle: 'Alimentation', obligatoire: true },
]

export function categorieParLibelle(libelle) {
  return CATEGORIES.find((c) => c.libelle === libelle)
}

export function categorieParCode(code) {
  return CATEGORIES.find((c) => c.code === code)
}

export function ordreCategorie(libelle) {
  const index = CATEGORIES.findIndex((c) => c.libelle === libelle)
  return index === -1 ? CATEGORIES.length : index
}
