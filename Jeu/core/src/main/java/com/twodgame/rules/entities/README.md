# Package `com.twodgame.rules.entities`

Tout ce qui a une place dans le monde et une identité « être ».

| Fichier | Rôle |
| --- | --- |
| `Entity.java` | Classe mère : position, taille, actif/inactif, collision rectangle. Pas de dessin ici. |
| `Combatant.java` | Fille d’`Entity` avec PV, soin, dégâts, invincibilité 1 s, reprise (`reviveFull`). |
| `Player.java` | Le voyageur : déplacement via `PlayerInput`, épée équipée, coup d’épée (cooldown 0,4 s), 4 PV. |
| `Enemy.java` | Une bête générique : reçoit une stratégie de déplacement + un pattern d’attaque. |
| `EnemyType.java` | Enum `WOLF` / `BOAR` / `WISP` / `MONSTER` |
| `Interactable.java` | Contrat pour parler / interagir (touche E) |
| `Npc.java` | PNJ : parlable, pas blessable |
| `Shepherdess.java` | Bergère : dialogue auto à proximité, encouragement ensuite, soin de fin |
| `LittleGirl.java` | Petite fille : cachée puis suit (états), intouchable |
| `Campfire.java` | Feu de camp de fin (présence ; soin via la bergère) |

**Héritage à retenir :** `Entity` → `Combatant` → `Player` / `Enemy`.  
`Npc` étend `Entity` mais **pas** `Combatant`.
