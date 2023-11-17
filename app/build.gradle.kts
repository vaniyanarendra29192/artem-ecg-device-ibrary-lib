plugins {
    id("com.android.library")
}

android {
    namespace = "com.artem.artemecgdevice"
    compileSdk = 33

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.4.3"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}" + "META-INF/DEPENDENCIES.txt" + "META-INF/LICENSE.txt" + "META-INF/NOTICE.txt" + "META-INF/NOTICE" + "META-INF/LICENSE" + "META-INF/DEPENDENCIES" + "META-INF/notice.txt" + "META-INF/license.txt" + "META-INF/dependencies.txt" + "META-INF/LGPL2.1" + "META-INF/rxjava.properties"
        }
    }
}

dependencies {
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.squareup.okio:okio:2.9.0")
    implementation("com.annimon:stream:1.2.1")
    implementation("androidx.core:core-ktx:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")
    implementation("androidx.activity:activity-compose:1.7.0")
}