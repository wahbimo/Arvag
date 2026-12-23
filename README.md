# Arvag

Android application for the project Arvag.

## <span style="color: blue">Geocoding:</span>

For the representation of markers on a map (Google Maps for example), you can use a file (Excel for example) that contains a list of addresses you want to plot and run it through the script I left for you in this repository to get the corresponding coordinates:

_https://github.com/wahbimo/LatLng_

## <span style="color: blue">Image Scraping:</span>

During this project we encountered a challenge of downloading the pictures of the products from a list of product names and their brands. Because the number of images is enormous, manual downloading is not an option. Image scraping was the only valid solution I have left as the other solutions like using image APIs dont give any results.

I used *selenium* library to control the firefox browser and made a set of commands to download my images through *duckduckgo* search engine.

Google images is not to use in the case of scraping one or few images at a time because the mapping of the screen changes each time we make a new research (ads, suggestions...). Yandex is a potential search engine for this technique.

Here is the script (to adapt) that I used to download the images of the products:

_https://github.com/wahbimo/image_scraping_


## Android recovery version 1.1

This branch is a test build for reinstalling Arvag on a new Android device. It keeps
the original catalogue, favourites, presentation and project screens. The old
Google Maps screen is retained in source but no longer initialized: a searchable
offline directory of the existing shops and ports opens selected locations in an
external mapping app or browser. No Google Maps API key or location permission is
required by the recovery application. Directory and catalogue data are from the
2023 prototype and should be validated before any public release.

### Build locally

Install Android SDK platform 33 and build tools 33.0.2 in Android Studio and use
JDK 17. From the repository root:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

On Windows use `gradlew.bat`. The output is
`app/build/outputs/apk/debug/app-debug.apk`. This is a debug-signed test APK, not a
production release. Verify it by installing on an Android device, then exercise
the home, catalogue search, detail, favourites, project and directory flows.
The directory must remain usable without internet; opening a map may need an
external service. Old favourites stored on the lost phone are not reconstructed.

### Build from GitHub Actions

Push this branch (`recovery/android-1.1`) to trigger the recovery workflow.
Download the resulting ZIP from the run's Artifacts section and extract the APK.
The workflow verifies APK signing and adds a SHA-256 checksum. The debug signing
key is ephemeral across clean GitHub runners: APKs from separate runs may not be
installable as in-place updates. Use a securely backed-up, persistent release
signing key before distributing a stable version. Never commit signing keys or
passwords to GitHub. Do not publish the scraped product images until reuse rights
have been checked.
