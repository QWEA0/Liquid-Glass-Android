import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// 签名配置从 keystore.properties 读取（该文件不入库）。
// 文件缺失时 release 构建保持未签名，保证他人克隆后仍能编译。
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
}

android {
    // 库代码已拆分到 :liquidglass 模块（com.example.liquidglass），
    // demo 使用独立命名空间避免 R 类冲突；applicationId 保持不变
    namespace = "com.example.liquidglass.demo"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.example.liquidglass"
        minSdk = 24
        targetSdk = 35
        versionCode = 211
        versionName = "2.0.11"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // 混淆暂不开启：AGSL 着色器与 JNI 符号需要额外 keep 规则，
            // 而 demo 包只有 7 MB，收益不值这个风险
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

androidComponents {
    // 产物直接命名为可分发的文件名，省去发布前手动改名
    onVariants { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set(output.versionName.map { version ->
                "LiquidGlass-demo-$version-${variant.name}.apk"
            })
        }
    }
}

dependencies {

    implementation(project(":liquidglass"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    // 小部件场景的翻页背景 + LiquidGlassTabLayoutMediator（库里对 viewpager2 是 compileOnly）
    implementation(libs.androidx.viewpager2)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
