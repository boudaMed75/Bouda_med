// ============================================================
// Types TypeScript — Arbre de Présence
// Endpoint : GET /api/v1/user/encadrants-info/arbre-presence
// ============================================================

/** Référence légère d'une entité (Chapitre, TD ou TP) */
export interface EntityRefDto {
  id: string;
  /** name pour un Chapitre, titre pour un TD ou TP */
  label: string;
}

/** Sous-module avec ses chapitres, TD et TP */
export interface SousModuleArbreDto {
  id: string;
  name: string;
  chapitres: EntityRefDto[];
  travauxDiriges: EntityRefDto[];
  travauxPratiques: EntityRefDto[];
}

/** Module avec ses sous-modules */
export interface ModuleArbreDto {
  id: string;
  name: string;
  sousModules: SousModuleArbreDto[];
}

/** Réponse complète de l'arbre de présence */
export interface ArbrePresenceDto {
  projectId: string;
  projectName: string;
  modules: ModuleArbreDto[];
}
