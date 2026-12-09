# Package `com.twodgame.view.lighting`

Ambiance visuelle : voile sombre + halos.

| Fichier | Rôle |
| --- | --- |
| `AtmosphereMood.java` | Jour / fin d’après-midi / crépuscule / nuit |
| `LightSpot.java` | Une source de lumière (position, couleur, rayon) |
| `AtmosphereOverlay.java` | Dessine le voile puis les halos additifs |

Les règles annoncent la zone ; l’écran choisit le mood et place les lumières.
