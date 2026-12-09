# Package `com.twodgame.view.keyboard`

Adaptation clavier LibGDX → actions du jeu.

| Fichier | Rôle |
| --- | --- |
| `KeyBindings.java` | Préréglages + remap |
| `LibGdxInput.java` | Clavier → `PlayerInput` |

## Disposition du projet (AZERTY)

| Touche (inscription) | Direction |
| --- | --- |
| **Z** | Haut |
| **W** | Bas |
| **Q** | Gauche |
| **S** | Droite |
| **Flèches** | Aussi (en plus) |

LibGDX lit la *position* des touches : en interne Z/W/Q/S sont mappés correctement pour un clavier AZERTY.

## Autres actions

| Action | Touche |
| --- | --- |
| Attaquer | Espace |
| Interagir | E |
| Pause | Échap |
| Valider | Entrée |
