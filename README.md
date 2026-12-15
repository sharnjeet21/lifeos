# LifeOS

> **Privacy-First On-Device AI Super-App** — Unified life management with zero cloud dependency.

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen)](https://github.com/lifeos/lifeos)
[![API](https://img.shields.io/badge/API-26%2B-blue)](https://developer.android.com/about/versions/oreo)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.0-purple)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/License-Apache%202.0-green)](LICENSE)

---

## 🌟 Overview

LifeOS is a modular Android super-app that unifies **Health, Finance, Focus, Safety, Life Logging, and AI Assistance** into a single privacy-first application. All data processing happens on-device — no cloud, no tracking, no compromise.

### Core Philosophy
- **Zero-Cloud Guarantee**: Your data never leaves your device
- **On-Device AI**: Local LLM + Embeddings + Vector Search
- **Modular Architecture**: 16 independent modules, clean dependencies
- **Wear OS Ready**: Seamless companion experience

---

## 🏗️ Architecture

```
lifeos/
├── app/                    # Main application entry point
├── wear/                   # Wear OS companion app
├── core-common/            # Shared utilities & extensions
├── core-domain/            # Pure domain models & contracts
├── core-data/              # Room DB, DAOs, Repositories
├── core-ml/                # Local LLM, Embeddings, Vector DB
├── core-ui/                # Design system & Compose components
├── feature-ai/             # RAG Engine, AI Assistant
├── feature-context/        # Context Engine
├── feature-health/         # Health Connect integration
├── feature-finance/        # Finance tracker
├── feature-focus/          # Pomodoro & Deep Work
├── feature-lifelog/        # Timeline & Journal
├── feature-safety/         # SOS & Emergency
└── feature-device/         # Smart device manager
```

### Dependency Flow
```
app, wear
    ↓
feature-* (8 modules)
    ↓
core-ui, core-ml, core-data, core-domain, core-common
```

---

## 🚀 Quick Start

### Prerequisites
- **Android Studio** Koala (2024.1.2) or later
- **JDK 17** or later
- **Android SDK 35** (compileSdk)
- **Minimum SDK 26** (Android 8.0 Oreo)

### Clone & Build

```bash
# Clone the repository
git clone https://github.com/lifeos/lifeos.git
cd lifeos

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Build release AAB (for Play Store)
./gradlew bundleRelease

# Run all tests
./gradlew test

# Run lint checks
./gradlew lintDebug
```

### Open in Android Studio
1. File → Open → Select `lifeos` directory
2. Wait for Gradle sync
3. Run `app` configuration on device/emulator

---

## 📱 Features

### 🤖 AI Assistant (`feature-ai`)
- **Local LLM**: MediaPipe GenAI with Gemma-2B support (stub fallback)
- **RAG Pipeline**: Retrieval-augmented generation with citations
- **Context Awareness**: Calendar, health, finance, focus, lifelog integration
- **Natural Language**: Ask about schedule, spending, health, productivity

### 🧠 Context Engine (`feature-context`)
- Multi-source signal fusion (location, activity, calendar, device)
- Real-time context inference
- Privacy-preserving local processing

### ❤️ Health Connect (`feature-health`)
- Steps, heart rate, sleep, workouts
- Vitals trends & correlations
- Health Connect API integration
- Offline-first sync

### 💰 Finance Tracker (`feature-finance`)
- SMS-based transaction parsing (Indian banks)
- Budget tracking & category analytics
- Investment portfolio tracking
- Export to CSV/PDF

### ⏱️ Focus Timer (`feature-focus`)
- Pomodoro (25/5), Deep Work (50/10), Custom
- Break reminders with vibration/sound
- Session history & statistics
- Foreground service for reliability

### 📝 LifeLog (`feature-lifelog`)
- Timeline journal with rich entries
- Voice notes with transcription
- Semantic search via embeddings
- Tag-based organization

### 🛡️ Safety/SOS (`feature-safety`)
- 5-tap power button SOS
- Voice activation ("Hey LifeOS, emergency")
- Fall detection (accelerometer)
- Emergency contacts with location sharing
- Geofence safety zones

### 🔌 Smart Devices (`feature-device`)
- Bluetooth LE device manager
- Wi-Fi Direct P2P connectivity
- Device automation rules
- Battery & connection monitoring

---

## 🧠 On-Device AI Stack

### LocalLLM (`core-ml`)
```kotlin
// Initialize
val llm = LocalLLM(context)
llm.initialize().onSuccess { 
    // Ready for inference
}

// Generate response
val prompt = AIContextPrompt(
    systemPrompt = "You are a helpful assistant...",
    userQuery = "What's my schedule today?",
    retrievedContext = contextEntries
)
llm.generateResponse(prompt).onSuccess { response ->
    // response.content, response.citations, response.latencyMs
}
```

### EmbeddingGenerator (`core-ml`)
```kotlin
val embedder = EmbeddingGenerator(context)
embedder.initialize().onSuccess {
    // Generate 384-dim embeddings
    val embedding = embedder.generateEmbedding("Your text here")
    val embeddings = embedder.generateEmbeddings(listOf("Text 1", "Text 2"))
}
```

### VectorDatabase (`core-ml`)
```kotlin
val db = VectorDatabase(context)
db.insert(entries)  // Batch insert with embeddings
val results = db.search(queryEmbedding, topK = 5, sourceTypes = setOf(CALENDAR, HEALTH))
```

---

## 🛠️ Development

### Module Development
Each feature module is independent:
```bash
# Build single module
./gradlew :feature-focus:assembleDebug

# Test single module
./gradlew :core-ml:testDebugUnitTest
```

### Code Style
- **Kotlin 2.0** with explicit API mode
- **ktlint** for formatting
- **detekt** for static analysis
- **MVI/UDF** pattern for UI state

### Adding New Feature Module
1. Create `feature-newmodule/` with `build.gradle.kts`
2. Add to `settings.gradle.kts`
3. Implement domain contracts in `core-domain`
4. Add DAOs in `core-data`
5. Build UI in `feature-newmodule`
6. Wire in `app` navigation

---

## 📦 Release Build

### APK (Direct Install)
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release-unsigned.apk (~41 MB)
```

### AAB (Play Store)
```bash
./gradlew bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab (~27 MB)
```

### Signing (Required for Release)
Add to `local.properties`:
```properties
storeFile=../keystore.jks
storePassword=****
keyAlias=lifeos
keyPassword=****
```

---

## 🔒 Privacy & Security

| Aspect | Implementation |
|--------|---------------|
| **Data Storage** | Room + SQLCipher (AES-256) |
| **Network** | Zero cloud calls (opt-in only) |
| **Permissions** | Minimal, runtime-requested |
| **Biometrics** | Android Keystore + BiometricPrompt |
| **Backup** | Local encrypted export only |

### Required Permissions
- `FOREGROUND_SERVICE` (focus, health, safety)
- `ACCESS_FINE_LOCATION` (context, safety)
- `BODY_SENSORS` (health)
- `POST_NOTIFICATIONS` (all features)
- `SCHEDULE_EXACT_ALARM` (focus, reminders)
- `RECEIVE_BOOT_COMPLETED` (auto-start services)
- `VIBRATE` (focus notifications)

---

## 🧪 Testing

```bash
# Unit tests
./gradlew test

# Specific module
./gradlew :core-ml:testDebugUnitTest

# Connected Android tests (requires device)
./gradlew connectedDebugAndroidTest

# Generate coverage report
./gradlew jacocoTestReport
```

### Test Structure
- `core-ml`: Vector math, embedding utilities
- `core-domain`: Pure Kotlin domain logic
- `core-data`: DAO/Repository tests (Room in-memory)
- `feature-*`: ViewModel + Engine unit tests

---

## 📚 Documentation

- [Technical Report](LIFEOS_Comprehensive_Report.md) — Full architecture & implementation details
- [Presentation Deck](LIFEOS_Presentation_Deck.md) — Marp slides for demos
- [Best Practices](LIFEOS_Project_Best_Practices.md) — Engineering standards
- [Changelog](CHANGELOG.md) — Version history

---

## 🤝 Contributing

1. Fork the repository
2. Create feature branch: `git checkout -b feature/amazing-feature`
3. Follow [Best Practices](LIFEOS_Project_Best_Practices.md)
4. Ensure `./gradlew lintDebug test` passes
5. Submit PR with clear description

### Commit Convention
```
feat: add new focus mode
fix: resolve vibration permission lint
docs: update API documentation
refactor: simplify vector search
test: add embedding generator tests
```

---

## 📄 License

Apache License 2.0 — see [LICENSE](LICENSE) for details.

---

## 🙏 Acknowledgments

- **TensorFlow Lite** team for on-device ML
- **MediaPipe** for GenAI inference
- **sqlite-vec** for vector similarity search
- **Android Jetpack** libraries
- **Material 3** design system
- CSE Department for academic guidance

---

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/lifeos/lifeos/issues)
- **Discussions**: [GitHub Discussions](https://github.com/lifeos/lifeos/discussions)
- **Email**: lifeos@example.com

---

**LifeOS** — *Your Life, Your Data, Your Rules.*