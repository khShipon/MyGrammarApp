# MyGrammarApp - English Grammar Android Application

A modern Android application built with Kotlin that helps users learn English grammar topics. The app fetches data from a Google Apps Script API and displays grammar topics in an organized, user-friendly interface.

## Features

- **Live Grammar Data**: Displays 13 comprehensive English grammar topics fetched from Google Apps Script API
- **Rich Content**: Over 60 detailed subtopics covering sentence structure, parts of speech, tenses, and more
- **Modern UI**: Clean, Material Design interface with CardView and RecyclerView components
- **MVVM Architecture**: Professional code structure with ViewModel, LiveData, and Coroutines
- **Smart Networking**: Retrofit with automatic fallback system and error handling
- **Type Safety**: View Binding for safe, efficient view access

## Architecture

This app follows the **MVVM (Model-View-ViewModel)** architectural pattern:

- **Model**: Data classes (`Topic`, `Subtopic`, `Content`, `Exercise`) with Gson annotations
- **View**: Activities and layouts with View Binding
- **ViewModel**: `MainViewModel` manages UI-related data using LiveData and Coroutines

## Dependencies

The app uses modern Android development libraries:

- **Retrofit 2.9.0**: For API communication
- **Coroutines 1.7.3**: For asynchronous operations
- **Lifecycle 2.7.0**: For ViewModel and LiveData
- **RecyclerView 1.3.2**: For displaying lists
- **CardView 1.0.0**: For Material Design cards
- **View Binding**: For type-safe view references

## API Integration

The app is designed to fetch data from a Google Apps Script API:
- Base URL: `https://script.google.com/macros/s/AKfycbw-19MIL5Y8QrC43Fh7Jv8WpjbPg9k0tEjefQuYyD794BQbOqa3J0Cw9-EZtYlTTsJv/`
- Supports fetching Topics and Subtopics from different sheets

**Current Status**: ✅ **API is Working!** The app successfully fetches real grammar data from the Google Apps Script API.

**Real Data**: The app displays 13 comprehensive English grammar topics including Sentence structure, Parts of Speech, Articles, Prepositions, Tenses, and more detailed grammar concepts.

**Fallback System**: If the API becomes unavailable, the app gracefully falls back to demo data, ensuring uninterrupted functionality.

## Project Structure

```
app/src/main/java/com/example/mygrammarapp/
├── data/
│   ├── models/
│   │   └── GrammarModels.kt          # Data classes for API responses
│   └── remote/
│       ├── ApiService.kt             # Retrofit API interface
│       └── RetrofitClient.kt         # Retrofit configuration
├── ui/
│   ├── MainActivity.kt               # Main activity with MVVM setup
│   ├── MainViewModel.kt              # ViewModel for data management
│   └── TopicAdapter.kt               # RecyclerView adapter
└── MainActivity.kt (updated)
```

## Build Instructions

1. **Prerequisites**:
   - Android Studio Electric Eel or later
   - JDK 11 or higher
   - Android SDK with API level 21+ (Android 5.0)

2. **Setup**:
   ```bash
   git clone [repository-url]
   cd MyGrammarApp
   ```

3. **Build**:
   - Open the project in Android Studio
   - Let Gradle sync complete
   - Build → Make Project (Ctrl+F9)

4. **Run**:
   - Connect an Android device or start an emulator
   - Run → Run 'app' (Shift+F10)

## Configuration

The project uses Gradle Version Catalog (`libs.versions.toml`) for dependency management. All dependencies are centrally managed and can be easily updated.

### Key Configuration Files:
- `gradle/libs.versions.toml`: Dependency versions and library definitions
- `app/build.gradle.kts`: Module-level build configuration
- `app/src/main/AndroidManifest.xml`: App permissions and components

## Features Implementation

### Loading State Management
- Shows a progress bar while fetching data
- Hides RecyclerView during loading
- Displays error messages via Toast notifications

### Data Flow
1. `MainActivity` creates `MainViewModel`
2. `MainViewModel` automatically fetches topics on initialization
3. `RetrofitClient` makes API calls using the configured service
4. Data is displayed in `RecyclerView` using `TopicAdapter`
5. UI updates are handled via `LiveData` observers

## Error Handling

The app includes comprehensive error handling:
- Network errors are caught and displayed to users
- API response errors (HTTP status codes) are handled
- Loading states are properly managed

## Future Enhancements

Potential features for future development:
- Add support for Subtopics, Content, and Exercise endpoints
- Implement offline caching with Room database
- Add search and filter functionality
- Include detailed grammar content views
- Add interactive exercises and quizzes

## License

This project is created for educational purposes as an Android development example.
