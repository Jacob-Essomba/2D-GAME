# Package `com.twodgame.rules`

Règles du jeu en Java pur (sans dépendance LibGDX autant que possible).  
C’est ici qu’on décide ce qui est vrai dans le monde : vie, coups, bêtes, objets.

## Sous-dossiers

| Dossier | Contenu |
| --- | --- |
| `entities/` | Entités du monde (joueur, bêtes, PNJ, héritage) |
| `behavior/` | Comportements des bêtes (déplacement + coups) et fabrique |
| `items/` | Épée, potion, objets au sol |
| `combat/` | Zone de coup du joueur |
| `world/` | Ce que les règles peuvent demander au monde (joueur, murs) |
| `input/` | Actions du joueur, sans connaître le clavier |
| `quest/` | Quête (State), dialogues, stats de fin |
| `events/` | Bus d’événements (Observer) |

**Règle d’équipe :** l’écran montre, `rules` décide. On évite d’importer LibGDX dans ces packages.
