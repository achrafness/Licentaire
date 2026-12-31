import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

// La clé et son mot de passe restent hors du dépôt. Sans ce fichier, la version finale prend la clé de test du poste.
val signature = Properties().apply {
    val fichier = rootProject.file("signature.properties")
    if (fichier.exists()) fichier.inputStream().use(::load)
}

android {
    namespace = "dz.estin.almany.licentaire"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "dz.estin.almany.licentaire"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "1.1.0"
        testInstrumentationRunner = "dz.estin.almany.licentaire.LanceurDeTests"
    }

    signingConfigs {
        if (!signature.isEmpty) {
            create("equipe") {
                storeFile = file(signature.getProperty("fichier"))
                storePassword = signature.getProperty("motDePasse")
                keyAlias = signature.getProperty("alias")
                keyPassword = signature.getProperty("motDePasse")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("equipe") ?: signingConfigs.getByName("debug")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    androidResources {
        // La liste des langues est montrée dans les réglages du téléphone, depuis Android 13.
        generateLocaleConfig = true
        localeFilters += listOf("fr", "en")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin.compilerOptions.jvmTarget = JvmTarget.JVM_17

room.schemaDirectory("$projectDir/schemas")

dependencies {
    implementation(projects.coeur)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.appcompat)
    implementation(libs.navigation.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.core.ktx)

    implementation(libs.room.runtime)
    ksp(libs.room.compiler)
    implementation(libs.datastore.preferences)
    implementation(libs.work.runtime)

    implementation(libs.retrofit)
    implementation(libs.retrofit.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.work.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    debugImplementation(libs.compose.ui.test.manifest)
}
