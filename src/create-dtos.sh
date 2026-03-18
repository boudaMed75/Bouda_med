#!/bin/bash

# ==========================================
# Script de création des DTOs Java (Version Bash)
# ==========================================

# 1. Définition du chemin du package (Avec slashs pour Linux)
PACKAGE_PATH="bouda/med/company/DTO/ObjectifRenion"

# 2. Détection de la racine des sources
if [ -d "src/main/java" ]; then
    ROOT_PATH="src/main/java"
elif [ -d "src" ]; then
    ROOT_PATH="src"
else
    echo -e "\033[0;31mErreur : Impossible de trouver le dossier 'src' ou 'src/main/java'. Veuillez exécuter ce script à la racine du projet.\033[0m"
    exit 1
fi

# 3. Construction du chemin complet
TARGET_DIRECTORY="$ROOT_PATH/$PACKAGE_PATH"

# 4. Création du dossier si inexistant
if [ ! -d "$TARGET_DIRECTORY" ]; then
    mkdir -p "$TARGET_DIRECTORY"
    echo -e "\033[0;36m📂 Dossier créé : $TARGET_DIRECTORY\033[0m"
else
    echo -e "\033[0;37m📂 Le dossier existe déjà : $TARGET_DIRECTORY\033[0m"
fi

# ==========================================
# 5 & 6. Écriture des fichiers
# ==========================================

# Fichier 1 : ObjectifEchecDto.java
cat <<EOF > "$TARGET_DIRECTORY/ObjectifEchecDto.java"
package bouda.med.company.DTO.ObjectifRenion;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ObjectifEchecDto {
    private AjouterObjectifReqDto donnees; // Les données envoyées qui ont échoué
    private String erreur;                 // Le message d'erreur
}
EOF
echo -e "\033[0;32m✅ Fichier créé : ObjectifEchecDto.java\033[0m"

# Fichier 2 : BatchObjectifResDto.java
cat <<EOF > "$TARGET_DIRECTORY/BatchObjectifResDto.java"
package bouda.med.company.DTO.ObjectifRenion;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class BatchObjectifResDto {
    private List<ObjectifResDto> succes;
    private List<ObjectifEchecDto> echecs;
}
EOF
echo -e "\033[0;32m✅ Fichier créé : BatchObjectifResDto.java\033[0m"

echo -e "\n\033[0;36m🚀 Terminé avec succès !\033[0m"
