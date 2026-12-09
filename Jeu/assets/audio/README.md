**Projet :** *Lost In The Wood*
**Moteur :** Java + LibGDX  

## Arborescence

```text
Jeu/
├── assets/
│   └── audio/
│       ├── ambient/
│       ├── music/
│       ├── sound effects/
│       └── ui interface/
        └── README.md
│
└── docs/
    ├── LOST_IN_THE_WOOD_credits_audio_verifies-2.xlsx


# Audio — Crédits et licences Audio

**Projet :** LOST IN THE WOOD  
**Fichier :** `LOST_IN_THE_WOOD_credits_audio_verifies-2.xlsx`  
**Moteur :** Java + LibGDX

---

## 1. Objet

Ce classeur recense les **39 fichiers audio** du jeu *LOST IN THE WOOD* : auteurs, sources et licences.  
Il sert à respecter les obligations d'attribution et à justifier l'origine des ressources avant le rendu ou la publication.

---

## 2. Structure du fichier

### Feuille `Synthèse & Guide`
- Récapitulatif automatique des statuts par catégorie.
- Légende des statuts.
- Modèles de licences recommandés.
- TODO avant le rendu.

### Feuille `Crédits Audio`
Inventaire détaillé, une ligne par fichier audio :

| Colonne | Contenu |
|---|---|
| A | Numéro |
| B | Catégorie (`ambient/`, `music/`, `sound effects/`, `ui interface/`) |
| C | Nom du fichier |
| D | Description |
| E | Auteur |
| F | Lien / Source |
| G | Licence |
| H | Statut |
| I | Notes |

---

## 3. Statuts

| Statut | Signification |
|---|---|
| ✅ Documenté | Auteur + source + licence renseignés |
| 🟡 Partiel | Une information manque |
| 🔴 À documenter | Aucune information |
| 🟢 Interne | Créé par l'équipe |

**État actuel :** 36 documentés · 3 partiels · 0 à documenter · 0 interne.

---

## 4. Sources principales

| Source | Licence typique | Attribution |
|---|---|---|
| Pixabay | Pixabay Content License | Non requise |
| OpenGameArt | CC0 / CC-BY / CC-BY-SA | Variable |
| Freesound | CC0 / CC-BY | Variable |

⚠️ Les fichiers sous **CC-BY** et **CC-BY-SA** doivent obligatoirement apparaître dans l'écran de crédits du jeu.

---

## 5. Points à vérifier avant le rendu

- [ ] Confirmer auteur et licence de `music/foret.wav` et `music/victoire.wav` (source « Clear Skies » sur OpenGameArt).
- [ ] Ajouter le lien source de `sound effects/boisson_vie_3.wav` ou retirer ce fichier.
- [ ] Vérifier la compatibilité des licences avec la diffusion du jeu.
- [ ] Faire relire les crédits audio par un membre de l'équipe.
- [ ] Intégrer les crédits obligatoires dans le jeu.

**Fichiers à créditer obligatoirement :**
- `coup.wav` — FullStackSound — CC BY 4.0
- `coup_2.wav` — VoiceBosch — CC BY-SA 4.0
- `menu.wav` — Axton Dylan Crolley — CC BY 3.0
- `foret.wav` / `victoire.wav` — Machine *(à confirmer)* — CC BY 3.0 ou 4.0

---

## 6. Conventions de mise à jour

1. Une ligne = un fichier audio.
2. Toujours renseigner `Auteur`, `Lien / Source` et `Licence`.
3. Copier l'URL complète.
4. Respecter exactement le nom d'auteur affiché.
5. Utiliser `Notes` pour les ambiguïtés.
6. Ne pas modifier manuellement les compteurs de la feuille `Synthèse & Guide`.

---

## 7. Rappel juridique

- **CC0** : usage libre, aucune attribution requise.
- **CC-BY** : attribution obligatoire.
- **CC-BY-SA** : attribution + partage à l'identique.
- **CC-BY-NC** : attribution + usage non commercial.
- **Pixabay License** : attribution non requise.
- **Freesound License** : vérifier CC0 / CC-BY / CC-BY-NC au cas par cas.

En cas de doute sur une licence, ne pas utiliser le fichier avant vérification.