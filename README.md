<div align="center">

# 🏏 CricScore

**Simple, fast, offline-first cricket scoring for local, gully, box, and friendly matches.**

[![Version](https://img.shields.io/badge/Version-2.0-1F5D2B?style=flat-square)](#)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024--36)-3DDC84?style=flat-square&logo=android&logoColor=white)](#)
[![Java](https://img.shields.io/badge/Java-11-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](#)
[![Material 3](https://img.shields.io/badge/UI-Material%203-6750A4?style=flat-square)](#)
[![Offline](https://img.shields.io/badge/Offline--First-No%20Ads%20%7C%20No%20Sign--Up-00531D?style=flat-square)](#)

*From the toss to the final ball, track every run, extra, wicket, Super Over, and player career stat—right on your phone or tablet.*

</div>

---

## ✨ Why CricScore?

Most cricket scoring apps are cluttered with logins, ads, or slow online syncs. **CricScore** is built to be opened right at the pitch and used in seconds:

- **100% Offline & Private** — No `INTERNET` permission, no accounts, no ads, and no tracking. Every match and player stays safely on your device.
- **Built for Real Local Rules** — Supports `Common Player`, `1D` / `2D` dot-run buttons, `Retired Out` returns, `Skip Toss`, and standalone `Toss Only`.
- **Works Great Everywhere** — Material 3 **Light Mode** & **Dark Mode**, Android 15/16 edge-to-edge system bars, and responsive layouts for **phones and tablets** (including a two-column scoring console on wide screens).

---

## 🚀 Key Features

### Match Setup & Flexible Toss
- **Custom Match Parameters** — Set team names, players per team, and total overs with full input validation (duplicate teams/players, minimum players & overs).
- **Common Player Support** — Add a shared player who plays for both teams when you are short on numbers.
- **Ground Rule Toggles (`1D` / `2D`)** — Turn 1-run and 2-run dot buttons (runs scored without rotating strike) on or off per match.
- **Interactive Coin Toss** — Animated Heads/Tails coin flip with Bat/Bowl choice, **Skip Toss**, and a standalone **Toss Only** mode on the Home screen that lets you jump straight into a match after flipping.

### Live Ball-by-Ball Scoring
- **Full Scoring Controls** — Record `0`, `1`, `2`, `3`, `4`, `6`, `1D`, `2D`, Wides (`WD` + extra runs with proper strike rotation), and No Balls (`NB` + extra runs including `NB + 1D` and `NB + 2D`).
- **Complete Wicket Tracking** — Log Bowled, Caught, LBW, Run Out, Stumped, Hit Wicket, and **Retired Out** (a retired batter can return only after at least one wicket falls).
- **This Over Tracker** — Color-coded ball-by-ball circles (`W`, `4`, `6`, runs, extras) alongside a live **Over Runs** counter.
- **Smart Match Logic** — Automatic strike rotation on odd runs and end of overs, manual batter swap button, accurate maiden over detection, and live second-innings target chase updates.
- **50-Step Undo** — Instantly revert accidental taps with full restoration of scores, overs, wickets, and player statistics.
- **Super Over Tie-Breaker** — Automatically prompts for a 1-over Super Over when scores finish level and saves both scorecards together.
- **Auto-Save & Match Recovery** — Every ball is persisted automatically. If the screen rotates or the app closes mid-game, a **Match in Progress** card appears on Home to resume right where you left off (or discard it safely).
- **Accidental Exit Protection** — Confirmation prompt when pressing Back on the Scoreboard so live progress isn't lost by mistake.

### Saved Players & Career Stats
- **Reusable Player Roster** — Add players individually or comma-separated in the **Add Players** tab.
- **Fast Squad Selection** — Tap quick-pick chips or use autocomplete when filling Team A, Team B, and Common Player slots.
- **Rename Without Losing Stats** — Edit any saved player's name anytime; past match records stay untouched, and career stats remain linked across both earlier and new names (tagged with `Earlier:` and `(as <old name>)`).
- **Career & Match-by-Match Analytics** — Tap any saved player to inspect overall and per-match batting, bowling, fielding, and Super Over performance.

### Results, History & PDF Reports
- **Detailed Scorecards** — Complete batting, bowling, fielding, and Super Over breakdowns right after the match, from **Match History** (with a clean empty state for first-time users), or from the Home screen's clickable **Latest Result** card.
- **One-Tap Rematch** — Replay instantly with the same squads and choose who bats first.
- **Shareable A4 PDF Export** — Generate crisp multi-page PDF scorecards with Android's `PdfDocument` and share them securely through `FileProvider`.

### Design & Navigation
- **Swipeable Floating Pill Navigation** — Smoothly move between **Home**, **Add Players**, and **Basic Rules** with real-time swipe tracking and clean icon transitions.
- **Light & Dark Themes** — Switch themes right from the Home screen footer; your preference is remembered across launches.
- **Flat, Modern Material 3 UI** — Clean border-defined cards, consistent top-left back arrows, and vertical stretch overscroll on Home.
- **Adaptive Tablet Support** — Centered max-width columns (`560dp` / `720dp`) on wide screens and a dedicated **two-column scoring console** on `w720dp+` tablets/landscape screens.

---

## 🔄 How a Match Flows

```mermaid
flowchart LR
    A[Home] --> B[Match Details]
    A --> T[Toss Only]
    T --> B
    B --> C[Team A & Team B Players]
    C --> D{Toss}
    D -->|Flip / Skip| E[Live Scoring]
    E -->|Tie| S[Super Over]
    S --> F[Match Result & PDF]
    E --> F
    F -->|Rematch| E
    F --> G[Match History & Player Stats]
```

---

## 📂 Project Structure

```text
app/src/main/java/com/example/cricscore/
├── CricScoreApp.java               # Applies saved Light/Dark theme at startup
├── MainActivity.java               # Swipeable Home, Add Players & Basic Rules host
├── activity/
│   ├── SplashActivity.java         # Quick animated splash (tap-to-skip, 1.8s)
│   ├── MatchSetupActivity.java     # Teams, overs, player count, Common Player & 1D/2D
│   ├── PlayersSetupActivity.java   # Dynamic squad entry with chips & autocomplete
│   ├── TossActivity.java           # Coin flip, Skip Toss & Toss Only mode
│   ├── ScoringActivity.java        # Ball-by-ball engine, undo, Super Over & auto-save
│   ├── ResultActivity.java         # Scorecard view, Rematch & PDF generation/sharing
│   ├── MatchHistoryActivity.java   # Past matches list, empty state & delete
│   ├── MatchAdapter.java           # RecyclerView adapter for match history
│   └── PlayerStatsActivity.java    # Career & per-match stats (with name aliases)
├── dataBase/
│   ├── AppDatabase.java            # Room database (cricscore_db)
│   ├── MatchDao.java               # Insert, delete & query matches
│   ├── SavedPlayersStore.java      # Saved player roster & rename alias history
│   ├── LiveMatchStore.java         # In-progress match draft persistence
│   ├── ThemeHelper.java            # Light/Dark mode persistence
│   └── EdgeToEdgeHelper.java       # Android 15/16 edge-to-edge insets helper
└── dataTypes/
    └── Match.java                  # Room entity with JSON scorecards & Super Over
```

---

## 🛠️ Tech Stack & Release Readiness

| Layer | Technology |
| :--- | :--- |
| **Language** | Java (JDK 11) |
| **Build System** | Gradle Kotlin DSL (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`) |
| **UI Framework** | Android Material Components 3 (`appcompat`, `material`, `activity`, `constraintlayout`) |
| **Local Storage** | Room Persistence Library (`SQLite`) & `SharedPreferences` |
| **Serialization** | Gson `2.10.1` (`TypeToken.getParameterized` + R8 full-mode keep rules) |
| **PDF Generation** | Android `PdfDocument` + `androidx.core.content.FileProvider` |
| **Release Optimization** | R8 minification, resource shrinking, custom ProGuard rules & configured Auto Backup rules |

---

## 🏗️ Getting Started

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/CricScore.git
   ```
2. **Open in Android Studio**
   - Let Gradle sync dependencies automatically.
3. **Run on an emulator or device**
   - Use the `debug` build variant for everyday development (`▶ Run`).
4. **Build for Google Play**
   - Generate a signed Android App Bundle via **Build → Generate Signed Bundle / APK… → Android App Bundle**.
   - Keep your upload keystore backed up safely outside the repository.

---

## 🔒 Privacy

CricScore collects **zero personal data** and does **not** request internet permission. All saved players, name histories, live match drafts, theme preferences, and completed match scorecards are stored exclusively on your device. PDF scorecards are only shared when you explicitly tap **Share PDF**.

---

<div align="center">

**Made With ❤️ in India**  
App Version `2.0`

</div>
