# Package `com.twodgame.rules.combat`

Combat côté joueur (le coup d’épée).

| Fichier | Rôle |
| --- | --- |
| `Attack.java` | Zone de coup devant le héros (16×16), dégâts, durée très courte. Le monde l’applique aux `Combatant` touchés. |

Le cooldown (0,4 s) et la création du coup sont gérés dans `Player`.  
Les coups des bêtes sont dans `rules/behavior/` (`FangBite`, `BodyContact`, etc.).
