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
        setProperty("archivesBaseName", "artem_ecg_device_library")
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("jks/artem_signin_key.jks")
            storePassword = "STOres1970"
            keyAlias = "artem"
            keyPassword = "STOres1970"
        }
        create("release") {
            keyAlias = "artem"
            keyPassword = "STOres1970"
            storeFile = file("jks/artem_signin_key.jks")
            storePassword = "STOres1970"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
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
    implementation("com.squareup.okio:okio:3.6.0")
    implementation("com.annimon:stream:1.2.2")
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.activity:activity-compose:1.8.1")
}