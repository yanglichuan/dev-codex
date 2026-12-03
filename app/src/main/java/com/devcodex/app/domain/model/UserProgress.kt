package com.devcodex.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Configurable monospace code block font scale presets.
 */
enum class CodeFontScale(
    val storageKey: String,
    val label: String,
    val fontSizeSp: Int
) {
    COMPACT("compact", "紧凑", 11),
    STANDARD("standard", "标准", 13),
    LARGE("large", "大号", 15);

    companion object {
        /** Resolves [CodeFontScale] from persisted storage key, defaulting to [STANDARD]. */
        fun fromStorageKey(key: String?): CodeFontScale {
            return entries.firstOrNull { it.storageKey == key } ?: STANDARD
        }
    }
}

/**
 * Personal reusable code snippet saved inside the user's Vault.
 */
@Serializable
data class CustomSnippet(
    val id: String,
    val title: String,
    val languageId: String,
    val code: String,
    val note: String = "",
    val updatedAtEpochMs: Long = 0L
)

/**
 * Persisted user learning progress, bookmarks, XP stats, and custom snippets.
 */
@Serializable
data class UserProgress(
    val masteredTopicIds: Set<String> = emptySet(),
    val bookmarkedTopicIds: Set<String> = emptySet(),
    val totalXp: Int = 0,
    val quizzesCompleted: Int = 0,
    val bestQuizStreak: Int = 0,
    val customSnippets: List<CustomSnippet> = emptyList()
)

/**
 * Gamified developer progression tiers derived from accumulated XP.
 */
enum class DeveloperRank(
    val title: String,
    val badge: String,
    val minXp: Int
) {
    HELLO_WORLD("Hello World 新秀", "LVL 1", 0),
    STACK_APPRENTICE("Stack Apprentice 栈徒", "LVL 2", 150),
    POLYGLOT_BUILDER("Polyglot Builder 多语工匠", "LVL 3", 400),
    SYSTEMS_ARCHITECT("Systems Architect 架构师", "LVL 4", 800),
    KERNEL_LEGEND("Kernel Legend 内核传奇", "LVL 5", 1500);

    companion object {
        /** Resolves the highest unlocked [DeveloperRank] for [xp]. */
        fun fromXp(xp: Int): DeveloperRank {
            return entries.lastOrNull { xp >= it.minXp } ?: HELLO_WORLD
        }

        /** Computes normalized 0f..1f progress toward the next rank tier. */
        fun progressToNext(xp: Int): Float {
            val current = fromXp(xp)
            val nextIndex = entries.indexOf(current) + 1
            if (nextIndex >= entries.size) return 1f
            val nextMin = entries[nextIndex].minXp
            val span = (nextMin - current.minXp).coerceAtLeast(1)
            return ((xp - current.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

        /** Returns the XP threshold of the next rank, or null if max rank reached. */
        fun nextThreshold(xp: Int): Int? {
            val current = fromXp(xp)
            val nextIndex = entries.indexOf(current) + 1
            return if (nextIndex < entries.size) entries[nextIndex].minXp else null
        }
    }
}
