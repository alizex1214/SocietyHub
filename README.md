# SocietyHub - Multi-Society Platform (Android, Java + XML)

One app for **students** and **society admins** across many university societies (Arts, Dramatics, Sports, Media, Debating, Music, Computing). No backend: data lives in local SQLite and SharedPreferences.

| Assignment | What it covers | Where |
|---|---|---|
| 1 | Feasibility study | [`docs/FEASIBILITY_STUDY.md`](docs/FEASIBILITY_STUDY.md) |
| 2 | Splash, Login, Register (Student / Admin), Forgot/Reset password, role-based Dashboard grid, Profile + Logout, session persistence | `ui/splash`, `ui/auth`, `ui/main` |
| 3 | RecyclerView adapters, SQLite data, options/context/popup menus, tabs, navigation drawer | `ui/broadcast`, `ui/society`, `ui/notifications`, `res/menu` |

Architecture and data model: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md). Git steps: [`docs/GITHUB_WORKFLOW.md`](docs/GITHUB_WORKFLOW.md).

## Demo accounts (password for all: `Demo123`)
| Role | Email | What you can do |
|---|---|---|
| Student | `student@society.edu` | Already joined Dramatics + Sports. Join more, view Broadcast, leave societies |
| Society Admin | `admin@society.edu` | Admin of **Dramatics Society**. Post news/events, see and remove members |

You can also register new accounts as Student or Society Admin (admins choose the society they manage).

## What changed in v2.1 (professional theme and completion pass)
- Navy / teal palette with a matching **dark theme** (`values-night/colors.xml`, `Theme.MaterialComponents.DayNight`).
- Emoji icons replaced by vector icons (dashboard tiles, drawer, toolbar, splash, launcher).
- Layout and menu text moved into `strings.xml`.
- `Validator` is now pure Java and covered by JUnit tests (`app/src/test`). Run with **Gradle > app > Tasks > verification > test**.
- `allowBackup` disabled so the local database is not copied to cloud backups.

## Run locally (Android Studio)
1. Install **Android Studio Koala (2024.1) or newer** (bundles JDK 17).
2. **File > Open** the `SocietyHub` folder (the one with `settings.gradle`). Wait for Gradle sync (needs internet the first time).
   - Missing wrapper? Accept the prompt to use Gradle 8.7, or run `gradle wrapper --gradle-version 8.7`.
   - Missing SDK 34? **Tools > SDK Manager > Android 14 (API 34)**.
3. Create an emulator (Pixel, API 34) in **Device Manager**, or use a USB-debugging phone.
4. Press **Run**.
5. **Important:** if you ran an older version of this app, uninstall it first (or Wipe Data) so the new database is created.

## Pages
**Student:** Dashboard, **Broadcast**, **My Societies**, **Join Society**, Notifications, Profile
**Society Admin:** Dashboard, **Broadcast**, **Post Update**, **Society Members**, Notifications, Profile

| Page | What it does | Android concept shown |
|---|---|---|
| Broadcast | News and events from all societies; tabs All / My Societies | TabLayout + ViewPager2, RecyclerView + custom adapter, popup menu (Save / Share) |
| Join Society | Societies you have not joined, with a Join button | RecyclerView, adapter click listeners |
| My Societies | Joined societies; tap for details, long-press to leave | Context menu |
| Post Update (admin) | Publish News or Event (date picker, location) | Input controls, validation, DatePickerDialog |
| Society Members (admin) | Members of your society; email / copy / remove | Context menu, SQLite joins |
| Notifications | Alerts when your societies post; tap to mark read | Adapter, SQLite update |
| Profile | Account details, notification switch, Logout | ConstraintLayout, SharedPreferences |
| Toolbar menu | Refresh, mark all read, about, logout | Options menu |
| Side drawer | Different items for students and admins | NavigationView + DrawerLayout |

## Navigation flow
```
Splash --+-- session? --> MainActivity
         +-- no -------> Login --> Register (Student or Admin) --> back to Login
                          |  +--> Forgot --> Reset --> Login
                          v success
                    MainActivity (Toolbar + Drawer)
        STUDENT: Dashboard -> Broadcast | My Societies | Join Society | Notifications | Profile
        ADMIN:   Dashboard -> Broadcast | Post Update | Society Members | Notifications | Profile
                          Profile / drawer / toolbar -> Logout -> Login
```
Back button: closes the drawer, then returns to Dashboard, then exits.

## Demo walkthrough (teacher demo)
1. Log in as **admin@society.edu**, open **Post Update**, publish an Event for the Dramatics Society, then log out.
2. Log in as **student@society.edu**: the new post is on **Broadcast** (and in **Notifications**).
3. Open **Join Society**, join Media Society, then see it under **My Societies** and in the "My Societies" tab on Broadcast.
4. Long-press a society in My Societies to leave it.

## Phased plan
| Phase | Scope | Done when |
|---|---|---|
| **MVP** | Splash, Login, Register (two roles), Forgot/Reset, Session, role-based Dashboard, Profile + Logout | A user can register, log in, see the right dashboard, log out and stay logged in after restart |
| **Phase 2** | Societies, Join / My Societies, Broadcast feed, Admin posting and members, menus, tabs, drawer | The student/admin demo walkthrough above works |
| **Phase 3** | Push-like notifications + offline sync | See below (designed, not implemented) |

### Phase 3 outline
- **Push-like notifications:** `WorkManager` periodic job + `NotificationManagerCompat` system notifications (create a `NotificationChannel`; request `POST_NOTIFICATIONS` on Android 13+). Respect the Profile switch.
- **Offline sync:** add a `pending_changes` table; repositories write locally first and enqueue changes; a `WorkManager` job (network-connected constraint) pushes to Firebase Firestore or a REST API and pulls updates by `last_synced_at`. Conflict rule: last write wins.
- **Admin approval:** join requests with PENDING / APPROVED status instead of instant join.

## Known limitations
- Anyone can register as a Society Admin (a real app needs verification).
- Reset code is shown in a dialog (demo only); passwords use salted SHA-256 (demo-grade).
- Data is per device (no shared server). Database calls are on the main thread (tiny data).
- Some dialog/toast messages are still written in Java (layout and menu text lives in `strings.xml`).
- Not compiled in CI: open in Android Studio and report any sync warnings before submitting.
