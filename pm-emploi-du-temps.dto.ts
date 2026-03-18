export enum JourSemaine {
    LUNDI = 'LUNDI',
    MARDI = 'MARDI',
    MERCREDI = 'MERCREDI',
    JEUDI = 'JEUDI',
    VENDREDI = 'VENDREDI',
    SAMEDI = 'SAMEDI',
    DIMANCHE = 'DIMANCHE'
}

export enum StatusSeance {
    PLANIFIEE = 'PLANIFIEE',
    EN_COURS = 'EN_COURS',
    TERMINEE = 'TERMINEE',
    ANNULEE = 'ANNULEE',
    REPORTEE = 'REPORTEE'
}

export enum TypeSeance {
    COURS = 'COURS',
    TP = 'TP'
}

export enum TypeEmploiDuTemps {
    NORMAL = 'NORMAL',
    PERIODE_PREPARATION = 'PERIODE_PREPARATION',
    SEMAINE_CONTROLE = 'SEMAINE_CONTROLE',
    EXAMEN_FINAL = 'EXAMEN_FINAL'
}

export interface CreateSeanceRequestDto {
    heureDebut: string; // Format: "HH:mm:ss" ou "HH:mm"
    heureFin: string;   // Format: "HH:mm:ss" ou "HH:mm"
    jourSemaine: JourSemaine;
    dateSeance?: Date | string; 
    status?: StatusSeance; 
    moduleId?: string; 
    salle?: string; 
    notes?: string; 
    typeSeance?: TypeSeance;
}

export interface EmploiDuTempsRequestDto {
    nom: string;
    description?: string;
    dateDebut: Date | string;
    dateFin: Date | string;
    projetId: string;
}

export interface EmploiDuTempsResponseDto {
    id: string;
    nom: string;
    description?: string;
    dateDebut: Date | string;
    dateFin: Date | string;
    estActif?: boolean;
    projetId: string;
    projetNom?: string;
    nombreSeances?: number;
    type?: TypeEmploiDuTemps;
    seances?: SeanceResponseDto[];
    seancesPlannifiees?: number;
    seancesTerminees?: number;
    seancesAnnulees?: number;
    seancesSansModule?: number;
}

export interface SeanceResponseDto {
    id: string;
    heureDebut: string;
    heureFin: string;
    jourSemaine: JourSemaine;
    dateSeance?: Date | string;
    statusSeance: StatusSeance;
    typeSeance?: TypeSeance;
    salle?: string;
    notes?: string;
    dureeMinutes?: number;
    dureeEnHeures?: number;
    
    // Informations du module
    moduleId?: string;
    moduleNom?: string;
    moduleDescription?: string;
    
    // Informations de l'emploi du temps
    emploiDuTempsId?: string;
    emploiDuTempsNom?: string;
}
