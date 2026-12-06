# JARVIS ROUTE AI

Android-first route assistance app for delivery and ride-work order management.

## Current phase
- Native Android dashboard (Kotlin + Jetpack Compose).
- Main app selection: Porter, Rapido, Uber.
- Start and destination fields.
- Adjustable extra-order route radius (1–10 km).
- Maximum three active orders including the main order.
- Manual ON/OFF and manual order-completion controls.

## Important limitations
This first build is a dashboard prototype. It does not yet read other apps' offers, calculate route detours, or auto-accept orders. Those features require separate implementation, testing, and compliance with each platform's supported integrations and terms. No app-security bypass or unauthorized automation will be added.

## Build
GitHub Actions builds a debug APK on pushes to `main`. Open the repository's **Actions** tab, select **Build Android APK**, and download the `jarvis-route-ai-debug-apk` artifact after a successful run.
