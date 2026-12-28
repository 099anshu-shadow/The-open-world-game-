package com.example.astrava.systems.performance

import com.example.astrava.data.models.GraphicsQuality

class PerformanceManager {
    private var frameAccumMs = 0f
    private var frameCount = 0
    @Volatile var currentFps: Int = 60
        private set
    @Volatile var adaptiveParticleScale: Float = 1.0f
        private set
    @Volatile var targetQuality: GraphicsQuality = GraphicsQuality.HIGH

    // Live renderer diagnostic telemetry (read by optional Settings perf overlay)
    @Volatile var lastDrawCalls: Int = 0
    @Volatile var lastCulledObjects: Int = 0
    @Volatile var lastParticleCount: Int = 0
    @Volatile var lastFrameCpuMs: Float = 0f

    fun recordFrame(dtSec: Float) {
        if (dtSec <= 0f || dtSec > 1f) return
        frameAccumMs += dtSec * 1000f
        frameCount++
        if (frameAccumMs >= 650f) {
            currentFps = ((frameCount * 1000f) / frameAccumMs).toInt().coerceIn(1, 120)
            frameAccumMs = 0f
            frameCount = 0
            adaptiveParticleScale = when {
                targetQuality == GraphicsQuality.LOW -> 0.45f
                currentFps < 26 -> 0.48f
                currentFps < 40 -> 0.72f
                else -> targetQuality.particleMultiplier
            }
        }
    }

    fun recordRenderStats(drawCalls: Int, culledObjects: Int, particleCount: Int, cpuMs: Float) {
        lastDrawCalls = drawCalls
        lastCulledObjects = culledObjects
        lastParticleCount = particleCount
        lastFrameCpuMs = cpuMs
    }
}
