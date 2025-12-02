# Système de Contrôle d'Accès Basé sur les Réunions

## Vue d'ensemble

Le système de contrôle d'accès basé sur les réunions est une fonctionnalité de sécurité qui restreint l'accès aux services utilisateur lorsqu'une réunion est programmée dans les prochaines heures configurées (par défaut 48h). Ce système garantit que les utilisateurs se concentrent sur les réunions importantes et utilisent uniquement les fonctionnalités liées aux réunions pendant ces périodes critiques.

## Architecture

### Composants Principaux

1. **MeetingAccessControlFilter** - Filtre Spring Security qui intercepte les requêtes
2. **MeetingAccessControlConfig** - Configuration centralisée du système
3. **MeetingPlatformController** - Contrôleur spécialisé pour les opérations de réunion
4. **RenionService** - Service métier pour les opérations de plateforme de réunion

### Flux de Fonctionnement

```
Requête HTTP → MeetingAccessControlFilter → Vérification Statut Réunion → Décision d'Accès
```

## Configuration

### Propriétés de Configuration

Ajoutez dans votre `application.properties` ou `application.yml` :

```properties
# Configuration du contrôle d'accès aux réunions
meeting.access.control.enabled=true
meeting.access.control.restriction-hours=48
meeting.access.control.post-meeting-access-hours=1

# Routes autorisées pendant les réunions
meeting.access.control.allowed-meeting-routes[0]=/api/v1/user/renion-platform
meeting.access.control.allowed-meeting-routes[1]=/api/v1/user/meeting-platform
meeting.access.control.allowed-meeting-routes[2]=/api/v1/auth
meeting.access.control.allowed-meeting-routes[3]=/api/v1/logout
meeting.access.control.allowed-meeting-routes[4]=/api/v1/refresh-token
meeting.access.control.allowed-meeting-routes[5]=/api/v1/user/profile
meeting.access.control.allowed-meeting-routes[6]=/api/v1/websocket
meeting.access.control.allowed-meeting-routes[7]=/ws

# Routes exclues du contrôle
meeting.access.control.excluded-routes[0]=/api/v1/auth
meeting.access.control.excluded-routes[1]=/api/v1/admin
meeting.access.control.excluded-routes[2]=/api/v1/public
meeting.access.control.excluded-routes[3]=/actuator
meeting.access.control.excluded-routes[4]=/swagger-ui
meeting.access.control.excluded-routes[5]=/v3/api-docs
meeting.access.control.excluded-routes[6]=/error

# Messages personnalisés
meeting.access.control.messages.meeting-approaching=Service temporairement indisponible. Réunion prévue dans les prochaines heures.
meeting.access.control.messages.meeting-active=Seules les fonctionnalités de réunion sont disponibles pendant cette période.
meeting.access.control.messages.access-denied=Accès non autorisé pendant cette période de réunion.

# Configuration de logging
meeting.access.control.logging.enabled=true
meeting.access.control.logging.log-blocked=true
meeting.access.control.logging.log-allowed=false
meeting.access.control.logging.level=INFO
```

## États du Système

### 1. Aucune Réunion (NO_MEETING)
- **Comportement** : Accès normal à tous les services
- **Condition** : Aucune réunion planifiée dans les prochaines heures configurées

### 2. Réunion Approche (MEETING_APPROACHING) 
- **Comportement** : Accès restreint aux services essentiels uniquement
- **Condition** : Réunion planifiée dans les prochaines X heures (configurable)
- **Services autorisés** :
  - Authentification (`/api/v1/auth`)
  - Profil utilisateur (`/api/v1/user/profile`)
  - Déconnexion (`/api/v1/logout`)
  - Informations sur les restrictions (`/api/v1/user/renion-platform/restrictions-info`)

### 3. Réunion Active ou Récente (MEETING_ACTIVE_OR_RECENT)
- **Comportement** : Seules les fonctionnalités de réunion sont disponibles
- **Condition** : Réunion en cours ou terminée depuis moins de X heures (configurable)
- **Services autorisés** : Toutes les routes de la plateforme de réunion

## API de la Plateforme de Réunion

### Endpoints Disponibles Pendant les Réunions

#### 1. Réunions Actives
```http
GET /api/v1/user/renion-platform/active-meetings
```
Retourne les réunions actives ou imminentes pour l'utilisateur connecté.

#### 2. Rejoindre une Réunion
```http
GET /api/v1/user/renion-platform/{meetingId}/join
```
Obtient les détails d'accès pour rejoindre une réunion.

#### 3. Statut de la Réunion
```http
GET /api/v1/user/renion-platform/{meetingId}/status
```
Obtient le statut actuel d'une réunion.

#### 4. Marquer la Présence
```http
POST /api/v1/user/renion-platform/{meetingId}/attendance
```
Marque la présence de l'utilisateur à la réunion.

#### 5. Documents de Réunion
```http
GET /api/v1/user/renion-platform/{meetingId}/documents
```
Récupère les documents partagés pour la réunion.

#### 6. Chat de Réunion
```http
POST /api/v1/user/renion-platform/{meetingId}/chat
Content-Type: application/json

{
  "message": "Message à envoyer"
}
```

```http
GET /api/v1/user/renion-platform/{meetingId}/chat/history
```

#### 7. Quitter la Réunion
```http
POST /api/v1/user/renion-platform/{meetingId}/leave
```

