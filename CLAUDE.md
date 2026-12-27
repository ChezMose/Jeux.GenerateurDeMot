# Générateur de mot

App Android perso : tire un mot français au hasard et le lit à voix haute, pour les jeux où il faut faire deviner, mimer ou dessiner un mot.

- Stack : Kotlin, Jetpack Compose, Material 3 (thème sombre). Interface en français.
- Package : `io.github.chezmose.generateurdemot`.
- Projets frères : Buzzer et MySecretSanta (même stack, même chaîne de compilation et de signature).

## Comportement

- Écran principal : barre du haut avec **Options** et **Partager**, le mot tiré au centre (sa nature et sa catégorie en dessous), et en bas les actions secondaires côte à côte (**Réécouter**, **Bannir ce mot**, même style) puis **Nouveau mot** en pleine largeur. Toucher le mot le relit.
- Option **Prononcer le mot** (activée par défaut, `FilterSettings.speakWord`) : désactivée, l'app ne lit jamais le mot ; **Réécouter** et le bandeau de voix manquante disparaissent, toucher le mot ne fait rien. Si le mot n'est pas affiché non plus, un message renvoie vers les options.
- Option **Délai** (désactivée par défaut, `FilterSettings.countdown`) : compte à rebours 3, 2, 1 avec un bip grave par seconde ([Beeper.kt](app/src/main/java/io/github/chezmose/generateurdemot/speech/Beeper.kt), son généré en PCM, pas de fichier), puis le mot est donné (lu et affiché selon les options). Le mot reste caché pendant le compte à rebours. Un nouveau tirage, ou le passage à un autre écran, annule le compte à rebours en cours (`cancelRound` dans `WordApp`, qui remet aussi l'affichage à zéro).
- Option **Timer** (désactivée par défaut, `FilterSettings.timer` et `timerSeconds`, 60 s par défaut, de 10 s à 10 min) : démarre quand la lecture du mot est finie (`Speaker.speakAndWait`), ou dès que le mot est donné s'il n'est pas prononcé. Bip à 10 s de la fin, puis un par seconde sur les 5 dernières ; à zéro, carillon de trois notes façon annonce en gare (`Beeper.chime`, mélodie originale) et « Temps écoulé ! » s'affiche. Règles dans [RoundTimer.kt](app/src/main/java/io/github/chezmose/generateurdemot/data/RoundTimer.kt). L'écran reste allumé pendant le timer. **Réécouter** ne relance pas le timer. Un nouveau tirage, un changement d'écran ou « Arrêter le timer » l'annule (`cancelRound`).
- Tirage sans répétition ([WordPicker.kt](app/src/main/java/io/github/chezmose/generateurdemot/data/WordPicker.kt)) : chaque mot sort une fois avant qu'un mot ne revienne. Changer d'options repart d'une pioche neuve.
- **Bannir ce mot** (avec confirmation) : le mot sort de la pioche (`WordPicker.remove`, sans repartir de zéro) et l'écran revient à l'état sans mot. Liste locale : `FilterSettings.banned` ([BannedWords.kt](app/src/main/java/io/github/chezmose/generateurdemot/data/BannedWords.kt)), avec les mots déjà envoyés. « Réinitialiser » n'y touche pas.
- Envoi des mots bannis (écran Partager) : ouvre dans le navigateur une issue préremplie sur Jeux.Dictionnaire (`BanReport`, compte GitHub obligatoire, aucun jeton dans l'app). Là-bas, `.github/workflows/mots-bannis.yml` crée la PR qui supprime les lignes de `mots.md`. Format partagé : titre qui commence par « Mots bannis », une ligne « - mot » par mot. Au retour, l'app demande si l'envoi est validé avant de marquer les mots comme envoyés. Une longue liste part en plusieurs envois (`MAX_URL`).
- Écran Options ([OptionsScreen.kt](app/src/main/java/io/github/chezmose/generateurdemot/ui/OptionsScreen.kt)) : deux pages, en onglets qu'on peut aussi balayer (`OptionsPage`). **Mots** : tout ce qui sélectionne les mots (âge maximum, fréquences, types, mots concrets seulement, écarter les mots grossiers, autoriser les homophones, catégories). **Jeu** : comment le mot est donné (prononcer, afficher, délai, timer). « Réinitialiser » ne concerne que la page Mots. Appliqué et mémorisé tout de suite (`FilterSettings`).
- Options par défaut ([WordFilter.kt](app/src/main/java/io/github/chezmose/generateurdemot/data/WordFilter.kt)) : très courant + courant, 12 ans et moins, toutes les catégories sauf « Familier et grossier », mots grossiers écartés, homophones écartés (`allowHomophones = false`). Les catégories sont mémorisées en négatif (celles qu'on exclut) : une nouvelle catégorie du dictionnaire est incluse d'office. Les noms des constantes des enums `Frequency` et `WordType` sont mémorisés : ne pas les renommer.
- Écran Partager : QR code (zxing, dessiné hors ligne) vers la page du dépôt, dont le README explique l'installation. Même écran que Buzzer.
- Pas d'accès Internet (les liens s'ouvrent dans le navigateur). Aucune autorisation.

## Voix

- Synthèse vocale du téléphone, `android.speech.tts.TextToSpeech` ([Speaker.kt](app/src/main/java/io/github/chezmose/generateurdemot/speech/Speaker.kt)), en `Locale.FRANCE`, vitesse 0,9. Synthèse à la volée sur le téléphone : aucun fichier audio par mot.
- Le manifeste déclare la requête `android.intent.action.TTS_SERVICE` : sans elle, Android 11+ cache le moteur à l'app.
- Voix française absente : bandeau avec un bouton qui ouvre l'installation des voix. La voix est revérifiée à chaque retour dans l'app (`onResume`).

## Liste de mots

- Source : `mots.md` de [ChezMose/Jeux.Dictionnaire](https://github.com/ChezMose/Jeux.Dictionnaire), tableau Markdown (Mot | Type | Âge min | Catégorie | Concret | Fréquence | Curation | Homophones). La colonne Homophones est lue si elle existe (« oui »/« non »), sinon le mot compte comme sans homophone.
- Elle n'est **pas versionnée ici** : GitHub Actions la télécharge dans `app/src/main/assets/mots.md` avant chaque compilation. Pour embarquer une liste mise à jour, relancer le workflow (`workflow_dispatch`).
- Lecture : [Dictionary.kt](app/src/main/java/io/github/chezmose/generateurdemot/data/Dictionary.kt), testée sur un extrait et sur la vraie liste (`DictionaryTest.realDictionaryIsReadable`). Les lignes illisibles sont ignorées sans planter.

## Compilation

Aucun outil Android ni Java sur le poste : **toute compilation passe par GitHub Actions** ([.github/workflows/build.yml](.github/workflows/build.yml)).

- Chaque push sur `main` télécharge la liste de mots, lance les tests unitaires (`app/src/test`), puis compile l'APK release signé et le publie dans la release `dev` :
  `https://github.com/ChezMose/Jeux.GenerateurDeMot/releases/download/dev/GenerateurDeMot.apk`
- Sans les secrets de signature, le workflow compile et teste quand même, mais ne publie rien.
- Vérifier un build : `gh run list --limit 3`, puis `gh run view <id> --log-failed` en cas d'échec.
- Gradle est fourni par `gradle/actions/setup-gradle` (version fixée dans le workflow), sans wrapper dans le dépôt.

## Signature

- Clé PKCS12, même mot de passe pour le store et la clé. Secrets GitHub : `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, et `KEY_ALIAS` (facultatif, « buzzer » par défaut pour pouvoir réutiliser la clé de Buzzer).
- Le dépôt est **public** : ne jamais y versionner la clé ni son mot de passe.
- Changer de clé empêche la mise à jour de l'app installée : il faudrait la désinstaller.
