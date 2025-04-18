# EDT

Projet de SAÉ - Création et affichage d'emploi du temps.

## Résumé

### Principe

À partir de fichiers de configuration, on génère un emploi du temps de type BUT semaine par semaine pour l'année.

Par rapport à un emploi du temps réel, on simplifie un peu les choses :

- Il n'y a que deux types de séances : CM et TD (pas de séances de SAÉ ni de DS).
- Pour chaque ressource, le nombre de séances est fixe par semaine sur toutes les semaines concernées par cette ressource.
- L'enseignant de TD est fixe d'une semaine sur l'autre.
- On ne gère qu'une seule année.
- Les semaines sont numérotées de 1 à 52 (on fait comme si l'année civile et scolaire coïncidaient).

Cet emploi du temps est ensuite accessible soit en ligne de commande, en affichant l'emploi du temps jour par jour pour
la semaine demandée, soit sous forme d'un site web permettant de naviguer d'une semaine à l'autre.

### Remarques

- L'application est écrite en Java : on n'utilise que les paquets Java standards (OpenJDK 17), sans faire appel à aucune librairie externe.
- Elle tourne sous Linux (Debian 12).
- L'encodage utilisé est toujours l'UTF8 (fichiers de configuration, affichage...).

### Utilisation

L'exécutable s'appelle `edt`.

C'est en fait un fichier bash qui appelle le programme java lui-même.

Celui-ci possède les sous-commandes suivantes :

- `edt creer` : création d'un nouvel emploi du temps
- `edt verifier` : teste si l'emploi du temps est correct et toutes les heures sont affectées.
- `edt voir` : visualisation d'un emploi du temps dans le terminal
- `edt web` : lance un serveur permettant de visualiser l'emploi du temps sous forme de page web interactive

Ces commandes sont détaillées ci-dessous.

## Génération d'un emploi du temps

La sous-commande `creer` permet de générer l'emploi du temps.

Sa syntaxe est la suivante :

```
edt creer [--cfg <config-directory>] [--dst <edt-directory>] [--force]
```

Cette commande génère pour chaque semaine un fichier texte (`<numéro de semaine>.txt`) dans le dossier `<edt-directory>`.

Voici le détail des paramètres de la commande `edt creer` :

- `--cfg <config-directory>` permet de préciser l'emplacement des fichiers de configuration.

  Ici, `<config-directory>` est un dossier devant contenir 4 fichiers :

        - `enseignants.txt`
        - `groupes.txt`
        - `horaires.toml`
        - `ressources.toml`

  Par défaut, si ce paramètre n'est pas fourni, la configuration est lue depuis le dossier `.config/edt` du dossier personnel de l'utilisateur.

  Exemple : `/home/nicolas/.config/edt` si l'utilisateur s'appelle `nicolas`.
  Si le dossier n'existe pas ou est invalide, un message d'erreur précisant
  clairement la nature du problème sera affichée.

  Concernant le format des fichiers de configuration, vous trouverez plus de détails dans la section [Configuration](#Configuration).

- `--dst <edt-directory>` permet de préciser dans quel dossier les fichiers vont être générés.

  Si le dossier `<edt-directory>` n'existe pas, il est créé, sinon un message d'erreur est renvoyé, indiquant l'existence d'une option `--force`.
  Par défaut, si ce paramètre n'est pas fourni, un dossier `planning` sera créé dans le répertoire
  de configuration (c.f. la description de l'option `--cfg` ci-dessus).

- si `edt creer` est exécutée avec le paramètre `--force` alors, si `<edt-directory>` existe
  déjà, il est supprimé avec tout son contenu afin de permettre ensuite la création du répertoire de destination.

Exemple d'arborescence crée :

```
$ edt creer --dst mon_edt
$ tree
└── mon_edt
    ├── 01.txt
    ├── 02.txt
    ├── 03.txt
    ├── 04.txt
    ⸽
    ├── 48.txt
    ├── 49.txt
    ├── 50.txt
    ├── 51.txt
    └── 52.txt
```

On remarque qu'un fichier `.txt` est généré pour chacune des 52 semaines de l'année civile.

Le format du fichier généré pour une semaine donnée est le suivant :

```
# semaine X
## <JOUR>
  * <HH:mm> - <HH:mm>
    <type-séance> <ressource> (<enseignant>)
```

- `<JOUR>` est le jour en majuscules (ex : `LUNDI`)
- `<créneau>` est le créneau horaire, au format `<debut> - <fin>`,
  où `<debut>` et `<fin>` sont eux-mêmes de la forme `<heure>:<minutes>`.
  Ex : `10:15 - 12:15`
- `<type-séance>` est soit de la forme `TD-<groupe>` (ex : `TD-G1`), soit vaut `CM`.
- `<enseignant>` est le nom complet d'un enseignant (ex : `CHEVALIER Laura`)
- `<ressource>` est la référence de la ressource (ex : `R201`)

Pour plus de lisibilité, les jours sont précédés d'une ligne vide.
Le contenu de chaque jour est également indenté (mais pas le nom du jour).

(L'indentation et les sauts de lignes permettent que ces fichiers soient à la fois faciles à lire par un humain et à importer par un logiciel.)

Voici, à titre d'exemple, un extrait d'un fichier ainsi généré :

```
# semaine 6

## LUNDI
  * 08:00 - 09:00
    CM R206 (CHEVALIER Laura)
  * 09:00 - 10:00
  * 10:15 - 12:15
    TD-G1 R206 (LAURENT Louis)
    TD-G4 R207 (LEROY Yanis)
    TD-G2 R212 (DURAND Noah)
    TD-G3 R213 (DAVID Quentin)
  * 13:30 - 15:30
    TD-G2 R206 (LAURENT Louis)
    TD-G1 R207 (LEROY Yanis)
    TD-G4 R212 (DURAND Noah)
  * 15:45 - 17:45

## MARDI
  * 08:00 - 09:00
    CM R207 (LEROY Yanis)
  * 09:00 - 10:00
  * 10:15 - 12:15
    TD-G2 R206 (LAURENT Louis)
    TD-G1 R208 (LEROY Yanis)
    TD-G3 R212 (DURAND Noah)
    TD-G4 R213 (DAVID Quentin)
  * 13:30 - 15:30
    TD-G3 R206 (GARNIER Yanis)
    TD-G2 R213 (DAVID Quentin)
  * 15:45 - 17:45
```

## Vérification de l'emploi du temps

La commande `edt verifier` vérifie :

- si l'emploi du temps est correct, c'est-à-dire que deux séances de TD placées sur le même créneau horaire sont bien compatibles (groupes différents et enseignants différents)
- si toutes les heures prévues pour chaque ressource sont bien affectées à un créneau.

Sa syntaxe est la suivante :

```
edt verifier [<semaine>]
```

L'argument `<semaine>` est facultatif : par défaut, la vérification se fera sur toutes les semaines.

Si aucune erreur n'est détectée, cette commande affiche simplement `OK` dans le terminal.
Sinon, elle affiche les erreurs détectées, comme ceci :

```
# semaine 1
## Conflits
  * LUNDI 13:30 - 15:30
  * MERCREDI 15:45 - 17:45

## Manquants
  * R201 CM 1h TD-G3 2h
  * R203 TD-G1 4h TD-G2 2h
```

(Seules les semaines ayant un problème doivent apparaître).

## Visualisation d'un emploi du temps

### Dans le terminal

La sous-commande `edt voir` permet de visualiser en ligne de commande un emploi du temps déjà créé.

Sa syntaxe est la suivante :

```
edt voir <semaine> [--cfg <config-directory>] [--groupe <group>]
```

Par défaut, le format d'affichage est le même que les fichiers d'export d'une semaine.

Lorsque l'option `--groupe` est précisée, l'affichage se fait sous forme de tableau en n'affichant que les séances du groupe précisé :

```
+-----------------------------------------------------------------------------------------------------+
|    Créneau     |     LUNDI      |     MARDI      |    MERCREDI    |     JEUDI      |    VENDREDI    |
+-----------------------------------------------------------------------------------------------------+
| 08:00 - 09:00  |    CM R206     |    CM R208     |                |                |                |
+-----------------------------------------------------------------------------------------------------+
| 09:00 - 10:00  |    CM R207     |                |                |                |                |
+-----------------------------------------------------------------------------------------------------+
| 10:15 - 12:15  |    TD R206     |    TD R213     |                |                |                |
+-----------------------------------------------------------------------------------------------------+
| 13:30 - 15:30  |    TD R208     |    TD R206     |                |                |                |
+-----------------------------------------------------------------------------------------------------+
| 15:45 - 17:45  |    TD R212     |    TD R207     |                |                |                |
+-----------------------------------------------------------------------------------------------------+
```

### Sous forme de site web

La sous-commande `edt web` permet de visualiser en ligne de commande un emploi du temps déjà créé.

Sa syntaxe est la suivante :

```
edt web [--cfg <config-directory>] [--semaine <semaine>] [--groupe <group>] [--enseignant <enseignant>] [--ressource <ressource>] [--port <port>]
```

Le port peut être spécifié via l'option `--port`. Par défaut, il vaut `2025`. L'adresse IP est toujours `127.0.0.1` (localhost).

Les options `--groupe`, `--enseignant` et `--ressource` permettent de filtrer les séances à afficher.

L'option `--semaine` permet de préciser la semaine à afficher au début.

Un menu ou des boutons doivent ensuite permettre de naviguer entre les semaines.

Le site web affiché est fluide et léger, réactif (c'est-à-dire adaptée à un smartphone comme à un écran 34"), ergonomique et agréable. Il n'utilise que HTML + CSS (pas de JS, pas de framework...)

## Configuration

Le dossier `config` contient les fichiers de configuration permettant de générer l'emploi du temps :

- `enseignants.txt`
- `groupes.txt`
- `horaires.txt`
- `ressources.toml`

Dans tous ces fichiers :

- les lignes vides (ou ne contenant que des espaces) sont ignorées,
- les lignes commençant par `#` sont considérées comme des commentaires, et donc également ignorées,
- l'indentation et les espaces de fin de ligne sont ignorés.

### Fichier `enseignants.txt`

Il contient simplement un enseignant par ligne : <NOM> <Prénom>.

Exemple :

    # Titulaires
    SIMON Julien
    FABIO Sylvia

    # Vacataires
    BEN AMAN Tom
    MARTIN Julia
    LEROY Sofiane
    VASSO Jean-Pierre

### Fichier `groupes.txt`

Il contient simplement un nom de groupe par ligne.

Exemple :

    G1
    G2
    G3
    G4

### Fichier `horaires.txt`

Il contient une section pour les TD et une autre pour les CM.

Chaque section contient un titre `[<nom-de-section>]`, suivi de deux lignes :

- la durée d'une séance (en nombre d'heures)
- la liste des horaires de début de séance possibles, au format `<heure>:<minutes>`.

Les mots-clés `durée` et `horaires` sont utilisés à cet effet.

Exemple :

    [CM]
    durée : 1
    horaires : 08:00, 09:00

    [TD]
    durée : 2
    horaires : 10:15, 13:30, 15:45

### Fichier `ressources.txt`

Il est constitué d'une section par ressource.
Chaque section a pour titre la référence de la ressource (Rxxx).
Ses données sont sous la forme `<clé> : <valeur>`.

Les clés sont les suivantes :

- `nom` : le nom de la ressource (tel qu'affiché dans l'emploi du temps)
- `semaines` : la liste des semaines, sous forme d'entiers (1 est la 1re semaine de l'année civile, 52 la dernière). Le séparateur est la virgule.
- `TD` : le nombre d'heures de TD par semaine (supposé constant)
- `CM` : le nombre d'heures de CM par semaine (supposé constant)
- `responsable` : le nom et prénom de l'enseignant responsable de la ressource.
  Il doit apparaître dans le fichier `enseignants.txt`, écrit de manière identique.
- `intervenants` : le nom et prénom de chaque intervenant, dans l'ordre des groupes de TD.
  Il doit donc y avoir autant d'intervenants que de groupes de TD.
  Chaque intervenant doit apparaître dans le fichier `enseignants.txt`, écrit de manière identique.
  Le séparateur est la virgule.

Exemple :

    [R213]
    nom: Communication
    semaines: 6, 8, 9, 10, 11, 12, 13, 14, 17, 18, 19, 20, 21, 22, 23, 24, 25
    TD: 2
    CM: 0
    responsable: DAVID Quentin
    intervenants: DAVID Quentin, DAVID Quentin, DAVID Quentin, DAVID Quentin

    [R214]
    nom: PPP
    semaines: 8, 9, 10, 11, 12, 13, 14
    TD: 2
    CM: 0
    responsable: DAVID Quentin
    intervenants: DAVID Quentin, DAVID Quentin, DAVID Quentin, DAVID Quentin
