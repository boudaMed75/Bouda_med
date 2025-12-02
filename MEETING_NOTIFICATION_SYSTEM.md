# Meeting Notification System for Encadrants

## Overview
This system provides automated meeting notifications for encadrants when they have meetings scheduled on Saturdays. Notifications are active from Monday to Saturday only.

## Features

### 1. Weekend Meeting Detection
- Automatically detects meetings scheduled for Saturday
- Filters meetings by encadrant's assigned modules/projects
- Excludes cancelled meetings from notifications

### 2. Notification Timing
- **Active Period**: Monday to Saturday
- **Inactive Period**: Sunday (no notifications sent)
- **Daily Schedule**: Automatic notifications sent at 8:00 AM

### 3. API Endpoints

#### Get Notification Summary
```
GET /api/v1/user/notifications/summary
```
Returns complete notification information including weekend meetings count and status.

#### Get Weekend Meetings
```
GET /api/v1/user/notifications/weekend-meetings
```
Returns list of all meetings scheduled for this Saturday.

#### Check Weekend Meetings Status
```
GET /api/v1/user/notifications/has-weekend-meetings
```
Returns boolean status and count of weekend meetings.

#### Mark Notification as Read
```
POST /api/v1/user/notifications/mark-read/{meetingId}
```
Marks a specific meeting notification as read.

#### Get Notification Period Status
```
GET /api/v1/user/notifications/notification-period
```
Returns whether notifications are currently active (Monday-Saturday).

#### Get Notification Statistics
```
GET /api/v1/user/notifications/stats
```
Returns statistics about current notifications.

### 4. Response Examples

#### Weekend Meetings Response
```json
[
  {
    "meetingId": "123e4567-e89b-12d3-a456-426614174000",
    "titre": "Réunion Mensuelle React",
    "date": "2024-08-31T00:00:00.000Z",
    "heure": "10:00:00",
    "lieu": "Salle de conférence A",
    "type": "MENSUELLE",
    "statut": "PLANIFIEE",
    "projectName": "Projet Été 2024",
    "projectId": "proj-123",
    "isThisWeekend": true,
    "daysUntilMeeting": 3,
    "notificationMessage": "Réunion dans 3 jours: Réunion Mensuelle React - Projet: Projet Été 2024 à 10:00:00"
  }
]
```

#### Notification Summary Response
```json
{
  "userId": "user-123",
  "hasWeekendMeetings": true,
  "weekendMeetingsCount": 2,
  "isNotificationPeriod": true,
  "daysUntilWeekend": 3,
  "lastChecked": "2024-08-26T12:00:00.000Z",
  "weekendMeetings": [...],
  "totalNotifications": 2,
  "unreadNotifications": 1,
  "urgentNotifications": 0
}
```

## How It Works

### 1. Automatic Detection
- System checks for Saturday meetings based on current week
- Uses encadrant's assigned modules to find relevant projects
- Filters meetings by date and excludes cancelled ones

### 2. Notification Logic
- Calculates days until Saturday meeting
- Generates contextual messages (today, tomorrow, X days)
- Tracks read/unread status

### 3. Access Control
- All endpoints require USER role authentication
- Encadrants only see notifications for their own modules/projects
- Uses SecurityUtils for user context validation

## Usage Instructions

### For Frontend Integration
1. Call `/summary` endpoint to get complete notification status
2. Display notification badge if `hasWeekendMeetings` is true
3. Show detailed list using `/weekend-meetings` endpoint
4. Mark notifications as read when user views them

### For Mobile Apps
1. Use `/has-weekend-meetings` for quick status check
2. Implement local notifications based on `daysUntilMeeting`
3. Sync with server using `/stats` endpoint

## Database Requirements

### Additional RenionDao Methods
- `findByProjetRenionAndDateOnly`: Find meetings by project and date
- `findAllByDateAndNotCancelled`: Find all non-cancelled meetings on date
- `findByProjectIdsAndDateAndNotCancelled`: Bulk project meeting search

## Configuration

### Scheduling
- Automatic notifications run via `@Scheduled` annotation
- Cron expression: `"0 0 8 * * MON-SAT"` (8 AM, Monday-Saturday)
- Requires `@EnableScheduling` on main application class

### Security
- All endpoints protected with `@PreAuthorize("hasRole('USER')")`
- User context managed through SecurityUtils
- No cross-user data access allowed

## Customization Options

### Notification Messages
Modify `generateNotificationMessage()` method to change message format.

### Notification Timing
Adjust cron expression in `sendDailyMeetingNotifications()` method.

### Meeting Types
Filter by specific meeting types in DAO queries if needed.

## Testing

### Test Endpoint
```
GET /api/v1/user/notifications/test
```
Returns complete system status for development/debugging.

### Manual Testing
1. Create meetings for Saturday dates
2. Assign modules to encadrants
3. Call notification endpoints to verify functionality
4. Test with different days of week for period validation