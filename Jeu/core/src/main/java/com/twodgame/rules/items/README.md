# Package `com.twodgame.rules.items`

Objets du jeu et leur présence au sol.

| Fichier | Rôle |
| --- | --- |
| `Item.java` | Classe mère : `tryGive(Player)` décide l’effet au contact. Retourne `true` si l’objet au sol doit disparaître. |
| `Sword.java` | Épée : s’équipe directement sur le joueur ; sans elle, attaquer ne fait rien (2 dégâts). |
| `BerryPotion.java` | Potion : +1 PV si le joueur n’est pas déjà plein ; sinon elle reste au sol. |
| `Pickup.java` | Objet **par terre** (position + timer optionnel). Fabriques utiles : `sword(...)`, `potionDroppedByEnemy(...)` (durée 10 s). |

**À retenir :** `Pickup` = encore au sol ; `Item` = règle de l’effet. Au contact, `Pickup` appelle `item.tryGive(player)`.
