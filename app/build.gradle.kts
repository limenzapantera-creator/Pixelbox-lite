import java.util.Base64

plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android { namespace = "com.pixelboxlite"; compileSdk = 35
 defaultConfig { applicationId = "com.pixelboxlite"; minSdk = 23; targetSdk = 35; versionCode = 1; versionName = "0.1.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
 buildFeatures { compose = true }
 buildTypes {
  release {
   isMinifyEnabled = true
   isShrinkResources = true
   proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
  }
 }
}
tasks.register("decodeLauncherIcon") {
    val source = file("src/main/icon/pixelbox-icon.b64")
    val output = file("src/main/res/drawable-nodpi/pixelbox_launcher.png")
    outputs.file(output)
    doLast {
        output.parentFile.mkdirs()
        output.writeBytes(Base64.getDecoder().decode(source.readText().trim()))
    }
}
tasks.named("preBuild").configure { dependsOn("decodeLauncherIcon") }
dependencies {
 val bom = platform("androidx.compose:compose-bom:2025.01.00")
 implementation(bom)
 implementation("androidx.core:core-ktx:1.15.0")
 implementation("androidx.activity:activity-compose:1.10.0")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 implementation("com.google.zxing:core:3.5.3")
 implementation("androidx.documentfile:documentfile:1.0.1")
 implementation("androidx.media3:media3-exoplayer:1.9.0")
 implementation("androidx.media3:media3-ui:1.9.0")
 implementation("androidx.media3:media3-transformer:1.9.0")
 implementation("androidx.media3:media3-effect:1.9.0")
 implementation("com.google.mlkit:translate:17.0.3")
 debugImplementation("androidx.compose.ui:ui-tooling")
 testImplementation("junit:junit:4.13.2")
}