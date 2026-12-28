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
        "wallpaper_icon_frame_color",
        "wallpaper_icon_accent_color",
        "wallpaper_icon_pack_id",
        "wallpaper_icon_pack_title",
        "wallpaper_icon_pack_category",
        "wallpaper_favorites",
        "selected_icon_pack",
        "current_home_page",
        "home_page_count",
        "drawer_columns",
        "drawer_sort_descending",
        "show_drawer_app_labels",
        "show_home_app_labels",
        "home_columns",
        "home_icon_size",
        "home_label_size",
        "drawer_icon_size",
        "drawer_label_size",
        "charging_pulse",
        "clock_style",
        "clock_decoration",
        "clock_color",
        "text_font_style",
        "status_panel_style",
        "status_character_style",
        "signal_bar_style",
        "wallpaper_opacity",
        "folder_names",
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

    private fun isBackupablePreferenceKey(key: String): Boolean =
        key in backupablePreferenceKeys || key.startsWith("folder_apps_")

    private fun restoreAndSyncBackupPreferences() {
        // Keep only small, reusable theme choices in Android Auto Backup.
        // Wallpaper files remain managed by Android's WallpaperManager; document URIs
        // and widget host IDs are deliberately excluded because they are device-local.
        val restoreEditor = prefs.edit()
        val restorableBackupKeys = backupPrefs.all.keys.filter { isBackupablePreferenceKey(it) }
        (backupablePreferenceKeys + restorableBackupKeys).forEach { key ->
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

        // Older versions mirrored this device-local file URI. Remove it so it
        // cannot be copied to another installation as a broken wallpaper reference.
        backupPrefs.edit().remove("wallpaper_uri").apply()

        fun mirrorPreference(key: String) {
            if (!isBackupablePreferenceKey(key)) return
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

        prefs.all.keys.filter { isBackupablePreferenceKey(it) }.forEach(::mirrorPreference)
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
                "＋  Add apps to this Home page\nOpen All apps, then long-press an app to pin it here.",
                13f, Color.WHITE, true
            ).apply {
                gravity = Gravity.CENTER
                setPadding(dp(24), dp(24), dp(24), dp(24))
                background = rounded(Color.argb(150, 12, 22, 40), 18)
                isClickable = true
                isFocusable = true
                contentDescription = "Add apps to this Home page. Open All apps."
                setOnClickListener {
                    showingLauncherHome = false
                    showApps()
                }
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
            val homeIconSize = prefs.getInt("home_icon_size", 48).coerceIn(40, 72)
            val icon = buildLauncherIconView(app, iconDrawable, homeIconSize, 7)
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
        bottom.addView(label("▦   OPEN ALL APPS", 11f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            contentDescription = "Open all installed apps"
            isClickable = true
            isFocusable = true
            setPadding(dp(18), dp(5), dp(18), dp(5))
            setOnClickListener {
                showingLauncherHome = false
                showApps()
            }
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
            contentDescription = if (connected) {
                "Network connection indicator; bars are decorative"
            } else {
                "No network connection; bars are decorative"
            }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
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

    // 300 locally generated, unique wallpaper compositions across 15 collections.
    private fun generatedWallpaperCatalog(): List<GalleryWallpaper> {
        val groups = listOf("Boys","Girls","Couple","Cars","Bikes","Flowers","Nature","Ocean","Anime","Gaming","Ghost","Joker","Weapon","Army","Mini Icons")
        val names = listOf("Aurora","Midnight","Neon","Velvet","Crystal","Royal","Shadow","Dream","Eclipse","Golden","Electric","Mystic","Silent","Nova","Cosmic","Storm","Blush","Phantom","Prism","Eternal")
        return groups.flatMap { category ->
            names.mapIndexed { index, name ->
                val title = category + " " + name + " " + (index + 1).toString().padStart(2, '0')
                GalleryWallpaper(title, category, "generated://as-theme/" + category.lowercase().replace(" ", "-") + "/" + index)
            }
        }
    }

    private fun createGeneratedWallpaperBitmap(imageUrl: String, width: Int = 900, height: Int = 1600): android.graphics.Bitmap {
        val parts = imageUrl.removePrefix("generated://as-theme/").split("/")
        val category = parts.getOrNull(0).orEmpty().replace("-", " ")
        val index = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val seed = category.hashCode() * 31L + index * 997L
        // Stable per-design variation keeps the catalogue reproducible while
        // changing each wallpaper's composition, not only its displayed number.
        val variation = java.util.Random(seed)
        val gradientAngle = variation.nextInt(4)
        val motifScale = 0.88f + variation.nextFloat() * 0.24f
        val motifShiftX = (variation.nextFloat() - 0.5f) * width * 0.12f
        val motifShiftY = (variation.nextFloat() - 0.5f) * height * 0.08f
        val palettes = listOf(
            intArrayOf(Color.rgb(5,16,42),Color.rgb(18,75,115),Color.rgb(235,184,91)),
            intArrayOf(Color.rgb(38,10,48),Color.rgb(135,38,100),Color.rgb(255,174,198)),
            intArrayOf(Color.rgb(4,38,48),Color.rgb(10,105,115),Color.rgb(106,225,215)),
            intArrayOf(Color.rgb(30,12,22),Color.rgb(130,28,48),Color.rgb(255,190,90)),
            intArrayOf(Color.rgb(18,22,50),Color.rgb(74,53,130),Color.rgb(130,210,255)),
            intArrayOf(Color.rgb(12,34,25),Color.rgb(43,105,65),Color.rgb(205,220,130))
        )
        val p = palettes[kotlin.math.abs(seed % palettes.size).toInt()]
        val bitmap = android.graphics.Bitmap.createBitmap(width,height,android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        val gradient = when (gradientAngle) {
            1 -> android.graphics.LinearGradient(width.toFloat(), 0f, 0f, height.toFloat(), p[0], p[1], android.graphics.Shader.TileMode.CLAMP)
            2 -> android.graphics.LinearGradient(0f, height.toFloat(), width.toFloat(), 0f, p[0], p[1], android.graphics.Shader.TileMode.CLAMP)
            3 -> android.graphics.LinearGradient(width.toFloat(), height.toFloat(), 0f, 0f, p[0], p[1], android.graphics.Shader.TileMode.CLAMP)
            else -> android.graphics.LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), p[0], p[1], android.graphics.Shader.TileMode.CLAMP)
        }
        paint.shader = gradient
        canvas.drawRect(0f,0f,width.toFloat(),height.toFloat(),paint)
        paint.shader = null
        paint.color = Color.argb(48,255,255,255)
        for (n in 0..11) {
            val x = ((n*173 + index*47) % width).toFloat()
            val y = ((n*257 + index*83) % height).toFloat()
            canvas.drawCircle(x,y,width*(0.055f+(n%4)*0.018f),paint)
        }
        paint.style = android.graphics.Paint.Style.STROKE
        paint.strokeWidth = width*0.008f
        paint.color = Color.argb(115, Color.red(p[2]), Color.green(p[2]), Color.blue(p[2]))
        for (n in 1..7) canvas.drawCircle(width/2f,height*0.43f,width*(0.07f+n*0.055f),paint)

        // Category-specific vector artwork gives each collection a recognisable
        // visual subject instead of relying on a colour change and a text badge.
        val cx = width / 2f + motifShiftX
        val cy = height * 0.43f + motifShiftY
        canvas.save()
        canvas.scale(motifScale, motifScale, cx, cy)
        paint.style = android.graphics.Paint.Style.FILL
        paint.color = Color.argb(175, Color.red(p[2]), Color.green(p[2]), Color.blue(p[2]))
        when (category) {
            "flowers", "girls" -> {
                for (petal in 0 until 8) {
                    canvas.save()
                    canvas.rotate(petal * 45f, cx, cy)
                    canvas.drawOval(cx - width*0.045f, cy - height*0.19f, cx + width*0.045f, cy - height*0.055f, paint)
                    canvas.restore()
                }
                canvas.drawCircle(cx, cy, width*0.055f, paint)
                paint.style = android.graphics.Paint.Style.STROKE
                paint.strokeWidth = width*0.012f
                canvas.drawLine(cx, cy + height*0.06f, cx, cy + height*0.24f, paint)
                canvas.drawOval(cx - width*0.15f, cy + height*0.12f, cx - width*0.01f, cy + height*0.2f, paint)
                canvas.drawOval(cx + width*0.01f, cy + height*0.16f, cx + width*0.15f, cy + height*0.24f, paint)
            }
            "cars", "bikes" -> {
                val y = cy + height*0.04f
                val path = android.graphics.Path().apply {
                    moveTo(cx-width*0.31f,y); lineTo(cx-width*0.23f,y-height*0.12f)
                    lineTo(cx+width*0.16f,y-height*0.12f); lineTo(cx+width*0.29f,y)
                    lineTo(cx+width*0.34f,y+height*0.04f); lineTo(cx+width*0.34f,y+height*0.11f)
                    lineTo(cx-width*0.34f,y+height*0.11f); close()
                }
                canvas.drawPath(path,paint)
                canvas.drawCircle(cx-width*0.21f,y+height*0.11f,width*0.055f,paint)
                canvas.drawCircle(cx+width*0.21f,y+height*0.11f,width*0.055f,paint)
                if (category == "bikes") {
                    paint.style = android.graphics.Paint.Style.STROKE
                    paint.strokeWidth = width*0.018f
                    canvas.drawCircle(cx-width*0.24f,y+height*0.08f,width*0.13f,paint)
                    canvas.drawCircle(cx+width*0.24f,y+height*0.08f,width*0.13f,paint)
                    canvas.drawLine(cx-width*0.24f,y+height*0.08f,cx,y-height*0.04f,paint)
                    canvas.drawLine(cx,y-height*0.04f,cx+width*0.24f,y+height*0.08f,paint)
                }
            }
            "ocean", "nature" -> {
                paint.style = android.graphics.Paint.Style.STROKE
                paint.strokeWidth = width*0.025f
                for (row in 0..3) {
                    val y = cy - height*0.13f + row*height*0.085f
                    val wave = android.graphics.Path().apply {
                        moveTo(cx-width*0.34f,y)
                        cubicTo(cx-width*0.17f,y-height*0.09f,cx+width*0.17f,y+height*0.09f,cx+width*0.34f,y)
                    }
                    canvas.drawPath(wave,paint)
                }
                if (category == "nature") {
                    paint.style = android.graphics.Paint.Style.FILL
                    val tree = android.graphics.Path().apply {
                        moveTo(cx,cy-height*0.3f); lineTo(cx-width*0.2f,cy+height*0.12f)
                        lineTo(cx-width*0.07f,cy+height*0.12f); lineTo(cx-width*0.07f,cy+height*0.25f)
                        lineTo(cx+width*0.07f,cy+height*0.25f); lineTo(cx+width*0.07f,cy+height*0.12f)
                        lineTo(cx+width*0.2f,cy+height*0.12f); close()
                    }
                    canvas.drawPath(tree,paint)
                }
            }
            "ghost" -> {
                val ghost = android.graphics.Path().apply {
                    moveTo(cx-width*0.2f,cy+height*0.2f); lineTo(cx-width*0.2f,cy-height*0.08f)
                    cubicTo(cx-width*0.2f,cy-height*0.35f,cx+width*0.2f,cy-height*0.35f,cx+width*0.2f,cy-height*0.08f)
                    lineTo(cx+width*0.2f,cy+height*0.2f); lineTo(cx+width*0.1f,cy+height*0.14f)
                    lineTo(cx,cy+height*0.2f); lineTo(cx-width*0.1f,cy+height*0.14f); close()
                }
                canvas.drawPath(ghost,paint)
                paint.color = p[0]
                canvas.drawCircle(cx-width*0.07f,cy-height*0.04f,width*0.018f,paint)
                canvas.drawCircle(cx+width*0.07f,cy-height*0.04f,width*0.018f,paint)
            }
            "couple" -> {
                val heart = android.graphics.Path().apply {
                    moveTo(cx,cy+height*0.19f)
                    cubicTo(cx-width*0.4f,cy-height*0.02f,cx-width*0.23f,cy-height*0.25f,cx,cy-height*0.08f)
                    cubicTo(cx+width*0.23f,cy-height*0.25f,cx+width*0.4f,cy-height*0.02f,cx,cy+height*0.19f)
                }
                canvas.drawPath(heart,paint)
            }
            "weapon" -> {
                paint.style = android.graphics.Paint.Style.STROKE
                paint.strokeWidth = width*0.045f
                canvas.drawLine(cx-width*0.2f,cy+height*0.2f,cx+width*0.2f,cy-height*0.2f,paint)
                canvas.drawLine(cx-width*0.12f,cy+height*0.08f,cx+width*0.12f,cy+height*0.2f,paint)
                canvas.drawLine(cx-width*0.2f,cy+height*0.2f,cx-width*0.08f,cy+height*0.29f,paint)
            }
            "army" -> {
                val shield = android.graphics.Path().apply {
                    moveTo(cx,cy-height*0.27f); lineTo(cx+width*0.25f,cy-height*0.16f)
                    lineTo(cx+width*0.21f,cy+height*0.1f); lineTo(cx,cy+height*0.27f)
                    lineTo(cx-width*0.21f,cy+height*0.1f); lineTo(cx-width*0.25f,cy-height*0.16f); close()
                }
                canvas.drawPath(shield,paint)
            }
            "joker" -> {
                val diamond = android.graphics.Path().apply {
                    moveTo(cx,cy-height*0.27f); lineTo(cx+width*0.2f,cy)
                    lineTo(cx,cy+height*0.27f); lineTo(cx-width*0.2f,cy); close()
                }
                canvas.drawPath(diamond,paint)
                paint.color = p[0]
                canvas.drawCircle(cx,cy,width*0.045f,paint)
            }
            "gaming" -> {
                // A recognisable controller silhouette for the gaming collection.
                val controller = android.graphics.Path().apply {
                    moveTo(cx-width*0.25f,cy-height*0.12f)
                    cubicTo(cx-width*0.34f,cy-height*0.12f,cx-width*0.34f,cy+height*0.13f,cx-width*0.22f,cy+height*0.16f)
                    lineTo(cx-width*0.08f,cy+height*0.06f)
                    lineTo(cx+width*0.08f,cy+height*0.06f)
                    lineTo(cx+width*0.22f,cy+height*0.16f)
                    cubicTo(cx+width*0.34f,cy+height*0.13f,cx+width*0.34f,cy-height*0.12f,cx+width*0.25f,cy-height*0.12f)
                    close()
                }
                canvas.drawPath(controller,paint)
                paint.color = p[0]
                canvas.drawCircle(cx-width*0.14f,cy+height*0.01f,width*0.018f,paint)
                canvas.drawCircle(cx+width*0.14f,cy+height*0.01f,width*0.018f,paint)
            }
            "anime" -> {
                // Layered four-point star for the anime-inspired collection.
                val star = android.graphics.Path().apply {
                    moveTo(cx,cy-height*0.31f)
                    cubicTo(cx+width*0.05f,cy-height*0.08f,cx+width*0.12f,cy-height*0.02f,cx+width*0.31f,cy)
                    cubicTo(cx+width*0.12f,cy+height*0.04f,cx+width*0.05f,cy+height*0.12f,cx,cy+height*0.29f)
                    cubicTo(cx-width*0.05f,cy+height*0.12f,cx-width*0.12f,cy+height*0.04f,cx-width*0.31f,cy)
                    cubicTo(cx-width*0.12f,cy-height*0.02f,cx-width*0.05f,cy-height*0.08f,cx,cy-height*0.31f)
                    close()
                }
                canvas.drawPath(star,paint)
            }
            "mini icons" -> {
                val miniRadius = width*0.075f
                canvas.drawCircle(cx-width*0.16f,cy-height*0.12f,miniRadius,paint)
                canvas.drawRoundRect(cx+width*0.06f,cy-height*0.2f,cx+width*0.25f,cy-height*0.04f,width*0.025f,width*0.025f,paint)
                canvas.drawRect(cx-width*0.25f,cy+height*0.05f,cx-width*0.07f,cy+height*0.23f,paint)
                val miniHeart = android.graphics.Path().apply {
                    moveTo(cx+width*0.16f,cy+height*0.25f)
                    cubicTo(cx-width*0.02f,cy+height*0.08f,cx+width*0.07f,cy+height*0.02f,cx+width*0.16f,cy+height*0.12f)
                    cubicTo(cx+width*0.25f,cy+height*0.02f,cx+width*0.34f,cy+height*0.08f,cx+width*0.16f,cy+height*0.25f)
                }
                canvas.drawPath(miniHeart,paint)
            }
            "boys" -> {
                paint.style = android.graphics.Paint.Style.STROKE
                paint.strokeWidth = width*0.025f
                val shield = android.graphics.Path().apply {
                    moveTo(cx,cy-height*0.29f); lineTo(cx+width*0.24f,cy-height*0.14f)
                    lineTo(cx+width*0.19f,cy+height*0.13f); lineTo(cx,cy+height*0.29f)
                    lineTo(cx-width*0.19f,cy+height*0.13f); lineTo(cx-width*0.24f,cy-height*0.14f); close()
                }
                canvas.drawPath(shield,paint)
            }
        }
        canvas.restore()
        paint.style = android.graphics.Paint.Style.FILL
        paint.textAlign = android.graphics.Paint.Align.CENTER
        paint.typeface = android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.BOLD)
        paint.color = Color.argb(235, Color.red(p[2]), Color.green(p[2]), Color.blue(p[2]))
        paint.textSize = width*0.32f
        val emblem = when(category) {
            "flowers" -> "✿"; "couple" -> "♡"; "cars" -> "◆"; "bikes" -> "⚡"
            "ghost" -> "☾"; "joker" -> "♠"; "weapon" -> "✦"; "army" -> "★"
            "ocean" -> "≈"; "nature" -> "❋"; "anime" -> "✧"; "gaming" -> "▣"
            "girls" -> "❀"; "boys" -> "⬡"; "mini icons" -> "✧"; else -> "✦"
        }
        canvas.drawText(emblem,cx,cy+height*0.08f,paint)
        paint.textSize = width*0.038f
        paint.color = Color.argb(220,255,255,255)
        canvas.drawText(category.uppercase(),width/2f,height*0.72f,paint)
        paint.textSize = width*0.024f
        canvas.drawText("AS THEME STUDIO  /  " + (index+1),width/2f,height*0.77f,paint)
        return bitmap
    }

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
    ) + generatedWallpaperCatalog().distinctBy { it.imageUrl.substringBefore("?") }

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
        if (imageUrl.startsWith("generated://as-theme/")) return createGeneratedWallpaperBitmap(imageUrl,maxWidth,maxHeight).also { galleryBitmapCache.put(cacheKey,it) }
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
        "Flowers", "Cute", "Couple", "Girls", "Mini Icons" -> "soft"
        "Cars", "Car", "Bikes", "Bike", "Architecture", "Nature", "Fashion", "Army", "Weapon", "Boys" -> "gold"
        "Ghost", "Dark", "Fantasy", "Space", "Gaming", "Anime", "Animals", "Sports", "Joker" -> "neon"
        "Ocean", "Alone", "City", "Minimal", "Abstract" -> "glass"
        else -> "classic"
    }

    private fun showWallpaperGallery(initialCategory: String? = null) {
        val root = pageRoot()
        root.addView(header("Wallpapers"))
        root.addView(gap(6))
        root.addView(label("300 generated designs across 15 collections, with a matching icon motif for every wallpaper.", 13f, Color.LTGRAY))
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
        val categories = (listOf("All", "Favorites", "Boys", "Girls") +
            galleryWallpapers.map { it.category }.distinct().sorted()).distinct()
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
                    (selectedCategory == "Boys" && item.category in setOf("Cars", "Bikes", "Gaming", "Sports", "Architecture", "Ghost", "Joker", "Weapon", "Army", "Anime")) ||
                    (selectedCategory == "Girls" && item.category in setOf("Flowers", "Cute", "Fashion", "Mini Icons")) ||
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
                // Keep the four coordinated icon samples inside the card width.
                // The previous trailing style label wrapped into broken vertical text
                // on narrow phones (as seen in the user's screenshot).
                wallpaperPackPreviewMotifs(item.category, item.title).take(4).forEach { symbol ->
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
                    }, LinearLayout.LayoutParams(0, dp(36), 1f).apply {
                        marginStart = dp(2)
                        marginEnd = dp(2)
                    })
                }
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

    private fun wallpaperMatchedAppColors(packageName: String, frameBase: Int, accentBase: Int): Pair<Int, Int> {
        val frameHsv = FloatArray(3)
        val accentHsv = FloatArray(3)
        Color.colorToHSV(frameBase, frameHsv)
        Color.colorToHSV(accentBase, accentHsv)
        val shift = ((packageName.hashCode().ushr(1) % 25) - 12).toFloat()
        frameHsv[0] = (frameHsv[0] + shift + 360f) % 360f
        accentHsv[0] = (accentHsv[0] + shift + 360f) % 360f
        accentHsv[1] = (accentHsv[1] * 0.92f).coerceIn(0.25f, 1f)
        return Color.HSVToColor(frameHsv) to Color.HSVToColor(accentHsv)
    }

    private fun wallpaperPackMark(category: String): String = when (category.lowercase()) {
        "flower", "flowers", "girls" -> "✿"
        "couple" -> "♡"
        "car", "cars" -> "◆"
        "bike", "bikes", "boys" -> "⚡"
        "ghost", "dark" -> "☾"
        "joker" -> "♠"
        "weapon" -> "✦"
        "army" -> "★"
        "anime" -> "✧"
        "gaming" -> "▣"
        "ocean" -> "≈"
        "nature", "animals" -> "❋"
        "space" -> "✧"
        "sports" -> "★"
        "cute", "mini icons" -> "♡"
        else -> "✦"
    }

    private fun wallpaperPackMotif(category: String, title: String): String {
        val motifs = when (category.trim().lowercase()) {
            "flower", "flowers", "girls" -> listOf("✿", "❀", "❁", "❋", "✾")
            "couple", "couples" -> listOf("♡", "♥", "❣", "ღ", "∞")
            "car", "cars" -> listOf("◆", "◈", "▰", "◉", "➤")
            "bike", "bikes", "boys" -> listOf("⚡", "⬡", "➤", "◈", "✦")
            "ghost" -> listOf("☾", "☽", "◐", "✧", "◌")
            "joker" -> listOf("♠", "♦", "♣", "♥", "☠")
            "weapon" -> listOf("✦", "⚔", "◆", "⬡", "◈")
            "army" -> listOf("★", "✪", "⬟", "◆", "⚑")
            "anime" -> listOf("✧", "✦", "☄", "❖", "✺")
            "gaming" -> listOf("▣", "◉", "⌘", "▤", "✦")
            "ocean" -> listOf("≈", "◉", "❋", "◌", "✧")
            "nature" -> listOf("❋", "❀", "✿", "♧", "❖")
            "mini icons" -> listOf("♡", "✧", "☀", "☁", "✿")
            else -> listOf("✦", "◈", "✧", "❖", "★")
        }
        return motifs[(title.hashCode().ushr(1) % motifs.size)]
    }

    private fun wallpaperPackPreviewMotifs(category: String, title: String): List<String> {
        val motifs = when (category.lowercase()) {
            "flowers", "girls" -> listOf("✿", "❀", "❁", "❋", "✾", "❃")
            "couple" -> listOf("♡", "♥", "❣", "ღ", "∞", "❥")
            "cars" -> listOf("◆", "◈", "▰", "◉", "➤", "▱")
            "bikes", "boys" -> listOf("⚡", "⬡", "➤", "◈", "✦", "⌁")
            "ghost" -> listOf("☾", "☽", "◐", "✧", "◌", "☁")
            "joker" -> listOf("♠", "♦", "♣", "♥", "☠", "✦")
            "weapon" -> listOf("⚔", "✦", "◆", "⬡", "◈", "➤")
            "army" -> listOf("★", "✪", "⬟", "◆", "⚑", "✦")
            "anime" -> listOf("✧", "✦", "☄", "❖", "✺", "☆")
            "gaming" -> listOf("▣", "◉", "⌘", "▤", "✦", "◈")
            "ocean" -> listOf("≈", "◉", "❋", "◌", "✧", "☼")
            "nature" -> listOf("❋", "❀", "✿", "♧", "❖", "♤")
            "mini icons" -> listOf("♡", "✧", "☀", "☁", "✿", "♫")
            else -> listOf("✦", "◈", "✧", "❖", "★", "◇")
        }
        val start = title.hashCode().ushr(1) % motifs.size
        return (0 until 4).map { motifs[(start + it) % motifs.size] }
    }

    private fun buildThemedPreviewApp(
        app: ApplicationInfo,
        style: String,
        iconSize: Int,
        showLabel: Boolean,
        frameColorOverride: Int? = null,
        accentColorOverride: Int? = null,
        packCategoryOverride: String? = null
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
        val appColors = wallpaperMatchedAppColors(app.packageName, frameColor, accentColor)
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
                setColor(appColors.first)
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), appColors.second)
            }
            setPadding(dp(5), dp(5), dp(5), dp(5))
            contentDescription = runCatching {
                packageManager.getApplicationLabel(app).toString()
            }.getOrDefault("App")
        }
        val iconLayer = android.widget.FrameLayout(this)
        iconLayer.addView(icon, android.widget.FrameLayout.LayoutParams(-1, -1))
        val packCategory = packCategoryOverride
            ?: prefs.getString("wallpaper_icon_pack_category", "").orEmpty()
        if (packCategory.isNotBlank()) {
            val packMark = TextView(this).apply {
                text = wallpaperPackMotif(packCategory, prefs.getString("wallpaper_icon_pack_title", "") + app.packageName)
                textSize = if (iconSize >= 43) 10f else 8f
                gravity = Gravity.CENTER
                setTextColor(appColors.second)
                background = GradientDrawable().apply {
                    setColor(Color.argb(235, Color.red(appColors.first), Color.green(appColors.first), Color.blue(appColors.first)))
                    shape = GradientDrawable.OVAL
                    setStroke(dp(1), appColors.second)
                }
                contentDescription = "$packCategory theme emblem"
            }
            val badgeSize = dp(if (iconSize >= 43) 17 else 14)
            iconLayer.addView(packMark, android.widget.FrameLayout.LayoutParams(
                badgeSize, badgeSize, Gravity.TOP or Gravity.END
            ))
        }
        container.addView(iconLayer, LinearLayout.LayoutParams(dp(iconSize), dp(iconSize)))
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
            "Flowers", "Girls" -> 330f
            "Cute" -> 285f
            "Couple" -> 345f
            "Cars", "Car", "Weapon" -> 28f
            "Bikes", "Bike" -> 205f
            "Ghost", "Dark", "Fantasy", "Army", "Boys" -> 215f
            "Anime", "Joker" -> 350f
            "Gaming", "Ocean", "Mini Icons" -> 190f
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
        // Each wallpaper gets its own matching icon palette.
        val iconTheme = matchingIconTheme(item)
        val selectedStyle = iconTheme.style
        val styleColor = iconTheme.frameColor
        val styleAccent = iconTheme.accentColor

        val previewRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(12))
        }
        previewRoot.addView(label("THIS IS HOW YOUR HOME SCREEN WILL LOOK", 11f, theme.accent, true))
        previewRoot.addView(gap(8))

        // A phone-shaped live composition: wallpaper underneath, with clock and matching
        // app icons layered on top so the user sees the finished result before applying.
        val phoneFrame = android.widget.FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, dp(390))
            background = rounded(Color.rgb(7, 12, 24), 28)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            clipToOutline = true
        }
        val wallpaperPreview = ImageView(this).apply {
            layoutParams = android.widget.FrameLayout.LayoutParams(-1, -1)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = galleryPlaceholder(item.title, theme.accent, Color.rgb(16, 31, 53))
            contentDescription = item.title + " home screen wallpaper with matching app icons"
        }
        phoneFrame.addView(wallpaperPreview)

        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(14), dp(12), dp(14), dp(10))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(75, 5, 10, 22), Color.TRANSPARENT, Color.argb(95, 5, 10, 22)))
        }
        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        statusRow.addView(TextClock(this).apply {
            format12Hour = "h:mm"
            format24Hour = "HH:mm"
            textSize = 11f
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        val previewBattery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val previewLevel = previewBattery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val previewScale = previewBattery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val previewPercent = if (previewLevel >= 0 && previewScale > 0) {
            (previewLevel * 100 / previewScale).coerceIn(0, 100)
        } else null
        val previewConnectivity = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val previewCapabilities = previewConnectivity.getNetworkCapabilities(previewConnectivity.activeNetwork)
        val previewNetworkLabel = when {
            previewCapabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
            previewCapabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Mobile"
            previewCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true -> "Online"
            else -> "Offline"
        }
        statusRow.addView(label(
            "♥   $previewNetworkLabel   ▮▮▮   ▰ ${previewPercent?.let { "$it%" } ?: "—"}",
            10f, Color.WHITE, true
        ))
        overlay.addView(statusRow)
        overlay.addView(gap(25))
        val clock = TextClock(this).apply {
            format12Hour = "hh:mm"
            format24Hour = "HH:mm"
            textSize = 43f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setShadowLayer(dp(3).toFloat(), 0f, dp(2).toFloat(), Color.BLACK)
        }
        overlay.addView(clock)
        overlay.addView(label(java.text.SimpleDateFormat("EEEE  •  d MMMM", java.util.Locale.getDefault()).format(java.util.Date()), 9f, Color.WHITE, true))
        overlay.addView(gap(22))

        val searchPill = TextView(this).apply {
            text = "⌕     Search"
            textSize = 12f
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            setPadding(dp(14), 0, dp(14), 0)
            background = GradientDrawable().apply {
                setColor(Color.argb(145, 18, 25, 42))
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.argb(150, 255, 255, 255))
            }
        }
        overlay.addView(searchPill, LinearLayout.LayoutParams(-1, dp(36)))
        overlay.addView(gap(17))

        // Preview the apps actually pinned to the current Home page, not an
        // unrelated alphabetical sample of installed apps.
        val previewApps = favouritePackages(currentHomePage).mapNotNull { appPackage ->
            runCatching { packageManager.getApplicationInfo(appPackage, 0) }.getOrNull()
                ?.takeIf { packageManager.getLaunchIntentForPackage(it.packageName) != null }
        }.take(8)
        val iconGrid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
        }
        if (previewApps.isEmpty()) {
            iconGrid.addView(label(
                "Your pinned Home screen apps will appear here after you add them from All apps.",
                10f, Color.WHITE
            ).apply {
                gravity = Gravity.CENTER
                setPadding(dp(10), dp(18), dp(10), dp(18))
            }, GridLayout.LayoutParams().apply {
                width = ViewGroup.LayoutParams.MATCH_PARENT
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(0, 4)
            })
        } else {
            previewApps.forEach { app ->
                iconGrid.addView(buildThemedPreviewApp(app, selectedStyle, 45, true, styleColor, styleAccent, item.category),
                    GridLayout.LayoutParams().apply {
                        width = 0
                        height = ViewGroup.LayoutParams.WRAP_CONTENT
                        columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                        setMargins(dp(2), dp(2), dp(2), dp(2))
                    })
            }
        }

        val spacer = View(this)
        overlay.addView(spacer, LinearLayout.LayoutParams(1, 0, 1f))
        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(7), dp(7), dp(7), dp(7))
            background = GradientDrawable().apply {
                setColor(Color.argb(150, 10, 17, 32))
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.argb(120, 255, 255, 255))
            }
        }
        previewApps.take(4).forEach { app ->
            dock.addView(buildThemedPreviewApp(app, selectedStyle, 39, false, styleColor, styleAccent, item.category),
                LinearLayout.LayoutParams(0, dp(43), 1f).apply {
                    marginStart = dp(3)
                    marginEnd = dp(3)
                })
        }
        if (previewApps.isEmpty()) {
            dock.addView(label("Add apps to create your dock", 9f, Color.WHITE))
        }
        overlay.addView(dock)
        phoneFrame.addView(overlay, android.widget.FrameLayout.LayoutParams(-1, -1))
        previewRoot.addView(phoneFrame)
        previewRoot.addView(gap(8))
        previewRoot.addView(label("MATCHING ICON PACK: ${item.category} • ${item.title}", 11f, Color.rgb(232, 190, 91), true))
        previewRoot.addView(label("This wallpaper and its matching icon colours will be saved together when you apply the Home screen.", 10f, Color.LTGRAY))
        previewRoot.addView(gap(12))
        previewRoot.addView(label("LOCK SCREEN PREVIEW", 11f, theme.accent, true))
        previewRoot.addView(gap(6))

        // A separate lock-screen mockup uses the same selected wallpaper but
        // intentionally omits launcher app icons.
        val lockPhoneFrame = android.widget.FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, dp(270))
            background = rounded(Color.rgb(7, 12, 24), 28)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            clipToOutline = true
        }
        val lockWallpaperPreview = ImageView(this).apply {
            layoutParams = android.widget.FrameLayout.LayoutParams(-1, -1)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = galleryPlaceholder(item.title, theme.accent, Color.rgb(16, 31, 53))
            contentDescription = item.title + " lock screen wallpaper preview"
        }
        lockPhoneFrame.addView(lockWallpaperPreview)
        val lockOverlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            setPadding(dp(14), dp(13), dp(14), dp(10))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(65, 5, 10, 22), Color.TRANSPARENT, Color.argb(70, 5, 10, 22)))
        }
        val lockStatus = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        lockStatus.addView(TextClock(this).apply {
            format12Hour = "h:mm"
            format24Hour = "HH:mm"
            textSize = 10f
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        lockStatus.addView(label("♥   ▮▮▮   ▰ ${previewPercent?.let { "$it%" } ?: "—"}", 9f, Color.WHITE, true))
        lockOverlay.addView(lockStatus)
        lockOverlay.addView(gap(43))
        lockOverlay.addView(TextClock(this).apply {
            format12Hour = "hh:mm"
            format24Hour = "HH:mm"
            textSize = 39f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setShadowLayer(dp(3).toFloat(), 0f, dp(2).toFloat(), Color.BLACK)
        })
        lockOverlay.addView(label(
            java.text.SimpleDateFormat("EEEE  •  d MMMM", java.util.Locale.getDefault()).format(java.util.Date()),
            9f, Color.WHITE, true
        ))
        val lockSpacer = View(this)
        lockOverlay.addView(lockSpacer, LinearLayout.LayoutParams(1, 0, 1f))
        lockOverlay.addView(label("◉     Swipe up to unlock", 10f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
        })
        lockPhoneFrame.addView(lockOverlay, android.widget.FrameLayout.LayoutParams(-1, -1))
        previewRoot.addView(lockPhoneFrame)
        previewRoot.addView(gap(10))
        previewRoot.addView(label(
            "Wallpaper: ${item.title}     •     Matching icons: ${selectedStyle.replaceFirstChar { it.uppercase() }}",
            11f, Color.LTGRAY
        ))
        previewRoot.addView(gap(6))
        previewRoot.addView(label(
            "Choose one wallpaper. AS Theme Studio selects the matching icon look automatically.",
            12f, Color.WHITE
        ))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Preview your complete home screen")
            .setView(ScrollView(this).apply { addView(previewRoot) })
            .setNegativeButton("Back", null)
            .setPositiveButton("Apply this look", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                dialog.dismiss()
                showWallpaperTargetDialog { wallpaperFlags ->
                    applyGalleryWallpaper(
                        item,
                        wallpaperFlags,
                        iconStyle = selectedStyle,
                        iconFrameColor = styleColor,
                        iconAccentColor = styleAccent
                    )
                }
            }
        }
        dialog.show()

        val cached = galleryBitmapCache.get("${item.imageUrl}|900|1400")
        if (cached != null) {
            wallpaperPreview.setImageBitmap(cached)
            lockWallpaperPreview.setImageBitmap(cached)
        } else {
            val phonePreviewLoadKey = item.imageUrl + "|phone-preview|" + System.identityHashCode(wallpaperPreview)
            if (galleryLoadsInFlight.add(phonePreviewLoadKey)) {
                try {
                    galleryExecutor.execute {
                        try {
                            val bitmap = runCatching { loadGalleryBitmap(item.imageUrl, 900, 1400) }.getOrNull()
                            if (bitmap != null) runOnUiThread {
                                if (!isFinishing && !isDestroyed && wallpaperPreview.isAttachedToWindow) {
                                    wallpaperPreview.setImageBitmap(bitmap)
                                    lockWallpaperPreview.setImageBitmap(bitmap)
                                }
                            }
                        } finally {
                            galleryLoadsInFlight.remove(phonePreviewLoadKey)
                        }
                    }
                } catch (_: java.util.concurrent.RejectedExecutionException) {
                    galleryLoadsInFlight.remove(phonePreviewLoadKey)
                }
            }
        }
    }

    private fun saveThemePreset(item: Theme) {
        theme = item
        prefs.edit().putString("theme", item.name)
            .putBoolean("has_custom_accent", false)
            .remove("wallpaper_icon_frame_color")
            .remove("wallpaper_icon_accent_color")
            .remove("wallpaper_icon_pack_id")
            .remove("wallpaper_icon_pack_title")
            .remove("wallpaper_icon_pack_category")
            .putString("icon_style", item.iconStyle)
            .putString("icon_shape", "rounded")
            .apply()
        loadedIconPackPackage = null
        iconPackMap = emptyMap()
    }

    private fun applyGalleryWallpaper(
        item: GalleryWallpaper,
        wallpaperFlags: Int,
        iconStyle: String? = null,
        themePreset: Theme? = null,
        iconFrameColor: Int? = null,
        iconAccentColor: Int? = null
    ) {
        val progress = android.app.ProgressDialog(this).apply {
            setMessage("Wallpaper එක සකස් කරමින්…")
            setCancelable(false)
            setProgressStyle(android.app.ProgressDialog.STYLE_SPINNER)
            show()
        }
        Thread {
            val result = runCatching {
                val folder = getExternalFilesDir("wallpapers") ?: filesDir
                if (!folder.exists()) folder.mkdirs()
                val file = java.io.File(folder, "wallpaper_" + item.title.lowercase().replace(Regex("[^a-z0-9]+"), "_") + ".jpg")
                val tempFile = java.io.File(folder, file.name + ".part")

                if (item.imageUrl.startsWith("generated://as-theme/")) {
                    val art = createGeneratedWallpaperBitmap(item.imageUrl,1080,1920)
                    try { tempFile.outputStream().use { if (!art.compress(android.graphics.Bitmap.CompressFormat.JPEG,94,it)) error("Could not save generated wallpaper") } }
                    finally { art.recycle() }
                } else {
                    val imageUrl = java.net.URL(item.imageUrl)
                    if (imageUrl.protocol != "https" || imageUrl.host != "images.unsplash.com") error("Wallpaper source is not trusted")
                    val connection = (imageUrl.openConnection() as java.net.HttpURLConnection).apply {
                        connectTimeout=12000; readTimeout=18000; instanceFollowRedirects=true
                        setRequestProperty("User-Agent","ASThemeStudio/" + BuildConfig.VERSION_NAME + " (Android)")
                        setRequestProperty("Accept","image/*")
                    }
                    try {
                        connection.connect()
                        if (connection.responseCode !in 200..299) error("Wallpaper download failed")
                        val finalUrl=connection.url
                        if (finalUrl.protocol!="https" || !(finalUrl.host=="images.unsplash.com" || finalUrl.host.endsWith(".unsplash.com"))) error("Wallpaper redirect destination is not trusted")
                        val mime=connection.contentType?.substringBefore(";")?.trim()?.lowercase()
                        if (mime.isNullOrBlank() || !mime.startsWith("image/")) error("Wallpaper server did not confirm an image")
                        if (connection.contentLengthLong > 20L*1024*1024) error("Wallpaper image is too large")
                        connection.inputStream.use { input -> tempFile.outputStream().use { output ->
                            val buffer=ByteArray(8192); var total=0L
                            while(true) { val count=input.read(buffer); if(count<0) break; total+=count
                                if(total>20L*1024*1024) error("Wallpaper image is too large")
                                output.write(buffer,0,count)
                            }
                        } }
                    } finally { connection.disconnect() }
                }
                if (tempFile.length() < 1024) error("Downloaded image is empty")
                val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                tempFile.inputStream().use { android.graphics.BitmapFactory.decodeStream(it, null, bounds) }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0 ||
                    bounds.outWidth > 12000 || bounds.outHeight > 12000 ||
                    bounds.outMimeType?.startsWith("image/") != true
                ) error("Downloaded file is not a valid supported image")
                tempFile.inputStream().use { input ->
                    val wallpaperManager = WallpaperManager.getInstance(this)
                    // Request a fixed, non-parallax wallpaper across launcher pages.
                    runCatching { wallpaperManager.setWallpaperOffsetSteps(1f, 1f) }
                    wallpaperManager.setStream(input, null, true, wallpaperFlags)
                }
                java.nio.file.Files.move(tempFile.toPath(), file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING)
                Uri.fromFile(file)
            }
            // Remove partial downloads on the worker thread even if the Activity
            // is destroyed before its UI callback can run.
            result.onFailure {
                val folder = getExternalFilesDir("wallpapers") ?: filesDir
                val tempName = "wallpaper_" + item.title.lowercase().replace(Regex("[^a-z0-9]+"), "_") + ".jpg.part"
                runCatching { java.io.File(folder, tempName).delete() }
            }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                progress.dismiss()
                result.onSuccess { uri ->
                    val homeWallpaperApplied = (wallpaperFlags and WallpaperManager.FLAG_SYSTEM) != 0
                    if (homeWallpaperApplied) {
                        if (themePreset != null) {
                            saveThemePreset(themePreset)
                            // Keep the preset's matching icon pack metadata alongside its wallpaper.
                            // This makes the selected wallpaper/icon pairing survive Activity recreation
                            // and Android Auto Backup preference restoration.
                            val packCategory = themePackCategory(themePreset)
                            val packId = "theme_" + themePreset.name.lowercase().replace(Regex("[^a-z0-9]+"), "_")
                            prefs.edit()
                                .putInt("wallpaper_icon_frame_color", themePreset.panel)
                                .putInt("wallpaper_icon_accent_color", themePreset.accent)
                                .putString("wallpaper_icon_pack_id", packId)
                                .putString("wallpaper_icon_pack_title", themePreset.name)
                                .putString("wallpaper_icon_pack_category", packCategory)
                                .apply()
                        } else if (iconStyle != null) {
                            prefs.edit().putString("icon_style", iconStyle)
                                .putString("icon_shape", "rounded")
                                .putInt("wallpaper_icon_frame_color", iconFrameColor ?: theme.panel)
                                .putInt("wallpaper_icon_accent_color", iconAccentColor ?: theme.accent)
                                .putString("wallpaper_icon_pack_id", "wallpaper_${item.category.lowercase().replace(Regex("[^a-z0-9]+"), "_")}_${item.title.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                                .putString("wallpaper_icon_pack_title", item.title)
                                .putString("wallpaper_icon_pack_category", item.category)
                                .apply()
                            loadedIconPackPackage = null
                            iconPackMap = emptyMap()
                        }
                        wallpaperUri = uri
                        prefs.edit().putString("wallpaper_uri", uri.toString()).apply()
                        showHome()
                    }
                    val targetName = when (wallpaperFlags) {
                        WallpaperManager.FLAG_SYSTEM -> "Home screen"
                        WallpaperManager.FLAG_LOCK -> "Lock screen"
                        else -> "Home and Lock screens"
                    }
                    val message = if (homeWallpaperApplied) {
                        "$targetName wallpaper and matching icon style applied"
                    } else {
                        "Lock screen wallpaper applied. Home screen icons were left unchanged."
                    }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }.onFailure { error ->
                    Toast.makeText(this, "Could not apply wallpaper: " + (error.message ?: "download failed"), Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun recommendIconStyleForPhoto(bitmap: android.graphics.Bitmap): String {
        // Sample a small grid across the photo instead of trusting one centre pixel.
        // Saturation-weighted circular hue averaging avoids red hues wrapping at 0/360°.
        val hsv = FloatArray(3)
        var saturationTotal = 0f
        var hueX = 0.0
        var hueY = 0.0
        var samples = 0
        for (row in 0..4) {
            for (column in 0..4) {
                val x = ((bitmap.width - 1) * (column + 1) / 6).coerceIn(0, bitmap.width - 1)
                val y = ((bitmap.height - 1) * (row + 1) / 6).coerceIn(0, bitmap.height - 1)
                Color.colorToHSV(bitmap.getPixel(x, y), hsv)
                saturationTotal += hsv[1]
                val weight = hsv[1].toDouble()
                val radians = Math.toRadians(hsv[0].toDouble())
                hueX += kotlin.math.cos(radians) * weight
                hueY += kotlin.math.sin(radians) * weight
                samples++
            }
        }
        val saturation = saturationTotal / samples.coerceAtLeast(1)
        val hue = ((Math.toDegrees(kotlin.math.atan2(hueY, hueX)) + 360.0) % 360.0).toFloat()
        return when {
            saturation < 0.18f -> "classic"
            hue in 285f..350f -> "soft"
            hue in 18f..65f -> "gold"
            hue in 165f..260f -> "glass"
            hue in 80f..165f -> "gold"
            else -> "neon"
        }
    }

    private fun showLocalWallpaperStylePreview(
        uri: Uri,
        onCancelled: (() -> Unit)? = null,
        onApply: (String) -> Unit
    ) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(12))
        }
        content.addView(label("YOUR PHOTO + MATCHING APP ICONS", 11f, theme.accent, true))
        content.addView(gap(8))

        val phone = android.widget.FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, dp(390))
            background = rounded(Color.rgb(7, 12, 24), 28)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            clipToOutline = true
        }
        val image = ImageView(this).apply {
            layoutParams = android.widget.FrameLayout.LayoutParams(-1, -1)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = rounded(theme.panel, 18)
            contentDescription = "Phone home screen preview with selected photo and matching icons"
        }
        phone.addView(image)

        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(14), dp(12), dp(14), dp(10))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(75, 5, 10, 22), Color.TRANSPARENT, Color.argb(95, 5, 10, 22)))
        }
        val status = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        status.addView(TextClock(this).apply {
            format12Hour = "h:mm"
            format24Hour = "HH:mm"
            textSize = 11f
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        // Reflect this device real battery and network state in the preview;
        // avoid presenting fixed sample values as live phone information.
        val previewBattery = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val previewLevel = previewBattery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val previewScale = previewBattery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val previewPercent = if (previewLevel >= 0 && previewScale > 0)
            (previewLevel * 100 / previewScale).coerceIn(0, 100) else null
        val previewConnectivity = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val previewCapabilities = previewConnectivity.getNetworkCapabilities(previewConnectivity.activeNetwork)
            ?.takeIf {
                it.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    it.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
        val previewNetwork = when {
            previewCapabilities == null -> "Offline"
            previewCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            previewCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile"
            previewCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Online"
        }
        status.addView(label("♥  $previewNetwork", 10f, Color.WHITE, true))
        // Use the same explicitly decorative connectivity bars as the real launcher;
        // do not imply that this preview measures cellular signal strength.
        status.addView(buildSignalBars(previewCapabilities != null))
        status.addView(label("  ▰  ${previewPercent?.let { "$it%" } ?: "—"}", 10f, Color.WHITE, true))
        overlay.addView(status)
        overlay.addView(gap(24))
        overlay.addView(TextClock(this).apply {
            format12Hour = "hh:mm"
            format24Hour = "HH:mm"
            textSize = 43f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setShadowLayer(dp(3).toFloat(), 0f, dp(2).toFloat(), Color.BLACK)
        })
        overlay.addView(label("YOUR HOME SCREEN", 9f, Color.WHITE, true))
        overlay.addView(gap(22))
        overlay.addView(TextView(this).apply {
            text = "⌕     Search"
            textSize = 12f
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            setPadding(dp(14), 0, dp(14), 0)
            background = GradientDrawable().apply {
                setColor(Color.argb(145, 18, 25, 42))
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.argb(150, 255, 255, 255))
            }
        }, LinearLayout.LayoutParams(-1, dp(36)))
        overlay.addView(gap(17))

        // Match the actual current Home page rather than previewing unrelated apps.
        // A personal photo has no catalogue category, so its preview must not inherit
        // an old wallpaper's category badge.
        val previewApps = favouritePackages(currentHomePage).mapNotNull { appPackage ->
            runCatching { packageManager.getApplicationInfo(appPackage, 0) }.getOrNull()
                ?.takeIf { packageManager.getLaunchIntentForPackage(it.packageName) != null }
        }.take(8)
        val iconGrid = GridLayout(this).apply { columnCount = 4; useDefaultMargins = false }
        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(7), dp(7), dp(7), dp(7))
            background = GradientDrawable().apply {
                setColor(Color.argb(150, 10, 17, 32))
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.argb(120, 255, 255, 255))
            }
        }
        fun renderPreviewApps(style: String) {
            iconGrid.removeAllViews()
            if (previewApps.isEmpty()) {
                iconGrid.addView(label(
                    "Pin apps on your Home screen to preview them here.",
                    10f, Color.WHITE
                ).apply {
                    gravity = Gravity.CENTER
                    setPadding(dp(8), dp(18), dp(8), dp(18))
                }, GridLayout.LayoutParams().apply {
                    width = ViewGroup.LayoutParams.MATCH_PARENT
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(0, 4)
                })
            } else {
                previewApps.forEach { app ->
                    iconGrid.addView(buildThemedPreviewApp(app, style, 45, true,
                        packCategoryOverride = ""),
                        GridLayout.LayoutParams().apply {
                            width = 0
                            height = ViewGroup.LayoutParams.WRAP_CONTENT
                            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                            setMargins(dp(2), dp(2), dp(2), dp(2))
                        })
                }
            }
            dock.removeAllViews()
            previewApps.take(4).forEach { app ->
                dock.addView(buildThemedPreviewApp(app, style, 39, false,
                    packCategoryOverride = ""),
                    LinearLayout.LayoutParams(0, dp(43), 1f).apply {
                        marginStart = dp(3)
                        marginEnd = dp(3)
                    })
            }
            if (previewApps.isEmpty()) dock.addView(label("Your Home dock", 9f, Color.WHITE))
        }
        overlay.addView(iconGrid)
        overlay.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        overlay.addView(dock)

        phone.addView(overlay, android.widget.FrameLayout.LayoutParams(-1, -1))
        content.addView(phone)
        content.addView(gap(9))
        val matchLabel = label("Finding matching icon colours…", 12f, Color.LTGRAY, true)
        content.addView(matchLabel)
        content.addView(gap(5))
        content.addView(label(
            "Your wallpaper and matching icon look are shown together. You do not need to choose the icons separately.",
            12f, Color.WHITE
        ))

        var selectedStyle = "classic"
        fun applyIconPalette(style: String) {
            selectedStyle = style
            renderPreviewApps(style)
            val foregroundColor = when (style) {
                "soft" -> Color.rgb(255, 169, 207)
                "neon" -> Color.rgb(75, 210, 250)
                "gold" -> Color.rgb(238, 197, 110)
                "glass" -> Color.WHITE
                else -> Color.rgb(225, 235, 250)
            }
            matchLabel.text = "Automatically matched icon style: ${style.replaceFirstChar { it.uppercase() }}"
            matchLabel.setTextColor(foregroundColor)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Preview your home screen")
            .setView(ScrollView(this).apply { addView(content) })
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Apply this look", null)
            .create()
        dialog.setOnCancelListener { onCancelled?.invoke() }
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
                dialog.dismiss()
                onCancelled?.invoke()
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                dialog.dismiss()
                onApply(selectedStyle)
            }
        }
        dialog.show()

        Thread {
            val bitmap = runCatching {
                val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                contentResolver.openInputStream(uri)?.use {
                    android.graphics.BitmapFactory.decodeStream(it, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) error("Invalid image")
                var sample = 1
                while (bounds.outWidth / (sample * 2) >= 900 || bounds.outHeight / (sample * 2) >= 1200) sample *= 2
                val decode = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                contentResolver.openInputStream(uri)?.use {
                    android.graphics.BitmapFactory.decodeStream(it, null, decode)
                } ?: error("Could not open image")
            }.getOrNull()
            runOnUiThread {
                if (!isFinishing && !isDestroyed && dialog.isShowing) {
                    if (bitmap != null) {
                        image.setImageBitmap(bitmap)
                        applyIconPalette(recommendIconStyleForPhoto(bitmap))
                    } else {
                        matchLabel.text = "Could not preview this photo. Please choose another image."
                    }
                }
            }
        }.start()
    }

    private fun applyLocalWallpaper(uri: Uri, wallpaperFlags: Int, iconStyle: String? = null) {
        val appliesToHome = wallpaperFlags and WallpaperManager.FLAG_SYSTEM != 0
        val appliesToLock = wallpaperFlags and WallpaperManager.FLAG_LOCK != 0
        val targetDescription = when {
            appliesToHome && appliesToLock -> "Home සහ Lock Screens දෙකටම"
            appliesToHome -> "Home Screen එකට"
            appliesToLock -> "Lock Screen එකට"
            else -> "Screen එකට"
        }
        val progress = android.app.ProgressDialog(this).apply {
            setMessage("Wallpaper එක $targetDescription යොදමින්…")
            setCancelable(false)
            setProgressStyle(android.app.ProgressDialog.STYLE_SPINNER)
            show()
        }
        Thread {
            val applied = runCatching {
                contentResolver.openInputStream(uri)?.use { input ->
                    WallpaperManager.getInstance(this).setStream(input, null, true, wallpaperFlags)
                } ?: error("Selected image could not be opened")
            }
            runOnUiThread {
                if (isFinishing || isDestroyed) {
                    progress.dismiss()
                    return@runOnUiThread
                }
                progress.dismiss()
                applied.onSuccess {
                    if (appliesToHome) {
                        iconStyle?.let { style ->
                            // A user-selected photo has no catalogue category. Clear the
                            // previous wallpaper's badge metadata so old motifs are not
                            // incorrectly carried onto this new photo theme.
                            prefs.edit().putString("icon_style", style)
                                .putString("icon_shape", "rounded")
                                .remove("wallpaper_icon_frame_color")
                                .remove("wallpaper_icon_accent_color")
                                .remove("wallpaper_icon_pack_id")
                                .remove("wallpaper_icon_pack_title")
                                .remove("wallpaper_icon_pack_category")
                                .apply()
                            loadedIconPackPackage = null
                            iconPackMap = emptyMap()
                        }
                        wallpaperUri?.takeIf { it != uri }?.let { previousUri ->
                            runCatching {
                                contentResolver.releasePersistableUriPermission(
                                    previousUri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )
                            }
                        }
                        wallpaperUri = uri
                        prefs.edit().putString("wallpaper_uri", uri.toString()).apply()
                    } else if (uri != wallpaperUri) {
                        runCatching {
                            contentResolver.releasePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                    }
                    showHome()
                    val appliedMessage = when {
                        appliesToHome && appliesToLock -> "Wallpaper applied to Home and Lock screens"
                        appliesToHome -> "Wallpaper and matching icon style applied to Home screen"
                        appliesToLock -> "Wallpaper applied to Lock screen"
                        else -> "Wallpaper target was not selected"
                    }
                    Toast.makeText(this, appliedMessage, Toast.LENGTH_LONG).show()
                }.onFailure { error ->
                    if (uri != wallpaperUri) {
                        runCatching {
                            contentResolver.releasePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                    }
                    Toast.makeText(
                        this,
                        "Could not apply wallpaper: " + (error.message ?: "Android rejected the image"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }.start()
    }

    private fun chooseWallpaper() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try {
            startActivityForResult(intent, 410)
        } catch (_: Exception) {
            Toast.makeText(this, "Unable to open image picker", Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Handled for Android document picker result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 411) {
            val appWidgetId = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId) ?: pendingWidgetId
            pendingWidgetId = -1
            if (resultCode == RESULT_OK && appWidgetId >= 0) {
                activeWidgetId = appWidgetId
                completeWidgetBinding(appWidgetId)
            } else if (appWidgetId >= 0) {
                runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
                activeWidgetId = -1
            }
            return
        }
        if (requestCode == 412) {
            val appWidgetId = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, activeWidgetId) ?: activeWidgetId
            if (resultCode == RESULT_OK && appWidgetId >= 0) finishWidgetSetup(appWidgetId)
            else if (appWidgetId >= 0) {
                runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
                activeWidgetId = -1
            }
            return
        }
        if (requestCode == 413) {
            val appWidgetId = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, activeWidgetId) ?: activeWidgetId
            if (resultCode == RESULT_OK && appWidgetId >= 0) saveAndShowWidget(appWidgetId)
            else if (appWidgetId >= 0) {
                runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
                activeWidgetId = -1
            }
            return
        }
        if (requestCode == 420 && resultCode == RESULT_OK) {
            data?.data?.let { uri -> exportBackup(uri) }
            return
        }
        if (requestCode == 421 && resultCode == RESULT_OK) {
            data?.data?.let { uri -> importBackup(uri) }
            return
        }
        if (requestCode == 410 && resultCode == RESULT_OK) {
            data?.let { result ->
                result.data?.let { uri ->
                    val readPermission = result.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                    val persisted = readPermission != 0 && runCatching {
                        contentResolver.takePersistableUriPermission(uri, readPermission)
                        contentResolver.openInputStream(uri)?.use { } ?: error("Image cannot be opened")
                        true
                    }.getOrDefault(false)
                    if (persisted) {
                        // Keep the currently applied wallpaper permission until the new
                        // image is successfully applied. Cancelling the target dialog or
                        // a failed wallpaper write must not break the existing home screen.
                        showLocalWallpaperStylePreview(
                            uri,
                            onCancelled = {
                                if (uri != wallpaperUri) {
                                    runCatching {
                                        contentResolver.releasePersistableUriPermission(
                                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        )
                                    }
                                }
                            }
                        ) { selectedStyle ->
                            showWallpaperTargetDialog(
                                onCancelled = {
                                    if (uri != wallpaperUri) {
                                        runCatching {
                                            contentResolver.releasePersistableUriPermission(
                                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                                            )
                                        }
                                    }
                                }
                            ) { wallpaperFlags ->
                                applyLocalWallpaper(uri, wallpaperFlags, selectedStyle)
                            }
                        }
                    } else {
                        runCatching { contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                        Toast.makeText(this, "Could not keep access to this image. Please choose it again from a supported file picker.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun launchInstalledApp(packageName: String) {
        try {
            val intent = packageManager.getLaunchIntentForPackage(packageName)
                ?: error("This app cannot be launched")
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Unable to open this app", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showApps() {
        val sortDescending = prefs.getBoolean("drawer_sort_descending", false)
        val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { app ->
                runCatching { packageManager.getApplicationLabel(app).toString().lowercase() }
                    .getOrDefault(app.packageName.lowercase())
            }
            .let { if (sortDescending) it.reversed() else it }

        val root = pageRoot()
        root.addView(header("All apps"))
        root.addView(gap(10))
        val search = EditText(this).apply {
            hint = "Search apps"
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(theme.panel)
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(50)))
        root.addView(gap(5))
        val appCountLabel = label("${apps.size} installed apps", 10f, Color.LTGRAY)
        root.addView(appCountLabel)
        root.addView(gap(8))
        val sortLabel = if (sortDescending) "Sort: Z–A" else "Sort: A–Z"
        root.addView(card(sortLabel, "Tap to change app drawer sorting order") {
            prefs.edit().putBoolean("drawer_sort_descending", !sortDescending).apply()
            showApps()
        })
        root.addView(gap(8))
        root.addView(card("↻  Refresh app list", "Reload installed apps after installing or uninstalling an app") {
            showApps()
        })
        root.addView(gap(8))
        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply { columnCount = prefs.getInt("drawer_columns", 4).coerceIn(3, 6) }
        val visibleApps = apps.toMutableList()

        fun render(filter: String) {
            grid.removeAllViews()
            val normalizedFilter = filter.trim()
            val matchingApps = visibleApps.filter { app ->
                val appLabel = runCatching {
                    packageManager.getApplicationLabel(app).toString()
                }.getOrDefault("")
                // Search both the friendly app name and package ID. This makes
                // technical package-name searches work even when a label exists.
                appLabel.contains(normalizedFilter, ignoreCase = true) ||
                    app.packageName.contains(normalizedFilter, ignoreCase = true)
            }
            appCountLabel.text = if (normalizedFilter.isBlank()) {
                "${matchingApps.size} installed apps"
            } else {
                "${matchingApps.size} of ${visibleApps.size} apps found"
            }
            if (matchingApps.isEmpty()) {
                grid.addView(label(
                    if (filter.isBlank()) "No launchable apps available" else "No matching apps found",
                    13f, Color.LTGRAY
                ).apply {
                    gravity = Gravity.CENTER
                    setPadding(dp(20), dp(28), dp(20), dp(28))
                }, GridLayout.LayoutParams().apply {
                    width = ViewGroup.LayoutParams.MATCH_PARENT
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(0, grid.columnCount)
                })
                return
            }
            var renderedCount = 0
            matchingApps.forEach { app ->
                // An app can be uninstalled while the drawer is open. Skip stale entries
                // instead of allowing an icon lookup to crash the whole launcher.
                val appIcon = runCatching { iconForPackage(app.packageName) }.getOrNull()
                    ?: return@forEach
                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(4), dp(10), dp(4), dp(10))
                    isClickable = true
                    setOnClickListener {
                        launchInstalledApp(app.packageName)
                    }
                    setOnLongClickListener {
                        showAppActions(app.packageName)
                        true
                    }
                }
                val iconSize = prefs.getInt("drawer_icon_size", 46).coerceIn(40, 64)
                val icon = buildLauncherIconView(info, appIcon, iconSize, 5)
                item.addView(icon)
                if (prefs.getBoolean("show_drawer_app_labels", true)) {
                    val appName = label(
                        runCatching { packageManager.getApplicationLabel(app).toString() }.getOrDefault("App"),
                        prefs.getInt("drawer_label_size", 10).toFloat()
                    )
                    appName.gravity = Gravity.CENTER
                    appName.maxLines = 2
                    item.addView(appName)
                }
                grid.addView(item, GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                })
                renderedCount++
            }
            // Report the number of icons actually rendered. An app can disappear
            // between the initial package query and icon loading, so matchingApps.size
            // may otherwise overstate what the user can see in the drawer.
            appCountLabel.text = if (normalizedFilter.isBlank()) {
                "$renderedCount installed apps"
            } else {
                "$renderedCount of ${visibleApps.size} apps found"
            }
            if (renderedCount == 0) {
                grid.addView(label("Apps could not be displayed. Refresh the app drawer or check whether the apps are still installed.", 13f, Color.LTGRAY).apply {
                    gravity = Gravity.CENTER
                    setPadding(dp(20), dp(28), dp(20), dp(28))
                }, GridLayout.LayoutParams().apply {
                    width = ViewGroup.LayoutParams.MATCH_PARENT
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(0, grid.columnCount)
                })
            }
        }
        render("")
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                render(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun showBackupOptions() {
        AlertDialog.Builder(this)
            .setTitle("Backup & restore")
            .setItems(arrayOf("Create backup file", "Restore from backup file")) { _, which ->
                if (which == 0) {
                    val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "application/json"
                        putExtra(Intent.EXTRA_TITLE, "as-theme-studio-backup.json")
                    }
                    runCatching { startActivityForResult(intent, 420) }
                        .onFailure { Toast.makeText(this, "Unable to open the backup file picker", Toast.LENGTH_LONG).show() }
                } else {
                    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "application/json"
                    }
                    runCatching { startActivityForResult(intent, 421) }
                        .onFailure { Toast.makeText(this, "Unable to open the restore file picker", Toast.LENGTH_LONG).show() }
                }
            }.show()
    }

    private fun exportBackup(uri: Uri) {
        runCatching {
            val json = JSONObject().put("_as_theme_studio_backup_version", 1)
            prefs.all.forEach { (key, value) ->
                // Android widget IDs and document-provider wallpaper URIs are local to
                // this installation and cannot be transferred reliably in a portable backup.
                if (key.startsWith("widget_") || key == "wallpaper_uri") return@forEach
                when (value) {
                    is String -> json.put(key, value)
                    is Int -> json.put(key, value)
                    is Long -> json.put(key, value)
                    is Float -> json.put(key, value.toDouble())
                    is Boolean -> json.put(key, value)
                    is Set<*> -> {
                        val array = JSONArray()
                        value.filterIsInstance<String>().forEach { array.put(it) }
                        json.put(key, array)
                    }
                }
            }
            contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json.toString(2)) }
                ?: error("Unable to write backup file")
            Toast.makeText(this, "Backup saved", Toast.LENGTH_LONG).show()
        }.onFailure {
            Toast.makeText(this, "Backup failed: " + (it.message ?: "unknown error"), Toast.LENGTH_LONG).show()
        }
    }

    private fun importBackup(uri: Uri) {
        runCatching {
            val previouslyHostedWidgetIds = widgetIds()
            // Keep the target device's wallpaper document permission. A URI from another
            // phone or provider account is not a portable copy of the actual image.
            val localWallpaperUri = prefs.getString("wallpaper_uri", null)
            // Reject unexpectedly large files before JSON parsing to avoid excessive memory use.
            val raw = contentResolver.openInputStream(uri)?.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > 2 * 1024 * 1024) error("Backup file is too large (maximum 2 MB)")
                    output.write(buffer, 0, count)
                }
                String(output.toByteArray(), Charsets.UTF_8)
            } ?: error("Unable to read backup file")
            val json = JSONObject(raw)
            val knownBackupKeys = setOf(
                "theme", "has_custom_accent", "custom_accent", "wallpaper_uri",
                "icon_style", "icon_shape", "wallpaper_favorites", "selected_icon_pack",
                "home_page_count", "current_home_page", "favourites", "favourites_order",
                "folder_names", "widget_ids", "widget_order", "home_page_apps_0",
                "_as_theme_studio_backup_version"
            )
            val hasKnownKey = knownBackupKeys.any { json.has(it) } ||
                json.keys().asSequence().any { key ->
                    isBackupablePreferenceKey(key) ||
                        key.startsWith("home_page_name_") ||
                        key.startsWith("home_page_apps_")
                }
            if (!hasKnownKey) error("This is not an AS Theme Studio backup file")
            if (json.has("_as_theme_studio_backup_version") && json.optInt("_as_theme_studio_backup_version", -1) != 1) {
                error("Unsupported AS Theme Studio backup version")
            }
            if (json.has("theme") && json.get("theme") !is String) error("Invalid theme value in backup")
            if (json.has("home_page_count")) {
                val count = json.optInt("home_page_count", -1)
                if (count !in 1..8) error("Invalid home page count in backup")
            }
            if (json.has("current_home_page") && json.optInt("current_home_page", -1) !in 0..7) {
                error("Invalid current home page in backup")
            }
            if (json.has("folder_names") && json.get("folder_names") !is String) {
                error("Invalid folder list in backup")
            }
            if (json.has("widget_ids") && json.get("widget_ids") !is JSONArray) {
                error("Invalid widget list in backup")
            }
            // Validate every value before clearing existing preferences so malformed or
            // unsupported JSON cannot partially replace a working launcher configuration.
            val validationKeys = json.keys()
            while (validationKeys.hasNext()) {
                val key = validationKeys.next()
                when (val value = json.get(key)) {
                    is String, is Int, is Long, is Double, is Boolean -> Unit
                    is JSONArray -> {
                        for (index in 0 until value.length()) {
                            if (value.opt(index) !is String) {
                                error("Invalid list value for $key in backup")
                            }
                        }
                    }
                    else -> error("Unsupported value for $key in backup")
                }
            }
            // Validate the types of known preferences as well as the generic JSON shape.
            // SharedPreferences getters throw when a backup stores a value under the wrong type.
            val stringKeys = setOf("theme", "favourites_order", "folder_names", "selected_icon_pack",
                "clock_style", "clock_decoration", "clock_color", "icon_shape", "icon_style", "text_font_style",
                "status_panel_style", "status_character_style", "signal_bar_style",
                "wallpaper_icon_pack_id", "wallpaper_icon_pack_title", "wallpaper_icon_pack_category")
            val booleanKeys = setOf("has_custom_accent", "charging_pulse", "drawer_sort_descending",
                "show_drawer_app_labels", "show_home_app_labels", "widget_height_dp_migrated")
            val integerKeys = setOf("custom_accent", "current_home_page", "home_page_count",
                "drawer_columns", "drawer_icon_size", "drawer_label_size", "home_columns",
                "home_icon_size", "home_label_size", "wallpaper_opacity",
                "wallpaper_icon_frame_color", "wallpaper_icon_accent_color")
            val stringSetKeys = setOf("favourites", "wallpaper_favorites")
            val typedKeys = json.keys()
            while (typedKeys.hasNext()) {
                val key = typedKeys.next()
                if (key.startsWith("widget_") || key == "wallpaper_uri") continue
                val value = json.get(key)
                val validType = when {
                    key in stringKeys || key.startsWith("home_page_name_") ||
                        key.startsWith("home_page_apps_") || key.startsWith("folder_apps_") ->
                        value is String
                    key in booleanKeys -> value is Boolean
                    // Integer preferences are read with SharedPreferences.getInt().
                    // Accepting a JSON Long here would restore the wrong stored type and
                    // later make those getters throw ClassCastException.
                    key in integerKeys -> value is Int
                    key in stringSetKeys -> value is JSONArray &&
                        (0 until value.length()).all { value.opt(it) is String }
                    else -> true
                }
                if (!validType) error("Invalid value type for $key in backup")
            }
            if (json.has("home_page_count") && json.optInt("home_page_count", -1) !in 1..8) {
                error("Home page count must be between 1 and 8")
            }
            if (json.has("current_home_page") && json.optInt("current_home_page", -1) !in 0..7) {
                error("Current home page must be between 1 and 8")
            }
            if (json.has("wallpaper_opacity") && json.optInt("wallpaper_opacity", -1) !in 25..100) {
                error("Invalid wallpaper opacity in backup")
            }
            if (json.has("home_columns") && json.optInt("home_columns", -1) !in 3..6) {
                error("Invalid Home grid column count in backup")
            }
            if (json.has("drawer_columns") && json.optInt("drawer_columns", -1) !in 3..6) {
                error("Invalid app drawer column count in backup")
            }
            // Keep widget IDs and layout settings local to this Android installation.
            val localWidgetSettings = prefs.all.filterKeys { it.startsWith("widget_") }
            val editor = prefs.edit().clear()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                if (key.startsWith("widget_") || key == "wallpaper_uri") continue
                when (val value = json.get(key)) {
                    is String -> editor.putString(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Double -> editor.putFloat(key, value.toFloat())
                    is Boolean -> editor.putBoolean(key, value)
                    is JSONArray -> {
                        val values = mutableSetOf<String>()
                        for (i in 0 until value.length()) values.add(value.getString(i))
                        editor.putStringSet(key, values)
                    }
                }
            }
            localWidgetSettings.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toMutableSet())
                }
            }
            if (localWallpaperUri != null) editor.putString("wallpaper_uri", localWallpaperUri)
            editor.apply()
            migrateWidgetHeightsToDp()
            val restoredWidgetIds = widgetIds()
            val validWidgetIds = restoredWidgetIds.filter { rawId ->
                rawId.toIntOrNull()?.let { AppWidgetManager.getInstance(this).getAppWidgetInfo(it) != null } == true
            }.toMutableSet()
            (restoredWidgetIds - validWidgetIds).forEach { clearWidgetPreferences(it) }
            (previouslyHostedWidgetIds - validWidgetIds).forEach { rawId ->
                rawId.toIntOrNull()?.let { id -> runCatching { appWidgetHost.deleteAppWidgetId(id) } }
            }
            val validWidgetOrder = prefs.getString("widget_order", null)
                ?.split("|")?.filter { it in validWidgetIds }?.distinct().orEmpty()
            prefs.edit()
                .putStringSet("widget_ids", validWidgetIds)
                .putString("widget_order", validWidgetOrder.joinToString("|"))
                .apply()
            currentHomePage = prefs.getInt("current_home_page", 0).coerceIn(0, pageCount() - 1)
            prefs.edit().putInt("current_home_page", currentHomePage).apply()
            theme = themes.firstOrNull { it.name == prefs.getString("theme", defaultTheme.name) } ?: defaultTheme
            if (prefs.getBoolean("has_custom_accent", false)) {
                theme = theme.copy(accent = prefs.getInt("custom_accent", theme.accent), name = "Custom")
            }
            wallpaperUri = prefs.getString("wallpaper_uri", null)?.let { runCatching { Uri.parse(it) }.getOrNull() }
            showHome()
            Toast.makeText(this, "Backup restored. Local wallpaper and widgets were kept on this device.", Toast.LENGTH_LONG).show()
        }.onFailure {
            Toast.makeText(this, "Restore failed: " + (it.message ?: "invalid backup"), Toast.LENGTH_LONG).show()
        }
    }

    private fun folderNames(): MutableList<String> =
        prefs.getString("folder_names", "")?.split("|")?.filter { it.isNotBlank() }?.toMutableList()
            ?: mutableListOf()

    private fun folderKey(name: String): String {
        val encoded = java.util.Base64.getUrlEncoder().withoutPadding()
            .encodeToString(name.toByteArray(Charsets.UTF_8))
        return "folder_apps_v2_" + encoded
    }

    private fun folderApps(name: String): MutableList<String> {
        val stored = prefs.getString(folderKey(name), null)
            ?: prefs.getString("folder_apps_" + name.hashCode(), "")
        return stored?.split("|")?.filter { it.isNotBlank() }?.distinct()?.toMutableList() ?: mutableListOf()
    }

    private fun createFolderDialog() {
        val input = EditText(this).apply { hint = "Folder name (e.g. Games)" }
        AlertDialog.Builder(this)
            .setTitle("Create app folder")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Create") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isBlank() || name.contains("|")) {
                    Toast.makeText(this, "Enter a folder name without the | character", Toast.LENGTH_SHORT).show()
                } else if (folderNames().any { it.equals(name, true) }) {
                    Toast.makeText(this, "That folder already exists", Toast.LENGTH_SHORT).show()
                } else {
                    val names = folderNames()
                    names.add(name)
                    prefs.edit().putString("folder_names", names.joinToString("|")).apply()
                    showHome()
                }
            }.show()
    }

    private fun addFolderCards(parent: LinearLayout) {
        folderNames().forEach { name ->
            parent.addView(card("📁  $name", folderApps(name).size.toString() + " apps • Tap to open") {
                showFolder(name)
            })
            parent.addView(gap(8))
        }
    }

    private fun showFolder(name: String) {
        val root = pageRoot()
        root.addView(header(name))
        root.addView(gap(12))
        val packages = folderApps(name)
        var renderedApps = 0
        packages.forEach { packageName ->
            val info = runCatching { packageManager.getApplicationInfo(packageName, 0) }.getOrNull() ?: return@forEach
            val appName = runCatching { packageManager.getApplicationLabel(info).toString() }.getOrDefault("Installed app")
            root.addView(card(appName, "Tap to open • Long-press to remove from folder") {
                launchInstalledApp(packageName)
            }.apply {
                setOnLongClickListener {
                    val updated = folderApps(name).apply { remove(packageName) }
                    prefs.edit().putString(folderKey(name), updated.joinToString("|")).apply()
                    showFolder(name)
                    true
                }
            })
            root.addView(gap(8))
            renderedApps++
        }
        if (renderedApps == 0) {
            root.addView(label(
                if (packages.isEmpty()) "This folder is empty. Open All apps and long-press an app to add it."
                else "The saved apps are no longer available. Add installed apps from All apps.",
                13f, Color.LTGRAY
            ))
            root.addView(gap(8))
        }
        if (renderedApps != packages.size) {
            root.addView(card("Clean unavailable shortcuts", "Remove apps that are no longer installed from this folder") {
                val available = packages.filter { packageName ->
                    runCatching { packageManager.getApplicationInfo(packageName, 0) }.isSuccess
                }
                prefs.edit().putString(folderKey(name), available.joinToString("|")).apply()
                showFolder(name)
                Toast.makeText(this, "Unavailable shortcuts removed", Toast.LENGTH_SHORT).show()
            })
            root.addView(gap(8))
        }
        root.addView(card("Rename folder", "Change this folder's name without losing its apps") {
            val input = EditText(this).apply {
                setText(name)
                setSelection(text.length)
                hint = "New folder name"
            }
            AlertDialog.Builder(this)
                .setTitle("Rename folder")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save") { _, _ ->
                    val newName = input.text.toString().trim()
                    val names = folderNames()
                    if (newName.isBlank() || newName.contains("|")) {
                        Toast.makeText(this, "Enter a folder name without the | character", Toast.LENGTH_SHORT).show()
                    } else if (!newName.equals(name, true) && names.any { it.equals(newName, true) }) {
                        Toast.makeText(this, "That folder already exists", Toast.LENGTH_SHORT).show()
                    } else if (newName != name) {
                        val apps = folderApps(name)
                        names[names.indexOf(name)] = newName
                        prefs.edit()
                            .putString("folder_names", names.joinToString("|"))
                            .putString(folderKey(newName), apps.joinToString("|"))
                            .remove(folderKey(name))
                            .remove("folder_apps_" + name.hashCode())
                            .apply()
                        showFolder(newName)
                    }
                }.show()
        })
        root.addView(gap(8))
        root.addView(card("Delete folder", "Remove this folder and its grouping (apps stay installed)") {
            AlertDialog.Builder(this)
                .setTitle("Delete $name?")
                .setMessage("Apps will remain installed. Only the folder will be removed.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete") { _, _ ->
                    val names = folderNames().apply { remove(name) }
                    prefs.edit().putString("folder_names", names.joinToString("|")).remove(folderKey(name))
                        .remove("folder_apps_" + name.hashCode()).apply()
                    showHome()
                }.show()
        })
        setScrollablePage(root)
    }

    private fun showAppActions(packageName: String) {
        val isAdded = isFavourite(packageName)
        val folders = folderNames()
        val options = mutableListOf(if (isAdded) "Remove from favourites" else "Add to favourites")
        if (folders.isNotEmpty()) options.add("Add to folder")
        options.add("App info")
        AlertDialog.Builder(this)
            .setTitle("App options")
            .setItems(options.toTypedArray()) { _, which ->
                when (options[which]) {
                    "Add to favourites", "Remove from favourites" -> {
                        toggleFavourite(packageName)
                        Toast.makeText(this, if (isFavourite(packageName)) "Added to favourites" else "Removed from favourites", Toast.LENGTH_SHORT).show()
                    }
                    "Add to folder" -> showFolderPicker(packageName, folders)
                    "App info" -> {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + packageName))
                        runCatching { startActivity(intent) }
                            .onFailure { Toast.makeText(this, "App information is unavailable", Toast.LENGTH_SHORT).show() }
                    }
                }
            }.show()
    }

    private fun showFolderPicker(packageName: String, folders: List<String>) {
        AlertDialog.Builder(this)
            .setTitle("Choose a folder")
            .setItems(folders.toTypedArray()) { _, which ->
                val name = folders[which]
                val apps = folderApps(name)
                if (!apps.contains(packageName)) apps.add(packageName)
                prefs.edit().putString(folderKey(name), apps.joinToString("|")).apply()
                Toast.makeText(this, "Added to $name", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun widgetIds(): MutableSet<String> =
        prefs.getStringSet("widget_ids", emptySet())?.toMutableSet() ?: mutableSetOf()

    private fun orderedWidgetIds(): MutableList<String> {
        val valid = widgetIds()
        val saved = prefs.getString("widget_order", null)?.split("|")?.filter { it in valid }?.distinct()?.toMutableList()
            ?: mutableListOf()
        valid.forEach { if (it !in saved) saved.add(it) }
        return saved
    }

    private fun reorderWidgets(from: Int, to: Int) {
        val order = orderedWidgetIds()
        val fromIndex = order.indexOf(from.toString())
        val toIndex = order.indexOf(to.toString())
        if (fromIndex < 0 || toIndex < 0) return
        val moving = order.removeAt(fromIndex)
        order.add(toIndex, moving)
        prefs.edit().putString("widget_order", order.joinToString("|")).apply()
        showHome()
    }

    private fun moveWidgetToEnd(appWidgetId: Int) {
        val order = orderedWidgetIds()
        val key = appWidgetId.toString()
        if (key !in order) return
        order.remove(key)
        order.add(key)
        prefs.edit().putString("widget_order", order.joinToString("|")).apply()
        showHome()
    }

    private fun moveWidgetByOffset(appWidgetId: Int, offset: Int) {
        val order = orderedWidgetIds()
        val from = order.indexOf(appWidgetId.toString())
        if (from < 0) return
        val to = (from + offset).coerceIn(0, order.lastIndex)
        if (to == from) return
        val moving = order.removeAt(from)
        order.add(to, moving)
        prefs.edit().putString("widget_order", order.joinToString("|")).apply()
        showHome()
    }

    private fun pickWidget() {
        val appWidgetId = appWidgetHost.allocateAppWidgetId()
        pendingWidgetId = appWidgetId
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        try {
            startActivityForResult(intent, 411)
        } catch (_: Exception) {
            pendingWidgetId = -1
            runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
            Toast.makeText(this, "Widget picker is unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    private fun completeWidgetBinding(appWidgetId: Int) {
        val manager = AppWidgetManager.getInstance(this)
        val info = manager.getAppWidgetInfo(appWidgetId)
        if (info == null) {
            runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
            activeWidgetId = -1
            Toast.makeText(this, "The selected widget is no longer available", Toast.LENGTH_LONG).show()
            return
        }
        if (!manager.bindAppWidgetIdIfAllowed(appWidgetId, info.provider)) {
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, Bundle())
            }
            try {
                startActivityForResult(bindIntent, 412)
            } catch (_: Exception) {
                runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
                activeWidgetId = -1
                Toast.makeText(this, "Widget permission screen is unavailable", Toast.LENGTH_LONG).show()
            }
        } else {
            finishWidgetSetup(appWidgetId)
        }
    }

    private fun finishWidgetSetup(appWidgetId: Int) {
        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)
        val configure = info?.configure
        if (configure != null) {
            val intent = Intent().setComponent(configure).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            runCatching { startActivityForResult(intent, 413) }
                .onFailure {
                    runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
                    activeWidgetId = -1
                    Toast.makeText(this, "This widget's setup screen could not be opened. Please try another widget.", Toast.LENGTH_LONG).show()
                }
        } else {
            saveAndShowWidget(appWidgetId)
        }
    }

    private fun saveAndShowWidget(appWidgetId: Int) {
        val ids = widgetIds()
        ids.add(appWidgetId.toString())
        val order = orderedWidgetIds().apply { if (appWidgetId.toString() !in this) add(appWidgetId.toString()) }
        prefs.edit().putStringSet("widget_ids", ids).putString("widget_order", order.joinToString("|")).apply()
        activeWidgetId = -1
        showHome()
    }

    private fun clearWidgetPreferences(rawId: String) {
        prefs.edit()
            .remove("widget_height_$rawId")
            .remove("widget_width_$rawId")
            .remove("widget_alignment_$rawId")
            .remove("widget_x_$rawId")
            .remove("widget_y_$rawId")
            .remove("widget_alignment_before_position_$rawId")
            .apply()
    }
    private fun restoreWidgets() {
        if (!::appWidgetHost.isInitialized || !::widgetContainer.isInitialized) return
        val manager = AppWidgetManager.getInstance(this)
        val savedIds = widgetIds()
        val orderedIds = orderedWidgetIds()
        orderedIds.forEach { rawId ->
            val id = rawId.toIntOrNull()
            val info = id?.let { manager.getAppWidgetInfo(it) }
            if (id == null || info == null) {
                savedIds.remove(rawId)
                clearWidgetPreferences(rawId)
                id?.let { runCatching { appWidgetHost.deleteAppWidgetId(it) } }
                return@forEach
            }
            runCatching {
                val hostView = appWidgetHost.createView(this, id, info)
                hostView.setAppWidget(id, info)
                hostView.id = id
                hostView.setPadding(dp(8), dp(8), dp(8), dp(8))
                val wrapper = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = rounded(theme.panel)
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                }
                wrapper.setOnLongClickListener {
                    val clip = ClipData.newPlainText("widget_id", id.toString())
                    wrapper.startDragAndDrop(clip, View.DragShadowBuilder(wrapper), id.toString(), 0)
                    true
                }
                wrapper.setOnDragListener { _, event ->
                    when (event.action) {
                        android.view.DragEvent.ACTION_DRAG_STARTED -> event.clipDescription?.label == "widget_id"
                        android.view.DragEvent.ACTION_DROP -> {
                            if (event.clipDescription?.label == "widget_id") {
                                val from = (event.localState as? String)?.toIntOrNull()
                                if (from != null && from != id) reorderWidgets(from, id)
                            }
                            true
                        }
                        else -> true
                    }
                }
                val controls = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                controls.addView(label(info.loadLabel(packageManager).toString(), 12f, theme.accent, true),
                    LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                controls.addView(Button(this).apply {
                    text = "−"
                    contentDescription = "Decrease widget height"
                    minWidth = dp(40)
                    minHeight = dp(40)
                    setOnClickListener { resizeWidget(hostView, -40) }
                })
                controls.addView(Button(this).apply {
                    text = "+"
                    contentDescription = "Increase widget height"
                    minWidth = dp(40)
                    minHeight = dp(40)
                    setOnClickListener { resizeWidget(hostView, 40) }
                })
                controls.addView(Button(this).apply {
                    text = "↔"
                    contentDescription = "Change widget width"
                    setOnClickListener { cycleWidgetWidth(wrapper, id) }
                })
                controls.addView(Button(this).apply {
                    text = "⇤"
                    contentDescription = "Change widget alignment"
                    setOnClickListener { cycleWidgetAlignment(wrapper, id) }
                })
                controls.addView(Button(this).apply {
                    text = "↑"
                    contentDescription = "Move widget up"
                    setOnClickListener { moveWidgetByOffset(id, -1) }
                })
                controls.addView(Button(this).apply {
                    text = "↓"
                    contentDescription = "Move widget down in order"
                    setOnClickListener { moveWidgetByOffset(id, 1) }
                })
                controls.addView(Button(this).apply {
                    text = "←"
                    contentDescription = "Move widget left"
                    setOnClickListener { moveWidgetPosition(wrapper, id, -20, 0) }
                })
                controls.addView(Button(this).apply {
                    text = "→"
                    contentDescription = "Move widget right"
                    setOnClickListener { moveWidgetPosition(wrapper, id, 20, 0) }
                })
                controls.addView(Button(this).apply {
                    text = "＋Y"
                    contentDescription = "Move widget lower"
                    setOnClickListener { moveWidgetPosition(wrapper, id, 0, 20) }
                })
                controls.addView(Button(this).apply {
                    text = "－Y"
                    contentDescription = "Move widget higher"
                    setOnClickListener { moveWidgetPosition(wrapper, id, 0, -20) }
                })
                controls.addView(Button(this).apply {
                    text = "Reset"
                    contentDescription = "Reset widget position"
                    setOnClickListener {
                        val restoredAlignment = prefs.getInt("widget_alignment_before_position_$id", 1).coerceIn(0, 2)
                        prefs.edit()
                            .remove("widget_x_$id")
                            .remove("widget_y_$id")
                            .remove("widget_alignment_before_position_$id")
                            .putInt("widget_alignment_$id", restoredAlignment)
                            .apply()
                        val params = wrapper.layoutParams as? LinearLayout.LayoutParams
                        params?.marginStart = 0
                        params?.topMargin = dp(10)
                        params?.gravity = when (restoredAlignment) {
                            0 -> Gravity.START
                            2 -> Gravity.END
                            else -> Gravity.CENTER_HORIZONTAL
                        }
                        if (params != null) wrapper.layoutParams = params
                    }
                })
                controls.addView(Button(this).apply {
                    text = "Remove"
                    setOnClickListener { removeWidget(id) }
                })
                // Keep the full set of widget controls reachable on narrow phones.
                // A horizontal scroller avoids clipping the remove/reset/position actions.
                val controlScroller = HorizontalScrollView(this).apply {
                    isHorizontalScrollBarEnabled = false
                    isFillViewport = false
                    addView(controls, ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ))
                }
                wrapper.addView(controlScroller, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ))
                wrapper.addView(hostView, LinearLayout.LayoutParams(-1, widgetHeight(id)))
                val savedWidth = widgetWidthPx(id)
                val maxPositionX = ((resources.displayMetrics.widthPixels - dp(40) - savedWidth).coerceAtLeast(0) /
                    resources.displayMetrics.density).toInt()
                val safePositionX = widgetPositionX(id).coerceAtMost(maxPositionX)
                val safePositionY = widgetPositionY(id).coerceIn(0, 1200)
                if (safePositionX != widgetPositionX(id) || safePositionY != widgetPositionY(id)) {
                    prefs.edit().putInt("widget_x_$id", safePositionX).putInt("widget_y_$id", safePositionY).apply()
                }
                widgetContainer.addView(wrapper, LinearLayout.LayoutParams(savedWidth, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = dp(10)
                    marginStart = dp(safePositionX)
                    topMargin = dp(safePositionY)
                    gravity = if (safePositionX > 0 || safePositionY > 0) Gravity.START else when (widgetAlignment(id)) {
                        0 -> Gravity.START
                        2 -> Gravity.END
                        else -> Gravity.CENTER_HORIZONTAL
                    }
                })
            }.onFailure { error ->
                // A provider can temporarily fail while creating its RemoteViews.
                // Keep the valid host ID and layout preferences so a transient error
                // does not permanently remove the user's widget from the launcher.
                val fallback = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                    background = rounded(theme.panel)
                    addView(label(info.loadLabel(packageManager).toString(), 13f, theme.accent, true))
                    addView(gap(6))
                    addView(label("This widget is temporarily unavailable. Your widget settings are saved.", 12f, Color.LTGRAY))
                    addView(Button(this@MainActivity).apply {
                        text = "Try again"
                        setOnClickListener { showHome() }
                    })
                }
                val fallbackWidth = widgetWidthPx(id)
                val fallbackMaxX = ((resources.displayMetrics.widthPixels - dp(40) - fallbackWidth).coerceAtLeast(0) /
                    resources.displayMetrics.density).toInt()
                val fallbackX = widgetPositionX(id).coerceAtMost(fallbackMaxX)
                val fallbackY = widgetPositionY(id).coerceIn(0, 1200)
                widgetContainer.addView(fallback, LinearLayout.LayoutParams(
                    fallbackWidth, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(10)
                    marginStart = dp(fallbackX)
                    topMargin = dp(fallbackY)
                    gravity = if (fallbackX > 0 || fallbackY > 0) Gravity.START else when (widgetAlignment(id)) {
                        0 -> Gravity.START
                        2 -> Gravity.END
                        else -> Gravity.CENTER_HORIZONTAL
                    }
                })
            }
        }
        if (savedIds != widgetIds()) {
            val cleanOrder = orderedIds.filter { it in savedIds }
            prefs.edit().putStringSet("widget_ids", savedIds).putString("widget_order", cleanOrder.joinToString("|")).apply()
        }
    }

    private fun widgetWidthPercent(appWidgetId: Int): Int =
        prefs.getInt("widget_width_$appWidgetId", 100).coerceIn(60, 100)

    private fun widgetWidthPx(appWidgetId: Int): Int {
        val available = resources.displayMetrics.widthPixels - dp(40)
        return (available * widgetWidthPercent(appWidgetId) / 100f).toInt()
    }

    private fun cycleWidgetWidth(wrapper: View, appWidgetId: Int) {
        val current = widgetWidthPercent(appWidgetId)
        val next = when (current) {
            100 -> 85
            85 -> 70
            else -> 100
        }
        prefs.edit().putInt("widget_width_$appWidgetId", next).apply()
        val params = wrapper.layoutParams as? LinearLayout.LayoutParams ?: return
        params.width = widgetWidthPx(appWidgetId)
        val maxX = ((resources.displayMetrics.widthPixels - dp(40) - params.width).coerceAtLeast(0) /
            resources.displayMetrics.density).toInt()
        val hasManualPosition = widgetPositionX(appWidgetId) > 0 || widgetPositionY(appWidgetId) > 0
        val safeX = widgetPositionX(appWidgetId).coerceAtMost(maxX)
        prefs.edit().putInt("widget_x_$appWidgetId", safeX).apply()
        params.marginStart = dp(safeX)
        params.gravity = if (hasManualPosition) Gravity.START else when (widgetAlignment(appWidgetId)) {
            0 -> Gravity.START
            2 -> Gravity.END
            else -> Gravity.CENTER_HORIZONTAL
        }
        wrapper.layoutParams = params
    }

    private fun widgetAlignment(appWidgetId: Int): Int =
        prefs.getInt("widget_alignment_$appWidgetId", 1).coerceIn(0, 2)

    private fun cycleWidgetAlignment(wrapper: View, appWidgetId: Int) {
        val next = (widgetAlignment(appWidgetId) + 1) % 3
        // Manual offsets force START gravity during restore. Clear them when the user
        // explicitly chooses a new alignment so the selected alignment takes effect now
        // and remains effective after the launcher is reopened.
        prefs.edit()
            .remove("widget_x_$appWidgetId")
            .remove("widget_y_$appWidgetId")
            .remove("widget_alignment_before_position_$appWidgetId")
            .putInt("widget_alignment_$appWidgetId", next)
            .apply()
        val params = wrapper.layoutParams as? LinearLayout.LayoutParams ?: return
        params.marginStart = 0
        params.topMargin = dp(10)
        params.gravity = when (next) {
            0 -> Gravity.START
            2 -> Gravity.END
            else -> Gravity.CENTER_HORIZONTAL
        }
        wrapper.layoutParams = params
        Toast.makeText(this, when (next) {
            0 -> "Widget aligned left"
            2 -> "Widget aligned right"
            else -> "Widget centered"
        }, Toast.LENGTH_SHORT).show()
    }

    private fun widgetPositionX(appWidgetId: Int): Int =
        prefs.getInt("widget_x_$appWidgetId", 0).coerceAtLeast(0)

    private fun widgetPositionY(appWidgetId: Int): Int =
        prefs.getInt("widget_y_$appWidgetId", 0).coerceAtLeast(0)

    private fun moveWidgetPosition(wrapper: View, appWidgetId: Int, dx: Int, dy: Int) {
        val params = wrapper.layoutParams as? LinearLayout.LayoutParams ?: return
        val maxX = ((resources.displayMetrics.widthPixels - dp(40) - params.width).coerceAtLeast(0) /
            resources.displayMetrics.density).toInt()
        val nextX = (widgetPositionX(appWidgetId) + dx).coerceIn(0, maxX)
        val nextY = (widgetPositionY(appWidgetId) + dy).coerceIn(0, 1200)
        val editor = prefs.edit()
        if (!prefs.contains("widget_x_$appWidgetId") && !prefs.contains("widget_y_$appWidgetId")) {
            editor.putInt("widget_alignment_before_position_$appWidgetId", widgetAlignment(appWidgetId))
        }
        editor.putInt("widget_x_$appWidgetId", nextX)
            .putInt("widget_y_$appWidgetId", nextY)
            .putInt("widget_alignment_$appWidgetId", 0)
            .apply()
        params.gravity = Gravity.START
        params.marginStart = dp(nextX)
        params.topMargin = dp(nextY)
        wrapper.layoutParams = params
    }

    // Convert legacy pixel-based saved heights once; all current values are stored in dp.
    private fun migrateWidgetHeightsToDp() {
        if (prefs.getBoolean("widget_height_dp_migrated", false)) return
        val density = resources.displayMetrics.density.coerceAtLeast(0.1f)
        val editor = prefs.edit()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith("widget_height_") && key != "widget_height_dp_migrated" && value is Number) {
                val heightDp = (value.toFloat() / density).toInt().coerceIn(100, 520)
                editor.putInt(key, heightDp)
            }
        }
        editor.putBoolean("widget_height_dp_migrated", true).apply()
    }

    // Store widget height in dp so backups remain sensible across screen densities.
    private fun widgetHeight(appWidgetId: Int): Int =
        dp(prefs.getInt("widget_height_$appWidgetId", 180).coerceIn(100, 520))

    private fun resizeWidget(hostView: View, deltaDp: Int) {
        val id = hostView.id
        val params = hostView.layoutParams
        val currentPx = params?.height?.takeIf { it > 0 }
            ?: dp(prefs.getInt("widget_height_$id", 180).coerceIn(100, 520))
        val currentDp = (currentPx / resources.displayMetrics.density).toInt()
        val nextDp = (currentDp + deltaDp).coerceIn(100, 520)
        if (params != null) {
            params.height = dp(nextDp)
            hostView.layoutParams = params
        }
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, nextDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, nextDp)
        }
        runCatching { AppWidgetManager.getInstance(this).updateAppWidgetOptions(id, options) }
        prefs.edit().putInt("widget_height_$id", nextDp).apply()
    }

    private fun removeWidget(appWidgetId: Int) {
        val ids = widgetIds()
        ids.remove(appWidgetId.toString())
        val order = orderedWidgetIds().apply { remove(appWidgetId.toString()) }
        prefs.edit().putStringSet("widget_ids", ids).putString("widget_order", order.joinToString("|")).apply()
        clearWidgetPreferences(appWidgetId.toString())
        runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
            .onFailure {
                Toast.makeText(this, "Widget removed from the home screen, but Android could not release its ID.", Toast.LENGTH_LONG).show()
            }
        showHome()
    }

    private fun pageCount() = prefs.getInt("home_page_count", 1).coerceIn(1, 8)

    private fun favouritePackages(page: Int = currentHomePage): MutableSet<String> {
        val saved = prefs.getString("home_page_apps_$page", null)
        if (saved != null) return saved.split("|").filter { it.isNotBlank() }.toMutableSet()
        if (page == 0) {
            val ordered = prefs.getString("favourites_order", null)
                ?.split("|")?.filter { it.isNotBlank() }?.toMutableSet()
            return ordered ?: (prefs.getStringSet("favourites", emptySet())?.toMutableSet() ?: mutableSetOf())
        }
        return mutableSetOf()
    }

    private fun savePageFavourites(packages: Collection<String>, page: Int = currentHomePage) {
        prefs.edit().putString("home_page_apps_$page", packages.joinToString("|")).apply()
    }

    private fun addHomePageControls(parent: LinearLayout) {
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        controls.addView(Button(this).apply {
            text = "‹"
            isEnabled = currentHomePage > 0
            setOnClickListener { currentHomePage--; prefs.edit().putInt("current_home_page", currentHomePage).apply(); showHome() }
        })
        val pageName = prefs.getString("home_page_name_$currentHomePage", null)
            ?.takeIf { it.isNotBlank() } ?: "Page " + (currentHomePage + 1)
        controls.addView(label("  " + pageName + "  (" + (currentHomePage + 1) + "/" + pageCount() + ")  ", 13f, theme.accent, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        controls.addView(Button(this).apply {
            text = "✎"
            contentDescription = "Rename current home page"
            setOnClickListener { renameHomePageDialog() }
        })
        controls.addView(Button(this).apply {
            text = "›"
            isEnabled = currentHomePage < pageCount() - 1
            setOnClickListener { currentHomePage++; prefs.edit().putInt("current_home_page", currentHomePage).apply(); showHome() }
        })
        controls.addView(Button(this).apply {
            text = "+"
            isEnabled = pageCount() < 8
            contentDescription = "Add home page"
            setOnClickListener {
                val next = pageCount()
                prefs.edit().putInt("home_page_count", next + 1).putInt("current_home_page", next).apply()
                currentHomePage = next
                showHome()
            }
        })
        controls.addView(Button(this).apply {
            text = "−"
            isEnabled = pageCount() > 1
            contentDescription = "Delete current home page"
            setOnClickListener { confirmDeleteHomePage() }
        })
        parent.addView(controls)
    }

    private fun renameHomePageDialog() {
        val input = EditText(this).apply {
            setSingleLine(true)
            hint = "Enter page name"
            setText(prefs.getString("home_page_name_$currentHomePage", ""))
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle("Rename home page")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val name = input.text.toString().trim().take(24)
                prefs.edit().putString("home_page_name_$currentHomePage", name).apply()
                showHome()
            }
            .show()
    }

    private fun confirmDeleteHomePage() {
        if (pageCount() <= 1) return
        AlertDialog.Builder(this)
            .setTitle("Delete this home page?")
            .setMessage("The app shortcuts on this page will be removed from the home layout. Installed apps and folders will not be deleted.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                val oldCount = pageCount()
                // Page zero also has legacy favourite keys for upgrades from older builds.
                // Capture the page that will become page zero before shifting page records.
                val newFirstPageApps = if (currentHomePage == 0) {
                    prefs.getString("home_page_apps_1", null)
                        ?.split("|")?.filter { it.isNotBlank() }.orEmpty()
                } else null
                val editor = prefs.edit()
                for (page in currentHomePage until oldCount - 1) {
                    val next = prefs.getString("home_page_apps_" + (page + 1), null)
                    if (next == null) editor.remove("home_page_apps_$page")
                    else editor.putString("home_page_apps_$page", next)
                    val nextName = prefs.getString("home_page_name_" + (page + 1), null)
                    if (nextName == null) editor.remove("home_page_name_$page")
                    else editor.putString("home_page_name_$page", nextName)
                }
                editor.remove("home_page_apps_" + (oldCount - 1))
                    .remove("home_page_name_" + (oldCount - 1))
                    .putInt("home_page_count", oldCount - 1)
                    .apply()
                if (newFirstPageApps != null) {
                    prefs.edit()
                        .putString("favourites_order", newFirstPageApps.joinToString("|"))
                        .putStringSet("favourites", newFirstPageApps.toSet())
                        .apply()
                }
                currentHomePage = (currentHomePage - 1).coerceAtLeast(0)
                prefs.edit().putInt("current_home_page", currentHomePage).apply()
                showHome()
            }.show()
    }

    private fun moveFavouriteToEnd(packageName: String) {
        val ordered = favouritePackages().toMutableList()
        if (!ordered.remove(packageName)) return
        ordered.add(packageName)
        savePageFavourites(ordered)
        if (currentHomePage == 0) prefs.edit().putString("favourites_order", ordered.joinToString("|")).apply()
        showHome()
    }

    private fun reorderFavourite(from: String, to: String) {
        val ordered = favouritePackages().toMutableList()
        ordered.remove(from)
        val index = ordered.indexOf(to).coerceAtLeast(0)
        ordered.add(index, from)
        savePageFavourites(ordered)
        if (currentHomePage == 0) prefs.edit().putString("favourites_order", ordered.joinToString("|")).apply()
        showHome()
    }

    private fun isFavourite(packageName: String) = favouritePackages().contains(packageName)

    private fun toggleFavourite(packageName: String) {
        val current = favouritePackages()
        if (!current.add(packageName)) current.remove(packageName)
        savePageFavourites(current)
        if (currentHomePage == 0) {
            prefs.edit().putStringSet("favourites", current).putString("favourites_order", current.joinToString("|")).apply()
        }
    }

    private fun addFavouriteApps(parent: LinearLayout) {
        val favourites = favouritePackages().toList()
        if (favourites.isEmpty()) {
            parent.addView(label("Open All apps and long-press an app to add it here.", 12f, Color.LTGRAY))
            return
        }
        val grid = GridLayout(this).apply {
            columnCount = prefs.getInt("home_columns", 4).coerceIn(3, 6)
            setOnDragListener { _, event ->
                when (event.action) {
                    android.view.DragEvent.ACTION_DRAG_STARTED -> event.clipDescription?.label == "favourite_app"
                    android.view.DragEvent.ACTION_DROP -> {
                        if (event.clipDescription?.label == "favourite_app") {
                            val from = event.localState as? String
                            if (from != null) moveFavouriteToEnd(from)
                        }
                        true
                    }
                    else -> true
                }
            }
        }
        var renderedCount = 0
        favourites.forEach { packageName ->
            val info = runCatching { packageManager.getApplicationInfo(packageName, 0) }.getOrNull() ?: return@forEach
            val appName = runCatching { packageManager.getApplicationLabel(info).toString() }.getOrNull() ?: return@forEach
            val appIcon = runCatching { iconForPackage(info.packageName) }.getOrNull() ?: return@forEach
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(8), dp(4), dp(8))
                setOnClickListener {
                    launchInstalledApp(packageName)
                }
                setOnLongClickListener {
                    val clip = ClipData.newPlainText("favourite_app", packageName)
                    startDragAndDrop(clip, View.DragShadowBuilder(this), packageName, 0)
                    true
                }
                setOnDragListener { _, event ->
                    when (event.action) {
                        android.view.DragEvent.ACTION_DRAG_STARTED -> event.clipDescription?.label == "favourite_app"
                        android.view.DragEvent.ACTION_DROP -> {
                            if (event.clipDescription?.label == "favourite_app") {
                                val from = event.localState as? String
                                if (from != null && from != packageName) reorderFavourite(from, packageName)
                            }
                            true
                        }
                        else -> true
                    }
                }
            }
            val iconSize = prefs.getInt("home_icon_size", 48).coerceIn(40, 72)
            val icon = buildLauncherIconView(info, appIcon, iconSize, 5)
            item.addView(icon)
            if (prefs.getBoolean("show_home_app_labels", true)) {
                val name = label(appName, prefs.getInt("home_label_size", 10).toFloat())
                name.gravity = Gravity.CENTER
                name.maxLines = 2
                item.addView(name)
            }
            item.addView(Button(this).apply {
                text = "Remove"
                textSize = 9f
                minHeight = dp(28)
                setPadding(dp(5), 0, dp(5), 0)
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Remove app shortcut?")
                        .setMessage("This only removes the shortcut from this home page. The app stays installed.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Remove") { _, _ ->
                            val updated = favouritePackages().apply { remove(packageName) }
                            savePageFavourites(updated)
                            if (currentHomePage == 0) prefs.edit().putString("favourites_order", updated.joinToString("|")).putStringSet("favourites", updated).apply()
                            showHome()
                        }.show()
                }
            })
            grid.addView(item, GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            })
            renderedCount++
        }
        if (renderedCount == 0) {
            parent.addView(label("Saved shortcuts are no longer available. Clean them up or open All apps and add installed apps again.", 12f, Color.LTGRAY).apply {
                setPadding(dp(8), dp(12), dp(8), dp(12))
            })
        } else {
            parent.addView(grid)
        }
        // Uninstalled apps can remain in saved favourites. Offer a safe cleanup
        // without silently changing the user's home-screen layout.
        val unavailablePackages = favourites.filter { packageName ->
            runCatching { packageManager.getApplicationInfo(packageName, 0) }.isFailure
        }
        if (unavailablePackages.isNotEmpty()) {
            parent.addView(gap(6))
            parent.addView(card(
                "Clean unavailable shortcuts",
                "Remove ${unavailablePackages.size} app shortcut(s) that are no longer installed"
            ) {
                val available = favouritePackages().filter { packageName ->
                    runCatching { packageManager.getApplicationInfo(packageName, 0) }.isSuccess
                }
                savePageFavourites(available)
                if (currentHomePage == 0) {
                    prefs.edit()
                        .putString("favourites_order", available.joinToString("|"))
                        .putStringSet("favourites", available.toSet())
                        .apply()
                }
                showHome()
                Toast.makeText(this, "Unavailable shortcuts removed", Toast.LENGTH_SHORT).show()
            })
        }
    }

    private fun showDrawerSettings() {
        val root = pageRoot()
        root.addView(header("App drawer layout"))
        root.addView(gap(12))
        root.addView(label("Choose the number of app columns in the searchable All apps screen.", 13f, Color.LTGRAY))
        root.addView(gap(16))
        listOf(3, 4, 5, 6).forEach { count ->
            root.addView(card("$count columns", if (prefs.getInt("drawer_columns", 4) == count) "✓ Selected" else "Apply this app drawer grid") {
                prefs.edit().putInt("drawer_columns", count).apply()
                showDrawerSettings()
            })
            root.addView(gap(8))
        }
        root.addView(gap(12))
        root.addView(section("App icon size"))
        listOf(40 to "Small", 46 to "Medium", 56 to "Large", 64 to "Extra large").forEach { (size, title) ->
            root.addView(card(title, if (prefs.getInt("drawer_icon_size", 46) == size) "✓ Selected" else "Use $size dp icons") {
                prefs.edit().putInt("drawer_icon_size", size).apply()
                showDrawerSettings()
            })
            root.addView(gap(8))
        }
        val labelsShown = prefs.getBoolean("show_drawer_app_labels", true)
        root.addView(card(if (labelsShown) "Hide app names" else "Show app names",
            if (labelsShown) "Display icons only in All apps" else "Show names below app icons") {
            prefs.edit().putBoolean("show_drawer_app_labels", !labelsShown).apply()
            showDrawerSettings()
        })
        root.addView(gap(12))
        root.addView(section("App name text size"))
        listOf(9 to "Small", 10 to "Medium", 12 to "Large", 14 to "Extra large").forEach { (size, title) ->
            root.addView(card(title, if (prefs.getInt("drawer_label_size", 10) == size) "✓ Selected" else "Use $size sp text") {
                prefs.edit().putInt("drawer_label_size", size).apply()
                showDrawerSettings()
            })
            root.addView(gap(8))
        }
        root.addView(gap(8))
        val descending = prefs.getBoolean("drawer_sort_descending", false)
        root.addView(card(if (descending) "Sort Z–A" else "Sort A–Z", "Choose the app name order in All apps") {
            prefs.edit().putBoolean("drawer_sort_descending", !descending).apply()
            showDrawerSettings()
        })
        root.addView(gap(12))
        root.addView(card("Apply and return", "Save the app drawer layout") { showHome() })
        setScrollablePage(root)
    }

    private fun showLayoutSettings() {
        val root = pageRoot()
        root.addView(header("Home layout"))
        root.addView(gap(12))
        root.addView(label("Choose how your favourite apps appear on the home screen.", 13f, Color.LTGRAY))
        root.addView(gap(18))
        root.addView(section("Grid columns"))
        root.addView(gap(8))
        listOf(3, 4, 5, 6).forEach { count ->
            root.addView(card("$count columns", if (prefs.getInt("home_columns", 4) == count) "✓ Selected" else "Apply this grid") {
                prefs.edit().putInt("home_columns", count).apply()
                showLayoutSettings()
            })
            root.addView(gap(8))
        }
        root.addView(gap(12))
        root.addView(section("App icon size"))
        root.addView(gap(8))
        listOf(40 to "Small", 48 to "Medium", 56 to "Large", 64 to "Extra large").forEach { (size, name) ->
            root.addView(card(name, if (prefs.getInt("home_icon_size", 48) == size) "✓ Selected" else "Use $size dp icons") {
                prefs.edit().putInt("home_icon_size", size).apply()
                showLayoutSettings()
            })
            root.addView(gap(8))
        }
        root.addView(gap(12))
        val labelsVisible = prefs.getBoolean("show_home_app_labels", true)
        root.addView(card(
            if (labelsVisible) "Hide app names" else "Show app names",
            if (labelsVisible) "Show only app icons on the home screen" else "Display app names below home shortcuts"
        ) {
            prefs.edit().putBoolean("show_home_app_labels", !labelsVisible).apply()
            showLayoutSettings()
        })
        root.addView(gap(10))
        root.addView(section("App name text size"))
        listOf(9 to "Small", 10 to "Medium", 12 to "Large", 14 to "Extra large").forEach { (size, title) ->
            root.addView(card(title, if (prefs.getInt("home_label_size", 10) == size) "✓ Selected" else "Use $size sp text") {
                prefs.edit().putInt("home_label_size", size).apply()
                showLayoutSettings()
            })
            root.addView(gap(8))
        }
        root.addView(gap(6))
        root.addView(card("Apply and return", "Save layout preferences and refresh the home screen") { showHome() })
        setScrollablePage(root)
    }

    // Supports icon packs that publish the common Nova Launcher appfilter.xml format.
    // Unsupported packs safely fall back to the app's original Android icon.
    private fun iconPackCandidates(): List<Pair<String, String>> {
        val actions = listOf("com.novalauncher.THEME", "org.adw.launcher.THEMES")
        val found = linkedMapOf<String, String>()
        actions.forEach { action ->
            runCatching {
                packageManager.queryIntentActivities(Intent(action), PackageManager.MATCH_DEFAULT_ONLY)
                    .forEach { resolved ->
                        val appInfo = resolved.activityInfo.applicationInfo
                        found[appInfo.packageName] = packageManager.getApplicationLabel(appInfo).toString()
                    }
            }
        }
        return found.map { it.key to it.value }.sortedBy { it.second.lowercase() }
    }

    private fun loadIconPack(packageName: String) {
        if (loadedIconPackPackage == packageName) return
        val mapping = mutableMapOf<String, String>()
        runCatching {
            val packResources = packageManager.getResourcesForApplication(packageName)
            val xmlId = packResources.getIdentifier("appfilter", "xml", packageName)
            if (xmlId != 0) {
                val parser = packResources.getXml(xmlId)
                try {
                    var event = parser.eventType
                    while (event != XmlPullParser.END_DOCUMENT) {
                        if (event == XmlPullParser.START_TAG && parser.name == "item") {
                            val component = parser.getAttributeValue(null, "component").orEmpty()
                            val drawable = parser.getAttributeValue(null, "drawable").orEmpty()
                            val start = component.indexOf('{')
                            val slash = component.indexOf('/', start + 1)
                            if (start >= 0 && slash > start && drawable.isNotBlank()) {
                                val appPackage = component.substring(start + 1, slash)
                                mapping[appPackage] = drawable
                            }
                        }
                        event = parser.next()
                    }
                } finally {
                    parser.close()
                }
            }
        }
        iconPackMap = mapping
        loadedIconPackPackage = packageName
    }

    private fun iconForPackage(appPackage: String): Drawable? {
        val selectedPack = prefs.getString("selected_icon_pack", "").orEmpty()
        if (selectedPack.isNotBlank()) {
            loadIconPack(selectedPack)
            val drawableName = iconPackMap[appPackage]
            if (!drawableName.isNullOrBlank()) {
                val themed = runCatching {
                    val packResources = packageManager.getResourcesForApplication(selectedPack)
                    val resourceId = packResources.getIdentifier(drawableName, "drawable", selectedPack)
                    if (resourceId != 0) packResources.getDrawable(resourceId, null) else null
                }.getOrNull()
                if (themed != null) return themed
            }
        }
        return runCatching { packageManager.getApplicationIcon(appPackage) }.getOrNull()
    }

    private fun showIconDesignGallery() {
        val root = pageRoot()
        root.addView(header("Icon gallery"))
        root.addView(gap(6))
        root.addView(label("Explore coordinated icon looks for every style. Preview the frames before choosing one.", 13f, Color.LTGRAY))
        root.addView(gap(14))

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(20, 43, 82), Color.rgb(5, 13, 29))).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.rgb(232, 190, 91))
            }
        }
        hero.addView(label("✦  PREMIUM ICON COLLECTION  ✦", 11f, Color.rgb(255, 151, 220), true))
        hero.addView(gap(8))
        hero.addView(label("Every icon deserves a beautiful look.", 19f, Color.WHITE, true))
        hero.addView(label("Preview coordinated neon, pastel, anime, ghost and luxury icon styles before choosing your look.", 12f, Color.rgb(239, 218, 244)))
        root.addView(hero)
        root.addView(gap(14))

        // Show the exact wallpaper-linked pack identity saved by the last
        // applied wallpaper, alongside real installed apps using its palette.
        val savedPackTitle = prefs.getString("wallpaper_icon_pack_title", "").orEmpty()
        val savedPackCategory = prefs.getString("wallpaper_icon_pack_category", "").orEmpty()
        val savedPackId = prefs.getString("wallpaper_icon_pack_id", "").orEmpty()
        if (savedPackId.isNotBlank()) {
            val savedFrame = prefs.getInt("wallpaper_icon_frame_color", theme.panel)
            val savedAccent = prefs.getInt("wallpaper_icon_accent_color", theme.accent)
            val matchedCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(14), dp(14), dp(14))
                background = rounded(theme.panel, 18)
            }
            matchedCard.addView(label("CURRENT WALLPAPER MATCHING PACK", 10f, Color.rgb(232, 190, 91), true))
            matchedCard.addView(gap(5))
            matchedCard.addView(label(savedPackTitle.ifBlank { "Wallpaper theme" }, 17f, Color.WHITE, true))
            matchedCard.addView(label("Category: $savedPackCategory", 11f, Color.LTGRAY))
            matchedCard.addView(gap(10))
            val matchedApps = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            val previewPackages = favouritePackages(currentHomePage).take(4)
            previewPackages.forEach { packageName ->
                val app = runCatching { packageManager.getApplicationInfo(packageName, 0) }.getOrNull()
                if (app != null) {
                    matchedApps.addView(buildThemedPreviewApp(app, prefs.getString("icon_style", "glass").orEmpty(), 43, false, savedFrame, savedAccent, savedPackCategory),
                        LinearLayout.LayoutParams(0, dp(48), 1f))
                }
            }
            if (matchedApps.childCount == 0) {
                matchedCard.addView(label("Pin apps to your Home screen to preview their matching frames here.", 11f, Color.LTGRAY))
            } else {
                matchedCard.addView(matchedApps)
            }
            matchedCard.addView(gap(7))
            matchedCard.addView(label("Your installed app artwork stays original; the wallpaper-matched frame and colour are applied here.", 10f, Color.LTGRAY))
            root.addView(matchedCard)
            root.addView(gap(12))
        }

        val iconSamples = listOf(
            "☎" to "Phone", "✉" to "Mail", "◎" to "Camera", "♫" to "Music",
            "▶" to "Video", "⌖" to "Maps", "☼" to "Photos", "⚙" to "Settings",
            "▣" to "Calendar", "☁" to "Cloud", "♡" to "Health", "✦" to "Studio"
        )
        val styles = listOf(
            Triple("soft", "Kawaii pastel", Color.rgb(92, 48, 111)),
            Triple("neon", "Neon anime red", Color.rgb(65, 8, 25)),
            Triple("glass", "Ghost blue glow", Color.rgb(12, 37, 67)),
            Triple("gold", "Royal midnight gold", Color.rgb(58, 42, 17)),
            Triple("classic", "Clean modern", Color.rgb(39, 48, 72))
        )
        val selectedStyle = prefs.getString("icon_style", "classic") ?: "classic"
        val selectedShape = prefs.getString("icon_shape", "rounded") ?: "rounded"

        root.addView(section("CHOOSE YOUR ICON FRAME"))
        root.addView(gap(8))
        styles.forEach { (key, title, baseColor) ->
            val selected = selectedStyle == key
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
                background = rounded(theme.panel, 18)
            }
            val heading = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            heading.addView(label(title, 15f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
            heading.addView(label(if (selected) "✓ Selected" else "Preview style", 11f,
                if (selected) Color.rgb(232, 190, 91) else Color.LTGRAY, true))
            card.addView(heading)
            card.addView(gap(10))

            val grid = GridLayout(this).apply {
                columnCount = 4
                useDefaultMargins = false
            }
            iconSamples.forEach { (symbol, name) ->
                val cell = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(3), dp(6), dp(3), dp(6))
                }
                val iconFrame = TextView(this).apply {
                    text = symbol
                    textSize = 23f
                    gravity = Gravity.CENTER
                    setTextColor(when (key) {
                        "gold" -> Color.rgb(245, 211, 139)
                        "neon" -> Color.rgb(125, 220, 245)
                        "glass" -> Color.WHITE
                        else -> Color.rgb(238, 242, 250)
                    })
                    background = GradientDrawable().apply {
                        setColor(if (key == "glass") Color.argb(110, 170, 195, 225) else baseColor)
                        cornerRadius = when (selectedShape) {
                            "circle" -> dp(30).toFloat()
                            "square" -> dp(8).toFloat()
                            else -> dp(15).toFloat()
                        }
                        setStroke(dp(if (key == "neon" || key == "gold") 2 else 1),
                            when (key) {
                                "gold" -> Color.rgb(232, 190, 91)
                                "neon" -> Color.rgb(75, 190, 230)
                                "glass" -> Color.argb(190, 255, 255, 255)
                                else -> Color.rgb(112, 137, 170)
                            })
                    }
                }
                cell.addView(iconFrame, LinearLayout.LayoutParams(dp(54), dp(54)))
                cell.addView(gap(4))
                cell.addView(label(name, 9f, Color.LTGRAY))
                grid.addView(cell, GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(2), dp(2), dp(2), dp(4))
                })
            }
            card.addView(grid)
            card.addView(gap(8))
            card.addView(Button(this).apply {
                text = if (selected) "✓ Currently selected" else "Use this icon style"
                textSize = 12f
                setTextColor(Color.WHITE)
                background = rounded(if (key == "soft") Color.rgb(190, 75, 160) else if (key == "neon") Color.rgb(175, 28, 58) else if (key == "glass") Color.rgb(35, 117, 180) else if (key == "gold") Color.rgb(151, 112, 38) else Color.rgb(74, 79, 125), 14)
                setOnClickListener {
                    prefs.edit().putString("icon_style", key).apply()
                    loadedIconPackPackage = null
                    iconPackMap = emptyMap()
                    Toast.makeText(this@MainActivity, "$title preview style selected", Toast.LENGTH_SHORT).show()
                    showIconDesignGallery()
                }
            }, LinearLayout.LayoutParams(-1, dp(42)))
            root.addView(card)
            root.addView(gap(10))
        }


        root.addView(section("MATCHING CATEGORY ICON PACKS"))
        root.addView(gap(6))
        root.addView(label("Choose a coordinated emblem family. Your installed app icons keep their original artwork, with the selected pack frame and category emblem applied in AS Theme Studio.", 11f, Color.LTGRAY))
        root.addView(gap(8))
        val categoryPacks = listOf(
            "Boys" to "⚡", "Girls" to "✿", "Couple" to "♡", "Cars" to "◆", "Bikes" to "⚡",
            "Flowers" to "❀", "Nature" to "❋", "Ocean" to "≈", "Anime" to "✧", "Gaming" to "▣",
            "Ghost" to "☾", "Joker" to "♠", "Weapon" to "✦", "Army" to "★", "Mini Icons" to "♡"
        )
        val currentPackCategory = prefs.getString("wallpaper_icon_pack_category", "").orEmpty()
        categoryPacks.chunked(2).forEach { pair ->
            val packRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEach { (category, symbol) ->
                val hue = when (category) {
                    "Girls", "Flowers" -> 330f
                    "Couple" -> 345f
                    "Cars", "Weapon" -> 28f
                    "Bikes", "Boys", "Ghost", "Army" -> 215f
                    "Anime", "Joker" -> 350f
                    "Gaming", "Ocean", "Mini Icons" -> 190f
                    "Nature" -> 145f
                    else -> 45f
                }
                val accent = Color.HSVToColor(floatArrayOf(hue, 0.48f, 1f))
                val frame = Color.HSVToColor(210, floatArrayOf(hue, 0.62f, 0.22f))
                val selectedPack = currentPackCategory.equals(category, ignoreCase = true)
                val packCard = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(8), dp(10), dp(8), dp(10))
                    background = GradientDrawable().apply {
                        setColor(if (selectedPack) Color.rgb(26, 48, 75) else theme.panel)
                        cornerRadius = dp(15).toFloat()
                        setStroke(dp(if (selectedPack) 2 else 1), if (selectedPack) Color.rgb(232,190,91) else Color.rgb(55,75,102))
                    }
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        prefs.edit()
                            .putString("wallpaper_icon_pack_id", "category_pack_" + category.lowercase().replace(" ", "_"))
                            .putString("wallpaper_icon_pack_title", category + " Icon Pack")
                            .putString("wallpaper_icon_pack_category", category)
                            .putInt("wallpaper_icon_frame_color", frame)
                            .putInt("wallpaper_icon_accent_color", accent)
                            .apply()
                        loadedIconPackPackage = null
                        iconPackMap = emptyMap()
                        Toast.makeText(this@MainActivity, category + " matching icon pack selected", Toast.LENGTH_SHORT).show()
                        showIconDesignGallery()
                    }
                }
                packCard.addView(TextView(this).apply {
                    text = symbol
                    textSize = 29f
                    gravity = Gravity.CENTER
                    setTextColor(accent)
                    background = GradientDrawable().apply {
                        setColor(frame)
                        cornerRadius = dp(15).toFloat()
                        setStroke(dp(1), accent)
                    }
                }, LinearLayout.LayoutParams(dp(58), dp(58)))
                packCard.addView(gap(6))
                packCard.addView(label(category, 11f, Color.WHITE, true))
                packCard.addView(label(if (selectedPack) "✓ Selected" else "Select pack", 9f, if (selectedPack) Color.rgb(232,190,91) else Color.LTGRAY))
                val realAppPreview = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                }
                favouritePackages(currentHomePage).take(3).forEach { packageName ->
                    val app = runCatching { packageManager.getApplicationInfo(packageName, 0) }.getOrNull()
                    if (app != null) {
                        realAppPreview.addView(
                            buildThemedPreviewApp(app, selectedStyle, 25, false, frame, accent, category),
                            LinearLayout.LayoutParams(0, dp(30), 1f)
                        )
                    }
                }
                if (realAppPreview.childCount > 0) {
                    packCard.addView(gap(5))
                    packCard.addView(realAppPreview, LinearLayout.LayoutParams(-1, dp(30)))
                }
                packRow.addView(packCard, LinearLayout.LayoutParams(0, dp(150), 1f).apply {
                    marginEnd = dp(4); marginStart = dp(4)
                })
            }
            if (pair.size == 1) packRow.addView(View(this), LinearLayout.LayoutParams(0, dp(150), 1f))
            root.addView(packRow)
            root.addView(gap(7))
        }

        root.addView(section("ICON SHAPE"))
        root.addView(gap(8))
        val shapeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("rounded" to "Rounded", "circle" to "Circle", "square" to "Square").forEach { (key, title) ->
            shapeRow.addView(Button(this).apply {
                text = if (selectedShape == key) "✓ $title" else title
                textSize = 10f
                setTextColor(if (selectedShape == key) Color.rgb(8, 18, 36) else Color.WHITE)
                background = rounded(if (selectedShape == key) Color.rgb(232, 190, 91) else theme.panel, 14)
                setOnClickListener {
                    prefs.edit().putString("icon_shape", key).apply()
                    showIconDesignGallery()
                }
            }, LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                marginEnd = dp(4)
                marginStart = dp(4)
            })
        }
        root.addView(shapeRow)
        root.addView(gap(10))
        root.addView(card("Installed icon packs", "View compatible icon packs already installed on your phone. A supported launcher may be required to apply them system-wide.") {
            showIconPackSettings()
        })
        root.addView(gap(8))
        root.addView(card("Back to discover", "Return to AS Theme Studio") { showCustomize() })
        setScrollablePage(root)
    }

    private fun showIconPackSettings() {
        val root = pageRoot()
        root.addView(header("Icon styles"))
        root.addView(gap(6))
        root.addView(label("Give your app icons a fresh new look.", 13f, Color.LTGRAY))
        root.addView(gap(14))
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(18), dp(18), dp(18))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(24, 48, 88), Color.rgb(7, 18, 42))).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.rgb(232, 190, 91))
            }
        }
        hero.addView(label("◈  ✦  ◉  ▣", 28f, Color.rgb(232, 190, 91), true))
        hero.addView(gap(8))
        hero.addView(label("Icon packs made for your style", 20f, Color.WHITE, true))
        hero.addView(label("Compatible icon packs installed on your device are listed below.", 12f, Color.rgb(231, 221, 245)))
        root.addView(hero); root.addView(gap(16))
        val selected = prefs.getString("selected_icon_pack", "").orEmpty()
        root.addView(section("YOUR ICON PACKS")); root.addView(gap(8))
        val packs = iconPackCandidates()
        val original = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14)); background = rounded(theme.panel, 17)
            isClickable = true; isFocusable = true
            setOnClickListener {
                prefs.edit().remove("selected_icon_pack").apply()
                loadedIconPackPackage = null; iconPackMap = emptyMap()
                Toast.makeText(this@MainActivity, "Original icon style selected", Toast.LENGTH_SHORT).show()
                showIconPackSettings()
            }
        }
        original.addView(label("◉", 27f, Color.rgb(232, 190, 91), true))
        val originalText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        originalText.addView(label("Original app icons", 15f, Color.WHITE, true))
        originalText.addView(label(if (selected.isBlank()) "Currently selected" else "Use the phone’s original icons", 11f, Color.LTGRAY))
        original.addView(originalText, LinearLayout.LayoutParams(0, -2, 1f))
        original.addView(label(if (selected.isBlank()) "✓" else "Select", 12f, Color.rgb(255, 207, 122), true))
        root.addView(original); root.addView(gap(8))
        if (packs.isEmpty()) {
            root.addView(card("No compatible icon packs found", "Install an icon pack that supports Nova Launcher or ADW, then return here. Icon packs require a compatible launcher to change the icons on your Home screen.") {})
        } else {
            packs.forEach { (packageName, title) ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(12), dp(12), dp(12), dp(12)); background = rounded(theme.panel, 16)
                }
                val icon = ImageView(this).apply {
                    setImageDrawable(runCatching { packageManager.getApplicationIcon(packageName) }.getOrNull())
                    background = rounded(Color.rgb(48, 43, 80), 14)
                    layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply { marginEnd = dp(12) }
                }
                row.addView(icon)
                val textBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
                textBox.addView(label(title, 14f, Color.WHITE, true))
                textBox.addView(label(packageName, 10f, Color.LTGRAY))
                row.addView(textBox, LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(label(if (selected == packageName) "✓ Selected" else "Available", 11f, Color.rgb(232, 190, 91), true))
                row.setOnClickListener {
                    prefs.edit().putString("selected_icon_pack", packageName).apply()
                    loadedIconPackPackage = null; iconPackMap = emptyMap()
                    Toast.makeText(this, "Icon pack saved. A compatible launcher is needed to display it on your Home screen.", Toast.LENGTH_LONG).show()
                    showIconPackSettings()
                }
                row.isClickable = true; row.isFocusable = true
                root.addView(row); root.addView(gap(8))
            }
        }
        root.addView(gap(10))
        root.addView(card("Back to discover", "Return to AS Theme Studio") { showCustomize() })
        setContentView(root)
    }

    private fun buildLauncherIconView(app: ApplicationInfo, drawable: Drawable?, iconSize: Int, inset: Int): View {
        val layer = android.widget.FrameLayout(this)
        val icon = ImageView(this).apply {
            setImageDrawable(drawable ?: runCatching { packageManager.getApplicationIcon(app) }.getOrNull())
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = iconShapeBackground(app.packageName)
            setPadding(dp(inset), dp(inset), dp(inset), dp(inset))
            contentDescription = runCatching { packageManager.getApplicationLabel(app).toString() }.getOrDefault("App")
        }
        layer.addView(icon, android.widget.FrameLayout.LayoutParams(-1, -1))
        val category = prefs.getString("wallpaper_icon_pack_category", "").orEmpty()
        if (category.isNotBlank()) {
            val accent = prefs.getInt("wallpaper_icon_accent_color", theme.accent)
            val frame = prefs.getInt("wallpaper_icon_frame_color", theme.panel)
            val badge = TextView(this).apply {
                text = wallpaperPackMotif(category, app.packageName)
                textSize = if (iconSize >= 52) 9f else 7f
                gravity = Gravity.CENTER
                setTextColor(accent)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(frame)
                    setStroke(dp(1), accent)
                }
                contentDescription = category + " icon pack emblem"
            }
            val badgeSize = dp(if (iconSize >= 52) 17 else 14)
            layer.addView(badge, android.widget.FrameLayout.LayoutParams(badgeSize, badgeSize, Gravity.TOP or Gravity.END))
        }
        layer.layoutParams = LinearLayout.LayoutParams(dp(iconSize), dp(iconSize))
        return layer
    }

    private fun iconShapeBackground(packageName: String? = null): GradientDrawable {
        val shape = GradientDrawable()
        val style = prefs.getString("icon_style", "classic")
        val savedWallpaperFrame = if (prefs.contains("wallpaper_icon_frame_color"))
            prefs.getInt("wallpaper_icon_frame_color", theme.panel) else null
        val savedWallpaperAccent = if (prefs.contains("wallpaper_icon_accent_color"))
            prefs.getInt("wallpaper_icon_accent_color", theme.accent) else null
        val defaultFrame = savedWallpaperFrame ?: when (style) {
            "gold" -> Color.rgb(45, 39, 27)
            "neon" -> Color.rgb(20, 34, 52)
            "soft" -> Color.rgb(42, 49, 66)
            "glass" -> Color.argb(150, 225, 235, 255)
            else -> theme.panel
        }
        val defaultAccent = savedWallpaperAccent ?: when (style) {
            "gold" -> Color.rgb(220, 184, 96)
            "neon" -> Color.rgb(75, 190, 230)
            "soft" -> Color.rgb(100, 120, 150)
            "glass" -> Color.argb(180, 255, 255, 255)
            else -> theme.accent
        }
        val appColors = packageName?.let { wallpaperMatchedAppColors(it, defaultFrame, defaultAccent) }
        shape.setColor(appColors?.first ?: defaultFrame)
        shape.cornerRadius = when (prefs.getString("icon_shape", "rounded")) {
            "circle" -> dp(50).toFloat()
            "square" -> dp(8).toFloat()
            else -> dp(17).toFloat()
        }
        val strokeWidth = if (style == "neon") 2 else 1
        shape.setStroke(dp(strokeWidth), appColors?.second ?: defaultAccent)
        return shape
    }

    private fun showIconShapes() {
        val root = pageRoot()
        root.addView(header("App icon style"))
        root.addView(gap(12))
        root.addView(label("Choose the shape and visual frame used behind app icons in AS Theme Studio.", 13f, Color.LTGRAY))
        root.addView(gap(14))
        root.addView(section("Icon shape"))
        listOf("rounded" to "Rounded square", "circle" to "Circle", "square" to "Square").forEach { (key, title) ->
            root.addView(card(title, if (prefs.getString("icon_shape", "rounded") == key) "✓ Selected" else "Apply this shape") {
                prefs.edit().putString("icon_shape", key).apply()
                showIconShapes()
            })
            root.addView(gap(8))
        }
        root.addView(gap(8))
        root.addView(section("Icon visual style"))
        val styles = listOf(
            "classic" to "Classic",
            "soft" to "Soft panel",
            "gold" to "Midnight gold frame",
            "neon" to "Ocean neon frame",
            "glass" to "Glass look"
        )
        styles.forEach { (key, title) ->
            root.addView(card(title, if (prefs.getString("icon_style", "classic") == key) "✓ Selected" else "Preview this icon frame") {
                prefs.edit().putString("icon_style", key).apply()
                showIconShapes()
            })
            root.addView(gap(8))
        }
        root.addView(gap(10))
        root.addView(card("Apply and return", "Use the selected icon style on home and All apps") { showHome() })
        setScrollablePage(root)
    }

    private fun showCustomColors() {
        val root = pageRoot()
        root.addView(header("Create a color style"))
        root.addView(gap(12))
        root.addView(label("Choose an accent color for your current theme.", 13f, Color.LTGRAY))
        root.addView(gap(14))
        val colors = listOf(
            "Gold" to Color.rgb(220, 184, 96),
            "Ice Blue" to Color.rgb(90, 195, 245),
            "Rose" to Color.rgb(245, 125, 165),
            "Blossom Pink" to Color.rgb(255, 164, 196),
            "Lavender" to Color.rgb(198, 170, 255),
            "Peach" to Color.rgb(255, 190, 160),
            "Baby Blue" to Color.rgb(145, 205, 255),
            "Violet" to Color.rgb(175, 135, 245),
            "Mint" to Color.rgb(105, 220, 170),
            "White" to Color.WHITE
        )
        colors.forEach { (name, color) ->
            root.addView(card("●  $name", "Apply this accent to your selected theme") {
                theme = theme.copy(accent = color, name = "$name Custom")
                prefs.edit()
                    .putInt("custom_accent", color)
                    .putBoolean("has_custom_accent", true)
                    .apply()
                showHome()
                Toast.makeText(this, "$name accent applied", Toast.LENGTH_SHORT).show()
            })
            root.addView(gap(8))
        }
        setScrollablePage(root)
    }

    private fun openLiveWallpaperChooser() {
        try {
            startActivity(Intent("android.service.wallpaper.LIVE_WALLPAPER_CHOOSER"))
        } catch (_: Exception) {
            Toast.makeText(this, "Live wallpaper chooser is not available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun goToPhoneHome() {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Unable to open the phone home screen", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openHomeSettings() {
        try {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (_: Exception) {
                Toast.makeText(this, "Home settings are not available on this device", Toast.LENGTH_LONG).show()
            }
        }
    }
}
