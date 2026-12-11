# Backup manifest

Snapshot: 2026-12-11. Source: Rork project 2dsiheyji1b9by4wsgetk.

## Included (41 project files + backup docs)
- `.gitignore`
- `.rork/plans/sanad-customer-app-and-admin-dashboard_1796980233903.plan.md`
- `android-sanad/.gitignore`
- `android-sanad/app/build.gradle.kts`
- `android-sanad/app/src/main/AndroidManifest.xml`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/MainActivity.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/data/Api.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/data/Models.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/data/Repo.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/i18n/Strings.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/ui/AppVM.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/ui/Root.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/ui/components/Components.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/ui/screens/AdminScreens.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/ui/screens/AuthScreens.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/ui/screens/Common.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/ui/screens/CustomerScreens.kt`
- `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/ui/theme/Theme.kt`
- `android-sanad/app/src/main/res/drawable-nodpi/sanad_logo.png` (as base64 in binary-assets/)
- `android-sanad/app/src/main/res/drawable-xxxhdpi/ic_launcher_foreground.png` (as base64 in binary-assets/)
- `android-sanad/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
- `android-sanad/app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`
- `android-sanad/app/src/main/res/values/ic_launcher_background.xml`
- `android-sanad/app/src/main/res/values/themes.xml`
- `android-sanad/build.gradle.kts`
- `android-sanad/gradle.properties`
- `android-sanad/gradle/libs.versions.toml`
- `android-sanad/gradle/wrapper/gradle-wrapper.jar` (as base64 in binary-assets/)
- `android-sanad/gradle/wrapper/gradle-wrapper.properties`
- `android-sanad/gradlew`
- `android-sanad/gradlew.bat`
- `android-sanad/settings.gradle.kts`
- `rork.json`
- `supabase/migrations/0001_sanad_core.sql`
- `supabase/migrations/0002_seed.sql`
- `supabase/tests/.gitignore`
- `supabase/tests/bun.lock`
- `supabase/tests/package.json`
- `supabase/tests/rls-harness.ts`
- `supabase/tests/sanad.test.ts`
- `supabase/types.ts`

## Excluded on purpose
- `.env` (real environment values)
- `android-sanad/app/src/main/java/.../Config.kt` (generated at build time with real values)
- .rork/history/ (Rork chat history; may quote keys)
- `assets/generated/icon.png` (1 MB original icon render; the app's launcher icon and logo are included)
- node_modules, build outputs, APKs, keystores (none tracked)

## Security scan
- Secret-pattern scan of every file: no API secrets, service-role keys, tokens, passwords, private keys or certificates found.
- Rork security scan: 0 critical; 1 warning (`public.is_admin()` callable by anon; returns false for anonymous users, left unchanged).
- No customer personal or banking data: the database dump is schema + reference seed only. The only email in the code is the owner's bootstrap admin email.
- Fresh repository: no prior git history copied.
