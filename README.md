# Bookshelf

Bookshelf is an Android app for finding books and saving them to a personal library. You search by title or author, and the app shows matching books from the Open Library catalog with their cover, title, and author. Any result can be added to a library that is stored on the device.

This is an individual project for CMP 334 at Lehman College, CUNY.

## Features

- Search books by title or author using the Open Library Search API.
- Results show the cover image, title, and author for up to 20 books.
- Add a book from the results to your library. Saved books are stored locally with Room, so they stay saved after the app is closed.
- Books already in your library are marked "Saved in Library", and their button is disabled to prevent duplicates.
- The search screen shows a loading indicator, a message when no books are found, and an error message with a Retry button when the search fails (for example, with no internet connection).
- If saving a book fails, the app shows an error dialog.

## Technologies Used

- Kotlin
- Jetpack Compose with Material 3
- Android ViewModel with Kotlin coroutines and StateFlow
- Room for local storage
- Retrofit with kotlinx.serialization for network requests
- Coil for loading cover images
- [Open Library Search API](https://openlibrary.org/dev/docs/api/search) (no API key required)
- Gradle with Kotlin DSL and a version catalog (`gradle/libs.versions.toml`)

## Project Structure

The app follows a simple layered setup. The UI talks to a ViewModel, the ViewModel talks to a repository, and the repository uses either the Open Library API or the Room database. Dependencies are created by hand in `AppContainer` instead of using a DI library.

```
app/src/main/java/com/example/bookshelf/
├── BookShelfApplication.kt   Creates the AppContainer when the app starts
├── MainActivity.kt           Sets up the theme and shows the search screen
├── di/
│   └── AppContainer.kt       Builds the database, API service, and repository
├── data/
│   ├── local/                Room entity, DAO, and database
│   ├── remote/               Retrofit API service and response models
│   └── repository/           BookRepository interface and implementation
└── ui/
    ├── components/           BookCard composable for each search result
    ├── screens/              SearchScreen
    ├── theme/                Colors, typography, and app theme
    └── viewmodel/            BookViewModel, its factory, and SearchUiState
```

## Installation and Setup

Requirements:

- A recent version of Android Studio that supports Android Gradle Plugin 9.4
- Android SDK Platform 37 (Android Studio will offer to install it during sync)
- An emulator or device running Android 8.0 (API 26) or higher, with internet access

The project uses the Gradle wrapper (Gradle 9.6.0), so Gradle does not need to be installed separately.

1. Clone the repository:

   ```
   git clone https://github.com/ezequielito031/Bookshelf.git
   ```

2. In Android Studio, choose **File > Open** and select the `Bookshelf` folder.
3. Wait for the Gradle sync to finish. Install any SDK components Android Studio asks for.
4. Select an emulator or connected device and click **Run**.

To build a debug APK from the command line instead:

```
./gradlew assembleDebug
```

On Windows, use `gradlew.bat assembleDebug`. The APK is created in `app/build/outputs/apk/debug/`.

## Development Progress

The project is being built in incremental versions. The commit history shows the work for each one.

- **Version 1** (November 26, 2026): Project setup and the Room database layer.
- **Version 2** (November 28, 2026): Open Library API service with Retrofit and the book repository.
- **Version 3** (November 30, 2026): Manual dependency injection, `BookViewModel` with StateFlow, and the search screen.

## Developer

**Yordy Ovalle**\
Computer Science, Lehman College, CUNY\
CMP 334, Professor Efren Lora, Fall 2026\
GitHub: [ezequielito031](https://github.com/ezequielito031)
