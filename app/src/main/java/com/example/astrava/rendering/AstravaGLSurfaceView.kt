package com.example.astrava.rendering

import android.app.ActivityManager
import android.content.Context
import android.graphics.PixelFormat
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.astrava.game.engine.GameEngine
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLDisplay

private class OpaqueEglConfigChooser : GLSurfaceView.EGLConfigChooser {
    override fun chooseConfig(egl: EGL10, display: EGLDisplay): EGLConfig {
        val es3Bit = 0x0040 // EGL_OPENGL_ES3_BIT_KHR
        val es2Bit = 0x0004 // EGL_OPENGL_ES2_BIT
        val candidates = arrayOf(
            // Preferred: fast opaque RGB_888 + 16-bit depth, no alpha blending overhead
            intArrayOf(
                EGL10.EGL_SURFACE_TYPE, EGL10.EGL_WINDOW_BIT,
                EGL10.EGL_RED_SIZE, 8,
                EGL10.EGL_GREEN_SIZE, 8,
                EGL10.EGL_BLUE_SIZE, 8,
                EGL10.EGL_ALPHA_SIZE, 0,
                EGL10.EGL_DEPTH_SIZE, 16,
                EGL10.EGL_STENCIL_SIZE, 0,
                EGL10.EGL_RENDERABLE_TYPE, es3Bit,
                EGL10.EGL_NONE
            ),
            // Fallback 1: opaque RGB_888 + 16-bit depth ES2/ES3
            intArrayOf(
                EGL10.EGL_SURFACE_TYPE, EGL10.EGL_WINDOW_BIT,
                EGL10.EGL_RED_SIZE, 8,
                EGL10.EGL_GREEN_SIZE, 8,
                EGL10.EGL_BLUE_SIZE, 8,
                EGL10.EGL_ALPHA_SIZE, 0,
                EGL10.EGL_DEPTH_SIZE, 16,
                EGL10.EGL_STENCIL_SIZE, 0,
                EGL10.EGL_RENDERABLE_TYPE, es2Bit,
                EGL10.EGL_NONE
            ),
            // Fallback 2: any 16-bit depth config supported by device/emulator
            intArrayOf(
                EGL10.EGL_SURFACE_TYPE, EGL10.EGL_WINDOW_BIT,
                EGL10.EGL_DEPTH_SIZE, 16,
                EGL10.EGL_RENDERABLE_TYPE, es2Bit,
                EGL10.EGL_NONE
            )
        )
        val numConfig = IntArray(1)
        val configs = arrayOfNulls<EGLConfig>(1)
        for (spec in candidates) {
            if (egl.eglChooseConfig(display, spec, configs, 1, numConfig) && numConfig[0] > 0) {
                configs[0]?.let { return it }
            }
        }
        throw IllegalStateException("No compatible OpenGL ES EGLConfig found.")
    }
}

private class AstravaGLView(
    context: Context,
    private val engine: GameEngine,
    onGlError: (String) -> Unit
) : GLSurfaceView(context) {
    val astravaRenderer: AstravaRenderer
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var dragging = false
    private var glPaused = false

    init {
        holder.setFormat(PixelFormat.OPAQUE)
        setEGLContextClientVersion(3)
        setEGLConfigChooser(OpaqueEglConfigChooser())
        preserveEGLContextOnPause = true
        astravaRenderer = AstravaRenderer(engine = engine, onGlError = onGlError)
        setRenderer(astravaRenderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun safeResume() {
        if (glPaused) {
            glPaused = false
            super.onResume()
        }
    }

    fun safePause() {
        if (!glPaused) {
            glPaused = true
            super.onPause()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchX = event.x
                lastTouchY = event.y
                dragging = true
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (dragging) {
                    val dx = event.x - lastTouchX
                    val dy = event.y - lastTouchY
                    lastTouchX = event.x
                    lastTouchY = event.y
                    engine.addCameraDrag(dx, dy)
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                dragging = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}

@Composable
fun AstravaGLSurface(
    engine: GameEngine,
    onGlError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val supportsGles3 = remember(context) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        (am?.deviceConfigurationInfo?.reqGlEsVersion ?: 0) >= 0x00020000
    }

    if (!supportsGles3) {
        DisposableEffect(Unit) {
            onGlError("This device does not support OpenGL ES 3.0 rendering.")
            onDispose { }
        }
        return
    }

    // Let Compose commit its initial window frame before attaching the SurfaceView child
    // so SurfaceSyncGroup never stalls waiting on cold EGL/GLSL initialization.
    var glMounted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        withFrameNanos { }
        glMounted = true
    }
    if (!glMounted) return

    val glView = remember(context, engine) {
        AstravaGLView(context, engine, onGlError)
    }

    DisposableEffect(lifecycleOwner, glView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.safeResume()
                Lifecycle.Event.ON_PAUSE -> glView.safePause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            glView.safePause()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glView.queueEvent { glView.astravaRenderer.release() }
        }
    }

    AndroidView(
        factory = { glView },
        modifier = modifier
    )
}
