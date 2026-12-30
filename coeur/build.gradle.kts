plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Kotlin pur : aucune classe Android ici, pour que les règles se testent vite.
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        allWarningsAsErrors = true
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.snakeyaml.engine)
    testImplementation(libs.junit)
}
