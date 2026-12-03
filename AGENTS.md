Coding agent instructions for KiriTube, Project Kousaka’s Android 4.0+ fork of notPipe.

## Project Overview

KiriTube selects among configurable backend instances for YouTube metadata and playback. Preserve the registry, fallback behavior, account support and HTTP endpoints including IP addresses with nonstandard ports.

## Build & Test Commands

Use JDK 8, Gradle wrapper 3.3, Android Gradle plugin 2.3.2, compile and target SDK 25, Build Tools 25.0.0 and minimum SDK 14. Run `bash gradlew assembleDebug`. See TESTING.md for emulator verification.

## Code Style Guidelines

### Java Version
- Keep source compatible with the project’s Android Gradle plugin and the API 14 runtime.
- Use `ArrayList<Type>()` not `ArrayList<>()`
- Use `String.format()` for string formatting

### Naming Conventions
- **Packages**: `sis.kousaka.kiritube.*` (lowercase)
- **Classes**: PascalCase (e.g., `VideoAdapter`, `HttpClient`)
- **Methods/Variables**: camelCase (e.g., `getVideoUrl`, `videoInstances`)
- **Constants**: UPPER_SNAKE_CASE (e.g., `USER_AGENT`, `TIMEOUT`)
- **Interfaces**: PascalCase nouns (e.g., `Metadata`, `VideoStream`)

### Imports
- Android imports first (sorted alphabetically)
- Followed by `java.*` imports
- Followed by third-party imports (e.g., `cc.nnproject.json.*`)
- Followed by project imports (`sis.kousaka.kiritube.*`)
- No wildcard imports

### Formatting
- Indent: 4 spaces (no tabs)
- Line length: ~120 characters
- Opening braces on same line
- Blank line between methods and between import groups

### Javadoc Comments
- Classes should have a Javadoc header:
  ```java
  /**
   * Created by [Name] on [Date].
   * [Description of class purpose]
   */
  ```
- Public methods should have Javadoc documenting parameters and return values
- No inline comments in method bodies unless absolutely necessary

### Error Handling
- Use checked exceptions (`IOException`) for network/IO operations
- Wrap exceptions in result objects for AsyncTask (see `SearchResult` pattern)
- Log errors with `e.printStackTrace()` in background threads
- Show user-friendly errors via `Toast.makeText()`
- Use `IllegalStateException` for programming errors (e.g., Manager not initialized)

### Memory Management
- Clear image caches on `onDestroy()` and `onLowMemory()`
- Call `System.gc()` before opening new activities when appropriate

### API Architecture
- All API implementations implement capability interfaces (`Metadata`, `VideoStream`)
- The `Manager` singleton provides random instance selection via capability
- Use the Manager to get API instances, never instantiate directly in activities

### Network Operations
- Always use `HttpClient` for HTTP requests
- Use `HttpRequest.Builder` for building requests with parameters/bodies
- All network operations must be on background threads (AsyncTask)
- Timeout is defined in `HttpClient.TIMEOUT`

### UI Conventions
- Activities extend `Activity` (not AppCompatActivity for legacy support)
- Use `findViewById()` with explicit casts: `(TextView) findViewById(R.id.view)`
- Use `R.layout.*` for layouts, `R.id.*` for view IDs

### JSON Handling
- Use the bundled NNJSON library (`cc.nnproject.json.*`)
- `JSON.getObject(String)` for parsing JSON objects
- `JSON.getArray(String)` for parsing JSON arrays

### ProGuard
- Release builds use ProGuard with optimization
- Configuration in `app/proguard-rules.pro`

## Project Structure

```
app/src/main/java/sis/kousaka/kiritube/
├── api/           # API implementations (Invidious, Yt2009, YtApiLegacy)
│   ├── Manager.java    # Singleton managing API instances
│   ├── Metadata.java   # Interface for search/video/comments/popular videos
│   └── VideoStream.java # Interface for video URL retrieval
├── data/          # Data models (Video, VideoInfo, Comment)
├── http/          # HTTP client and utilities
├── ui/            # UI adapters and custom views
└── util/          # Utility classes (ImageLoader)
```

## Important Notes

- Never modify the `cc.nnproject.json` package - it's a bundled library
- Leave platform HTTPS certificate and hostname validation enabled.
- Preserve both HTTP and HTTPS URLs as configured, including registry URLs.
- Use native DeviceDefault styling and `Build.VERSION.SDK_INT` for post-ICS API checks.
