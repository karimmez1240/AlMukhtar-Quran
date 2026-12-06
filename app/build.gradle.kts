import java.util.Properties

/*
 * Created By nedaluof  6/13/2020.
 * Updated By nedaluof  6/16/2024.
 */
plugins {
  alias(libs.plugins.com.android.application)
  alias(libs.plugins.ksp)
  alias(libs.plugins.hilt)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.parcelize)
}

android {
  signingConfigs {
    create("release") {
      val envStorePath = System.getenv("SIGNING_STORE_FILE")
      val envAlias = System.getenv("SIGNING_KEY_ALIAS")
      val envKeyPass = System.getenv("SIGNING_KEY_PASSWORD")
      val envStorePass = System.getenv("SIGNING_STORE_PASSWORD")

      if (!envStorePath.isNullOrBlank() && !envAlias.isNullOrBlank() && !envKeyPass.isNullOrBlank() && !envStorePass.isNullOrBlank()) {
        storeFile = file(envStorePath)
        keyAlias = envAlias
        keyPassword = envKeyPass
        storePassword = envStorePass
      } else {
        val localPropsFile = rootProject.file("local.properties")
        if (localPropsFile.exists()) {
          val properties = Properties().apply {
            load(localPropsFile.inputStream())
          }
          val alias = properties.getProperty("signing.keyAlias")
          val keyPass = properties.getProperty("signing.keyPassword")
          val storePath = properties.getProperty("signing.storeFile")
          val storePass = properties.getProperty("signing.storePassword")
          if (!alias.isNullOrBlank() && !keyPass.isNullOrBlank() && !storePath.isNullOrBlank() && !storePass.isNullOrBlank()) {
            keyAlias = alias
            keyPassword = keyPass
            storeFile = file(storePath)
            storePassword = storePass
          }
        }
      }
    }
  }
  bundle {
    language {
      enableSplit = false
    }
  }

  namespace = "com.nedaluof.qurany"
  compileSdk = Integer.valueOf(libs.versions.compile.sdk.get())

  defaultConfig {
    applicationId = "com.almukhtar.quran"
    minSdk = Integer.valueOf(libs.versions.min.sdk.get())
    targetSdk = Integer.valueOf(libs.versions.compile.sdk.get())
    versionCode = Integer.valueOf(libs.versions.version.code.get())
    versionName = libs.versions.version.name.get()
    val nasheedApiKey = System.getenv("NASHEED_API_KEY") ?: ""
    buildConfigField("String", "NASHEED_API_KEY", "\"$nasheedApiKey\"")
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  buildTypes {
    getByName("debug") {
      applicationIdSuffix = ".dev"
      isDebuggable = true
    }
    release {
      isMinifyEnabled = true
      //isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      val releaseSigning = signingConfigs.getByName("release")
      signingConfig = if (releaseSigning.storeFile != null) releaseSigning else signingConfigs.getByName("debug")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
  }
  buildFeatures {
    compose = true
    dataBinding = true
    buildConfig = true
  }
}

dependencies {
  /** app **/
  //activity ktx
  implementation(libs.activity.ktx)
  //compose activity
  implementation(libs.compose.activity)
  //app compat
  implementation(libs.androidx.appcompat)
  //core extensions
  implementation(libs.core.ktx)
  //MDC
  implementation(libs.xml.material)
  //Compose
  implementation(platform(libs.compose.bom))
  androidTestImplementation(platform(libs.compose.bom))
  implementation(libs.bundles.compose)
  debugImplementation(libs.compose.ui.tooling.preview)
  androidTestImplementation(libs.compose.ui.test.junit4)
  debugImplementation(libs.compose.ui.test.manifest)
  //hilt navigation compose
  implementation(libs.hilt.navigation.compose)
  //compose nav component
  implementation(libs.compose.navigation)
  //material icons
  implementation(libs.androidx.material.icons.extended)
  //splash api
  implementation(libs.splash.api)
  //media3
  implementation(libs.bundles.media3)
  /**jet-pack Components**/
  //lifecycle
  implementation(libs.bundles.compose.lifecycle)
  //hilt dependencies injection
  implementation(libs.hilt)
  ksp(libs.hilt.compiler)
  /*data*/
  api(project(":data"))
  //Test libs
  testImplementation(libs.junit)
  androidTestImplementation(libs.bundles.test)
  testImplementation(libs.bundles.mockito)
}