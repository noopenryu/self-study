# Self-Study

An offline-first Android learning app built with Kotlin and Jetpack Compose for distraction-free study across **Algorithms & Data Structures (DSA)**, **Mathematics**, and **History**.

All articles, LaTeX math, syntax-highlighted code blocks, images, and search metadata are pre-processed and bundled offline into the app—requiring **no external APIs, network requests, or runtime web scraping**.

---

## Reference Data & VNOI Wiki Attribution

The **Algorithms & Data Structures (DSA)** curriculum in this app—covering **208 articles**, topic categories, and competitive programming study roadmaps—uses [**VNOI Wiki**](https://github.com/VNOI-Admin/vnoi_wiki) ([wiki.vnoi.info](https://wiki.vnoi.info/)) created by the **VNOI (Vietnam Olympiad in Informatics)** community as its reference dataset.

### How VNOI Wiki Data Is Integrated

1. **Source Ingestion (`tools/wiki-builder/build.mjs`)**  
   Reads Markdown articles along with `articles.md` (category index) and `roadmap.md` (guided learning paths) from `vnoi_wiki/`, combined with custom subject packs under `content/`.
2. **Offline Pre-Rendering & Media Optimization**  
   - Converts Markdown to self-contained HTML (`markdown-it`, `markdown-it-container`, `markdown-it-footnote`, `gray-matter`).
   - Pre-renders LaTeX math expressions via **KaTeX** and syntax-highlights code blocks via **highlight.js**.
   - Optimizes and prunes referenced images/animations using `tools/wiki-builder/optimize_media.py`.
3. **App Bundling (`app/src/main/assets/wiki/`)**  
   Outputs pre-rendered HTML files (`articles/`), optimized media (`media/`), local KaTeX CSS/WOFF2 fonts (`vendor/katex/`), reader styling/scripts (`reader/`), and a compressed Room database seed (`wiki_seed.json.gz`).

> **Note:** The raw `vnoi_wiki/` source clone is excluded via `.gitignore`, while the pre-built offline assets in `app/src/main/assets/wiki/` are committed in this repository so the Android project builds and runs immediately without extra setup.

### Bundled Content Overview

| Subject | ID | Articles | Source & Scope |
| --- | --- | ---: | --- |
| **Toán học (Mathematics)** | `math` | 21 | `content/math/` — THCS, THPT & University theorems, history & timelines |
| **Thuật toán (DSA)** | `dsa` | 208 | Built from [`VNOI-Admin/vnoi_wiki`](https://github.com/VNOI-Admin/vnoi_wiki) — algorithms, data structures & roadmaps |
| **Lịch sử (History)** | `history` | 183 | `content/history/` — Vietnam (968–1945) & Qing Dynasty China (1616–1912) |
| **Total** | — | **412** | **53 categories** · **39 roadmap sections** across **3 subjects** |

---

## Features

- **100% Offline Reading**: Bundled HTML articles, KaTeX CSS/WOFF2 fonts, diagrams/GIFs/videos, and `wiki_seed.json.gz`.
- **Rich Article Reader**:
  - Custom offline WebView (`OfflineWikiWebView`, `reader.css`, `reader.js`) with KaTeX math rendering and syntax-highlighted code blocks.
  - **Table of Contents** bottom sheet for quick section jumping.
  - **Zoomable Image Lightbox** supporting pinch-to-zoom and animated GIF/WebP playback.
  - **Customizable Appearance**: `System`, `Light`, `Sepia`, `Dark`, and `AMOLED` themes; `Sans` / `Serif` font families; adjustable font size & line height; Material You dynamic color toggle.
- **Fast Vietnamese-Aware Search**: Room **FTS4** full-text search paired with Vietnamese diacritic normalization (`VietnameseNormalizer`) and recent search history.
- **Study Progress & Notes**:
  - Guided **Learn** roadmaps, **Topics** explorer, and **Saved** hub.
  - Bookmarks, completion progress tracking, resume reading, and per-article personal study notes.
- **Extensible Subject Architecture**: Additional subjects can be added declaratively via `content/subjects.json` and `content/<subject>/manifest.json`.

---

## Tech Stack

- **Language & Build**: Kotlin `2.2.10`, Android Gradle Plugin `9.5.3`, Java 11 compile target
- **SDK**: `minSdk = 37`, `compileSdk = 37`, `targetSdk = 37` (Android 17+)
- **UI & Navigation**: Jetpack Compose (BOM `2026.02.01`), Material 3, Navigation 3 (`1.2.2`)
- **Storage & Search**: Room `2.8.5` (KSP `2.3.14`, FTS4), DataStore Preferences `1.3.0`, AndroidX WebKit `1.18.0`
- **Async & Serialization**: Kotlin Coroutines & Flow, `kotlinx.serialization`
- **Offline Content Builder**: Node.js (`markdown-it`, `katex`, `highlight.js`, `gray-matter`) + Python (`optimize_media.py`)

---

## Project Structure

```text
.
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── assets/wiki/          # Pre-built offline HTML, media, KaTeX vendor & wiki_seed.json.gz
│       └── java/com/space/fandroid/
│           ├── data/             # Room DB + FTS4, DataStore preferences, seed importer, repository
│           ├── di/               # AppContainer dependency wiring
│           └── ui/               # Navigation 3, Learn/Topics/Search/Saved screens & offline reader
├── content/
│   ├── subjects.json             # Subject registry (math, dsa, history)
│   ├── math/                     # Custom Mathematics articles & manifest
│   └── history/                  # Custom History articles, media & manifest
└── tools/wiki-builder/
    ├── build.mjs                 # Static HTML, KaTeX & wiki_seed.json.gz generator
    └── optimize_media.py         # Image/GIF optimization pipeline
```

---

## Getting Started

### Build & Run the Android App

Pre-built offline wiki assets are already included in `app/src/main/assets/wiki/`, so you can build directly:

```bash
git clone https://github.com/noopenryu/self-study.git
cd self-study
./gradlew assembleDebug
```

Or open the project in **Android Studio** and run the `app` configuration on an Android 17+ (API 37) device or emulator.

### Rebuild / Sync Offline Content (Optional)

If you want to update the VNOI Wiki source or regenerate assets after editing `content/`:

```bash
git clone https://github.com/VNOI-Admin/vnoi_wiki.git vnoi_wiki
cd tools/wiki-builder
npm install
npm run build
```

---

## Acknowledgments

Special thanks to [**VNOI**](https://wiki.vnoi.info/) and all contributors to [**VNOI-Admin/vnoi_wiki**](https://github.com/VNOI-Admin/vnoi_wiki) for creating and maintaining an open, high-quality Vietnamese library of algorithms and competitive programming knowledge.

*This is an unofficial offline mobile self-study application built using VNOI Wiki as reference data.*
