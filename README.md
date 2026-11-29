# CricScore

**CricScore** is a clean, offline-first cricket scoring app built for local, gully, box, and friendly cricket matches. Whether you are playing a quick 5-over game with friends or a full 11-a-side match, CricScore makes ball-by-ball scoring effortless, accurate, and easy to track from the first ball to the final scorecard.

Designed with Material 3 in both **Light Mode** and **Dark Mode**, everything stays saved locally on your phone with zero sign-up or internet connection required.

---

## Key Features

### Easy Match Setup & Flexible Toss
- **Custom Match Rules**: Set team names, players per team, and total overs before every match.
- **Common Player Support**: Add a shared player who plays for both teams when you are short on players.
- **Ground Rule Toggles (`1D` / `2D`)**: Enable or disable 1-run and 2-run dot options (scoring runs without rotating the strike) to match local ground rules.
- **Interactive Toss & Toss Only Mode**: Flip a digital coin to decide who bats or bowls first, skip the toss whenever needed, or use **Toss Only** right from the Home screen—with an option to jump straight into a match afterward.

### Live Ball-by-Ball Scoring
- **Complete Run & Extra Controls**: Record `0`, `1`, `2`, `3`, `4`, `6`, `1D`, `2D`, Wides (`WD` + extra runs), and No Balls (`NB` + extra runs including `NB + 1D` and `NB + 2D`).
- **Detailed Wicket Tracking**: Log Bowled, Caught, LBW, Run Out, Stumped, Hit Wicket, and **Retired Out** (a retired batter can return to bat after at least one wicket falls).
- **This Over Tracker**: See every ball of the current over as color-coded circles along with a live **Over Runs** counter.
- **Smart Strike & Over Handling**: Automatic strike rotation on odd runs and at the end of each over, manual batter swap button, automatic maiden over detection, and live target chase updates in the second innings.
- **50-Step Undo**: Instantly fix a mis-tap without messing up scores, overs, or individual player stats.
- **Super Over Support**: When a match ends in a tie, start a 1-over Super Over decider and keep both main match and Super Over scorecards together.
- **Auto-Save & Match Recovery**: Live match progress is automatically saved after every ball. If your screen rotates or the app closes mid-game, you can resume right from where you left off on the Home screen.

### Saved Players & Career Stats
- **Reusable Player Roster**: Save players once (individually or comma-separated) in the **Add Players** tab and pick them quickly using tap chips or autocomplete during team setup.
- **Player Career Stats**: Tap any saved player to view overall and match-by-match batting, bowling, fielding, and Super Over statistics.
- **Edit Player Name Without Losing Stats**: Rename a saved player anytime—past match records remain untouched, and the player's career stats stay linked across both their earlier and new names.

### Results, History & PDF Scorecards
- **Full Match Scorecard**: View complete batting, bowling, fielding, and Super Over breakdowns after the match, or open any past match from **Match History** and the Home screen's **Latest Result** card.
- **One-Tap Rematch**: Start another match immediately with the same teams and players.
- **Shareable PDF Reports**: Generate and share clean, multi-page A4 PDF scorecards directly from any match result.

### Smooth Navigation & Themes
- **Swipeable Bottom Pill Navigation**: Switch smoothly between **Home**, **Add Players**, and **Basic Rules** by tapping or swiping.
- **Light & Dark Mode**: Toggle between Light and Dark themes right from the Home screen footer.

---

## How a Match Works

1. **Set Up Match**: Enter team names, players per team, overs, and optional local rules (`Common Player`, `1D`/`2D`).
2. **Pick Squads**: Enter names manually or tap saved player chips to fill Team A and Team B quickly.
3. **Flip the Coin**: Run the toss (or skip it) and choose who bats first.
4. **Score Live**: Select the Striker, Non-Striker, and Bowler, and tap runs, extras, or wickets ball by ball.
5. **View & Share Result**: Inspect the complete scorecard, start a rematch, revisit it anytime in Match History, or export it as a PDF.

---

## Built With

- **Language**: Java
- **UI**: Android Material Components 3
- **Local Storage**: Room Database & SharedPreferences
- **Serialization**: Gson
- **PDF Export**: Android `PdfDocument`