#### 8. Informations sur les Restrictions
```http
GET /api/v1/user/renion-platform/restrictions-info
```

## Modèle de Données

### Participant (Amélioré)

```java
@Entity
public class Participant {
    @Id
    @GeneratedValue
    private Long id;
    
    // Informations personnelles
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    
    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    private Renion renion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;
    
    // Suivi de présence
    private Boolean present = false;
    private Date heureArrivee;
    private Date heureSortie;
    private String commentaire;
    
    // Métadonnées
    private Date dateInvitation;
    private Date dateReponse;
    private StatutInvitation statutInvitation;
}
```

### Base de Données

#### Nouvelle Requête dans RenionDao
```java
@Query("SELECT DISTINCT r FROM Renion r " +
       "LEFT JOIN r.participants p " +
       "WHERE (r.projetRenion.chef.id = :userId " +
       "   OR r.projetRenion.projectID IN (" +
       "       SELECT m.projet.projectID FROM Modules m WHERE m.encadrant.id = :userId" +
       "   ) " +
       "   OR p.user.id = :userId) " +
       "AND r.date BETWEEN :startDate AND :endDate " +
       "AND r.statut != 'ANNULEE' " +
       "ORDER BY r.date ASC")
List<Renion> findUpcomingMeetingsForUser(@Param("userId") String userId, 
                                        @Param("startDate") Date startDate, 
                                        @Param("endDate") Date endDate);
```

## Intégration avec Spring Security

Le filtre est automatiquement intégré dans la chaîne de sécurité Spring :

```java
@Configuration
public class EnterpriseSecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            // ... autres configurations ...
            .addFilterBefore(meetingAccessControlFilter, EnterpriseJwtAuthenticationFilter.class)
            .build();
    }
}
```

## Exemples d'Utilisation

### 1. Vérifier le Statut des Restrictions

```javascript
// Frontend - Vérifier les restrictions avant d'accéder aux services
fetch('/api/v1/user/renion-platform/restrictions-info')
  .then(response => response.json())
  .then(data => {
    if (data.restrictionsActive) {
      // Afficher un message à l'utilisateur
      showMeetingRestrictionMessage(data.message);
      // Rediriger vers la plateforme de réunion
      window.location.href = '/meeting-platform';
    }
  });
```

### 2. Rejoindre une Réunion

```javascript
// Rejoindre une réunion active
async function joinMeeting(meetingId) {
  try {
    const response = await fetch(`/api/v1/user/renion-platform/${meetingId}/join`);
    const joinDetails = await response.json();
    
    if (joinDetails.connectionInfo) {
      // Ouvrir la réunion dans une nouvelle fenêtre
      window.open(joinDetails.connectionInfo.url, '_blank');
      
      // Marquer la présence
      await fetch(`/api/v1/user/renion-platform/${meetingId}/attendance`, {
        method: 'POST'
      });
    }
  } catch (error) {
    console.error('Erreur lors de la connexion à la réunion:', error);
  }
}
```

## Codes de Réponse HTTP

- **200 OK** : Accès autorisé, requête traitée normalement
- **503 Service Unavailable** : Service bloqué en raison d'une réunion approchante
- **403 Forbidden** : Accès non autorisé pendant une période de réunion active

## Logging et Monitoring

### Messages de Log

```
INFO  - Accès bloqué pour l'utilisateur user-123 sur /api/v1/user/projects - Réunion approche
INFO  - Route de réunion autorisée: /api/v1/user/renion-platform/active-meetings
DEBUG - Accès normal autorisé pour l'utilisateur user-456 sur /api/v1/user/dashboard
```

### Métriques Recommandées

- Nombre de requêtes bloquées par période
- Nombre d'utilisateurs affectés par les restrictions
- Utilisation des routes de réunion pendant les périodes actives
- Temps moyen de restriction par utilisateur

## Sécurité

### Points de Sécurité Importants

1. **Validation des Permissions** : Le système vérifie que l'utilisateur a accès à la réunion avant d'autoriser les opérations
2. **Isolation des Données** : Chaque utilisateur ne peut accéder qu'aux réunions auxquelles il participe
3. **Audit Trail** : Toutes les actions sont loggées pour traçabilité
4. **Configuration Flexible** : Possibilité de désactiver le système en cas d'urgence

### Configuration de Production

```properties
# Configuration recommandée pour la production
meeting.access.control.enabled=true
meeting.access.control.restriction-hours=24
meeting.access.control.post-meeting-access-hours=0.5
meeting.access.control.logging.log-blocked=true
meeting.access.control.logging.log-allowed=false
```

## Dépannage

### Problèmes Courants

1. **Filtre ne fonctionne pas** : Vérifier que `meeting.access.control.enabled=true`
2. **Accès bloqué par erreur** : Vérifier les routes dans `excluded-routes`
3. **Réunions non détectées** : Vérifier la requête `findUpcomingMeetingsForUser`
4. **Performance** : Optimiser la requête de vérification des réunions avec des index appropriés

### Commandes de Debug

```bash
# Vérifier la configuration
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/api/v1/user/renion-platform/restrictions-info

# Tester l'accès à une route normale
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/api/v1/user/projects

# Tester l'accès aux réunions actives
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/api/v1/user/renion-platform/active-meetings
```