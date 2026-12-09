# Package `com.twodgame.view.sprites`

Affichage des personnages (sheets 8 directions idle).

| Fichier | Rôle |
| --- | --- |
| `Direction8.java` | Vecteur → index de frame (S…SW) |
| `DirectionalSheet.java` | Une bande PNG + dessin centré |
| `CharacterSprites.java` | Charge `assets/characters/*` |

On charge le `.png` du dossier ; le chemin interne du `.json` DA peut différer.
