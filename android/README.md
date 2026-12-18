# CircuitCraft Android app

Native Kotlin + Jetpack Compose app. Package: `com.ameen.circuitcraft`.

## Build APK
The GitHub Actions workflow builds a debug APK on pushes to `android/**` or by manual workflow dispatch. Download the `CircuitCraft-debug-apk` artifact from the workflow run.

## Current scope
- Home, Explore, Saved and Admin tabs
- Starter sample project cards and detail view
- Admin JSON/CSV preview interface
- No server-side publishing yet

## Important
The Admin import currently previews records in the app session only. It does not write to Cloudflare D1. Do not treat the local preview as a published import. Before enabling writes, implement server-side authentication, authorization, validation, duplicate checks and protected bulk endpoints in the Cloudflare Worker. Never embed an admin password or API secret in the APK.
