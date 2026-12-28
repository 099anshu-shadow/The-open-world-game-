package com.example.astrava.data.config

object GameConfig {
    const val NAME = "ASTRAVA"
    const val VERSION = "1.0.0"
    const val CENTRAL_MYSTERY = "THE SCRIPT"

    const val FIXED_TIMESTEP_SEC = 1f / 60f
    const val MAX_FRAME_DT_SEC = 0.05f
    const val GRAVITY = -22.0f

    const val PLAYER_RADIUS = 0.65f
    const val PLAYER_HEIGHT = 1.9f
    const val PLAYER_WALK_SPEED = 7.4f
    const val PLAYER_DODGE_SPEED = 16.5f
    const val PLAYER_DODGE_DURATION = 0.28f
    const val PLAYER_DODGE_COOLDOWN = 0.85f
    const val PLAYER_JUMP_VELOCITY = 9.2f
    const val PLAYER_SPRINT_MULTIPLIER = 1.48f
    const val PLAYER_ACCEL = 11.5f
    const val PLAYER_DECEL = 10.0f
    const val PLAYER_MAX_STAMINA = 100f
    const val PLAYER_STAMINA_DRAIN_PER_SEC = 24f
    const val PLAYER_STAMINA_REGEN_PER_SEC = 22f
    const val PLAYER_DODGE_STAMINA_COST = 16f
    const val SPECIAL_WEAPON_COOLDOWN = 6.5f

    const val INTERACT_DISTANCE = 3.6f
    const val ATTACK_RANGE_MELEE = 3.5f
    const val ATTACK_RANGE_RANGED = 18.0f

    const val REGION_HALF_SIZE = 44f
    const val CAMP_HALF_SIZE = 28f

    const val AUTO_SAVE_INTERVAL_SEC = 30f
    const val DAY_CYCLE_DURATION_SEC = 240f
}
