# Project Files Directory

This directory contains all project-related files organized by project ID.

## Structure

```
project-files/
├── {project-id}/
│   ├── Réunions/
│   └── Modules/
│       ├── {module-name}/
│       │   ├── {submodule-name}/
│       │   └── ...
│       └── ...
└── README.md
```

## API Endpoints

### Project Hierarchy Management

- `POST /api/v1/admin/project-hierarchy/{projectId}/create-folder-structure` - Create folder structure for a specific project
- `POST /api/v1/admin/project-hierarchy/create-all-folder-structures` - Create folder structures for all projects

### File Management

- `POST /api/v1/admin/project-files/{projectId}/upload` - Upload a file to a project
- `GET /api/v1/admin/project-files/{projectId}/files` - List all files for a project
- `GET /api/v1/admin/project-files/files/{fileId}` - Get information about a specific file
- `PUT /api/v1/admin/project-files/files/{fileId}` - Update a file's content or description
- `DELETE /api/v1/admin/project-files/files/{fileId}` - Delete a file

## Security

All files are encrypted and compressed before being stored in the database. The physical files are stored in this directory structure for organizational purposes, but the actual content is stored encrypted in the database.