# Expense Tracker (Android)

A native Android app (Kotlin + Jetpack Compose, Material 3) for tracking daily
expenses by category, with charts and a spending calendar.

## The built APK

➡️ **`ExpenseTracker.apk`** (in this folder, ~13.4 MB) — ready to install.

- Package: `com.rizwan.expensetracker` · **v4.1**
- Min Android: 8.0 (API 26) · Target: Android 14 (API 34)
- Debug-signed (installable directly; not for Play Store upload as-is)

### Install on your phone
1. Copy `ExpenseTracker.apk` to your phone (USB, Google Drive, email to yourself, etc.).
2. Open it with a file manager and tap **Install**.
3. Android will warn about "install from unknown source" — allow it for your file
   manager/browser, then continue.

Or via USB with the SDK's adb:
```bash
adb install -r ExpenseTracker.apk
```

## Features

### Design
- **Solid, opaque cards** — the earlier frosted-glass treatment was removed: translucent
  panels over a gradient gave text an unstable, low-contrast ground.
- **4 themes** — System, Light, Dark, and **Pure Black (OLED)** for true-black
  power saving on AMOLED screens. Switch instantly in Settings; choice persists.
- **Deep indigo hero card**, category halos, and bar charts with tracks.
- **Verified contrast** — all 44 text/background pairs the app draws were
  measured against WCAG 2.1 and every one clears its threshold (4.5:1 body,
  3:1 large). The hero gradient was re-cut deeper because white text on its old
  cyan-blue end measured 2.4:1; calendar heat intensity is capped at 0.70 to
  stay out of the mid-luminance dead zone. Text on computed backgrounds picks
  its ink from that background's measured luminance.
- **Text size setting** — Small / Default / Large / Huge scales every type
  style in the app; the choice persists.
- **Animations** — counting money totals, donut chart sweep-in, staggered bar
  rise, animated budget meter, springy day cells / chips / list rows, press
  feedback on rows and the FAB, and directional slide+fade tab transitions.

### Money
- **Multi-currency** — 14 currencies (₹ INR, $ USD, € EUR, £ GBP, ¥ JPY, AED,
  SAR, AUD, CAD, SGD, CNY, PKR, BDT, LKR) switchable in Settings; every screen
  reformats live. Defaults to your device locale.
- **Monthly budget** — set a budget and the hero card shows a color-coded
  progress meter (green → amber at 85% → red when over).

### Tracking
- **Categories** — Food, Groceries, Travel, Shopping, Bills, Health, Fun,
  Education, Other (each with its own emoji and color).
- **Add expenses** — live amount preview, quick-amount chips (+50/100/200/…),
  category grid, optional note, and a date picker.
- **Home** — animated month total, today's spend, budget meter (now showing
  what's left), search by note or category, category filter chips with a live
  count and subtotal, and a list of recent expenses.
- **Edit & undo** — tap any expense to edit it in place; deleting shows an
  UNDO snackbar so a mis-tap costs nothing.
- **CSV export** — Settings → Export as CSV writes a spreadsheet-ready file and
  opens the system share sheet (you choose where it goes).
- **Charts** — entry count and average-per-entry tiles, a "top category"
  insight card, an animated donut by category (amounts + percentages), and a
  6-month bar chart with the monthly average. Browse any month.
- **Calendar** — a heat-mapped month grid shaded by daily spend, with the
  month total and active-day count; tap any day to see its expenses and total.
- **Local storage** — all data saved on-device (JSON in SharedPreferences).
  No internet, no accounts, no permissions required.

## Project layout

```
app/src/main/java/com/rizwan/expensetracker/
  MainActivity.kt             # Scaffold: top bar, bottom nav, FAB, crossfade tabs
  model/Category.kt           # Category enum (label, emoji, color)
  model/Expense.kt            # Expense data class + JSON (de)serialization
  data/ExpenseRepository.kt   # Expense persistence (SharedPreferences + JSON)
  data/SettingsRepository.kt  # Currency / theme / budget persistence
  ui/ExpenseViewModel.kt      # State, add/delete, settings, derived totals
  ui/Theme.kt                 # 4 theme modes, palette, gradients, LocalIsOled
  ui/ColorUtils.kt            # Luminance-based ink picking + per-theme tints
  ui/Format.kt                # Reactive multi-currency formatting
  ui/components/Glass.kt      # GlassCard + AnimatedMoney
  ui/components/Charts.kt     # Animated DonutChart + BarChart (Compose Canvas)
  ui/screens/                 # Home, AddExpense, Charts, Calendar, Settings, DatePicker
```

## Rebuilding from source

This project was built with a deliberately conservative toolchain:

- **JDK 11** (required — see note below)
- Android Gradle Plugin **7.4.2**, Gradle **7.6.4**
- Kotlin **1.8.20**, Compose Compiler **1.4.6**, Compose BOM **2023.06.01**

From this folder, with `JAVA_HOME` pointing at a JDK 11:
```bash
./gradlew assembleDebug
```
The APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

### Why JDK 11 and older AGP?

The build machine's sandbox blocks AF_UNIX (Unix-domain) sockets. JDK 17/21 use
AF_UNIX for the NIO selector's internal wakeup pipe, so Gradle can't even start
there ("Unable to establish loopback connection"). JDK 11 uses a TCP-loopback
selector, which works — and AGP 7.4.2 is the newest AGP that runs on JDK 11.

On a normal machine without that restriction you can modernize freely: bump to
AGP 8.x / Gradle 8.x / Kotlin 2.x and build with the JDK bundled in Android
Studio. If you open this project in Android Studio, set the Gradle JDK to a
JDK 11–17 (Settings → Build Tools → Gradle) if the bundled JDK is newer.
