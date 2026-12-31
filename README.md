# Youtube Data

An Android Kotlin app that queries the YouTube Data API v3 for searching videos and browsing popular videos.

## Setup

1. Copy `local.properties.example` to `local.properties` (gitignored).
2. Set your Android SDK path and YouTube Data API v3 key:

```properties
sdk.dir=C:\\Android
YOUTUBE_API_KEY=your_youtube_data_api_v3_key_here
```

Alternatively, export `YOUTUBE_API_KEY` in your environment before building.

## Build & Test

```bash
./gradlew assembleDebug testDebugUnitTest
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest
```
