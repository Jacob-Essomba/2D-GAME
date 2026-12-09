# Package `com.twodgame.rules.world`

Ce que les stratégies ont le droit de savoir sur le monde, sans connaître Tiled ni LibGDX.

| Fichier | Rôle |
| --- | --- |
| `WorldQuery.java` | Interface : accès au joueur + test « cette zone est-elle bloquée ? ». |
| `BoundsWorld.java` | Ancienne version : bords de fenêtre seulement (tests sans carte). |
| `TiledCollisionMap.java` | Collisions remplies depuis le calque Tiled `collisions` (+ bords de carte). |

On garde cette interface petite exprès : une stratégie peut suivre le joueur et éviter les murs, elle ne doit pas connaître la quête ni le HUD.
