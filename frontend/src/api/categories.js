// Reprend la table `categorie` du schéma V1 (code, libellé, obligatoire, ordre).
// Le backend renvoie aujourd'hui le libellé dans `ComposantDto.categorie`.
export const CATEGORIES = [
  { code: 'cpu', libelle: 'Processeur', obligatoire: true, icone: '🧠' },
  { code: 'cpu-cooler', libelle: 'Refroidissement', obligatoire: true, icone: '❄️' },
  { code: 'motherboard', libelle: 'Carte mère', obligatoire: true, icone: '🔌' },
  { code: 'memory', libelle: 'Mémoire vive', obligatoire: true, icone: '⚡' },
  { code: 'internal-hard-drive', libelle: 'Stockage', obligatoire: true, icone: '💾' },
  { code: 'video-card', libelle: 'Carte graphique', obligatoire: false, icone: '🎮' },
  { code: 'case', libelle: 'Boîtier', obligatoire: true, icone: '🗄️' },
  { code: 'power-supply', libelle: 'Alimentation', obligatoire: true, icone: '🔋' },
]

export function categorieParLibelle(libelle) {
  return CATEGORIES.find((c) => c.libelle === libelle)
}

export function ordreCategorie(libelle) {
  const index = CATEGORIES.findIndex((c) => c.libelle === libelle)
  return index === -1 ? CATEGORIES.length : index
}
