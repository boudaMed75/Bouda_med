# Chemin relatif ajusté car tu es déjà dans le dossier "src"
# Cible : src/main/java/bouda/med/company/DTO/periode
$basePath = "main/java/bouda/med/company/DTO/periode"

# Création du répertoire s'il n'existe pas
if (-not (Test-Path -Path $basePath)) {
    Write-Host "Création du répertoire : $basePath"
    New-Item -ItemType Directory -Force -Path $basePath | Out-Null
}

# --- 1. PeriodeExamenReqDto.java ---
$contentExamenReq = @"
package bouda.med.company.DTO.periode;

import java.util.Date;
import bouda.med.company.models.enums.TypeExamen;
import lombok.Data;

@Data
public class PeriodeExamenReqDto {
    private Date dateDebut;
    private Date dateFin;
    private TypeExamen type; // CONTROLE_CONTINU ou FINAL
}
"@

# --- 2. PeriodeExamenResDto.java ---
$contentExamenRes = @"
package bouda.med.company.DTO.periode;

import java.util.Date;
import bouda.med.company.models.enums.TypeExamen;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PeriodeExamenResDto {
    private String id;
    private Date dateDebut;
    private Date dateFin;
    private TypeExamen type;
    private String projetId;
}
"@

# --- 3. PeriodePreparationReqDto.java ---
$contentPrepaReq = @"
package bouda.med.company.DTO.periode;

import java.util.Date;
import lombok.Data;

@Data
public class PeriodePreparationReqDto {
    private Date dateDebut;
    private Date dateFin;
    private String description;
}
"@

# --- 4. PeriodePreparationResDto.java (Avec nomProjet) ---
$contentPrepaRes = @"
package bouda.med.company.DTO.periode;

import java.util.Date;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PeriodePreparationResDto {
    private String id;
    private Date dateDebut;
    private Date dateFin;
    private String description;
    
    // Infos du projet
    private String projetId;
    private String nomProjet;
}
"@

# Dictionnaire des fichiers
$files = @{
    "PeriodeExamenReqDto.java"      = $contentExamenReq
    "PeriodeExamenResDto.java"      = $contentExamenRes
    "PeriodePreparationReqDto.java" = $contentPrepaReq
    "PeriodePreparationResDto.java" = $contentPrepaRes
}

# Génération
foreach ($fileName in $files.Keys) {
    $fullPath = Join-Path -Path $basePath -ChildPath $fileName
    Set-Content -Path $fullPath -Value $files[$fileName] -Encoding UTF8
    Write-Host "Fichier créé : $fileName" -ForegroundColor Green
}

Write-Host "Terminé ! Les DTOs sont dans $(Resolve-Path $basePath)" -ForegroundColor Cyan
