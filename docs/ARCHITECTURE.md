# Architecture

## Layers
```
UI (Activities / Fragments / Adapters, XML)
   |  calls
Presenter (LoginPresenter)  <- MVP for login; fragments call repositories directly (MVVM-ready)
   |  uses
Repository (AuthRepository, SocietyRepository)
   |  reads/writes
Local data (DatabaseHelper = SQLite, SessionManager = SharedPreferences)
```
The repository classes play the role of the "backend" inside the app. To use a real server later, only their internals change.

## Roles
| | Student | Society Admin |
|---|---|---|
| Register | Yes | Yes (picks the society to manage) |
| Broadcast (read) | Yes | Yes |
| Join / leave societies | Yes | Auto-member of own society |
| Post news / events | No | Yes (own society only) |
| See and remove members | No | Yes (own society) |
| Notifications | Yes | Yes |

## Navigation (Mermaid, renders on GitHub)
```mermaid
flowchart TD
    Splash -->|session exists| Main
    Splash -->|no session| Login
    Login -->|success| Main
    Login --> Register
    Login --> Forgot --> Reset --> Login
    Register -->|created| Login
    subgraph Main[MainActivity: Toolbar + Drawer + fragment container]
        Dashboard
        Dashboard --> Broadcast
        Dashboard --> Notifications
        Dashboard --> Profile
        Dashboard -->|Student| MySocieties
        Dashboard -->|Student| JoinSociety
        Dashboard -->|Admin| PostUpdate
        Dashboard -->|Admin| SocietyMembers
        Broadcast --> AllSocieties
        Broadcast --> MySocietiesFeed
    end
    Profile -->|Logout| Login
```

## Package layout
```
com.example.societyhub
|-- data
|   |-- local   DatabaseHelper, SessionManager
|   |-- model   User, Society, Broadcast, Member, NotificationItem
|   `-- repo    AuthRepository, SocietyRepository
|-- ui
|   |-- splash  SplashActivity
|   |-- auth    LoginContract/Presenter/Activity, RegisterActivity, ForgotPasswordActivity, ResetPasswordActivity
|   |-- main    MainActivity (drawer), DashboardFragment, ProfileFragment
|   |-- broadcast BroadcastFragment (tabs), BroadcastListFragment, BroadcastAdapter, PostBroadcastFragment (admin)
|   |-- society JoinSocietyFragment, MySocietiesFragment, SocietyMembersFragment (admin), SocietyAdapter, MemberAdapter
|   `-- notifications NotificationsFragment, NotificationAdapter
`-- util        Validator, HashUtil
```

## Data model (SQLite)
| Table | Columns |
|---|---|
| users | id, name, email (unique), student_id, department, **role** (STUDENT / ADMIN), **society_id** (admin's society), password_hash |
| societies | id, name, emoji, description |
| memberships | id, user_id, society_id, joined_at, UNIQUE(user_id, society_id) |
| broadcasts | id, society_id, **type** (NEWS / EVENT), title, body, event_date, location, created_at |
| notifications | id, user_id, title, message, date, is_read |

Relationships: a user has many memberships; a society has many memberships and many broadcasts. "My Societies" feed = broadcasts whose society_id is in the user's memberships.

## Key flows
- **Join:** Join button -> `SocietyRepository.join()` inserts a membership + welcome notification -> card disappears from Join page and appears in My Societies.
- **Post:** Admin submits form -> `postBroadcast()` inserts a broadcast and creates a notification for every member of that society -> students see it on Broadcast and in Notifications.

## Moving to MVVM
Each fragment currently reads from the repositories. To migrate: create a `BroadcastViewModel` holding `LiveData<List<Broadcast>>`, load via the repository on a background executor, and observe it in the fragment. Repositories and models stay unchanged.
