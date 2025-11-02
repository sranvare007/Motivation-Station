# Quick Setup Guide

## Getting Started

### 1. Open Project in Android Studio
```bash
cd /Users/surajranvare/AndroidStudioProjects/DailyQuoteApp
# Open this directory in Android Studio
```

### 2. Sync Gradle
- Android Studio will automatically detect the project
- Click "Sync Now" when prompted
- Wait for dependencies to download

### 3. Build the Project
```bash
./gradlew build
```

### 4. Run on Emulator or Device
- Connect Android device or start emulator
- Click the "Run" button (green triangle) in Android Studio
- Or use command line:
```bash
./gradlew installDebug
adb shell am start -n com.example.dailyquoteapp/.MainActivity
```

## First Run Checklist

When you first launch the app:

1. **Grant Notification Permission**
   - A permission dialog will appear on Android 13+
   - Tap "Allow" to receive daily quote notifications

2. **Wait for Initial Quote**
   - The app will fetch your first quote automatically
   - This requires an internet connection
   - Loading indicator will show during fetch

3. **Test Manual Refresh**
   - Tap the floating action button (refresh icon)
   - Verify a new quote loads
   - Check that a notification appears

4. **Test Offline Mode**
   - Enable airplane mode
   - Close and reopen the app
   - Verify the cached quote still displays

## Testing Background Work

### Option 1: Using WorkManager Testing Library
Add to `build.gradle.kts`:
```kotlin
androidTestImplementation("androidx.work:work-testing:2.9.0")
```

### Option 2: Trigger Work Manually via ADB
```bash
# List all workers
adb shell dumpsys activity service WorkManagerService

# Trigger immediate work
adb shell cmd jobscheduler run -f com.example.dailyquoteapp 1
```

### Option 3: Use Android Studio's Background Task Inspector
1. Open Android Studio
2. Go to View > Tool Windows > App Inspection
3. Select "Background Task Inspector"
4. View scheduled WorkManager tasks

## Debugging Tips

### Check if WorkManager is Scheduled
```kotlin
val workManager = WorkManager.getInstance(context)
val workInfos = workManager.getWorkInfosForUniqueWork(QuoteFetchWorker.WORK_NAME).get()
workInfos.forEach { workInfo ->
    Log.d("WorkManager", "State: ${workInfo.state}")
}
```

### View Room Database Contents
Using Android Studio Database Inspector:
1. Run app on device/emulator
2. View > Tool Windows > App Inspection
3. Select "Database Inspector"
4. Browse `quotes` table

### Check Notifications
```bash
# View notification settings
adb shell dumpsys notification

# Check if app has notification permission
adb shell dumpsys package com.example.dailyquoteapp | grep POST_NOTIFICATIONS
```

### Logcat Filters
Use these logcat tags for debugging:
- `QuoteFetchWorker` - Background fetch logs
- `WorkManager` - Work scheduling logs
- `Room` - Database operations
- `Retrofit` - API calls

## Common Issues

### Issue: Quote not fetching
**Solution**: Check internet connection and API availability
```bash
# Test API manually
curl https://zenquotes.io/api/today
```

### Issue: Notifications not appearing
**Solutions**:
1. Check notification permission granted
2. Verify notification channel created (Android 8+)
3. Check device notification settings
4. Ensure battery optimization not blocking app

### Issue: WorkManager not running after device restart
**Solutions**:
1. Verify `RECEIVE_BOOT_COMPLETED` permission (auto-granted by WorkManager)
2. Check if battery optimization disabled for app
3. Verify WorkManager is scheduled in app startup

### Issue: Build errors with KSP
**Solution**: Clean and rebuild
```bash
./gradlew clean
./gradlew build
```

## Project Configuration

### Minimum Requirements
- **Min SDK**: 24 (Android 7.0 Nougat)
- **Target SDK**: 36
- **Compile SDK**: 36
- **Java Version**: 11
- **Kotlin Version**: 2.0.21

### Key Dependencies Versions
- Room: 2.6.1
- WorkManager: 2.9.0
- Retrofit: 2.11.0
- Compose BOM: 2024.09.00
- Material 3: Latest from BOM

## Running Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest
```

## Creating Release Build

1. Generate signing key:
```bash
keytool -genkey -v -keystore dailyquote.keystore -alias dailyquote -keyalg RSA -keysize 2048 -validity 10000
```

2. Add to `app/build.gradle.kts`:
```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("../dailyquote.keystore")
            storePassword = "your_password"
            keyAlias = "dailyquote"
            keyPassword = "your_password"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

3. Build release APK:
```bash
./gradlew assembleRelease
```

## Next Steps

After successful setup:

1. Customize the UI theme in `ui/theme/Theme.kt`
2. Modify notification text in `QuoteFetchWorker.kt`
3. Change fetch interval in `WorkManagerHelper.kt`
4. Add your own quote API if desired
5. Implement additional features from README.md

## Support

For issues or questions:
1. Check logcat output
2. Review the README.md
3. Verify all dependencies are correctly installed
4. Clean and rebuild the project

---

Happy coding!
