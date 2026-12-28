package com.example.astrava.game.world

import com.example.astrava.data.config.GameConfig
import com.example.astrava.data.models.RegionDef
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class LightingState(
    val sunX: Float,
    val sunY: Float,
    val sunZ: Float,
    val skyBrightness: Float,
    val timeLabel: String
)

class WeatherDayNight {
    var timeSec: Float = 55f

    fun update(dt: Float, isCamp: Boolean) {
        val speed = if (isCamp) 0.25f else 1.0f
        timeSec = (timeSec + dt * speed) % GameConfig.DAY_CYCLE_DURATION_SEC
    }

    fun lightingFor(region: RegionDef): LightingState {
        val phase = timeSec / GameConfig.DAY_CYCLE_DURATION_SEC // 0..1
        val angle = phase * 2.0 * PI
        val sunY = (0.45f + 0.45f * sin(angle).toFloat()).coerceIn(0.28f, 0.95f)
        val sunX = cos(angle).toFloat() * 0.7f
        val sunZ = 0.42f
        val brightness = when (region.id.id) {
            "shadow-forest" -> 0.72f
            "camp-sanctuary" -> 0.78f
            else -> 0.76f + sunY * 0.28f
        }
        val hour = ((phase * 24f).toInt() + 7) % 24
        val timeLabel = when (hour) {
            in 5..10 -> "Dawn"
            in 11..16 -> "Day"
            in 17..20 -> "Dusk"
            else -> "Twilight"
        }
        return LightingState(sunX, sunY, sunZ, brightness, timeLabel)
    }
}
