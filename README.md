# AS Theme Studio

A premium Android personalization app by AS GLOBAL. It includes an optional Android Home launcher, coordinated themes, wallpapers, widget hosting/discovery and compatible icon-pack support. Users can continue using their existing launcher if they prefer; Android controls which launcher is the default.

## Current app experience
- Premium discovery home with a featured wallpaper, theme and wallpaper collections, widget discovery and icon-pack catalogue.
- Bottom navigation for Home, Themes, Wallpapers, Widgets and Icons.
- Theme catalogue with coordinated presets, category filters, search and paired wallpaper previews.
- Wallpaper gallery with visual two-column cards, category filters, search, favourites, full-image preview and wallpaper apply flow. It includes 300 locally generated vector-style designs across 15 collections plus a curated set of remotely loaded photo wallpapers; generated designs are illustrations, not AI-generated photographs.
- Widget catalogue discovers providers installed on the device and explains that adding widgets requires a compatible phone launcher.
- Icon-pack catalogue discovers supported Nova / ADW format packs and explains launcher compatibility; original icons remain available.

## Additional implemented capabilities
- In-app update checker queries the latest GitHub Release, compares its tag with the installed version, and downloads an attached APK through Android Download Manager. Repeated taps while a check is already running are ignored with a clear message, preventing duplicate concurrent release requests. Before downloading, Android 8+ devices are guided to enable the per-app install permission if it is not already granted. Users open the completed-download notification to continue Android's normal update/install confirmation. Updating the same application ID with the same signing certificate preserves app data and settings.
- Updates are distributed through GitHub Releases. The Android workflow now builds automatically after relevant changes are pushed to main, reads the versionName from Gradle, and publishes a matching version tag for the in-app checker.
- The photo-wallpaper collection includes curated Nature, Ocean, Space, Abstract, City, Cars, Bikes, Animals, Architecture, Anime, Cute, Fashion, Gaming, Sports, Flowers and Minimal categories, searchable titles/categories, full-image previews, saved favourites and download/apply flow. Remote photos are fetched over the internet; a device photo picker remains available as an offline alternative.
- Wallpaper gallery preview bitmaps are kept in a bounded 12 MB in-memory cache to reduce repeated downloads and decoding when users change categories, search, or revisit previews. Gallery thumbnail downloads use a bounded two-worker queue, deduplicate simultaneous requests for the same image, and shut down when the Activity is destroyed. If the queue is full, rejected requests can be retried on a later gallery render rather than leaving stale in-flight request entries. Gallery category/search results now show an empty-state message when no wallpapers match, and failed preview loads display a clear connection/error message. Downloaded files are checked for valid image dimensions before applying; Android wallpaper application is attempted from the temporary download before replacing the previously saved image. Failed downloads clean up their incomplete temporary files.
- 119 coordinated preset themes including Boys, Girls, Gaming, Space, Alone / Single, Couple, Car, Bike, Flower and Minimal collections. The wallpaper gallery also includes Boys and Girls discovery filters over relevant existing wallpaper categories. Each preset applies matching launcher colors and an app-icon frame, then opens its paired wallpaper preview; users can apply the wallpaper to the Home screen, Lock screen or both. Original installed app icons remain visible inside the coordinated frames. Theme choices are grouped by category.
- Custom AS Theme Studio navy-and-gold launcher icon, including an Android adaptive icon for Android 8.0 and newer and a legacy fallback icon for older supported devices.
- Expanded custom accent palette with pastel pink, lavender, peach and baby-blue options.
- Custom accent color selection and saved theme preferences.
- Searchable app drawer for installed launchable apps.
- App launches and Android App info navigation are guarded so unavailable or restricted app activities show a message rather than crashing the launcher.
- App drawer and home favourites safely skip stale app entries if an app is uninstalled while those screens are open, rather than failing during icon loading. App-label lookups are also guarded during filtering and rendering to avoid uninstall/update race crashes. App drawer sorting also uses a safe package-name fallback if an app label becomes unavailable, and empty searches show a clear no-results message.
- Favourite app shortcuts with long-press drag-and-drop reordering.
- Rounded-square, circle and square icon background shapes.
- Five selectable app icon frame styles: Classic, Soft panel, Midnight Gold, Ocean Neon and Glass look.
- Compatible installed icon packs can be discovered and applied using the Nova Launcher or ADW appfilter intent conventions; mapped apps use the pack drawable while unmapped apps retain their original icon.
- Select an image from device storage and apply it to Android's real Home-screen system wallpaper as well as the AS Theme Studio launcher background (system wallpaper application is attempted and reports failure if Android rejects it).
- Wallpaper visibility presets (100%, 85%, 70%, 50%, 30%) to dim the selected home background.
- Digital clock preview.
- Customizable home preview clock styles (classic, minimal, soft 12-hour and seconds), color choices and emoji/symbol decorations.
- Selectable in-app text font styles: modern sans, soft rounded, classic serif and compact condensed, applied to app labels and the home clock (not system-wide fonts).
- Home-screen device status panel showing current battery percentage/charging state and validated active internet connection type (Wi-Fi, mobile data, Ethernet or offline), with glass, pink, lavender and minimal styles.
- Animated battery and network character panel with selectable Cute Owl Family, Cute Pet Friends and Dreamy Stars styles. Character motion reflects charging and connection availability; the panel reads current battery percentage and network transport.
- Android network-state permission is declared for reading the active connection type and Android's validated-internet capability in the status panel; no location or phone-state permission is requested for that indicator.
- Android INTERNET permission is declared for loading the wallpaper gallery; Android SET_WALLPAPER permission is declared so a chosen image can be applied as the actual Home-screen system wallpaper.
- Home-settings navigation falls back to the general Android Settings screen and displays a message if neither settings entry point can be opened.
- Optional pulsing battery character while charging, controlled by the charging-pulse setting, plus selectable classic-bar, dot and wave-style decorative network indicators. These indicators show a validated internet connection/type, not measured cellular signal strength; networks without validated internet access are shown as offline.
- Android AppWidgetHost integration: pick widgets from installed apps, request binding, launch provider configuration when supplied, host selected widgets on the home page and restore saved widget IDs.
- Basic widget height controls, Android widget size-option updates and remove action.
- Widget action controls are placed in a horizontal scroller so resize, reorder, position, reset and remove actions remain reachable on narrow phone screens.
- Widget height decrease/increase buttons now have descriptive accessibility labels and larger minimum touch targets.
- Widget height preferences are stored in density-independent pixels, with a one-time migration for earlier pixel-based saved values.
- Widget resize controls now fall back to the saved height preference when a hosted view has no usable layout height, avoiding an incorrect jump to the default size.
- Widget resize now checks for missing or non-positive Android layout parameters before updating the hosted view; the saved dp height remains the fallback and provider size options are still updated.
- Home layout settings for 3–6 favourite-app grid columns and four app icon sizes.
- App drawer grid settings for 3–6 columns, independent of the home favourites grid.
- Independent app drawer icon sizes and optional app-name labels.
- Independent app drawer app-name text sizes and alphabetical A–Z / Z–A sorting.
- Clear/remove selected launcher background wallpaper and return to the active theme background.
- Optional show/hide app names below favourite shortcuts on the home screen.
- Home favourite app-name text size presets from small to extra large.
- Multiple home pages (up to eight) with independent favourite-app collections and saved current-page selection.
- Custom names for each home page, retained when pages are shifted after deletion.
- Horizontal fling/swipe navigation between home pages.
- Swipe upward from the top clock/header area of the launcher Home screen to open the searchable app drawer; upward gestures that begin in the lower scrollable content remain available for normal scrolling.
- User-created app folders, folder app counts, folder opening, removing apps from folders renaming and deleting folders without uninstalling apps.
- App folder preference keys use URL-safe encoded names to avoid hash collisions; existing hash-key folders remain readable and are migrated on rename.
- App drawer long-press actions to add/remove favourites, add apps to folders and open Android App info.
- Remove shortcut controls on home-page favourite apps (removes the shortcut only; does not uninstall the app).
- JSON backup and restore for saved app preferences, themes, folders and layout settings. Device-specific wallpaper document URIs and Android widget host IDs are intentionally excluded because they cannot be transferred reliably to another installation.
- Backup import checks for recognizable AS Theme Studio data before clearing current preferences.
- Backup restore validates key settings and home-page counts before applying imported preferences, reducing the chance that an unrelated or malformed JSON file replaces existing launcher settings. All top-level backup values and list entries are validated before existing preferences are cleared. Known preference keys are also checked for their expected value types and important numeric ranges, preventing malformed backups from storing a string where the app later expects a Boolean or number. New backup files also include a format-version marker, so a valid backup created before any preferences have been changed can still be recognized and restored.
- Draggable widget ordering within the hosted widget list. Up/down controls are also available for precise, accessible ordering.
- Favourite-app and widget drag targets now validate the drag type before changing order, preventing a widget drag from being interpreted as an app shortcut reorder; dropping a favourite into empty grid space moves it to the end.
- Widget width presets (100%, 85%, 70%) with saved per-widget settings.
- Saved widget alignment presets: left, center and right.
- Per-widget horizontal and vertical position controls with saved offsets and a reset-position action; this provides bounded two-axis placement within the widget area, rather than unrestricted drag-to-any-pixel placement.
- Resetting a moved widget restores its previous left/center/right alignment; restored positions are clamped to the current screen width so a backup from a wider display does not leave a widget off-screen.
- Delete-current-home-page control with confirmation and page shortcut shifting.
- Digital clock with a live date line in the home preview.
- Shortcuts to Android Home settings and Android's live wallpaper chooser.
- A switch-to-normal-launcher option that opens Android Home settings, plus a shortcut to launch the currently selected phone Home app.

