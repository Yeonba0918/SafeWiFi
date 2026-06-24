plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
}

android {
    namespace = "com.safewifi.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.safewifi.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

kapt {
    correctErrorTypes = true
    arguments {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.05.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.datastore:datastore-preferences:1.2.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0")
    implementation("androidx.navigation:navigation-compose:2.9.8")
    implementation("androidx.room:room-ktx:2.8.4")
    implementation("androidx.room:room-runtime:2.8.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")

    kapt("androidx.room:room-compiler:2.8.4")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
}

tasks.withType<Test>().configureEach {
    val variantName = name
        .removePrefix("test")
        .removeSuffix("UnitTest")
        .replaceFirstChar { it.lowercase() }
    if (variantName.isNotBlank()) {
        val capitalizedVariant = variantName.replaceFirstChar { it.uppercase() }
        val kotlinClasses = layout.buildDirectory.dir("tmp/kotlin-classes/${variantName}UnitTest")
        val javaClasses = layout.buildDirectory.dir(
            "intermediates/javac/${variantName}UnitTest/compile${capitalizedVariant}UnitTestJavaWithJavac/classes"
        )
        val mainKotlinClasses = layout.buildDirectory.dir("tmp/kotlin-classes/$variantName")
        val mainJavaClasses = layout.buildDirectory.dir(
            "intermediates/javac/$variantName/compile${capitalizedVariant}JavaWithJavac/classes"
        )
        val safeTestClasses = File(
            System.getProperty("java.io.tmpdir"),
            "safewifi-test-classes/$variantName"
        )
        val safeMainClasses = File(
            System.getProperty("java.io.tmpdir"),
            "safewifi-main-classes/$variantName"
        )
        doFirst {
            delete(safeTestClasses)
            delete(safeMainClasses)
            copy {
                from(kotlinClasses)
                from(javaClasses)
                into(safeTestClasses)
            }
            copy {
                from(mainKotlinClasses)
                from(mainJavaClasses)
                into(safeMainClasses)
            }
            testClassesDirs = files(safeTestClasses)
            classpath = files(safeTestClasses, safeMainClasses) + classpath
        }
    }
}
