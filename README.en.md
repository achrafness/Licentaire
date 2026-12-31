<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/images/bandeau-en-sombre.svg">
    <img src="docs/images/bandeau-en-clair.svg" alt="Licentaire. Your project’s licences, on your phone." width="100%">
  </picture>
</p>

<p align="center"><b>For JavaScript, Dart and Flutter projects.</b></p>

<p align="center">
  <a href="#features">Features</a> ·
  <b><a href="#install">Install</a></b> ·
  <a href="#build">Build</a> ·
  <a href="#test">Test</a> ·
  <a href="#structure">Structure</a> ·
  <a href="#sources">Sources</a> ·
  <a href="https://github.com/achrafness/Licentaire">GitHub repository</a>
</p>

<p align="center">
  <img src="docs/images/badge-version.svg" alt="version 1.2.0">
  <img src="docs/images/badge-android-en.svg" alt="Android 8.0 or later">
  <img src="docs/images/badge-langues-en.svg" alt="French and English">
  <img src="docs/images/badge-kotlin.svg" alt="Kotlin 2.4.21">
  <img src="docs/images/badge-compose.svg" alt="Jetpack Compose and Material 3">
  <img src="docs/images/badge-tests-en.svg" alt="100 tests passed">
</p>

<p align="center"><a href="README.md">Français</a> · <b>English</b> · <a href="README.ar.md">العربية</a></p>

**Pick a file, read the licences.** Licentaire reads the direct dependencies of a small project, asks the public npm and pub.dev registries for the licence of each library, and flags the ones that are not declared.

<p align="center">
  <img src="docs/images/en/accueil.png" alt="Home: total to check and projects" width="24%">
  <img src="docs/images/en/inventaire.png" alt="Inventory: licence families and list" width="24%">
  <img src="docs/images/en/bibliotheque.png" alt="One library: its licence and what it asks for" width="24%">
  <img src="docs/images/en/comparaison.png" alt="Comparing two inventories" width="24%">
</p>

Kotlin mini-project, ESTIN, academic year 2026–2027. Topic: inventory of dependencies and licences.

**Team Al-many:** Achraf Abdelouadoud NESSIGHAOUI, Majd Takai Eddine ZEGHDAR, Abderrahemane SAHKI, Younes OUNIS (team leader), Nasser Saleh Eddine BELKHIRI, Lotfi BAYARASSOU.

**Repository:** https://github.com/achrafness/Licentaire

## Features

1. **Import** a `package.json` or `pubspec.yaml` file, or the folder that holds it, with the Android file picker.
2. **Extract** the direct dependencies, with their version and their use (runtime or development).
3. **Query** the public npm and pub.dev registries.
4. **Recognise** the licence (SPDX expression or free text) and place it in a family.
5. **Flag** undeclared licences and other points to check, with a search and filters.
6. **Export** the inventory as JSON.

Also: comparison of two inventories, manual correction of a licence (kept in the next inventory if nothing changed), a licence policy for the project, and a weekly check with a notification (off by default).

The interface is in **French and English**. It follows the language of the phone, and you can choose another one in the settings. A phone set to a third language shows French. The exported JSON file keeps the same field names, in French, in both languages.

The app does not analyse the transitive tree, does not audit security and does not update dependencies. It gives information and does not replace legal advice.

## Install

You need a phone with Android 8.0 or later.

1. Download [`Licentaire.apk`](https://github.com/achrafness/Licentaire/releases/latest/download/Licentaire.apk) and copy it to the phone. You can also [build it](#build).
2. Open it and allow the installation from this source.
3. Tap “Try an example”, or pick one of the files in the `exemples` folder.

A connection is needed to look up the licences. Inventories can then be read offline.

## Build

You need JDK 21 and the Android SDK 37.2, installed with a recent version of Android Studio.

```
git clone https://github.com/achrafness/Licentaire.git
cd Licentaire
./gradlew :app:assembleDebug           # test APK
./gradlew :app:assembleRelease         # final APK, shrunk by R8
```

The final APK is signed with the key described in `signature.properties`, at the root of the project. This file is never added to Git. Without it, the test key of the computer is used.

## Test

```
./gradlew :coeur:test                      # rules: reading, licences, comparison, export
./gradlew :app:testDebugUnitTest           # network (fake server), settings, dates, chart, colours, totals
./gradlew :app:connectedDebugAndroidTest   # database, screens and languages, on a phone or an emulator
```

The 100 tests do not use the Internet: the registries are replaced by a fake server or a table in memory.

## Structure

- `coeur/`: plain Kotlin, without Android. Reading of the files, licence families, SPDX expressions, comparison and export.
- `app/`: the Android application. Network (Retrofit), database (Room), settings (DataStore), screens (Compose), texts in French and English, and weekly check (WorkManager).

The full tree and the list of libraries with their licences are in the [French version](README.md#organisation).

## Sources

The external sources are listed in the [French version](README.md#sources). The grouping of licences into families is a choice of this app: SPDX does not classify licences.
