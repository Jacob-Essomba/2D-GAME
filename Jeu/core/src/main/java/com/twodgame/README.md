# Package `com.twodgame`

Point d’entrée du module `core` (logique + affichage temporaire).

| Fichier | Rôle |
| --- | --- |
| `Main.java` | Lance la boucle de jeu LibGDX : crée le joueur, le monde, les bêtes, les objets au sol, gère le rendu de test (formes colorées) et la reprise après mort. |

Les règles métier vivent dans `rules/`. L’affichage « vrai » (écrans, caméra, carte) s’étoffera dans `view/`.  
`Main` est encore une démo technique : on y branche ce qu’on veut tester avant d’avoir les écrans finaux.
