plugins { id("com.android.application") version "8.9.2"; id("org.jetbrains.kotlin.android") version "2.1.20" }
android { namespace = "com.gpsku.android"; compileSdk = 35
compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
defaultConfig { applicationId = "com.gpsku.android"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0.0" }
}
kotlin { jvmToolchain(17) }

dependencies { testImplementation("junit:junit:4.13.2"); implementation("org.osmdroid:osmdroid-android:6.1.20") }
