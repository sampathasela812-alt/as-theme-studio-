# AS Theme Studio

Android home-screen customization launcher by AS GLOBAL.

## Implemented development features
- Premium Midnight Gold, Ocean Blue and Emerald Night preset themes.
- Custom accent-color selection with local preference storage.
- Searchable app drawer showing installed launchable apps.
- Long-press an app in the drawer to add or remove it from Favourite Apps on the home screen.
- Favourite app shortcuts are saved locally and can be opened from the home screen.
- Rounded-square, circle and square icon background styles.
- Select an image from device storage and show it in the app's wallpaper preview.
- Digital clock preview on the home screen.
- Shortcut to Android Home settings and Android's live wallpaper chooser.

## Still to implement and verify
- Full Android AppWidgetHost integration for third-party home-screen widgets.
- Drag-and-drop placement and resizing of home-screen shortcuts/widgets.
- Applying selected images as the actual launcher background and handling live wallpaper consistently.
- Device-specific launcher testing, accessibility checks and final QA.

## Build
The GitHub Actions workflow is manual (`workflow_dispatch`) so development commits do not trigger repeated APK builds. Run it after feature development and checks are complete.

## Android platform limitations
Third-party launchers cannot freely replace every system surface. Lock-screen styling and system-wide fonts depend on Android version and device-manufacturer permissions. The current wallpaper selection is an in-app preview only; it does not yet replace the system wallpaper. The live wallpaper option opens Android's chooser and does not itself supply a live wallpaper.

Application ID: `com.asglobal.themestudio`
