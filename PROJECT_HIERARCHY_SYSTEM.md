# Project Hierarchy and Folder Structure Management System

## Overview
This system provides comprehensive management of project hierarchies with automatic folder structure creation for projects, modules, and sub-modules. It ensures that every project has a proper file structure organization with dedicated folders for meetings and modules.

## Features

### 1. Automatic Folder Structure Creation
- **Project Level**: Creates root structure with Meetings and Modules folders
- **Module Level**: Creates individual folders for each module within the Modules directory
- **Sub-Module Level**: Creates sub-folders for each sub-module within their parent module folder
- **Idempotent Operations**: Safe to call multiple times, won't create duplicates

### 2. Complete Project Hierarchy
- Returns projects with all their modules and sub-modules
- Includes folder structure information and statistics
- Provides file counts and storage usage data
- Shows user/encadrant assignments at each level

### 3. Security and Access Control
- Admin endpoints for full system access
- User endpoints for personal project access only
- Role-based security with @PreAuthorize annotations
- User context filtering for data isolation

## API Endpoints

### Admin Endpoints

#### Get All Projects with Hierarchy
```
GET /api/v1/admin/project-hierarchy/all
```
Returns all projects in the system with complete hierarchy and folder structures.

#### Get Active Projects with Hierarchy
```
GET /api/v1/admin/project-hierarchy/active
```
Returns only active projects with their hierarchy.

#### Get Specific Project
```
GET /api/v1/admin/project-hierarchy/{projectId}
```
Returns a specific project with its complete hierarchy.

#### Force Structure Creation
```
POST /api/v1/admin/project-hierarchy/ensure-all-structures
```
Forces creation of all missing folder structures across all projects.

#### Get System Statistics
```
GET /api/v1/admin/project-hierarchy/stats
```
Returns comprehensive statistics about projects, modules, and folder structures.

### User Endpoints

#### Get My Projects
```
GET /api/v1/user/project-hierarchy/my-projects
```
Returns projects where the connected user is the chef (project manager).

#### Get My Specific Project
```
GET /api/v1/user/project-hierarchy/my-projects/{projectId}
```
Returns a specific project if the user is the chef.

#### Get My Statistics
```
GET /api/v1/user/project-hierarchy/my-stats
```
Returns statistics for the current user's projects.

## Response Structure

### Project Hierarchy Response
```json
{
  "projectId": "project-123",
  "name": "Projet Été 2024",
  "description": "Projet de développement estival",
  "startDate": "2024-07-01T00:00:00.000Z",
  "endDate": "2024-10-01T00:00:00.000Z",
  "isActive": true,
  "note": 16.5,
  
  "chefId": "user-456",
  "chefNom": "Dupont",
  "chefPrenom": "Jean",
  "chefEmail": "jean.dupont@company.com",
  
  "fileStructureId": "fs-789",
  "fileStructureName": "Structure_Projet_Ete_2024",
  "hasFileStructure": true,
  "totalFiles": 25,
  "totalSizeBytes": 1048576,
  
  "modules": [
    {
      "id": "module-123",
      "name": "React Development",
      "description": "Module de développement React",
      "startDate": "2024-07-15T00:00:00.000Z",
      "endDate": "2024-08-15T00:00:00.000Z",
      "isActive": true,
      "noteMo": 18.0,
      "codeModule": "REACT-001",
      "type": "Frontend",
      
      "encadrantId": "user-789",
      "encadrantNom": "Martin",
      "encadrantPrenom": "Sophie",
      "encadrantEmail": "sophie.martin@company.com",
      
      "sousModules": [
        {
          "id": "sm-456",
          "name": "Components",
          "description": "Composants React réutilisables",
          "startDate": "2024-07-15T00:00:00.000Z",
          "endDate": "2024-07-30T00:00:00.000Z",
          "active": true,
          "noteSousModule": 17.5,
          "moduleId": "module-123",
          "moduleName": "React Development",
          "folderCreated": true,
          "folderPath": "/Modules/React_Development/Components",
          "folderName": "Components",
          "filesCount": 8,
          "folderSizeBytes": 204800,
          "totalChapitres": 5
        }
      ],
      "totalSousModules": 1,
      "activeSousModules": 1,
      "folderCreated": true,
      "folderPath": "/Modules/React_Development",
      "folderName": "React_Development",
      "filesCount": 15,
      "folderSizeBytes": 512000
    }
  ],
  
  "totalModules": 1,
  "activeModules": 1,
  "totalSubModules": 1,
  
  "foldersCreated": true,
  "rootFolderPath": "/Structure_Projet_Ete_2024",
  "meetingsFolderPath": "/Structure_Projet_Ete_2024/Reunions",
  "modulesFolderPath": "/Structure_Projet_Ete_2024/Modules"
}
```

### Statistics Response
```json
{
  "totalProjects": 15,
  "activeProjects": 8,
  "inactiveProjects": 7,
  "projectsWithFolders": 14,
  "projectsWithoutFolders": 1,
  "totalModules": 45,
  "totalSubModules": 128,
  "totalFiles": 1250,
  "totalSizeBytes": 104857600,
  "averageModulesPerProject": 3.0,
  "averageSubModulesPerProject": 8.5
}
```

