package bouda.med.company.DTO.filemanagement;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import bouda.med.company.models.filemanagement.ProjetFileStructure;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetFileStructureResponseDto {
    
    private String id;
    private String nom;
    private Boolean estActif;
    
    // Projet Info
    private String projetId;
    private String projetNom;
    
    // Racine (Contient toute l'arborescence)
    private FileDirectoryResponseDto rootDirectory;
    
    // Raccourcis pratiques pour le Frontend
    private String modulesDirectoryId;
    private String meetingsDirectoryId;

    public static ProjetFileStructureResponseDto fromEntity(ProjetFileStructure structure) {
        if (structure == null) return null;
        
        ProjetFileStructureResponseDtoBuilder builder = ProjetFileStructureResponseDto.builder()
                .id(structure.getId())
                .nom(structure.getNom())
                .estActif(structure.getEstActif())
                .projetId(structure.getProjet().getProjectID())
                .projetNom(structure.getProjet().getName());

        // Mapping de la racine et de toute l'arborescence
        if (structure.getRootDirectory() != null) {
            FileDirectoryResponseDto rootDto = FileDirectoryResponseDto.fromEntity(structure.getRootDirectory(), true);
            builder.rootDirectory(rootDto);
            
            // Tentative de trouver les ID des dossiers importants pour faciliter la vie du Front
            if (rootDto.getSubDirectories() != null) {
                rootDto.getSubDirectories().forEach(sub -> {
                    if ("Modules".equals(sub.getNom())) builder.modulesDirectoryId(sub.getId());
                    if ("Réunions".equals(sub.getNom()) || "Reunions".equals(sub.getNom())) builder.meetingsDirectoryId(sub.getId());
                });
            }
        }
        
        return builder.build();
    }
}