# Package `com.twodgame.rules.input`

Ce que le joueur **veut faire**, sans connaître LibGDX ni une touche précise.

| Fichier | Rôle |
| --- | --- |
| `PlayerInput.java` | Contrat : move / attack / interact / pause / confirm |
| `GameAction.java` | Liste des actions nommées |
| `ControlPreset.java` | Préréglages flèches / Z W Q S (AZERTY) |

Les codes touches (quelle touche = quelle action) sont dans  
`view/keyboard/` — voir surtout `view/keyboard/README.md` pour le détail « touche → usage ».
