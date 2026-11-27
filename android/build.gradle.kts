allprojects {
    repositories {
        maven(url = uri("https://maven.aliyun.com/repository/google"))
        maven(url = uri("https://maven.aliyun.com/repository/public"))
        maven(url = uri("https://maven.aliyun.com/repository/central"))
        maven(url = uri("https://maven.aliyun.com/repository/gradle-plugin"))
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory =
    rootProject.layout.buildDirectory
        .dir("../../build")
        .get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}

// اجبار compileSdk=36 برای پلاگین‌ها (بدون afterEvaluate مشکل‌دار)
subprojects {
    pluginManager.withPlugin("com.android.library") {
        extensions.findByName("android")?.let { androidExt ->
            try {
                val m = androidExt.javaClass.methods.firstOrNull {
                    it.name == "setCompileSdk" && it.parameterTypes.size == 1
                } ?: androidExt.javaClass.methods.firstOrNull {
                    it.name == "setCompileSdkVersion" && it.parameterTypes.size == 1
                }
                m?.let {
                    if (it.parameterTypes[0] == String::class.java) {
                        it.invoke(androidExt, "android-36")
                    } else {
                        it.invoke(androidExt, 36)
                    }
                    logger.lifecycle("Forced compileSdk 36 on :${project.name}")
                }
            } catch (e: Exception) {
                logger.warn("compileSdk force failed on :${project.name}: ${e.message}")
            }
        }
    }
    pluginManager.withPlugin("com.android.application") {
        extensions.findByName("android")?.let { androidExt ->
            try {
                val m = androidExt.javaClass.methods.firstOrNull {
                    it.name == "setCompileSdk" && it.parameterTypes.size == 1
                } ?: androidExt.javaClass.methods.firstOrNull {
                    it.name == "setCompileSdkVersion" && it.parameterTypes.size == 1
                }
                m?.let {
                    if (it.parameterTypes[0] == String::class.java) {
                        it.invoke(androidExt, "android-36")
                    } else {
                        it.invoke(androidExt, 36)
                    }
                }
            } catch (_: Exception) { }
        }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}