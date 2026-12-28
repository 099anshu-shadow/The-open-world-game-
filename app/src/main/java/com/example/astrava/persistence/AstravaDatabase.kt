package com.example.astrava.persistence

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SaveSlotEntity::class,
        HeroProgressEntity::class,
        InventoryItemEntity::class,
        QuestProgressEntity::class,
        WorldFlagEntity::class,
        UserSettingsEntity::class,
        ProfessionProgressEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AstravaDatabase : RoomDatabase() {
    abstract fun astravaDao(): AstravaDao

    companion object {
        @Volatile
        private var INSTANCE: AstravaDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE save_slots ADD COLUMN lockedPrimaryMode TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS profession_progress (
                        professionId TEXT NOT NULL PRIMARY KEY,
                        level INTEGER NOT NULL DEFAULT 1,
                        xp INTEGER NOT NULL DEFAULT 0,
                        actionsCompleted INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Non-destructive v2 -> v3 migration preserving all player progress,
         * adding dual specialWeaponItemId slot, accessibility settings columns,
         * and remapping legacy profession IDs into the 8 canonical Design Pack professions.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE hero_progress ADD COLUMN specialWeaponItemId TEXT")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN reducedCameraShake INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN reducedVfxIntensity INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN showPerfOverlay INTEGER NOT NULL DEFAULT 0")

                // Safely remap legacy profession rows while keeping highest level and summing XP/actions
                data class Row(val id: String, val level: Int, val xp: Int, val actions: Int)
                val merged = linkedMapOf<String, Row>()
                val canonical = setOf(
                    "blacksmith", "farmer", "merchant", "fisherman",
                    "explorer", "hunter", "treasure_hunter", "adventurer"
                )
                fun mapId(oldId: String): String = when (oldId.lowercase()) {
                    "smith", "builder" -> "blacksmith"
                    "fisher" -> "fisherman"
                    "farmer", "cook" -> "farmer"
                    "alchemist" -> "merchant"
                    "miner" -> "explorer"
                    "tailor" -> "treasure_hunter"
                    in canonical -> oldId.lowercase()
                    else -> "adventurer"
                }

                db.query("SELECT professionId, level, xp, actionsCompleted FROM profession_progress").use { cursor ->
                    while (cursor.moveToNext()) {
                        val oldId = cursor.getString(0) ?: continue
                        val lvl = cursor.getInt(1).coerceAtLeast(1)
                        val xp = cursor.getInt(2).coerceAtLeast(0)
                        val acts = cursor.getInt(3).coerceAtLeast(0)
                        val targetId = mapId(oldId)
                        val existing = merged[targetId]
                        if (existing == null) {
                            merged[targetId] = Row(targetId, lvl, xp, acts)
                        } else {
                            merged[targetId] = Row(
                                targetId,
                                maxOf(existing.level, lvl),
                                existing.xp + xp,
                                existing.actions + acts
                            )
                        }
                    }
                }
                canonical.forEach { id ->
                    merged.putIfAbsent(id, Row(id, 1, 0, 0))
                }

                db.execSQL("DELETE FROM profession_progress")
                for (row in merged.values) {
                    db.execSQL(
                        "INSERT OR REPLACE INTO profession_progress (professionId, level, xp, actionsCompleted) VALUES (?, ?, ?, ?)",
                        arrayOf<Any>(row.id, row.level, row.xp, row.actions)
                    )
                }
            }
        }

        fun getInstance(context: Context): AstravaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AstravaDatabase::class.java,
                    "astrava_save.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
