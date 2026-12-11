# Self-Study offline learning android app

## 1. Project overview
Building an extensible offline-first Android app (**Self-Study**) for learning Mathematics (Junior High / THCS through University, with storytelling history & timelines) and DSA (VNOI Wiki), designed so additional subjects like History can be added via `content/<subject>/manifest.json`.
- **Remote content pack, offline after first download:** Built articles/media/seed are published as a GitHub Release asset (`content-v<N>` on `noopenryu/self-study`, via `tools/wiki-builder/publish-content.mjs`) and downloaded+sha256-verified+extracted to `filesDir/wiki/` on first run (`RemoteContentManager`). Only the ~0.5 MB reader shell + KaTeX vendor stay in `app/src/main/assets/wiki/`. No runtime web scraping of source sites.
- **Core Goal:** Provide a fast, distraction-free mobile reading and study experience with full-text search, proper LaTeX math rendering, storytelling historical cards & timelines, syntax-highlighted code blocks, and personal learning progress tracking.

## 2. Techstack
- Language: Kotlin (native Android app)
- UI Framework: Jetpack Compose + Navigation 3 + Material 3
- Support device: Samsung Galaxy S23 Ultra / Android 17+ (`minSdk = 37`, `compileSdk = 37`)
- Asynchronous Work: Kotlin Coroutines & Flow
- Local database: Room (v2 with FTS4 search) + DataStore Preferences
