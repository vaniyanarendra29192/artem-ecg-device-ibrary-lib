plugins {
    id("com.android.library")
}

android {
    namespace = "com.artem.artemecgdevice"
    compileSdk = 34

    defaultConfig {
        minSdk = 29
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        version = "1.0.1"
        multiDexEnabled = true
        setProperty("archivesBaseName", "com_artem_device_library:"+version)
        buildConfigField("String","LIBRARY_VERSION", "\""+version.toString()+"\"")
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
        buildConfig = true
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
    implementation("androidx.core:core-ktx:1.12.0")
    implementation(files("libs/commons-codec-1.10.jar"))
    implementation("androidx.multidex:multidex:2.0.1")
}