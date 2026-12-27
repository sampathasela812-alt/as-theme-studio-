package com.asglobal.themestudio

import android.service.wallpaper.WallpaperService
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.SurfaceHolder
import kotlin.math.sin

class ASLiveWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = StarfieldEngine()

    private inner class StarfieldEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var backgroundShader: Shader? = null
        private var shaderWidth = 0f
        private var shaderHeight = 0f
        private var visible = false
        private var surfaceReady = false
        private val startedAt = SystemClock.uptimeMillis()
        private val stars = listOf(
            Star(0.08f, 0.12f, 1.5f, 0.7f), Star(0.22f, 0.28f, 2.0f, 1.1f),
            Star(0.37f, 0.10f, 1.2f, 0.8f), Star(0.51f, 0.34f, 1.8f, 1.0f),
            Star(0.68f, 0.16f, 1.4f, 0.9f), Star(0.84f, 0.30f, 2.1f, 0.7f),
            Star(0.93f, 0.08f, 1.3f, 1.2f), Star(0.14f, 0.56f, 1.7f, 0.8f),
            Star(0.31f, 0.72f, 1.3f, 1.1f), Star(0.48f, 0.61f, 2.0f, 0.7f),
            Star(0.63f, 0.82f, 1.5f, 1.0f), Star(0.78f, 0.64f, 1.8f, 0.8f),
            Star(0.91f, 0.88f, 1.4f, 1.1f), Star(0.05f, 0.91f, 1.2f, 0.9f)
        )

        // A 15 fps animation keeps the starfield gentle while reducing continuous GPU wakeups.\n        private val drawFrame = object : Runnable {
            override fun run() {
                if (!visible || !surfaceReady) return
                drawWallpaper()
                handler.removeCallbacks(this)
                handler.postDelayed(this, 66L)
            }
        }

        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            handler.removeCallbacks(drawFrame)
            if (visible && surfaceReady) handler.post(drawFrame)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceReady = width > 0 && height > 0
            backgroundShader = null
            shaderWidth = 0f
            shaderHeight = 0f
            handler.removeCallbacks(drawFrame)
            if (visible && surfaceReady) handler.post(drawFrame)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            surfaceReady = false
            backgroundShader = null
            handler.removeCallbacks(drawFrame)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            visible = false
            surfaceReady = false
            backgroundShader = null
            handler.removeCallbacks(drawFrame)
            super.onDestroy()
        }

        private fun drawWallpaper() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val width = canvas.width.toFloat()
                    val height = canvas.height.toFloat()
                    if (backgroundShader == null || shaderWidth != width || shaderHeight != height) {
                        backgroundShader = LinearGradient(
                            0f, 0f, width, height,
                            intArrayOf(0xFF07152E.toInt(), 0xFF14264A.toInt(), 0xFF080F20.toInt()),
                            null, Shader.TileMode.CLAMP
                        )
                        shaderWidth = width
                        shaderHeight = height
                    }
                    paint.shader = backgroundShader
                    paint.alpha = 255
                    canvas.drawRect(0f, 0f, width, height, paint)
                    paint.shader = null
                    val elapsed = (SystemClock.uptimeMillis() - startedAt) / 1000f
                    stars.forEachIndexed { index, star ->
                        val pulse = (0.55f + 0.45f * sin(elapsed * star.speed + index)).coerceIn(0.12f, 1f)
                        paint.color = 0xFFFFE6A6.toInt()
                        paint.alpha = (pulse * 230).toInt()
                        val drift = (sin(elapsed * 0.12f + index) * 5f)
                        canvas.drawCircle(width * star.x + drift, height * star.y, star.radius, paint)
                    }
                    paint.alpha = 255
                }
            } catch (_: RuntimeException) {
                // Android may revoke the wallpaper surface while switching screens.
            } finally {
                val lockedCanvas = canvas
                if (lockedCanvas != null) {
                    runCatching { holder.unlockCanvasAndPost(lockedCanvas) }
                }
            }
        }
    }

    private data class Star(val x: Float, val y: Float, val radius: Float, val speed: Float)
}
