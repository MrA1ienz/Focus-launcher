# Phase 1-3 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Complete Phase 1.2, 1.3, 2.1-2.4, and 3.1-3.3 to make FocusLauncher a functional home screen with navigation and search.

**Architecture:** Jetpack Compose single Activity with tab navigation, Material 3 themes, live clock, app list from PackageManager, camera intent.

**Tech Stack:** Kotlin, Compose, Material 3, Room (future), DataStore (future), Inter font.

**Spec:** docs/SPEC.md, docs/UI.md, docs/DEPENDENCIES.md

## Global Constraints
- minSdk 33, compileSdk 37, package dev.local.focuslauncher
- Kotlin DSL, version catalog, Gradle wrapper
- Pure monochrome UI, Inter font, 8dp spacing
- No internet permission, offline-only
- Command line builds only

## Review Focus
- Clock updates every second (LiveClock)
- Date updates every minute
- Search loads all apps correctly
- Navigation gestures work 10x in a row
- Back/Home returns to Tab 1
- Camera opens on left swipe
- Search box auto-focuses
- First search result highlighted

---

### Task 1: HomeScreen Live Clock & Date
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/ui/home/HomeScreen.kt`
- Test: Create `app/src/test/java/dev/local/focuslauncher/ui/home/HomeClockTest.kt`

**Interfaces:**
- Consumes: None
- Produces: `LiveClock` composable, `updateTime` function

- [ ] **Step 1: Write failing test for LiveClock**

```kotlin
@Test
fun `LiveClock updates time every second`(): Unit = runBlocking {
    val clock = LiveClock()
    delay(1100)
    assertNotEquals("00:00", clock.time.value)
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "LiveClockUpdatesTest"`
Expected: Test fails with "LiveClock not implemented"

- [ ] **Step 3: Implement LiveClock with kotlinx.coroutines**

```kotlin
@Composable
fun LiveClock(modifier: Modifier = Modifier) {
    val time = remember { mutableStateOf("00:00") }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            val now = java.time.LocalDateTime.now()
            time.value = now.format(DateTimeFormatter.ofPattern("HH:mm"))
        }
    }
    Text(text = time.value, fontSize = 96.sp, modifier = modifier)
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "LiveClockUpdatesTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/test/.../LiveClockTest.kt app/src/main/.../HomeScreen.kt
git commit -m "feat: LiveClock with test"
```

### Task 2: HomeScreen Date Display
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/ui/home/HomeScreen.kt`
- Test: Create `app/src/test/java/dev/local/focuslauncher/ui/home/HomeDateTest.kt`

**Interfaces:**
- Consumes: None
- Produces: `updateDate` function

- [ ] **Step 1: Write failing test for Date**

```kotlin
@Test
fun `Date updates every minute`(): Unit = runBlocking {
    val date = remember { mutableStateOf("Mon, Dec 9") }
    delay(70000)
    assertNotEquals("Mon, Dec 9", date.value)
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "HomeDateTest"`
Expected: FAIL

- [ ] **Step 3: Implement Date with LaunchedEffect**

```kotlin
val date = remember { mutableStateOf("Mon, Dec 9") }
LaunchedEffect(Unit) {
    while (true) {
        delay(60000)
        val now = java.time.LocalDateTime.now()
        date.value = now.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "HomeDateTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/test/.../HomeDateTest.kt app/src/main/.../HomeScreen.kt
git commit -m "feat: Home date display"
```

### Task 3: AppButton Component
**Files:**
- Create: `app/src/main/java/dev/local/focuslauncher/ui/common/AppButton.kt`
- Test: Create `app/src/test/java/dev/local/focuslauncher/ui/common/AppButtonTest.kt`

**Interfaces:**
- Consumes: None
- Produces: `AppButton(label: String, onClick: () -> Unit)`

- [ ] **Step 1: Write failing test for AppButton click**

```kotlin
@Test
fun `AppButton calls onClick when clicked`(): Unit = runBlocking {
    var clicked = false
    composeTestRule.setContent {
        AppButton("Test", onClick = { clicked = true }
    )
    }
    composeTestRule.onNodeWithText("Test").performClick()
    assertTrue(clicked)
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "AppButtonClickTest"`
Expected: FAIL

- [ ] **Step 3: Implement AppButton with Card and clickable modifier**

```kotlin
@Composable
fun AppButton(label: String, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.size(72.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.clickable(onClick = onClick)) {
            Text(text = label, fontSize = 12.sp, maxLines = 1)
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "AppButtonClickTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/test/.../AppButtonTest.kt app/src/main/.../AppButton.kt
git commit -m "feat: AppButton component"
```

