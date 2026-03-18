package bouda.med.company.services.Renion;

import bouda.med.company.DTO.Renion.AjouterRenionReqDto;
import bouda.med.company.DTO.Renion.AnnulerRenionDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.Renion.ReporterRenionDto;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.ParticipantDao;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.user.UserDao;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Participant;
import bouda.med.company.models.Modules;
import bouda.med.company.user.User;
import bouda.med.company.security.SecurityUtils; // Non utilisé mais gardé
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@AllArgsConstructor
public class RenionServiceImpl implements RenionService {

    private final RenionDao renionRepository;
    private final ProjetDao projetRepository;
    private final ParticipantDao participantRepository;
    private final ModulesDao modulesRepository;
    private final UserDao userRepository;
    private final SecurityUtils securityUtils; // Gardé pour la cohérence

    // ====================================================================
    // MÉTHODES CRUD DE BASE (EXISTANTES)
    // ====================================================================

    @Override
    public RenionResDto createRenion(AjouterRenionReqDto renionDto) {
        Projet projet = projetRepository.findById(renionDto.getProjet())
                .orElseThrow(() -> new RuntimeException("Projet non trouvé"));

        Renion renion = Renion.builder()
                .date(renionDto.getDate() != null
                        ? renionDto.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                        : null)
                .titre(renionDto.getTitre())
                .type(renionDto.getType())
                .dateHeure(renionDto.getHeure())
                .lieu(renionDto.getLieu())
                .projetRenion(projet)
                // Assurez-vous d'initialiser le statut si vous l'avez (ex: PLANIFIEE)
                // .statut(Renion.StatutRenion.PLANIFIEE)
                .build();

        Renion savedRenion = renionRepository.save(renion);
        return mapToDto(savedRenion);
    }

