# GitHub Workflow (exact steps)

## One-time setup
```bash
git config --global user.name  "Your Name"
git config --global user.email "you@example.com"
```
1. On github.com: **New repository** → name `society-hub` → Public → **do not** add README/.gitignore (they already exist) → Create.
2. In a terminal inside the project folder (the one containing `settings.gradle`):
```bash
git init
git branch -M main
git remote add origin https://github.com/<your-username>/society-hub.git
```

## Assignment 1 (feasibility)
```bash
git add docs/FEASIBILITY_STUDY.md README.md .gitignore
git commit -m "docs: add feasibility study and project README"
git push -u origin main
```

## Assignment 2 (auth + dashboard)
Work on a branch so `main` always builds:
```bash
git checkout -b feature/auth-dashboard
git add app/build.gradle build.gradle settings.gradle gradle.properties gradle app/src/main/AndroidManifest.xml
git commit -m "build: add Gradle config, manifest and theme"
git add app/src/main/java/com/example/societyhub/data app/src/main/java/com/example/societyhub/util
git commit -m "feat(data): add SQLite helper, repositories, models and validators"
git add app/src/main/java/com/example/societyhub/ui/splash app/src/main/java/com/example/societyhub/ui/auth app/src/main/res/layout/activity_*.xml
git commit -m "feat(auth): add splash, login (MVP), register, forgot and reset password"
git add .
git commit -m "feat(dashboard): add main activity, module grid and profile with logout"
git push -u origin feature/auth-dashboard
```
Open a **Pull Request** on GitHub → merge into `main` → then:
```bash
git checkout main && git pull
git tag -a v1.0-assignment2 -m "Assignment 2: auth and dashboard"
git push origin v1.0-assignment2
```

## Assignment 3 (adapters, menus, navigation)
```bash
git checkout -b feature/lists-menus-nav
git add .
git commit -m "feat(lists): add RecyclerView adapters for news, events, members, notifications"
git commit --allow-empty -m "feat(menus): options, context and popup menus"   # skip if already included
git commit --allow-empty -m "feat(nav): navigation drawer and events tabs"    # skip if already included
git add README.md docs
git commit -m "docs: update README with navigation flow and screenshots"
git push -u origin feature/lists-menus-nav
```
Merge via Pull Request, then tag `v2.0-assignment3`.

## Commit message convention
`type(scope): short imperative summary` — types: `feat`, `fix`, `docs`, `build`, `refactor`, `test`, `chore`.

## Before submitting
- [ ] `git status` is clean, `git log --oneline` shows meaningful commits
- [ ] App builds from a fresh clone (`git clone` into a new folder and open in Android Studio)
- [ ] Screenshots committed in `docs/screenshots/` and linked from README
- [ ] Repository link + tag pasted in your submission
