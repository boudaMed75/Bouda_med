// ============================================================================
// DTOs used in EncadrantModuleController
// ============================================================================

export interface EncadrantSimpleDto {
    id: string;
    nom: string;
    prenom: string;
    email: string;
}

export interface ModuleSimpleDto {
    id: string;
    name: string;
    description: string;
    start_date: string; // ISO date string
    end_date: string;   // ISO date string
    code_module: string;
}

export interface EncadrantWithModulesDto {
    id: string;
    nom: string;
    prenom: string;
    email: string;
    code: string;
    modules: ModuleSimpleDto[];
}

export interface ModuleWithEncadrantDto {
    id: string;
    name: string;
    description: string;
    start_date: string;  // ISO date string
    end_date: string;    // ISO date string
    note_mo: number | null;
    code_module: string;
    encadrant: EncadrantSimpleDto;
}
