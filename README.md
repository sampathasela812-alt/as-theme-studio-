# AS Theme Studio

Android home-screen customization launcher by AS GLOBAL.

## Implemented development features
- Three preset themes: Midnight Gold, Ocean Blue and Emerald Night.
- Custom accent color selection and saved theme preferences.
- Searchable app drawer for installed launchable apps.
- Favourite app shortcuts with long-press drag-and-drop reordering.
- Rounded-square, circle and square icon background styles in the launcher UI.
- Select an image from device storage and use it as the launcher's home-page background.
- Digital clock preview.
- Android AppWidgetHost integration: pick widgets from installed apps, request binding, launch provider configuration when supplied, host selected widgets on the home page and restore saved widget IDs.
- Basic widget height controls, Android widget size-option updates and remove action.
- Home layout settings for 3–6 favourite-app grid columns and four app icon sizes.
- Multiple home pages (up to eight) with independent favourite-app collections and saved current-page selection.
- Horizontal fling/swipe navigation between home pages.
- User-created app folders, folder app counts, folder opening, removing apps from folders and deleting folders without uninstalling apps.
- App drawer long-press actions to add/remove favourites, add apps to folders and open Android App info.
- Shortcuts to Android Home settings and Android's live wallpaper chooser.
- A switch-to-normal-launcher option that opens Android Home settings, plus a shortcut to launch the currently selected phone Home app.

## Remaining work and verification
- Verify widget binding, provider configuration, resizing and rendering across Android versions and device manufacturers.
- Improve drag-and-drop placement beyond the favourites grid.
- Add widget width/position resizing and draggable widget placement; improve home-page management and test swipe navigation on physical devices.
- Complete device-specific launcher, accessibility, lifecycle and permission testing.

## Build
GitHub Actions is manual (`workflow_dispatch`) to avoid repeated APK builds during development. Run it after feature work and checks are complete.

## Android platform limitations
Third-party launchers cannot freely replace every system surface. Lock-screen styling and system-wide fonts depend on Android version and manufacturer permissions. The selected image is applied as the background of the AS Theme Studio launcher screen, not automatically as the system wallpaper. The live wallpaper entry opens Android's chooser; it does not provide a live wallpaper itself.

Application ID: `com.asglobal.themestudio`
