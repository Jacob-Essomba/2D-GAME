# Package `com.twodgame.lwjgl3`

Lanceur desktop (fenêtre PC). Généré / fourni avec le socle LibGDX (gdx-liftoff).

| Fichier | Rôle |
| --- | --- |
| `Lwjgl3Launcher.java` | `main` : crée la fenêtre LWJGL3 et démarre `com.twodgame.Main`. Titre, taille 960×640, VSync. |
| `StartupHelper.java` | Aide au démarrage (notamment macOS / JVM) ; on n’y touche en général pas. |

Pour lancer : depuis `Jeu/`, `.\gradlew.bat lwjgl3:run`.
