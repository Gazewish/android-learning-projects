plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.lab.jsontomcat"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.lab.jsontomcat"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
}
