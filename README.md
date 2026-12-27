# Générateur de mot

Une app Android gratuite : elle tire un mot français au hasard et le lit à voix haute. Idéal pour les jeux où il faut faire deviner, mimer ou dessiner un mot.

Choisis l'âge des joueurs, la fréquence des mots et les catégories (animaux, métiers, émotions, justice…). Tu peux aussi cacher le mot à l'écran pour seulement l'entendre. Pas de compte, pas de publicité, pas de connexion Internet.

Les mots viennent de [Jeux.Dictionnaire](https://github.com/ChezMose/Jeux.Dictionnaire), une liste de plus de 5000 mots qualifiés par âge, type, catégorie et fréquence.

---

## Télécharger et installer

> **Note :** l'app n'est pas sur le Play Store. Tu l'installes directement à partir d'un fichier : c'est ce qu'on appelle le *sideloading*. Ça prend 2 minutes.

### Étape 1 : télécharger l'APK

Télécharge [GenerateurDeMot.apk](https://github.com/ChezMose/Jeux.GenerateurDeMot/releases/download/dev/GenerateurDeMot.apk) sur ton téléphone Android.

### Étape 2 : autoriser l'installation d'applications inconnues

Par défaut, Android bloque les installations en dehors du Play Store. Il faut lever cette restriction une fois :

1. Ouvre les **Paramètres**.
2. Va dans **Applications** → **Accès spécial** → **Installer des applis inconnues**.
3. Choisis ton navigateur (Chrome, Firefox…) ou ton gestionnaire de fichiers.
4. Active **Autoriser cette source**.

Le chemin exact varie selon la version d'Android et le fabricant, mais il est toujours quelque part dans Paramètres → Applications.

### Étape 3 : installer l'APK

Ouvre le fichier `.apk` téléchargé (dans les notifications ou le dossier Téléchargements) et appuie sur **Installer**. Si Play Protect affiche un avertissement, appuie sur **Installer quand même**.

### Étape 4 : jouer

Retrouve l'app dans la liste de tes applications et touche **Nouveau mot**. Monte le volume avec les touches de volume du téléphone. Touche le mot, ou **Réécouter**, pour l'entendre à nouveau.

---

## La voix

L'app utilise la synthèse vocale du téléphone (en général « Services vocaux Google »), qui lit le mot directement sur le téléphone, sans Internet.

Si l'app affiche « La voix française n'est pas installée », touche **Installer la voix** et télécharge la voix française. Tu peux aussi aller dans Paramètres → Accessibilité → Synthèse vocale.

---

## Les options

Touche **Options** en haut de l'écran. Par défaut : mots courants et très courants, adaptés aux 12 ans et moins, toutes les catégories sauf « Familier et grossier », sans homophones.

Les options sont sur deux pages. Passe de l'une à l'autre avec les onglets ou en balayant l'écran.

### Mots : quels mots peuvent sortir

- **Âge maximum** : de 4 ans à 14+ (adultes).
- **Fréquence** : très courant, courant, moins courant, rare.
- **Types de mots** : noms, adjectifs, verbes, homographes (mots à double nature, comme *boucher*).
- **Seulement des mots concrets** : des choses faciles à dessiner ou à mimer.
- **Écarter les mots grossiers** : retire les mots vulgaires, insultes et jurons de toutes les catégories.
- **Autoriser les homophones** : garde les mots qui se prononcent comme un autre (*chant* / *champ*, *verre* / *vert*), ambigus quand on les entend. Désactivé par défaut.
- **Catégories** : coche celles que tu veux.

### Jeu : comment le mot est donné

- **Prononcer le mot** : désactive-le pour que l'app ne lise pas le mot, et que seul celui qui regarde l'écran connaisse le mot. Activé par défaut.
- **Afficher le mot** : désactive-le pour seulement entendre le mot. Activé par défaut.
- **Délai** : trois bips graves avant le mot, pour que celui qui appuie ait le temps de prendre son stylo dans les jeux de rapidité. Désactivé par défaut.
- **Timer** : un temps limité qui démarre une fois le mot prononcé. Un bip sourd quand il reste 10 secondes, puis un par seconde sur les 5 dernières, et un carillon de gare quand le temps est écoulé. Règle la durée de 10 secondes à 10 minutes (1 minute par défaut). Désactivé par défaut.

Un mot ne revient pas tant que tous les autres n'ont pas été tirés. Tes options sont mémorisées.

---

## Bannir un mot

Un mot ne te plaît pas ? Touche **Bannir ce mot** en bas de l'écran, puis confirme : il ne sortira plus jamais. La liste est gardée sur ton téléphone.

Dans **Partager**, tu peux :

- **Envoyer les mots bannis** : GitHub s'ouvre avec la liste déjà remplie. Valide, et une demande de suppression est créée dans le dictionnaire. Il faut un compte GitHub.
- **Voir la liste** : pour retrouver tes mots bannis et en rétablir un.

---

## Partager l'app

Dans l'app, touche **Partager** en haut de l'écran : un QR code s'affiche. Ton ami le scanne avec l'appareil photo de son téléphone et arrive sur cette page.

---

## Mettre à jour

Quand une nouvelle version est disponible, refais les étapes 1 et 3.

---

Construit avec amour par Mose et Claude
