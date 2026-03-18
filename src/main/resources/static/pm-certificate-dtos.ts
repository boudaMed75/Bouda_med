export enum CertificatePermission {
    READ_ONLY = 'READ_ONLY',
    READ_WRITE = 'READ_WRITE',
    FULL_ACCESS = 'FULL_ACCESS'
}

export enum RequestStatus {
    PENDING = 'PENDING',
    APPROVED = 'APPROVED',
    REJECTED = 'REJECTED'
}

export enum CertificateStatus {
    PENDING = 'PENDING',
    APPROVED = 'APPROVED',
    REJECTED = 'REJECTED',
    EXPIRED = 'EXPIRED',
    REVOKED = 'REVOKED'
}

export interface CertificateRequestResponseDTO {
    id?: string;
    moduleId?: string;
    moduleName?: string;
    encadrantId?: string;
    encadrantName?: string;
    requestedAt?: Date | string;
    reason?: string;
    desiredExpiration?: Date | string;
    requestedPermission?: CertificatePermission;
    status?: RequestStatus;
    reviewedById?: string;
    reviewedByName?: string;
    reviewedAt?: Date | string;
    reviewComments?: string;
    certificateId?: string;
    certificateExpiration?: Date | string;
    certificatePermission?: CertificatePermission;
}

export interface ModuleCertificateDTO {
    id?: string;
    moduleId?: string;
    moduleName?: string;
    encadrantId?: string;
    encadrantName?: string;
    token?: string;
    issuedAt?: Date | string;
    expiresAt?: Date | string;
    isActive?: boolean;
    permissions?: CertificatePermission;
    approvedById?: string;
    approvedByName?: string;
    approvedAt?: Date | string;
    requestReason?: string;
    status?: CertificateStatus;
    requestId?: string;
    isValid?: boolean;
    projectId?: string;
    projectName?: string;
    hasChefDepartement?: boolean;
    chefDepartementId?: string;
    chefDepartementName?: string;
    canRequestCertificate?: boolean;
}
