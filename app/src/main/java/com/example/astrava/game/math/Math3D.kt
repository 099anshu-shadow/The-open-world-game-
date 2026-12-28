package com.example.astrava.game.math

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object Math3D {
    fun clamp(v: Float, min: Float, max: Float): Float = v.coerceIn(min, max)

    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)

    fun lerpAngleDeg(current: Float, target: Float, t: Float): Float {
        var diff = (target - current) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return current + diff * t.coerceIn(0f, 1f)
    }

    fun dist2D(x1: Float, z1: Float, x2: Float, z2: Float): Float {
        val dx = x2 - x1
        val dz = z2 - z1
        return sqrt(dx * dx + dz * dz)
    }

    fun yawDegFromDir(dx: Float, dz: Float): Float {
        return Math.toDegrees(atan2(dx.toDouble(), dz.toDouble())).toFloat()
    }

    fun sinDeg(deg: Float): Float = sin(Math.toRadians(deg.toDouble())).toFloat()
    fun cosDeg(deg: Float): Float = cos(Math.toRadians(deg.toDouble())).toFloat()

    fun normalize2D(x: Float, z: Float): Pair<Float, Float> {
        val len = sqrt(x * x + z * z)
        return if (len < 1e-5f) 0f to 0f else (x / len) to (z / len)
    }

    fun approxZero(v: Float): Boolean = abs(v) < 1e-4f
}
