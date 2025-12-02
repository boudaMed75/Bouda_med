# Documentation - Système d'Emploi du Temps

## Vue d'ensemble 📋

Le système d'emploi du temps permet à chaque projet d'avoir un planning complet avec des séances programmées de 7h00 à 23h00. Chaque séance peut être assignée à un module spécifique.

## Architecture 🏗️

### Entités Principales

#### 1. EmploiDuTemps
- **Relation**: One-to-One avec Projet
- **Fonction**: Représente le planning global d'un projet
- **Champs principaux**:
  - `nom`: Nom de l'emploi du temps
  - `description`: Description optionnelle
  - `dateDebut/dateFin`: Période de validité
  - `estActif`: Status actif/inactif
  - `projet`: Référence vers le projet parent

#### 2. Seance
- **Relation**: Many-to-One avec EmploiDuTemps
- **Relation**: Many-to-One avec Modules (optionnel)
- **Fonction**: Représente un créneau horaire spécifique
- **Champs principaux**:
  - `heureDebut/heureFin`: Créneau horaire (ex: 07:00-08:00)
  - `jourSemaine`: Jour de la semaine (LUNDI, MARDI, etc.)
  - `statusSeance`: Status (PLANIFIEE, EN_COURS, TERMINEE, etc.)
  - `module`: Module assigné à cette séance
  - `salle`: Salle où se déroule la séance

### Génération Automatique des Séances

