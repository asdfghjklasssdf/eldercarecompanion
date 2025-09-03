

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.eldercarecompanion"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.eldercarecompanion"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    packaging {
        resources {
            excludes += "/META-INF/LICENSE.md"
            excludes += "/META-INF/NOTICE.md"
            excludes += "/META-INF/LICENSE-notice.md"
        }
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.google.firebase.auth)
    implementation(libs.google.firebase.firestore)
    implementation(libs.firebase.database)
    implementation(libs.recyclerview)
    implementation(libs.firebase.messaging)
    implementation (libs.firebase.messaging.v2300)
    implementation (libs.tensorflow.lite)
    implementation(libs.core.ktx)
    implementation(libs.volley)
    implementation(libs.cardview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation (platform(libs.firebase.bom))
    implementation (libs.firebase.analytics)
    implementation (libs.firebase.auth)
    implementation (libs.firebase.firestore)
    implementation(libs.google.services)
    implementation (libs.firebase.auth.v2230)
    implementation (libs.appcompat.v161)
    implementation (libs.material.v190)
    implementation (libs.firebase.auth.v2211)
    implementation (libs.firebase.database.v2010)
    implementation (libs.firebase.database)
    implementation(libs.firebase.database.ktx)
    implementation (libs.jitsi.meet.sdk.v812)
    implementation (libs.sun.android.mail)
    implementation (libs.android.activation)
    implementation(libs.firebase.analytics.ktx)
    implementation(libs.firebase.analytics.ktx)
    implementation (libs.translate)
    implementation (libs.language.id)
    implementation (libs.glide)
    annotationProcessor (libs.compiler)
    implementation (libs.firebase.database.v2030)
    implementation (libs.firebase.storage)
    implementation (libs.firebase.storage)
    implementation (libs.glide)
    annotationProcessor (libs.compiler)
    implementation (libs.google.firebase.auth)
    implementation (libs.firebase.database.v2030)
    implementation (libs.firebase.storage)
    implementation (libs.glide)
    implementation (libs.firebase.firestore.v2490)
    implementation (libs.squareup.picasso)
    implementation (libs.picasso.v271828)
    implementation (libs.translate)
    annotationProcessor (libs.compiler)
    //implementation("org.jitsi.react:jitsi-meet-sdk:10.1.2") { isTransitive = true }

    //implementation("org.jitsi.react:jitsi-meet-sdk:7.0.0") {
    //isTransitive = true
   // }
    //implementation(libs.jitsi.meet)

    //implementation(libs.media3.exoplayer)
    //implementation(libs.android.scalablevideoview.v104) // ✅ correct



}
