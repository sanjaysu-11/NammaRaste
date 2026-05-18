# Namma-Raste Reporter 🛣️
### MindMatrix VTU Internship Program — Project #82
**Android App Development using GenAI**

---

## Project Overview
Namma-Raste is a one-click infrastructure reporting app. Citizens can report potholes,
broken streetlights, blocked drains, and damaged signs — fully offline, no internet needed.
All data is stored locally on the device using Room database.

---

## Tech Stack
| Component       | Technology                    |
|-----------------|-------------------------------|
| Language        | Kotlin                        |
| Camera          | CameraX (camera-core 1.3.1)   |
| Local Database  | Room (SQLite)                 |
| Auth            | SharedPreferences (local)     |
| Location        | FusedLocationProviderClient   |
| Architecture    | MVVM + Repository Pattern     |
| Navigation      | Jetpack Navigation Component  |
| UI              | Material Design 3             |

> ✅ No Firebase. No internet required. All data stays on device.

---

## Project Structure
```
app/src/main/
├── java/com/nammaraste/reporter/
│   ├── data/
│   │   ├── local/
│   │   │   ├── ReportDao.kt          ← Room DAO (all DB queries)
│   │   │   └── ReportDatabase.kt     ← Room DB singleton + Converters
│   │   ├── model/
│   │   │   └── Report.kt             ← Data class + Enums
│   │   └── repository/
│   │       └── ReportRepository.kt   ← Local-only Room operations
│   ├── ui/
│   │   ├── LoginActivity.kt          ← Local SharedPreferences login
│   │   ├── MainActivity.kt           ← BottomNav host
│   │   ├── report/
│   │   │   ├── ReportFragment.kt     ← Camera + Submit (3 clicks)
│   │   │   └── ReportViewModel.kt    ← State + GPS + Room submission
│   │   ├── tracker/
│   │   │   └── TrackerFragment.kt    ← Ticket ID lookup from Room DB
│   │   └── history/
│   │       └── HistoryFragment.kt    ← LiveData list from Room
│   └── utils/
│       ├── TicketIdGenerator.kt      ← Unique NR-XXXXXX IDs
│       ├── LocationHelper.kt         ← FusedLocation + Geocoder
│       └── PermissionHelper.kt       ← Camera + Location perms
└── res/
    ├── layout/                       ← XML layouts
    ├── navigation/nav_graph.xml
    ├── menu/bottom_nav_menu.xml
    └── values/ (strings, colors, themes)
```

---

## Setup Instructions

### Step 1: Open in Android Studio
1. Open **Android Studio Hedgehog** or newer
2. Open this folder as a project
3. Wait for Gradle sync — no extra setup needed!

### Step 2: Run
1. Connect an Android device (API 24+) or start an emulator
2. Click ▶ Run

> No `google-services.json` needed. No Firebase Console. Just run!

---

## App Flow (3-Click Report)
```
Click 1: Tap "Capture Photo"    → CameraX takes photo
Click 2: Select Issue Type      → Pothole / Light / Drain / Sign
Click 3: Tap "Submit Report"    → Saved to local Room DB instantly
```
GPS and timestamp are logged **automatically**.

---

## How Local Storage Works
- **Room DB** (`namma_raste_local_db`) stores every report permanently on the device
- **LiveData** keeps the History screen updated in real time
- **Ticket ID** is generated from timestamp, guaranteed unique per session
- **Photos** are saved to app's private files directory
- **Login** uses SharedPreferences — username/password stored locally

---

## Success Criteria Checklist
- [x] Report saved in local Room DB in under 3 clicks
- [x] Unique, non-repeating Ticket ID (NR-XXXXXX) per report
- [x] CameraX preview — no lag on mid-range devices
- [x] Standard Kotlin naming conventions throughout
- [x] No Firebase / No internet required
- [x] Simple local login to prevent spam

---

*MindMatrix VTU Internship Program · Project #82*
