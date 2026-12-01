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

// اجبار compileSdk=37 برای پلاگین‌ها (بدون afterEvaluate و بدون evaluationDependsOn)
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
                        it.invoke(androidExt, "android-37")
                    } else {
                        it.invoke(androidExt, 37)
                    }
                    logger.lifecycle("Forced compileSdk 37 on :${project.name}")
                }
            } catch (e: Exception) {
                logger.warn("compileSdk force failed on :${project.name}: ${e.message}")
            }
        }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}