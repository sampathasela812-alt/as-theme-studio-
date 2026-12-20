# AS Theme Studio

Android home-screen customization launcher by AS GLOBAL.

## Implemented in the current development stage
- Premium dark interface with Midnight Gold, Ocean Blue and Emerald Night themes.
- Selected color theme is saved on the device.
- Select an image from device storage and save it as an in-app wallpaper preview.
- Searchable app drawer showing installed launchable apps.
- Android Home settings shortcut so the user can select the launcher.

## Planned development
- Real launcher home layout and editable app shortcuts.
- Icon shape and icon pack support where Android allows it.
- Clock and widget support.
- User-created and saved themes.
- Live wallpaper support and final device testing.

## Build
The GitHub Actions workflow is manual (`workflow_dispatch`) so development commits do not trigger repeated APK builds. Run it after the planned features and checks are complete.

## Android platform limitations
Third-party launchers cannot freely replace every system surface. Lock-screen styling and system-wide fonts depend on Android version and device-manufacturer permissions. The current wallpaper feature stores an in-app preview; it does not yet set the system wallpaper.

Application ID: `com.asglobal.themestudio`
