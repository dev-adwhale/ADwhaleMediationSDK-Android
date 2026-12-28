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

        // Adwhale Mediation
        maven(url = "https://dev-adwhale.github.io/adwhale-sdk-android-maven/maven-repo") {
        }
        // Cauly SDK Repository
        maven(url = "https://cauly.github.io/admize-sdk-android-maven/maven-repo") {
        }
        // Admize SDK Repository
        maven(url = "https://cauly.github.io/cauly-sdk-android-maven/maven-repo") {
        }
        // Kakao
        maven(url = "https://devrepo.kakao.com/nexus/content/groups/public/") {
        }
        // PointClick SDK Repository (오퍼월을 쓰는 경우)
        maven(url = "https://pointclicksdk.github.io/pointclick-sdk-android-maven/maven-repo") {
            content { includeGroup("kr.co.pointclick.sdk.offerwall") }
        }
        // PointClick SDK가 사용하는 라이브러리 저장소 (오퍼월을 쓰는 경우)
        maven(url = "https://jitpack.io") {
            content { includeGroup("com.github.hannesa2") }
        }
    }
}

rootProject.name = "ADWHALE-MEDIATION-ANDROID-SAMPLE"
include(":app")
 