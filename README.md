# Task - User Management App

An offline-first Android application that allows users to input personal information and persist it locally using Room database. Built with Jetpack Compose, MVVM architecture, and Hilt dependency injection.

## Features

- **User Form Screen** - Input form to collect name, age, job title, and gender, with field validation and snackbar feedback on save.
- **User List Screen** - Displays all saved users in a scrollable list with real-time updates from the database.
- **Offline-First** - All data is stored locally using Room; no network dependency.

## Tech Stack

| Category               | Library / Tool                  |
|------------------------|---------------------------------|
| Language               | Kotlin 2.0.21                   |
| UI Framework           | Jetpack Compose (Material 3)    |
| Architecture           | MVVM                            |
| Dependency Injection   | Hilt (Dagger) 2.51.1            |
| Local Database         | Room 2.6.1                      |
| Navigation             | Navigation Compose 2.8.3        |
| Async / Reactive       | Kotlin Coroutines + Flow        |
| Annotation Processing  | KSP 2.0.21-1.0.28               |
| Testing                | JUnit 4 + Mockito 5.11 + Coroutines Test |
| Build System           | Gradle (Kotlin DSL) + Version Catalog |
| Min SDK                | 24 (Android 7.0)                |
| Target / Compile SDK   | 36 (Android 15)                 |

## Project Structure

```
com.khedr.task/
├── MainActivity.kt                         # Single Activity (@AndroidEntryPoint)
├── TaskApplication.kt                      # Application class (@HiltAndroidApp)
│
├── data/
│   ├── local/
│   │   ├── User.kt                         # Room Entity (id, name, age, jobTitle, gender)
│   │   ├── UserDao.kt                      # Room DAO (insert, getAll as Flow)
│   │   └── AppDatabase.kt                  # Room Database definition
│   └── repository/
│       └── UserRepository.kt               # Repository abstracting data access
│
├── di/
│   └── DatabaseModule.kt                   # Hilt module providing DB, DAO, Repository
│
└── ui/
    ├── navigation/
    │   └── AppNavigation.kt                # NavHost with user_form & user_list routes
    ├── screens/
    │   ├── userform/
    │   │   ├── UserFormViewState.kt         # UI state data class
    │   │   ├── UserFormViewModel.kt         # @HiltViewModel - form logic & validation
    │   │   └── UserFormScreen.kt            # Composable - input form UI
    │   └── userlist/
    │       ├── UserListViewModel.kt         # @HiltViewModel - exposes Flow<List<User>>
    │       └── UserListScreen.kt            # Composable - LazyColumn of user cards
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt

# Test sources (app/src/test/)
com.khedr.task/
├── data/repository/
│   └── UserRepositoryTest.kt               # Repository delegation tests
└── ui/screens/
    ├── userform/
    │   └── UserFormViewModelTest.kt         # Validation, save, state management tests
    └── userlist/
        └── UserListViewModelTest.kt         # Flow emission and data mapping tests
```

## Architecture Overview

The app follows the **MVVM** pattern with a unidirectional data flow:

```
User Action → ViewModel → Repository → Room DAO → SQLite
                  ↑                         │
                  └──── Flow<State> ─────────┘
```

- **View (Composable)** observes `StateFlow` from the ViewModel and dispatches user events.
- **ViewModel** holds UI state, performs validation, and delegates persistence to the Repository.
- **Repository** abstracts the data source; currently wraps Room DAO.
- **Room** provides reactive `Flow<List<User>>` that automatically emits on database changes.
- **Hilt** manages the dependency graph: `AppDatabase` → `UserDao` → `UserRepository` → ViewModels.

## Screens

### User Form Screen (`user_form` route)

- Text fields for **Name**, **Age** (numeric keyboard), and **Job Title**
- Radio buttons for **Gender** selection (Male / Female)
- **Save** button with validation:
  - All fields are required
  - Age must be a valid number between 1 and 150
- Snackbar feedback on successful save or validation error
- Form resets after successful save
- **View All Users** button navigates to the list screen

### User List Screen (`user_list` route)

- Top app bar with back navigation and "All Users" title
- `LazyColumn` displaying user cards with name, age, gender, and job title
- Empty state message when no users exist
- List updates in real-time when new users are added

## Getting Started

### Prerequisites

- Android Studio Ladybug or newer
- JDK 11+

### Build & Run

1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle
4. Run on an emulator or physical device (API 24+)

```bash
./gradlew assembleDebug
```

## Testing

The project includes **20 unit tests** using **JUnit 4**, **Mockito-Kotlin**, and **Coroutines Test**.

### Test Dependencies

| Library                    | Purpose                                      |
|----------------------------|----------------------------------------------|
| `mockito-core` 5.11.0     | Mocking framework                            |
| `mockito-kotlin` 5.3.1    | Kotlin-friendly Mockito extensions           |
| `kotlinx-coroutines-test`  | `runTest`, `UnconfinedTestDispatcher`        |
| `arch-core-testing`       | Architecture components test utilities       |

### Test Coverage

| Test Class                  | Tests | What It Covers                                                |
|-----------------------------|-------|---------------------------------------------------------------|
| `UserRepositoryTest`        | 3     | DAO delegation for insert and getAll, empty list scenario     |
| `UserFormViewModelTest`     | 14    | Field updates, validation (blank fields, invalid/boundary age), successful save & form reset, event consumption |
| `UserListViewModelTest`     | 3     | Flow emission from repository, empty list, field correctness  |

### Running Tests

```bash
# Run all unit tests
./gradlew test

# Run a specific test class
./gradlew test --tests "com.khedr.task.ui.screens.userform.UserFormViewModelTest"
```

## String Resources

All user-facing strings are externalized in `res/values/strings.xml` for localization support.