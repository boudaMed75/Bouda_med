# ==========================================
# Script de création des DTOs Java
# ==========================================

# 1. Définition du chemin du package
$PackagePath = "bouda\med\company\DTO\ObjectifRenion"

# 2. Détection de la racine des sources (Standard Maven/Gradle vs structure simple)
if (Test-Path "src\main\java") {
    $RootPath = "src\main\java"
} elseif (Test-Path "src") {
    $RootPath = "src"
} else {
    Write-Error "Impossible de trouver le dossier 'src' ou 'src/main/java'. Veuillez exécuter ce script à la racine du projet."
    exit
}

# 3. Construction du chemin complet
$TargetDirectory = Join-Path $RootPath $PackagePath

# 4. Création du dossier si inexistant
if (!(Test-Path $TargetDirectory)) {
    New-Item -ItemType Directory -Force -Path $TargetDirectory | Out-Null
    Write-Host "📂 Dossier créé : $TargetDirectory" -ForegroundColor Cyan
} else {
    Write-Host "📂 Le dossier existe déjà : $TargetDirectory" -ForegroundColor Gray
}

# ==========================================
# 5. Contenu des fichiers Java
# ==========================================

$ObjectifEchecContent = @'
package bouda.med.company.DTO.ObjectifRenion;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ObjectifEchecDto {
    private AjouterObjectifReqDto donnees; // Les données envoyées qui ont échoué
    private String erreur;                 // Le message d'erreur
}
'@

$BatchObjectifContent = @'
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
'@

# ==========================================
# 6. Écriture des fichiers
# ==========================================

# Fichier 1 : ObjectifEchecDto.java
$Path1 = Join-Path $TargetDirectory "ObjectifEchecDto.java"
Set-Content -Path $Path1 -Value $ObjectifEchecContent -Encoding UTF8
Write-Host "✅ Fichier créé : ObjectifEchecDto.java" -ForegroundColor Green

# Fichier 2 : BatchObjectifResDto.java
$Path2 = Join-Path $TargetDirectory "BatchObjectifResDto.java"
Set-Content -Path $Path2 -Value $BatchObjectifContent -Encoding UTF8
Write-Host "✅ Fichier créé : BatchObjectifResDto.java" -ForegroundColor Green

Write-Host "`n🚀 Terminé avec succès !" -ForegroundColor Cyan
