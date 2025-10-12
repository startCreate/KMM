import java.util.Properties

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.library")
    kotlin("plugin.serialization") version "2.1.0"
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
    id("io.gitlab.arturbosch.detekt")
    id("app.cash.sqldelight") version "2.1.0"
    id("com.codingfeline.buildkonfig") version "0.13.3"
}

kotlin {
    jvmToolchain(17)
    
    androidTarget()
    
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "shared"
            isStatic = true
        }
    }
    
    // Set iOS deployment target
    targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget> {
        binaries.all {
            // Set iOS deployment target to 14.0
            linkerOpts("-ios_version_min", "14.0")
        }
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                // Networking
                implementation("io.ktor:ktor-client-core:3.0.0")
                implementation("io.ktor:ktor-client-content-negotiation:3.0.0")
                implementation("io.ktor:ktor-serialization-kotlinx-json:3.0.0")
                
                // Serialization
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2")
                
                // Coroutines
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
                
                // KeyValueStorage
                implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")
                implementation("org.jetbrains.kotlinx:kotlinx-collections-immutable:0.3.7")
                
                // DataStore for KMP
                implementation("androidx.datastore:datastore-core-okio:1.1.7")
                implementation("androidx.datastore:datastore-preferences-core:1.1.7")

                // Koin for dependency injection
                implementation("io.insert-koin:koin-compose:4.1.1")
                implementation("io.insert-koin:koin-compose-viewmodel:4.1.1")

                // Compose Multiplatform
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(compose.components.uiToolingPreview)
                
                // Image loading
                implementation("io.coil-kt.coil3:coil-compose:3.0.0-alpha10")

                // ViewModel for Compose Multiplatform
                implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
                
                // Navigation for Compose Multiplatform (KMP version)
                implementation("org.jetbrains.androidx.navigation:navigation-compose:2.9.0")
                
                // SQLDelight for KMP
                implementation("app.cash.sqldelight:runtime:2.1.0")
                implementation("app.cash.sqldelight:coroutines-extensions:2.1.0")

            }
        }
        val commonTest by getting {
            dependencies {
                // Testing
                implementation("org.jetbrains.kotlin:kotlin-test")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
            }
        }
        val androidMain by getting {
            dependencies {
                implementation("io.ktor:ktor-client-android:3.0.0")
                implementation("io.coil-kt.coil3:coil-network-ktor3:3.0.0-alpha10")
                
                implementation("androidx.datastore:datastore:1.1.7")
                
                // SQLDelight Android driver
                implementation("app.cash.sqldelight:android-driver:2.1.0")
                
                // UI Tooling for preview support
                implementation(compose.uiTooling)
                
                // Firebase for Android
                implementation(project.dependencies.platform("com.google.firebase:firebase-bom:33.7.0"))
                implementation("com.google.firebase:firebase-crashlytics-ktx")
                implementation("com.google.firebase:firebase-analytics-ktx")
                implementation("com.google.firebase:firebase-config-ktx")
            }
        }
        val iosX64Main by getting
        val iosArm64Main by getting
        val iosSimulatorArm64Main by getting
        val iosMain by creating {
            dependsOn(commonMain)
            iosX64Main.dependsOn(this)
            iosArm64Main.dependsOn(this)
            iosSimulatorArm64Main.dependsOn(this)
            dependencies {
                implementation("io.ktor:ktor-client-darwin:3.0.0")
                implementation("io.coil-kt.coil3:coil-network-ktor3:3.0.0-alpha10")
                
                implementation("androidx.datastore:datastore-core-okio:1.1.7")
                
                // SQLDelight Native driver for iOS
                implementation("app.cash.sqldelight:native-driver:2.1.0")
            }
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.example.kmm.shared.generated.resources"
    generateResClass = always
}

android {
    namespace = "com.example.kmm.shared"
    compileSdk = 35
    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    lint {
        disable += "NullSafeMutableLiveData"
        disable += "FrequentlyChangingValue"
        disable += "RememberInComposition"
    }
}

// SQLDelight configuration
sqldelight {
    databases {
        create("GamesDatabase") {
            packageName.set("com.example.kmm.shared.data.local.database")
            schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
        }
    }
}

// Detekt configuration
detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom("$rootDir/detekt.yml")
}

// BuildKonfig configuration
buildkonfig {
    packageName = "com.example.kmm.shared.config"
    
    val apiKeysFile = rootProject.file("api-keys.properties")
    if (!apiKeysFile.exists()) {
        throw GradleException("api-keys.properties file not found!")
    }
    
    val apiKeys = Properties().apply {
        load(apiKeysFile.inputStream())
    }
    
    defaultConfigs {
        buildConfigField(com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING, "BASE_URL", apiKeys.getProperty("api.base.url"))
        buildConfigField(com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING, "API_KEY", apiKeys.getProperty("api.key"))
    }
    
    defaultConfigs("debug") {
        buildConfigField(com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING, "BASE_URL", apiKeys.getProperty("api.base.url.develop", apiKeys.getProperty("api.base.url")))
        buildConfigField(com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING, "API_KEY", apiKeys.getProperty("api.key.develop", apiKeys.getProperty("api.key")))
    }
    
    defaultConfigs("release") {
        buildConfigField(com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING, "BASE_URL", apiKeys.getProperty("api.base.url.production", apiKeys.getProperty("api.base.url")))
        buildConfigField(com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING, "API_KEY", apiKeys.getProperty("api.key.production", apiKeys.getProperty("api.key")))
    }
}