    @Override
    public RenionResDto createLanchPRenion(AjouterRenionReqDto req) {
        Renion renion = Renion.builder()
                .date(req.getDate() != null
                        ? req.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                        : null)
                .titre(req.getTitre())
                .type(req.getType())
                .dateHeure(req.getHeure())
                .lieu(req.getLieu())
                // .statut(Renion.StatutRenion.PLANIFIEE)
                .build();

        Renion renionsaved = renionRepository.save(renion);
        return mapToDto(renionsaved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RenionResDto> getAllRenions() {
        return renionRepository.findAll(Sort.by(Sort.Direction.ASC, "date")).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RenionResDto getRenionById(String id) {
        return renionRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));
    }

    @Override
    public RenionResDto updateRenion(String id, AjouterRenionReqDto renionDto) {
        Renion renion = renionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        Projet projet = projetRepository.findById(renionDto.getProjet())
                .orElseThrow(() -> new RuntimeException("Projet non trouvé"));

        if (renionDto.getDate() != null) {
            renion.setDate(renionDto.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
        }
        renion.setTitre(renionDto.getTitre());
        renion.setType(renionDto.getType());
        renion.setDateHeure(renionDto.getHeure());
        renion.setLieu(renionDto.getLieu());
        renion.setProjetRenion(projet);

        Renion updatedRenion = renionRepository.save(renion);
        return mapToDto(updatedRenion);
    }

    @Override
    public void deleteRenion(String id) {
        Renion renion = renionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));
        renionRepository.delete(renion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RenionResDto> getRenionsByProjet(String projetId) {
        return renionRepository.findByProjetRenionProjectID(projetId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private RenionResDto mapToDto(Renion renion) {
        return RenionResDto.builder()
                .id(renion.getId())
                .date(renion.getDate() != null ? java.sql.Date.valueOf(renion.getDate()) : null)
                .titre(renion.getTitre())
                .type(renion.getType())
                .heure(renion.getDateHeure())
                .lieu(renion.getLieu())
                .projetId(renion.getProjetRenion() != null ? renion.getProjetRenion().getProjectID() : null)
                .build();
    }

    // ====================================================================
    // NOUVELLES MÉTHODES : REPORTE ET ANNULE
    // ====================================================================

    /**
     * Reporte une réunion en mettant à jour sa date, heure, et optionnellement le
     * statut des participants.
     */
    @Override
    public RenionResDto reporterRenion(String id, ReporterRenionDto reportDto) {
        Renion renion = renionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réunion introuvable : " + id));

        // 1. Mise à jour des informations de report
        if (reportDto.getNouvelleDate() != null) {
            renion.setDate(
                    reportDto.getNouvelleDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
        }
        if (reportDto.getNouvelleHeure() != null) {
            renion.setDateHeure(reportDto.getNouvelleHeure());
        }
        if (reportDto.getNouveauLieu() != null && !reportDto.getNouveauLieu().isEmpty()) {
            renion.setLieu(reportDto.getNouveauLieu());
        }

        // Mettre à jour le statut de la réunion
        // if (renion.getStatut() != null) {
        // renion.setStatut(Renion.StatutRenion.REPORTEE);
        // }
        // TODO: Ajouter le motifReport dans un champ dédié si nécessaire

        // 2. Gestion des participants : Réinitialisation si demandé
        if (reportDto.isReinitialiserParticipants()) {
            List<Participant> participants = participantRepository.findByRenionId(id);

            for (Participant p : participants) {
                // Réinitialise uniquement ceux qui avaient accepté pour forcer une nouvelle
                // confirmation
                if (p.getStatutInvitation() == Participant.StatutInvitation.ACCEPTE) {
                    p.setStatutInvitation(Participant.StatutInvitation.EN_ATTENTE);
                    p.setDateReponse(null);
                    p.setPresent(false); // Réinitialiser la présence
                    participantRepository.save(p);
                }
            }
            log.info("Statuts des participants réinitialisés à EN_ATTENTE pour la réunion {}", id);
        }

        Renion savedRenion = renionRepository.save(renion);

        // 3. TODO: Notification (Service externe)
        // notificationService.sendRescheduleNotification(renion,
        // reportDto.getMotifReport());

        return mapToDto(savedRenion);
    }

    /**
     * Annule une réunion. Préfère un "Soft Delete" (changement de statut) pour
     * garder l'historique.
     */
    @Override
    public void annulerRenion(String id, AnnulerRenionDto annulerDto) {
        Renion renion = renionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réunion introuvable : " + id));

        // 1. Changement de statut (Soft Delete)
        // if (renion.getStatut() != null) {
        // renion.setStatut(Renion.StatutRenion.ANNULEE);
        // }
        // renion.setMotifAnnulation(annulerDto.getMotifAnnulation());
        renion.setTitre(renion.getTitre() + " [ANNULÉE]");

        renionRepository.save(renion);
        log.info("Réunion {} annulée avec le motif: {}", id, annulerDto.getMotifAnnulation());

        // 2. Notification des participants
        if (annulerDto.isNotifierParticipants()) {
            // TODO: Intégrer votre service de notification ici
            List<Participant> participants = participantRepository.findByRenionId(id);
            log.info("Notification d'annulation à envoyer à {} participants.", participants.size());
        }
    }

    // ====================================================================
    // MÉTHODES DE GESTION DES PARTICIPANTS (EXISTANTES)
    // ====================================================================

    @Override
    public Map<String, Object> assignSupervisorsToMeeting(String meetingId, List<String> supervisorIds) {
        try {
            Renion meeting = renionRepository.findById(meetingId)
                    .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

            List<String> assignedSupervisors = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            for (String supervisorId : supervisorIds) {
                try {
                    User supervisor = userRepository.findById(supervisorId)
                            .orElseThrow(() -> new RuntimeException("Supervisor not found: " + supervisorId));

                    // Check if already participant
                    Optional<Participant> existingParticipant = participantRepository
                            .findByUserIdAndRenionId(supervisorId, meetingId);

                    if (existingParticipant.isPresent()) {
                        // Update existing participant role
                        Participant participant = existingParticipant.get();
                        participant.setRoleParticipant(Participant.RoleParticipant.ENCADRANT);
                        // Accept the invitation for supervisors (they are assigned, not invited)
                        participant.accepterInvitation();
                        participantRepository.save(participant);
                    } else {
                        // Create new participant
                        Participant participant = Participant.builder()
                                .user(supervisor)
                                .renion(meeting)
                                .roleParticipant(Participant.RoleParticipant.ENCADRANT)
                                .statutInvitation(Participant.StatutInvitation.EN_ATTENTE) // Start with pending
                                .present(false)
                                .build();

                        // Auto-accept for supervisors since they are assigned
                        participant.accepterInvitation();
                        participantRepository.save(participant);
                    }

                    assignedSupervisors.add(supervisorId);
                    log.info("Supervisor {} assigned to meeting {}", supervisorId, meetingId);

                } catch (Exception e) {
                    errors.add("Error assigning supervisor " + supervisorId + ": " + e.getMessage());
                    log.error("Error assigning supervisor {} to meeting {}", supervisorId, meetingId, e);
                }
            }

            return Map.of(
                    "success", true,
                    "meetingId", meetingId,
                    "assignedSupervisors", assignedSupervisors,
                    "assignedCount", assignedSupervisors.size(),
                    "errors", errors,
                    "message", assignedSupervisors.size() + " supervisors assigned successfully");

        } catch (Exception e) {
            log.error("Error in assignSupervisorsToMeeting", e);
            return Map.of(
                    "success", false,
                    "error", e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAssignedSupervisors(String meetingId) {
        try {
            List<Participant> supervisors = participantRepository
                    .findByRenionIdAndRole(meetingId, Participant.RoleParticipant.ENCADRANT);

            return supervisors.stream()
                    .map(participant -> {
                        User user = participant.getUser();
                        Map<String, Object> participantMap = new HashMap<>();
                        participantMap.put("participantId", participant.getId());
                        participantMap.put("userId", user.getId());
                        participantMap.put("nom", user.getNom());
                        participantMap.put("prenom", user.getPrenom());
                        participantMap.put("email", user.getEmail());
                        participantMap.put("role", participant.getRoleParticipant().name());
                        participantMap.put("statut", participant.getStatutInvitation().name());
                        participantMap.put("present", participant.getPresent());
                        participantMap.put("dateInvitation", participant.getDateInvitation());
                        return participantMap;
                    })
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting assigned supervisors for meeting: " + meetingId, e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAvailableSupervisorsForProject(String projectId) {
        try {
            Projet project = projetRepository.findById(projectId)
                    .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));

            // Get supervisors from project modules
            List<Modules> modules = modulesRepository.findByProjetProjectID(projectId);
            Set<User> projectSupervisors = modules.stream()
                    .filter(module -> module.getEncadrant() != null)
                    .map(Modules::getEncadrant)
                    .collect(Collectors.toSet());

            // Add project manager
            if (project.getChef() != null) {
                projectSupervisors.add(project.getChef());
            }

            return projectSupervisors.stream()
                    .filter(User::getIs_active)
                    .map(user -> {
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("id", user.getId());
                        userMap.put("nom", user.getNom());
                        userMap.put("prenom", user.getPrenom());
                        userMap.put("email", user.getEmail());
                        userMap.put("role", user.getRole().name());
                        return userMap;
                    })
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting available supervisors for project: " + projectId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public Map<String, Object> removeSupervisorFromMeeting(String meetingId, String supervisorId) {
        try {
            Optional<Participant> participant = participantRepository.findByUserIdAndRenionId(supervisorId, meetingId);

            if (participant.isPresent()) {
                participantRepository.delete(participant.get());
                log.info("Supervisor {} removed from meeting {}", supervisorId, meetingId);

                return Map.of(
                        "success", true,
                        "message", "Supervisor removed successfully",
                        "meetingId", meetingId,
                        "supervisorId", supervisorId);
            } else {
                return Map.of(
                        "success", false,
                        "error", "Supervisor not found in this meeting");
            }

        } catch (Exception e) {
            log.error("Error removing supervisor from meeting", e);
            return Map.of(
                    "success", false,
                    "error", e.getMessage());
        }
    }

    @Override
    public Participant addParticipantToMeeting(String meetingId, String userId, Participant.RoleParticipant role) {
        Renion meeting = renionRepository.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // Check if already participant
        Optional<Participant> existingParticipant = participantRepository.findByUserAndRenion(user, meeting);

        if (existingParticipant.isPresent()) {
            // Update existing participant
            Participant participant = existingParticipant.get();
            participant.setRoleParticipant(role);
            return participantRepository.save(participant);
        } else {
            // Create new participant
            Participant participant = Participant.builder()
                    .user(user)
                    .renion(meeting)
                    .roleParticipant(role)
                    .statutInvitation(Participant.StatutInvitation.EN_ATTENTE) // Will be set by default but explicit
                    .present(false)
                    .build();
            return participantRepository.save(participant);
        }
    }

    @Override
    public void removeParticipantFromMeeting(String meetingId, String userId) {
        Renion meeting = renionRepository.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        participantRepository.deleteByUserAndRenion(user, meeting);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Participant> getMeetingParticipants(String meetingId) {
        return participantRepository.findByRenionId(meetingId);
    }

    @Override
    public Participant updateParticipantStatus(String meetingId, String userId,
            Participant.StatutInvitation statut, String motif) {
        Optional<Participant> participantOpt = participantRepository.findByUserIdAndRenionId(userId, meetingId);

        if (participantOpt.isPresent()) {
            Participant participant = participantOpt.get();
            participant.setStatutInvitation(statut);
            participant.setDateReponse(new Date());

            if (statut == Participant.StatutInvitation.DECLINE) {
                participant.setMotifDeclin(motif);
            }

            return participantRepository.save(participant);
        } else {
            throw new RuntimeException("Participant not found");
        }
    }

    @Override
    public Participant markParticipantAttendance(String meetingId, String userId, boolean present) {
        Optional<Participant> participantOpt = participantRepository.findByUserIdAndRenionId(userId, meetingId);

        if (participantOpt.isPresent()) {
            Participant participant = participantOpt.get();
            participant.setPresent(present);

            if (present) {
                participant.setHeureArrivee(new Date());
            } else {
                participant.setHeureSortie(new Date());
            }

            return participantRepository.save(participant);
        } else {
            throw new RuntimeException("Participant not found");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserParticipant(String meetingId, String userId) {
        return participantRepository.existsByUserIdAndRenionId(userId, meetingId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Participant> getUserMeetingParticipations(String userId) {
        return participantRepository.findUserMeetingParticipations(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getMeetingStatistics(String meetingId) {
        try {
            Long totalParticipants = participantRepository.countByRenionId(meetingId);
            Long acceptedParticipants = participantRepository.countAcceptedParticipants(meetingId);
            List<Participant> presentParticipants = participantRepository.findPresentParticipants(meetingId);

            Map<String, Long> statusBreakdown = participantRepository.findByRenionId(meetingId)
                    .stream()
                    .collect(Collectors.groupingBy(
                            participant -> participant.getStatutInvitation().name(),
                            Collectors.counting()));

            Map<String, Long> roleBreakdown = participantRepository.findByRenionId(meetingId)
                    .stream()
                    .collect(Collectors.groupingBy(
                            participant -> participant.getRoleParticipant().name(),
                            Collectors.counting()));

            return Map.of(
                    "meetingId", meetingId,
                    "totalParticipants", totalParticipants,
                    "acceptedParticipants", acceptedParticipants,
                    "presentParticipants", (long) presentParticipants.size(),
                    "statusBreakdown", statusBreakdown,
                    "roleBreakdown", roleBreakdown,
                    "attendanceRate",
                    totalParticipants > 0 ? (double) presentParticipants.size() / totalParticipants * 100 : 0.0);

        } catch (Exception e) {
            log.error("Error getting meeting statistics for: " + meetingId, e);
            return Map.of(
                    "error", e.getMessage(),
                    "meetingId", meetingId);
        }
    }
}