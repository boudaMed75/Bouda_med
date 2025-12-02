package bouda.med.company.dao;

import bouda.med.company.models.Participant;
import bouda.med.company.models.Participant.StatutInvitation;
import bouda.med.company.models.Participant.RoleParticipant;
import bouda.med.company.models.Renion;
import bouda.med.company.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantDao extends JpaRepository<Participant, String> {
    
    /**
     * Find participants by meeting
     */
    List<Participant> findByRenion(Renion renion);
    
    /**
     * Find participants by meeting ID
     */
    @Query("SELECT p FROM Participant p WHERE p.renion.id = :renionId")
    List<Participant> findByRenionId(@Param("renionId") String renionId);
    
    /**
     * Find participants by user
     */
    List<Participant> findByUser(User user);
    
    /**
     * Find participants by user ID
     */
    @Query("SELECT p FROM Participant p WHERE p.user.id = :userId")
    List<Participant> findByUserId(@Param("userId") String userId);
    
    /**
     * Find specific participant by user and meeting
     */
    Optional<Participant> findByUserAndRenion(User user, Renion renion);
    
    /**
     * Find participant by user ID and meeting ID
     */
    @Query("SELECT p FROM Participant p WHERE p.user.id = :userId AND p.renion.id = :renionId")
    Optional<Participant> findByUserIdAndRenionId(@Param("userId") String userId, @Param("renionId") String renionId);
    
    /**
     * Find participants by meeting and status
     */
    List<Participant> findByRenionAndStatutInvitation(Renion renion, StatutInvitation statut);
    
    /**
     * Find participants by meeting ID and status
     */
    @Query("SELECT p FROM Participant p WHERE p.renion.id = :renionId AND p.statutInvitation = :statut")
    List<Participant> findByRenionIdAndStatut(@Param("renionId") String renionId, @Param("statut") StatutInvitation statut);
    
    /**
     * Find participants by role
     */
    List<Participant> findByRoleParticipant(RoleParticipant role);
    
    /**
     * Find present participants for a meeting
     */
    @Query("SELECT p FROM Participant p WHERE p.renion.id = :renionId AND p.present = true")
    List<Participant> findPresentParticipants(@Param("renionId") String renionId);
    
    /**
     * Count participants by meeting
     */
    @Query("SELECT COUNT(p) FROM Participant p WHERE p.renion.id = :renionId")
    Long countByRenionId(@Param("renionId") String renionId);
    
    /**
     * Count accepted participants by meeting
     */
    @Query("SELECT COUNT(p) FROM Participant p WHERE p.renion.id = :renionId AND p.statutInvitation = 'ACCEPTE'")
    Long countAcceptedParticipants(@Param("renionId") String renionId);
    
    /**
     * Check if user is participant in meeting
     */
    @Query("SELECT COUNT(p) > 0 FROM Participant p WHERE p.user.id = :userId AND p.renion.id = :renionId")
    boolean existsByUserIdAndRenionId(@Param("userId") String userId, @Param("renionId") String renionId);
    
    /**
     * Find participants by meeting and role
     */
    @Query("SELECT p FROM Participant p WHERE p.renion.id = :renionId AND p.roleParticipant = :role")
    List<Participant> findByRenionIdAndRole(@Param("renionId") String renionId, @Param("role") RoleParticipant role);
    
    /**
     * Find all meetings for a user with their participation status
     */
    @Query("SELECT p FROM Participant p WHERE p.user.id = :userId ORDER BY p.renion.date DESC")
    List<Participant> findUserMeetingParticipations(@Param("userId") String userId);
    
    /**
     * Delete participant by user and meeting
     */
    void deleteByUserAndRenion(User user, Renion renion);
    
    /**
     * Delete participants by meeting
     */
    void deleteByRenion(Renion renion);
}