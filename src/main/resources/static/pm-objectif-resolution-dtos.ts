export interface AjouterObjectifReqDto {
    titre?: string;
    description?: string;
    renionId?: string;
}

export interface ObjectifResDto {
    id?: string;
    titre?: string;
    description?: string;
    renionId?: string;
    resolutionIds?: string[];
}

export interface AjouterResolutionReqDto {
    title?: string;
    description?: string;
    objectifId?: string;
}

export interface ResolutionResDto {
    id?: string;
    title?: string;
    description?: string;
    objectifId?: string;
}

export interface AjouterObjectifAvecResolutionsDto {
    titre?: string;
    description?: string;
    renionId?: string;
    resolutions?: AjouterResolutionReqDto[];
}
