# 👥 Configuration pour Ajouter des Utilisateurs aux Réunions

## Vue d'ensemble

Cette configuration établit une relation **Many-to-Many** entre les entités `User` et `Renion` via l'entité `Participant`. Elle permet de gérer les participants aux réunions avec des rôles, statuts d'invitation, suivi de présence et plus.

## 📋 Architecture

### Schéma de Relation

```mermaid
graph TD
    A[User] --> B[Participant]
    B --> C[Renion]
    B --> D[StatutInvitation]
    B --> E[RoleParticipant]
    
    subgraph "Participant Entity"
        F[id: String]
        G[statutInvitation: ENUM]
        H[roleParticipant: ENUM]
        I[present: Boolean]
        J[heureArrivee: Date]
        K[heureSortie: Date]
        L[commentaire: String]
    end
```

## 🔧 Configuration des Entités

### 1. Participant (Entité de Liaison)

**Fichier:** `d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\models\Participant.java`

```java
@Entity
@Table(name = "participant")
public class Participant extends AuditableEntity {
    
    // Énumérations
    public enum StatutInvitation {
        INVITE,      // Invité
        ACCEPTE,     // Accepté
        DECLINE,     // Décliné
        EN_ATTENTE   // En attente de réponse
    }

    public enum RoleParticipant {
        ORGANISATEUR,   // Organisateur/Chef de projet
        ENCADRANT,      // Encadrant/Superviseur
        INVITE,         // Invité
        OBSERVATEUR     // Observateur
    }

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "renion_id", nullable = false)
    private Renion renion;

    // Suivi de participation
    private StatutInvitation statutInvitation = StatutInvitation.EN_ATTENTE;
    private RoleParticipant roleParticipant = RoleParticipant.INVITE;
    private Boolean present = false;
    private Date heureArrivee;
    private Date heureSortie;
    
    // Métadonnées
    private Date dateInvitation;
    private Date dateReponse;
    private String motifDeclin;
}
```

### 2. User (Mise à jour)

**Fichier:** `d:/boudaMedCmp/Bouda_med/src/main/java/bouda/med/company/user/User.java`

```java
@Entity(name = "encadrants")
public class User extends AuditableEntity implements UserDetails {
    
    // Relations existantes...
    
    // Nouvelle relation avec les participations
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Participant> participations;
}
```

### 3. Renion (Mise à jour)

**Fichier:** `d:/boudaMedCmp/Bouda_med/src/main/java/bouda/med/company/models/Renion.java`

```java
@Entity
public class Renion extends AuditableEntity {
    
    // Champs existants...
    
    // Nouvelle relation avec les participants
    @OneToMany(mappedBy = "renion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Participant> participants;
}
```

## 🗃️ Couche DAO

### ParticipantDao

**Fichier:** `d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\dao\ParticipantDao.java`

```java
@Repository
public interface ParticipantDao extends JpaRepository<Participant, String> {
    
    // Requêtes par réunion
    List<Participant> findByRenion(Renion renion);
    List<Participant> findByRenionId(String renionId);
    
    // Requêtes par utilisateur
    List<Participant> findByUser(User user);
    List<Participant> findByUserId(String userId);
    
    // Requêtes combinées
    Optional<Participant> findByUserAndRenion(User user, Renion renion);
    Optional<Participant> findByUserIdAndRenionId(String userId, String renionId);
    
    // Requêtes par statut
    List<Participant> findByRenionAndStatutInvitation(Renion renion, StatutInvitation statut);
    List<Participant> findByRenionIdAndStatut(String renionId, StatutInvitation statut);
    
    // Requêtes par rôle
    List<Participant> findByRoleParticipant(RoleParticipant role);
    List<Participant> findByRenionIdAndRole(String renionId, RoleParticipant role);
    
    // Présence
    List<Participant> findPresentParticipants(String renionId);
    
    // Statistiques
    Long countByRenionId(String renionId);
    Long countAcceptedParticipants(String renionId);
    
    // Vérifications
    boolean existsByUserIdAndRenionId(String userId, String renionId);
}
```

## 🔧 Couche Service

### Méthodes Ajoutées à RenionService

**Fichier:** `d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\services\Renion\RenionService.java`

#### Gestion des Encadrants
```java
// Assigner des encadrants à une réunion
Map<String, Object> assignSupervisorsToMeeting(String meetingId, List<String> supervisorIds);

// Obtenir les encadrants assignés
List<Map<String, Object>> getAssignedSupervisors(String meetingId);

// Obtenir les encadrants disponibles pour un projet
List<Map<String, Object>> getAvailableSupervisorsForProject(String projectId);

// Retirer un encadrant d'une réunion
Map<String, Object> removeSupervisorFromMeeting(String meetingId, String supervisorId);
```

