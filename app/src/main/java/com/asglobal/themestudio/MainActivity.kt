package com.asglobal.themestudio

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    data class Theme(val name: String, val background: Int, val panel: Int, val accent: Int)

    private val themes = listOf(
        Theme("Midnight Gold", Color.rgb(7, 14, 30), Color.rgb(20, 34, 59), Color.rgb(220, 184, 96)),
        Theme("Ocean Blue", Color.rgb(5, 22, 43), Color.rgb(15, 48, 78), Color.rgb(75, 190, 230)),
        Theme("Emerald Night", Color.rgb(5, 27, 25), Color.rgb(15, 52, 46), Color.rgb(105, 210, 157))
    )
    private var theme = themes[0]
    private var wallpaperUri: Uri? = null
    private val prefs by lazy { getSharedPreferences("theme_studio", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedTheme = prefs.getString("theme", themes[0].name)
        theme = themes.firstOrNull { it.name == savedTheme } ?: themes[0]
        wallpaperUri = prefs.getString("wallpaper_uri", null)?.let {
            runCatching { Uri.parse(it) }.getOrNull()
        }
        showHome()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 18) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun label(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun gap(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun pageRoot(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(20), dp(20), dp(14))
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(theme.background, theme.panel, theme.background)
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

    private fun showHome() {
        val root = pageRoot()
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        content.addView(section("AS GLOBAL  •  THEME STUDIO"))
        content.addView(gap(14))
        content.addView(label("Make your phone\nyour own.", 31f, Color.WHITE, true))
        content.addView(gap(7))
        content.addView(label("A personal Android home experience", 14f, Color.LTGRAY))
        content.addView(gap(22))

        val preview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(22), dp(18), dp(22))
            background = rounded(theme.panel, 24)
        }
        val wallpaperPreview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = LinearLayout.LayoutParams(-1, dp(105))
            wallpaperUri?.let { runCatching { setImageURI(it) } }
        }
        if (wallpaperUri != null) preview.addView(wallpaperPreview)
        preview.addView(label("✦", 34f, theme.accent, true))
        preview.addView(gap(6))
        preview.addView(label(theme.name.uppercase(), 17f, theme.accent, true))
        preview.addView(label("Your selected home theme", 13f, Color.LTGRAY))
        content.addView(preview)
        content.addView(gap(22))
        content.addView(section("Personalize"))
        content.addView(gap(10))
        content.addView(card("🎨  Themes", "Choose a free color style for your phone") { showThemes() })
        content.addView(gap(10))
        content.addView(card("▧  Wallpaper", "Choose an image from your phone") { chooseWallpaper() })
        content.addView(gap(10))
        content.addView(card("▦  App icons & apps", "Search, browse and open installed apps") { showApps() })
        content.addView(gap(10))
        content.addView(card("⚙  Home screen settings", "Choose AS Theme Studio as your Home app") {
            openHomeSettings()
        })
        content.addView(gap(20))
        content.addView(section("Quick access"))
        content.addView(gap(10))
        content.addView(card("Open app drawer  →", "Find any app installed on this device") { showApps() })
        content.addView(gap(20))
        content.addView(label("AS Theme Studio  •  Version 1.1.0", 11f, Color.GRAY))

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        window.statusBarColor = theme.background
        window.navigationBarColor = theme.background
    }

    private fun showThemes() {
        val root = pageRoot()
        val header = header("Choose a theme")
        root.addView(header)
        root.addView(gap(14))
        root.addView(label("Select a style. Your choice is saved automatically.", 13f, Color.LTGRAY))
        root.addView(gap(16))
        themes.forEach { item ->
            val sample = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(15), dp(18), dp(15), dp(18))
                background = rounded(item.panel)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    theme = item
                    prefs.edit().putString("theme", item.name).apply()
                    showHome()
                    Toast.makeText(this@MainActivity, "${item.name} applied", Toast.LENGTH_SHORT).show()
                }
            }
            val dot = View(this).apply {
                background = rounded(item.accent, 30)
                layoutParams = LinearLayout.LayoutParams(dp(34), dp(34))
            }
            sample.addView(dot)
            val name = label("  ${item.name}", 16f, Color.WHITE, true)
            sample.addView(name, LinearLayout.LayoutParams(0, -2, 1f))
            sample.addView(label(if (theme.name == item.name) "✓ Selected" else "Apply  →", 12f, item.accent, true))
            root.addView(sample)
            root.addView(gap(10))
        }
        setContentView(root)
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
        if (requestCode == 410 && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                wallpaperUri = uri
                runCatching {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                prefs.edit().putString("wallpaper_uri", uri.toString()).apply()
                showHome()
                Toast.makeText(this, "Wallpaper preview saved", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showApps() {
        val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }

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
        root.addView(gap(10))
        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply { columnCount = 4 }
        val visibleApps = apps.toMutableList()

        fun render(filter: String) {
            grid.removeAllViews()
            visibleApps.filter {
                packageManager.getApplicationLabel(it).toString().contains(filter, true)
            }.forEach { app ->
                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(4), dp(10), dp(4), dp(10))
                    isClickable = true
                    setOnClickListener {
                        packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) }
                    }
                }
                val icon = ImageView(this).apply {
                    setImageDrawable(packageManager.getApplicationIcon(app))
                    layoutParams = LinearLayout.LayoutParams(dp(46), dp(46))
                }
                item.addView(icon)
                val appName = label(packageManager.getApplicationLabel(app).toString(), 10f)
                appName.gravity = Gravity.CENTER
                appName.maxLines = 2
                item.addView(appName)
                grid.addView(item, GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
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

    private fun openHomeSettings() {
        try {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }
}
