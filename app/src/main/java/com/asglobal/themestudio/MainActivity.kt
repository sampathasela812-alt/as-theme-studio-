package com.asglobal.themestudio

import android.app.Activity
import android.app.WallpaperManager
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.content.IntentFilter
import android.content.ClipData
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.graphics.Color
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.os.BatteryManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import org.json.JSONObject
import org.json.JSONArray
import org.xmlpull.v1.XmlPullParser
import android.provider.Settings
import android.view.Gravity
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.TextClock
import android.widget.Toast

class MainActivity : Activity() {
    data class Theme(
        val name: String,
        val background: Int,
        val panel: Int,
        val accent: Int,
        val iconStyle: String = "soft",
        val wallpaperTitle: String,
        val category: String = "Mixed"
    )

    // Each preset coordinates the launcher colors with a matching app-icon frame.
    // The installed app's original icon artwork is preserved inside the frame.
    private val themes = listOf(
        Theme("Pink Bow Aesthetic", Color.rgb(43, 9, 35), Color.rgb(83, 23, 61), Color.rgb(255, 105, 190), "soft", "Pink Flowers", "Aesthetic"),
        Theme("Neon Anime Red", Color.rgb(22, 4, 12), Color.rgb(59, 8, 24), Color.rgb(255, 32, 68), "neon", "Anime Inspired Sky", "Anime"),
        Theme("Sticker Pastel", Color.rgb(35, 20, 57), Color.rgb(78, 52, 108), Color.rgb(205, 147, 255), "soft", "Cute Pastel Clouds", "Cute"),
        Theme("Luxury Fashion", Color.rgb(29, 20, 11), Color.rgb(66, 47, 25), Color.rgb(239, 190, 100), "gold", "Golden Dunes", "Luxury"),
        Theme("Dark Ghost Fantasy", Color.rgb(7, 13, 30), Color.rgb(20, 34, 58), Color.rgb(105, 190, 255), "glass", "Ghost Mist", "Ghost"),
        Theme("Sakura Pink Dream", Color.rgb(48, 8, 42), Color.rgb(91, 20, 75), Color.rgb(255, 112, 207), "soft", "Sakura Moon", "Aesthetic"),
        Theme("Sunset Paradise", Color.rgb(48, 20, 37), Color.rgb(86, 37, 58), Color.rgb(255, 166, 112), "soft", "Sunset Paradise", "Nature"),
        Theme("Neon City Ride", Color.rgb(8, 14, 39), Color.rgb(24, 27, 67), Color.rgb(79, 190, 255), "neon", "Neon City Ride", "Car"),
        Theme("Purple Night Nature", Color.rgb(27, 10, 49), Color.rgb(58, 24, 86), Color.rgb(211, 133, 255), "glass", "Purple Night Nature", "Nature"),
        Theme("Kawaii Cat Dream", Color.rgb(47, 25, 62), Color.rgb(85, 49, 105), Color.rgb(255, 166, 226), "soft", "Kawaii Cat Dream", "Cute"),
        Theme("Blue Moon Phantom", Color.rgb(5, 17, 43), Color.rgb(17, 39, 77), Color.rgb(92, 174, 255), "neon", "Blue Moon Phantom", "Ghost"),
        Theme("Golden Royal Luxe", Color.rgb(33, 22, 8), Color.rgb(73, 49, 17), Color.rgb(255, 207, 103), "gold", "Golden Royal Luxe", "Luxury"),
        Theme("Butterfly Glow", Color.rgb(31, 13, 56), Color.rgb(68, 31, 96), Color.rgb(217, 143, 255), "glass", "Butterfly Glow", "Aesthetic"),
        Theme("Cherry Blossom Night", Color.rgb(40, 10, 37), Color.rgb(78, 25, 69), Color.rgb(255, 151, 214), "soft", "Cherry Blossom Night", "Flowers"),
        Theme("Anime Scarlet Storm", Color.rgb(32, 5, 16), Color.rgb(75, 10, 28), Color.rgb(255, 54, 83), "neon", "Anime Scarlet Storm", "Anime"),
        Theme("Kawaii Lavender Kitty", Color.rgb(35, 22, 66), Color.rgb(82, 58, 128), Color.rgb(220, 170, 255), "soft", "Kawaii Lavender Kitty", "Cute"),
        Theme("Moonlit Sakura Garden", Color.rgb(34, 8, 44), Color.rgb(76, 24, 86), Color.rgb(255, 137, 218), "glass", "Moonlit Sakura Garden", "Flowers"),
        Theme("Ocean Aurora Dream", Color.rgb(5, 24, 48), Color.rgb(12, 62, 86), Color.rgb(88, 225, 220), "neon", "Ocean Aurora Dream", "Ocean"),
        Theme("Crystal Butterfly Glow", Color.rgb(27, 15, 58), Color.rgb(66, 37, 104), Color.rgb(194, 145, 255), "glass", "Crystal Butterfly Glow", "Aesthetic"),
        Theme("Royal Midnight Gold", Color.rgb(25, 18, 8), Color.rgb(68, 47, 18), Color.rgb(255, 207, 111), "gold", "Royal Midnight Gold", "Luxury"),
        Theme("Crimson Dragon Anime", Color.rgb(29, 4, 12), Color.rgb(78, 8, 23), Color.rgb(255, 58, 75), "neon", "Crimson Dragon Anime", "Anime"),
        Theme("Dreamy Cloud Pastel", Color.rgb(48, 35, 73), Color.rgb(94, 73, 132), Color.rgb(255, 190, 231), "soft", "Dreamy Cloud Pastel", "Cute"),
        Theme("Phantom Blue Eclipse", Color.rgb(5, 13, 37), Color.rgb(19, 34, 73), Color.rgb(91, 172, 255), "neon", "Phantom Blue Eclipse", "Ghost"),
        Theme("Midnight Gold", Color.rgb(7, 14, 30), Color.rgb(20, 34, 59), Color.rgb(220, 184, 96), "gold", "Golden Dunes"),
        Theme("Ocean Blue", Color.rgb(5, 22, 43), Color.rgb(15, 48, 78), Color.rgb(75, 190, 230), "neon", "Ocean Horizon"),
        Theme("Emerald Night", Color.rgb(5, 27, 25), Color.rgb(15, 52, 46), Color.rgb(105, 210, 157), "soft", "Forest Path"),
        Theme("Blossom Pink", Color.rgb(40, 18, 35), Color.rgb(78, 38, 57), Color.rgb(255, 164, 196), "soft", "Pink Flowers"),
        Theme("Lavender Dream", Color.rgb(25, 19, 43), Color.rgb(52, 41, 76), Color.rgb(198, 170, 255), "glass", "Night Sky"),
        Theme("Rose Gold", Color.rgb(39, 24, 29), Color.rgb(70, 43, 49), Color.rgb(232, 174, 158), "soft", "City Lights"),
        Theme("Sakura", Color.rgb(43, 27, 39), Color.rgb(77, 48, 68), Color.rgb(255, 190, 211), "glass", "Cute Pastel Clouds"),
        Theme("Arctic Frost", Color.rgb(13, 31, 45), Color.rgb(27, 57, 75), Color.rgb(135, 220, 245), "glass", "Blue Ocean"),
        Theme("Sunset Glow", Color.rgb(54, 28, 35), Color.rgb(91, 48, 53), Color.rgb(255, 166, 112), "soft", "Mountain Lake"),
        Theme("Aurora Green", Color.rgb(8, 34, 38), Color.rgb(16, 65, 67), Color.rgb(105, 235, 194), "neon", "Night Sky"),
        Theme("Royal Purple", Color.rgb(30, 18, 55), Color.rgb(57, 35, 88), Color.rgb(190, 145, 255), "glass", "Minimal Shapes"),
        Theme("Cherry Pop", Color.rgb(54, 17, 37), Color.rgb(91, 31, 57), Color.rgb(255, 105, 145), "soft", "Pink Flowers"),
        Theme("Sky Breeze", Color.rgb(20, 42, 65), Color.rgb(37, 70, 98), Color.rgb(125, 198, 255), "glass", "Ocean Horizon"),
        Theme("Forest Moss", Color.rgb(25, 39, 29), Color.rgb(45, 65, 43), Color.rgb(174, 201, 119), "soft", "Forest Path"),
        Theme("Cocoa Cream", Color.rgb(48, 35, 29), Color.rgb(78, 58, 47), Color.rgb(231, 190, 143), "soft", "Golden Dunes"),
        Theme("Peach Bloom", Color.rgb(55, 31, 34), Color.rgb(92, 55, 56), Color.rgb(255, 183, 151), "glass", "Cute Pastel Clouds"),
        Theme("Ice Mint", Color.rgb(14, 43, 43), Color.rgb(29, 72, 69), Color.rgb(137, 232, 206), "glass", "Blue Ocean"),
        Theme("Cosmic Violet", Color.rgb(20, 18, 48), Color.rgb(42, 36, 83), Color.rgb(157, 145, 255), "neon", "Night Sky"),
        Theme("Crimson Edge", Color.rgb(48, 18, 25), Color.rgb(83, 31, 41), Color.rgb(245, 112, 128), "neon", "Red Sports Car"),
        Theme("Silver Moon", Color.rgb(31, 37, 48), Color.rgb(57, 65, 79), Color.rgb(205, 218, 235), "glass", "Mountain Lake"),
        Theme("Tropical Teal", Color.rgb(7, 43, 48), Color.rgb(13, 72, 77), Color.rgb(93, 220, 208), "neon", "Ocean Horizon"),
        Theme("Golden Hour", Color.rgb(53, 38, 19), Color.rgb(87, 62, 31), Color.rgb(255, 205, 112), "gold", "Golden Dunes"),
        Theme("Cloud White", Color.rgb(36, 43, 54), Color.rgb(67, 77, 91), Color.rgb(220, 230, 245), "glass", "Clean Minimal Design"),
        Theme("Berry Smoothie", Color.rgb(48, 25, 49), Color.rgb(81, 43, 78), Color.rgb(236, 156, 215), "soft", "Pink Flowers"),
        Theme("Deep Space", Color.rgb(12, 16, 39), Color.rgb(29, 34, 70), Color.rgb(129, 151, 255), "neon", "Night Sky"),
        Theme("Lime Spark", Color.rgb(29, 43, 20), Color.rgb(50, 72, 33), Color.rgb(190, 230, 102), "neon", "Forest Path"),
        Theme("Coral Reef", Color.rgb(48, 29, 35), Color.rgb(81, 51, 55), Color.rgb(255, 145, 126), "soft", "Ocean Horizon"),
        Theme("Denim Blue", Color.rgb(20, 33, 54), Color.rgb(38, 56, 82), Color.rgb(116, 169, 225), "soft", "Mountain Road"),
        Theme("Orchid Mist", Color.rgb(39, 23, 52), Color.rgb(69, 43, 84), Color.rgb(220, 164, 244), "glass", "Cute Pastel Clouds"),
        Theme("Copper Night", Color.rgb(45, 29, 23), Color.rgb(76, 49, 37), Color.rgb(221, 145, 99), "gold", "City Lights"),
        Theme("Glacier Blue", Color.rgb(13, 37, 53), Color.rgb(28, 66, 87), Color.rgb(139, 218, 245), "glass", "Blue Ocean"),
        Theme("Meadow Fresh", Color.rgb(22, 42, 31), Color.rgb(41, 70, 48), Color.rgb(153, 219, 137), "soft", "Forest Path"),
        Theme("Electric Indigo", Color.rgb(19, 20, 57), Color.rgb(38, 42, 91), Color.rgb(128, 139, 255), "neon", "Anime Inspired Sky"),
        Theme("Vanilla Sky", Color.rgb(47, 41, 33), Color.rgb(79, 70, 57), Color.rgb(245, 219, 171), "soft", "Clean Minimal Design"),
        Theme("Magenta Night", Color.rgb(48, 17, 45), Color.rgb(83, 31, 75), Color.rgb(255, 120, 207), "neon", "City Lights"),
        Theme("Sage Calm", Color.rgb(31, 42, 37), Color.rgb(55, 69, 58), Color.rgb(178, 205, 169), "soft", "Forest Path"),
        Theme("Ruby Glow", Color.rgb(51, 18, 27), Color.rgb(85, 34, 44), Color.rgb(255, 125, 139), "gold", "Red Sports Car"),
        Theme("Aqua Dream", Color.rgb(10, 40, 52), Color.rgb(20, 69, 84), Color.rgb(110, 220, 235), "glass", "Ocean Horizon"),
        Theme("Amber Dusk", Color.rgb(49, 34, 20), Color.rgb(81, 57, 34), Color.rgb(246, 180, 91), "gold", "Golden Dunes"),
        Theme("Lilac Sky", Color.rgb(34, 27, 53), Color.rgb(61, 49, 85), Color.rgb(198, 177, 255), "glass", "Anime Inspired Sky"),
        Theme("Graphite Silver", Color.rgb(27, 32, 40), Color.rgb(50, 58, 68), Color.rgb(190, 202, 215), "soft", "Modern Architecture"),
        Theme("Palm Paradise", Color.rgb(12, 43, 37), Color.rgb(24, 72, 58), Color.rgb(125, 215, 160), "soft", "Blue Ocean"),
        Theme("Candy Cloud", Color.rgb(48, 31, 49), Color.rgb(82, 54, 82), Color.rgb(255, 190, 225), "glass", "Cute Pastel Clouds"),
        Theme("Storm Blue", Color.rgb(17, 28, 45), Color.rgb(36, 52, 73), Color.rgb(139, 176, 219), "neon", "Mountain Road"),
        Theme("Autumn Leaf", Color.rgb(47, 31, 22), Color.rgb(78, 52, 36), Color.rgb(218, 145, 83), "gold", "Forest Path"),
        Theme("Neon Circuit", Color.rgb(14, 29, 37), Color.rgb(26, 53, 64), Color.rgb(84, 232, 218), "neon", "Gaming Setup"),
        Theme("Pearl Pink", Color.rgb(48, 32, 40), Color.rgb(80, 56, 68), Color.rgb(242, 190, 205), "glass", "Pink Flowers"),
        Theme("Blue Horizon", Color.rgb(11, 31, 56), Color.rgb(25, 55, 88), Color.rgb(111, 179, 255), "neon", "Ocean Horizon"),
        Theme("Mocha Velvet", Color.rgb(42, 30, 29), Color.rgb(72, 52, 48), Color.rgb(211, 170, 145), "soft", "Golden Dunes"),
        Theme("Spring Meadow", Color.rgb(24, 43, 34), Color.rgb(43, 72, 52), Color.rgb(180, 224, 145), "soft", "Forest Path"),
        Theme("Quiet Horizon", Color.rgb(17, 25, 42), Color.rgb(33, 46, 68), Color.rgb(140, 178, 220), "glass", "Solo Mountain", "Alone"),
        Theme("Silent Sunset", Color.rgb(45, 25, 35), Color.rgb(75, 43, 52), Color.rgb(239, 153, 139), "soft", "Solo Sunset", "Alone"),
        Theme("Lone Wanderer", Color.rgb(18, 35, 48), Color.rgb(33, 57, 72), Color.rgb(132, 191, 213), "neon", "Solo Forest", "Alone"),
        Theme("Peaceful Mind", Color.rgb(35, 38, 48), Color.rgb(58, 63, 76), Color.rgb(190, 199, 215), "glass", "Solo Sea", "Alone"),
        Theme("Midnight Thoughts", Color.rgb(17, 19, 38), Color.rgb(35, 37, 65), Color.rgb(144, 151, 205), "neon", "Solo Night", "Alone"),
        Theme("Free Spirit", Color.rgb(36, 42, 28), Color.rgb(61, 69, 43), Color.rgb(189, 203, 130), "soft", "Solo Road", "Alone"),
        Theme("Blue Solitude", Color.rgb(15, 32, 55), Color.rgb(29, 52, 79), Color.rgb(119, 169, 222), "glass", "Solo Blue", "Alone"),
        Theme("Golden Silence", Color.rgb(49, 35, 23), Color.rgb(79, 58, 37), Color.rgb(226, 183, 115), "gold", "Solo Dunes", "Alone"),
        Theme("Rainy Window", Color.rgb(29, 37, 48), Color.rgb(51, 63, 78), Color.rgb(155, 179, 205), "glass", "Solo Rain", "Alone"),
        Theme("One Step", Color.rgb(29, 34, 42), Color.rgb(53, 61, 73), Color.rgb(184, 198, 215), "soft", "Solo Path", "Alone"),
        Theme("Forever Together", Color.rgb(49, 25, 38), Color.rgb(81, 43, 61), Color.rgb(255, 166, 190), "soft", "Couple Sunset", "Couple"),
        Theme("Two Hearts", Color.rgb(48, 22, 35), Color.rgb(82, 39, 57), Color.rgb(255, 143, 176), "glass", "Couple Silhouette", "Couple"),
        Theme("Love Story", Color.rgb(48, 28, 35), Color.rgb(79, 48, 57), Color.rgb(245, 173, 164), "soft", "Couple Beach", "Couple"),
        Theme("Our Moment", Color.rgb(31, 28, 52), Color.rgb(56, 48, 82), Color.rgb(208, 169, 235), "glass", "Couple Night", "Couple"),
        Theme("Sweet Memories", Color.rgb(52, 31, 40), Color.rgb(85, 51, 65), Color.rgb(245, 177, 193), "soft", "Couple Walk", "Couple"),
        Theme("Together Always", Color.rgb(24, 38, 49), Color.rgb(43, 62, 76), Color.rgb(155, 204, 225), "neon", "Couple Ocean", "Couple"),
        Theme("Rose Promise", Color.rgb(48, 25, 37), Color.rgb(80, 44, 61), Color.rgb(232, 157, 183), "gold", "Couple Roses", "Couple"),
        Theme("Golden Love", Color.rgb(51, 36, 23), Color.rgb(83, 59, 37), Color.rgb(246, 194, 119), "gold", "Couple Golden", "Couple"),
        Theme("Moonlight Pair", Color.rgb(23, 28, 48), Color.rgb(43, 49, 75), Color.rgb(180, 190, 235), "glass", "Couple Moon", "Couple"),
        Theme("Pink Promise", Color.rgb(49, 29, 43), Color.rgb(82, 50, 70), Color.rgb(255, 183, 211), "soft", "Couple Pink", "Couple"),
        Theme("Turbo Red", Color.rgb(48, 17, 25), Color.rgb(82, 30, 40), Color.rgb(255, 105, 105), "neon", "Red Sports Car", "Car"),
        Theme("Midnight Drive", Color.rgb(18, 25, 40), Color.rgb(35, 47, 66), Color.rgb(112, 177, 255), "glass", "City Lights", "Car"),
        Theme("Racing Gold", Color.rgb(43, 33, 20), Color.rgb(75, 56, 32), Color.rgb(244, 190, 87), "gold", "Mountain Road", "Car"),
        Theme("Electric Garage", Color.rgb(20, 28, 37), Color.rgb(38, 51, 65), Color.rgb(87, 222, 211), "neon", "Gaming Setup", "Car"),
        Theme("Carbon Black", Color.rgb(22, 25, 30), Color.rgb(43, 48, 56), Color.rgb(185, 197, 210), "soft", "Modern Architecture", "Car"),
        Theme("Street Rider", Color.rgb(23, 30, 43), Color.rgb(42, 54, 72), Color.rgb(113, 177, 245), "neon", "Motorcycle Ride", "Bike"),
        Theme("Road Legend", Color.rgb(39, 28, 22), Color.rgb(68, 49, 36), Color.rgb(226, 159, 91), "gold", "Mountain Road", "Bike"),
        Theme("Neon Rider", Color.rgb(20, 27, 40), Color.rgb(38, 47, 68), Color.rgb(111, 220, 229), "neon", "City Lights", "Bike"),
        Theme("Silver Engine", Color.rgb(31, 35, 43), Color.rgb(55, 61, 72), Color.rgb(200, 211, 224), "glass", "Modern Architecture", "Bike"),
        Theme("Trail Explorer", Color.rgb(24, 39, 30), Color.rgb(43, 64, 47), Color.rgb(165, 205, 130), "soft", "Forest Path", "Bike"),
        Theme("Rose Garden", Color.rgb(49, 25, 39), Color.rgb(82, 44, 64), Color.rgb(255, 160, 197), "soft", "Pink Flowers", "Flower"),
        Theme("Sunflower Glow", Color.rgb(50, 39, 20), Color.rgb(83, 65, 32), Color.rgb(255, 207, 95), "gold", "Golden Dunes", "Flower"),
        Theme("Lavender Field", Color.rgb(36, 27, 53), Color.rgb(63, 49, 84), Color.rgb(199, 173, 245), "glass", "Cute Pastel Clouds", "Flower"),
        Theme("Cherry Blossom", Color.rgb(49, 29, 41), Color.rgb(83, 51, 69), Color.rgb(255, 184, 208), "soft", "Pink Flowers", "Flower"),
        Theme("Wild Bloom", Color.rgb(26, 43, 32), Color.rgb(46, 70, 50), Color.rgb(167, 218, 151), "glass", "Forest Path", "Flower"),
        Theme("Pure Minimal", Color.rgb(29, 34, 43), Color.rgb(52, 59, 71), Color.rgb(211, 220, 232), "glass", "Clean Minimal Design", "Minimal"),
        Theme("Mono Lines", Color.rgb(24, 28, 35), Color.rgb(44, 50, 60), Color.rgb(173, 190, 207), "soft", "Minimal Shapes", "Minimal"),
        Theme("Soft Geometry", Color.rgb(39, 35, 49), Color.rgb(67, 60, 81), Color.rgb(203, 184, 239), "glass", "Minimal Shapes", "Minimal"),
        Theme("White Space", Color.rgb(45, 48, 54), Color.rgb(76, 81, 90), Color.rgb(232, 235, 240), "soft", "Clean Minimal Design", "Minimal"),
        Theme("Minimal Blue", Color.rgb(18, 33, 52), Color.rgb(36, 56, 80), Color.rgb(132, 185, 237), "neon", "Blue Ocean", "Minimal"),
        Theme("Urban Blue", Color.rgb(12, 27, 48), Color.rgb(27, 48, 75), Color.rgb(95, 174, 255), "neon", "Mountain Road", "Boys"),
        Theme("Neon Gamer", Color.rgb(15, 18, 42), Color.rgb(34, 39, 79), Color.rgb(110, 135, 255), "neon", "Gaming Setup", "Gaming"),
        Theme("Galaxy Explorer", Color.rgb(12, 14, 42), Color.rgb(29, 31, 78), Color.rgb(159, 151, 255), "glass", "Night Sky", "Space"),
        Theme("Rose Pastel", Color.rgb(48, 24, 43), Color.rgb(82, 45, 73), Color.rgb(255, 159, 207), "soft", "Pink Flowers", "Girls"),
        Theme("Lavender Dream Girl", Color.rgb(35, 25, 61), Color.rgb(65, 49, 99), Color.rgb(207, 174, 255), "glass", "Cute Pastel Clouds", "Girls"),
        Theme("Street Rider Blue", Color.rgb(16, 29, 45), Color.rgb(37, 54, 75), Color.rgb(110, 192, 240), "neon", "Motorcycle Ride", "Boys")
    )
    private val defaultTheme = themes.firstOrNull { it.name == "Midnight Gold" } ?: themes[0]
    private var theme = defaultTheme
    private var wallpaperUri: Uri? = null
    private var openedAsHome = false
    private val prefs by lazy { getSharedPreferences("theme_studio", MODE_PRIVATE) }
    private val backupPrefs by lazy { getSharedPreferences("as_theme_studio_backup", MODE_PRIVATE) }
    private var backupPreferenceListener: SharedPreferences.OnSharedPreferenceChangeListener? = null
    private val backupablePreferenceKeys = setOf(
        "theme",
        "has_custom_accent",
        "custom_accent",
        "icon_style",
        "icon_shape",
        "wallpaper_favorites",
        "selected_icon_pack",
        "wallpaper_uri",
        "current_home_page",
        "home_page_count",
        "drawer_columns",
        "drawer_sort_descending",
        "show_drawer_app_labels",
        "favourites",
        "favourites_order",
        "home_page_name_0",
        "home_page_apps_0",
        "home_page_name_1",
        "home_page_apps_1",
        "home_page_name_2",
        "home_page_apps_2",
        "home_page_name_3",
        "home_page_apps_3",
        "home_page_name_4",
        "home_page_apps_4",
        "home_page_name_5",
        "home_page_apps_5",
        "home_page_name_6",
        "home_page_apps_6",
        "home_page_name_7",
        "home_page_apps_7"
    )
    private val widgetHostId = 8246
    private lateinit var appWidgetHost: AppWidgetHost
    private lateinit var widgetContainer: LinearLayout
    private var currentHomePage = 0
    private var pendingWidgetId = -1
    private var activeWidgetId = -1
    private var chargingAnimator: ObjectAnimator? = null
    private var networkAnimator: ObjectAnimator? = null
    @Volatile private var updateCheckInProgress = false
    private var deviceStatusPanelRef: java.lang.ref.WeakReference<View>? = null
    private val galleryBitmapCache = object : android.util.LruCache<String, android.graphics.Bitmap>(12 * 1024) {
        override fun sizeOf(key: String, value: android.graphics.Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }
    // Keep wallpaper downloads bounded so rapid category/search changes cannot spawn unlimited threads.
    private val galleryExecutor = java.util.concurrent.ThreadPoolExecutor(
        2, 2, 0L, java.util.concurrent.TimeUnit.MILLISECONDS,
        java.util.concurrent.ArrayBlockingQueue(64),
        java.util.concurrent.ThreadPoolExecutor.AbortPolicy()
    )
    private val galleryLoadsInFlight = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    private var loadedIconPackPackage: String? = null
    private var iconPackMap: Map<String, String> = emptyMap()

    private fun restoreAndSyncBackupPreferences() {
        // Keep only small, reusable theme choices in Android Auto Backup.
        // Wallpaper files remain managed by Android's WallpaperManager; document URIs
        // and widget host IDs are deliberately excluded because they are device-local.
        val restoreEditor = prefs.edit()
        backupablePreferenceKeys.forEach { key ->
            if (!prefs.contains(key) && backupPrefs.contains(key)) {
                when (val value = backupPrefs.all[key]) {
                    is String -> restoreEditor.putString(key, value)
                    is Int -> restoreEditor.putInt(key, value)
                    is Long -> restoreEditor.putLong(key, value)
                    is Float -> restoreEditor.putFloat(key, value)
                    is Boolean -> restoreEditor.putBoolean(key, value)
                    is Set<*> -> restoreEditor.putStringSet(key, value.filterIsInstance<String>().toMutableSet())
                }
            }
        }
        restoreEditor.apply()

        fun mirrorPreference(key: String) {
            if (key !in backupablePreferenceKeys) return
            val editor = backupPrefs.edit()
            when (val value = prefs.all[key]) {
                is String -> editor.putString(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toMutableSet())
                null -> editor.remove(key)
            }
            editor.apply()
        }

        backupablePreferenceKeys.forEach(::mirrorPreference)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key != null) mirrorPreference(key)
        }
        backupPreferenceListener = listener
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep in-progress widget picker/binding/configuration IDs if Android recreates
        // this Activity while an external widget screen is in the foreground.
        pendingWidgetId = savedInstanceState?.getInt("pending_widget_id", -1) ?: -1
        activeWidgetId = savedInstanceState?.getInt("active_widget_id", -1) ?: -1
        restoreAndSyncBackupPreferences()
        val savedTheme = prefs.getString("theme", defaultTheme.name)
        theme = themes.firstOrNull { it.name == savedTheme } ?: defaultTheme
        if (!prefs.contains("icon_style")) {
            prefs.edit().putString("icon_style", theme.iconStyle).apply()
        }
        if (!prefs.contains("icon_shape")) {
            prefs.edit().putString("icon_shape", "rounded").apply()
        }
        if (prefs.getBoolean("has_custom_accent", false)) {
            theme = theme.copy(accent = prefs.getInt("custom_accent", theme.accent), name = "Custom")
        }
        wallpaperUri = prefs.getString("wallpaper_uri", null)?.let {
            runCatching { Uri.parse(it) }.getOrNull()
        }
        currentHomePage = prefs.getInt("current_home_page", 0).coerceIn(0, pageCount() - 1)
        if (currentHomePage != prefs.getInt("current_home_page", 0)) prefs.edit().putInt("current_home_page", currentHomePage).apply()
        migrateWidgetHeightsToDp()
        appWidgetHost = AppWidgetHost(this, widgetHostId)
        openedAsHome = isHomeLauncherIntent(intent)
        if (openedAsHome) showLauncherHome() else showWallpaperGallery()
    }

    private fun isHomeLauncherIntent(source: Intent?): Boolean =
        source?.action == Intent.ACTION_MAIN &&
            source.categories?.contains(Intent.CATEGORY_HOME) == true

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openedAsHome = isHomeLauncherIntent(intent)
        if (openedAsHome) showLauncherHome() else showWallpaperGallery()
    }

    @Deprecated("Use Android's predictive back handling")
    override fun onBackPressed() {
        if (openedAsHome && !showingLauncherHome) {
            showLauncherHome()
        } else {
            super.onBackPressed()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("pending_widget_id", pendingWidgetId)
        outState.putInt("active_widget_id", activeWidgetId)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        runCatching { appWidgetHost.startListening() }
        // Run after the decor view is attached again so the Home panel can be refreshed safely.
        window.decorView.post { refreshDeviceStatusPanel() }
    }

    // Refresh only when the Home screen is still the visible content. Returning from
    // Android Settings or a picker must not unexpectedly navigate away from that page.
    private fun refreshDeviceStatusPanel() {
        val oldPanel = deviceStatusPanelRef?.get() ?: return
        if (!oldPanel.isAttachedToWindow) return
        val parent = oldPanel.parent as? ViewGroup ?: return
        val index = parent.indexOfChild(oldPanel)
        if (index < 0) return
        val previousLayoutParams = oldPanel.layoutParams
        chargingAnimator?.cancel()
        chargingAnimator = null
        networkAnimator?.cancel()
        networkAnimator = null
        val refreshedPanel = buildDeviceStatusPanel()
        parent.removeViewAt(index)
        parent.addView(refreshedPanel, index, previousLayoutParams)
        deviceStatusPanelRef = java.lang.ref.WeakReference(refreshedPanel)
    }

    override fun onDestroy() {
        backupPreferenceListener?.let { prefs.unregisterOnSharedPreferenceChangeListener(it) }
        backupPreferenceListener = null
        galleryExecutor.shutdownNow()
        super.onDestroy()
    }

    override fun onPause() {
        chargingAnimator?.cancel()
        chargingAnimator = null
        networkAnimator?.cancel()
        networkAnimator = null
        runCatching { appWidgetHost.stopListening() }
        super.onPause()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 18) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun selectedTypeface(style: Int = Typeface.NORMAL): Typeface {
        val family = when (prefs.getString("text_font_style", "modern")) {
            "rounded" -> "sans-serif-rounded"
            "serif" -> "serif"
            "condensed" -> "sans-serif-condensed"
            else -> "sans-serif"
        }
        return Typeface.create(family, style)
    }

    private fun label(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            typeface = selectedTypeface(if (bold) Typeface.BOLD else Typeface.NORMAL)
        }

    private fun gap(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun setScrollablePage(content: LinearLayout) {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(content)
        }
        setContentView(scroll)
    }

    private fun pageRoot(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        val horizontal = dp(20)
        val top = dp(20)
        val bottom = dp(14)
        setPadding(horizontal, top, horizontal, bottom)
        setOnApplyWindowInsetsListener { view, insets ->
            // Android 15+ enforces edge-to-edge for targetSdk 35. Read modern
            // system-bar and display-cutout insets where the API is available,
            // while keeping the legacy path for Android 8–10.
            val safeInsets = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                insets.getInsets(
                    android.view.WindowInsets.Type.systemBars() or
                        android.view.WindowInsets.Type.displayCutout()
                )
            } else {
                null
            }
            val leftInset = safeInsets?.left ?: insets.systemWindowInsetLeft
            val topInset = safeInsets?.top ?: insets.systemWindowInsetTop
            val rightInset = safeInsets?.right ?: insets.systemWindowInsetRight
            val bottomInset = safeInsets?.bottom ?: insets.systemWindowInsetBottom
            view.setPadding(
                horizontal + leftInset,
                top + topInset,
                horizontal + rightInset,
                bottom + bottomInset
            )
            insets
        }
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(16, 6, 28), theme.background, Color.rgb(25, 8, 36))
        )
    }

    private fun card(title: String, subtitle: String, action: () -> Unit): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(theme.panel)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            addView(label(title, 16f, Color.WHITE, true))
            addView(gap(5))
            addView(label(subtitle, 12f, Color.LTGRAY))
        }

    private fun section(text: String) = label(text.uppercase(), 12f, theme.accent, true)

    private var showingLauncherHome = false

    private fun showHome() {
        if (openedAsHome) showLauncherHome() else showWallpaperGallery()
    }

    private fun showLauncherHome() {
        showingLauncherHome = true
        val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { app ->
                runCatching { packageManager.getApplicationLabel(app).toString().lowercase() }
                    .getOrDefault(app.packageName.lowercase())
            }
        val frame = android.widget.FrameLayout(this)
        val wallpaper = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Current phone wallpaper"
            setImageDrawable(runCatching { WallpaperManager.getInstance(this@MainActivity).drawable }.getOrNull())
        }
        frame.addView(wallpaper, android.widget.FrameLayout.LayoutParams(-1, -1))
        val scrim = View(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(105, 5, 10, 22), Color.argb(25, 5, 10, 22), Color.argb(150, 5, 10, 22)))
        }
        frame.addView(scrim, android.widget.FrameLayout.LayoutParams(-1, -1))

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val horizontal = dp(18)
            val top = dp(18)
            val bottom = dp(14)
            setPadding(horizontal, top, horizontal, bottom)
            // Keep launcher controls clear of status/navigation bars and display cutouts
            // while allowing the wallpaper image itself to remain edge-to-edge.
            setOnApplyWindowInsetsListener { view, insets ->
                val safeInsets = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    insets.getInsets(
                        android.view.WindowInsets.Type.systemBars() or
                            android.view.WindowInsets.Type.displayCutout()
                    )
                } else {
                    null
                }
                view.setPadding(
                    horizontal + (safeInsets?.left ?: insets.systemWindowInsetLeft),
                    top + (safeInsets?.top ?: insets.systemWindowInsetTop),
                    horizontal + (safeInsets?.right ?: insets.systemWindowInsetRight),
                    bottom + (safeInsets?.bottom ?: insets.systemWindowInsetBottom)
                )
                insets
            }
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(label("AS THEME STUDIO", 11f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(TextView(this).apply {
            text = "⚙"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(238, 197, 110))
            setOnClickListener {
                showingLauncherHome = false
                showCustomize()
            }
            contentDescription = "Open AS Theme Studio settings"
        }, LinearLayout.LayoutParams(dp(44), dp(44)))
        content.addView(top)
        val liveStatusPanel = buildDeviceStatusPanel()
        content.addView(liveStatusPanel, LinearLayout.LayoutParams(-1, -2))
        deviceStatusPanelRef = java.lang.ref.WeakReference(liveStatusPanel)
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(14)))
        content.addView(TextClock(this).apply {
            format12Hour = "hh:mm"
            format24Hour = "HH:mm"
            textSize = 48f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setShadowLayer(dp(3).toFloat(), 0f, dp(2).toFloat(), Color.BLACK)
        })
        content.addView(TextClock(this).apply {
            format12Hour = "EEEE, d MMMM"
            format24Hour = "EEEE, d MMMM"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = selectedTypeface(Typeface.BOLD)
            contentDescription = "Current date"
        })
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(24)))

        val search = TextView(this).apply {
            text = "⌕     Search apps"
            textSize = 13f
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            setPadding(dp(16), 0, dp(16), 0)
            background = GradientDrawable().apply {
                setColor(Color.argb(135, 14, 22, 38))
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), Color.argb(145, 255, 255, 255))
            }
            setOnClickListener { showingLauncherHome = false; showApps() }
        }
        content.addView(search, LinearLayout.LayoutParams(-1, dp(44)))
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(10)))

        // Expose the saved Home pages directly in the actual default-launcher UI.
        addHomePageControls(content)
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(10)))

        val grid = GridLayout(this).apply {
            columnCount = prefs.getInt("home_columns", 4).coerceIn(3, 6)
            useDefaultMargins = false
        }
        // The Home page must show only shortcuts explicitly saved to this page.
        // The All apps drawer remains the place to browse every installed app.
        val pinnedPackages = favouritePackages(currentHomePage)
        val visibleApps = apps.filter { it.packageName in pinnedPackages }
        if (visibleApps.isEmpty()) {
            content.addView(label(
                "No apps pinned to this Home page yet. Open All apps and long-press an app to add it here.",
                13f, Color.WHITE
            ).apply {
                gravity = Gravity.CENTER
                setPadding(dp(24), dp(24), dp(24), dp(24))
                background = rounded(Color.argb(115, 12, 22, 40), 18)
            }, LinearLayout.LayoutParams(-1, -2))
        }
        visibleApps.forEach { app ->
            val iconDrawable = runCatching { iconForPackage(app.packageName) }.getOrNull()
                ?: return@forEach
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(7), dp(3), dp(7))
                isClickable = true
                isFocusable = true
                setOnClickListener { launchInstalledApp(app.packageName) }
                setOnLongClickListener {
                    showAppActions(app.packageName)
                    true
                }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(iconDrawable)
                scaleType = ImageView.ScaleType.FIT_CENTER
                background = iconShapeBackground()
                setPadding(dp(7), dp(7), dp(7), dp(7))
                val homeIconSize = prefs.getInt("home_icon_size", 48).coerceIn(40, 72)
                layoutParams = LinearLayout.LayoutParams(dp(homeIconSize), dp(homeIconSize))
                contentDescription = runCatching { packageManager.getApplicationLabel(app).toString() }.getOrDefault("App")
            }
            item.addView(icon)
            if (prefs.getBoolean("show_home_app_labels", true)) {
                item.addView(label(
                    runCatching { packageManager.getApplicationLabel(app).toString() }.getOrDefault("App"),
                    prefs.getInt("home_label_size", 10).toFloat(), Color.WHITE
                ).apply { gravity = Gravity.CENTER; maxLines = 2 })
            }
            grid.addView(item, GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(2), dp(2), dp(2), dp(5))
            })
        }
        val gridScroll = ScrollView(this).apply {
            isFillViewport = false
            addView(grid)
        }
        content.addView(gridScroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = GradientDrawable().apply {
                setColor(Color.argb(150, 10, 17, 32))
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.argb(130, 255, 255, 255))
            }
        }
        bottom.addView(label("Tap Search to find all installed apps", 11f, Color.WHITE).apply {
            gravity = Gravity.CENTER
        })
        content.addView(bottom)
        frame.addView(content, android.widget.FrameLayout.LayoutParams(-1, -1))
        setContentView(frame)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.rgb(7, 13, 27)
    }

    private fun isVersionNewer(latest: String, installed: String): Boolean {
        fun parts(value: String): List<Int> = value
            .substringBefore('-')
            .split('.')
            .map { it.toIntOrNull() ?: 0 }
        val a = parts(latest)
        val b = parts(installed)
        for (index in 0 until maxOf(a.size, b.size)) {
            val left = a.getOrElse(index) { 0 }
            val right = b.getOrElse(index) { 0 }
            if (left != right) return left > right
        }
        return false
    }

    private fun checkForUpdates() {
        if (updateCheckInProgress) {
            Toast.makeText(this, "An update check is already running.", Toast.LENGTH_SHORT).show()
            return
        }
        updateCheckInProgress = true
        Toast.makeText(this, "Checking for updates…", Toast.LENGTH_SHORT).show()
        Thread {
            var connection: java.net.HttpURLConnection? = null
            try {
                connection = (java.net.URL("https://api.github.com/repos/sampathasela812-alt/as-theme-studio-/releases/latest")
                    .openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 15000
                    instanceFollowRedirects = true
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "AS-Theme-Studio-Android")
                }
                val status = connection.responseCode
                val responseStream = if (status in 200..299) connection.inputStream else connection.errorStream
                val response = responseStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (status !in 200..299) {
                    throw IllegalStateException("GitHub returned HTTP $status")
                }
                val release = JSONObject(response)
                val latestTag = release.optString("tag_name").removePrefix("v").removePrefix("V")
                val current = BuildConfig.VERSION_NAME
                val assetList = release.optJSONArray("assets") ?: JSONArray()
                var apkUrl: String? = null
                var apkName = "AS-Theme-Studio-update.apk"
                for (i in 0 until assetList.length()) {
                    val asset = assetList.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    val candidateUrl = asset.optString("browser_download_url")
                    val parsedUrl = runCatching { Uri.parse(candidateUrl) }.getOrNull()
                    val safeReleaseAssetUrl = parsedUrl != null &&
                        parsedUrl.scheme.equals("https", ignoreCase = true) &&
                        parsedUrl.host.equals("github.com", ignoreCase = true) &&
                        parsedUrl.userInfo == null &&
                        parsedUrl.port == -1 &&
                        parsedUrl.fragment == null &&
                        parsedUrl.path.orEmpty().startsWith(
                            "/sampathasela812-alt/as-theme-studio-/releases/download/"
                        )
                    if (name.endsWith(".apk", ignoreCase = true) && safeReleaseAssetUrl) {
                        apkUrl = candidateUrl
                        // Treat release asset names as untrusted input before using them
                        // as a DownloadManager destination filename.
                        apkName = name
                            .replace(Regex("[^A-Za-z0-9._-]"), "_")
                            .take(100)
                            .let { safeName ->
                                if (safeName.endsWith(".apk", ignoreCase = true)) safeName
                                else "AS-Theme-Studio-update.apk"
                            }
                        break
                    }
                }
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    if (latestTag.isBlank() || !isVersionNewer(latestTag, current)) {
                        Toast.makeText(this, "You are using the latest version ($current).", Toast.LENGTH_LONG).show()
                    } else if (apkUrl.isNullOrBlank()) {
                        Toast.makeText(this, "Version $latestTag is available, but its valid GitHub APK is not attached yet.", Toast.LENGTH_LONG).show()
                    } else {
                        val downloadUrl = apkUrl ?: return@runOnUiThread
                        AlertDialog.Builder(this)
                            .setTitle("Update available")
                            .setMessage("Version $latestTag is available. Your existing settings and themes will be kept. Download the update now?")
                            .setNegativeButton("Later", null)
                            .setPositiveButton("Download") { _, _ ->
                                try {
                                    if (android.os.Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
                                        AlertDialog.Builder(this)
                                            .setTitle("Allow app updates")
                                            .setMessage("Android needs permission to install updates downloaded by AS Theme Studio. Enable Allow from this source, then return and check for updates again.")
                                            .setNegativeButton("Cancel", null)
                                            .setPositiveButton("Open settings") { _, _ ->
                                                runCatching {
                                                    startActivity(Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
                                                }.onFailure {
                                                    Toast.makeText(this, "Open Android Settings and allow installs for AS Theme Studio.", Toast.LENGTH_LONG).show()
                                                }
                                            }.show()
                                        return@setPositiveButton
                                    }
                                    val request = android.app.DownloadManager.Request(Uri.parse(downloadUrl))
                                        .setTitle("AS Theme Studio $latestTag")
                                        .setDescription("Downloading app update")
                                        .setMimeType("application/vnd.android.package-archive")
                                        .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                        .setDestinationInExternalFilesDir(this, "updates", apkName)
                                    val manager = getSystemService(DOWNLOAD_SERVICE) as android.app.DownloadManager
                                    manager.enqueue(request)
                                    Toast.makeText(this, "Update downloading. Open the download notification when complete to install.", Toast.LENGTH_LONG).show()
                                } catch (error: Exception) {
                                    Toast.makeText(this, "Could not start download: ${error.message}", Toast.LENGTH_LONG).show()
                                }
                            }.show()
                    }
                }
            } catch (error: Exception) {
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    Toast.makeText(this, "Update check failed: ${error.message ?: "Check your internet connection and try again."}", Toast.LENGTH_LONG).show()
                }
            } finally {
                connection?.disconnect()
                updateCheckInProgress = false
            }
        }.start()
    }
    private fun showCustomize() {
        val root = pageRoot()
        root.setPadding(dp(16), dp(12), dp(16), dp(10))
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(16))
        }

        content.addView(label("AS THEME STUDIO  ✦", 12f, Color.rgb(232, 190, 91), true))
        content.addView(gap(7))
        val launcherSetup = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(24, 48, 83), Color.rgb(8, 20, 42))).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), Color.rgb(232, 190, 91))
            }
        }
        launcherSetup.addView(label("MAKE AS THEME STUDIO YOUR HOME SCREEN", 11f, Color.rgb(238, 197, 110), true))
        launcherSetup.addView(gap(4))
        launcherSetup.addView(label("Use your selected wallpaper and coordinated app icons on the custom AS launcher.", 11f, Color.rgb(220, 228, 242)))
        launcherSetup.addView(gap(8))
        launcherSetup.addView(Button(this).apply {
            text = "Set as default Home app"
            isAllCaps = false
            setTextColor(Color.rgb(12, 22, 39))
            background = rounded(Color.rgb(232, 190, 91), 14)
            setOnClickListener {
                val settingsIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Intent(android.provider.Settings.ACTION_HOME_SETTINGS)
                } else {
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                }
                runCatching { startActivity(settingsIntent) }.onFailure {
                    val chooser = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                    runCatching { startActivity(Intent.createChooser(chooser, "Choose Home app")) }
                        .onFailure { Toast.makeText(this@MainActivity, "Open Android Settings and choose AS Theme Studio as your Home app.", Toast.LENGTH_LONG).show() }
                }
            }
        }, LinearLayout.LayoutParams(-1, dp(44)))
        content.addView(launcherSetup)
        content.addView(gap(12))
        content.addView(label("Make every screen\nyour signature.", 28f, Color.WHITE, true))
        content.addView(gap(6))
        content.addView(label("Discover premium Smart Themes with coordinated wallpapers, matching icons and widgets.", 13f, Color.rgb(205, 213, 229)))
        content.addView(gap(16))

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(17), dp(17), dp(16))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(65, 27, 105), Color.rgb(15, 24, 61), Color.rgb(7, 13, 30))).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), Color.rgb(179, 130, 255))
            }
        }
        hero.addView(label("✦  FEATURED COLLECTION", 10f, Color.rgb(224, 190, 255), true))
        hero.addView(gap(7))
        hero.addView(label("Dreams Collection", 24f, Color.WHITE, true))
        hero.addView(label("Fantasy • Glow • Pastel • Galaxy", 11f, Color.rgb(224, 213, 244)))
        hero.addView(gap(12))
        val heroArt = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, dp(190))
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = galleryPlaceholder("Dreams Collection", Color.rgb(210, 130, 255), Color.rgb(29, 20, 57))
            contentDescription = "Featured Dreams Smart Theme artwork"
        }
        hero.addView(heroArt)
        val featuredWallpaper = galleryWallpapers.firstOrNull { it.title == "Kawaii Cat Dream" }
            ?: galleryWallpapers.first()
        val heroKey = featuredWallpaper.imageUrl + "|home-featured"
        if (galleryLoadsInFlight.add(heroKey)) {
            try {
                galleryExecutor.execute {
                    val bitmap = runCatching { loadGalleryBitmap(featuredWallpaper.imageUrl, 900, 620) }.getOrNull()
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed && heroArt.isAttachedToWindow && bitmap != null) heroArt.setImageBitmap(bitmap)
                        galleryLoadsInFlight.remove(heroKey)
                    }
                }
            } catch (_: java.util.concurrent.RejectedExecutionException) {
                galleryLoadsInFlight.remove(heroKey)
            }
        }
        hero.addView(gap(12))
        hero.addView(Button(this).apply {
            text = "Explore Dreams Collection  →"
            isAllCaps = false
            setTextColor(Color.rgb(20, 12, 37))
            background = rounded(Color.rgb(220, 177, 255), 16)
            setOnClickListener { showThemes() }
        }, LinearLayout.LayoutParams(-1, dp(48)))
        content.addView(hero)
        content.addView(gap(18))

        val sectionHeader = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        sectionHeader.addView(label("Explore collections", 19f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        sectionHeader.addView(Button(this).apply {
            text = "SEE ALL  ›"
            textSize = 10f
            isAllCaps = false
            setTextColor(Color.rgb(232, 190, 91))
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { showThemes() }
        })
        content.addView(sectionHeader)
        content.addView(gap(9))

        val collections = listOf(
            Triple("Fantastic Design", "Blue glow • Butterflies • Galaxy", "Ocean Aurora Dream"),
            Triple("Cool Vibes Themes", "Fire • Dark • Neon • Bold", "Crimson Dragon Anime"),
            Triple("Customized For You", "Anime • Couple • Aesthetic", "Kawaii Lavender Kitty"),
            Triple("Trendy Smart Themes", "Luxury • Cars • Nature • More", "Golden Royal Luxe")
        )
        collections.forEachIndexed { index, collection ->
            val themeItem = themes.firstOrNull { it.name == collection.third }
            val wallpaper = galleryWallpapers.firstOrNull { it.title == themeItem?.wallpaperTitle }
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(10), dp(12), dp(10))
                background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    intArrayOf(Color.rgb(25, 31, 58), Color.rgb(12, 19, 39))).apply {
                    cornerRadius = dp(18).toFloat()
                    setStroke(dp(1), Color.argb(150, 232, 190, 91))
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { showThemes() }
            }
            val art = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(100), dp(112))
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = galleryPlaceholder(collection.first, themeItem?.accent ?: Color.CYAN,
                    themeItem?.background ?: Color.DKGRAY)
                contentDescription = collection.first + " collection preview"
            }
            card.addView(art)
            if (wallpaper != null) {
                val key = wallpaper.imageUrl + "|home-collection|" + index
                if (galleryLoadsInFlight.add(key)) {
                    try {
                        galleryExecutor.execute {
                            val bitmap = runCatching { loadGalleryBitmap(wallpaper.imageUrl, 360, 480) }.getOrNull()
                            runOnUiThread {
                                if (!isFinishing && !isDestroyed && art.isAttachedToWindow && bitmap != null) art.setImageBitmap(bitmap)
                                galleryLoadsInFlight.remove(key)
                            }
                        }
                    } catch (_: java.util.concurrent.RejectedExecutionException) {
                        galleryLoadsInFlight.remove(key)
                    }
                }
            }
            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(2), 0, dp(2))
            }
            details.addView(label(collection.first, 16f, Color.WHITE, true))
            details.addView(gap(5))
            details.addView(label(collection.second, 11f, Color.rgb(193, 201, 220)))
            details.addView(gap(8))
            details.addView(label("Explore collection  →", 11f, Color.rgb(232, 190, 91), true))
            card.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
            content.addView(card, LinearLayout.LayoutParams(-1, -2))
            content.addView(gap(9))
        }

        content.addView(gap(5))
        content.addView(label("MAKE IT YOURS", 10f, Color.rgb(232, 190, 91), true))
        content.addView(gap(8))
        val shortcuts = listOf(
            Triple("✣", "App Icons", "Customize matching icon styles"),
            Triple("▦", "Widgets", "Clock, battery and more")
        )
        shortcuts.forEach { shortcut ->
            content.addView(card(shortcut.second, shortcut.third) {
                when (shortcut.second) {
                    "Wallpapers" -> showWallpaperGallery()
                    "App Icons" -> showIconDesignGallery()
                    else -> showWidgetsCatalog()
                }
            })
            content.addView(gap(8))
        }
        content.addView(card("Set as phone Home app", "Preview your selected wallpaper and themed icons on the launcher") {
            openHomeSettings()
        })
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(7), dp(4), dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(20, 36, 64), Color.rgb(6, 13, 28))).apply {
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), Color.rgb(232, 190, 91))
            }
        }
        fun navItem(symbol: String, title: String, action: () -> Unit) =
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))
                isClickable = true
                isFocusable = true
                setOnClickListener { action() }
                addView(label(symbol, 20f, Color.rgb(232, 190, 91), true))
                addView(label(title, 10f, Color.WHITE, true))
            }
        nav.addView(navItem("⌂", "Home") { showCustomize() }, LinearLayout.LayoutParams(0, -2, 1f))
        nav.addView(navItem("✦", "Themes") { showThemes() }, LinearLayout.LayoutParams(0, -2, 1f))
        nav.addView(navItem("▦", "Widgets") { showWidgetsCatalog() }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(nav)
        setContentView(root)
        window.statusBarColor = theme.background
        window.navigationBarColor = theme.background
    }

    private fun showWidgetsCatalog() {
        val root = pageRoot()
        root.addView(header("Widgets"))
        root.addView(gap(6))
        root.addView(label("Small details that make your screen feel special.", 13f, Color.LTGRAY))
        root.addView(gap(14))
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(18), dp(18), dp(18))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(23, 48, 87), Color.rgb(7, 17, 37))).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.rgb(232, 190, 91))
            }
        }
        hero.addView(label("▦", 34f, Color.rgb(232, 190, 91), true))
        hero.addView(gap(8))
        hero.addView(label("Your widgets, your way", 21f, Color.WHITE, true))
        hero.addView(label("Browse widgets supplied by apps already installed on your phone.", 12f, Color.rgb(220, 231, 245)))
        root.addView(hero); root.addView(gap(16))
        root.addView(section("AVAILABLE ON THIS DEVICE")); root.addView(gap(8))
        val providers = runCatching { AppWidgetManager.getInstance(this).installedProviders }.getOrDefault(emptyList())
        val list = GridLayout(this).apply { columnCount = 2; useDefaultMargins = false }
        if (providers.isEmpty()) {
            list.addView(card("No widgets found yet", "Apps that provide Android widgets will appear here after installation.") {})
        } else {
            providers.sortedBy { runCatching { it.loadLabel(packageManager).toString().lowercase() }.getOrDefault("") }.forEach { provider ->
                val title = runCatching { provider.loadLabel(packageManager).toString() }.getOrDefault(provider.provider.packageName)
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(12), dp(12), dp(12), dp(12)); background = rounded(theme.panel, 16)
                }
                val appIcon = runCatching { packageManager.getApplicationIcon(provider.provider.packageName) }.getOrNull()
                val icon = ImageView(this).apply {
                    appIcon?.let { setImageDrawable(it) }
                    background = rounded(Color.rgb(31, 48, 77), 14)
                    layoutParams = LinearLayout.LayoutParams(dp(46), dp(46)).apply { marginEnd = dp(12) }
                }
                row.addView(icon)
                val textBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                textBox.addView(label(title, 14f, Color.WHITE, true))
                textBox.addView(label(provider.provider.packageName, 10f, Color.LTGRAY))
                row.addView(textBox, LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(label("✓", 18f, Color.rgb(232, 190, 91), true))
                list.addView(row); list.addView(gap(8))
            }
        }
        val scroll = ScrollView(this); scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(card("How to add a widget", "Use your phone launcher’s widget picker. This app helps you discover compatible widget providers.") {})
        root.addView(gap(8))
        setContentView(root)
    }

    private fun buildDeviceStatusPanel(): View {
        val battery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else -1
        val chargingState = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = chargingState == BatteryManager.BATTERY_STATUS_CHARGING ||
            chargingState == BatteryManager.BATTERY_STATUS_FULL
        val connectivity = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val capabilities = connectivity.getNetworkCapabilities(connectivity.activeNetwork)
            ?.takeIf {
                it.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    it.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
        val connection = when {
            capabilities == null -> "Offline"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile data"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }
        val style = prefs.getString("status_panel_style", "glass")
        val characterStyle = prefs.getString("status_character_style", "owl")
        val panelColor = when (style) {
            "pink" -> Color.rgb(75, 42, 61)
            "lavender" -> Color.rgb(54, 45, 78)
            "minimal" -> Color.TRANSPARENT
            else -> theme.panel
        }
        val batteryCharacter = when (characterStyle) {
            "pets" -> if (charging) "🐱" else if (percent in 0..20) "🐰" else "🐶"
            "stars" -> if (charging) "🌟" else if (percent in 0..20) "🌙" else "✨"
            else -> if (charging) "🦉💛" else if (percent in 0..20) "🦉💤" else "🦉"
        }
        val networkCharacter = when {
            capabilities == null -> "🥺"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> if (characterStyle == "owl") "🦉📶" else "📶"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> if (characterStyle == "owl") "🦉📱" else "📱"
            else -> "🌐"
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = if (style == "minimal") null else rounded(panelColor, 18)
            val batteryGroup = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val batteryFace = label(batteryCharacter, 23f, Color.WHITE, true)
            batteryFace.contentDescription = "Battery character"
            batteryGroup.addView(batteryFace)
            val batteryText = label(if (percent >= 0) "$percent%" else "Battery", 13f,
                if (percent in 0..20) Color.rgb(255, 125, 125) else theme.accent, true)
            batteryGroup.addView(batteryText)
            addView(batteryGroup, LinearLayout.LayoutParams(0, -2, 1f))
            val networkGroup = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val networkFace = label(networkCharacter, 22f, Color.WHITE, true)
            networkFace.contentDescription = "Network connection character"
            networkGroup.addView(networkFace)
            networkGroup.addView(label(" $connection", 11f, Color.WHITE, true))
            networkGroup.addView(buildSignalBars(capabilities != null))
            addView(networkGroup)
            // Give the connected character a gentle pulse; keep it still while offline.
            if (capabilities != null) {
                networkAnimator = ObjectAnimator.ofFloat(networkFace, View.ALPHA, 0.65f, 1f).apply {
                    duration = 900L
                    repeatMode = ValueAnimator.REVERSE
                    repeatCount = ValueAnimator.INFINITE
                    start()
                }
            }
            val pulseEnabled = prefs.getBoolean("charging_pulse", true)
            if (charging && pulseEnabled) {
                val animator = ObjectAnimator.ofFloat(batteryFace, View.SCALE_X, 1f, 1.13f).apply {
                    duration = 650L
                    repeatMode = ValueAnimator.REVERSE
                    repeatCount = ValueAnimator.INFINITE
                    start()
                }
                chargingAnimator = animator
            }
        }
    }

    private fun buildSignalBars(connected: Boolean): View {
        val design = prefs.getString("signal_bar_style", "bars")
        val activeColor = if (connected) theme.accent else Color.GRAY
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM or Gravity.CENTER_VERTICAL
            val heights = when (design) {
                "dots" -> listOf(5, 5, 5, 5)
                "wave" -> listOf(5, 10, 15, 20)
                else -> listOf(6, 10, 15, 20)
            }
            heights.forEachIndexed { index, height ->
                val bar = View(this@MainActivity).apply {
                    background = rounded(
                        if (connected && (design == "dots" || index < 3)) activeColor
                        else if (connected && index == 3) Color.argb(130, Color.red(activeColor), Color.green(activeColor), Color.blue(activeColor))
                        else Color.GRAY,
                        if (design == "dots") 8 else 3
                    )
                }
                addView(bar, LinearLayout.LayoutParams(dp(if (design == "dots") 4 else 3), dp(height)).apply {
                    marginEnd = dp(2)
                })
            }
        }
    }

    private fun showDeviceStatusSettings() {
        val root = pageRoot()
        root.addView(header("Battery & network style"))
        root.addView(gap(12))
        root.addView(label("Choose how the live battery percentage and network connection appear in the home-screen panel.", 13f, Color.LTGRAY))
        root.addView(gap(14))
        listOf(
            "glass" to "Theme glass panel",
            "pink" to "Blossom pink",
            "lavender" to "Lavender glow",
            "minimal" to "Minimal transparent"
        ).forEach { (key, title) ->
            root.addView(card(title, if (prefs.getString("status_panel_style", "glass") == key) "✓ Selected" else "Apply this style") {
                prefs.edit().putString("status_panel_style", key).apply()
                showDeviceStatusSettings()
            })
            root.addView(gap(8))
        }
        root.addView(gap(8))
        root.addView(section("Battery & network characters"))
        listOf(
            "owl" to "Cute Owl Family",
            "pets" to "Cute Pet Friends",
            "stars" to "Dreamy Stars"
        ).forEach { (key, title) ->
            root.addView(card(title, if (prefs.getString("status_character_style", "owl") == key) "✓ Selected" else "Preview this character family") {
                prefs.edit().putString("status_character_style", key).apply()
                showDeviceStatusSettings()
            })
            root.addView(gap(8))
        }
        root.addView(section("Signal indicator design"))
        listOf(
            "bars" to "Classic signal bars",
            "dots" to "Cute signal dots",
            "wave" to "Wave signal bars"
        ).forEach { (key, title) ->
            root.addView(card(title, if (prefs.getString("signal_bar_style", "bars") == key) "✓ Selected" else "Use this signal design") {
                prefs.edit().putString("signal_bar_style", key).apply()
                showDeviceStatusSettings()
            })
            root.addView(gap(8))
        }
        val pulseEnabled = prefs.getBoolean("charging_pulse", true)
        root.addView(card(if (pulseEnabled) "Turn off charging pulse" else "Turn on charging pulse",
            if (pulseEnabled) "Disable the soft charging animation" else "Animate the battery label while charging") {
            prefs.edit().putBoolean("charging_pulse", !pulseEnabled).apply()
            showDeviceStatusSettings()
        })
        root.addView(gap(10))
        root.addView(card("Apply and return", "Show your selected battery and network panel") { showHome() })
        setScrollablePage(root)
    }

    private fun showTextStyleSettings() {
        val root = pageRoot()
        root.addView(header("Text appearance"))
        root.addView(gap(12))
        root.addView(label("Choose a font style for AS Theme Studio labels, app names and the home clock. This does not change Android system fonts.", 13f, Color.LTGRAY))
        root.addView(gap(16))
        listOf(
            "modern" to "Modern sans",
            "rounded" to "Soft rounded",
            "serif" to "Classic serif",
            "condensed" to "Compact condensed"
        ).forEach { (key, title) ->
            root.addView(card(title, if (prefs.getString("text_font_style", "modern") == key) "✓ Selected" else "Preview this text style") {
                prefs.edit().putString("text_font_style", key).apply()
                showTextStyleSettings()
            })
            root.addView(gap(8))
        }
        root.addView(gap(10))
        root.addView(card("Apply and return", "Refresh labels and clock with the selected font") { showHome() })
        setScrollablePage(root)
    }

    private fun showClockSettings() {
        val root = pageRoot()
        root.addView(header("Clock & decorations"))
        root.addView(gap(12))
        root.addView(label("Personalize the clock shown in your home-screen preview.", 13f, Color.LTGRAY))
        root.addView(gap(14))
        root.addView(section("Clock style"))
        listOf(
            "classic" to "Classic digital",
            "minimal" to "Minimal",
            "soft" to "Soft 12-hour",
            "seconds" to "Digital with seconds"
        ).forEach { (key, title) ->
            root.addView(card(title, if (prefs.getString("clock_style", "classic") == key) "✓ Selected" else "Preview this clock style") {
                prefs.edit().putString("clock_style", key).apply()
                showClockSettings()
            })
            root.addView(gap(8))
        }
        root.addView(gap(8))
        root.addView(section("Clock color"))
        listOf(
            "theme" to "Match current theme",
            "pink" to "Blossom pink",
            "lavender" to "Lavender",
            "blue" to "Baby blue",
            "white" to "White"
        ).forEach { (key, title) ->
            root.addView(card(title, if (prefs.getString("clock_color", "theme") == key) "✓ Selected" else "Apply clock color") {
                prefs.edit().putString("clock_color", key).apply()
                showClockSettings()
            })
            root.addView(gap(8))
        }
        root.addView(gap(8))
        root.addView(section("Decoration"))
        listOf("✦", "♡", "🌸", "✿", "🦋", "✨", "⭐", "☁", "🌙", "💗").forEach { symbol ->
            root.addView(card(symbol, if ((prefs.getString("clock_decoration", "✦") ?: "✦") == symbol) "✓ Selected" else "Use this decoration") {
                prefs.edit().putString("clock_decoration", symbol).apply()
                showClockSettings()
            })
            root.addView(gap(6))
        }
        root.addView(gap(10))
        root.addView(card("Apply and return", "Show your selected clock design on the home screen") { showHome() })
        setScrollablePage(root)
    }

    private fun showWallpaperSettings() {
        val root = pageRoot()
        root.addView(header("Wallpaper visibility"))
        root.addView(gap(12))
        root.addView(label("Adjust the visibility of your selected home background. A lower value makes the theme panels easier to read.", 13f, Color.LTGRAY))
        root.addView(gap(16))
        listOf(100 to "Full brightness", 85 to "Slightly dim", 70 to "Medium dim", 50 to "Dark", 30 to "Very dark").forEach { (value, title) ->
            root.addView(card(title, if (prefs.getInt("wallpaper_opacity", 100) == value) "✓ Selected" else "$value% visibility") {
                prefs.edit().putInt("wallpaper_opacity", value).apply()
                showWallpaperSettings()
            })
            root.addView(gap(8))
        }
        if (wallpaperUri != null) {
            root.addView(gap(8))
            root.addView(card("Remove selected wallpaper", "Return to the theme background without deleting the image from your phone") {
                wallpaperUri = null
                prefs.edit().remove("wallpaper_uri").apply()
                showHome()
                Toast.makeText(this, "Home wallpaper cleared", Toast.LENGTH_SHORT).show()
            })
        }
        root.addView(gap(8))
        root.addView(card("Apply and return", "Refresh the home screen with this wallpaper setting") { showHome() })
        setScrollablePage(root)
    }

    private fun showAbout() {
        val root = pageRoot()
        root.addView(header("Help & about"))
        root.addView(gap(14))
        root.addView(label("AS Theme Studio", 24f, Color.WHITE, true))
        root.addView(label("Version ${BuildConfig.VERSION_NAME}  •  AS GLOBAL", 13f, theme.accent, true))
        root.addView(gap(18))
        root.addView(section("Getting started"))
        root.addView(gap(8))
        root.addView(label("1. Choose a theme and personalize the accent, clock and text style.\n\n2. Select a photo for the AS Theme Studio home background.\n\n3. Open All apps and long-press an app to add it to favourites or a folder.\n\n4. Add supported widgets and adjust their size, width and alignment.\n\n5. Open Home screen settings and select AS Theme Studio to use it as your default launcher.", 13f, Color.LTGRAY))
        root.addView(gap(18))
        root.addView(section("Important Android notes"))
        root.addView(gap(8))
        root.addView(label("• A selected gallery or device photo is applied to the Android Home-screen wallpaper when Android permits it; lock-screen wallpaper is not changed.\n\n• To return to your previous launcher, open Home screen settings and choose your phone's original Home app.\n\n• Widgets and launcher features may behave differently across devices.\n\n• Wallpaper access may not transfer in backups; widgets may need to be added again on another device.\n\n• Network symbols show connection type/presence, not measured mobile signal strength.\n\n• This launcher cannot change the Android lock screen or system-wide fonts.", 13f, Color.LTGRAY))
        root.addView(gap(18))
        root.addView(card("Back to home", "Return to your AS Theme Studio home screen") { showHome() })
        setContentView(root)
    }

    private fun previewThemePreset(item: Theme) {
        val wallpaper = galleryWallpapers.firstOrNull { it.title == item.wallpaperTitle }
        val previewRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = rounded(item.background, 18)
        }
        val wallpaperPreview = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, dp(205))
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = galleryPlaceholder(item.wallpaperTitle, item.accent, item.background)
            contentDescription = "${item.name} theme wallpaper preview"
        }
        val themePreviewApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { app ->
                runCatching { packageManager.getApplicationLabel(app).toString().lowercase() }
                    .getOrDefault(app.packageName.lowercase())
            }
            .take(4)
        val phoneMockup = android.widget.FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, dp(350))
            background = rounded(Color.rgb(5, 9, 18), 26)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            clipToOutline = true
        }
        wallpaperPreview.layoutParams = android.widget.FrameLayout.LayoutParams(-1, -1)
        phoneMockup.addView(wallpaperPreview)
        val phoneOverlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(70, 4, 8, 18), Color.TRANSPARENT, Color.argb(90, 4, 8, 18)))
        }
        val mockStatus = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        mockStatus.addView(label("9:41", 10f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        mockStatus.addView(label("♥  4G  ▮▮▮  ▰", 9f, Color.WHITE, true))
        phoneOverlay.addView(mockStatus)
        phoneOverlay.addView(gap(35))
        phoneOverlay.addView(TextClock(this).apply {
            format12Hour = "hh:mm"
            format24Hour = "HH:mm"
            textSize = 39f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setShadowLayer(dp(3).toFloat(), 0f, dp(2).toFloat(), Color.BLACK)
        })
        phoneOverlay.addView(TextClock(this).apply {
            format12Hour = "EEEE  •  d MMMM"
            format24Hour = "EEEE  •  d MMMM"
            textSize = 9f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setShadowLayer(dp(2).toFloat(), 0f, dp(1).toFloat(), Color.BLACK)
        })
        phoneOverlay.addView(gap(14))
        phoneOverlay.addView(label("✦  ${item.name}  ✦", 11f, Color.WHITE, true))
        phoneOverlay.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        val homeIcons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(7), dp(5), dp(7))
            background = GradientDrawable().apply {
                setColor(Color.argb(105, 8, 12, 25))
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), Color.argb(95, 255, 255, 255))
            }
        }
        themePreviewApps.forEach { app ->
            homeIcons.addView(
                buildThemedPreviewApp(app, item.iconStyle, 42, true),
                LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    marginStart = dp(3)
                    marginEnd = dp(3)
                }
            )
        }
        if (themePreviewApps.isNotEmpty()) phoneOverlay.addView(homeIcons)
        phoneMockup.addView(phoneOverlay, android.widget.FrameLayout.LayoutParams(-1, -1))
        previewRoot.addView(phoneMockup)
        previewRoot.addView(gap(12))
        previewRoot.addView(label("LIVE HOME-SCREEN THEME PREVIEW", 10f, item.accent, true))
        previewRoot.addView(gap(5))
        previewRoot.addView(label(item.name, 21f, Color.WHITE, true))
        previewRoot.addView(label("${item.category}  ·  ${item.iconStyle.replaceFirstChar { it.uppercase() }} icon style", 12f, Color.LTGRAY))
        previewRoot.addView(gap(12))

        previewRoot.addView(gap(10))
        previewRoot.addView(label("Your selected colours", 12f, Color.LTGRAY))
        previewRoot.addView(gap(6))
        val swatches = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(item.background, item.panel, item.accent).forEach { color ->
            swatches.addView(View(this).apply {
                background = rounded(color, 12)
            }, LinearLayout.LayoutParams(0, dp(13), 1f).apply {
                marginEnd = dp(5)
            })
        }
        previewRoot.addView(swatches)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Preview theme")
            .setView(previewRoot)
            .setNegativeButton("Close", null)
            .setPositiveButton("Apply theme", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                dialog.dismiss()
                val matchingWallpaper = galleryWallpapers.firstOrNull { it.title == item.wallpaperTitle }
                if (matchingWallpaper != null) {
                    showWallpaperTargetDialog { wallpaperFlags ->
                        applyGalleryWallpaper(matchingWallpaper, wallpaperFlags, themePreset = item)
                    }
                } else {
                    saveThemePreset(item)
                    Toast.makeText(this, "${item.name} theme colours and icon style saved. Matching wallpaper is not available yet.", Toast.LENGTH_LONG).show()
                    showThemes()
                }
            }
        }
        dialog.show()

        val themePreviewLoadKey = wallpaper?.imageUrl + "|theme-dialog|" + System.identityHashCode(wallpaperPreview)
        if (wallpaper != null && galleryLoadsInFlight.add(themePreviewLoadKey)) {
            try {
                galleryExecutor.execute {
                    try {
                        val bitmap = runCatching { loadGalleryBitmap(wallpaper.imageUrl, 700, 500) }.getOrNull()
                        if (bitmap != null) runOnUiThread {
                            if (!isFinishing && !isDestroyed && wallpaperPreview.isAttachedToWindow) {
                                wallpaperPreview.setImageBitmap(bitmap)
                            }
                        }
                    } finally {
                        galleryLoadsInFlight.remove(themePreviewLoadKey)
                    }
                }
            } catch (_: java.util.concurrent.RejectedExecutionException) {
                galleryLoadsInFlight.remove(themePreviewLoadKey)
            }
        }
    }

    private fun themePackCategory(item: Theme): String {
        val declared = item.category.trim()
        val value = (item.name + " " + item.wallpaperTitle + " " + declared).lowercase()
        return when {
            declared.equals("Car", true) || declared.equals("Cars", true) -> "Cars"
            declared.equals("Bike", true) || declared.equals("Bikes", true) -> "Bikes"
            declared.equals("Flower", true) || declared.equals("Flowers", true) -> "Flowers"
            declared.equals("Ocean", true) -> "Ocean"
            declared.equals("Alone", true) || "solo " in value -> "Alone"
            declared.equals("Couple", true) || "couple" in value -> "Couple"
            declared.equals("Minimal", true) || "minimal" in value -> "Minimal"
            declared.equals("Boys", true) -> "Boys"
            declared.equals("Girls", true) -> "Girls"
            "gaming" in value || "circuit" in value -> "Gaming"
            "space" in value || "cosmic" in value -> "Space"
            declared in listOf("Aesthetic", "Anime", "Cute", "Ghost", "Nature", "Luxury") -> declared
            "anime" in value -> "Anime"
            "ghost" in value || "phantom" in value -> "Ghost"
            "flower" in value || "blossom" in value || "sakura" in value -> "Flowers"
            "car" in value || "ride" in value -> "Cars"
            "bike" in value || "motorcycle" in value -> "Bikes"
            "ocean" in value || "sea" in value -> "Ocean"
            "forest" in value || "nature" in value || "green" in value -> "Nature"
            "gold" in value || "royal" in value || "luxury" in value -> "Luxury"
            "cute" in value || "kitty" in value || "cloud" in value -> "Cute"
            else -> "Aesthetic"
        }
    }

    private fun showThemes() {
        val root = pageRoot()
        root.addView(header("Professional Theme Packs"))
        root.addView(gap(6))
        root.addView(label("Complete theme packs with coordinated wallpaper, matching icons and a polished home-screen look.", 13f, Color.LTGRAY))
        root.addView(gap(12))
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(23, 48, 87), Color.rgb(7, 17, 37))).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.rgb(232, 190, 91))
            }
        }
        hero.addView(label("✦  PROFESSIONAL SMART THEME COLLECTION", 11f, Color.rgb(232, 190, 91), true))
        hero.addView(gap(6))
        hero.addView(label("Complete Smart Theme Packs", 21f, Color.WHITE, true))
        hero.addView(label("One coordinated look for your home screen.", 12f, Color.rgb(220, 230, 245)))
        root.addView(hero)
        root.addView(gap(12))

        val search = EditText(this).apply {
            hint = "Search themes"
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(theme.panel, 16)
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(48)))
        root.addView(gap(10))

        val categories = listOf("All") + themes.map { themePackCategory(it) }.distinct().sorted()
        var selectedCategory = "All"
        var searchText = ""
        val categoryRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val categoryScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(categoryRow)
        }
        root.addView(categoryScroll)
        root.addView(gap(10))

        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val listScroll = ScrollView(this).apply { isFillViewport = false; addView(list) }
        val pendingThemeImages = mutableListOf<Triple<View, ImageView, GalleryWallpaper>>()

        fun loadVisibleThemeImages() {
            if (!listScroll.isAttachedToWindow || listScroll.height <= 0) return
            val visibleTop = listScroll.scrollY
            val visibleBottom = visibleTop + listScroll.height
            pendingThemeImages.forEach { (tile, image, wallpaper) ->
                if (tile.bottom >= visibleTop && tile.top <= visibleBottom && image.tag == null) {
                    val loadKey = wallpaper.imageUrl + "|visible-theme|" + System.identityHashCode(image)
                    if (galleryLoadsInFlight.add(loadKey)) {
                        image.tag = "loading"
                        try {
                            galleryExecutor.execute {
                                val bitmap = runCatching { loadGalleryBitmap(wallpaper.imageUrl, 620, 420) }.getOrNull()
                                runOnUiThread {
                                    if (!isFinishing && !isDestroyed && image.isAttachedToWindow && bitmap != null) {
                                        image.setImageBitmap(bitmap)
                                        image.tag = "loaded"
                                    } else {
                                        image.tag = null
                                    }
                                    galleryLoadsInFlight.remove(loadKey)
                                }
                            }
                        } catch (_: java.util.concurrent.RejectedExecutionException) {
                            image.tag = null
                            galleryLoadsInFlight.remove(loadKey)
                        }
                    }
                }
            }
        }

        fun applyTheme(item: Theme) {
            val matchingWallpaper = galleryWallpapers.firstOrNull { it.title == item.wallpaperTitle }
            if (matchingWallpaper != null) {
                showWallpaperTargetDialog { wallpaperFlags ->
                    applyGalleryWallpaper(matchingWallpaper, wallpaperFlags, themePreset = item)
                }
            } else {
                saveThemePreset(item)
                Toast.makeText(this@MainActivity, "${item.name} theme colours and icon style saved. Matching wallpaper is not available yet.", Toast.LENGTH_LONG).show()
                showThemes()
            }
        }
        fun render() {
            list.removeAllViews()
            pendingThemeImages.clear()
            val filtered = themes.filter { item ->
                val category = themePackCategory(item)
                (selectedCategory == "All" || category == selectedCategory) &&
                    (searchText.isBlank() || item.name.contains(searchText, true) || item.wallpaperTitle.contains(searchText, true) || category.contains(searchText, true))
            }
            if (filtered.isEmpty()) {
                list.addView(label("No theme packs found. Try another category.", 13f, Color.LTGRAY).apply {
                    gravity = Gravity.CENTER; setPadding(dp(12), dp(28), dp(12), dp(28))
                }, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
                return
            }
            filtered.forEach { item ->
                val wallpaper = galleryWallpapers.firstOrNull { it.title == item.wallpaperTitle }
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(7), dp(7), dp(7), dp(9))
                    background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        intArrayOf(Color.rgb(52, 25, 54), Color.rgb(17, 15, 31))).apply {
                        cornerRadius = dp(18).toFloat()
                        setStroke(dp(1), Color.argb(190, Color.red(item.accent), Color.green(item.accent), Color.blue(item.accent)))
                    }
                }
                val preview = ImageView(this).apply {
                    layoutParams = android.widget.FrameLayout.LayoutParams(-1, -1)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    background = galleryPlaceholder(item.wallpaperTitle, item.accent, item.background)
                    contentDescription = "${item.name} professional theme wallpaper preview"
                }
                val artwork = android.widget.FrameLayout(this).apply {
                    layoutParams = LinearLayout.LayoutParams(-1, dp(252))
                    clipToOutline = true
                    background = rounded(item.background, 16)
                }
                artwork.addView(preview)
                val artworkScrim = View(this).apply {
                    background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        intArrayOf(Color.argb(8, 3, 7, 18), Color.argb(18, 3, 7, 18), Color.argb(205, 3, 7, 18)))
                }
                artwork.addView(artworkScrim, android.widget.FrameLayout.LayoutParams(-1, -1))
                val artworkDetails = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.BOTTOM
                    setPadding(dp(14), dp(12), dp(14), dp(13))
                }
                val qualityBadge = TextView(this).apply {
                    text = "✦  SMART THEME"
                    textSize = 9f
                    typeface = Typeface.create("sans-serif", Typeface.BOLD)
                    setTextColor(Color.rgb(255, 226, 155))
                    setPadding(dp(9), dp(5), dp(9), dp(5))
                    background = rounded(Color.argb(190, 7, 16, 34), 18)
                }
                artworkDetails.addView(qualityBadge)
                artworkDetails.addView(gap(7))
                artworkDetails.addView(label(item.name, 21f, Color.WHITE, true))
                artworkDetails.addView(label(themePackCategory(item) + "  •  Wallpaper + icons + colours", 10f, Color.rgb(235, 231, 246)))
                artwork.addView(artworkDetails, android.widget.FrameLayout.LayoutParams(-1, -1))
                card.addView(artwork)
                card.addView(gap(10))
                val info = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                val nameBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                nameBox.addView(label(item.name, 14f, Color.WHITE, true))
                nameBox.addView(label(themePackCategory(item) + " · Wallpaper + icons", 10f, Color.rgb(226, 177, 232)))
                info.addView(nameBox, LinearLayout.LayoutParams(0, -2, 1f))
                info.addView(View(this).apply {
                    background = rounded(item.accent, 30)
                    layoutParams = LinearLayout.LayoutParams(dp(22), dp(22)).apply { marginEnd = dp(8) }
                })
                info.addView(label(if (theme.name == item.name) "✓ Applied" else "Preview  ›", 12f, item.accent, true))
                card.addView(info)
                val actions = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                actions.addView(Button(this).apply {
                    text = "Preview"
                    textSize = 10f
                    setTextColor(Color.WHITE)
                    background = rounded(Color.rgb(65, 35, 73), 16)
                    setOnClickListener { previewThemePreset(item) }
                }, LinearLayout.LayoutParams(0, dp(40), 1f).apply { marginEnd = dp(6) })
                actions.addView(Button(this).apply {
                    text = if (theme.name == item.name) "✓ Applied" else "✓ Apply"
                    textSize = 10f
                    setTextColor(Color.WHITE)
                    background = rounded(item.accent, 16)
                    setOnClickListener { applyTheme(item) }
                }, LinearLayout.LayoutParams(0, dp(40), 1f).apply { marginStart = dp(6) })
                card.addView(actions)
                val iconStrip = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                    setPadding(0, dp(5), 0, dp(2))
                }
                val packPreviewApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                    .filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }
                    .sortedBy { app -> runCatching { packageManager.getApplicationLabel(app).toString().lowercase() }.getOrDefault(app.packageName) }
                    .take(4)
                packPreviewApps.forEach { app ->
                    iconStrip.addView(
                        buildThemedPreviewApp(app, item.iconStyle, 30, false),
                        LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginEnd = dp(5) }
                    )
                }
                card.addView(iconStrip)
                card.addView(label("Wallpaper  •  App icons  •  Colours", 9f, Color.rgb(208, 193, 219)))
                list.addView(card, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(8))
                })

                if (wallpaper != null) {
                    pendingThemeImages.add(Triple(card, preview, wallpaper))
                }
            }
            listScroll.post { loadVisibleThemeImages() }
        }
        fun renderCategoryButtons() {
            categoryRow.removeAllViews()
            categories.forEach { value ->
                categoryRow.addView(Button(this).apply {
                    text = value
                    setTextColor(if (selectedCategory == value) Color.rgb(8, 18, 36) else Color.LTGRAY)
                    background = rounded(if (selectedCategory == value) Color.rgb(232, 190, 91) else theme.panel, 18)
                    setOnClickListener {
                        selectedCategory = value
                        renderCategoryButtons()
                        render()
                    }
                })
            }
        }
        renderCategoryButtons()
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchText = s?.toString()?.trim().orEmpty()
                render()
            }
            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })
        root.addView(listScroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(card("Back to discover", "Return to AS Theme Studio") { showCustomize() })
        render()
        setContentView(root)
        listScroll.viewTreeObserver.addOnGlobalLayoutListener { loadVisibleThemeImages() }
        listScroll.setOnScrollChangeListener { _, _, _, _, _ -> loadVisibleThemeImages() }
        listScroll.post { loadVisibleThemeImages() }
    }

    private fun header(title: String): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val back = Button(this@MainActivity).apply {
            text = "←"
            setTextColor(theme.accent)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { showHome() }
        }
        addView(back)
        addView(label(title, 22f, Color.WHITE, true))
    }

    private data class GalleryWallpaper(val title: String, val category: String, val imageUrl: String)

    private val galleryWallpapers = listOf(
        GalleryWallpaper("Mountain Lake", "Nature", "https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Ocean Horizon", "Nature", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Night Sky", "Space", "https://images.unsplash.com/photo-1462331940025-496dfbfc7564?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Golden Dunes", "Nature", "https://images.unsplash.com/photo-1509316785289-025f5b846b35?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Forest Path", "Nature", "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("City Lights", "City", "https://images.unsplash.com/photo-1519501025264-65ba15a82390?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Minimal Shapes", "Abstract", "https://images.unsplash.com/photo-1550859492-d5da9d8e45f3?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Blue Ocean", "Ocean", "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Mountain Road", "Cars", "https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Wild Tiger", "Animals", "https://images.unsplash.com/photo-1561731216-c3a4d99437d5?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Modern Architecture", "Architecture", "https://images.unsplash.com/photo-1487958449943-2429e8be8625?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Red Sports Car", "Cars", "https://images.unsplash.com/photo-1503736334956-4c8f8e92946d?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Motorcycle Ride", "Bikes", "https://images.unsplash.com/photo-1558981806-ec527fa84c39?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Cute Pastel Clouds", "Cute", "https://images.unsplash.com/photo-1490730141103-6cac27aaab94?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Pink Flowers", "Flowers", "https://images.unsplash.com/photo-1490750967868-88aa4486c946?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Street Fashion", "Fashion", "https://images.unsplash.com/photo-1483985988355-763728e1935b?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Gaming Setup", "Gaming", "https://images.unsplash.com/photo-1593305841991-05c297ba4575?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Football Stadium", "Sports", "https://images.unsplash.com/photo-1522778119026-d647f0596c20?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Anime Inspired Sky", "Anime", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Clean Minimal Design", "Minimal", "https://images.unsplash.com/photo-1557683316-973673baf926?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Mountain", "Alone", "https://images.unsplash.com/photo-1506752275558-8c81f7a4e62f?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Sunset", "Alone", "https://images.unsplash.com/photo-1613713569041-60a40cf006d0?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Forest", "Alone", "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Sea", "Alone", "https://images.unsplash.com/photo-1500375592092-40eb2168fd21?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Night", "Alone", "https://images.unsplash.com/photo-1519681393784-d120267933ba?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Road", "Alone", "https://images.unsplash.com/photo-1470770841072-f978cf4d019e?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Blue", "Alone", "https://images.unsplash.com/photo-1497250681960-ef046c08a56e?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Dunes", "Alone", "https://images.unsplash.com/photo-1509316785289-025f5b846b35?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Rain", "Alone", "https://images.unsplash.com/photo-1519692933481-e162a57d6721?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Solo Path", "Alone", "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Sunset", "Couple", "https://images.unsplash.com/photo-1475503519167-aea5484afc93?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Silhouette", "Couple", "https://images.unsplash.com/photo-1621311616825-1f49870825b8?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Beach", "Couple", "https://images.unsplash.com/photo-1516589178581-6cd7833ae3b2?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Night", "Couple", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Walk", "Couple", "https://images.unsplash.com/photo-1522673607200-164d1b6ce486?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Ocean", "Couple", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Roses", "Couple", "https://images.unsplash.com/photo-1494972308805-463bc619d34e?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Golden", "Couple", "https://images.unsplash.com/photo-1470252649378-9c29740c9fa8?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Moon", "Couple", "https://images.unsplash.com/photo-1500534623283-312aade485b7?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Couple Pink", "Couple", "https://images.unsplash.com/photo-1490750967868-88aa4486c946?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Sakura Moon", "Flowers", "https://images.unsplash.com/photo-1522383225653-ed111181a951?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Sunset Paradise", "Nature", "https://images.unsplash.com/photo-1470252649378-9c29740c9fa8?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Neon City Ride", "Cars", "https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Purple Night Nature", "Nature", "https://images.unsplash.com/photo-1500534623283-312aade485b7?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Kawaii Cat Dream", "Cute", "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Blue Moon Phantom", "Ghost", "https://images.unsplash.com/photo-1511497584788-876760111969?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Golden Royal Luxe", "Fashion", "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Butterfly Glow", "Flowers", "https://images.unsplash.com/photo-1490750967868-88aa4486c946?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Cherry Blossom Night", "Flowers", "https://images.unsplash.com/photo-1490750967868-88aa4486c946?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Anime Scarlet Storm", "Anime", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Kawaii Lavender Kitty", "Cute", "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Moonlit Sakura Garden", "Flowers", "https://images.unsplash.com/photo-1522383225653-ed111181a951?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Ocean Aurora Dream", "Ocean", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Crystal Butterfly Glow", "Flowers", "https://images.unsplash.com/photo-1490750967868-88aa4486c946?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Royal Midnight Gold", "Fashion", "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Crimson Dragon Anime", "Anime", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Dreamy Cloud Pastel", "Cute", "https://images.unsplash.com/photo-1490730141103-6cac27aaab94?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Phantom Blue Eclipse", "Ghost", "https://images.unsplash.com/photo-1511497584788-876760111969?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Ghost Mist", "Ghost", "https://images.unsplash.com/photo-1511497584788-876760111969?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Haunted Forest", "Ghost", "https://images.unsplash.com/photo-1448375240586-882707db888b?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Phantom Moon", "Ghost", "https://images.unsplash.com/photo-1500534623283-312aade485b7?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Dark Spirit", "Ghost", "https://images.unsplash.com/photo-1519608487953-e999c86e7455?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Midnight Fog", "Dark", "https://images.unsplash.com/photo-1511497584788-876760111969?w=3840&auto=format&fit=crop&q=95"),
        GalleryWallpaper("Shadow Realm", "Fantasy", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=3840&auto=format&fit=crop&q=95")
    ).distinctBy { it.imageUrl.substringBefore("?") }

    private fun galleryPlaceholder(title: String, accent: Int, base: Int): GradientDrawable {
        val drawable = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                base,
                Color.rgb(
                    (Color.red(accent) * 0.42f + Color.red(base) * 0.58f).toInt().coerceIn(0, 255),
                    (Color.green(accent) * 0.42f + Color.green(base) * 0.58f).toInt().coerceIn(0, 255),
                    (Color.blue(accent) * 0.42f + Color.blue(base) * 0.58f).toInt().coerceIn(0, 255)
                ),
                Color.rgb(5, 12, 27)
            )
        ).apply {
            cornerRadius = dp(12).toFloat()
            setStroke(dp(1), Color.argb(150, Color.red(accent), Color.green(accent), Color.blue(accent)))
        }
        return drawable
    }

    private fun loadGalleryBitmap(imageUrl: String, maxWidth: Int = 900, maxHeight: Int = 1400): android.graphics.Bitmap? {
        val cacheKey = "$imageUrl|$maxWidth|$maxHeight"
        galleryBitmapCache.get(cacheKey)?.let { return it }
        val url = java.net.URL(imageUrl)
        if (url.protocol != "https" || url.host != "images.unsplash.com") {
            error("Wallpaper source is not trusted")
        }
        val connection = (url.openConnection() as java.net.HttpURLConnection).apply {
            connectTimeout = 20000
            readTimeout = 30000
            // Unsplash may redirect image requests to its CDN. Follow safe HTTPS redirects
            // and send normal image headers so Android gallery requests are not rejected.
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "ASThemeStudio/${BuildConfig.VERSION_NAME} (Android)")
            setRequestProperty("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
        }
        val imageBytes = try {
            connection.connect()
            if (connection.responseCode !in 200..299) error("Wallpaper server returned HTTP " + connection.responseCode)
            val finalUrl = connection.url
            if (finalUrl.protocol != "https" ||
                !(finalUrl.host == "images.unsplash.com" || finalUrl.host.endsWith(".unsplash.com"))
            ) {
                error("Wallpaper redirect destination is not trusted")
            }
            val mimeType = connection.contentType?.substringBefore(";")?.trim()?.lowercase()
            if (mimeType.isNullOrBlank() || !mimeType.startsWith("image/")) {
                error("Wallpaper server did not confirm an image response")
            }
            if (connection.contentLengthLong > 20L * 1024 * 1024) {
                error("Wallpaper image is too large (maximum 20 MB)")
            }
            connection.inputStream.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > 20 * 1024 * 1024) error("Wallpaper image is too large (maximum 20 MB)")
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
        } finally {
            connection.disconnect()
        }
        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0 ||
            bounds.outWidth > 12000 || bounds.outHeight > 12000 ||
            bounds.outMimeType?.startsWith("image/") != true
        ) error("Invalid or unsupported wallpaper image")
        var sampleSize = 1
        while (bounds.outWidth / (sampleSize * 2) >= maxWidth ||
            bounds.outHeight / (sampleSize * 2) >= maxHeight
        ) sampleSize *= 2
        val options = android.graphics.BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, options)
        bitmap?.let { galleryBitmapCache.put(cacheKey, it) }
        return bitmap
    }

    private fun recommendedIconStyle(item: GalleryWallpaper): String = when (item.category) {
        "Flowers", "Cute", "Couple" -> "soft"
        "Cars", "Car", "Bikes", "Bike", "Architecture", "Nature", "Fashion" -> "gold"
        "Ghost", "Dark", "Fantasy", "Space", "Gaming", "Anime", "Animals", "Sports" -> "neon"
        "Ocean", "Alone", "City", "Minimal", "Abstract" -> "glass"
        else -> "classic"
    }

    private fun showWallpaperGallery(initialCategory: String? = null) {
        val root = pageRoot()
        root.addView(header("Wallpapers"))
        root.addView(gap(6))
        root.addView(label("Premium wallpapers shown as part of coordinated theme previews.", 13f, Color.LTGRAY))
        root.addView(gap(12))

        val search = EditText(this).apply {
            hint = "Search wallpapers"
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(theme.panel, 16)
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(48)))
        root.addView(gap(10))
        // Build category filters from the actual catalogue so empty categories are never advertised.
        val categories = listOf("All", "Favorites", "Boys", "Girls") +
            galleryWallpapers.map { it.category }.distinct().sorted()
        var selectedCategory = initialCategory?.takeIf { it in categories } ?: "All"
        var searchText = ""
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val chipScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(chips) }
        root.addView(chipScroll); root.addView(gap(10))
        val grid = GridLayout(this).apply { columnCount = 2; useDefaultMargins = false }
        val scroll = ScrollView(this).apply { isFillViewport = false }
        val pendingWallpaperImages = mutableListOf<Triple<View, ImageView, GalleryWallpaper>>()

        fun loadVisibleWallpaperImages() {
            if (!scroll.isAttachedToWindow || scroll.height <= 0) return
            val visibleTop = scroll.scrollY
            val visibleBottom = visibleTop + scroll.height
            pendingWallpaperImages.forEach { (tile, image, item) ->
                if (tile.bottom >= visibleTop && tile.top <= visibleBottom && image.tag == null) {
                    val loadKey = item.imageUrl + "|visible-wallpaper|" + System.identityHashCode(image)
                    if (galleryLoadsInFlight.add(loadKey)) {
                        image.tag = "loading"
                        try {
                            galleryExecutor.execute {
                                val bitmap = runCatching { loadGalleryBitmap(item.imageUrl, 500, 700) }.getOrNull()
                                runOnUiThread {
                                    if (!isFinishing && !isDestroyed && image.isAttachedToWindow && bitmap != null) {
                                        image.setImageBitmap(bitmap)
                                        image.tag = "loaded"
                                    } else {
                                        image.tag = null
                                    }
                                    galleryLoadsInFlight.remove(loadKey)
                                }
                            }
                        } catch (_: java.util.concurrent.RejectedExecutionException) {
                            image.tag = null
                            galleryLoadsInFlight.remove(loadKey)
                        }
                    }
                }
            }
        }

        fun renderGrid() {
            grid.removeAllViews()
            pendingWallpaperImages.clear()
            val favorites = prefs.getStringSet("wallpaper_favorites", emptySet())?.toSet() ?: emptySet()
            val filtered = galleryWallpapers.filter { item ->
                // A search always spans the complete mixed gallery, regardless of the last chip.
                (searchText.isNotBlank() ||
                    selectedCategory == "All" ||
                    (selectedCategory == "Favorites" && favorites.contains(item.title)) ||
                    (selectedCategory == "Boys" && item.category in setOf("Cars", "Bikes", "Gaming", "Sports", "Architecture")) ||
                    (selectedCategory == "Girls" && item.category in setOf("Flowers", "Cute", "Fashion")) ||
                    item.category == selectedCategory) &&
                    (searchText.isBlank() || item.title.contains(searchText, true) || item.category.contains(searchText, true))
            }
            if (filtered.isEmpty()) {
                grid.addView(label(if (selectedCategory == "Favorites") "No saved wallpapers yet" else "No wallpapers found", 13f, Color.LTGRAY).apply {
                    gravity = Gravity.CENTER; setPadding(dp(16), dp(28), dp(16), dp(28))
                }, GridLayout.LayoutParams().apply { width = ViewGroup.LayoutParams.MATCH_PARENT; height = -2; columnSpec = GridLayout.spec(0, 2) })
                return
            }
            filtered.forEach { item ->
                val tile = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(7), dp(7), dp(7), dp(9))
                    background = rounded(theme.panel, 17)
                    isClickable = true; isFocusable = true
                    setOnClickListener { previewGalleryWallpaper(item) }
                }
                val image = ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(-1, dp(188))
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    background = galleryPlaceholder(item.title, theme.accent, Color.rgb(16, 31, 53))
                    contentDescription = item.title
                }
                tile.addView(image); tile.addView(gap(7))
                tile.addView(label(item.title, 13f, Color.WHITE, true))
                tile.addView(label(item.category + "  ·  Matching icon pack", 10f, Color.rgb(190, 166, 240)))
                val matchedStyle = recommendedIconStyle(item)
                val miniIcons = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(2), dp(5), dp(2), dp(5))
                }
                val miniIconColor = when (matchedStyle) {
                    "soft" -> Color.rgb(255, 169, 207)
                    "neon" -> Color.rgb(75, 210, 250)
                    "gold" -> Color.rgb(238, 197, 110)
                    "glass" -> Color.rgb(225, 235, 250)
                    else -> Color.WHITE
                }
                listOf("☎", "✉", "◎", "⚙").forEach { symbol ->
                    miniIcons.addView(TextView(this).apply {
                        text = symbol
                        textSize = 14f
                        gravity = Gravity.CENTER
                        setTextColor(miniIconColor)
                        background = GradientDrawable().apply {
                            setColor(when (matchedStyle) {
                                "soft" -> Color.rgb(104, 43, 75)
                                "neon" -> Color.rgb(10, 47, 76)
                                "gold" -> Color.rgb(59, 45, 24)
                                "glass" -> Color.rgb(65, 83, 110)
                                else -> Color.rgb(47, 58, 76)
                            })
                            cornerRadius = dp(9).toFloat()
                            setStroke(dp(1), miniIconColor)
                        }
                    }, LinearLayout.LayoutParams(dp(32), dp(32)).apply { marginEnd = dp(6) })
                }
                miniIcons.addView(label(matchedStyle.replaceFirstChar { it.uppercase() } + " icons", 9f, miniIconColor))
                tile.addView(miniIcons)
                tile.addView(Button(this).apply {
                    text = if (favorites.contains(item.title)) "♥ Saved" else "♡ Save"
                    textSize = 11f
                    setTextColor(Color.rgb(8, 18, 36))
                    background = rounded(Color.rgb(232, 190, 91), 14)
                    setOnClickListener {
                        val updated = prefs.getStringSet("wallpaper_favorites", emptySet())?.toMutableSet() ?: mutableSetOf()
                        if (!updated.add(item.title)) updated.remove(item.title)
                        prefs.edit().putStringSet("wallpaper_favorites", updated).apply()
                        renderGrid()
                        scroll.post { loadVisibleWallpaperImages() }
                    }
                }, LinearLayout.LayoutParams(-1, dp(38)))
                grid.addView(tile, GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f)
                    setMargins(dp(4), dp(4), dp(4), dp(8))
                })
                pendingWallpaperImages.add(Triple(tile, image, item))
            }
        }
        fun renderChips() {
            chips.removeAllViews()
            categories.forEach { category ->
                chips.addView(Button(this).apply {
                    text = category
                    textSize = 11f
                    setTextColor(if (selectedCategory == category) Color.rgb(8, 18, 36) else Color.WHITE)
                    background = rounded(if (selectedCategory == category) Color.rgb(232, 190, 91) else theme.panel, 18)
                    setOnClickListener {
                        selectedCategory = category
                        renderChips()
                        renderGrid()
                        scroll.post { loadVisibleWallpaperImages() }
                    }
                })
            }
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchText = s?.toString()?.trim().orEmpty()
                if (searchText.isNotBlank() && selectedCategory != "All") {
                    selectedCategory = "All"
                    renderChips()
                }
                renderGrid()
                scroll.post { loadVisibleWallpaperImages() }
            }
            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })
        renderChips()
        renderGrid()
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        scroll.viewTreeObserver.addOnGlobalLayoutListener { loadVisibleWallpaperImages() }
        scroll.setOnScrollChangeListener { _, _, _, _, _ -> loadVisibleWallpaperImages() }
        scroll.post { loadVisibleWallpaperImages() }
        root.addView(card("Back to discover", "Return to AS Theme Studio") { showCustomize() })
        setContentView(root)
    }

    private fun showWallpaperTargetDialog(
        onCancelled: (() -> Unit)? = null,
        onSelected: (Int) -> Unit
    ) {
        val choices = arrayOf("Home screen", "Lock screen", "Both screens")
        val dialog = AlertDialog.Builder(this)
            .setTitle("Where do you want the wallpaper?")
            .setItems(choices) { _, which ->
                val flags = when (which) {
                    0 -> WallpaperManager.FLAG_SYSTEM
                    1 -> WallpaperManager.FLAG_LOCK
                    else -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                onSelected(flags)
            }
            .setNegativeButton("Cancel", null)
            .create()
        // Handle both the Cancel button and Back/outside dismissal so a temporary
        // document permission is not left behind when the user abandons selection.
        dialog.setOnCancelListener { onCancelled?.invoke() }
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
                dialog.dismiss()
                onCancelled?.invoke()
            }
        }
        dialog.show()
    }

    private fun buildThemedPreviewApp(
        app: ApplicationInfo,
        style: String,
        iconSize: Int,
        showLabel: Boolean,
        frameColorOverride: Int? = null,
        accentColorOverride: Int? = null
    ): View {
        val frameColor = frameColorOverride ?: when (style) {
            "soft" -> Color.rgb(104, 43, 75)
            "neon" -> Color.rgb(10, 47, 76)
            "gold" -> Color.rgb(59, 45, 24)
            "glass" -> Color.rgb(65, 83, 110)
            else -> Color.rgb(47, 58, 76)
        }
        val accentColor = accentColorOverride ?: when (style) {
            "soft" -> Color.rgb(255, 169, 207)
            "neon" -> Color.rgb(75, 210, 250)
            "gold" -> Color.rgb(238, 197, 110)
            "glass" -> Color.WHITE
            else -> Color.rgb(225, 235, 250)
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(2), dp(3), dp(2), dp(3))
        }
        val icon = ImageView(this).apply {
            setImageDrawable(
                runCatching { iconForPackage(app.packageName) }.getOrNull()
                    ?: runCatching { packageManager.getApplicationIcon(app) }.getOrNull()
            )
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = GradientDrawable().apply {
                setColor(frameColor)
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), accentColor)
            }
            setPadding(dp(5), dp(5), dp(5), dp(5))
            contentDescription = runCatching {
                packageManager.getApplicationLabel(app).toString()
            }.getOrDefault("App")
        }
        container.addView(icon, LinearLayout.LayoutParams(dp(iconSize), dp(iconSize)))
        if (showLabel) {
            container.addView(gap(3))
            container.addView(label(
                runCatching { packageManager.getApplicationLabel(app).toString() }.getOrDefault("App"),
                8f, Color.WHITE, true
            ).apply { gravity = Gravity.CENTER; maxLines = 1 })
        }
        return container
    }

    private data class WallpaperIconTheme(val style: String, val frameColor: Int, val accentColor: Int)
    private fun matchingIconTheme(item: GalleryWallpaper): WallpaperIconTheme {
        val style = recommendedIconStyle(item)
        val baseHue = when (item.category) {
            "Flowers" -> 330f
            "Cute" -> 285f
            "Couple" -> 345f
            "Cars", "Car" -> 28f
            "Bikes", "Bike" -> 205f
            "Ghost", "Dark", "Fantasy" -> 215f
            "Anime" -> 350f
            "Gaming", "Ocean" -> 190f
            "Nature", "Animals" -> 145f
            "Space" -> 255f
            "Sports" -> 12f
            "City", "Architecture" -> 225f
            else -> 45f
        }
        val variation = ((item.title.hashCode().ushr(1) % 41) - 20).toFloat()
        val hue = (baseHue + variation + 360f) % 360f
        val accent = Color.HSVToColor(floatArrayOf(hue, 0.42f, 1f))
        val frame = Color.HSVToColor(210, floatArrayOf(hue, 0.62f, 0.22f))
        return WallpaperIconTheme(style, frame, accent)
    }

    private fun previewGalleryWallpaper(item: GalleryWallpaper) {
        // One wallpaper selection automatically chooses its matching icon palette.
        val selectedStyle = recommendedIconStyle(item)
        val styleColor = when (selectedStyle) {
            "soft" -> Color.rgb(104, 43, 75)
            "neon" -> Color.rgb(10, 47, 76)
            "gold" -> Color.rgb(59, 45, 24)
            "glass" -> Color.argb(190, 95, 125, 165)
            else -> Color.rgb(47, 58, 76)
        }
        val styleAccent = when (selectedStyle) {
            "soft" -> Color.rgb(255, 169, 207)
            "neon" -> Color.rgb(75, 210, 250)
            "gold" -> Color.rgb(238, 197, 110)
            "glass" -> Color.WHITE
            else -> Color.rgb(225, 235, 250)
        }

        val previewRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(12))
        }
        previewRoot.addView(label("THIS IS HOW YOUR HOME SCREEN WILL LOOK", 11f, theme.accent, true))
        previewRo        val iconTheme = matchingIconTheme(item)
        val selectedStyle = iconTheme.style
        val styleColor = iconTheme.frameColor
        val styleAccent = iconTheme.accentColor