#### Gestion des Participants
```java
// Ajouter un participant
Participant addParticipantToMeeting(String meetingId, String userId, RoleParticipant role);

// Retirer un participant
void removeParticipantFromMeeting(String meetingId, String userId);

// Obtenir tous les participants
List<Participant> getMeetingParticipants(String meetingId);

// Mettre à jour le statut d'un participant
Participant updateParticipantStatus(String meetingId, String userId, StatutInvitation statut, String motif);

// Marquer la présence
Participant markParticipantAttendance(String meetingId, String userId, boolean present);
```

#### Utilitaires
```java
// Vérifier si un utilisateur est participant
boolean isUserParticipant(String meetingId, String userId);

// Obtenir les participations d'un utilisateur
List<Participant> getUserMeetingParticipations(String userId);

// Statistiques de réunion
Map<String, Object> getMeetingStatistics(String meetingId);
```

## 🎯 Endpoints API (RenionController)

### Gestion des Réunions de Lancement

#### 1. Créer une Réunion de Lancement
```http
POST /api/v1/admin/renion/create-launch-meeting
Content-Type: application/json

{
  "projectId": "project-uuid",
  "titre": "Réunion de Lancement - Projet X",
  "lieu": "Salle de conférence A",
  "date": "2025-02-15",
  "heure": "09:00",
  "duree": 3
}
```

**Réponse:**
```json
{
  "success": true,
  "message": "Réunion de lancement créée avec succès",
  "meetingId": "meeting-uuid",
  "meetingDetails": {
    "id": "meeting-uuid",
    "titre": "Réunion de Lancement - Projet X",
    "type": "LANCEMENT_PROJET",
    "date": "2025-02-15",
    "heure": "09:00:00",
    "lieu": "Salle de conférence A"
  },
  "nextStep": "Assigner les participants à la réunion"
}
```

#### 2. Assigner des Encadrants
```http
POST /api/v1/admin/renion/{reunionId}/assign-supervisors
Content-Type: application/json

{
  "supervisorIds": ["user-1", "user-2", "user-3"],
  "mandatory": true,
  "note": "Présence obligatoire pour cette réunion de lancement"
}
```

**Réponse:**
```json
{
  "success": true,
  "meetingId": "meeting-uuid",
  "assignedSupervisors": ["user-1", "user-2", "user-3"],
  "assignedCount": 3,
  "errors": [],
  "message": "3 supervisors assigned successfully"
}
```

#### 3. Obtenir les Encadrants Assignés
```http
GET /api/v1/admin/renion/{reunionId}/assigned-supervisors
```

**Réponse:**
```json
{
  "success": true,
  "supervisors": [
    {
      "participantId": "participant-1",
      "userId": "user-1",
      "nom": "Dupont",
      "prenom": "Jean",
      "email": "jean.dupont@company.com",
      "role": "ENCADRANT",
      "statut": "ACCEPTE",
      "present": false,
      "dateInvitation": "2025-01-15T10:00:00.000"
    }
  ],
  "count": 1
}
```

#### 4. Obtenir les Encadrants Disponibles
```http
GET /api/v1/admin/renion/project/{projectId}/available-supervisors
```

**Réponse:**
```json
{
  "success": true,
  "supervisors": [
    {
      "id": "user-1",
      "nom": "Dupont",
      "prenom": "Jean",
      "email": "jean.dupont@company.com",
      "role": "USER"
    }
  ],
  "count": 1
}
```

#### 5. Retirer un Encadrant
```http
DELETE /api/v1/admin/renion/{reunionId}/remove-supervisor/{supervisorId}
```

**Réponse:**
```json
{
  "success": true,
  "message": "Supervisor removed successfully",
  "meetingId": "meeting-uuid",
  "supervisorId": "user-1"
}
```

#### 6. Créer une Réunion Complète (Auto-assignation)
```http
POST /api/v1/admin/renion/create-complete-launch-meeting
Content-Type: application/json

{
  "projectId": "project-uuid",
  "titre": "Réunion de Lancement Complète",
  "lieu": "Salle principale",
  "date": "2025-02-20",
  "heure": "14:00",
  "duree": 4
}
```

**Réponse:**
```json
{
  "success": true,
  "message": "Réunion de lancement créée et encadrants assignés avec succès",
  "meetingId": "meeting-uuid",
  "projectId": "project-uuid",
  "assignedSupervisors": 5,
  "meetingDetails": {
    "id": "meeting-uuid",
    "titre": "Réunion de Lancement Complète"
  }
}
```

## 📊 DTOs de Support

