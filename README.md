# Licentaire

Application Android qui lit les dépendances directes d'un petit projet JavaScript, Dart ou Flutter, cherche la licence de chaque bibliothèque et signale celles qui ne sont pas renseignées.

Mini-projet Kotlin, ESTIN, année universitaire 2026–2027.
Thème : inventaire de dépendances et licences.
Équipe Al-many : Achraf Abdelouadoud NESSIGHAOUI, Majd Takai Eddine ZEGHDAR, Abderrahemane SAHKI, Younes OUNIS (chef d'équipe), Nasser Saleh Eddine BELKHIRI, Lotfi BAYARASSOU.

## Ce que fait l'application

1. **Importer** un fichier `package.json` ou `pubspec.yaml`, ou le dossier qui le contient, avec le sélecteur d'Android.
2. **Extraire** les dépendances directes, avec leur version et leur usage (exécution ou développement).
3. **Interroger** les registres publics npm et pub.dev.
4. **Reconnaître** la licence (expression SPDX ou texte libre) et la ranger dans une famille.
5. **Signaler** les licences non renseignées et les autres points à vérifier, avec une recherche et des filtres.
6. **Exporter** l'inventaire en JSON.

En plus : comparaison de deux inventaires, correction manuelle d'une licence (reprise dans l'inventaire suivant si rien n'a changé), politique de licences du projet et veille hebdomadaire avec notification (arrêtée par défaut).

L'application ne fait pas d'analyse de l'arbre transitif, pas d'audit de sécurité et pas de mise à jour automatique des dépendances. Elle informe et ne remplace pas un conseil juridique.

## Construire le projet

Il faut le JDK 21 et le SDK Android 37.2, installé avec une version récente d'Android Studio.

```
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
./gradlew :coeur:test                  # règles : lecture, licences, comparaison, export
./gradlew :app:testDebugUnitTest       # réseau (faux serveur), réglages, graphique
./gradlew :app:connectedDebugAndroidTest   # base de données et écrans, sur un téléphone ou un émulateur
```

Les tests n'utilisent pas Internet : les registres sont remplacés par un faux serveur ou une table en mémoire.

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
  ui/          six écrans en Compose, thème et composants
  veille/      vérification hebdomadaire (WorkManager) et notification
```

## Bibliothèques utilisées

| Bibliothèque | Rôle | Licence |
|---|---|---|
| Kotlin, kotlinx.coroutines, kotlinx.serialization | langage, tâches en parallèle, JSON | Apache-2.0 |
| Jetpack Compose, Material 3, Navigation, Lifecycle, Activity, Core | interface | Apache-2.0 |
| Room, DataStore, WorkManager | base locale, réglages, veille | Apache-2.0 |
| Retrofit et OkHttp (Square) | appels aux registres | Apache-2.0 |
| SnakeYAML Engine | lecture de `pubspec.yaml` | Apache-2.0 |
| JUnit 4 (tests seulement) | tests | EPL-1.0 |
| MockWebServer, AndroidX Test, WorkManager Testing, Compose UI Test (tests seulement) | faux serveur, tests sur téléphone | Apache-2.0 |

Les versions exactes sont dans `gradle/libs.versions.toml`.

## Sources extérieures

- Format de `package.json` : https://docs.npmjs.com/cli/v11/configuring-npm/package-json/
- Format de `pubspec.yaml` : https://dart.dev/tools/pub/pubspec et https://dart.dev/tools/pub/dependencies
- Registre npm : https://github.com/npm/registry/blob/main/docs/REGISTRY-API.md
- Interface de pub.dev : https://pub.dev/help/api
- Identifiants et noms de licences : https://spdx.org/licenses/
- Expressions de licence : https://spdx.github.io/spdx-spec/v2.3.1/SPDX-license-expressions/
- Documentation Android : https://developer.android.com

Le rangement des licences en familles est un choix de l'application : SPDX ne classe pas les licences. Les icônes et le logo ont été dessinés pour ce projet. Aucun code n'a été repris d'un tutoriel ou d'un autre projet.
