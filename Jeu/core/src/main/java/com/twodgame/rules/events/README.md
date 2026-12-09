# Package `com.twodgame.rules.events`

Bus d’événements (Observer) : le monde publie, la quête et les stats écoutent.

| Fichier | Rôle |
| --- | --- |
| `GameEvent.java` | Mère des événements |
| `GameListener.java` | Contrat `onEvent` |
| `EventBus.java` | `subscribe` / `publish` |
| `ShepherdessTalked.java` | Dialogue de quête terminé |
| `SwordPickedUp.java` | Épée équipée |
| `GirlFound.java` | Petite fille révélée |
| `ReturnPathEntered.java` | Entrée sur le sentier du retour (monstre) |
| `BeastDefeated.java` | Bête vaincue |
| `MonsterDefeated.java` | Boss vaincu |
| `QuestCompleted.java` | Soin / dialogue de fin |

Les bêtes ne connaissent ni la quête ni le HUD : elles meurent, le monde publie.
