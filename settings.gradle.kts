pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
    }
}

rootProject.name = "DiTV"

include(":core:data")
include(":core:util")
include(":core:designsystem")
include(":tv")
include(":mobile")
include(":ijkplayer-java")
include(":allinone")

val mediaSettingsFile = file("../media/core_settings.gradle")
if (mediaSettingsFile.exists()) {
    (gradle as ExtensionAware).extra["androidxMediaModulePrefix"] = "media3:"
    apply(from = mediaSettingsFile)
}

// TBS(X5 内核) 功能已由 tv/libs/tbs_sdk.jar 通过 fileTree 引入，无需 :tbsx5 外部模块。
// 原 include(":tbsx5") + projectDir("../YYKM/tbsx5") 指向的目录已不存在，故注释掉以消除悬空引用隐患。
// include(":tbsx5")
// project(":tbsx5").projectDir = file("../YYKM/tbsx5")