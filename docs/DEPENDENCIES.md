# DEPENDENCIES — everything FocusLauncher needs

The AI must add **only** what is listed here. Anything new needs the owner's OK first, and then gets added to this file.
**Versions are not fixed here.** In Phase 0 the AI picks the newest *stable* versions that work together, writes them into `gradle/libs.versions.toml`, and copies them into the "Chosen versions" table at the bottom.

## 1. Tools on the laptop (see SETUP.md)
| Tool | Why |
|---|---|
| JDK 21 (`java-21-openjdk-devel`) | Runs Gradle and the Android build |
| Android SDK command-line tools (`sdkmanager`) | Installs the Android pieces below |
| SDK `platform-tools` | `adb`: talks to the phone |
| SDK `platforms;android-NN` (newest) | compileSdk / targetSdk |
| SDK `build-tools;NN.x.x` | Packages the app |
| Gradle wrapper (`./gradlew`) | Builds the app; made once in Phase 0 |
| Git | Saves versions (undo button) |

## 2. Gradle plugins
| Plugin | Why |
|---|---|
| Android Gradle Plugin (`com.android.application`) | Builds Android apps |
| Kotlin Android (`org.jetbrains.kotlin.android`) | Kotlin support |
| Kotlin Compose compiler (`org.jetbrains.kotlin.plugin.compose`) | Required for Jetpack Compose |
| KSP (`com.google.devtools.ksp`) | Generates Room database code |

## 3. Libraries (AndroidX / Kotlin)
| Library | Used for | From phase |
|---|---|---|
| `androidx.core:core-ktx` | Kotlin helpers (icon → bitmap, etc.) | 0 |
| `androidx.activity:activity-compose` | Hosts Compose in MainActivity | 0 |
| Compose BOM (`androidx.compose:compose-bom`) | Keeps all Compose versions matched | 0 |
| `androidx.compose.ui:ui`, `ui-graphics`, `ui-tooling-preview` | Drawing screens | 0 |
| `androidx.compose.foundation:foundation` | Swipe pages (`HorizontalPager` / `VerticalPager`), grids, gestures | 0 |
| `androidx.compose.material3:material3` | Buttons, dialogs, switches, segmented controls | 0 |
| `androidx.lifecycle:lifecycle-runtime-ktx` | Lifecycle-aware code | 0 |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | ViewModels in screens | 1 |
| `androidx.lifecycle:lifecycle-runtime-compose` | `collectAsStateWithLifecycle` | 1 |
| `androidx.navigation:navigation-compose` | Moving between settings screens | 4 |
| `androidx.datastore:datastore-preferences` | Saving settings | 4 |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` | Timers, background work | 1 |
| `androidx.room:room-runtime`, `room-ktx`, `room-compiler` (via KSP) | Usage-limit cooldown records | 8 |
| Debug only: `androidx.compose.ui:ui-tooling` | Previews / inspection | 0 |
| `junit:junit` 4.13.2 (**test-only**, `testImplementation`) | JVM unit tests for the block-window maths. **NOT YET APPROVED by the owner** (see "Pending owner approval" below) | re-review |

## 4. Not libraries, but bundled files
| Item | Where | Note |
|---|---|---|
| **Inter** font (Light 300, Thin 100, Regular 400, Medium 500) | `app/src/main/res/font/` | Free (SIL Open Font License), downloaded once from Google Fonts. No internet needed at runtime |
| UI icons (search, lock, back, share, gear …) | `app/src/main/res/drawable/` as vector XML | Copy only the needed Material Symbols (Outlined, weight 300). **Don't** add the huge `material-icons-extended` library |

## 5. Built into Android (no library needed)
Greyscale icons (`ColorMatrix` saturation 0) · app list (`PackageManager`/`LauncherApps`) · screen time (`UsageStatsManager`) · blocking (`AccessibilityService`) · exact alarms (`AlarmManager`) · timer service (foreground `Service`) · boot restore (`BroadcastReceiver`) · uninstall protection (`DeviceAdminReceiver`) · widgets (`AppWidgetHost`).

## 6. Manifest permissions
| Permission | Why | Phase |
|---|---|---|
| `QUERY_ALL_PACKAGES` *or* a `<queries>` block for launcher apps | See installed apps (prefer `<queries>`) | 3 |
| `PACKAGE_USAGE_STATS` | Screen time (user grants "Usage access") | 6 |
| `POST_NOTIFICATIONS` | Timer notification | 5 |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` | Timer / limit countdown | 5 |
| `USE_EXACT_ALARM` | Block start/end on time; focus-timer end alarm | 9 |
| `RECEIVE_BOOT_COMPLETED` | Restore after restart | 10 |
| `BIND_ACCESSIBILITY_SERVICE` (on the service) | Blocking | 7 |
| `BIND_DEVICE_ADMIN` (on the receiver) | Uninstall protection | 11 |
| **Never:** `INTERNET` | The app is fully offline | — |

## 7. Explicitly NOT used
Hilt/Koin (dependency injection), Retrofit/OkHttp (internet), Firebase/analytics, Coil/Glide (image loading: icons come straight from Android), XML layouts (Compose only), `material-icons-extended`.

## Pending owner approval (added without an OK; must be decided by the owner)
| Item | Where it is used | Status |
|---|---|---|
| `junit:junit` 4.13.2 (test-only) | `app/build.gradle.kts`, `gradle/libs.versions.toml`, `BlockWindowsTest.kt` | Added in review round 1 without the owner's OK. Owner decides: approve or remove. |
| Focus-timer end vibration | `FocusTimerService.kt` (`VibratorManager`) | Needs `VIBRATE`, which was **removed** from the manifest (no approval). The call is guarded, so without the permission there is no vibration, only the sound and notification. Owner decides: approve `VIBRATE` (one line in the manifest) or keep it silent. |

## Chosen versions (filled in by the AI in Phase 0)
| Item | Version |
|---|---|
| compileSdk / targetSdk | 37.2 / 37 |
| AGP | 9.5.3 |
| Kotlin | 2.4.21 |
| Compose BOM | 2026.12.00 (Compose 1.13.x) |
| KSP | 2.3.15 |
| Room | 2.8.5 |
| DataStore Preferences | 1.1.7 |
| core-ktx | 1.15.0 |
| activity-compose | 1.9.3 |
| lifecycle-* | 2.8.7 |
| navigation-compose | 2.8.9 |
| kotlinx-coroutines-android | 1.10.2 |
| Gradle wrapper | 9.9.3 |
| JDK (build machine) | Temurin 21.0.13 (full JDK; the system one had no javac) |
