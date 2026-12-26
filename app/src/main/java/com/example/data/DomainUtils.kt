package com.example.data

object DomainUtils {
    const val TEAM_ROOMIES = "TEAM ROOMIES"
    const val TEAM_CALLE = "TEAM CALLE"

    const val MODE_1V1 = "1vs1"
    const val MODE_2V2 = "2vs2"
    const val MODE_3V3 = "3vs3"
    const val MODE_TRIPLES = "Triples"
    const val MODE_TOURNAMENT_4V4 = "4vs4"
    const val MODE_KNOCKOUT = "Knockout"

    val ALL_MODES = listOf(
        MODE_1V1,
        MODE_2V2,
        MODE_3V3,
        MODE_TRIPLES,
        MODE_TOURNAMENT_4V4,
        MODE_KNOCKOUT
    )

    val ARCHETYPES = listOf(
        "Francotirador",
        "Slasher",
        "Defensor",
        "All-Around"
    )

    const val FILTER_BW_EDITORIAL = "BW_EDITORIAL"
    const val FILTER_COLOR_CRISP = "COLOR_CRISP"

    const val FORMAT_KING_OF_COURT = "KING_OF_COURT"
    const val FORMAT_BRACKET_1V1 = "BRACKET_1V1"
    const val FORMAT_GROUPS_KNOCKOUT = "GROUPS_KO"

    const val XP_PER_LEVEL = 100
    const val XP_WIN = 150
    const val XP_LOSS = 50
    const val FOUL_PENALTY_THRESHOLD = 3

    fun calculateLevel(xp: Int): Int {
        return 1 + (xp.coerceAtLeast(0) / XP_PER_LEVEL)
    }

    fun xpIntoCurrentLevel(xp: Int): Int {
        return xp.coerceAtLeast(0) % XP_PER_LEVEL
    }

    fun getRankTitle(level: Int): String {
        return when {
            level <= 5 -> "Novato de Asfalto"
            level <= 12 -> "Retador Urbano"
            level <= 20 -> "Maestro de Cancha"
            level <= 30 -> "Líder de Gimnasio"
            else -> "Leyenda Nacional"
        }
    }

    fun parseBadgeIds(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    fun joinBadgeIds(ids: List<String>): String {
        return ids.map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(",")
    }

    fun parseIdList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun winRatePercent(wins: Int, losses: Int): Int {
        val total = wins + losses
        if (total == 0) return 0
        return ((wins * 100f) / total).toInt()
    }

    fun calculateOvr(level: Int, wins: Int, losses: Int): Int {
        val winPct = winRatePercent(wins, losses)
        return (68 + (level * 2) + (winPct / 12)).coerceIn(68, 99)
    }
}
