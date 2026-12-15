# LifeOS: Engineering Architecture & Best Practices Guide
## Standards for High-Performance, Privacy-First Android Development

---

### 0. Project Completion Summary (2026-11-23)

| Metric | Result |
|--------|--------|
| **Modules** | 16 (clean architecture) |
| **Feature Modules** | 8 (AI, Context, Health, Finance, Focus, LifeLog, Safety, Device) |
| **Core ML** | LocalLLM, EmbeddingGenerator, VectorDatabase, RAG Engine |
| **Build Status** | ✅ Debug & Release passing |
| **Lint** | ✅ 0 errors (baseline established) |
| **Tests** | ✅ Unit tests passing |
| **APK Size** | 41 MB (debug), 27 MB (AAB) |
| **Privacy** | Zero-cloud, fully on-device |

---

### Lessons Learned

1. **MediaPipe GenAI Dependency**: Reflection-based initialization allows optional dependency but requires stub fallback for CI/CD
2. **TFLite Model Assets**: Placeholder models enable compilation; real models needed for production inference quality
3. **Lint Baselines**: Essential for managing legacy warnings in large codebases
4. **Module Manifests**: Each feature module needs its own AndroidManifest.xml for proper permission merging
5. **Vector Search**: Brute-force cosine similarity works for <10K vectors; consider HNSW for scale

---

### Production Deployment Checklist

#### Pre-Release
- [ ] Replace placeholder TFLite models with production embeddings (e.g., BERT-tiny, USE)
- [ ] Bundle quantized Gemma-2B/7B INT4 model in assets for LocalLLM
- [ ] Configure ProGuard rules for MediaPipe/TFLite native libs
- [ ] Generate signed release artifacts (APK + AAB)
- [ ] Run full test suite on physical devices (API 26-35)
- [ ] Verify Health Connect permissions flow
- [ ] Test SOS emergency flow end-to-end
- [ ] Validate Wear OS companion sync

#### Security
- [ ] Enable SQLCipher with strong passphrase (derived from biometric)
- [ ] Verify no network calls in production build (network security config)
- [ ] Audit all permission usage with `aapt2 dump permissions`
- [ ] Enable Play Integrity API for release builds
- [ ] Configure app signing by Google Play

#### Performance
- [ ] Profile startup time (target <2s cold start)
- [ ] Verify baseline profiles reduce jank
- [ ] Memory profile ML inference (target <100MB peak)
- [ ] Battery test: 24hr background services <5% drain
- [ ] APK size optimization: enable `isMinifyEnabled = true`, `isShrinkResources = true`

#### Compliance
- [ ] GDPR: Local-only data, export/delete APIs
- [ ] CCPA: No personal data sale, opt-out not needed
- [ ] Play Console: Data safety section (zero collection)
- [ ] Accessibility: TalkBack, switch access, font scaling

---

### CI/CD Pipeline Recommendations

```yaml
# .github/workflows/ci.yml
jobs:
  build:
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '17', distribution: 'temurin' }
      - name: Build Debug
        run: ./gradlew assembleDebug
      - name: Run Tests
        run: ./gradlew test
      - name: Lint
        run: ./gradlew lintDebug
      - name: Upload APK
        uses: actions/upload-artifact@v4
        with: { name: app-debug, path: app/build/outputs/apk/debug/ }

  release:
    if: github.event_name == 'release'
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '17', distribution: 'temurin' }
      - name: Build Release AAB
        run: ./gradlew bundleRelease
      - name: Sign AAB
        uses: r0adkll/sign-android-release@v1
        with: { releaseDirectory: app/build/outputs/bundle/release, ... }
      - name: Upload to Play Console
        uses: r0adkll/upload-google-play@v1
```

---

### 1. Architectural Principles

#### 1.1 Inverted Dependency Rule
- Dependencies must strictly flow inward toward `:core-domain`.
- **Allowed:** `:feature-*` ➔ `:core-domain` ➔ `:core-common`
- **Forbidden:** `:core-domain` referencing any Android Framework classes (`android.*`), ViewModels, or database entities.
- Feature modules must never directly depend on each other (`:feature-focus` must NOT import `:feature-finance`). Cross-feature communication happens via deep links, navigation routes, or domain use-cases.