## Source fixes
- Root screens use Android 11+ system-bar and display-cutout insets, with a legacy inset fallback for Android 8–10, so content is padded around status/navigation bars and camera cutouts on edge-to-edge devices.
- The optional charging pulse animation is cancelled when the launcher activity pauses, avoiding an unnecessary repeating animation while the app is not visible.
- The connected network character now has a gentle pulse while validated internet is available; it remains still while offline, and its animation is cancelled with the other panel animations when the launcher pauses or refreshes.
- Home-page swipe detection now observes touch events dispatched through child views as well as the scroll container, improving horizontal page navigation when the gesture begins over home content.
- Invalid or unrenderable widget IDs now also clear their saved height, width and alignment preferences; backup restore removes stale widget layout metadata and normalizes widget ordering. Backup restore also releases previously hosted widget IDs that are not retained by the restored backup.
- Rebuilding the home screen now cancels any previous charging pulse before creating a new battery panel, preventing an old detached label from continuing to animate after a refresh.
- Wallpaper preview and download completion callbacks now check that the Activity is still alive before changing its UI, preventing late background results from updating a closed screen.
- Widget permission UI launch failures are handled without crashing the launcher; the allocated widget ID is cleaned up.
- If a selected widget provider has no registered metadata or its required configuration screen cannot be opened, the allocated widget ID is released and a clear message is shown instead of silently adding a potentially unconfigured widget.
- Widget picker launch failures clear the pending widget ID, and stale or unrenderable widget IDs are removed during home-screen restoration.
- Widget IDs are released through guarded cleanup on picker cancellation and widget setup launch failures, so Android cleanup exceptions do not crash the launcher flow.
- Widget picker, permission-screen and provider-configuration cancellation paths track and release the active allocated widget ID, including cancellation results that omit the ID extra.
- In-progress widget picker, permission and provider-configuration IDs are retained across Android Activity recreation, reducing leaked widget allocations or lost setup results if the system recreates the launcher while an external widget screen is open.
- Dropping a widget into unused space in the widget area moves it to the end of the widget order; dropping onto another widget reorders it relative to that widget.
- Widget controls use a horizontal scroll area to prevent their action buttons from being clipped on narrow displays.
- Duplicate Help & About entry removed from the home screen.
- Backup restore filters widget IDs against widgets currently registered on this installation and clamps the selected home page to the restored page count.
- Deleting the first home page now synchronizes the legacy favourites keys with the page shifted into its place, preventing removed shortcuts from reappearing on the new first page.
- Wallpaper selection now saves an image URI only after persistent read access is granted and the image can be opened; backup and restore picker launch failures show a clear message instead of crashing.
- Replacing a selected wallpaper releases the previous persisted image permission where possible, and failed selections clean up any newly granted read permission.
- If a previously saved wallpaper becomes inaccessible or cannot be decoded (for example after restoring a backup on another device), the launcher clears that stale selection and prompts the user to choose another image.
- Wallpaper decoding now uses a power-of-two sample size based on both image dimensions, reducing memory use for unusually large portrait or landscape photos before applying them as the launcher background.
- Downloaded gallery wallpapers are validated and applied from a temporary file before the saved copy is replaced; replacement now uses a same-directory replace operation instead of deleting the previous image first, reducing the chance of losing the saved wallpaper if the final save step fails.
- Added an in-app Help & About screen with setup guidance and clear Android platform limitations.
- Custom accent selection preserves the currently selected base theme instead of resetting the theme to Midnight Gold.
- Enabled Android BuildConfig generation because the app reads BuildConfig.VERSION_NAME for its About screen and update checker.

