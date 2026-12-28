package com.example.astrava.game.camera

import com.example.astrava.data.models.RegionDef
import com.example.astrava.game.math.Math3D
import com.example.astrava.game.world.WorldManager
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class ThirdPersonCamera {
    var yawDeg: Float = 180f
    var pitchDeg: Float = 20f
    var distance: Float = 10.5f
    var shakeScale: Float = 1.0f

    var eyeX: Float = 0f
    var eyeY: Float = 6f
    var eyeZ: Float = 16f
    var lookX: Float = 0f
    var lookY: Float = 1.6f
    var lookZ: Float = 0f

    private var shakeAmp: Float = 0f
    private var shakePhase: Float = 0f
    private var vistaTime: Float = 0f

    fun addOrbit(deltaX: Float, deltaY: Float, sensitivity: Float, invertY: Boolean) {
        yawDeg -= deltaX * 0.24f * sensitivity
        val ySign = if (invertY) -1f else 1f
        pitchDeg = (pitchDeg + deltaY * 0.18f * sensitivity * ySign).coerceIn(8f, 52f)
    }

    fun addShake(amount: Float) {
        val scaled = amount * shakeScale.coerceIn(0f, 1f)
        shakeAmp = (shakeAmp + scaled).coerceAtMost(0.55f)
    }

    /** Scenic 16:9 landscape main menu orbit framing obelisk, fountain & celestial arch cleanly on the right. */
    fun updateMenuVista(dt: Float, world: WorldManager, region: RegionDef) {
        vistaTime += dt
        yawDeg = 166f + sin(vistaTime * 0.14f) * 18f
        val r = 20.5f + sin(vistaTime * 0.10f) * 2.5f
        val tX = -2.4f + sin(vistaTime * 0.12f) * 1.1f
        val tZ = -9.0f + cos(vistaTime * 0.08f) * 1.5f
        val targetY = world.sampleHeight(region.id, tX, tZ) + 2.8f
        val rawX = tX + Math3D.sinDeg(yawDeg) * r
        val rawZ = tZ + Math3D.cosDeg(yawDeg) * r
        val rawY = world.sampleHeight(region.id, rawX, rawZ) + 5.2f + sin(vistaTime * 0.16f) * 0.9f
        val s = (dt * 2.4f).coerceIn(0f, 1f)
        eyeX = Math3D.lerp(eyeX, rawX, s)
        eyeY = Math3D.lerp(eyeY, rawY, s)
        eyeZ = Math3D.lerp(eyeZ, rawZ, s)
        lookX = Math3D.lerp(lookX, tX, s)
        lookY = Math3D.lerp(lookY, targetY, s)
        lookZ = Math3D.lerp(lookZ, tZ, s)
    }

    /** Gentle over-the-shoulder framing when speaking with NPCs. */
    fun updateDialogueCam(
        dt: Float,
        px: Float, py: Float, pz: Float,
        npcX: Float, npcZ: Float,
        world: WorldManager,
        region: RegionDef
    ) {
        val midX = (px + npcX) * 0.5f
        val midZ = (pz + npcZ) * 0.5f
        val midY = world.sampleHeight(region.id, midX, midZ) + 1.55f
        val dx = npcX - px
        val dz = npcZ - pz
        val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
        val nx = dx / len
        val nz = dz / len
        // Side-offset camera behind player's shoulder
        val rx = -nz
        val rz = nx
        val desiredX = px - nx * 3.8f + rx * 2.1f
        val desiredZ = pz - nz * 3.8f + rz * 2.1f
        val desiredY = world.sampleHeight(region.id, desiredX, desiredZ) + 2.3f
        val s = (dt * 6.0f).coerceIn(0f, 1f)
        eyeX = Math3D.lerp(eyeX, desiredX, s)
        eyeY = Math3D.lerp(eyeY, desiredY, s)
        eyeZ = Math3D.lerp(eyeZ, desiredZ, s)
        lookX = Math3D.lerp(lookX, midX, s)
        lookY = Math3D.lerp(lookY, midY, s)
        lookZ = Math3D.lerp(lookZ, midZ, s)
    }

    fun updateFollow(
        dt: Float,
        px: Float,
        py: Float,
        pz: Float,
        world: WorldManager,
        region: RegionDef
    ) {
        val targetX = px
        val targetY = py + 1.75f
        val targetZ = pz

        val hDist = distance * Math3D.cosDeg(pitchDeg)
        val vDist = distance * Math3D.sinDeg(pitchDeg)

        val dirX = -Math3D.sinDeg(yawDeg)
        val dirZ = -Math3D.cosDeg(yawDeg)
        var effectiveHDist = hDist

        // Ray-circle collision avoidance against solid environment props so camera stays clear
        val stepCount = 6
        for (prop in region.props) {
            if (prop.colliderRadius < 0.35f) continue
            val r = prop.colliderRadius + 0.55f
            for (s in 1..stepCount) {
                val t = s.toFloat() / stepCount
                val sampleDist = hDist * t
                val sx = targetX + dirX * sampleDist
                val sz = targetZ + dirZ * sampleDist
                val dx = sx - prop.x
                val dz = sz - prop.z
                if (dx * dx + dz * dz < r * r) {
                    effectiveHDist = effectiveHDist.coerceAtMost((sampleDist - 0.6f).coerceAtLeast(3.2f))
                    break
                }
            }
        }

        val desiredX = targetX + dirX * effectiveHDist
        val desiredZ = targetZ + dirZ * effectiveHDist
        val groundAtCam = world.sampleHeight(region.id, desiredX, desiredZ)
        val desiredY = (targetY + vDist * (effectiveHDist / hDist.coerceAtLeast(0.01f))).coerceAtLeast(groundAtCam + 1.4f)

        val smooth = (dt * 9.5f).coerceIn(0f, 1f)
        eyeX = Math3D.lerp(eyeX, desiredX, smooth)
        eyeY = Math3D.lerp(eyeY, desiredY, smooth)
        eyeZ = Math3D.lerp(eyeZ, desiredZ, smooth)
        lookX = Math3D.lerp(lookX, targetX, smooth)
        lookY = Math3D.lerp(lookY, targetY, smooth)
        lookZ = Math3D.lerp(lookZ, targetZ, smooth)

        if (shakeAmp > 0.005f) {
            shakePhase += dt * 52f
            eyeX += sin(shakePhase) * shakeAmp
            eyeY += cos(shakePhase * 1.3f) * shakeAmp * 0.6f
            shakeAmp *= (1f - dt * 9f).coerceAtLeast(0f)
        } else {
            shakeAmp = 0f
        }
    }

    fun forward2D(): Pair<Float, Float> {
        return Math3D.normalize2D(Math3D.sinDeg(yawDeg), Math3D.cosDeg(yawDeg))
    }

    fun right2D(): Pair<Float, Float> {
        val (fx, fz) = forward2D()
        return -fz to fx
    }
}
