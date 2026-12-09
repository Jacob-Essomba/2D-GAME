# Package `com.twodgame.rules.quest`

Histoire : quête en étapes (State), dialogues, stats de fin.

| Fichier | Rôle |
| --- | --- |
| `Quest.java` | Tient l’étape courante ; écoute le bus d’événements |
| `QuestStage.java` | Contrat d’une étape (`objective`, `onEvent`, `allowsHeal`) |
| `TalkToShepherdess.java` | Étape 1 : parler à la bergère |
| `TakeTheSword.java` | Étape 2 : prendre l’épée |
| `FindTheGirl.java` | Étape 3 : retrouver la fille |
| `EscortTheGirl.java` | Étape 4 : la ramener |
| `DefeatTheMonster.java` | Étape 5 : vaincre le monstre |
| `ReturnToHamlet.java` | Étape 6 : feu de camp / soin |
| `QuestFinished.java` | Quête terminée |
| `Dialogue.java` | Répliques ; E avance d’une ligne |
| `RunStats.java` | Temps + bêtes vaincues (écoute le bus) |

**Phrase POO :** la quête écoute des événements. La fille ne connaît pas la classe `Quest`.
