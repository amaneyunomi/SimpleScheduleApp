import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.legacy.kapt)
}

// 发布签名的密钥路径与密码：只在 local.properties 中配置（已 gitignore，不会进仓库）
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.example.simpleschedule"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.seekai.simpleschedule"
        minSdk = 24
        targetSdk = 37
        versionCode = 25
        versionName = "3.0.4.261231"


        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // 发布签名：优先从 local.properties 读取（已 gitignore），CI 环境支持回退读取环境变量
    signingConfigs {
        create("release") {
            val storePath = localProps.getProperty("RELEASE_STORE_FILE")
                ?: System.getenv("RELEASE_STORE_FILE")
                ?: "release.jks"
            storeFile = rootProject.file(storePath)
            storePassword = localProps.getProperty("RELEASE_STORE_PASSWORD")
                ?: System.getenv("RELEASE_STORE_PASSWORD")
            keyAlias = localProps.getProperty("RELEASE_KEY_ALIAS")
                ?: System.getenv("RELEASE_KEY_ALIAS")
            keyPassword = localProps.getProperty("RELEASE_KEY_PASSWORD")
                ?: System.getenv("RELEASE_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            // 仅当 keystore 文件存在且配置了签名密码时才启用签名，避免未配置密钥时构建直接失败
            val storePath = localProps.getProperty("RELEASE_STORE_FILE")
                ?: System.getenv("RELEASE_STORE_FILE")
                ?: "release.jks"
            val releaseStore = rootProject.file(storePath)
            val hasStorePassword = !(
                localProps.getProperty("RELEASE_STORE_PASSWORD")
                    ?: System.getenv("RELEASE_STORE_PASSWORD")
                ).isNullOrBlank()
            if (releaseStore.exists() && hasStorePassword) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                logger.warn("[signing] 未找到完整签名配置（${releaseStore.path}），release 包将不签名。")
            }
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)

    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
    // 校验通知 extras 中确实写入了 miui.focus.param（需要真实的 Notification/NotificationCompat 实现）
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    implementation("net.sourceforge.jexcelapi:jxl:2.6.12")
    // Room 数据库
    val room_version = "2.8.5"
    implementation("androidx.room:room-runtime:$room_version")
    implementation("androidx.room:room-ktx:$room_version")
    kapt("androidx.room:room-compiler:$room_version")

    // Compose 状态与扩展图标
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.compose.material:material-icons-extended")

    // Glance 桌面小组件
    implementation("androidx.glance:glance-appwidget:1.1.0")
    implementation("androidx.glance:glance-material3:1.1.0")

    // HTML 解析库 Jsoup
    implementation("org.jsoup:jsoup:1.18.1")

    // SMB 支持
    implementation("com.hierynomus:smbj:0.13.0")

    // Miuix UI（小米风格组件库），可在全局配置中与 MD3E 切换
    implementation("top.yukonga.miuix.kmp:miuix-ui-android:0.9.0")
    implementation("top.yukonga.miuix.kmp:miuix-preference-android:0.9.0")
    // Miuix 官方模糊/背景采样库（RuntimeShader，需 API 33；低于 33 的设备运行时自动降级）
    implementation("top.yukonga.miuix.kmp:miuix-blur-android:0.9.0")
}