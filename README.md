# Android AIDL Music Player

A two-app Android project demonstrating inter-process communication (IPC) via AIDL (Android Interface Definition Language). **MusicCentral** acts as a bound service that exposes a song catalog, and **MusicClient** binds to it, displays the catalog in a RecyclerView, and streams songs over the network.

## Screenshots

![Music Client](screenshots/screenshot.png)

## How it works

1. **MusicCentral** must be installed first — it declares a custom `dangerous` permission and exposes `MusicCentralService` via an AIDL interface (`SongInfo`)
2. **MusicClient** is installed second — it requests the permission at runtime, then binds to `MusicCentralService` across process boundaries
3. Once bound, the client fetches the full song list via the AIDL stub and displays it
4. Tapping a song starts `MediaPlayerService` (a foreground service inside MusicClient) which streams the MP3 from GitHub and plays it via `MediaPlayer`
5. The notification shows the song title/artist and keeps the service alive while music plays

## Architecture

```
MusicCentral (process 1)              MusicClient (process 2)
─────────────────────────             ──────────────────────────────
MusicCentralService                   MusicServiceUser (Activity)
  └── SongInfo.Stub (AIDL)  ◄──IPC──  └── SongInfo proxy
       getInfoForAllSong()             MusicRecyclerAdapter
       getInfoForSong(i)               MediaPlayerService (foreground)
       getSongURL(i)                     └── MediaPlayer (streaming)
```

**Shared AIDL contract** (`com.example.musiccommon`):
- `SongInfo.aidl` — remote interface definition
- `SongData.java` — `Parcelable` data object (title, artist, thumbnail bitmap)

## Tech stack

- Java
- Android AIDL / bound services / IPC
- `MediaPlayer` with `prepareAsync()` for network streaming
- `NotificationCompat` foreground service (type: `mediaPlayback`)
- AndroidX AppCompat, RecyclerView, CardView, ConstraintLayout

## Requirements

- Android 6.0+ (API 23) for MusicClient
- Android 8.0+ (API 26) for MusicCentral
- Internet connection for song streaming

## Build & Run

Open each project folder separately in Android Studio Ladybug or later.

**Install order matters:**
1. Build and install `MusicCentral` first (no UI — just installs the service)
2. Build and install `MusicClient`
3. Tap **Connect to Service** → grant the permission → tap **List Songs** → tap a song

```
compileSdk  35
targetSdk   35
AGP         9.1.0
Gradle      9.3.1
```
