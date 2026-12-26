package com.example.data

data class GroupStandingRow(
    val groupLetter: String,
    val playerId: String,
    val played: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val pointsFor: Int = 0,
    val pointsAgainst: Int = 0,
    val qualified: Boolean = false
) {
    val diff: Int get() = pointsFor - pointsAgainst
    val standingsPoints: Int get() = wins * 2 + losses // 2 pts por victoria, 1 pt por partido jugado
}

object GroupTournamentLogic {
    val GROUP_LETTERS = listOf("A", "B", "C", "D")

    fun parseGroupLetter(roundName: String): String? {
        val trimmed = roundName.trim()
        if (!trimmed.startsWith("Grupo ", ignoreCase = true)) return null
        val rest = trimmed.removePrefix("Grupo ").trim()
        val token = rest.firstOrNull()?.uppercaseChar()?.toString() ?: return null
        return if (token in GROUP_LETTERS) token else null
    }

    /**
     * Distributes selected players across 4 groups (A-D) when count >= 8 (standard 12 -> 4 groups of 3),
     * or 2 groups (A-B) when count is 4..7.
     */
    fun autoDistributeGroups(playerIds: List<String>, shuffle: Boolean = false): Map<String, List<String>> {
        val unique = playerIds.distinct()
        if (unique.size < 4) return emptyMap()
        val pool = if (shuffle) unique.shuffled() else unique
        val groupCount = if (pool.size >= 8) 4 else 2
        val buckets = LinkedHashMap<String, MutableList<String>>()
        for (i in 0 until groupCount) {
            buckets[GROUP_LETTERS[i]] = mutableListOf()
        }
        pool.forEachIndexed { idx, id ->
            val letter = GROUP_LETTERS[idx % groupCount]
            buckets.getOrPut(letter) { mutableListOf() }.add(id)
        }
        return buckets
    }

    fun buildFixturesAndBracket(groups: Map<String, List<String>>): List<TournamentMatchEntity> {
        val orderedLetters = GROUP_LETTERS.filter { !groups[it].isNullOrEmpty() }
        val result = mutableListOf<TournamentMatchEntity>()

        orderedLetters.forEachIndexed { groupIdx, letter ->
            val members = groups[letter].orEmpty().distinct()
            var fixtureNum = 1
            val baseOrder = (groupIdx + 1) * 100
            for (i in 0 until members.size) {
                for (j in i + 1 until members.size) {
                    result.add(
                        TournamentMatchEntity(
                            id = "tm_grp_${letter.lowercase()}_$fixtureNum",
                            format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                            roundName = "Grupo $letter • J$fixtureNum",
                            roundOrder = baseOrder + fixtureNum,
                            player1Id = members[i],
                            player2Id = members[j]
                        )
                    )
                    fixtureNum++
                }
            }
        }

        val hasFourGroups = orderedLetters.size >= 4
        if (hasFourGroups) {
            result.add(
                TournamentMatchEntity(
                    id = "tm_gqf_1",
                    format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                    roundName = "Cuartos 1 (1°A vs 2°B)",
                    roundOrder = 501,
                    player1Id = null,
                    player2Id = null
                )
            )
            result.add(
                TournamentMatchEntity(
                    id = "tm_gqf_2",
                    format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                    roundName = "Cuartos 2 (1°C vs 2°D)",
                    roundOrder = 502,
                    player1Id = null,
                    player2Id = null
                )
            )
            result.add(
                TournamentMatchEntity(
                    id = "tm_gqf_3",
                    format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                    roundName = "Cuartos 3 (1°B vs 2°A)",
                    roundOrder = 503,
                    player1Id = null,
                    player2Id = null
                )
            )
            result.add(
                TournamentMatchEntity(
                    id = "tm_gqf_4",
                    format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                    roundName = "Cuartos 4 (1°D vs 2°C)",
                    roundOrder = 504,
                    player1Id = null,
                    player2Id = null
                )
            )
            result.add(
                TournamentMatchEntity(
                    id = "tm_gsf_1",
                    format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                    roundName = "Semifinal 1",
                    roundOrder = 601,
                    player1Id = null,
                    player2Id = null
                )
            )
            result.add(
                TournamentMatchEntity(
                    id = "tm_gsf_2",
                    format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                    roundName = "Semifinal 2",
                    roundOrder = 602,
                    player1Id = null,
                    player2Id = null
                )
            )
        } else {
            // 2 groups -> top 2 of each group go straight to Semifinals
            result.add(
                TournamentMatchEntity(
                    id = "tm_gsf_1",
                    format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                    roundName = "Semifinal 1 (1°A vs 2°B)",
                    roundOrder = 601,
                    player1Id = null,
                    player2Id = null
                )
            )
            result.add(
                TournamentMatchEntity(
                    id = "tm_gsf_2",
                    format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                    roundName = "Semifinal 2 (1°B vs 2°A)",
                    roundOrder = 602,
                    player1Id = null,
                    player2Id = null
                )
            )
        }

        result.add(
            TournamentMatchEntity(
                id = "tm_gfinal",
                format = DomainUtils.FORMAT_GROUPS_KNOCKOUT,
                roundName = "GRAN FINAL",
                roundOrder = 701,
                player1Id = null,
                player2Id = null
            )
        )
        return result
    }