### AssignSupervisorsRequestDto
```java
@Data
@Builder
public class AssignSupervisorsRequestDto {
    private List<String> supervisorIds;
    private String meetingId;
    private String defaultRole = "ENCADRANT";
    private Boolean autoAccept = true;
    private Boolean sendNotifications = true;
}
```

### ParticipantResponseDto
```java
@Data
@Builder
public class ParticipantResponseDto {
    private String id;
    private String userId;
    private String userNom;
    private String userPrenom;
    private String userEmail;
    private String meetingId;
    private String meetingTitre;
    private StatutInvitation statutInvitation;
    private RoleParticipant roleParticipant;
    private Boolean present;
    private Date heureArrivee;
    private Date heureSortie;
    private String commentaire;
    private Date dateInvitation;
    private Date dateReponse;
    private String motifDeclin;
}
```

## 🔍 Exemples d'Utilisation

### 1. Workflow Complet de Création

```bash
# 1. Créer une réunion de lancement
curl -X POST http://localhost:8080/api/v1/admin/renion/create-launch-meeting \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "projectId": "proj-123",
    "titre": "Lancement Projet Hospital",
    "date": "2025-03-01",
    "heure": "09:00",
    "lieu": "Salle A"
  }'

# 2. Obtenir les encadrants disponibles
curl -H "Authorization: Bearer <admin-token>" \
  http://localhost:8080/api/v1/admin/renion/project/proj-123/available-supervisors

# 3. Assigner des encadrants
curl -X POST http://localhost:8080/api/v1/admin/renion/meeting-123/assign-supervisors \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "supervisorIds": ["user-1", "user-2"],
    "mandatory": true
  }'

# 4. Vérifier les assignations
curl -H "Authorization: Bearer <admin-token>" \
  http://localhost:8080/api/v1/admin/renion/meeting-123/assigned-supervisors
```

### 2. Gestion des Participants (via Service)

```java
// Ajouter un participant avec un rôle spécifique
Participant participant = renionService.addParticipantToMeeting(
    "meeting-123", 
    "user-456", 
    Participant.RoleParticipant.OBSERVATEUR
);

// Marquer la présence
renionService.markParticipantAttendance("meeting-123", "user-456", true);

// Mettre à jour le statut d'invitation
renionService.updateParticipantStatus(
    "meeting-123", 
    "user-456", 
    Participant.StatutInvitation.ACCEPTE, 
    null
);

// Obtenir les statistiques
Map<String, Object> stats = renionService.getMeetingStatistics("meeting-123");
// Résultat:
// {
//   "totalParticipants": 5,
//   "acceptedParticipants": 4,
//   "presentParticipants": 3,
//   "attendanceRate": 60.0,
//   "statusBreakdown": {"ACCEPTE": 4, "EN_ATTENTE": 1},
//   "roleBreakdown": {"ENCADRANT": 3, "OBSERVATEUR": 2}
// }
```

## ✅ Fonctionnalités Disponibles

### ✨ Gestion des Participants
- ✅ **Assignation Multiple** - Assigner plusieurs encadrants en une fois
- ✅ **Rôles Flexibles** - ORGANISATEUR, ENCADRANT, INVITE, OBSERVATEUR
- ✅ **Statuts d'Invitation** - INVITE, ACCEPTE, DECLINE, EN_ATTENTE
- ✅ **Suivi de Présence** - Heure d'arrivée et de sortie
- ✅ **Auto-assignation** - Assignation automatique des encadrants du projet

### 📊 Suivi et Statistiques
- ✅ **Statistiques de Participation** - Taux de présence, répartition par statut/rôle
- ✅ **Historique** - Toutes les participations d'un utilisateur
- ✅ **Audit Trail** - Héritage d'AuditableEntity pour traçabilité

### 🔐 Sécurité et Validation
- ✅ **Contrôle d'Accès** - Endpoints admin uniquement
- ✅ **Validation** - Vérification de l'existence des utilisateurs et réunions
- ✅ **Gestion d'Erreurs** - Messages d'erreur détaillés

### 🔄 Intégration
- ✅ **Workflow de Lancement** - Intégration avec le système de lancement de projet
- ✅ **Base de Données** - Relations JPA/Hibernate complètes
- ✅ **API REST** - Endpoints complets et documentés

## 🚀 Prochaines Étapes

1. **Tests** - Écrire des tests unitaires et d'intégration
2. **Notifications** - Système de notifications par email/SMS
3. **Interface** - Interface utilisateur pour gérer les participants
4. **Rapports** - Génération de rapports de participation
5. **Performance** - Optimisation des requêtes avec pagination

La configuration est maintenant complète et prête à être utilisée ! 🎉