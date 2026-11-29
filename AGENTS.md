# Self-Study offline learning android app

## 1. Project overview
Building an extensible offline-first Android app (**Self-Study**) for learning Mathematics (Junior High / THCS through University, with storytelling history & timelines) and DSA (VNOI Wiki), designed so additional subjects like History can be added via `content/<subject>/manifest.json`.
- **No external APIs or runtime web scraping:** All articles, KaTeX math, images, and metadata are bundled or pre-processed offline into `app/src/main/assets/wiki/`.
- **Core Goal:** Provide a fast, distraction-free mobile reading and study experience with full-text search, proper LaTeX math rendering, storytelling historical cards & timelines, syntax-highlighted code blocks, and personal learning progress tracking.

## 2. Techstack
- Language: Kotlin (native Android app)
- UI Framework: Jetpack Compose + Navigation 3 + Material 3
- Support device: Samsung Galaxy S23 Ultra / Android 17+ (`minSdk = 37`, `compileSdk = 37`)
- Asynchronous Work: Kotlin Coroutines & Flow
- Local database: Room (v2 with FTS4 search) + DataStore Preferences
