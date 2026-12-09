# Package `com.twodgame.view`

Côté affichage et périphériques LibGDX.  
On traduit le monde des règles vers l’écran (et le clavier vers des actions).

## Sous-dossiers

| Dossier | Contenu |
| --- | --- |
| `keyboard/` | Touches LibGDX → `PlayerInput` + préréglages / remap |
| `map/` | Affichage Tiled + collisions / points / caméra |
| `audio/` | Musiques et bruitages |
| `lighting/` | Voile sombre + halos par zone |
| `sprites/` | Sheets personnages 8 directions |

Écran titre + pause sont dans `Main` pour l’instant. À venir : HUD propre, etc.

**Règle d’équipe :** `view` ne décide pas des dégâts ni de la quête. Il montre et il traduit.
