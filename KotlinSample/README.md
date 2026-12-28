# ADwhale Mediation SDK - Kotlin 샘플

ADwhale Mediation SDK **2.7.13** 연동 예시를 Kotlin(View 기반)으로 작성한 샘플 앱입니다.

## 요구 사항

| 항목 | 값 |
|---|---|
| minSdk | 24 |
| compileSdk / targetSdk | 35 |
| Java / Kotlin | sourceCompatibility / targetCompatibility 11, jvmTarget 11 |
| Kotlin Gradle Plugin | 2.2.21 |
| 빌드 JDK | 17 (Android Studio 내장 JDK 권장) |
| Android Gradle Plugin | 8.1.0 |
| Gradle | 8.0.2 |

> AdMob 어댑터(`admob-sdk` 25.4.0.3)를 쓰는 Kotlin 앱은 Kotlin Gradle 플러그인 **2.2.0 이상**이 필요합니다. 그보다 낮으면 `Module was compiled with an incompatible version of Kotlin` 오류로 빌드가 실패합니다.

## 의존성 (2.7.13 기준)

### 저장소 (`build.gradle`, 프로젝트 수준)

```groovy
allprojects {
    repositories {
        google()
        mavenCentral()
        // AdWhale SDK
        maven { url 'https://dev-adwhale.github.io/adwhale-sdk-android-maven/maven-repo' }
        // Cauly SDK
        maven { url 'https://cauly.github.io/cauly-sdk-android-maven/maven-repo' }
        // Admize SDK
        maven { url 'https://cauly.github.io/admize-sdk-android-maven/maven-repo' }
        // AdFit SDK
        maven { url 'https://devrepo.kakao.com/nexus/content/groups/public/' }
        // PointClick SDK (오퍼월을 쓰는 경우)
        maven {
            url 'https://pointclicksdk.github.io/pointclick-sdk-android-maven/maven-repo'
            content { includeGroup 'kr.co.pointclick.sdk.offerwall' }
        }
        // PointClick SDK가 사용하는 라이브러리 (오퍼월을 쓰는 경우)
        maven {
            url 'https://jitpack.io'
            content { includeGroup 'com.github.hannesa2' }
        }
    }
}
```

오퍼월(PointClick 어댑터)을 쓰는 경우 PointClick 저장소와 jitpack 저장소가 모두 필요합니다. 하나라도 빠지면 의존성을 찾지 못해 빌드가 실패합니다.

### 라이브러리 (`app/build.gradle`)

| 구분 | 라이브러리 | 버전 |
|---|---|---|
| 기본 | `net.adwhale.sdk.mediation:adwhale-mediation-sdk` | 2.7.13 |
| 기본 | `net.adwhale.sdk.cauly.adapter:cauly-sdk` | 3.5.47.5 |
| 옵션(제외 가능) | `net.adwhale.sdk.admize.adapter:admize-sdk` | 1.0.10.2 |
| 옵션(제외 가능) | `net.adwhale.sdk.adfit.adapter:adfit-sdk` | 3.21.17.10 |
| 옵션(제외 가능) | `net.adwhale.sdk.admob.adapter:admob-sdk` | 25.4.0.3 |
| 옵션(제외 가능) | `net.adwhale.sdk.levelplay.adapter:levelplay-sdk` | 8.12.0.10 |
| 옵션(오퍼월, 제외 가능) | `net.adwhale.sdk.pointclick.adapter:pointclick-sdk` | 1.1.18.0 |

```groovy
dependencies {
    implementation 'net.adwhale.sdk.mediation:adwhale-mediation-sdk:2.7.13'
    implementation 'net.adwhale.sdk.cauly.adapter:cauly-sdk:3.5.47.5'
    implementation 'net.adwhale.sdk.admize.adapter:admize-sdk:1.0.10.2'
    implementation 'net.adwhale.sdk.adfit.adapter:adfit-sdk:3.21.17.10'
    implementation 'net.adwhale.sdk.admob.adapter:admob-sdk:25.4.0.3'
    implementation 'net.adwhale.sdk.levelplay.adapter:levelplay-sdk:8.12.0.10'
    implementation 'net.adwhale.sdk.pointclick.adapter:pointclick-sdk:1.1.18.0' // 오퍼월

    // 앱 오프닝 광고에서 ProcessLifecycleOwner 사용 시 필요
    implementation 'androidx.lifecycle:lifecycle-process:2.6.2'
}
```

## Manifest 설정

`app/src/main/AndroidManifest.xml`의 `<application>` 안에 다음 메타데이터를 넣습니다.

```xml
<meta-data
    android:name="net.adwhale.sdk.mediation.PUBLISHER_UID"
    android:value="@string/publisher_uid" />
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="@string/admob_app_id" />
```

| 키 | 값 |
|---|---|
| `net.adwhale.sdk.mediation.PUBLISHER_UID` | ADwhale에서 발급한 매체 키 |
| `com.google.android.gms.ads.APPLICATION_ID` | Google AdMob에서 발급한 앱 ID |

## 샘플 실행 방법

1. Android Studio에서 `KotlinSample` 폴더를 프로젝트로 엽니다.
2. `app/src/main/res/values/strings.xml`의 값을 발급받은 키로 바꿉니다.
   - `publisher_uid`, `admob_app_id`
   - 지면 ID: `banner32050_placementUid`, `banner320100_placementUid`, `banner300250_placementUid`, `banner250250_placementUid`, `interstitial_placementUid`, `reward_placementUid`, `native_placement_uid`, `app_open_placement_uid`, `exit_popup_placement_uid`, `transition_popup_placement_uid`, `offerwall_placement_uid`