## Remaining work and verification
- Verify widget binding, provider configuration, resizing and rendering across Android versions and device manufacturers.
- Improve drag-and-drop placement beyond the favourites grid.
- Add free-position widget placement; verify widget width/height controls, page deletion and backup/restore on physical devices. Weather information needs a suitable data provider and permission-aware implementation.
- Complete device-specific launcher, accessibility, lifecycle and permission testing.
- The static Starfield Live Wallpaper caches its background gradient shader and releases it with the wallpaper surface/engine. It renders fixed golden stars without animation or parallax; verify rendering and battery use on physical devices.
- Verify battery/network status refresh behavior after returning to the launcher and add live updates if needed.
- Verify widget provider binding/configuration and drag-and-drop ordering on physical devices.

## Build
APK builds are manual only. The GitHub Actions workflow runs only when you press **Run workflow** (`workflow_dispatch`); normal commits and pushes to `main` do not start a build. Do not start a workflow during source maintenance. Run it once after source review and fixes are complete.

## Stable release signing and in-app updates

The workflow always creates a debug APK for testing. A release APK is created only when all four GitHub Actions repository secrets below are configured:
- `ANDROID_KEYSTORE_BASE64`: the release keystore file encoded as Base64.
- `ANDROID_KEYSTORE_PASSWORD`: keystore password.
- `ANDROID_KEY_ALIAS`: key alias.
- `ANDROID_KEY_PASSWORD`: key password.