    /**
     * Parses score summary formatted as "winnerScore-loserScore" and maps points to player1/player2.
     */
    private fun parseScoreForMatch(match: TournamentMatchEntity): Pair<Int, Int>? {
        val raw = match.scoreSummary?.trim() ?: return null
        val parts = raw.split("-")
        if (parts.size != 2) return null
        val first = parts[0].trim().toIntOrNull() ?: return null
        val second = parts[1].trim().toIntOrNull() ?: return null
        val winnerScore = maxOf(first, second)
        val loserScore = minOf(first, second)
        return if (match.winnerId == match.player1Id) {
            winnerScore to loserScore
        } else {
            loserScore to winnerScore
        }
    }

    fun computeAllGroupStandings(
        matches: List<TournamentMatchEntity>,
        fightersById: Map<String, FighterEntity>
    ): Map<String, List<GroupStandingRow>> {
        val groupMatches = matches.mapNotNull { m ->
            val letter = parseGroupLetter(m.roundName) ?: return@mapNotNull null
            letter to m
        }.groupBy({ it.first }, { it.second })

        val output = LinkedHashMap<String, List<GroupStandingRow>>()
        GROUP_LETTERS.forEach { letter ->
            val gMatches = groupMatches[letter].orEmpty()
            if (gMatches.isEmpty()) return@forEach

            val statsByPlayer = LinkedHashMap<String, GroupStandingRow>()
            gMatches.forEach { m ->
                listOfNotNull(m.player1Id, m.player2Id).forEach { pid ->
                    statsByPlayer.putIfAbsent(pid, GroupStandingRow(groupLetter = letter, playerId = pid))
                }
            }

            gMatches.filter { it.isCompleted && it.player1Id != null && it.player2Id != null }.forEach { m ->
                val p1 = m.player1Id!!
                val p2 = m.player2Id!!
                val parsed = parseScoreForMatch(m)
                val p1Pts = parsed?.first ?: 0
                val p2Pts = parsed?.second ?: 0
                val p1Won = m.winnerId == p1

                val cur1 = statsByPlayer[p1] ?: GroupStandingRow(letter, p1)
                statsByPlayer[p1] = cur1.copy(
                    played = cur1.played + 1,
                    wins = cur1.wins + if (p1Won) 1 else 0,
                    losses = cur1.losses + if (!p1Won) 1 else 0,
                    pointsFor = cur1.pointsFor + p1Pts,
                    pointsAgainst = cur1.pointsAgainst + p2Pts
                )

                val cur2 = statsByPlayer[p2] ?: GroupStandingRow(letter, p2)
                statsByPlayer[p2] = cur2.copy(
                    played = cur2.played + 1,
                    wins = cur2.wins + if (!p1Won) 1 else 0,
                    losses = cur2.losses + if (p1Won) 1 else 0,
                    pointsFor = cur2.pointsFor + p2Pts,
                    pointsAgainst = cur2.pointsAgainst + p1Pts
                )
            }

            val allGroupFinished = gMatches.all { it.isCompleted }
            val sorted = statsByPlayer.values.sortedWith(
                compareByDescending<GroupStandingRow> { it.wins }
                    .thenByDescending { it.diff }
                    .thenByDescending { it.pointsFor }
                    .thenByDescending { fightersById[it.playerId]?.xp ?: 0 }
                    .thenBy { fightersById[it.playerId]?.name ?: it.playerId }
            ).mapIndexed { index, row ->
                row.copy(qualified = allGroupFinished && index < 2)
            }
            output[letter] = sorted
        }
        return output
    }
}