3. Gradle Sync 후 `app`을 실행합니다. 첫 화면에서 광고 유형별 버튼으로 각 예시 화면에 들어갑니다.

## 화면별 소스

경로는 `app/src/main/java/kr/co/adwhale/sample/` 기준입니다.

| 광고 유형 | 소스 | 레이아웃 |
|---|---|---|
| SDK 초기화 / 종료 팝업 | `SampleMainActivity.kt` | `activity_sample_main.xml` |
| 배너 (코드) | `banner/ProgrammaticBannerMainActivity.kt` | `activity_programmatic_banner_main.xml` |
| 배너 (XML) | `banner/XmlBannerMainActivity.kt` | `activity_xml_banner_main.xml` |
| 전면 | `interstitial/ProgrammaticInterstitialMainActivity.kt` | `activity_programmatic_interstitial_main.xml` |
| 보상형 | `reward/ProgrammaticRewardAdMainActivity.kt` | `activity_programmatic_reward_ad_main.xml` |
| 앱 오프닝 | `appopen/ProgrammaticAppOpenMainActivity.kt` | `activity_programmatic_app_open_main.xml` |
| 네이티브 (커스텀 바인딩) | `nativead/ProgrammaticCustomBindingNativeMainActivity.kt` | `activity_programmatic_custom_binding_native_main.xml`, `custom_native_ad_layout.xml` |
| 네이티브 (템플릿 바인딩) | `nativead/ProgrammaticTemplateBindingNativeMainActivity.kt` | `activity_programmatic_template_binding_native_main.xml` |
| 네이티브 (스타일 템플릿 바인딩) | `nativead/StyledTemplateBindingNativeMainActivity.kt` | `activity_styled_template_binding_native_main.xml` |
| 전환 팝업 | `transition/TransitionTestMainActivity.kt` | `activity_transition_test_main.xml` |
| 오퍼월 | `offerwall/OfferwallMainActivity.kt` | `activity_offerwall_main.xml` |

오퍼월은 로드 단계 없이 `showOfferwall()` 한 번으로 열고, 사용자 ID(`setUserId`)가 필수입니다(비어 있으면 `1006`). 사용자 ID 조건, 실패 코드, 매니페스트에 합쳐지는 항목은 [가이드의 오퍼월 페이지](https://adwhale.gitbook.io/adwhale-mediation-sdk/android/readme/4./offerwall)를 참고하세요.

## ProGuard / 릴리스 빌드

- 샘플은 `minifyEnabled false`이지만, 매체 앱에서 난독화(`minifyEnabled true`)를 켠다면 `app/proguard-rules.pro`의 AdWhale 블록을 매체 앱의 `proguard-rules.pro`에 복사합니다.
  - `AdWhale Mediation SDK` 블록은 필수입니다.
  - 어댑터 블록(Cauly, Admize, AdFit, Admob, LevelPlay, PointClick)은 사용하는 어댑터에 해당하는 것만 복사합니다.
  - `AdManager Adapter SDK` 블록은 Admob 어댑터(`admob-sdk`)에 포함된 클래스용이므로, Admob 어댑터를 쓰면 `Admob Adapter SDK` 블록과 함께 복사합니다.
  - LevelPlay 미디에이션의 하위 네트워크(AppLovin, InMobi, Liftoff, Mintegral, Pangle, Unity 등)를 쓰는 경우 네트워크별 ProGuard 규칙이 추가로 필요합니다. 이 샘플에는 포함되어 있지 않으므로 ADwhale Mediation SDK 가이드에서 해당 네트워크를 선택해 생성된 블록을 사용합니다.
  - Admob 미디에이션으로 **Pangle**을 쓰는 경우 아래 규칙을 추가합니다. Android Gradle Plugin 9.5 이상에서는 없으면 R8 빌드가 실패하고, 그 미만에서는 넣어도 문제없습니다.

    ```proguard
    -dontwarn com.android.billingclient.api.**
    -dontwarn com.android.installreferrer.api.**
    -dontwarn com.bytedance.sdk.openadsdk.core.model.NetExtParams$RenderType
    -dontwarn com.bytedance.sdk.openadsdk.core.settings.TTSdkSettings$FETCH_REQUEST_SOURCE
    ```
- `shrinkResources true`를 쓰면 광고 SDK가 이름으로 찾는 리소스가 제거될 수 있으므로, `app/src/main/res/raw/keep.xml`에 아래 표에서 해당하는 항목을 넣습니다. (샘플은 리소스 축소를 쓰지 않습니다.)

  | 사용 조건 | `tools:keep` 항목 |
  |---|---|
  | Cauly 앱 종료 광고 | `@drawable/btn_left_*,@drawable/btn_right_*` |
  | Admob/LevelPlay 미디에이션의 Pangle | `@drawable/tt_*,@string/tt_*,@layout/tt_*,@anim/tt_*,@color/tt_*,@style/tt_*,@id/tt_*,@dimen/tt_*` |
  | Admob/LevelPlay 미디에이션의 Mintegral | `@layout/mbridge_*,@drawable/mbridge_*,@anim/mbridge_*,@color/mbridge_*,@string/mbridge_*,@dimen/mbridge_*,@style/mbridge_*,@id/mbridge_*` |

  예) Cauly 앱 종료 광고를 쓰는 경우:

  ```xml
  <!-- 이미 keep.xml 이 있다면 tools:keep 값에 항목을 쉼표(,)로 이어 추가합니다.
       추가·변경 후에는 반드시 clean 빌드하세요. -->
  <resources xmlns:tools="http://schemas.android.com/tools"
      tools:keep="@drawable/btn_left_*,@drawable/btn_right_*" />
  ```
