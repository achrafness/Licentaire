<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/images/bandeau-fr-sombre.svg">
    <img src="docs/images/bandeau-fr-clair.svg" alt="Licentaire. Les licences de votre projet, sur votre téléphone." width="100%">
  </picture>
</p>

<p align="center"><b>Pour les projets JavaScript, Dart et Flutter.</b></p>

<p align="center">
  <a href="#fonctions">Fonctions</a> ·
  <b><a href="#installer">Installer</a></b> ·
  <a href="#construire">Construire</a> ·
  <a href="#tester">Tester</a> ·
  <a href="#organisation">Organisation</a> ·
  <a href="#sources">Sources</a> ·
  <a href="https://github.com/achrafness/Licentaire">Dépôt GitHub</a>
</p>

<p align="center">
  <img src="docs/images/badge-version.svg" alt="version 1.2.0">
  <img src="docs/images/badge-android.svg" alt="Android 8.0 et plus">
  <img src="docs/images/badge-langues.svg" alt="français et anglais">
  <img src="docs/images/badge-kotlin.svg" alt="Kotlin 2.4.21">
  <img src="docs/images/badge-compose.svg" alt="Jetpack Compose et Material 3">
  <img src="docs/images/badge-tests.svg" alt="100 tests réussis">
</p>

<p align="center"><b>Français</b> · <a href="README.en.md">English</a> · <a href="README.ar.md">العربية</a></p>

**Choisissez un fichier, lisez les licences.** Licentaire lit les dépendances directes d'un petit projet, demande la licence de chaque bibliothèque aux registres publics npm et pub.dev, et signale celles qui ne sont pas renseignées.

<p align="center">
  <img src="docs/images/accueil.png" alt="Accueil : total à vérifier et projets" width="24%">
  <img src="docs/images/inventaire.png" alt="Inventaire : répartition des licences et liste" width="24%">
  <img src="docs/images/bibliotheque.png" alt="Une bibliothèque : sa licence et ce qu’elle demande" width="24%">
  <img src="docs/images/comparaison.png" alt="Comparaison de deux inventaires" width="24%">
</p>

Mini-projet Kotlin, ESTIN, année universitaire 2026–2027. Thème : inventaire de dépendances et licences.

