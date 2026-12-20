package com.asglobal.themestudio

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val navy = Color.rgb(8, 15, 32)
    private val panel = Color.rgb(18, 31, 57)
    private val gold = Color.rgb(216, 180, 90)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        showHome()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 18) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun label(value: String, size: Float, color: Int = white, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

    private fun gap(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun card(title: String, subtitle: String, action: () -> Unit): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(panel)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            addView(label(title, 16f, white, true))
            addView(gap(5))
            addView(label(subtitle, 12f, Color.LTGRAY))
        }
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(16))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(7, 14, 30), Color.rgb(16, 37, 72), Color.rgb(8, 15, 32))
            )
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        content.addView(label("AS GLOBAL  •  THEME STUDIO", 12f, gold, true))
        content.addView(gap(14))
        content.addView(label("Make your phone\nyour own.", 31f, white, true))
        content.addView(gap(8))
        content.addView(label("Your personal Android home experience", 14f, Color.LTGRAY))
        content.addView(gap(24))

        val preview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(24), dp(18), dp(24))
            background = rounded(panel, 24)
        }
        preview.addView(label("✦", 36f, gold, true))
        preview.addView(gap(8))
        preview.addView(label("MIDNIGHT GOLD", 17f, gold, true))
        preview.addView(label("A clean, elegant home screen", 13f, Color.LTGRAY))
        content.addView(preview)
        content.addView(gap(22))
        content.addView(label("PERSONALIZE", 12f, gold, true))
        content.addView(gap(10))

        content.addView(card("▧  Wallpapers", "Choose a wallpaper for your phone") {
            openWallpaperPicker()
        })
        content.addView(gap(10))
        content.addView(card("▦  App icons", "Browse and open apps installed on your device") {
            showApps()
        })
        content.addView(gap(10))
        content.addView(card("⚙  Home settings", "Manage Android home screen preferences") {
            try { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        })
        content.addView(gap(20))
        content.addView(label("YOUR APPS", 12f, gold, true))
        content.addView(gap(10))
        content.addView(card("Open app drawer  →", "Browse all apps installed on this device") {
            showApps()
        })
        content.addView(gap(22))
        content.addView(label("AS Theme Studio • Version 1.0.0", 11f, Color.GRAY))

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun openWallpaperPicker() {
        try {
            startActivity(Intent(Intent.ACTION_SET_WALLPAPER))
        } catch (_: Exception) {
            Toast.makeText(this, "Wallpaper settings are unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showApps() {
        val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(12))
            setBackgroundColor(navy)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = Button(this).apply {
            text = "←"
            setTextColor(gold)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { showHome() }
        }
        header.addView(back)
        header.addView(label("  All apps", 23f, white, true))
        root.addView(header)

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply { columnCount = 4 }
        apps.forEach { app ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(10), dp(4), dp(10))
                setOnClickListener {
                    packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) }
                }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(packageManager.getApplicationIcon(app))
                layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            }
            item.addView(icon)
            val appName = label(packageManager.getApplicationLabel(app).toString(), 11f, white)
            appName.gravity = Gravity.CENTER
            appName.maxLines = 2
            item.addView(appName)
            grid.addView(item, GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            })
        }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }
}