## Folder Structure Organization

### Standard Project Structure
```
/Structure_[ProjectName]/
├── Reunions/
│   └── (Meeting documents and minutes)
└── Modules/
    ├── [Module1_Name]/
    │   ├── [SubModule1_Name]/
    │   └── [SubModule2_Name]/
    └── [Module2_Name]/
        └── [SubModule_Name]/
```

### Example Structure
```
/Structure_Projet_Ete_2024/
├── Reunions/
│   ├── 2024-07-06_Lancement/
│   ├── 2024-08-03_Mensuelle/
│   └── 2024-09-07_Mensuelle/
└── Modules/
    ├── React_Development/
    │   ├── Components/
    │   ├── State_Management/
    │   └── Testing/
    ├── Node_Backend/
    │   ├── API_Routes/
    │   └── Database_Models/
    └── Documentation/
        └── User_Guides/
```

## Service Architecture

### FolderStructureService
**Core Functions:**
- `createProjectFolderStructure(Projet)` - Creates root structure
- `createModuleFolder(Modules)` - Creates module folder
- `createSousModuleFolder(SousModules)` - Creates sub-module folder
- `getProjectFileStructure(String)` - Gets existing structure
- `hasProjectFolderStructure(String)` - Checks if structure exists

**Key Features:**
- Idempotent operations (safe to call multiple times)
- Automatic name sanitization for folder names
- Transaction management for consistency
- Error handling and logging

### ProjectHierarchyService
**Core Functions:**
- `getAllProjectsWithHierarchy()` - Gets all projects with complete hierarchy
- `getActiveProjectsWithHierarchy()` - Gets active projects only
- `getCurrentUserProjectsWithHierarchy()` - Gets user's projects
- `ensureAllProjectsFolderStructures()` - Creates all missing structures

**Key Features:**
- Automatic folder structure creation during hierarchy retrieval
- Comprehensive statistics calculation
- User context filtering for security
- Complete project-module-submodule hierarchy

## Integration Points

### Project Creation
When creating a new project, the system should:
1. Save the project entity
2. Call `folderStructureService.createProjectFolderStructure(project)`
3. Return success confirmation

### Module Creation
When creating a new module, the system should:
1. Save the module entity
2. Call `folderStructureService.createModuleFolder(module)`
3. Update parent folder statistics

### Sub-Module Creation
When creating a new sub-module, the system should:
1. Save the sub-module entity
2. Call `folderStructureService.createSousModuleFolder(sousModule)`
3. Update parent folder statistics

## Database Schema Impact

### New Tables Used
- `projet_file_structures` - Main project file structure
- `file_directories` - Directory hierarchy
- `project_files` - Individual files (when implemented)

### Relationships
- ProjetFileStructure ↔ Projet (One-to-One)
- FileDirectory ↔ ProjetFileStructure (Many-to-One)
- FileDirectory ↔ FileDirectory (Self-referencing for subdirectories)
- ProjectFile ↔ FileDirectory (Many-to-One)
- ProjectFile ↔ Modules (Many-to-One, optional)

## Security Considerations

### Access Control
- Admin endpoints require ADMIN role
- User endpoints require USER role
- User endpoints filter by current user context
- No cross-user data access allowed

### Data Protection
- Folder structures are created with appropriate permissions
- File encryption is enabled by default
- Compression is enabled for storage optimization
- Audit trails track all folder operations

## Performance Optimization

### Caching Strategy
- Consider caching project hierarchies for frequently accessed projects
- Cache folder structure information
- Use lazy loading for file content

### Database Optimization
- Indexes on project_id, parent_directory_id
- Efficient queries using JPA relationships
- Batch operations for bulk structure creation

## Error Handling

### Common Scenarios
- Project not found → Return 404
- User not authorized → Return 403
- Folder creation failure → Log error, continue with other operations
- Database constraint violations → Transaction rollback

### Resilience
- Idempotent operations prevent duplicate creation
- Graceful degradation if folder creation fails
- Comprehensive logging for debugging
- Transaction boundaries for data consistency

## Usage Examples

### Frontend Integration
```javascript
// Get all projects with hierarchy
fetch('/api/v1/admin/project-hierarchy/all')
  .then(response => response.json())
  .then(projects => {
    displayProjectTree(projects);
  });

// Get user's projects
fetch('/api/v1/user/project-hierarchy/my-projects')
  .then(response => response.json())
  .then(myProjects => {
    displayMyProjects(myProjects);
  });

// Force structure creation
fetch('/api/v1/admin/project-hierarchy/ensure-all-structures', {
  method: 'POST'
})
  .then(response => response.json())
  .then(result => {
    console.log('Structures created:', result.message);
  });
```

### Mobile App Integration
```javascript
// Get project statistics for dashboard
fetch('/api/v1/user/project-hierarchy/my-stats')
  .then(response => response.json())
  .then(stats => {
    updateDashboard(stats);
  });
```

## Maintenance

### Regular Tasks
- Monitor folder structure consistency
- Clean up orphaned directories
- Update file statistics periodically
- Archive completed project structures

### Monitoring
- Track folder creation success rates
- Monitor storage usage growth
- Alert on failed structure creations
- Performance monitoring for hierarchy queries