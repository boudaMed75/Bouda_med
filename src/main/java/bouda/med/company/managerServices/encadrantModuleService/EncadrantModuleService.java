package bouda.med.company.managerServices.encadrantModuleService;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import java.util.Objects;

import org.springframework.stereotype.Service;

import bouda.med.company.DTO.encadrantModule.EncadrantSimpleDto;
import bouda.med.company.DTO.encadrantModule.EncadrantWithModulesDto;
import bouda.med.company.DTO.encadrantModule.ModuleSimpleDto;
import bouda.med.company.DTO.encadrantModule.ModuleWithEncadrantDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EncadrantModuleService {

        private final UserDao userDao;
        private final ModulesDao modulesDao;
        private final ProjetDao projetDao;
        private final SecurityUtils securityUtils;
        private final ProjectAccessChecker projectAccessChecker;

        // ========================================================================
        // GET ENCADRANTS WITH THEIR MODULES
        // ========================================================================

        /**
         * Récupère tous les encadrants avec la liste de leurs modules (dans les projets
         * du PM connecté).
         */
        public List<EncadrantWithModulesDto> getAllEncadrantsWithModules() {
                String pmId = securityUtils.getCurrentUserIdOrThrow();
                List<Projet> pmProjects = projetDao.findByChefId(pmId);

                List<Modules> pmModules = pmProjects.stream()
                                .flatMap(p -> modulesDao.findByProjetProjectID(p.getProjectID()).stream())
                                .collect(Collectors.toList());

                List<User> encadrants = pmModules.stream()
                                .map(Modules::getEncadrant)
                                .filter(Objects::nonNull)
                                .distinct()
                                .collect(Collectors.toList());

                return encadrants.stream()
                                .map(enc -> mapToEncadrantWithModules(enc, pmModules))
                                .collect(Collectors.toList());
        }

        /**
         * Récupère un encadrant par son ID avec la liste de ses modules (dans les
         * projets du PM connecté).
         */
        public EncadrantWithModulesDto getEncadrantWithModules(String encadrantId) {
                String pmId = securityUtils.getCurrentUserIdOrThrow();
                List<Projet> pmProjects = projetDao.findByChefId(pmId);

                List<Modules> pmModules = pmProjects.stream()
                                .flatMap(p -> modulesDao.findByProjetProjectID(p.getProjectID()).stream())
                                .collect(Collectors.toList());

                User encadrant = userDao.findById(encadrantId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Encadrant non trouvé avec l'id : " + encadrantId));

                boolean isAssignedToPmProject = pmModules.stream()
                                .anyMatch(m -> m.getEncadrant() != null
                                                && m.getEncadrant().getId().equals(encadrantId));

                if (!isAssignedToPmProject) {
                        throw new UnauthorizedOperationException("Vous n'avez pas accès à cet encadrant");
                }

                return mapToEncadrantWithModules(encadrant, pmModules);
        }

        // ========================================================================
        // GET MODULES WITH THEIR ENCADRANT
        // ========================================================================

        /**
         * Récupère tous les modules avec leur encadrant (dans les projets du PM
         * connecté).
         */
        public List<ModuleWithEncadrantDto> getAllModulesWithEncadrant() {
                String pmId = securityUtils.getCurrentUserIdOrThrow();
                List<Projet> pmProjects = projetDao.findByChefId(pmId);

                List<Modules> pmModules = pmProjects.stream()
                                .flatMap(p -> modulesDao.findByProjetProjectID(p.getProjectID()).stream())
                                .collect(Collectors.toList());

                return pmModules.stream()
                                .map(this::mapToModuleWithEncadrant)
                                .collect(Collectors.toList());
        }

        /**
         * Récupère un module par son ID avec son encadrant (avec vérification de
         * sécurité).
         */
        public ModuleWithEncadrantDto getModuleWithEncadrant(String moduleId) {
                // Checking if the logged PM has access to this module
                projectAccessChecker.verifyAccessToEntity(moduleId, Modules.class);

                Modules module = modulesDao.findById(moduleId)
                                .orElseThrow(() -> new RuntimeException("Module non trouvé avec l'id : " + moduleId));

                return mapToModuleWithEncadrant(module);
        }

        // ========================================================================
        // MAPPERS PRIVÉS
        // ========================================================================

        private EncadrantWithModulesDto mapToEncadrantWithModules(User encadrant, List<Modules> allowedModules) {
                List<Modules> modules = allowedModules.stream()
                                .filter(m -> m.getEncadrant() != null
                                                && m.getEncadrant().getId().equals(encadrant.getId()))
                                .collect(Collectors.toList());

                List<ModuleSimpleDto> moduleDtos = modules != null
                                ? modules.stream()
                                                .map(m -> ModuleSimpleDto.builder()
                                                                .id(m.getId())
                                                                .name(m.getName())
                                                                .description(m.getDescription())
                                                                .start_date(m.getStart_date())
                                                                .end_date(m.getEnd_date())
                                                                .code_module(m.getCode_module())
                                                                .build())
                                                .collect(Collectors.toList())
                                : Collections.emptyList();

                return EncadrantWithModulesDto.builder()
                                .id(encadrant.getId())
                                .nom(encadrant.getNom())
                                .prenom(encadrant.getPrenom())
                                .email(encadrant.getEmail())
                                .code(encadrant.getCode())
                                .modules(moduleDtos)
                                .build();
        }

        private ModuleWithEncadrantDto mapToModuleWithEncadrant(Modules module) {
                EncadrantSimpleDto encadrantDto = null;

                if (module.getEncadrant() != null) {
                        User enc = module.getEncadrant();
                        encadrantDto = EncadrantSimpleDto.builder()
                                        .id(enc.getId())
                                        .nom(enc.getNom())
                                        .prenom(enc.getPrenom())
                                        .email(enc.getEmail())
                                        .build();
                }

                return ModuleWithEncadrantDto.builder()
                                .id(module.getId())
                                .name(module.getName())
                                .description(module.getDescription())
                                .start_date(module.getStart_date())
                                .end_date(module.getEnd_date())
                                .note_mo(module.getNote_mo())
                                .code_module(module.getCode_module())
                                .encadrant(encadrantDto)
                                .build();
        }
}
