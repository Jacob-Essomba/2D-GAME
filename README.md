# 2DGame — Lost in the Wood (T-JAV-501)

Jeu d’action et d’aventure 2D en vue de dessus réalisé en Java dans le cadre du module **T-JAV-501** (Epitech).  
On incarne un voyageur qui part retrouver la petite fille d’une bergère, perdue dans une forêt peuplée de bêtes, avant d’affronter le monstre sur le chemin du retour.

## Technologies et outils utilisés

- **Java** (JDK 25, niveau de langage 17)
- **LibGDX** (`lwjgl3` desktop) — rendu 2D, caméra, entrées clavier et audio
- **Gradle** — compilation, exécution et gestion des dépendances (wrapper inclus)
- **Tiled** — création des cartes 2D (`.tmx`) et des calques de collisions/entités
- **JUnit 5 & JaCoCo** — tests unitaires de la logique métier et rapport de couverture

## Prérequis

- **Git**
- **JDK 25** installé et configuré dans le `PATH` (ou `JAVA_HOME`)

> Aucune installation manuelle de Gradle ou de LibGDX n’est nécessaire : le wrapper Gradle télécharge automatiquement les dépendances lors du premier lancement.

## Cloner le projet

```bash
git clone https://github.com/EpitechMscProPromo2029/T-JAV-501-PAR-5-1-2d_game-8.git
cd T-JAV-501-PAR-5-1-2d_game-8
```

## Lancer le jeu

### Sous Windows (PowerShell)

```powershell
cd Jeu
.\gradlew.bat lwjgl3:run
```

### Sous Linux / macOS

```bash
cd Jeu
./gradlew lwjgl3:run
```

## Lancer les tests unitaires

```powershell
cd Jeu
.\gradlew.bat :core:test
```

## Structure du dépôt

- `Jeu/core/` — logique du jeu, affichage et tests unitaires
- `Jeu/lwjgl3/` — lanceur desktop
- `Jeu/assets/` — cartes Tiled (`map/`), sprites (`characters/`), audio (`audio/`), interface (`ui/`)