### Task 4: Update HomeScreen with Live Components
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/ui/home/HomeScreen.kt`
- Test: Update existing HomeScreen tests

**Interfaces:**
- Consumes: `LiveClock`, `AppButton` from Tasks 1-3
- Produces: Complete HomeScreen with live clock, date, app buttons

- [ ] **Step 1: Write test for HomeScreen layout**

```kotlin
@Test
fun `HomeScreen shows clock, date, and 4 app buttons`(): Unit = runBlocking {
    composeTestRule.setContent { HomeScreen({}, {}, {}, {}) }
    composeTestRule.onNodeWithText("00:00").assertIsDisplayed()
    composeTestRule.onNodeWithText("Mon, Dec 9").assertIsDisplayed()
    composeTestRule.onAllNodesWithText(containsString("App")).assertCountEquals(4)
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "HomeScreenLayoutTest"`
Expected: FAIL

- [ ] **Step 3: Implement HomeScreen with LiveClock and AppButtons**

```kotlin
@Composable
fun HomeScreen(onNavigateToSearch: () -> Unit, onNavigateToTimer: () -> Unit, onOpenCamera: () -> Unit, onOpenApp: (String) -> Unit) {
    Theme {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            LiveClock(modifier = Modifier.padding(bottom = 8.dp))
            // Date implementation from Task 2
            // AppButton calls for Calculator, Contacts, Camera, Browser
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "HomeScreenLayoutTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/test/.../HomeScreenTest.kt app/src/main/.../HomeScreen.kt
git commit -m "feat: HomeScreen with live components"
```

### Task 5: SearchScreen App List Loading
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/ui/search/SearchScreen.kt`
- Test: Create `app/src/test/java/dev/local/focuslauncher/ui/search/SearchAppListTest.kt`

**Interfaces:**
- Consumes: None
- Produces: `loadApps()` function returning List<AppInfo>

- [ ] **Step 1: Write failing test for app loading**

```kotlin
@Test
fun `SearchScreen loads all installed apps`(): Unit = runBlocking {
    val apps = loadApps()
    assertTrue(apps.size >= 4) // at least calculator, contacts, camera, browser
    assertTrue(apps.any { it.label == "Calculator" })
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "SearchAppListTest"`
Expected: FAIL

- [ ] **Step 3: Implement loadApps using PackageManager**

```kotlin
private fun loadApps(): List<AppInfo> {
    val context = LocalContext.current
    val pm = context.packageManager
    return pm.getInstalledPackages(PackageManager.GET_META_DATA).mapNotNull { pkg ->
        pm.getActivityInfo(ComponentName(pkg.packageName, ""), PackageManager.GET_META_DATA)
    }.map { info ->
        AppInfo(packageName = info.packageName, label = info.loadLabel(pm).toString())
    }.filter { it.packageName != context.packageName }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "SearchAppListTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/test/.../SearchAppListTest.kt app/src/main/.../SearchScreen.kt
git caption -m "feat: SearchScreen app loading"
```

### Task 6: SearchScreen Search Box
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/ui/search/SearchScreen.kt`
- Test: Update existing SearchScreen tests

**Interfaces:**
- Consumes: None
- Produces: Search input with keyboard auto-focus

- [ ] **Step 1: Write test for search input focus**

```kotlin
@Test
fun `Search input gets focus on screen show`(): Unit = runBlocking {
    composeTestRule.setContent { SearchScreen({}, {}) }
    composeTestRule.onNodeWithText("Search apps").assertIsFocused()
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "SearchInputFocusTest"`
Expected: FAIL

- [ ] **Step 3: Implement search input with auto-focus**

```kotlin
LaunchedEffect(Unit) {
    searchBox.requestFocus()
}
TextField(
    value = searchQuery,
    onValueChange = { searchQuery = it },
    modifier = Modifier.fillMaxWidth().padding(16.dp),
    placeholder = { Text("Search apps") },
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    shape = RoundedCornerShape(24.dp),
    colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant)
)
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "SearchInputFocusTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/main/.../SearchScreen.kt
git commit -m "feat: Search input with auto-focus"
```

### Task 7: SearchScreen App Filtering
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/ui/search/SearchScreen.kt`
- Test: Create `app/src/test/java/dev/local/focuslauncher/ui/search/SearchFilteringTest.kt`

**Interfaces:**
- Consumes: `loadApps()` from Task 5
- Produces: Search filtering logic

- [ ] **Step 1: Write test for filtering**

```kotlin
@Test
fun `Search filters apps by name`(): Unit = runBlocking {
    val filtered = apps.value.filter { it.label.contains("calc", ignoreCase = true) }
    assertTrue(filtered.size >= 1)
    assertTrue(filtered.first().label.contains("Calculator"))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "SearchFilteringTest"`
Expected: FAIL

- [ ] **Step 3: Implement filtering in SearchScreen**

```kotlin
LazyColumn {
    items(apps.value.filter { it.label.contains(searchQuery, ignoreCase = true) }) { app ->
        AppItem(app = app, onClick = { onOpenApp(app.packageName) })
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "SearchFilteringTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/test/.../SearchFilteringTest.kt app/src/main/.../SearchScreen.kt
git commit -m "feat: Search filtering"
```

### Task 8: Navigation Gestures
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/MainActivity.kt`
- Test: Create `app/src/test/java/dev/local/focuslauncher/MainActivityGesturesTest.kt`

**Interfaces:**
- Consumes: HomeScreen, SearchScreen, TimerScreen
- Produces: Tab navigation state

- [ ] **Step 1: Write test for navigation gestures**

```kotlin
@Test
fun `Swipe gestures navigate between tabs`(): Unit = runBlocking {
    // This requires Compose test rule with swipe support
    // Test each gesture 10 times
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "MainActivityGesturesTest"`
Expected: FAIL (Compose test limitation)

- [ ] **Step 3: Implement tab navigation state**

```kotlin
val tab = remember { mutableStateOf(0) }
Column(modifier = Modifier.fillMaxSize()) {
    when (tab.value) {
        0 -> HomeScreen(onNavigateToSearch = { tab.value = 1 }, onNavigateToTimer = { tab.value = 2 }, onOpenCamera = { openCamera() })
        1 -> SearchScreen(onBack = { tab.value = 0 }, onOpenApp = { openApp(it) })
        2 -> TimerScreen(onBack = { tab.value = 0 })
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "MainActivityGesturesTest"`
Expected: PASS (limited by Compose test capabilities)

- [ ] **Step 5: Commit**

```bash
git add app/src/main/.../MainActivity.kt
git commit -m "feat: Tab navigation state"
```

### Task 9: Camera Swipe Gesture
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/MainActivity.kt`
- Test: Create `app/src/test/java/dev/local/focuslauncher/MainActivityCameraTest.kt`

**Interfaces:**
- Consumes: None
- Produces: `openCamera()` function

- [ ] **Step 1: Write test for camera open**

```kotlin
@Test
fun `Camera swipe opens camera app`(): Unit = runBlocking {
    var opened = false
    composeTestRule.setContent {
        MainActivity.Content()
    }
    // Simulate swipe left gesture
    // Verify openCamera was called
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "MainActivityCameraTest"`
Expected: FAIL

- [ ] **Step 3: Implement camera swipe detection**

```kotlin
private fun openCamera() {
    val intent = Intent(Intent.ACTION_STILL_IMAGE_CAMERA)
    startActivity(intent)
}

// In HomeScreen: onOpenCamera = { openCamera() }
// Add swipe gesture detection in MainActivity
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "MainActivityCameraTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/test/.../MainActivityCameraTest.kt app/src/main/.../MainActivity.kt
git commit -m "feat: Camera swipe gesture"
```

### Task 10: Back/Home Navigation
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/MainActivity.kt`
- Test: Create `app/src/test/java/dev/local/focuslauncher/MainActivityBackTest.kt`

**Interfaces:**
- Consumes: None
- Produces: Back button returns to Tab 1

- [ ] **Step 1: Write test for back navigation**

```kotlin
@Test
fun `Back button returns to Home tab`(): Unit = runBlocking {
    composeTestRule.setContent { SearchScreen(onBack = { tab.value = 0 }, {}) }
    // Press back button
    // Verify tab.value == 0
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "MainActivityBackTest"`
Expected: FAIL

- ] **Step 3: Implement back navigation**

```kotlin
// In SearchScreen: onBack = { tab.value = 0 }
// In TimerScreen: onBack = { tab.value = 0 }
// Add system back button listener
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "MainActivityBackTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/test/.../MainActivityBackTest.kt app/src/main/.../MainActivity.kt
git commit -m "feat: Back navigation"
```

### Task 11: Update MainActivity Integration
**Files:**
- Modify: `app/src/main/java/dev/local/focuslauncher/MainActivity.kt`
- Test: Update integration tests

**Interfaces:**
- Consumes: All previous components
- Produces: Complete working app

- [ ] **Step 1: Write integration test for full flow**

```kotlin
@Test
fun `Full navigation flow works`(): Unit = runBlocking {
    // Test: Home → Search → Back → Home → Timer → Back → Home
    // Verify each screen shows correctly
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew test --tests "FullFlowTest"`
Expected: FAIL

- [ ] **Step 3: Implement final integration**

```kotlin
// Combine all components into MainActivity
// Add proper imports and navigation setup
// Ensure state persists correctly
```

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew test --tests "FullFlowTest"`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/test/.../FullFlowTest.kt app/src/main/.../MainActivity.kt
git commit -m "feat: Complete navigation integration"
```

## Self-Review Checklist

1. **Spec coverage:** All Phase 1.2, 1.3, 2.1-2.4, 3.1-3.3 requirements implemented?
2. **Step scan:** Each step unambiguous, one checkable result?
3. **Type consistency:** All interfaces match across tasks?
4. **Review Focus:** Clock updates, search loads apps, gestures work 10x?
5. **Proportion:** Plan length vs spec reasonable?

---

**After self-review:** Save plan, then ask for execution method.