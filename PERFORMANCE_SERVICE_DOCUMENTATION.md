# Performance Analysis Service Documentation

## Overview
The [`PerformanceAnalysisService`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\encadrantsServices\perfermanceService\PerformanceAnalysisService.java) provides comprehensive performance analytics for users, projects, and modules within the Bouda_med system. It offers detailed insights into task completion rates, trends, and productivity metrics.

## Features

### 1. User Performance Analysis
- **Method**: `analysePerformanceUtilisateur(String userId, LocalDateTime startDate, LocalDateTime endDate)`
- **Description**: Analyzes a user's performance over a specified time period
- **Returns**: [`UserPerformanceStats`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\DTO\perfermance\UserPerformanceStats.java) containing:
  - Total completed tasks
  - Daily average
  - Tasks grouped by day, chapter, and sub-module
  - Period start and end dates

### 2. Project Performance Analysis  
- **Method**: `analysePerformanceProjet(String projetId)`
- **Description**: Analyzes overall project performance metrics
- **Returns**: [`ProjectPerformanceStats`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\DTO\perfermance\ProjectPerformanceStats.java) containing:
  - Total and completed tasks
  - Completion rate percentage
  - Progress by module and sub-module
  - Recent completed tasks

### 3. Module Performance Analysis
- **Method**: `analysePerformanceModule(String moduleId)`
- **Description**: Analyzes performance for a specific module
- **Returns**: [`ModulePerformanceStats`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\DTO\perfermance\ModulePerformanceStats.java) containing:
  - Total and completed tasks
  - Completion rate
  - Progress by sub-modules

### 4. Weekly Statistics
- **Method**: `getWeeklyStats(String userId)`
- **Description**: Provides current week performance statistics
- **Returns**: [`WeeklyStats`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\DTO\perfermance\WeeklyStats.java) containing:
  - Tasks completed this week
  - Daily breakdown
  - Goal achievement status
  - Comparison with previous week

### 5. Performance Trends Analysis
- **Method**: `analyseTendances(String userId, int numberOfWeeks)`
- **Description**: Analyzes performance trends over multiple weeks
- **Returns**: [`PerformanceTrends`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\DTO\perfermance\PerformanceTrends.java) containing trend analysis

### 6. Complete Dashboard
- **Method**: `getDashboardComplet(String userId)`
- **Description**: Provides a comprehensive performance dashboard
- **Returns**: Map containing:
  - Weekly statistics
  - Trends analysis
  - Monthly performance
  - Goals and achievements
  - Productivity by day of week
  - Performance by time of day

## REST API Endpoints

The [`PerformanceController`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\controller\User\PerformanceController.java) exposes the following endpoints:

### User Performance
```http
GET /api/performance/user/{userId}?startDate={startDate}&endDate={endDate}
```

### Project Performance
```http
GET /api/performance/project/{projectId}
```

### Module Performance
```http
GET /api/performance/module/{moduleId}
```

### Weekly Statistics
```http
GET /api/performance/user/{userId}/weekly
```

### Performance Trends
```http
GET /api/performance/user/{userId}/trends?numberOfWeeks={numberOfWeeks}
```

### Complete Dashboard
```http
GET /api/performance/user/{userId}/dashboard
```

## Configuration

### Default Goals
- **Weekly Goal**: 5 tasks per week (`OBJECTIF_HEBDOMADAIRE_DEFAULT`)
- **Monthly Goal**: 20 tasks per month (`OBJECTIF_MENSUEL_DEFAULT`)

These can be modified in the service class if needed.

## Database Dependencies

The service relies on the following repositories:
- [`TachesDao`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\dao\TachesDao.java) - For task data
- [`ChapitreDao`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\dao\ChapitreDao.java) - For chapter information
- [`SousModuleDao`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\dao\SousModuleDao.java) - For sub-module data  
- [`ModulesDao`](file://d:\boudaMedCmp\Bouda_med\src\main\java\bouda\med\company\dao\ModulesDao.java) - For module information

## Usage Examples

### Get User Performance for Last Month
```java
LocalDateTime startDate = LocalDateTime.now().minusMonths(1);
LocalDateTime endDate = LocalDateTime.now();
UserPerformanceStats stats = performanceAnalysisService.analysePerformanceUtilisateur("userId", startDate, endDate);
```

### Get Weekly Statistics
```java
WeeklyStats weeklyStats = performanceAnalysisService.getWeeklyStats("userId");
boolean goalAchieved = weeklyStats.isObjectifAtteint();
```

### Get Complete Dashboard
```java
Map<String, Object> dashboard = performanceAnalysisService.getDashboardComplet("userId");
WeeklyStats weeklyStats = (WeeklyStats) dashboard.get("weeklyStats");
```

## Key Metrics Provided

1. **Completion Rates**: Percentage of completed vs total tasks
2. **Daily Averages**: Average tasks completed per day
3. **Trend Analysis**: Performance improvement or decline over time
4. **Goal Achievement**: Progress against weekly/monthly targets
5. **Time-based Analysis**: Productivity by day of week and time of day
6. **Comparative Analysis**: Current vs previous period performance

## Error Handling

The service includes comprehensive error handling:
- All public methods are wrapped in try-catch blocks
- Errors are logged with detailed context
- Empty/default objects are returned on failure to ensure API stability
- Database errors are handled gracefully without exposing internal details

## Notes

- The service uses working days (Monday-Friday) for daily average calculations
- Time periods are inclusive of start and end dates
- All date/time operations use the system's default timezone
- Performance calculations exclude weekends from productivity metrics