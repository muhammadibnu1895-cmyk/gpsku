plugins { id("com.android.application") version "8.9.2"; id("org.jetbrains.kotlin.android") version "2.1.20" }
android {
 val keyPath=System.getenv("GPSKU_KEYSTORE")
 if(!keyPath.isNullOrBlank()){
 signingConfigs.create("production"){
 storeFile=file(keyPath);storePassword=System.getenv("GPSKU_STORE_PASSWORD");keyAlias=System.getenv("GPSKU_KEY_ALIAS");keyPassword=System.getenv("GPSKU_KEY_PASSWORD")
 }
 buildTypes.getByName("release").signingConfig=signingConfigs.getByName("production")
 }
 namespace = "com.gpsku.android"; compileSdk = 35
compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
defaultConfig { applicationId = "com.gpsku.android"; minSdk = 26; targetSdk = 35; versionCode = 3; versionName = "2.0.1" }
}
kotlin { jvmToolchain(17) }

dependencies { implementation("androidx.core:core:1.15.0"); testImplementation("junit:junit:4.13.2"); implementation("org.osmdroid:osmdroid-android:6.1.20") }
