package com.asglobal.themestudio

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import kotlin.math.max
import kotlin.math.sin

/** Live wallpaper using the selected gallery image with a subtle animated accent. */
class ASLiveWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = ThemeEngine()

    private inner class ThemeEngine : Engine() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val handler = Handler(Looper.getMainLooper())
        private var ready = false
        private var visible = false
        private var width = 0
        private var height = 0
        private var bitmap: Bitmap? = null
        private var shader: Shader? = null
        private var accent = Color.rgb(232, 190, 91)
        private var startedAt = SystemClock.uptimeMillis()
        private val wallpaperPrefs: SharedPreferences by lazy {
            getSharedPreferences("theme_studio", MODE_PRIVATE)
        }
        private val wallpaperPreferenceListener =
            SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == "selected_wallpaper_title" || key == "selected_wallpaper_category") {
                    handler.post {
                        if (ready) {
                            loadSelectedWallpaper()
                            drawFrame()
                        }
                    }
                }
            }

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            wallpaperPrefs.registerOnSharedPreferenceChangeListener(wallpaperPreferenceListener)
        }

        private val stars = listOf(
            Star(.08f,.12f,1.5f), Star(.22f,.28f,2f), Star(.37f,.10f,1.2f),
            Star(.51f,.34f,1.8f), Star(.68f,.16f,1.4f), Star(.84f,.30f,2.1f),
            Star(.93f,.08f,1.3f), Star(.14f,.56f,1.7f), Star(.31f,.72f,1.3f),
            Star(.48f,.61f,2f), Star(.63f,.82f,1.5f), Star(.78f,.64f,1.8f),
            Star(.91f,.88f,1.4f), Star(.05f,.91f,1.2f)
        )
        private val frame = object : Runnable {
            override fun run() {
                if (!visible || !ready) return
                drawFrame()
                handler.postDelayed(this, 100L)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, w: Int, h: Int) {
            super.onSurfaceChanged(holder, format, w, h)
            width = w; height = h; ready = w > 0 && h > 0
            loadSelectedWallpaper()
            if (visible && ready) startFrames() else drawFrame()
        }

        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            if (visible && ready) startFrames() else stopFrames()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            ready = false
            stopFrames()
            releaseBitmap()
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            wallpaperPrefs.unregisterOnSharedPreferenceChangeListener(wallpaperPreferenceListener)
            stopFrames()
            releaseBitmap()
            shader = null
            super.onDestroy()
        }

        private fun startFrames() {
            handler.removeCallbacks(frame)
            startedAt = SystemClock.uptimeMillis()
            handler.post(frame)
        }

        private fun stopFrames() { handler.removeCallbacks(frame) }

        private fun loadSelectedWallpaper() {
            releaseBitmap()
            val title = wallpaperPrefs.getString("selected_wallpaper_title", null)?.trim().orEmpty()
            val category = wallpaperPrefs.getString("selected_wallpaper_category", "").orEmpty().lowercase()
            accent = when {
                listOf("flower","anime","cute","couple").any { category.contains(it) } -> Color.rgb(255,135,198)
                listOf("car","bike","ocean","cyber").any { category.contains(it) } -> Color.rgb(90,205,245)
                listOf("nature","animal").any { category.contains(it) } -> Color.rgb(145,220,150)
                listOf("joker","luxury","card").any { category.contains(it) } -> Color.rgb(235,195,105)
                else -> Color.rgb(165,155,255)
            }
            if (title.isBlank()) return
            val safe = title.lowercase().replace(Regex("[^a-z0-9]+"), "_")
            val folder = getExternalFilesDir("wallpapers") ?: filesDir
            val file = java.io.File(folder, "wallpaper_$safe.jpg")
            if (!file.isFile || file.length() < 1024L) return
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return
            val targetW = max(width, 480); val targetH = max(height, 800)
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= targetW &&
                bounds.outHeight / (sample * 2) >= targetH) sample *= 2
            bitmap = runCatching {
                BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.RGB_565
                })
            }.getOrNull()
            shader = null
        }

        private fun releaseBitmap() {
            bitmap?.let { if (!it.isRecycled) it.recycle() }
            bitmap = null
        }

        private fun drawFrame() {
            if (!ready) return
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val w = canvas.width.toFloat(); val h = canvas.height.toFloat()
                    val image = bitmap
                    if (image != null && !image.isRecycled) {
                        val srcRatio = image.width.toFloat() / image.height
                        val dstRatio = w / h
                        val src = if (srcRatio > dstRatio) {
                            val cropW = image.height * dstRatio
                            val left = (image.width - cropW) / 2f
                            RectF(left, 0f, left + cropW, image.height.toFloat())
                        } else {
                            val cropH = image.width / dstRatio
                            val top = (image.height - cropH) / 2f
                            RectF(0f, top, image.width.toFloat(), top + cropH)
                        }
                        paint.shader = null; paint.alpha = 255
                        canvas.drawBitmap(image, src, RectF(0f, 0f, w, h), paint)
                        paint.color = accent; paint.alpha = 12
                        canvas.drawRect(0f, 0f, w, h, paint)
                    } else {
                        if (shader == null) shader = LinearGradient(
                            0f,0f,w,h,
                            intArrayOf(0xFF07152E.toInt(),0xFF14264A.toInt(),0xFF080F20.toInt()),
                            null,Shader.TileMode.CLAMP
                        )
                        paint.shader = shader; paint.alpha = 255
                        canvas.drawRect(0f,0f,w,h,paint)
                        paint.shader = null
                    }
                    val t = (SystemClock.uptimeMillis() - startedAt) / 1000f
                    stars.forEachIndexed { index, star ->
                        val pulse = .48f + .42f * (1f + sin(t * 1.1f + index)) / 2f
                        val drift = sin(t * .2f + index * .7f) * 3f
                        paint.color = accent
                        paint.alpha = (pulse * 150).toInt().coerceIn(45,180)
                        canvas.drawCircle(w * star.x + drift, h * star.y, star.radius * pulse, paint)
                    }
                    paint.alpha = 255; paint.shader = null
                }
            } catch (_: RuntimeException) {
                // Android may revoke the surface during wallpaper transitions.
            } finally {
                canvas?.let { runCatching { holder.unlockCanvasAndPost(it) } }
            }
        }
    }

    private data class Star(val x: Float, val y: Float, val radius: Float)
}