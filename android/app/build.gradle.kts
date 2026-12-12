plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.happyloader.host"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.davilucca.happyloader"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.1"

        ndk {
            abiFilters += "arm64-v8a"
        }

        externalNativeBuild {
            cmake {
                cppFlags += listOf("-std=c++17")
                arguments += listOf("-DHAPPY_BUILD_TESTS=OFF")
            }
        }
    }

    externalNativeBuild {
        cmake {
            // Reuses the repository's root CMake project and its happy_core target.
            path = file("../../CMakeLists.txt")
            version = "3.22.1"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