Quand un emploi du temps est créé, le système génère automatiquement:
- **112 séances** au total (16 heures × 7 jours)
- **Créneaux horaires**: De 7h00 à 23h00 (créneaux d'1 heure)
- **Tous les jours**: Lundi à Dimanche
- **Status initial**: PLANIFIEE

```
Exemple de génération:
Lundi:    07:00-08:00, 08:00-09:00, ..., 22:00-23:00
Mardi:    07:00-08:00, 08:00-09:00, ..., 22:00-23:00
...
Dimanche: 07:00-08:00, 08:00-09:00, ..., 22:00-23:00
```

## Fonctionnalités 🚀

### 1. Gestion des Emplois du Temps

```java
// Créer un emploi du temps
POST /api/admin/emploi-du-temps
{
  "nom": "Planning Projet Formation Java",
  "description": "Emploi du temps pour la formation Java Spring Boot",
  "dateDebut": "2024-09-01",
  "dateFin": "2024-12-31",
  "projetId": "projet-123"
}
```

### 2. Gestion des Séances

```java
// Récupérer toutes les séances
GET /api/admin/emploi-du-temps/{emploiDuTempsId}/seances

// Récupérer les séances du lundi
GET /api/admin/emploi-du-temps/{emploiDuTempsId}/seances/jour/LUNDI

// Assigner un module à une séance
PUT /api/admin/emploi-du-temps/seance/{seanceId}/module?moduleId=module-456

// Changer le status d'une séance
PUT /api/admin/emploi-du-temps/seance/{seanceId}/status?status=EN_COURS
```

### 3. Requêtes Utiles

```java
// Séances sans module assigné
GET /api/admin/emploi-du-temps/{emploiDuTempsId}/seances/sans-module

// Séances en cours
seanceRepository.findSeancesEnCours()

// Séances d'un module spécifique
seanceRepository.findByModuleIdOrderByJourSemaineAscHeureDebutAsc(moduleId)
```

## Services Principaux 🔧

### EmploiDuTempsService

#### Méthodes Principales:
- `creerEmploiDuTemps()`: Crée un emploi du temps et génère les séances
- `genererSeancesStandard()`: Génère les 112 séances (7h-23h, 7 jours)
- `assignerModuleASeance()`: Assigne un module à une séance
- `getSeancesParJour()`: Récupère les séances d'un jour
- `mettreAJourStatusSeance()`: Met à jour le status d'une séance

#### Exemple d'utilisation:
```java
@Autowired
private EmploiDuTempsService emploiDuTempsService;

// Créer un emploi du temps complet
EmploiDuTemps emploi = emploiDuTempsService.creerEmploiDuTemps(
    "projet-123",
    "Planning Formation",
    "Emploi du temps pour formation Spring Boot",
    dateDebut,
    dateFin
);

// Le service génère automatiquement 112 séances de 7h00 à 23h00
```

## États des Séances 📊

### StatusSeance Enum:
- **PLANIFIEE**: Séance programmée (état initial)
- **EN_COURS**: Séance actuellement en cours
- **TERMINEE**: Séance terminée
- **ANNULEE**: Séance annulée
- **REPORTEE**: Séance reportée

### Transitions d'État:
```
PLANIFIEE → EN_COURS → TERMINEE
PLANIFIEE → ANNULEE
PLANIFIEE → REPORTEE
```

## Base de Données 💾

### Tables Créées:

#### emploi_du_temps
```sql
CREATE TABLE emploi_du_temps (
    id VARCHAR(255) PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    est_actif BOOLEAN NOT NULL DEFAULT TRUE,
    projet_id VARCHAR(255),
    -- Champs d'audit hérités d'AuditableEntity
    created_by VARCHAR(255),
    created_date TIMESTAMP,
    modified_by VARCHAR(255),
    modified_date TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);
```

#### seance
```sql
CREATE TABLE seance (
    id VARCHAR(255) PRIMARY KEY,
    heure_debut TIME NOT NULL,
    heure_fin TIME NOT NULL,
    jour_semaine VARCHAR(20) NOT NULL,
    date_seance DATE,
    status_seance VARCHAR(20) NOT NULL DEFAULT 'PLANIFIEE',
    salle VARCHAR(100),
    notes VARCHAR(1000),
    duree_minutes INTEGER,
    emploi_du_temps_id VARCHAR(255),
    module_id VARCHAR(255),
    -- Champs d'audit hérités d'AuditableEntity
    created_by VARCHAR(255),
    created_date TIMESTAMP,
    modified_by VARCHAR(255),
    modified_date TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);
```

### Relations:
- `projet.emploi_du_temps` → One-to-One
- `emploi_du_temps.seances` → One-to-Many
- `seance.module` → Many-to-One

## Exemples d'Utilisation 📖

### Cas d'Usage 1: Créer un Planning Complet
```java
// 1. Créer l'emploi du temps
EmploiDuTempsRequestDto request = EmploiDuTempsRequestDto.builder()
    .nom("Formation Spring Boot 2024")
    .description("Planning complet pour la formation")
    .dateDebut(Date.from(Instant.parse("2024-09-01T00:00:00Z")))
    .dateFin(Date.from(Instant.parse("2024-12-31T23:59:59Z")))
    .projetId("projet-formation-2024")
    .build();

// 2. Le système génère automatiquement 112 séances
EmploiDuTemps emploi = emploiDuTempsService.creerEmploiDuTemps(
    request.getProjetId(),
    request.getNom(),
    request.getDescription(),
    request.getDateDebut(),
    request.getDateFin()
);
```

### Cas d'Usage 2: Assigner des Modules aux Créneaux
```java
// Récupérer les séances du lundi matin
List<Seance> seancesLundiMatin = emploiDuTempsService.getSeancesParJour(
    emploiId, 
    JourSemaine.LUNDI
).stream()
 .filter(s -> s.getHeureDebut().isBefore(LocalTime.of(12, 0)))
 .collect(toList());

// Assigner le module "Introduction Java" aux créneaux 9h-11h
for (Seance seance : seancesLundiMatin) {
    if (seance.getHeureDebut().equals(LocalTime.of(9, 0)) || 
        seance.getHeureDebut().equals(LocalTime.of(10, 0))) {
        emploiDuTempsService.assignerModuleASeance(seance.getId(), "module-intro-java");
    }
}
```

### Cas d'Usage 3: Suivi des Séances en Temps Réel
```java
// Démarrer une séance
emploiDuTempsService.mettreAJourStatusSeance(seanceId, StatusSeance.EN_COURS);

// Terminer une séance
emploiDuTempsService.mettreAJourStatusSeance(seanceId, StatusSeance.TERMINEE);

// Annuler une séance
Seance seance = seanceRepository.findById(seanceId).get();
seance.annuler("Formateur indisponible");
seanceRepository.save(seance);
```

## API Endpoints 🌐

### Endpoints Administrateur

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/admin/emploi-du-temps` | Créer un emploi du temps |
| GET | `/api/admin/emploi-du-temps/projet/{projetId}` | Récupérer l'emploi du temps d'un projet |
| GET | `/api/admin/emploi-du-temps/{id}/seances` | Récupérer toutes les séances |
| GET | `/api/admin/emploi-du-temps/{id}/seances/jour/{jour}` | Séances d'un jour |
| PUT | `/api/admin/emploi-du-temps/seance/{id}/module` | Assigner un module |
| PUT | `/api/admin/emploi-du-temps/seance/{id}/status` | Changer le status |
| GET | `/api/admin/emploi-du-temps/{id}/seances/sans-module` | Séances libres |
| DELETE | `/api/admin/emploi-du-temps/{id}` | Supprimer un emploi du temps |

## Audit et Traçabilité 📊

Toutes les entités (`EmploiDuTemps` et `Seance`) héritent d'`AuditableEntity`, fournissant:
- **Traçabilité complète**: Qui a créé/modifié quand
- **Versioning**: Contrôle des modifications concurrentes
- **Soft Delete**: Suppression logique avec audit
- **Contexte de modification**: IP, User-Agent, session

## Avantages du Système ✅

1. **Automatisation**: Génération automatique de 112 créneaux horaires
2. **Flexibilité**: Assignation libre des modules aux créneaux
3. **Suivi en temps réel**: Status des séances (planifiée, en cours, terminée)
4. **Audit complet**: Traçabilité de toutes les modifications
5. **API REST complète**: Interface d'administration intuitive
6. **Extensibilité**: Facile d'ajouter de nouvelles fonctionnalités

## Statistiques Disponibles 📈

```java
// Statistiques d'un emploi du temps
EmploiDuTempsResponseDto response = {
    "nombreSeances": 112,
    "seancesPlannifiees": 80,
    "seancesTerminees": 25,
    "seancesAnnulees": 3,
    "seancesSansModule": 4
}
```

Cette implementation offre une gestion complète des emplois du temps avec une architecture extensible et une API intuitive! 🎯