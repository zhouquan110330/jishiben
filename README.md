# 📝 记事本 (Jishiben) — Android Note-Taking App

> A clean, production-quality Android note-taking app built with **Kotlin**, **MVVM architecture**, and **Jetpack libraries**. Designed as a portfolio project demonstrating modern Android development practices.

<p align="center">
  <img src="screenshots/note_list.png" width="30%" alt="Note List" />
  &nbsp;&nbsp;
  <img src="screenshots/note_detail.png" width="30%" alt="Note Detail" />
  &nbsp;&nbsp;
  <img src="screenshots/add_note.png" width="30%" alt="Add Note" />
</p>

---

## ✨ Features

- ✅ **Create, Edit, Delete** notes with title and content
- 🔍 **Real-time search** — instantly filter notes as you type
- 🎨 **Material 3 Design** — modern UI with dynamic theming and dark mode support
- 🌐 **Full Chinese localization** — native Chinese interface
- 💾 **Persistent storage** — notes survive app restarts via Room database
- ⚡ **Reactive UI** — uses Kotlin Flow and LiveData for smooth data binding
- 🛡️ **Input validation** — prevents empty titles, enforces character limits
- 🧪 **Unit tested** — ViewModels, validators, and DAOs covered

---

## 🏗️ Architecture

```
┌──────────────────────────────────────────────────┐
│                   UI Layer                        │
│  Fragment ←→ ViewModel  (LiveData<UiState<T>>)   │
│  • NoteListFragment     • Observe UiState         │
│  • NoteDetailFragment   • Handle Loading/Success/ │
│  • AddEditNoteFragment    Error states            │
└────────────────────┬─────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────┐
│               Repository Layer                    │
│  NoteRepository  ←→  SettingsRepository          │
│  • Result<T> wrapper (Success/Error)              │
│  • Centralized error handling & logging          │
└────────────────────┬─────────────────────────────┘
                     │
┌────────────────────▼─────────────────────────────┐
│               Data Layer                          │
│  Room Database  ←→  DataStore Preferences        │
│  • NoteDao (CRUD + Search)                        │
│  • NoteEntity (data class)                        │
└──────────────────────────────────────────────────┘
```

**Design Pattern**: **MVVM** with **Repository Pattern** and **manual DI** (application-scoped).

Key decisions:
- Manual DI over Hilt/Koin → keeps the project lean without hiding complexity
- `sealed class UiState<T>` → every screen handles Loading / Success / Error uniformly
- `sealed class Result<T>` → Repository layer failures are caught, logged, and surfaced gracefully
- `DataStore` over `SharedPreferences` → type-safe, coroutine-friendly preferences

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| **Language** | Kotlin |
| **UI** | XML layouts + ViewBinding + Material 3 |
| **Architecture** | MVVM (ViewModel + LiveData + Flow) |
| **Database** | Room (SQLite abstraction) |
| **Navigation** | Jetpack Navigation Component (single-activity) |
| **Preferences** | Jetpack DataStore |
| **Async** | Kotlin Coroutines + Flow |
| **Testing** | JUnit 4, Mockito, Turbine, Room In-Memory |
| **Build** | Gradle + Version Catalog (`libs.versions.toml`) |

---

## 📂 Project Structure

```
app/src/main/java/com/zhouquan/jishiben/
├── data/
│   ├── NoteEntity.kt          # Room entity
│   ├── NoteDao.kt             # Data Access Object (DAO)
│   ├── NoteDatabase.kt        # Room database singleton
│   ├── NoteRepository.kt      # Repository with Result<T> wrapping
│   └── SettingsRepository.kt  # DataStore preferences
├── ui/
│   ├── notelist/
│   │   ├── NoteListFragment.kt
│   │   ├── NoteListViewModel.kt
│   │   ├── NoteListAdapter.kt
│   │   └── NoteDiffCallback.kt
│   ├── notedetail/
│   │   ├── NoteDetailFragment.kt
│   │   └── NoteDetailViewModel.kt
│   └── addedit/
│       ├── AddEditNoteFragment.kt
│       └── AddEditNoteViewModel.kt
├── util/
│   ├── UiState.kt             # sealed class: Loading / Success / Error
│   ├── Result.kt              # sealed class for Repository results
│   ├── NoteValidator.kt       # Input validation logic
│   ├── LogUtils.kt            # Unified logging utility
│   └── DateUtils.kt           # Timestamp formatting
├── MainActivity.kt            # Single-activity host
└── NoteApplication.kt         # Application class (manual DI container)
```

---

## 🚀 How to Run

### Prerequisites
- Android Studio (Hedgehog or newer)
- Android SDK 34+
- JDK 17

### Steps
```bash
# 1. Clone the repository
git clone https://github.com/zhouquan110330/jishiben.git

# 2. Open in Android Studio
#    File → Open → select the jishiben folder

# 3. Sync Gradle, then hit Run ▶️

# 4. (Optional) Run tests
./gradlew test                # Unit tests
./gradlew connectedAndroidTest  # Instrumented tests
```

---

## 📸 Screenshots

> Add screenshots to the `screenshots/` directory and they will appear above.

| Screen | Description |
|--------|-------------|
| **Note List** | Main screen with search, empty state, and FAB |
| **Note Detail** | View note with edit/delete actions |
| **Add / Edit** | Form with validation, saves to Room |

---

## 📝 Resume Bullet Points

> Copy-paste ready, ATS-friendly:

- Built a full-featured Android note-taking app with **Kotlin**, **MVVM architecture**, **Room database**, and **Material 3** design system — demonstrating production-level Android development
- Implemented **reactive search** using Kotlin Flow and `LiveData.switchMap`, achieving instant filtering with zero UI jank
- Applied **clean architecture** principles: separated concerns into data/domain/UI layers with **Repository pattern** and manual dependency injection
- Designed a unified UI state system (`sealed class UiState`) to handle Loading/Success/Error across all screens, eliminating inconsistent loading spinners
- Wrote **unit tests** with JUnit, Mockito, and Turbine for ViewModels and DAOs; used Room in-memory database for fast, deterministic instrumentation tests

---

## 📄 License

MIT © [Zhou Quan](https://github.com/zhouquan110330)

---

<p align="center">
  <sub>Built with ❤️ using Kotlin and Jetpack</sub>
</p>
