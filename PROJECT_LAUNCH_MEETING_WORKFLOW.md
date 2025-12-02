# 📑 Workflow de Réunion LANCEMENT_PROJET

## Vue d'ensemble

Ce document décrit les cas d'usage pour une réunion de type **LANCEMENT_PROJET** avec un workflow séquentiel où chaque étape doit être complétée avant de passer à la suivante.

## Endpoints Disponibles

### 1. Obtenir le Workflow Complet
```http
GET /api/v1/user/meeting-platform/project-launch/{meetingId}/workflow
```

**Description:** Retourne la structure complète du workflow avec toutes les étapes et leurs prérequis.

**Réponse:**
```json
{
  "meetingId": "meeting-123",
  "meetingType": "LANCEMENT_PROJET",
  "description": "Déroulement d'une réunion de lancement de projet",
  "steps": [
    {
      "stepNumber": 1,
      "stepName": "creation_projet",
      "title": "Création du projet",
      "description": "Définir la vision et les objectifs globaux...",
      "status": "pending",
      "canProceed": true,
      "requiredFields": ["vision", "objectifs_globaux", "date_debut", "date_fin"]
    }
    // ... autres étapes
  ],
  "currentStep": 1,
  "totalSteps": 7,
  "completionPercentage": 0
}
```

### 2. Compléter une Étape
```http
POST /api/v1/user/meeting-platform/project-launch/{meetingId}/complete-step
Content-Type: application/json

{
  "stepName": "creation_projet",
  "stepNumber": 1,
  "data": {
    "vision": "...",
    "objectifs_globaux": "...",
    "date_debut": "2025-01-01",
    "date_fin": "2025-12-31"
  }
}
```

### 3. Obtenir le Statut Actuel
```http
GET /api/v1/user/meeting-platform/project-launch/{meetingId}/status
```

## Workflow des 7 Étapes

### 🟢 Étape 1: Création du projet
- **Status initial:** `pending` (accessible)
- **Description:** Définir la vision et les objectifs globaux. Ajouter la date de début et la date de fin du projet.
- **Champs requis:** `vision`, `objectifs_globaux`, `date_debut`, `date_fin`
- **Condition:** Aucune (première étape)

### 🔒 Étape 2: Ajout des modules et sous-modules
- **Status initial:** `locked`
- **Description:** Définir les objectifs et la vision pour chaque module et sous-module.
- **Champs requis:** `modules`, `sous_modules`, `objectifs_modules`
- **Condition:** Étape 1 complétée

### 🔒 Étape 3: Affectation des encadrants
- **Status initial:** `locked`
- **Description:** Associer chaque encadrant à un module spécifique.
- **Champs requis:** `encadrants_affectes`
- **Condition:** Étape 2 complétée

### 🔒 Étape 4: Génération des réunions mensuelles
- **Status initial:** `locked`
- **Description:** Planifier automatiquement les réunions mensuelles du projet.
- **Champs requis:** `calendrier_reunions`
- **Condition:** Étape 3 complétée

### 🔒 Étape 5: Désignation du chef de projet
- **Status initial:** `locked`
- **Description:** Nommer officiellement le chef de projet.
- **Champs requis:** `chef_projet`
- **Condition:** Étape 4 complétée

### 🔒 Étape 6: Temps de proposition
- **Status initial:** `locked`
- **Description:** Accorder un délai aux encadrants pour proposer de nouveaux modules ou sous-modules.
- **Champs requis:** `delai_propositions`, `nouvelles_propositions`
- **Condition:** Étape 5 complétée

### 🔒 Étape 7: Génération du procès-verbal (PV)
- **Status initial:** `locked`
- **Description:** Établir et valider le PV du lancement de projet.
- **Champs requis:** `pv_redige`, `pv_valide`
- **Condition:** Étape 6 complétée

## Règles du Workflow

### ✅ Validation Séquentielle
- **Principe:** Chaque étape doit être complétée avant de passer à la suivante
- **Statuts:** `pending` (en cours), `locked` (verrouillée), `completed` (terminée)
- **Progression:** Linéaire, pas de retour en arrière possible

### 📊 Suivi de Progression
- **Pourcentage:** Calculé automatiquement (stepNumber / totalSteps * 100)
- **Étape courante:** Toujours la prochaine étape disponible
- **Historique:** Toutes les étapes complétées sont tracées

## Exemples d'Utilisation

### 1. Démarrer le Workflow
```bash
# Obtenir la structure complète
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/api/v1/user/meeting-platform/project-launch/meeting-123/workflow
```

### 2. Compléter la Première Étape
```bash
curl -X POST \
     -H "Authorization: Bearer <token>" \
     -H "Content-Type: application/json" \
     -d '{
       "stepName": "creation_projet",
       "stepNumber": 1,
       "data": {
         "vision": "Développer une plateforme innovante",
         "objectifs_globaux": "Améliorer l'\''efficacité de 30%",
         "date_debut": "2025-01-15",
         "date_fin": "2025-12-15"
       }
     }' \
     http://localhost:8080/api/v1/user/meeting-platform/project-launch/meeting-123/complete-step
```

### 3. Vérifier le Statut
```bash
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/api/v1/user/meeting-platform/project-launch/meeting-123/status
```

## Réponses Type

### ✅ Succès de Completion d'Étape
```json
{
  "success": true,
  "message": "Etape 'creation_projet' complétée avec succès",
  "stepCompleted": "creation_projet",
  "stepNumber": 1,
  "nextStep": 2,
  "canProceedToNext": true,
  "completionPercentage": 14,
  "timestamp": "2025-08-27T19:30:45.123"
}
```

### ❌ Erreur d'Accès
```json
{
  "error": "Accès non autorisé à cette réunion"
}
```

### ❌ Erreur de Validation
```json
{
  "error": "stepName et stepNumber sont requis"
}
```

## Intégration avec le Système

Ces endpoints s'intègrent parfaitement avec le système de contrôle d'accès des réunions existant :

- ✅ **Accessible pendant les restrictions** (routes meeting-platform autorisées)
- ✅ **Sécurisé par JWT** (authentification requise)  
- ✅ **Vérification d'accès** (utilisateur doit avoir accès à la réunion)
- ✅ **Logging complet** (toutes les actions sont loggées)

## Notes d'Implémentation

- Les données sont actuellement simulées (retour statique)
- Pour une implémentation complète, connecter avec la base de données
- Ajouter la persistance des états d'étapes
- Implémenter la validation des champs requis
- Ajouter les notifications automatiques entre étapes