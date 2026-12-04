/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "net.aokaze.osulink"
    compileSdk = 34

    defaultConfig {
        applicationId = "net.aokaze.osulink"
        
        minSdk = 26
        targetSdk = 34
        
        versionCode = (project.findProperty("APP_VERSION_CODE") as String).toInt()
        versionName = project.findProperty("APP_VERSION_NAME") as String

        manifestPlaceholders["appAuthRedirectScheme"] = "osulink"
    }

    signingConfigs {
        val signKey = System.getenv("SIGN_KEY")?.takeIf { it.isNotBlank() }
        val signAlias = System.getenv("SIGN_ALIAS")?.takeIf { it.isNotBlank() }
        val signKeyPass = System.getenv("SIGN_KEY_PASS")?.takeIf { it.isNotBlank() }
        val signStorePass = System.getenv("SIGN_STORE_PASS")?.takeIf { it.isNotBlank() }
        if (signKey != null && signAlias != null && signKeyPass != null && signStorePass != null) {
            create("release") {
                storeFile = file(signKey)
                storePassword = signStorePass
                keyAlias = signAlias
                keyPassword = signKeyPass
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    sourceSets["main"].assets.srcDir(layout.buildDirectory.dir("generated/localeAssets"))

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.navigation:navigation-compose:2.8.1")
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-kotlinx-serialization:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    implementation("net.openid:appauth:0.11.1")
    implementation("androidx.browser:browser:1.8.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("io.coil-kt:coil-gif:2.7.0")
    implementation("com.caverock:androidsvg-aar:1.4")
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
}

val sourceLanguageTag = "id"

val copyLocaleAssets by tasks.registering {
    val resDir = layout.projectDirectory.dir("src/main/res")
    val outDir = layout.buildDirectory.dir("generated/localeAssets/locale")
    inputs.dir(resDir)
    outputs.dir(outDir)
    doLast {
        val dest = outDir.get().asFile
        dest.deleteRecursively()
        dest.mkdirs()

        val otherTags = mutableListOf<String>()
        resDir.asFile.listFiles()
            ?.filter { it.isDirectory && (it.name == "values" || it.name.startsWith("values-")) }
            ?.sortedBy { it.name }
            ?.forEach { dir ->
                val strings = dir.resolve("strings.xml")
                if (!strings.isFile) return@forEach
                val tag = if (dir.name == "values") {
                    sourceLanguageTag
                } else {
                    
                    dir.name.removePrefix("values-").replace("-r", "-")
                }
                strings.copyTo(dest.resolve("$tag.xml"), overwrite = true)
                if (tag != sourceLanguageTag) otherTags.add(tag)
            }

        dest.resolve("index.txt").writeText(
            (listOf(sourceLanguageTag) + otherTags.sorted()).joinToString("\n") + "\n",
        )
    }
}

tasks.named("preBuild") {
    dependsOn(copyLocaleAssets)
}
