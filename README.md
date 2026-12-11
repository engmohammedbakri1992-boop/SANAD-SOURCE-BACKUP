# SANAD — Source Backup

Private, read-only backup of the SANAD Android app (Arabic/English, customer + admin in one APK) and its Supabase backend schema.
Snapshot taken 2026-12-11 from the working Rork project. No secrets, no customer data.

## Contents
- `android-sanad/` — Kotlin + Jetpack Compose app (package `app.rork.p2dsiheyji1b9by4wsgetk`), Gradle build files and version catalog.
- `supabase/migrations/` — full database schema, RLS policies, admin/audit functions (`0001_sanad_core.sql`) and reference seed data: countries, currencies, Sudan banking directory, settings (`0002_seed.sql`).
- `supabase/tests/` — backend permission (RLS) tests (`bun install && bun test`).
- `supabase/types.ts` — generated database types.
- `binary-assets/` — images and the Gradle wrapper jar stored as base64 text (see below).
- `docs/approved-plan.md` — approved product plan.
- `docs/Config.kt.example` — template of the build-time config file.
- `.env.example` — names of the required environment variables, placeholder values only.
- `BACKUP_MANIFEST.md` — every included and excluded file.

## Restore binary files
```bash
bash restore-binaries.sh
```
This decodes every `binary-assets/**/*.b64` back to its original path (logo, launcher icon, gradle-wrapper.jar).

## Build outside Rork
1. Run `bash restore-binaries.sh`.
2. Copy `docs/Config.kt.example` to `android-sanad/app/src/main/java/app/rork/p2dsiheyji1b9by4wsgetk/Config.kt` and fill in `EXPO_PUBLIC_SUPABASE_URL` and `EXPO_PUBLIC_SUPABASE_ANON_KEY`. Never commit that file (it is gitignored).
3. `cd android-sanad && ./gradlew assembleDebug` (JDK 17+, Android SDK 36).

## Restore the database to a new Supabase project
Apply `supabase/migrations/0001_sanad_core.sql`, then `0002_seed.sql`, in order (SQL editor or `supabase db push`).
The seed sets the bootstrap super-admin email in `app_settings`; change it to your own before applying.
This repository contains the schema and reference data only, not live user, customer or inquiry records.
