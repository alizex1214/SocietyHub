# Assignment 1 — Feasibility Study: SocietyHub (University Society Management)

## 1. Purpose
Students join several university societies (Arts, Dramatics, Sports, Media, Debating, Music, Computing...), and their news is scattered across chat groups and notice boards. **SocietyHub** is one Android app for **two kinds of users**: **Students** browse and join societies and follow a shared **Broadcast** feed, while **Society Admins** publish news and events for the society they run. The submitted build is fully offline (local SQLite), so it can be built and demonstrated with no backend.

## 2. Features / Functional Requirements
| ID | Requirement | Phase |
|----|-------------|-------|
| F1 | Splash screen that routes to Login or Dashboard depending on the saved session | MVP |
| F2 | Register as **Student** or **Society Admin** (admins pick the society they manage), with validation | MVP |
| F3 | Login with validation; the app adapts to the user's role | MVP |
| F4 | Forgot password (email -> 6-digit code) and Reset password screens | MVP |
| F5 | Role-based dashboard: grid of tiles (Student and Admin see different tiles) | MVP |
| F6 | Profile screen with account type, society info and Logout; session cleared on logout | MVP |
| F7 | **Broadcast** page: News and Events from all societies, tabs "All Societies" / "My Societies" | Phase 2 |
| F8 | **Join Society** page: browse societies not yet joined and join with one tap | Phase 2 |
| F9 | **My Societies** page: joined societies, details, and leave (context menu) | Phase 2 |
| F10 | **Post Update** (Admin): publish a News or Event post (date picker, location) | Phase 2 |
| F11 | **Society Members** (Admin): list members; email, copy or remove (context menu) | Phase 2 |
| F12 | Notifications: members are notified when their society posts; mark as read | Phase 2 |
| F13 | Navigation drawer (menu depends on role), toolbar options menu, popup menu on posts | Phase 2 |
| F14 | Real push notifications, offline sync to a cloud backend, admin approval of join requests | Phase 3 |

**Non-functional:** works offline; minSdk 24 (Android 7.0+, about 97% of devices); no network permission needed; responsive on phones; passwords never stored in plain text.

## 3. Resources (Tech Stack)
- **Language/IDE:** Java 17, Android Studio (Koala or newer), Gradle 8.7, Android Gradle Plugin 8.5.
- **UI:** XML layouts (LinearLayout, ConstraintLayout, GridLayout, FrameLayout), Material Components, RecyclerView, ViewPager2 + TabLayout, DrawerLayout + NavigationView.
- **Storage:** SQLite via `SQLiteOpenHelper` (data), `SharedPreferences` (session, settings, reset codes).
- **Architecture:** MVP for authentication (View/Presenter/Contract), repository layer for data, ready to move to MVVM (ViewModel + LiveData) with minimal change.
- **Tools:** Git/GitHub, Android Emulator or physical device, Logcat for debugging.
- **APIs used:** only the Android SDK (no third-party web APIs).

## 4. Risks and Limitations
| Risk / Limitation | Impact | Mitigation |
|---|---|---|
| No backend: data is per-device, not shared between members | Cannot be a real multi-user system | Documented scope; Phase 3 adds a sync-queue design; Firebase/REST can be swapped in behind the repositories |
| Password reset code is shown on screen (no email service) | Not secure for production | Clearly labelled demo mode; replace with server-sent email/SMS |
| Salted SHA-256 is weak for real password storage | Security | Use bcrypt/Argon2 on a server, or Firebase Auth |
| Database calls on the main thread | Possible jank with large data | Data set is tiny; move to background executor or Room + LiveData in Phase 2/3 |
| Android fragmentation / device differences | Layout bugs | Material Components, constraint-based layouts, test on 2 emulator sizes |
| Scope creep | Missed deadline | Strict phase plan; features beyond MVP are optional |
| Anyone can register as a Society Admin | In a real system admin rights must be verified | Planned: admin approval by university staff or an invite code |

## 5. Alternative Open-Source Technology Options
| Area | Used | Alternatives |
|---|---|---|
| Language | Java | Kotlin (official preferred), Flutter/Dart, React Native, .NET MAUI |
| UI | XML + Views | Jetpack Compose |
| Local DB | SQLite helper | Room (Google), Realm, ObjectBox |
| Backend (optional) | None | Firebase (Auth/Firestore), Supabase, PocketBase, Appwrite, Spring Boot + PostgreSQL |
| Navigation | Manual fragments | Jetpack Navigation Component (nav graph) |
| Images/Network | None | Glide / Picasso, Retrofit + OkHttp |
| Background work | None | WorkManager, Firebase Cloud Messaging |
| Testing | Manual | JUnit, Mockito, Espresso |

## 6. Conclusion
The project is **technically, economically and schedule-wise feasible**: it only needs free tools, a laptop and the standard Android SDK. A phased approach (Auth + Dashboard, then lists/menus/navigation, then notifications/sync) keeps the risk low and each phase demonstrable.

## 7. Submission Guidance
- **Structure:** 1) Title/cover with name & ID, 2) Features, 3) Resources, 4) Risks, 5) Alternatives, 6) Conclusion, 7) References. Maximum 2 pages (about 900 words, 11 pt font); tables above can be copied directly.
- **Screenshots to include (Assignment 2/3):** Splash, Login (with a validation error shown), Register, Forgot/Reset, Dashboard grid, Profile with Logout, News list, Events tabs with popup menu open, Members context menu open, Finances, Navigation drawer open, Options menu open.
- **Where to save them:** `docs/screenshots/01_splash.png` … and reference them in the README.
- **Submit:** GitHub repository link + PDF of this study. Make the repo public (or add your instructor as a collaborator).
