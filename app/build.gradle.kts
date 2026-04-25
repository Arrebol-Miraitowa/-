plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.yourname.smartlockscreen"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.yourname.smartlockscreen"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file("release-keystore.jks")
            storePassword = "android"
            keyAlias = "smartlock"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isMinifyEnabled = false
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
    }
}

// Force Android Plugin to use the correct JDK
System.setProperty("org.gradle.java.home", "C:/Users/zhang/AppData/Local/Programs/Eclipse Adoptium/jdk-17.0.18.8-hotspot")

// Force Android Plugin to use the correct JDK for jlink
tasks.withType<JavaCompile> {
    options.forkOptions.javaHome = file("C:/Users/zhang/AppData/Local/Programs/Eclipse Adoptium/jdk-17.0.18.8-hotspot")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}