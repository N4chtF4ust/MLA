import java.util.Properties
import java.security.MessageDigest

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
}

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { stream ->
            load(stream)
        }
    }
}

android {
    namespace = "com.mla.core"
    compileSdk = 36

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField("String", "SUBDL_API_KEY", "\"${localProperties.getProperty("SUBDL_API_KEY", "")}\"")
        buildConfigField("String", "TRAKT_CLIENT_ID", "\"${localProperties.getProperty("TRAKT_CLIENT_ID", "")}\"")
        buildConfigField("String", "TRAKT_CLIENT_SECRET", "\"${localProperties.getProperty("TRAKT_CLIENT_SECRET", "")}\"")
        buildConfigField("String", "SIMKL_CLIENT_ID", "\"${localProperties.getProperty("SIMKL_CLIENT_ID", "")}\"")
        buildConfigField("String", "TMDB_API_KEY", "\"${localProperties.getProperty("TMDB_API_KEY", "")}\"")
        buildConfigField("String", "FREEKZ_KEY_TOKEN", "\"${localProperties.getProperty("FREEKZ_KEY_TOKEN", "")}\"")
        buildConfigField("String", "SUPABASE_URL", "\"${localProperties.getProperty("SUPABASE_URL", "")}\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"${localProperties.getProperty("SUPABASE_ANON_KEY", "")}\"")
        buildConfigField("String", "GIFT_RECEIPT_PUBLIC_KEY", "\"${localProperties.getProperty("GIFT_RECEIPT_PUBLIC_KEY", "")}\"")
        buildConfigField("String", "GIFT_WORKER_BASE_URL", "\"${localProperties.getProperty("GIFT_WORKER_BASE_URL", "https://euthopiar-gifts.sehgalvansh716.workers.dev")}\"")
        buildConfigField("String", "STATIC_CATALOG_BASE_URL", "\"${localProperties.getProperty("STATIC_CATALOG_BASE_URL", "https://thearcreactorguy.github.io/Euthopiar-Catalogs")}\"")
        buildConfigField("boolean", "IS_SIDELOAD_BUILD", (localProperties.getProperty("IS_SIDELOAD_BUILD", "true").trim().lowercase() == "true").toString())
    }

    buildFeatures {
        buildConfig = true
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = listOf("-Xskip-metadata-version-check")
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.all {
            it.maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(2)
        }
    }
}

dependencies {
    api(files("libs/quickjs-kt.jar"))
    compileOnly(files("libs/lib-nuvio-engine-android-0.1.6.aar"))
    testImplementation(files("libs/lib-nuvio-engine-android-0.1.6.aar"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.jsoup)
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.16.1")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.dylibso.chicory:runtime:1.0.0")
    compileOnly(platform(libs.androidx.compose.bom))
    compileOnly("androidx.compose.runtime:runtime")
    testImplementation("junit:junit:4.13.2")
}

// Pin the bundled native dependencies to the reviewed source archive's SHA-256 values.
val bundledLibraryHashes = mapOf(
    "libs/lib-nuvio-engine-android-0.1.6.aar" to "66b049a3625bfdc39c3b5d25a0af9bbc127c530512617e9f57cd988c019d33d6",
    "libs/quickjs-kt.jar" to "d47a3b2c51c432ab3856a22a0233855d2c05711cc07d340fbb9437bccd2ded43",
    "libs/quickjs-kt-android-1.0.5-nuvio.aar" to "7bbafcaf3c94feac4a329c9861f5ffc1bf470841a28a34c3c305f801cb7948ab",
    "src/main/jniLibs/arm64-v8a/libquickjs.so" to "71c9a016739f1801a0979173a2b2a7ee15ed691ee37fc0201b77eac69a27a004",
    "src/main/jniLibs/armeabi-v7a/libquickjs.so" to "9d64a2ef7398cb731720d438b2faf3356507b6a84d3c1f7328f9702e902f20c8",
    "src/main/jniLibs/x86/libquickjs.so" to "576c30041d2a6def0d8b272b74982a1b22688228d97ac1e8a1176c1b5de83aa5",
    "src/main/jniLibs/x86_64/libquickjs.so" to "96104c4af959349c42d8707d60e9495a7b79b84d55abe53d0c83459aa1425646"
)
val verifyBundledLibraries by tasks.registering {
    inputs.files(bundledLibraryHashes.keys.map { file(it) })
    doLast {
        for ((path, expectedHash) in bundledLibraryHashes) {
            val digest = MessageDigest.getInstance("SHA-256")
            file(path).inputStream().use { stream ->
                val buffer = ByteArray(8192)
                var count = stream.read(buffer)
                while (count != -1) {
                    digest.update(buffer, 0, count)
                    count = stream.read(buffer)
                }
            }
            val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
            check(actualHash == expectedHash) { "Bundled library checksum mismatch: $path" }
        }
    }
}
tasks.named("preBuild") { dependsOn(verifyBundledLibraries) }
