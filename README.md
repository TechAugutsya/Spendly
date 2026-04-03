# Spendly

Spendly is a personal finance companion Android app built in Kotlin with Jetpack Compose, Room, and Hilt. It is designed around quick daily check-ins: users can capture transactions, review spending patterns, monitor a monthly savings goal, and understand trends through lightweight mobile-first insights.

## What's Included

- Dashboard with current balance, total income, total expenses, savings rate, weekly spend chart, category breakdown, and recent activity
- Transaction management with add, edit, delete, search, and income/expense filtering
- Goal feature with an adjustable monthly savings target plus a no-spend streak challenge
- Insights screen with weekly comparison, top spending category, monthly income-versus-expense trend, and daily spend pulse
- Room-backed local persistence with seeded categories, a starter goal, and sample transactions for demo-friendly first launch
- Optional enhancements: theme selection, reminder settings with configurable time, small animated UI transitions, offline-first local behavior, and multi-currency support

## Assignment Coverage

### 1. Home Dashboard
- Current balance, total income, total expenses, and savings goal progress
- Weekly trend visualization
- Recent activity section with edit/delete access

### 2. Transaction Tracking
- Add, edit, and delete transactions
- Search and filter transaction history
- Structured mobile-friendly entry form with validation, loading, and error feedback

### 3. Goal or Challenge Feature
- Monthly savings goal
- No-spend streak for habit motivation

### 4. Insights Screen
- Highest spending category
- Weekly comparison
- Category breakdown
- Daily average spending insight

### 5. Smooth Mobile UX
- Bottom navigation and clear screen hierarchy
- Empty states and swipe interactions
- Validation feedback and loading UI in the transaction editor
- Touch-friendly controls and responsive Compose layouts

### 6. Local Data Handling
- Room database for transactions, goals, and categories
- DataStore for theme, reminder, and currency preferences

### 7. Code Structure and State Management
- Screen/view model/repository separation
- Shared reusable UI components
- StateFlow-based UI state and local persistence

## Tech Stack

- Kotlin
- Jetpack Compose
- Navigation Compose
- Room
- Hilt
- Material 3
- DataStore

## Project Structure

- `app/src/main/java/com/example/spendly/MainActivity.kt`: root navigation and app shell
- `app/src/main/java/com/example/spendly/ui/`: screens, view models, and shared finance UI helpers
- `app/src/main/java/com/example/spendly/data/local/`: Room database, entities, converters, and DAOs
- `app/src/main/java/com/example/spendly/data/repository/`: repository layer for transactions, categories, and goals
- `app/src/main/java/com/example/spendly/di/`: dependency injection setup

## Setup

1. Open the project in Android Studio.
2. Let Gradle sync finish.
3. Run the `app` configuration on an emulator or Android device.

To build from the terminal:

```powershell
.\gradlew.bat assembleDebug
```

## Product Decisions

- The app is intentionally lightweight and personal, not bank-like. The home dashboard favors clarity over dense analytics.
- The goal system focuses on a monthly savings target because it is easy to understand and fits daily money tracking habits.
- A no-spend streak is included as the engagement feature to make progress feel more motivating without adding gamification noise.
- Search and filtering live in the transaction history screen so the dashboard stays clean and glanceable.
- Settings are intentionally simple: theme, reminders, and currency are grouped into one lightweight settings tab.

## Data Handling

- All app data is stored locally with Room.
- Default categories and sample data are inserted on first launch to make the experience evaluable immediately.
- The monthly goal target can be adjusted from the dashboard and is persisted locally.
- User experience preferences such as theme, reminder time, currency, and budget guide are persisted with DataStore.
- Preferred currency is applied across dashboard, transactions, goals, and insights.

## Assumptions

- A single active savings goal is sufficient for this assignment.
- Goal progress is based on the current month's net savings, which keeps the feature simple and understandable.
- Since this is a finance companion rather than a banking integration, transactions are manually entered by the user.
- Daily reminders use local notifications; on Android 13+ the user must grant notification permission.
- Multi-currency converts displayed values using bundled reference exchange rates; it does not use live forex updates.

## Build Verification

- Build command: `.\gradlew.bat assembleDebug`
- Debug APK output is expected at `app/build/outputs/apk/debug/app-debug.apk`
- If terminal builds fail, verify your local Android Studio JDK/JBR path is configured correctly for Android 35 tooling
