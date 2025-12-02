# Role-Based Performance Access System

## Overview
This document describes the implementation of role-based access control for the Performance Analysis Service, similar to ChapitreUserService pattern.

## Architecture

### Core Components

1. **PerformanceAnalysisService** - Core business logic for performance calculations
2. **PerformanceAccessService** - Role-based access control wrapper service  
3. **AdminPerformanceController** - Full access for administrators
4. **UserPerformanceController** - Role-based access for users

## Role-Based Access Control

### User Roles

| Role | Description | Access Level |
|------|-------------|--------------|
| `ADMIN` | System administrator | ✅ Full access to all performance data |
| `USER` with projects | Chef de projet | ✅ Access to their projects and associated users |
| `USER` with modules | Encadrant | ✅ Access to their own modules and personal data |
| `USER` standard | Standard user | ✅ Access to personal performance data only |

### Access Verification Logic

```java
// Admin: Full access
if (currentUser.getRole() == Role.ADMIN) {
    // ✅ Access granted
}

// Chef de projet: Access to their projects
else if (isChefDeProjet(currentUserId)) {
    if (isUserInChefProjetProjects(currentUserId, targetUserId)) {
        // ✅ Access granted
    }
}

// Encadrant/Standard user: Personal data only
else {
    if (currentUserId.equals(targetUserId)) {
        // ✅ Access granted
    }
}
```

## Service Methods

### PerformanceAccessService

#### User Performance Analysis
- `analysePerformanceUtilisateur(userId, startDate, endDate)`
- **Access Control**: Admin (all users), Chef de projet (team members), Self only
- **Returns**: UserPerformanceStats

#### Project Performance Analysis  
- `analysePerformanceProjet(projectId)`
- **Access Control**: Admin (all projects), Chef de projet (own projects only)
- **Returns**: ProjectPerformanceStats

#### Module Performance Analysis
- `analysePerformanceModule(moduleId)` 
- **Access Control**: Admin (all modules), Chef de projet (project modules), Encadrant (own modules)
- **Returns**: ModulePerformanceStats

#### Weekly Statistics
- `getWeeklyStats(userId)`
- **Access Control**: Same as user performance analysis
- **Returns**: WeeklyStats

#### Performance Trends
- `analyseTendances(userId, numberOfWeeks)`
- **Access Control**: Same as user performance analysis  
- **Returns**: PerformanceTrends

#### Complete Dashboard
- `getDashboardComplet(userId)`
- **Access Control**: Same as user performance analysis
- **Returns**: Map<String, Object>

## Controller Endpoints

### Admin Controller (`/api/admin/performance`)
**Security**: `@PreAuthorize("hasRole('ADMIN')")`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/user/{userId}` | User performance analysis |
| GET | `/project/{projectId}` | Project performance analysis |
| GET | `/module/{moduleId}` | Module performance analysis |
| GET | `/user/{userId}/weekly` | Weekly statistics |
| GET | `/user/{userId}/trends` | Performance trends |
| GET | `/user/{userId}/dashboard` | Complete dashboard |
| GET | `/projects/overview` | All projects overview |
| GET | `/modules/overview` | All modules overview |
| GET | `/system/overview` | System-wide statistics |

### User Controller (`/api/user/performance`)
**Security**: `@PreAuthorize("hasAnyRole('USER', 'ADMIN')")`

| Method | Endpoint | Description | Access Control |
|--------|----------|-------------|----------------|
| GET | `/user/{userId}` | User performance analysis | Role-based verification |
| GET | `/my-performance` | Personal performance | Self access |
| GET | `/project/{projectId}` | Project performance | Chef de projet only |
| GET | `/module/{moduleId}` | Module performance | Chef/Encadrant |
| GET | `/user/{userId}/weekly` | Weekly statistics | Role-based |
| GET | `/my-weekly` | Personal weekly stats | Self access |
| GET | `/user/{userId}/trends` | Performance trends | Role-based |
| GET | `/my-trends` | Personal trends | Self access |
| GET | `/user/{userId}/dashboard` | User dashboard | Role-based |
| GET | `/my-dashboard` | Personal dashboard | Self access |
| GET | `/my-projects` | Chef's projects performance | Chef only |
| GET | `/my-modules` | User's modules performance | All users |
| GET | `/my-overview` | Personal overview | All users |

## Role Detection Logic

### Chef de Projet Detection
```java
private boolean isChefDeProjet(String userId) {
    return !projetRepository.findByChefId(userId).isEmpty();
}
```

### Access Verification Helpers
```java
private boolean isUserChefOfProject(String userId, String projetId);
private boolean isUserInChefProjetProjects(String chefId, String userId);
private boolean isModuleInUserProjects(String chefId, String moduleId);
private boolean isModuleOwnedByEncadrant(String encadrantId, String moduleId);
```

## Security Features

### Exception Handling
- `AccessDeniedException` - Thrown when access is denied
- `EntityNotFoundException` - Thrown when entities are not found
- Detailed logging for security audit

### Audit Logging
- All access attempts are logged with user ID and role
- Access denials are logged for security monitoring
- Performance analysis requests are tracked

## Usage Examples

### Admin Access
```java
// Admin can access any user's performance
GET /api/admin/performance/user/any-user-id?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

### Chef de Projet Access
```java
// Chef can access their project members' performance
GET /api/user/performance/user/team-member-id?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59

// Chef can access their projects' performance
GET /api/user/performance/project/their-project-id
```

### Encadrant Access
```java
// Encadrant can access their own performance
GET /api/user/performance/my-performance?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59

// Encadrant can access their modules' performance
GET /api/user/performance/module/their-module-id
```

### Standard User Access
```java
// Standard user can only access personal data
GET /api/user/performance/my-dashboard
GET /api/user/performance/my-weekly
GET /api/user/performance/my-trends
```

## Error Responses

### Access Denied (403)
```json
{
  "error": "Access Denied",
  "message": "Accès refusé: Ce projet ne vous appartient pas",
  "timestamp": "2024-08-25T10:30:00"
}
```

### Entity Not Found (404)  
```json
{
  "error": "Entity Not Found",
  "message": "Utilisateur connecté non trouvé",
  "timestamp": "2024-08-25T10:30:00"
}
```

## Best Practices

1. **Always verify access** before delegating to core service
2. **Log all access attempts** for audit purposes  
3. **Use specific error messages** for debugging while avoiding security information disclosure
4. **Implement fail-safe defaults** - deny access when in doubt
5. **Follow the principle of least privilege** - grant minimum necessary access

## Testing

### Test Scenarios
1. **Admin Access**: Verify admin can access all data
2. **Chef de Projet Access**: Verify access to own projects and team members only
3. **Encadrant Access**: Verify access to own modules and personal data only
4. **Standard User Access**: Verify access to personal data only
5. **Cross-tenant Access**: Verify users cannot access other users' data
6. **Exception Handling**: Verify proper error responses for invalid access

### Security Testing
1. **Authorization Bypass**: Attempt to access unauthorized data
2. **Role Escalation**: Verify users cannot escalate privileges
3. **Data Leakage**: Ensure error messages don't leak sensitive information

## Integration

This system integrates seamlessly with:
- Spring Security role-based authentication
- Existing ChapitreUserService pattern
- ProjectAccessChecker security model
- JWT token-based authentication via SecurityUtils

## Performance Considerations

- Access verification methods are optimized with proper database queries
- Caching can be implemented for frequently accessed role information
- Bulk operations use stream processing for efficiency
- Database queries use indexed fields for optimal performance