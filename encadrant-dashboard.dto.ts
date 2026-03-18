export interface DashboardContentSummaryDto {
    id: string;
    title: string;
    type: 'CHAPITRE' | 'TD' | 'TP';
}

export interface SousModuleFullDto {
    id: string;
    name: string;
    description: string;
    active: boolean;
    chapitres: DashboardContentSummaryDto[];
    travauxDiriges: DashboardContentSummaryDto[];
    travauxPratiques: DashboardContentSummaryDto[];
}

export interface ModuleFullDto {
    id: string;
    name: string;
    description: string;
    code_module: string;
    start_date: string; // ISO Date string
    end_date: string;   // ISO Date string
    sousModules: SousModuleFullDto[];
}

export interface ProjetResponseDto {
    id: string;
    name: string;
    description: string;
    start_date: string; // ISO Date string
    end_date: string;   // ISO Date string
    is_active: boolean;
    chef: string;
}

export interface EncadrantDashboardDto {
    project: ProjetResponseDto;
    modules: ModuleFullDto[];
}
