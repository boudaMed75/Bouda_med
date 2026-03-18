#!/bin/bash

# ====================================================
# SCRIPT DE CRÉATION DE DTOs SPÉCIFIQUES POUR LA RÉUNION
# Usage: ./create_renion_dtos.sh <NomDuPackageDeBase>
# Exemple: ./create_renion_dtos.sh bouda.med.company.DTO.Renion
# ====================================================

# Vérification des arguments
if [ "$#" -ne 1 ]; then
    echo "Usage: $0 <NomDuPackageComplet>"
    echo "Exemple: $0 bouda.med.company.DTO.Renion"
    exit 1
fi

BASE_PACKAGE=$1
PACKAGE_PATH=$(echo $BASE_PACKAGE | tr '.' '/')
TARGET_DIR="./$PACKAGE_PATH"

# Assurez-vous que le répertoire cible existe
mkdir -p "$TARGET_DIR"

echo "Création des DTOs dans le package: $BASE_PACKAGE"
echo "Dossier cible: $TARGET_DIR"
echo "---"

# -----------------------------------------------
# Création de ReporterRenionDto.java
# -----------------------------------------------
REPORTER_FILE="${TARGET_DIR}/ReporterRenionDto.java"
cat << EOF > "$REPORTER_FILE"
package $BASE_PACKAGE;

import lombok.Data;
import java.time.LocalTime;
import java.util.Date;

@Data
public class ReporterRenionDto {
    private Date nouvelleDate;
    private LocalTime nouvelleHeure;
    private String nouveauLieu; // Optionnel
    private String motifReport;
    private boolean reinitialiserParticipants; // Pour remettre les statuts à "EN_ATTENTE"
}
EOF
echo "✅ Fichier créé: $REPORTER_FILE"


# -----------------------------------------------
# Création de AnnulerRenionDto.java
# -----------------------------------------------
ANNULER_FILE="${TARGET_DIR}/AnnulerRenionDto.java"
cat << EOF > "$ANNULER_FILE"
package $BASE_PACKAGE;

import lombok.Data;

/**
 * DTO pour la demande d'annulation d'une réunion.
 */
@Data
public class AnnulerRenionDto {
    private String motifAnnulation;
    private boolean notifierParticipants;
}
EOF
echo "✅ Fichier créé: $ANNULER_FILE"

echo "---"
echo "Terminé. Les fichiers sont prêts dans le dossier $TARGET_DIR."
