# BR Market Sniper — Android starter project

Target: Android, server profile Ufa. Package: `ru.brmarketsniper`.

## Current scope
- Native Android starter app.
- Add a product name, category and maximum price.
- Locally persist the watchlist.
- Enable/pause and delete watchlist entries.
- WorkManager periodic background worker scaffold (15-minute scheduling interval).
- No game-client automation, no marketplace scraping, and no automatic purchases.

## Important
The worker is only a scheduling placeholder. It does not yet receive listings. Before implementing market checks, identify an officially permitted/public data source and confirm that its use is allowed by the game operator. Android may defer background work due to battery optimization; WorkManager is periodic and not real-time.

## Build APK using only an Android phone (GitHub Actions)
1. Create/sign in to a GitHub account in your phone browser or GitHub app.
2. Create a new repository. You can name it `BRMarketSniper`; set it to **Private** if you prefer.
3. Upload the contents of this project ZIP to the repository, keeping the folder structure. In particular, `.github/workflows/build-apk.yml` must be at the repository root under `.github/workflows/`.
4. Open the repository's **Actions** tab and allow GitHub Actions if prompted.
5. Open **Build Android APK** and tap **Run workflow**. (A push to the `main` branch also starts a build.)
6. When the run finishes with a green check, open that run, scroll to **Artifacts**, and download `BR-Market-Sniper-debug-APK`.
7. Open the downloaded ZIP on Android and extract `app-debug.apk`. Tap the APK to install it. Android may ask you to allow installation from that browser or file manager; only enable this for the app you used to download/open your own build.

The APK is unsigned with a personal release key (debug build). It is suitable for testing; keep the GitHub repository private if you do not want to publish the source.

## Build APK locally
1. Open this folder in Android Studio (current stable).
2. Allow Gradle sync and install Android SDK Platform 35 if prompted.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. The debug APK will be under `app/build/outputs/apk/debug/`.

This workspace did not have Android SDK/Gradle configured, so an APK binary has not been built here.
