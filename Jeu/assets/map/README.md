# Cartes du jeu

Ce dossier contient les cartes du jeu, créées avec [Tiled](https://www.mapeditor.org/) et lues par LibGDX.

## Contenu du dossier

```
map/
├── hameau.tmx                   Acte 1
├── oree.tmx                     Acte 2
├── acte3-crepuscule-foret.tmx   Acte 3
├── retour.tmx                   Actes 4 et 5
├── woods.tsx      woods.png     Jeu de tuiles principal (sol, herbe, falaises, arbres, décor)
├── village.tsx    village.png   Ferme, enclos, feu de camp, foin, tonneau
└── personnages.tsx bergere.png  Image de la bergère (objet du hameau)
```

> **Important** : tous ces fichiers doivent rester **dans le même dossier**. Chaque carte cherche ses jeux de tuiles (`.tsx`) et ses images (`.png`) à côté d'elle.

## Les cartes

| Acte | Moment | Fichier | Taille (tuiles) | Caméra |
|---|---|---|---|---|
| 1 | Jour, le hameau | `hameau.tmx` | 30 × 20 | Fixe |
| 2 | Fin d'après-midi, l'orée | `oree.tmx` | 40 × 20 | Suit le héros |
| 3 | Crépuscule, la forêt profonde | `acte3-crepuscule-foret.tmx` | 40 × 20 | Suit le héros |
| 4 et 5 | Nuit, le monstre puis le soin | `retour.tmx` | 30 × 20 | Fixe |

Toutes les tuiles font **16 × 16 pixels**. Les cartes sont dessinées de jour : l'ambiance (fin d'après-midi, crépuscule, nuit) est ajoutée par le code avec une teinte d'écran.

## Enchaînement des cartes

```
hameau ──sortie_foret──▶ oree ──sortie_foret_profonde──▶ foret ──sortie_retour──▶ retour
```

1. **Hameau** : le héros part par la droite (`sortie_foret`).
2. **Orée** : il arrive à gauche, ramasse l'épée, affronte les premières bêtes et sort par la droite.
3. **Forêt** : il traverse la forêt jusqu'à la clairière, retrouve la petite fille, puis revient vers la gauche (`sortie_retour`, active seulement une fois la petite fille retrouvée).
4. **Retour (acte 4)** : il arrive par la droite avec la petite fille. Le monstre l'attend au centre.
5. **Retour (acte 5)** : le monstre est vaincu et le héros s'effondre. La petite fille part seule vers la gauche (`sortie_hameau`). Après un fondu, la bergère arrive par la gauche (`spawn_bergere`), rejoint le héros et le soigne avec une potion. Fin.

## Les calques

Toutes les cartes ont les mêmes calques, avec les mêmes noms, dans cet ordre (du fond vers le dessus) :

| Calque | Type | Rôle |
|---|---|---|
| `terre` | Tuiles | Sol de terre sous toute la carte |
| `herbe` | Tuiles | Herbe claire ; les trous laissent voir la terre (chemins) |
| `herbe_foncee` | Tuiles | Taches d'herbe foncée, sous-bois |
| `falaise` | Tuiles | Falaises et escaliers (vide sur certaines cartes) |
| `decor` | Tuiles | Arbres, rochers, fleurs, ferme, enclos, feu de camp |
| `collisions` | Objets (masqué) | Rectangles `bloc` que le héros et les ennemis ne peuvent pas traverser |
| `entites` | Objets | Points qui indiquent au code où placer les personnages et les objets |

Les calques de tuiles sont enregistrés au format **CSV** (ne pas utiliser la compression Zstandard, que LibGDX ne lit pas).

## Les points d'entités (calque `entites`)

Les personnages et objets qui bougent ou s'animent ne sont **pas dessinés dans les cartes** : le code les crée à l'emplacement de ces points.

| Nom | Carte(s) | Ce que le code en fait |
|---|---|---|
| `spawn_player` | toutes | Position de départ du héros |
| `sortie_foret` | hameau | Touché par le héros : charge `oree.tmx` |
| `feu_de_camp` | hameau | Position du feu (lumière, halo) |
| `bergere` | hameau | Objet avec image : la bergère, immobile |
| `epee` | oree | Épée à ramasser |
| `spawn_ennemi` | oree, foret | Apparition d'une bête |
| `sortie_foret_profonde` | oree | Touché par le héros : charge la forêt |
| `potion` | foret | Potion à ramasser (au fond de l'impasse) |
| `petite_fille` | foret | Position de la petite fille perdue |
| `sortie_retour` | foret | Touché après avoir trouvé la petite fille : charge `retour.tmx` |
| `spawn_enfant` | retour | Position de la petite fille, derrière le héros |
| `spawn_boss` | retour | Apparition du monstre |
| `sortie_hameau` | retour | Point vers lequel la petite fille s'enfuit après le combat |
| `spawn_bergere` | retour | Arrivée de la bergère pour soigner le héros |

## Charger une carte dans LibGDX

```java
TiledMap map = new TmxMapLoader().load("map/hameau.tmx");
OrthogonalTiledMapRenderer renderer = new OrthogonalTiledMapRenderer(map);

// Lire les points d'entités
for (MapObject obj : map.getLayers().get("entites").getObjects()) {
    String name = obj.getName();
    float x = obj.getProperties().get("x", Float.class);
    float y = obj.getProperties().get("y", Float.class);
}
```

Attention : dans Tiled, l'axe Y descend ; dans LibGDX, il monte. `TmxMapLoader` convertit les coordonnées des objets automatiquement.

## Règles pour modifier les cartes

- Garder des tuiles de **16 × 16**, pour la carte comme pour les jeux de tuiles.
- Garder **les mêmes noms** de calques et de points sur toutes les cartes : le code les cherche par leur nom.
- Ajouter un rectangle dans `collisions` pour chaque nouvel obstacle (tronc, rocher, bâtiment).
- Aligner les sorties et les entrées : une sortie à droite d'une carte correspond à une entrée à gauche de la suivante, à la même hauteur.

## Crédits

Tuiles : pack **Pixel 16 Woods** de zedpixel (gratuit, utilisation commerciale et non commerciale autorisée, revente interdite).
Ferme, enclos, feu de camp et bergère : créés pour le projet dans le même style.