Create the release keystore once, keep a secure offline backup, and never commit the keystore or passwords to this repository. Do not replace the keystore for later releases: Android requires the same signing certificate to install an update over an existing installation. Add the four values under GitHub repository Settings → Secrets and variables → Actions. The workflow uploads `AS-Theme-Studio-release` only when signing secrets are available.

For in-app update checks, publish the signed release APK as an asset on a GitHub Release whose tag is a higher version than the installed app (for example, `v1.5.0`). Debug APKs are for testing and are not suitable as stable public update packages.

## Android platform limitations
Third-party launchers cannot freely replace every system surface. Lock-screen styling and system-wide fonts depend on Android version and manufacturer permissions. Selected images are applied to the Android Home-screen system wallpaper and also shown as the AS Theme Studio launcher background when Android permits the wallpaper operation. The app includes an animated Starfield Live Wallpaper service that appears in Android's live wallpaper chooser. Rendering and battery use still need physical-device verification.

Application ID: `com.asglobal.themestudio`


## Backup notes
- Backup files are JSON and are saved/selected through Android's document picker.
- Wallpaper restore depends on Android continuing to grant access to the saved image URI. Widget IDs are device/app-install specific and may need widgets to be added again after restoring on another installation.
- Widget IDs and per-widget layout settings are excluded from portable JSON backups because Android assigns widget host IDs locally. Restoring a backup keeps widgets already configured on the current installation.
- Android Auto Backup remains enabled with explicit include rules for the dedicated backup-preferences file and wallpaper files. Device-local widget IDs and the main unfiltered preferences file are excluded; the app's in-app JSON Backup & Restore remains available for portable settings backups.


## Release readiness checklist
- [ ] Complete static source review and resolve identified issues, including remaining widget drag-and-drop and physical-device checks.
- [ ] Confirm the latest GitHub Actions run completed successfully and download its debug APK artifact.
- [ ] Install the APK on a physical Android device and verify first launch, default Home selection, app drawer, widgets, wallpaper picker, backup/restore and normal-launcher switching.
- [ ] Test on a second Android version/device where possible and fix any device-specific issues.
- [ ] Confirm the final version name, release notes and APK distribution page before public release.

Current source version: 1.10.0 (versionCode 10).

## In-place Android updates
- Keep the application ID `com.asglobal.themestudio` unchanged and increase `versionCode` for every update.
- Release APKs must always be signed with the same persistent keystore and key alias used for the installed app. Do not generate a replacement key for an update.
- Configure all four GitHub Actions repository secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD`.
- The manual Android workflow builds the debug APK and, when all four signing secrets are present, builds and publishes the signed release APK to a GitHub Release. The in-app updater checks the latest GitHub Release and downloads its APK.
- If signing secrets are absent, the workflow produces only a debug APK; that APK is not suitable for updating an existing release installation.

### Missing or stale app shortcuts
The app drawer and Home screen now show a clear recovery message if saved app entries become unavailable (for example, after an app is uninstalled or its icon cannot be loaded), instead of leaving an empty grid.
Folder screens now handle empty folders and folders containing shortcuts to uninstalled apps with clear recovery guidance. App labels are also guarded against package-manager lookup failures.
Folder entries are de-duplicated, and users can clean shortcuts to apps that are no longer installed without deleting the folder itself.
Widget order restoration now removes duplicate saved IDs, and changing widget alignment clears old manual offsets so the selected left/center/right alignment persists after reopening the launcher.
Portable backups exclude Android widget host IDs and wallpaper document URIs. Restoring a backup keeps the target device's existing widget setup and wallpaper permission; wallpaper image files themselves are not embedded in the JSON backup.
