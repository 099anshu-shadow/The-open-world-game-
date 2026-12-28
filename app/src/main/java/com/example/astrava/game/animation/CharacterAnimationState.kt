package com.example.astrava.game.animation

import com.example.astrava.game.math.Math3D
import kotlin.math.abs

/**
 * Formal humanoid locomotion, air, combat, reaction, and interaction state machine
 * evaluated with zero per-frame heap allocation and smooth crossfade weights.
 */
enum class CharacterAnimState {
    IDLE,
    WALK,
    RUN,
    SPRINT,
    START_RUN,
    STOP_RUN,
    JUMP_START,
    JUMP_LOOP,
    FALL,
    LANDING,
    DODGE,
    ATTACK_1,
    ATTACK_2,
    ATTACK_3,
    SKILL_1,
    SKILL_2,
    ULTIMATE,
    SPECIAL_WEAPON,
    HIT_STAGGER,
    INTERACT
}

class CharacterAnimationController {
    var currentState: CharacterAnimState = CharacterAnimState.IDLE
        private set
    var previousState: CharacterAnimState = CharacterAnimState.IDLE
        private set

    /** 0..1 crossfade blend from previousState -> currentState. */
    var blendWeight: Float = 1f
        private set

    /** Monotonic locomotion phase driven by actual horizontal speed to avoid foot sliding. */
    var stridePhase: Float = 0f
        private set

    /** Smoothly damped 0..1 normalized horizontal speed used by the procedural rig. */
    var smoothSpeed: Float = 0f
        private set

    /** Subtle lateral bank angle (-1..1) when turning while moving. */
    var turnLean: Float = 0f
        private set

    /** 0..1 landing squash-and-recover impulse triggered on ground touch. */
    var landingSquash: Float = 0f
        private set

    /** Secondary spring angle for coat tails, scarf, cape, and long hair. */
    var clothSway: Float = 0f
        private set

    private var clothVel: Float = 0f
    private var stateTimer: Float = 0f
    private var actionTimer: Float = 0f
    private var actionState: CharacterAnimState = CharacterAnimState.IDLE
    private var wasMoving: Boolean = false
    private var wasAirborne: Boolean = false

    fun triggerAction(state: CharacterAnimState, durationSec: Float) {
        actionState = state
        actionTimer = durationSec.coerceAtLeast(0.12f)
        transitionTo(state)
    }

    fun reset() {
        currentState = CharacterAnimState.IDLE
        previousState = CharacterAnimState.IDLE
        blendWeight = 1f
        stridePhase = 0f
        smoothSpeed = 0f
        turnLean = 0f
        landingSquash = 0f
        clothSway = 0f
        clothVel = 0f
        stateTimer = 0f
        actionTimer = 0f
        wasMoving = false
        wasAirborne = false
    }

    private fun transitionTo(next: CharacterAnimState) {
        if (next == currentState) return
        previousState = currentState
        currentState = next
        blendWeight = 0f
        stateTimer = 0f
    }

    fun update(
        dt: Float,
        horizontalSpeedNorm: Float, // 0..1.5 (sprint > 1.0)
        isSprinting: Boolean,
        grounded: Boolean,
        verticalVelocity: Float,
        dodging: Boolean,
        hitStagger: Float,
        yawDeltaDeg: Float
    ) {
        val safeDt = dt.coerceIn(0f, 0.05f)
        stateTimer += safeDt

        // Advance blend crossfade smoothly (~140ms transition window)
        if (blendWeight < 1f) {
            blendWeight = (blendWeight + safeDt * 7.2f).coerceAtMost(1f)
        }

        // Smooth speed damping for locomotion blending
        smoothSpeed = Math3D.lerp(smoothSpeed, horizontalSpeedNorm, (safeDt * 12f).coerceIn(0f, 1f))

        // Foot-contact synchronized stride phase
        val speedForPhase = smoothSpeed.coerceIn(0f, 1.55f)
        if (grounded && speedForPhase > 0.05f) {
            stridePhase += safeDt * (4.6f + speedForPhase * 7.8f)
        } else if (!grounded) {
            stridePhase += safeDt * 2.2f
        }

        // Landing impulse on touchdown
        if (wasAirborne && grounded) {
            landingSquash = 1.0f
            if (actionTimer <= 0f) {
                actionState = CharacterAnimState.LANDING
                actionTimer = 0.22f
                transitionTo(CharacterAnimState.LANDING)
            }
        }
        wasAirborne = !grounded
        if (landingSquash > 0f) {
            landingSquash = (landingSquash - safeDt * 4.8f).coerceAtLeast(0f)
        }

        // Smooth banking into turns
        val targetLean = (yawDeltaDeg / 140f).coerceIn(-1f, 1f) * smoothSpeed.coerceIn(0f, 1f)
        turnLean = Math3D.lerp(turnLean, targetLean, (safeDt * 9f).coerceIn(0f, 1f))

        // Damped second-order spring for coat/hair trailing inertia
        val targetSway = (smoothSpeed * 22f + (if (!grounded) (-verticalVelocity * 1.4f).coerceIn(-16f, 22f) else 0f) + abs(turnLean) * 10f)
        val springForce = (targetSway - clothSway) * 34f - clothVel * 7.5f
        clothVel += springForce * safeDt
        clothSway += clothVel * safeDt

        // Active action timer countdown
        if (actionTimer > 0f) {
            actionTimer = (actionTimer - safeDt).coerceAtLeast(0f)
        }

        // State priority resolution
        val moving = horizontalSpeedNorm > 0.06f
        val nextState = when {
            hitStagger > 0.12f -> CharacterAnimState.HIT_STAGGER
            dodging -> CharacterAnimState.DODGE
            actionTimer > 0f && actionState != CharacterAnimState.LANDING -> actionState
            !grounded && verticalVelocity > 2.2f && stateTimer < 0.18f && previousState != CharacterAnimState.JUMP_LOOP ->
                CharacterAnimState.JUMP_START
            !grounded && verticalVelocity >= -0.4f -> CharacterAnimState.JUMP_LOOP
            !grounded && verticalVelocity < -0.4f -> CharacterAnimState.FALL
            actionTimer > 0f && actionState == CharacterAnimState.LANDING -> CharacterAnimState.LANDING
            !moving && wasMoving && smoothSpeed > 0.25f -> CharacterAnimState.STOP_RUN
            moving && !wasMoving && smoothSpeed < 0.35f -> CharacterAnimState.START_RUN
            isSprinting && horizontalSpeedNorm > 0.85f -> CharacterAnimState.SPRINT
            horizontalSpeedNorm > 0.56f -> CharacterAnimState.RUN
            horizontalSpeedNorm > 0.06f -> CharacterAnimState.WALK
            else -> CharacterAnimState.IDLE
        }

        if (nextState != currentState) {
            transitionTo(nextState)
        }
        wasMoving = moving
    }
}
