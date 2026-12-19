plugins {
    id("com.android.application")
}

android {
    namespace = "com.android.documentsui"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.android.documentsui"
        minSdk = 33
        targetSdk = 30
        versionCode = 33
        versionName = "13"
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    sourceSets["main"].assets.srcDir(layout.buildDirectory.dir("installAssets").get().asFile)

    lint {
        checkReleaseBuilds = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

val installAssets = tasks.register<Copy>("installAssets") {
    from(rootProject.files("tools/promote.sh", "LICENSE", "NOTICE"))
    into(layout.buildDirectory.dir("installAssets"))
}
tasks.named("preBuild") { dependsOn(installAssets) }

tasks.withType<JavaCompile>().configureEach {
    val systemApi = files(rootProject.file("sdk-stubs/android-system-33.jar"))
    doFirst { classpath = systemApi + classpath }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.fragment:fragment:1.6.2")
    implementation("androidx.loader:loader:1.1.0")
    implementation("androidx.legacy:legacy-support-core-ui:1.0.0")
    implementation("androidx.legacy:legacy-support-v13:1.0.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.recyclerview:recyclerview-selection:1.1.0")
    implementation("androidx.transition:transition:1.5.1")
    implementation("androidx.window:window:1.3.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.google.guava:guava:33.3.1-android")
    implementation("org.apache.commons:commons-compress:1.21")
    implementation("org.tukaani:xz:1.9")
    implementation("org.brotli:dec:0.1.2")
}
