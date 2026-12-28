package com.example.astrava.game.combat

import com.example.astrava.data.models.ElementType

data class ReactionResult(
    val name: String,
    val damageMultiplier: Float,
    val bonusColorHex: Long,
    val energyGain: Float,
    val r: Float,
    val g: Float,
    val b: Float
)

object ElementSystem {
    fun checkReaction(existing: ElementType?, incoming: ElementType): ReactionResult? {
        if (existing == null || existing == incoming) return null
        val pair = setOf(existing, incoming)
        return when {
            pair == setOf(ElementType.CRYO, ElementType.PYRO) ->
                ReactionResult("MELT!", 1.85f, 0xFFFF8C42, 10f, 1.0f, 0.55f, 0.25f)
            pair == setOf(ElementType.VOID, ElementType.ELECTRO) || pair == setOf(ElementType.VOID, ElementType.HYDRO) ->
                ReactionResult("VOID SURGE!", 1.75f, 0xFFD06BFF, 12f, 0.82f, 0.42f, 1.0f)
            pair == setOf(ElementType.SOLAR, ElementType.VOID) ->
                ReactionResult("ECLIPSE!", 2.0f, 0xFFFFE066, 14f, 1.0f, 0.88f, 0.40f)
            pair == setOf(ElementType.ANEMO, ElementType.HYDRO) ||
                pair == setOf(ElementType.ANEMO, ElementType.CRYO) ||
                pair == setOf(ElementType.ANEMO, ElementType.PYRO) ||
                pair == setOf(ElementType.ANEMO, ElementType.ELECTRO) ->
                ReactionResult("SWIRL!", 1.55f, 0xFF57E3A8, 9f, 0.34f, 0.90f, 0.66f)
            pair == setOf(ElementType.HYDRO, ElementType.CRYO) ->
                ReactionResult("FREEZE!", 1.50f, 0xFF5CE1FF, 8f, 0.36f, 0.88f, 1.0f)
            pair == setOf(ElementType.HYDRO, ElementType.ELECTRO) ->
                ReactionResult("CONDUCT!", 1.65f, 0xFF7FA6FF, 10f, 0.50f, 0.65f, 1.0f)
            pair == setOf(ElementType.CRYO, ElementType.SOLAR) || pair == setOf(ElementType.CRYO, ElementType.GEO) ->
                ReactionResult("SHATTER!", 1.70f, 0xFFB8F0FF, 10f, 0.72f, 0.94f, 1.0f)
            pair == setOf(ElementType.GEO, ElementType.HYDRO) || pair == setOf(ElementType.GEO, ElementType.PYRO) ->
                ReactionResult("CRYSTALLIZE!", 1.45f, 0xFFF2C96B, 9f, 0.95f, 0.78f, 0.42f)
            else ->
                ReactionResult("RESONANCE!", 1.35f, 0xFFFFFFFF, 6f, incoming.r, incoming.g, incoming.b)
        }
    }
}
