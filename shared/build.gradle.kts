import org.jetbrains.kotlin.gradle.dsl.JvmTarget
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room3)
}
kotlin {
    android {
        namespace = "org.ucb.pablostify.shared"
        compileSdk {
            version = release(37) {
                minorApiLevel = 0
            }
        }
        minSdk = 24
        compilerOptions { jvmTarget = JvmTarget.JVM_17 }
        androidResources { enable = true }
        withHostTest { isIncludeAndroidResources = true }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.sqlite.bundled)
            implementation("io.coil-kt.coil3:coil-compose:3.3.0")
            implementation("io.coil-kt.coil3:coil-network-ktor3:3.3.0")
        }
        androidMain.dependencies {
            implementation("androidx.sqlite:sqlite-framework:2.7.1")
            implementation(libs.koin.android)
            implementation(libs.ktor.client.okhttp)
            implementation(project.dependencies.platform("com.google.firebase:firebase-bom:34.0.0"))
            implementation("com.google.firebase:firebase-config")
            implementation("com.google.firebase:firebase-firestore")
            implementation("com.google.firebase:firebase-auth")
            implementation("androidx.media3:media3-exoplayer:1.11.1")
            implementation("androidx.media3:media3-session:1.11.1")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
            implementation("io.ktor:ktor-client-mock:3.4.1")
        }
    }
}
dependencies { add("kspAndroid", libs.androidx.room3.compiler) }
room3 { schemaDirectory("$projectDir/schemas") }
compose.resources { publicResClass = true; packageOfResClass = "org.ucb.pablostify.resources" }
// Same Localise workflow as the teacher, with safe extraction and a key outside source control.
tasks.register<Exec>("downloadLocaliseTranslations") {
    group = "localization"
    description = "Importa traducciones Loco/Localise en los recursos compartidos"
    workingDir(rootDir)
    commandLine("powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", "scripts/sync-localise.ps1")
}
