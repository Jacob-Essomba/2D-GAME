# Package `com.twodgame.rules.behavior`

Comportements des bêtes.  
On n’écrit pas une classe vide par animal : on branche des stratégies sur `Enemy`.

## Contrats

| Fichier | Rôle |
| --- | --- |
| `MovementStrategy.java` | Interface : comment une bête se déplace |
| `AttackPattern.java` | Interface : comment une bête blesse le joueur |

## Déplacements

| Fichier | Rôle |
| --- | --- |
| `Chase.java` | Poursuit le joueur s’il est dans le champ de vision (loup) |
| `Charge.java` | Charge en ligne droite ; s’étourdit contre un obstacle (sanglier) |
| `Drift.java` | Errance aléatoire, sans poursuite (feu follet) |

## Coups

| Fichier | Rôle |
| --- | --- |
| `FangBite.java` | Morsure à courte portée + temps d’attente (loup) |
| `BodyContact.java` | Dégâts quand les corps se touchent (feu follet toujours ; sanglier seulement en charge) |
| `ClawSwipe.java` | Griffes |
| `AlternatingStrike.java` | Boss : crocs puis griffes ; plus rapide sous 15 PV |
| `Follow.java` | Suit le joueur (petite fille) |
| `GirlState.java` | Contrat d’état de la fille |
| `HiddenInTree.java` | Fille cachée |
| `FollowingHero.java` | Fille qui suit |

## Fabrique

| Fichier | Rôle |
| --- | --- |
| `EnemyFactory.java` | Loup / sanglier / feu follet / monstre. Plus tard : points Tiled. |

**Phrase POO :** changer le comportement = changer la stratégie branchée, pas inventer une sous-classe vide.
