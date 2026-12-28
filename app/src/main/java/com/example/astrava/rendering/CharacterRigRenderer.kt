package com.example.astrava.rendering

import android.opengl.Matrix
import com.example.astrava.data.models.EnemyKind
import com.example.astrava.game.engine.RenderEnemy
import kotlin.math.abs
import kotlin.math.sin

/**
 * Modular sculpted anime character & boss rig renderer.
 * Supports natural eye-blink cadence, hit-stagger recoil lean, visible Signature & Special Second Weapon
 * swaps/tints, articulated limbs, flowing hair/coats/ponytails, and elemental boss rigs.
 */
class CharacterRigRenderer(
    private val boxMesh: MeshData,
    private val cylMesh: MeshData,
    private val coneMesh: MeshData,
    private val crystalMesh: MeshData,
    private val ringMesh: MeshData,
    private val sphereMesh: MeshData,
    private val limbMesh: MeshData,
    private val bladeMesh: MeshData,
    private val bowMesh: MeshData,
    private val wingMesh: MeshData,
    private val drawMesh: (
        mesh: MeshData,
        model: FloatArray,
        tr: Float, tg: Float, tb: Float,
        er: Float, eg: Float, eb: Float,
        spec: Float
    ) -> Unit
) {
    private val rootMat = FloatArray(16)
    private val partMat = FloatArray(16)
    private val tmpMat = FloatArray(16)

    private fun beginPart(tx: Float, ty: Float, tz: Float) {
        System.arraycopy(rootMat, 0, partMat, 0, 16)
        Matrix.translateM(partMat, 0, tx, ty, tz)
    }

    private fun rotX(deg: Float) {
        if (deg != 0f) Matrix.rotateM(partMat, 0, deg, 1f, 0f, 0f)
    }

    private fun rotY(deg: Float) {
        if (deg != 0f) Matrix.rotateM(partMat, 0, deg, 0f, 1f, 0f)
    }

    private fun rotZ(deg: Float) {
        if (deg != 0f) Matrix.rotateM(partMat, 0, deg, 0f, 0f, 1f)
    }

    private fun scaleAndDraw(
        mesh: MeshData,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        er: Float = 0f, eg: Float = 0f, eb: Float = 0f,
        spec: Float = 0.28f
    ) {
        System.arraycopy(partMat, 0, tmpMat, 0, 16)
        Matrix.scaleM(tmpMat, 0, sx, sy, sz)
        drawMesh(mesh, tmpMat, r, g, b, er, eg, eb, spec)
    }

    private fun signatureWeaponTint(weaponId: String?, archetype: Int): Triple<Float, Float, Float> = when (weaponId) {
        "frost_blade" -> Triple(0.56f, 0.94f, 1.0f)
        "sky_blade" -> Triple(0.76f, 0.90f, 1.0f)
        "void_bow" -> Triple(0.72f, 0.28f, 1.0f)
        "solar_bow" -> Triple(1.0f, 0.84f, 0.34f)
        else -> if (archetype == 1) Triple(0.80f, 0.36f, 1.0f) else Triple(0.42f, 0.94f, 1.0f)
    }

    private fun specialWeaponTint(weaponId: String?): Triple<Float, Float, Float> = when (weaponId) {
        "chrono_fang" -> Triple(0.42f, 0.96f, 0.86f)
        "astral_quiver" -> Triple(0.98f, 0.78f, 0.36f)
        "scriptglass_charm" -> Triple(0.88f, 0.56f, 1.0f)
        else -> Triple(0.75f, 0.85f, 1.0f)
    }

    fun drawHeroOrNpc(
        x: Float, y: Float, z: Float, yawDeg: Float,
        primary: Triple<Float, Float, Float>,
        accent: Triple<Float, Float, Float>,
        hair: Triple<Float, Float, Float>,
        moveSpeed: Float,
        attackAnim: Float,
        comboStep: Int,
        airborne: Boolean,
        dodging: Boolean,
        animTime: Float,
        characterArchetype: Int, // 0=Kael, 1=Sera, 2=Lily, 3=Aurelia
        hitStagger: Float = 0f,
        equippedWeaponId: String? = null,
        specialWeaponId: String? = null,
        stridePhaseOverride: Float = -1f,
        landingSquash: Float = 0f,
        isSprinting: Boolean = false,
        turnLean: Float = 0f,
        clothSwayOverride: Float? = null,
        animStateName: String = "IDLE"
    ) {
        val idleBreath = sin(animTime * 2.4f) * 0.025f
        val stridePhase = if (stridePhaseOverride >= 0f) stridePhaseOverride else animTime * (9.5f + moveSpeed * 3.5f)
        val clampedSpeed = moveSpeed.coerceIn(0f, 1.5f)
        val strideAmp = if (airborne) 0.45f else clampedSpeed.coerceAtMost(1.35f)
        val bob = if (airborne) {
            0.09f
        } else {
            abs(sin(stridePhase)) * (0.11f + (if (isSprinting) 0.04f else 0f)) * clampedSpeed.coerceAtMost(1.25f) + idleBreath - landingSquash * 0.14f
        }
        val leanFwd = when {
            hitStagger > 0.05f -> -22f * hitStagger
            dodging -> 30f
            airborne && animStateName == "FALL" -> 8f
            airborne -> -10f
            attackAnim > 0.1f -> 15f * attackAnim
            isSprinting -> 18f * clampedSpeed.coerceAtMost(1.2f)
            else -> clampedSpeed * 11f
        }
        val staggerRoll = if (hitStagger > 0.05f) sin(hitStagger * 26f) * 8f * hitStagger else 0f
        val turnRoll = turnLean * 12f
        val legSwing = when {
            dodging -> 36f
            airborne && animStateName == "FALL" -> 22f
            airborne -> 30f
            else -> sin(stridePhase) * 31f * strideAmp
        }
        val armSwing = if (attackAnim > 0.05f) 0f else -sin(stridePhase) * (if (isSprinting) 34f else 26f) * strideAmp
        val sway = clothSwayOverride ?: (sin(animTime * 3.2f) * 5f + clampedSpeed * 24f)

        // Natural anime eye blink every ~3.8s (also reacts during hit stagger)
        val blinkCycle = (animTime + characterArchetype * 1.1f) % 3.8f
        val isBlinking = blinkCycle > 3.64f || hitStagger > 0.25f

        Matrix.setIdentityM(rootMat, 0)
        Matrix.translateM(rootMat, 0, x, y + bob, z)
        Matrix.rotateM(rootMat, 0, yawDeg, 0f, 1f, 0f)
        Matrix.rotateM(rootMat, 0, leanFwd, 1f, 0f, 0f)
        Matrix.rotateM(rootMat, 0, staggerRoll + turnRoll, 0f, 0f, 1f)
        if (landingSquash > 0.01f) {
            val sx = 1f + landingSquash * 0.08f
            val sy = 1f - landingSquash * 0.11f
            Matrix.scaleM(rootMat, 0, sx, sy, sx)
        }

        val skin = Triple(0.98f, 0.86f, 0.78f)
        val bootColor = when (characterArchetype) {
            0 -> Triple(0.11f, 0.14f, 0.24f)
            1 -> Triple(0.24f, 0.16f, 0.34f)
            2 -> Triple(0.32f, 0.21f, 0.14f)
            else -> Triple(0.76f, 0.82f, 0.94f)
        }
        val clothSecondary = when (characterArchetype) {
            0 -> Triple(0.92f, 0.94f, 0.98f)
            1 -> Triple(0.92f, 0.88f, 0.98f)
            2 -> Triple(0.96f, 0.95f, 0.90f)
            else -> Triple(0.96f, 0.97f, 1.0f)
        }
        val eyeColor = when (characterArchetype) {
            0 -> Triple(0.20f, 0.72f, 0.96f)
            1 -> Triple(0.76f, 0.34f, 1.0f)
            2 -> Triple(0.36f, 0.68f, 0.42f)
            else -> Triple(0.42f, 0.68f, 1.0f)
        }

        // --- Articulated Legs & Boots (knee bend synced to contact/passing phases) ---
        for (side in intArrayOf(-1, 1)) {
            val s = side.toFloat()
            val swing = legSwing * s
            val kneeBend = when {
                airborne -> if (s > 0f) 24f else 10f
                swing < 0f -> abs(swing) * 0.72f
                else -> 6f * strideAmp + landingSquash * 18f
            }

            beginPart(s * 0.16f, 0.78f, 0f)
            rotX(swing)
            Matrix.translateM(partMat, 0, 0f, -0.20f, 0f)
            val thighColor = if (characterArchetype == 1 || characterArchetype == 2) skin else bootColor
            scaleAndDraw(limbMesh, 0.18f, 0.42f, 0.19f, thighColor.first, thighColor.second, thighColor.third, spec = 0.2f)

            Matrix.translateM(partMat, 0, 0f, -0.20f, 0f)
            rotX(kneeBend)
            Matrix.translateM(partMat, 0, 0f, -0.19f, 0f)
            scaleAndDraw(limbMesh, 0.15f, 0.38f, 0.16f, bootColor.first, bootColor.second, bootColor.third, spec = 0.45f)

            // Subtle gold boot buckle accent on Kael while preserving dark navy silhouette
            if (characterArchetype == 0) {
                Matrix.translateM(partMat, 0, 0f, 0.06f, 0.09f)
                scaleAndDraw(boxMesh, 0.08f, 0.04f, 0.04f, 0.92f, 0.74f, 0.32f, 0.12f, 0.08f, 0.02f, 0.85f)
                Matrix.translateM(partMat, 0, 0f, -0.06f, -0.09f)
            }

            Matrix.translateM(partMat, 0, 0f, -0.18f, 0.06f)
            scaleAndDraw(boxMesh, 0.16f, 0.10f, 0.26f, bootColor.first * 0.85f, bootColor.second * 0.85f, bootColor.third * 0.85f, spec = 0.45f)
        }

        // --- Waist / Skirt / Flowing Coattails ---
        beginPart(0f, 0.82f, 0f)
        if (characterArchetype == 0) {
            for (side in intArrayOf(-1, 1)) {
                beginPart(side * 0.17f, 0.84f, -0.14f)
                rotX(18f + sway)
                rotZ(side * (-8f - turnLean * 6f))
                Matrix.translateM(partMat, 0, 0f, -0.28f, 0f)
                scaleAndDraw(boxMesh, 0.26f, 0.58f, 0.06f, primary.first, primary.second, primary.third, accent.first * 0.12f, accent.second * 0.12f, accent.third * 0.12f, 0.35f)
            }
            beginPart(0f, 0.88f, 0f)
            scaleAndDraw(cylMesh, 0.50f, 0.09f, 0.34f, 0.90f, 0.72f, 0.32f, 0.14f, 0.10f, 0.04f, 0.8f)
        } else {
            val skirtH = if (characterArchetype == 3) 0.62f else 0.38f
            val skirtW = if (characterArchetype == 3) 0.88f else 0.68f
            beginPart(0f, 0.84f - skirtH * 0.32f, 0f)
            rotX(sway * 0.25f)
            scaleAndDraw(cylMesh, skirtW, skirtH, skirtW * 0.84f, primary.first, primary.second, primary.third, accent.first * 0.08f, accent.second * 0.08f, accent.third * 0.08f, 0.25f)
            beginPart(0f, 0.84f - skirtH * 0.78f, 0f)
            scaleAndDraw(ringMesh, skirtW * 0.52f, 0.06f, skirtW * 0.44f, accent.first, accent.second, accent.third, accent.first * 0.28f, accent.second * 0.28f, accent.third * 0.28f, 0.65f)
        }

        // --- Sculpted Torso, Inner Shirt & Shoulders ---
        beginPart(0f, 1.15f, 0f)
        scaleAndDraw(limbMesh, 0.46f, 0.52f, 0.30f, clothSecondary.first, clothSecondary.second, clothSecondary.third, spec = 0.24f)

        beginPart(0f, 1.18f, -0.02f)
        scaleAndDraw(limbMesh, 0.52f, 0.44f, 0.34f, primary.first, primary.second, primary.third, spec = 0.38f)

        beginPart(0f, 1.38f, 0f)
        scaleAndDraw(boxMesh, 0.62f, 0.12f, 0.34f, primary.first * 0.92f, primary.second * 0.92f, primary.third * 0.92f, accent.first * 0.16f, accent.second * 0.16f, accent.third * 0.16f, 0.62f)

        beginPart(0f, 1.34f, -0.18f)
        rotX(18f + sway * 1.1f)
        Matrix.translateM(partMat, 0, 0f, -0.32f, -0.04f)
        scaleAndDraw(
            boxMesh,
            if (characterArchetype == 1) 0.48f else 0.32f,
            if (characterArchetype == 3) 0.92f else 0.66f,
            0.05f,
            accent.first, accent.second, accent.third,
            accent.first * 0.22f, accent.second * 0.22f, accent.third * 0.22f,
            0.45f
        )

        // Visible floating / holstered Special Second Weapon relic when equipped
        if (specialWeaponId != null && (characterArchetype == 0 || characterArchetype == 1)) {
            val spCol = specialWeaponTint(specialWeaponId)
            val floatY = 1.48f + sin(animTime * 3.8f) * 0.08f
            beginPart(-0.46f, floatY, -0.34f)
            rotY(animTime * 70f)
            rotZ(22f)
            scaleAndDraw(crystalMesh, 0.18f, 0.26f, 0.18f, spCol.first, spCol.second, spCol.third, spCol.first * 0.85f, spCol.second * 0.85f, spCol.third * 0.85f, 1.0f)
            beginPart(-0.46f, floatY, -0.34f)
            rotX(85f); rotZ(-animTime * 95f)
            scaleAndDraw(ringMesh, 0.22f, 0.05f, 0.22f, spCol.first, spCol.second, spCol.third, spCol.first * 0.65f, spCol.second * 0.65f, spCol.third * 0.65f, 1.0f)
        }

        // Neck
        beginPart(0f, 1.47f, 0f)
        scaleAndDraw(cylMesh, 0.15f, 0.16f, 0.15f, skin.first, skin.second, skin.third, spec = 0.12f)

        // --- Sculpted Anime Head, Blinking Eyes & Layered Hair ---
        beginPart(0f, 1.72f, 0f)
        rotX(sin(animTime * 2.0f) * 2.5f)
        scaleAndDraw(sphereMesh, 0.46f, 0.48f, 0.44f, skin.first, skin.second, skin.third, spec = 0.14f)

        val eyeH = if (isBlinking) 0.016f else 0.075f
        for (side in intArrayOf(-1, 1)) {
            beginPart(side * 0.095f, 1.71f, 0.205f)
            scaleAndDraw(boxMesh, 0.085f, eyeH, 0.025f, eyeColor.first, eyeColor.second, eyeColor.third, eyeColor.first * 0.35f, eyeColor.second * 0.35f, eyeColor.third * 0.35f, 0.9f)
            if (!isBlinking) {
                beginPart(side * 0.105f, 1.728f, 0.218f)
                scaleAndDraw(boxMesh, 0.032f, 0.032f, 0.012f, 1f, 1f, 1f, 0.9f, 0.9f, 0.9f, 1f)
            }
        }

        beginPart(0f, 1.82f, -0.02f)
        scaleAndDraw(sphereMesh, 0.52f, 0.42f, 0.52f, hair.first, hair.second, hair.third, spec = 0.72f)

        for (i in -2..2) {
            beginPart(i * 0.08f, 1.84f, 0.21f)
            rotX(18f)
            rotZ(i * -9f)
            scaleAndDraw(coneMesh, 0.11f, 0.22f, 0.09f, hair.first * 1.06f, hair.second * 1.06f, hair.third * 1.06f, spec = 0.78f)
        }

        when (characterArchetype) {
            0 -> {
                for (i in 0..4) {
                    val a = -60f + i * 30f
                    beginPart(sin(Math.toRadians(a.toDouble())).toFloat() * 0.16f, 1.93f, -0.10f)
                    rotX(-35f)
                    rotY(a)
                    scaleAndDraw(coneMesh, 0.16f, 0.28f, 0.16f, hair.first, hair.second, hair.third, spec = 0.8f)
                }
            }
            1 -> {
                beginPart(0f, 1.82f, -0.24f)
                rotX(24f + sway * 1.1f)
                Matrix.translateM(partMat, 0, 0f, -0.28f, -0.06f)
                scaleAndDraw(limbMesh, 0.24f, 0.68f, 0.22f, hair.first, hair.second, hair.third, 0.12f, 0.05f, 0.18f, 0.85f)
                beginPart(0f, 1.88f, -0.21f)
                scaleAndDraw(crystalMesh, 0.14f, 0.14f, 0.14f, 1f, 0.85f, 0.38f, 0.65f, 0.48f, 0.12f, 1f)
            }
            2 -> {
                for (side in intArrayOf(-1, 1)) {
                    beginPart(side * 0.22f, 1.66f, -0.02f)
                    rotZ(side * 10f)
                    scaleAndDraw(sphereMesh, 0.18f, 0.34f, 0.28f, hair.first, hair.second, hair.third, spec = 0.62f)
                }
                beginPart(0f, 1.92f, 0.05f)
                scaleAndDraw(ringMesh, 0.26f, 0.06f, 0.24f, 0.96f, 0.80f, 0.42f, 0.18f, 0.12f, 0.04f, 0.6f)
            }
            else -> {
                beginPart(0f, 1.56f, -0.20f)
                rotX(10f + sway * 0.6f)
                scaleAndDraw(boxMesh, 0.46f, 0.84f, 0.16f, hair.first, hair.second, hair.third, 0.14f, 0.18f, 0.28f, 0.88f)
            }
        }

        // --- Articulated Arms & Equipped Signature Weapons ---
        val slashAngle = if (attackAnim > 0f) {
            val dir = if (comboStep % 2 == 0) 1f else -1f
            (attackAnim - 0.5f) * 145f * dir
        } else 0f
        val weapCol = signatureWeaponTint(equippedWeaponId, characterArchetype)

        // Right arm
        beginPart(0.32f, 1.32f, 0f)
        if (characterArchetype == 0 && attackAnim > 0f) {
            rotX(-68f + slashAngle * 0.5f)
            rotY(slashAngle * 0.65f)
        } else if (characterArchetype == 1 && attackAnim > 0f) {
            rotX(-84f)
            rotZ(-12f)
        } else {
            rotX(armSwing)
        }
        Matrix.translateM(partMat, 0, 0f, -0.18f, 0f)
        scaleAndDraw(limbMesh, 0.13f, 0.36f, 0.13f, primary.first, primary.second, primary.third, spec = 0.28f)
        Matrix.translateM(partMat, 0, 0f, -0.22f, 0.05f)
        scaleAndDraw(limbMesh, 0.11f, 0.30f, 0.11f, skin.first, skin.second, skin.third, spec = 0.16f)

        if (characterArchetype == 0) {
            Matrix.translateM(partMat, 0, 0f, -0.06f, 0.14f)
            rotX(72f)
            scaleAndDraw(bladeMesh, 0.98f, 1.08f, 0.98f, weapCol.first, weapCol.second, weapCol.third, weapCol.first * 0.85f, weapCol.second * 0.85f, weapCol.third * 0.85f, 1.0f)
        }

        // Left arm
        beginPart(-0.32f, 1.32f, 0f)
        if (characterArchetype == 0 && attackAnim > 0f) {
            rotX(-58f - slashAngle * 0.45f)
            rotY(-slashAngle * 0.55f)
        } else if (characterArchetype == 1) {
            rotX(-82f)
        } else {
            rotX(-armSwing)
        }
        Matrix.translateM(partMat, 0, 0f, -0.18f, 0f)
        scaleAndDraw(limbMesh, 0.13f, 0.36f, 0.13f, primary.first, primary.second, primary.third, spec = 0.28f)
        Matrix.translateM(partMat, 0, 0f, -0.22f, 0.05f)
        scaleAndDraw(limbMesh, 0.11f, 0.30f, 0.11f, skin.first, skin.second, skin.third, spec = 0.16f)

        when (characterArchetype) {
            0 -> {
                Matrix.translateM(partMat, 0, 0f, -0.06f, 0.14f)
                rotX(72f)
                scaleAndDraw(bladeMesh, 0.90f, 0.98f, 0.90f, weapCol.first, weapCol.second, weapCol.third, weapCol.first * 0.78f, weapCol.second * 0.78f, weapCol.third * 0.78f, 1.0f)
            }
            1 -> {
                Matrix.translateM(partMat, 0, 0f, -0.04f, 0.24f)
                rotY(180f)
                scaleAndDraw(bowMesh, 1.0f, 1.12f, 1.0f, weapCol.first, weapCol.second, weapCol.third, weapCol.first * 0.80f, weapCol.second * 0.80f, weapCol.third * 0.80f, 0.95f)
                if (attackAnim > 0.05f) {
                    Matrix.translateM(partMat, 0, 0f, 0f, -0.45f)
                    rotX(90f)
                    scaleAndDraw(cylMesh, 0.04f, 1.25f, 0.04f, weapCol.first, weapCol.second, weapCol.third, weapCol.first * 0.9f, weapCol.second * 0.9f, weapCol.third * 0.9f, 1.0f)
                }
            }
            2 -> {
                beginPart(0.28f, 0.88f, 0.02f)
                scaleAndDraw(boxMesh, 0.22f, 0.24f, 0.26f, 0.52f, 0.32f, 0.16f, spec = 0.35f)
                beginPart(0.32f, 0.98f, 0.14f)
                scaleAndDraw(crystalMesh, 0.12f, 0.14f, 0.12f, 1.0f, 0.86f, 0.42f, 0.95f, 0.72f, 0.22f, 1.0f)
            }
            else -> Unit
        }
    }

    fun drawEnemy(e: RenderEnemy) {
        val el = e.kind.element
        Matrix.setIdentityM(rootMat, 0)
        Matrix.translateM(rootMat, 0, e.x, e.y, e.z)
        Matrix.rotateM(rootMat, 0, e.yawDeg, 0f, 1f, 0f)

        when (e.kind) {
            EnemyKind.SHADOW_WOLF, EnemyKind.SHADOW_WOLF_ALPHA -> {
                val s = if (e.kind.isBoss) 1.65f else 1.0f
                val bob = abs(sin(e.animTime * 9f)) * 0.14f * s
                val leg = sin(e.animTime * 11f) * 24f

                beginPart(0f, 0.74f * s + bob, 0f)
                scaleAndDraw(limbMesh, 0.72f * s, 0.56f * s, 1.55f * s, 0.16f, 0.11f, 0.26f, 0.10f, 0.04f, 0.20f, 0.55f)
                beginPart(0f, 0.96f * s + bob, 0.42f * s)
                scaleAndDraw(sphereMesh, 0.88f * s, 0.62f * s, 0.78f * s, 0.32f, 0.16f, 0.56f, 0.28f, 0.10f, 0.48f, 0.6f)
                beginPart(0f, 1.02f * s + bob, 0.92f * s)
                scaleAndDraw(crystalMesh, 0.56f * s, 0.44f * s, 0.84f * s, 0.28f, 0.16f, 0.48f, 0.24f, 0.10f, 0.45f, 0.6f)
                for (side in intArrayOf(-1, 1)) {
                    beginPart(side * 0.15f * s, 1.08f * s + bob, 1.05f * s)
                    scaleAndDraw(boxMesh, 0.08f * s, 0.06f * s, 0.06f * s, 0.45f, 0.86f, 1.0f, 0.42f, 0.82f, 1.0f, 1f)
                    beginPart(side * 0.20f * s, 1.28f * s + bob, 0.72f * s)
                    rotX(-18f); rotZ(side * -14f)
                    scaleAndDraw(coneMesh, 0.18f * s, 0.44f * s, 0.16f * s, 0.48f, 0.24f, 0.88f, 0.35f, 0.14f, 0.72f, 0.7f)
                }
                for (lx in intArrayOf(-1, 1)) {
                    for (lz in intArrayOf(-1, 1)) {
                        beginPart(lx * 0.28f * s, 0.46f * s + bob, lz * 0.52f * s)
                        rotX(leg * lx * lz)
                        scaleAndDraw(limbMesh, 0.16f * s, 0.62f * s, 0.18f * s, 0.14f, 0.09f, 0.22f, spec = 0.35f)
                    }
                }
                beginPart(0f, 1.15f * s + bob, -0.08f * s)
                rotX(-18f)
                scaleAndDraw(coneMesh, 0.26f * s, 0.75f * s, 0.45f * s, 0.68f, 0.34f, 1.0f, 0.52f, 0.22f, 0.92f, 0.95f)
                beginPart(0f, 0.88f * s + bob, -1.05f * s)
                rotX(58f)
                rotY(sin(e.animTime * 7f) * 18f)
                scaleAndDraw(coneMesh, 0.28f * s, 0.95f * s, 0.28f * s, 0.58f, 0.28f, 0.98f, 0.45f, 0.18f, 0.88f, 0.9f)
            }
            EnemyKind.SHADOW_DRAGON -> {
                val flap = sin(e.animTime * 4.8f) * 28f
                val hover = sin(e.animTime * 2.6f) * 0.42f

                beginPart(0f, 2.25f + hover, 0f)
                scaleAndDraw(sphereMesh, 2.15f, 1.95f, 3.1f, 0.18f, 0.10f, 0.32f, 0.22f, 0.08f, 0.40f, 0.75f)
                beginPart(0f, 2.25f + hover, 1.45f)
                scaleAndDraw(crystalMesh, 0.78f, 0.95f, 0.42f, 0.86f, 0.42f, 1.0f, 0.82f, 0.38f, 1.0f, 1.0f)
                beginPart(0f, 3.25f + hover, 1.25f)
                rotX(28f)
                scaleAndDraw(limbMesh, 0.92f, 1.55f, 0.92f, 0.22f, 0.12f, 0.38f, 0.24f, 0.10f, 0.42f, 0.7f)
                beginPart(0f, 3.92f + hover, 2.02f)
                scaleAndDraw(crystalMesh, 1.15f, 0.92f, 1.65f, 0.46f, 0.22f, 0.82f, 0.38f, 0.14f, 0.72f, 0.85f)
                for (side in intArrayOf(-1, 1)) {
                    beginPart(side * 0.42f, 4.38f + hover, 1.65f)
                    rotX(-38f); rotZ(side * -22f)
                    scaleAndDraw(coneMesh, 0.28f, 1.25f, 0.28f, 0.82f, 0.42f, 1.0f, 0.72f, 0.32f, 1.0f, 0.95f)
                }
                beginPart(0.85f, 2.85f + hover, 0.25f)
                rotZ(flap)
                scaleAndDraw(wingMesh, 2.6f, 2.2f, 2.4f, 0.56f, 0.18f, 0.94f, 0.42f, 0.12f, 0.76f, 0.78f)
                beginPart(-0.85f, 2.85f + hover, 0.25f)
                rotY(180f); rotZ(flap)
                scaleAndDraw(wingMesh, 2.6f, 2.2f, 2.4f, 0.56f, 0.18f, 0.94f, 0.42f, 0.12f, 0.76f, 0.78f)
                for (i in 1..3) {
                    beginPart(sin(e.animTime * 3.5f + i) * 0.22f * i, 1.85f - i * 0.28f + hover, -1.35f - i * 0.85f)
                    scaleAndDraw(coneMesh, 0.88f - i * 0.18f, 1.1f, 0.88f - i * 0.18f, 0.24f, 0.12f, 0.42f, 0.22f, 0.08f, 0.38f, 0.65f)
                }
            }
            EnemyKind.VOID_TITAN, EnemyKind.FROST_SENTINEL, EnemyKind.DUNE_CONSTRUCT -> {
                val h = e.kind.height
                val r = e.kind.radius
                val bob = sin(e.animTime * 2.8f) * 0.22f
                beginPart(0f, h * 0.52f + bob, 0f)
                scaleAndDraw(limbMesh, r * 1.15f, h * 0.52f, r * 0.85f, el.r * 0.34f, el.g * 0.34f, el.b * 0.42f, el.r * 0.18f, el.g * 0.18f, el.b * 0.18f, 0.78f)
                beginPart(0f, h * 0.56f + bob, r * 0.42f)
                scaleAndDraw(crystalMesh, r * 0.48f, r * 0.58f, r * 0.26f, el.r, el.g, el.b, el.r * 0.9f, el.g * 0.9f, el.b * 0.9f, 1.0f)
                beginPart(0f, h * 0.86f + bob, 0.05f)
                scaleAndDraw(crystalMesh, r * 0.52f, r * 0.62f, r * 0.52f, el.r * 0.78f, el.g * 0.78f, el.b * 0.88f, el.r * 0.45f, el.g * 0.45f, el.b * 0.45f, 0.92f)
                for (side in intArrayOf(-1, 1)) {
                    val swing = sin(e.animTime * 3.4f + side) * 0.25f
                    beginPart(side * r * 0.95f, h * 0.68f + bob, 0f)
                    scaleAndDraw(sphereMesh, r * 0.68f, r * 0.56f, r * 0.68f, el.r * 0.52f, el.g * 0.52f, el.b * 0.62f, el.r * 0.25f, el.g * 0.25f, el.b * 0.25f, 0.82f)
                    beginPart(side * r * 1.15f, h * 0.42f + bob + swing, r * 0.22f)
                    scaleAndDraw(boxMesh, r * 0.46f, r * 0.76f, r * 0.46f, el.r * 0.62f, el.g * 0.62f, el.b * 0.72f, el.r * 0.35f, el.g * 0.35f, el.b * 0.35f, 0.85f)
                }
                beginPart(0f, h * 0.94f + bob, -r * 0.32f)
                rotX(86f); rotZ(e.animTime * 48f)
                scaleAndDraw(ringMesh, r * 1.35f, 1f, r * 1.35f, el.r, el.g, el.b, el.r * 0.88f, el.g * 0.88f, el.b * 0.88f, 1.0f)
            }
            else -> {
                val h = e.kind.height
                val r = e.kind.radius
                val bob = sin(e.animTime * 4.4f) * 0.22f
                beginPart(0f, h * 0.56f + bob, 0f)
                rotY(e.animTime * 45f)
                scaleAndDraw(crystalMesh, r * 1.05f, h * 0.68f, r * 1.05f, el.r * 0.78f, el.g * 0.78f, el.b * 0.88f, el.r * 0.42f, el.g * 0.42f, el.b * 0.42f, 0.95f)
                beginPart(0f, h * 0.56f + bob, 0f)
                rotY(-e.animTime * 80f)
                rotX(28f)
                scaleAndDraw(ringMesh, r * 1.15f, 1f, r * 1.15f, el.r, el.g, el.b, el.r * 0.72f, el.g * 0.72f, el.b * 0.72f, 1.0f)
            }
        }
    }
}
