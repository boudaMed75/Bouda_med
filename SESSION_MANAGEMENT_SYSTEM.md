# Session Management System for Connected Users

## Overview
This system allows connected users (encadrants) to retrieve sessions (séances) from their associated modules in active projects. If no sessions are found, the system returns an empty list.

## Features

### 1. Session Filtering
- **Active Projects Only**: Returns sessions only from active projects
- **User Context**: Only shows sessions from modules where the user is the encadrant
- **Security**: Role-based access control ensures users only see their own sessions

### 2. Multiple Filtering Options
- All sessions in active projects
- Sessions by specific project
- Sessions by specific module
- Sessions by day of the week
- Active sessions only (non-cancelled, active schedule)

## API Endpoints

### Primary Endpoint
```
GET /api/v1/user/seances/active-projects
```
**Main endpoint** - Returns sessions from user's modules in active projects.
Returns empty list if no sessions found.

### Additional Endpoints

#### Get Active Sessions Only
```
GET /api/v1/user/seances/active
```
Returns only active sessions (active projects + active schedules + non-cancelled).

#### Get All User Sessions
```
GET /api/v1/user/seances/all
```
Returns all sessions for the user, regardless of project status.

#### Get Sessions by Project
```
GET /api/v1/user/seances/project/{projectId}
```
Returns sessions for a specific project.

#### Get Sessions by Module
```
GET /api/v1/user/seances/module/{moduleId}
```
Returns sessions for a specific module.

#### Get Sessions by Day
```
GET /api/v1/user/seances/day/{dayOfWeek}
```
Returns sessions for a specific day. Valid values: LUNDI, MARDI, MERCREDI, JEUDI, VENDREDI, SAMEDI, DIMANCHE.

#### Check if User Has Sessions
```
GET /api/v1/user/seances/has-seances
```
Returns boolean status and count of sessions in active projects.

#### Get Session Statistics
```
GET /api/v1/user/seances/stats
```
Returns comprehensive statistics about user's sessions.

#### Default Endpoint
```
GET /api/v1/user/seances
```
Same as `/active-projects` - returns sessions from active projects.

## Response Format

### Session Response (SeanceResponseDto)
```json
{
  "id": "seance-123",
  "heureDebut": "09:00:00",
  "heureFin": "11:00:00",
  "jourSemaine": "LUNDI",
  "dateSeance": "2024-08-26T00:00:00.000Z",
  "statusSeance": "PLANIFIEE",
  "salle": "Salle A101",
  "notes": "Session de développement React",
  "dureeMinutes": 120,
  
  "moduleId": "module-456",
  "moduleName": "React Development",
  "moduleDescription": "Module de développement React avancé",
  
  "projectId": "project-789",
  "projectName": "Projet Été 2024",
  "projectIsActive": true,
  
  "emploiDuTempsId": "schedule-012",
  "emploiDuTempsNom": "Planning Été 2024",
  "emploiDuTempsDateDebut": "2024-07-01T00:00:00.000Z",
  "emploiDuTempsDateFin": "2024-10-01T00:00:00.000Z",
  "emploiDuTempsEstActif": true,
  
  "estEnCours": false,
  "estAujourdhui": false,
  "dureeEnHeures": 2.0
}
```

### Has Sessions Response
```json
{
  "hasSeances": true,
  "count": 5,
  "message": "Vous avez 5 séances dans vos projets actifs"
}
```

### Statistics Response
```json
{
  "totalSeances": 12,
  "activeProjectSeances": 8,
  "activeSeances": 6,
  "hasSeances": true,
  "hasActiveSeances": true
}
```

## Business Logic

### Session Filtering Rules
1. **User Context**: Only sessions from modules where `module.encadrant.id = currentUserId`
2. **Active Projects**: Only projects where `projet.isActive = true`
3. **Active Sessions**: Excludes cancelled sessions and inactive schedules
4. **Security**: All endpoints require USER role authentication

### Empty List Scenarios
The system returns an empty list when:
- User has no modules assigned
- User's modules are not in active projects
- No sessions are scheduled for user's modules
- All sessions are cancelled or inactive

### Database Queries
The service uses optimized JPA queries to:
- Join across Seance → Module → Projet → User relationships
- Filter by user context and project status
- Order results by day and start time
- Handle null values gracefully

## Security

### Access Control
- All endpoints require `@PreAuthorize("hasRole('USER')")`
- Uses `SecurityUtils.getCurrentUserIdOrThrow()` for user context
- No cross-user data access allowed
- Follows enterprise security patterns

### Error Handling
- Graceful error handling with empty list returns
- Comprehensive logging for debugging
- Exception isolation to prevent service failures

## Usage Examples

### Frontend Integration
```javascript
// Get sessions for active projects
fetch('/api/v1/user/seances/active-projects')
  .then(response => response.json())
  .then(sessions => {
    if (sessions.length === 0) {
      showMessage('Aucune séance programmée dans vos projets actifs');
    } else {
      displaySessions(sessions);
    }
  });

// Check if user has sessions
fetch('/api/v1/user/seances/has-seances')
  .then(response => response.json())
  .then(data => {
    if (data.hasSeances) {
      showNotificationBadge(data.count);
    }
  });
```

### Mobile App Integration
```javascript
// Get sessions by day for calendar view
const days = ['LUNDI', 'MARDI', 'MERCREDI', 'JEUDI', 'VENDREDI'];
for (const day of days) {
  fetch(`/api/v1/user/seances/day/${day}`)
    .then(response => response.json())
    .then(sessions => addToCalendar(day, sessions));
}
```

## Performance Considerations

### Optimizations
- Repository queries use JPA joins to minimize database calls
- Results ordered at database level
- Lazy loading for related entities
- Efficient filtering in single queries

### Caching
Consider adding caching for:
- User's active projects list
- Module assignments
- Frequently accessed session data

## Testing

### Unit Tests
Test scenarios should include:
- User with sessions in active projects
- User with no sessions
- User with sessions in inactive projects only
- Invalid project/module IDs
- Different session statuses

### Integration Tests
- End-to-end API testing
- Security role validation
- Database query performance
- Error handling scenarios