**Équipe Al-many :** Achraf Abdelouadoud NESSIGHAOUI, Majd Takai Eddine ZEGHDAR, Abderrahemane SAHKI, Younes OUNIS (chef d'équipe), Nasser Saleh Eddine BELKHIRI, Lotfi BAYARASSOU.

**Dépôt :** https://github.com/achrafness/Licentaire

## Fonctions

1. **Importer** un fichier `package.json` ou `pubspec.yaml`, ou le dossier qui le contient, avec le sélecteur d'Android.
2. **Extraire** les dépendances directes, avec leur version et leur usage (exécution ou développement).
3. **Interroger** les registres publics npm et pub.dev.
4. **Reconnaître** la licence (expression SPDX ou texte libre) et la ranger dans une famille.
5. **Signaler** les licences non renseignées et les autres points à vérifier, avec une recherche et des filtres.
6. **Exporter** l'inventaire en JSON.

En plus : comparaison de deux inventaires, correction manuelle d'une licence (reprise dans l'inventaire suivant si rien n'a changé), politique de licences du projet et veille hebdomadaire avec notification (arrêtée par défaut).

L'interface est en **français et en anglais**. Elle suit la langue du téléphone, et on peut en choisir une autre dans les réglages. Un téléphone réglé dans une troisième langue affiche le français. Le fichier JSON exporté garde les mêmes noms de champs dans les deux langues.

L'application ne fait pas d'analyse de l'arbre transitif, pas d'audit de sécurité et pas de mise à jour automatique des dépendances. Elle informe et ne remplace pas un conseil juridique.

## Installer

Il faut un téléphone avec Android 8.0 ou une version plus récente.

1. Télécharger [`Licentaire.apk`](https://github.com/achrafness/Licentaire/releases/latest/download/Licentaire.apk) et le copier sur le téléphone. On peut aussi le [construire](#construire).
2. L'ouvrir et accepter l'installation depuis cette source.
3. Toucher « Essayer avec un exemple », ou choisir un des fichiers du dossier `exemples`.

Une connexion est nécessaire pour chercher les licences. Les inventaires restent ensuite lisibles sans réseau.

## Construire

Il faut le JDK 21 et le SDK Android 37.2, installé avec une version récente d'Android Studio.

```
git clone https://github.com/achrafness/Licentaire.git
cd Licentaire
./gradlew :app:assembleDebug           # APK de test
./gradlew :app:assembleRelease         # APK final, réduit par R8
```

L'APK final est signé avec la clé décrite dans `signature.properties`, à la racine du projet. Ce fichier n'est jamais ajouté à Git. S'il manque, la clé de test du poste est utilisée.

```
fichier=/chemin/vers/la/cle.p12
motDePasse=…
alias=…
```

## Tester

```
./gradlew :coeur:test                      # règles : lecture, licences, comparaison, export
./gradlew :app:testDebugUnitTest           # réseau (faux serveur), réglages, dates, graphique, couleurs, totaux
./gradlew :app:connectedDebugAndroidTest   # base de données, écrans et langues, sur un téléphone ou un émulateur
```

Les 100 tests n'utilisent pas Internet : les registres sont remplacés par un faux serveur ou une table en mémoire.

## Organisation

```
coeur/   Kotlin pur, sans Android
  modele/      dépendance, version, familles de licences
  analyse/     lecture de package.json et de pubspec.yaml
  licence/     catalogue SPDX, lecture des expressions, textes libres
  inventaire/  lignes, points à vérifier, politique, comparaison
  export/      inventaire JSON
app/     application Android
  data/        réseau (Retrofit), base (Room), fichiers (SAF), réglages (DataStore)
  repository/  recherche des licences et inventaires
  viewmodel/   état de chaque écran
  ui/          six écrans en Compose, thème, composants et lien vers les textes
  veille/      vérification hebdomadaire (WorkManager) et notification
  res/         textes en français (values) et en anglais (values-en), icônes, police
```

## Bibliothèques

| Bibliothèque | Rôle | Licence |
|---|---|---|
| Kotlin, kotlinx.coroutines, kotlinx.serialization | langage, tâches en parallèle, JSON | Apache-2.0 |
| Jetpack Compose, Material 3, Navigation, Lifecycle, Activity, AppCompat, Core | interface, choix de la langue | Apache-2.0 |
| Room, DataStore, WorkManager | base locale, réglages, veille | Apache-2.0 |
| Retrofit et OkHttp (Square) | appels aux registres | Apache-2.0 |
| SnakeYAML Engine | lecture de `pubspec.yaml` | Apache-2.0 |
| Police Figtree | titres et textes | OFL-1.1, texte dans `licences/` |
| JUnit 4 (tests seulement) | tests | EPL-1.0 |
| MockWebServer, AndroidX Test, WorkManager Testing, Compose UI Test (tests seulement) | faux serveur, tests sur téléphone | Apache-2.0 |

Les versions exactes sont dans `gradle/libs.versions.toml`.

## Sources

- Format de `package.json` : https://docs.npmjs.com/cli/v11/configuring-npm/package-json/
- Format de `pubspec.yaml` : https://dart.dev/tools/pub/pubspec et https://dart.dev/tools/pub/dependencies
- Registre npm : https://github.com/npm/registry/blob/main/docs/REGISTRY-API.md
- Interface de pub.dev : https://pub.dev/help/api
- Identifiants et noms de licences : https://spdx.org/licenses/
- Expressions de licence : https://spdx.github.io/spdx-spec/v2.3.1/SPDX-license-expressions/
- Documentation Android : https://developer.android.com
- Langue propre à une application : https://developer.android.com/guide/topics/resources/app-languages
- Contraste des textes (WCAG 2.2) : https://www.w3.org/TR/WCAG22/#contrast-minimum
- Police Figtree : https://github.com/erikdkennedy/figtree

Le rangement des licences en familles est un choix de l'application : SPDX ne classe pas les licences. Les icônes et le logo ont été dessinés pour ce projet. Aucun code n'a été repris d'un tutoriel ou d'un autre projet.
