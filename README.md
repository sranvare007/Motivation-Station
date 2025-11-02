# Daily Quote App

A modern Android app that automatically fetches motivational quotes every morning using WorkManager, stores them locally, and displays them beautifully - even offline!

## Features

### Core Functionality

- **Daily Quote Display**: Shows the latest fetched quote on a beautiful, card-based UI
- **Automatic Updates**: Uses WorkManager to fetch new quotes every 24 hours in the background
- **Offline Support**: Stores quotes in a local Room database, accessible even without internet
- **Manual Refresh**: Floating action button allows instant quote refresh on demand
- **Push Notifications**: Get notified when your new daily quote arrives
- **Persistent Storage**: Keeps the last 10 quotes cached locally

### Technical Features

- **WorkManager Integration**:
  - PeriodicWorkRequest runs every 24 hours
  - OneTimeWorkRequest for manual refreshes
  - Network constraint ensures fetching only when connected
  - Survives app closure and device restarts

- **Room Database**:
  - Entity: `Quote` with text, author, timestamp, and isToday flag
  - DAO with Flow support for reactive UI updates
  - Automatic cleanup of old quotes

- **MVVM Architecture**:
  - ViewModel manages UI state
  - Repository pattern for data management
  - Clean separation of concerns

- **Modern UI with Jetpack Compose**:
  - Material 3 design
  - Gradient backgrounds
  - Animated loading states
  - Responsive card layouts
  - Elegant typography and quotation marks

## Project Structure

```
app/src/main/java/com/example/dailyquoteapp/
├── data/
│   ├── local/
│   │   ├── Quote.kt              # Room entity
│   │   ├── QuoteDao.kt           # Database access object
│   │   └── AppDatabase.kt        # Room database singleton
│   ├── remote/
│   │   ├── QuoteResponse.kt      # API response models
│   │   ├── QuoteApiService.kt    # Retrofit service interface
│   │   └── RetrofitClient.kt     # Retrofit configuration
│   └── repository/
│       └── QuoteRepository.kt    # Data coordination layer
├── worker/
│   ├── QuoteFetchWorker.kt       # Background work implementation
│   └── WorkManagerHelper.kt      # WorkManager scheduling utilities
├── ui/
│   ├── screens/
│   │   └── QuoteScreen.kt        # Main quote display UI
│   ├── viewmodel/
│   │   └── QuoteViewModel.kt     # UI state management
│   └── theme/                    # Material 3 theming
└── MainActivity.kt               # App entry point
```

## Dependencies

- **Room**: Local database for offline persistence
- **WorkManager**: Background task scheduling
- **Retrofit**: REST API client
- **OkHttp**: HTTP client with logging
- **Gson**: JSON serialization
- **Jetpack Compose**: Modern declarative UI
- **Material 3**: Latest Material Design components
- **Kotlin Coroutines & Flow**: Asynchronous programming

## API

This app uses the [ZenQuotes API](https://zenquotes.io/) which provides:
- Free motivational quotes
- No authentication required
- Daily quote endpoint
- Random quote endpoint

## How It Works

### 1. App Launch
- MainActivity requests notification permissions (Android 13+)
- QuoteViewModel initializes and schedules periodic WorkManager task
- Checks if a new quote needs to be fetched (24-hour interval)
- Displays cached quote from Room database immediately

### 2. Background Fetching
- WorkManager runs QuoteFetchWorker every 24 hours
- Only executes when device has internet connection
- Fetches quote from ZenQuotes API
- Saves to Room database with current timestamp
- Sends notification with quote preview
- Cleans up old quotes (keeps last 10)

### 3. Manual Refresh
- User taps floating action button
- Triggers OneTimeWorkRequest immediately
- Updates UI with loading state
- Fetches new quote and updates database
- Shows error message if offline

### 4. Offline Mode
- App reads from local Room database
- Shows last cached quote with "offline" indicator
- No crashes or errors when disconnected
- Automatically syncs when connection restored

## Permissions

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

## Building the App

### Prerequisites
- Android Studio Hedgehog or later
- Gradle 8.13+
- Kotlin 2.0.21
- Min SDK: 24 (Android 7.0)
- Target SDK: 36

### Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run on connected device
./gradlew installDebug
```

## Testing

### Manual Testing Steps

1. **First Launch**:
   - Open app
   - Grant notification permission
   - Verify quote loads (or shows loading state)

2. **Manual Refresh**:
   - Tap floating action button
   - Verify new quote fetches
   - Check notification appears

3. **Offline Mode**:
   - Enable airplane mode
   - Reopen app
   - Verify cached quote displays
   - Check "offline" message shown

4. **Background Sync**:
   - Wait 24 hours (or use WorkManager testing)
   - Verify notification appears
   - Open app to see new quote

5. **Device Restart**:
   - Restart device
   - Wait for scheduled time
   - Verify WorkManager still runs

## Future Enhancements

- [ ] Add quote categories (motivation, wisdom, humor)
- [ ] Favorite quotes feature
- [ ] Share quote to social media
- [ ] Custom notification time selection
- [ ] Widget support
- [ ] Quote history view
- [ ] Dark mode themes
- [ ] Multiple quote sources
- [ ] Quote of the week/month

## Architecture Decisions

### Why WorkManager?
- Guaranteed execution even after app closure
- Survives device reboots
- Handles network constraints automatically
- Battery-efficient background processing

### Why Room?
- Type-safe database queries
- Compile-time SQL validation
- Flow support for reactive UI
- Easy migrations

### Why MVVM?
- Clear separation of concerns
- Testable business logic
- Reactive UI updates with StateFlow
- Compose-friendly architecture

## License

This project is open source and available for learning purposes.

## Credits

- Quotes provided by [ZenQuotes API](https://zenquotes.io/)
- Built with Jetpack Compose and Material 3
- Icons from Material Icons

---

Made with ❤️ for daily motivation
