# Step by Step

An accessible Android walking-challenge app for older adults and people who use a walking frame or rollator.

## Build the Android app

Every push to `main` runs the Android build workflow. When it succeeds, download the APK from the **Actions** run under **Artifacts** (`Step-by-Step-debug-apk`).

## Features

- Dutch and English interface
- Large, clear controls
- Local demo registration and login
- Walking challenges and progress tracking

The account in this first version is stored on the device; it is not a cloud account.

Android builds are configured through GitHub Actions. The debug APK is published as the `Step-by-Step-debug-apk` workflow artifact after a successful build.
