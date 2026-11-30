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
        mavenLocal()
        google()
        mavenCentral()
        if (!System.getenv("GPR_USER").isNullOrEmpty() && !System.getenv("GPR_TOKEN").isNullOrEmpty()) {
            maven {
                name = "GithubPackages"
                url = uri("https://maven.pkg.github.com/mapconductor/android-sdk")
                credentials {
                    username = System.getenv("GPR_USER") ?: ""
                    password = System.getenv("GPR_TOKEN") ?: ""
                }
            }
        }
        // HERE SDK は HERE の Artifactory で配られている（要認証）。認証情報は
        // ~/.gradle/gradle.properties の HERESDKArtifactoryUsername / Password ──
        // HERE のガイドと同じ名前。無ければ従来どおり libs/ の .aar を使う
        // （build.gradle.kts の hereSdk を参照）。
        val hereUser = providers.gradleProperty("HERESDKArtifactoryUsername").orNull
        val herePassword = providers.gradleProperty("HERESDKArtifactoryPassword").orNull
        if (!hereUser.isNullOrEmpty() && !herePassword.isNullOrEmpty()) {
            maven {
                name = "HERE_SDK_Artifactory_Repository"
                url = uri("https://repo.platform.here.com/artifactory/here-sdk-android")
                credentials {
                    username = hereUser
                    password = herePassword
                }
                content { includeGroup("com.here.here-sdk.java.bundles") }
            }
        }
        flatDir {
            dirs(rootDir.resolve("libs"))
        }
        if (!System.getenv("GPR_USER").isNullOrEmpty() || !System.getenv("GITHUB_ACTOR").isNullOrEmpty()) {
            maven {
                name = "GithubPackages-core"
                url = uri("https://maven.pkg.github.com/MapConductor/android-sdk-core")
                credentials {
                    username = System.getenv("GPR_USER") ?: System.getenv("GITHUB_ACTOR") ?: ""
                    password = System.getenv("GPR_TOKEN") ?: System.getenv("GITHUB_TOKEN") ?: ""
                }
            }
        }
    }
}

rootProject.name = "android-for-here"
include(":sample-app")