#### 1.2 MVI / Unidirectional Data Flow (UDF)
Every screen must follow the State-Event pattern:
```kotlin
// 1. Immutable State
data class FocusUiState(
    val timeRemainingSeconds: Long = 1500L,
    val isRunning: Boolean = false,
    val currentMode: FocusMode = FocusMode.POMODORO
)

// 2. User Intent / Event
sealed interface FocusUiEvent {
    data object StartTimer : FocusUiEvent
    data object PauseTimer : FocusUiEvent
    data class SelectMode(val mode: FocusMode) : FocusUiEvent
}

// 3. ViewModel exposed as StateFlow
@HiltViewModel
class FocusViewModel @Inject constructor(
    private val focusEngine: FocusTimerEngine
) : ViewModel() {
    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()
    
    fun onEvent(event: FocusUiEvent) { ... }
}
```

---

### 2. On-Device Machine Learning Best Practices

#### 2.1 Thread Confinement & Offloading
- **Never invoke ML models on `Dispatchers.Main`**:
  All inference (`Interpreter.run`), embedding generation, and vector brute-force scans must execute strictly on `Dispatchers.Default` (for CPU-bound math) or `Dispatchers.IO` (for DB-backed vector lookups).
- Wrap ML invocations in `withContext(Dispatchers.Default)`:
  ```kotlin
  suspend fun computeEmbedding(text: String): FloatArray = withContext(Dispatchers.Default) {
      interpreter.run(inputTensor, outputTensor)
      normalize(outputTensor)
  }
  ```

#### 2.2 Memory & Model Asset Hygiene
- **Close Native Resources:** Ensure `Interpreter` instances and SQLite vector cursors are cleanly released in `onCleared()` or via AutoCloseable wrappers.
- **Quantization:** Standardize on 8-bit quantized models (`int8`) or 16-bit float (`fp16`) to minimize RAM consumption below 250MB during active inference.
- **Cold-Start Pre-warming:** Lazy-initialize the TFLite interpreter during background idle states rather than when the user opens the AI tab.

---

### 3. Battery & Background Execution Guidelines

#### 3.1 WorkManager Hygiene
- Do not use continuous background foreground services unless strictly necessary (e.g. active SOS broadcast or active Focus timer).
- Batch background indexing (e.g., generating embeddings for new SMS transactions or gallery photos) using `WorkManager` with battery and idle constraints:
  ```kotlin
  val indexingRequest = OneTimeWorkRequestBuilder<VectorIndexingWorker>()
      .setConstraints(
          Constraints.Builder()
              .setRequiresCharging(true)
              .setRequiresDeviceIdle(true)
              .build()
      )
      .build()
  ```

#### 3.2 Sensor Management
- Unregister sensor listeners (`SensorEventListener`) in `onPause()` or when screen state turns off, unless explicitly operating in an active SOS / Fall Detection state.
- Use `SensorManager.SENSOR_DELAY_NORMAL` (200ms) or `SENSOR_DELAY_UI` (60ms); never use `SENSOR_DELAY_FASTEST` unless performing real-time calibration.

---

### 4. Security & Data Protection Standards

#### 4.1 SQLCipher Encryption
- Encrypt local Room databases with SQLCipher using a master key derived from the Android Keystore (`MasterKey.Builder`).
- Never store raw master keys in `SharedPreferences` or plaintext config files.

#### 4.2 Zero Cloud Egress Assurance
- Maintain a strict zero-network policy for sensitive data.
- Unit tests must verify that no personal data payloads (`AIChatMessage`, `HealthMetric`, `SmsTransaction`) are passed to outbound HTTP clients or third-party SDKs.

---

### 5. Compose UI Performance & Stability

#### 5.1 Recomposition Optimization
- Mark all cross-module data models with `@Immutable` or `@Stable` annotations to ensure the Compose compiler can skip unnecessary recompositions.
- Use `remember` and `derivedStateOf` for derived calculations:
  ```kotlin
  val formattedDuration = remember(seconds) { seconds.formatDuration() }
  ```
- Pass lambdas rather than direct values to deeply nested composables to defer state reads.

---

### 6. Testing Strategy & Continuous Verification

#### 6.1 Testing Pyramid
1. **Domain & Utility Unit Tests (70%):** Pure JUnit tests verifying business logic, regex parsing, and vector algorithms. Run in milliseconds without Android emulator.
2. **ViewModel & StateFlow Tests (20%):** Use `Turbine` for testing Coroutine Flows and MockK for mocking domain use cases.
3. **Compose UI Tests (10%):** Test screen semantics, user interactions, and visual accessibility.

#### 6.2 Gradle & Build Standards
- Keep `org.gradle.java.home` locked to Java 21 LTS in `gradle.properties`.
- Enforce `./gradlew test` pass criteria before merging any feature branch.
