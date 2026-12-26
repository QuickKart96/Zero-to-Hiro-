package com.example.game.data

import com.example.game.model.*
import java.util.Locale

object GameCatalog {

    val LEVELS: List<LevelSpec> = listOf(
        LevelSpec(
            level = 1,
            title = "Poor Farmer",
            era = "Village Roots",
            tagline = "Start in your mud hut with ₹100. Work hard for daily wages.",
            requiredCash = 0L,
            requiredApproval = 0,
            objectiveSummary = "Begin your journey in the village",
            rewardCash = 0L
        ),
        LevelSpec(
            level = 2,
            title = "Village Worker",
            era = "Forest & River",
            tagline = "Gather bamboo, herbs, honey & catch fish. Sell at the market.",
            requiredCash = 260L,
            requiredApproval = 5,
            objectiveSummary = "Earn ₹260 by working neighbor's farms & gathering",
            rewardCash = 180L
        ),
        LevelSpec(
            level = 3,
            title = "Small Farmer",
            era = "First Harvest",
            tagline = "Buy your own farmland and cultivate rice, potatoes & onions.",
            requiredCash = 750L,
            requiredApproval = 8,
            objectiveSummary = "Save ₹750 to buy farmland & sell forest goods",
            rewardCash = 350L
        ),
        LevelSpec(
            level = 4,
            title = "Successful Farmer",
            era = "Agri Expansion",
            tagline = "Buy a tractor, expand plots, raise cows, goats & chickens.",
            requiredCash = 2400L,
            requiredApproval = 12,
            requiredPlots = 1,
            objectiveSummary = "Own 1+ farm plot & reach ₹2,400",
            rewardCash = 900L
        ),
        LevelSpec(
            level = 5,
            title = "Village Business Owner",
            era = "Local Commerce",
            tagline = "Open a grocery shop, fish stall & vegetable mandi. Hire staff.",
            requiredCash = 6500L,
            requiredApproval = 16,
            requiredPlots = 2,
            objectiveSummary = "Expand to 2+ farm plots & reach ₹6,500",
            rewardCash = 2000L
        ),
        LevelSpec(
            level = 6,
            title = "Entrepreneur",
            era = "Trade & Logistics",
            tagline = "Build warehouses, run a transport fleet & buy commercial sites.",
            requiredCash = 18000L,
            requiredApproval = 20,
            requiredBusinesses = 1,
            objectiveSummary = "Own 1+ business & reach ₹18,000",
            rewardCash = 5500L
        ),
        LevelSpec(
            level = 7,
            title = "Wealthy Businessman",
            era = "Industry Rise",
            tagline = "Buy luxury vehicles, build a villa & launch your first factory.",
            requiredCash = 65000L,
            requiredApproval = 26,
            requiredBusinesses = 2,
            objectiveSummary = "Own 2+ businesses & reach ₹65,000",
            rewardCash = 18000L
        ),
        LevelSpec(
            level = 8,
            title = "Millionaire",
            era = "City Markets",
            tagline = "Scale multiple enterprises & purchase prime city towers.",
            requiredCash = 220000L,
            requiredApproval = 32,
            requiredBusinesses = 3,
            objectiveSummary = "Own 3+ businesses & reach ₹2.2L",
            rewardCash = 55000L
        ),
        LevelSpec(
            level = 9,
            title = "Billionaire",
            era = "Business Empire",
            tagline = "Lead a vast conglomerate of factories & infrastructure assets.",
            requiredCash = 850000L,
            requiredApproval = 38,
            requiredBusinesses = 4,
            objectiveSummary = "Own 4+ businesses & reach ₹8.5L",
            rewardCash = 180000L
        ),
        LevelSpec(
            level = 10,
            title = "Social Leader",
            era = "Voice of People",
            tagline = "Build schools, hospitals & relief drives to win public trust.",
            requiredCash = 1500000L,
            requiredApproval = 42,
            requiredProjects = 1,
            objectiveSummary = "Complete 1+ welfare project & hit 42% support",
            rewardCash = 250000L
        ),
        LevelSpec(
            level = 11,
            title = "Panchayat Pradhan",
            era = "Village Election",
            tagline = "Campaign in village wards, win the vote & solar-power roads.",
            requiredCash = 2000000L,
            requiredApproval = 48,
            requiredProjects = 2,
            requiredElection = ElectionTier.PANCHAYAT,
            objectiveSummary = "Win Panchayat election & build 2+ welfare works",
            rewardCash = 400000L
        ),
        LevelSpec(
            level = 12,
            title = "MLA (State Legislator)",
            era = "District Leadership",
            tagline = "Represent your constituency, pass bills & construct highways.",
            requiredCash = 3200000L,
            requiredApproval = 56,
            requiredElection = ElectionTier.MLA,
            objectiveSummary = "Win MLA election & hit 56% public support",
            rewardCash = 750000L
        ),
        LevelSpec(
            level = 13,
            title = "State Minister",
            era = "Cabinet Vision",
            tagline = "Manage state treasury, modern farm subsidies & industrial hubs.",
            requiredCash = 5200000L,
            requiredApproval = 66,
            requiredProjects = 4,
            requiredElection = ElectionTier.MINISTER,
            objectiveSummary = "Win Minister seat & finish 4+ welfare works",
            rewardCash = 1200000L
        ),
        LevelSpec(
            level = 14,
            title = "Chief Minister",
            era = "State Governance",
            tagline = "Lead the state with metro rail, clean energy & thriving trade.",
            requiredCash = 8500000L,
            requiredApproval = 76,
            requiredProjects = 5,
            requiredElection = ElectionTier.CHIEF_MINISTER,
            objectiveSummary = "Win Chief Minister election & 5+ projects",
            rewardCash = 2500000L
        ),
        LevelSpec(
            level = 15,
            title = "Prime Minister of India",
            era = "National Legacy",
            tagline = "Win the general election and lead the nation into a golden era!",
            requiredCash = 12000000L,
            requiredApproval = 86,
            requiredProjects = 6,
            requiredElection = ElectionTier.PRIME_MINISTER,
            objectiveSummary = "Win General Election & achieve 86% support",
            rewardCash = 10000000L
        )
    )

    fun getLevelSpec(level: Int): LevelSpec =
        LEVELS.find { it.level == level } ?: LEVELS.last()

    fun getNextLevelSpec(currentLevel: Int): LevelSpec? =
        if (currentLevel >= 15) null else LEVELS.find { it.level == currentLevel + 1 }

    fun canPromote(save: GameSaveData): Boolean {
        val next = getNextLevelSpec(save.level) ?: return false
        val ownedBusinesses = save.ownedBusinessTypes().size
        val unlockedPlots = save.farmPlots.count { it.unlocked }
        val projects = save.completedProjects.size
        val electionOk = next.requiredElection == null || save.hasWonElection(next.requiredElection)
        return save.cash >= next.requiredCash &&
            save.approval >= next.requiredApproval &&
            ownedBusinesses >= next.requiredBusinesses &&
            unlockedPlots >= next.requiredPlots &&
            projects >= next.requiredProjects &&
            electionOk
    }

    fun getLevelRequirementsList(save: GameSaveData, next: LevelSpec): List<RequirementStatus> {
        val list = mutableListOf<RequirementStatus>()
        list.add(
            RequirementStatus(
                label = "Wealth ${formatRupees(next.requiredCash)}",
                current = formatRupees(save.cash),
                met = save.cash >= next.requiredCash,
                progress = if (next.requiredCash <= 0) 1f else (save.cash.toFloat() / next.requiredCash).coerceIn(0f, 1f)
            )
        )
        list.add(
            RequirementStatus(
                label = "Support ${next.requiredApproval}%",
                current = "${save.approval}%",
                met = save.approval >= next.requiredApproval,
                progress = if (next.requiredApproval <= 0) 1f else (save.approval.toFloat() / next.requiredApproval).coerceIn(0f, 1f)
            )
        )
        if (next.requiredPlots > 0) {
            val count = save.farmPlots.count { it.unlocked }
            list.add(
                RequirementStatus(
                    label = "${next.requiredPlots} Farm Plots",
                    current = "$count/${next.requiredPlots}",
                    met = count >= next.requiredPlots,
                    progress = (count.toFloat() / next.requiredPlots).coerceIn(0f, 1f)
                )
            )
        }
        if (next.requiredBusinesses > 0) {
            val count = save.ownedBusinessTypes().size
            list.add(
                RequirementStatus(
                    label = "${next.requiredBusinesses} Businesses",
                    current = "$count/${next.requiredBusinesses}",
                    met = count >= next.requiredBusinesses,
                    progress = (count.toFloat() / next.requiredBusinesses).coerceIn(0f, 1f)
                )
            )
        }
        if (next.requiredProjects > 0) {
            val count = save.completedProjects.size
            list.add(
                RequirementStatus(
                    label = "${next.requiredProjects} Welfare Projects",
                    current = "$count/${next.requiredProjects}",
                    met = count >= next.requiredProjects,
                    progress = (count.toFloat() / next.requiredProjects).coerceIn(0f, 1f)
                )
            )
        }
        if (next.requiredElection != null) {
            val won = save.hasWonElection(next.requiredElection)
            list.add(
                RequirementStatus(
                    label = "Win ${next.requiredElection.title}",
                    current = if (won) "Won" else "Pending",
                    met = won,
                    progress = if (won) 1f else 0f
                )
            )
        }
        return list
    }

    fun getMissionGuidance(save: GameSaveData): Triple<Float, Float, String> {
        val next = getNextLevelSpec(save.level)
            ?: return Triple(58f, 22f, "Lead India at Parliament & complete National Missions!")
        if (canPromote(save)) {
            return Triple(save.playerX, save.playerY, "Tap PROMOTE to become ${next.title}!")
        }
        val election = next.requiredElection
        if (election != null && !save.hasWonElection(election)) {
            return if (save.approval < election.requiredApproval) {
                Triple(46f, 12f, "Build Welfare Projects for ${election.requiredApproval}% support")
            } else {
                Triple(
                    if (election.targetLevel >= 12) 58f else 48f,
                    if (election.targetLevel >= 12) 22f else 13f,
                    "Campaign & win ${election.title} election!"
                )
            }
        }
        if (next.requiredPlots > save.farmPlots.count { it.unlocked }) {
            return Triple(24f, 26f, "Visit Farmlands to unlock plot #${save.farmPlots.count { it.unlocked } + 1}")
        }
        if (next.requiredBusinesses > save.ownedBusinessTypes().size) {
            return Triple(45f, 33f, "Open a business in Market or Industry Hub")
        }
        if (next.requiredProjects > save.completedProjects.size) {
            return Triple(46f, 12f, "Build Welfare Projects at Social Plaza")
        }
        return when (save.level) {
            1 -> Triple(16.5f, 26.5f, "Work Neighbor Farm for daily wages (₹${save.cash}/₹${next.requiredCash})")
            2 -> if (save.inventory.values.sum() > 0) {
                Triple(35f, 22f, "Sell Bamboo, Fish or Honey at Village Market")
            } else {
                Triple(11f, 11f, "Gather Bamboo/Honey in Forest or Fish at River")
            }
            3, 4 -> Triple(24f, 26f, "Grow crops & tend livestock for ${formatRupees(next.requiredCash)}")
            5 -> Triple(35f, 22f, "Open Village Shops & grow income")
            6, 7, 8, 9 -> Triple(46f, 34f, "Expand Factories & Businesses in Industry Hub")
            else -> Triple(58f, 22f, "Lead from Parliament & boost public support")
        }
    }

    fun calculatePassiveIncome(save: GameSaveData): Long {
        var total = 0L
        save.businesses.filter { it.owned }.forEach { state ->
            val type = runCatching { BusinessType.valueOf(state.typeName) }.getOrNull() ?: return@forEach
            total += type.incomePerTick + (state.workers * type.workerBonus)
        }
        AnimalType.entries.forEach { animal ->
            total += save.getAnimalCount(animal) * animal.passiveBonus
        }
        if (save.hasProject(WelfareProject.STATE_HIGHWAY)) {
            total = (total * 1.20f).toLong()
        }
        if (save.hasProject(WelfareProject.FARM_SUBSIDY)) {
            total = (total * 1.15f).toLong()
        }
        if (save.hasProject(WelfareProject.GREEN_ENERGY)) {
            total = (total * 1.25f).toLong()
        }
        return total
    }

    fun formatRupees(amount: Long): String {
        val abs = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            abs >= 10_000_000L -> String.format(Locale.US, "%s₹%.2fCr", sign, abs / 10_000_000.0)
            abs >= 100_000L -> String.format(Locale.US, "%s₹%.2fL", sign, abs / 100_000.0)
            abs >= 1_000L -> String.format(Locale.US, "%s₹%,d", sign, abs)
            else -> "$sign₹$abs"
        }
    }

    fun formatCompact(amount: Long): String {
        val abs = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            abs >= 10_000_000L -> String.format(Locale.US, "%s₹%.1fCr", sign, abs / 10_000_000.0)
            abs >= 100_000L -> String.format(Locale.US, "%s₹%.1fL", sign, abs / 100_000.0)
            abs >= 10_000L -> String.format(Locale.US, "%s₹%.1fK", sign, abs / 1_000.0)
            else -> "$sign₹$abs"
        }
    }

    fun getPlotCost(plotIndex: Int): Long = when (plotIndex) {
        0 -> 500L
        1 -> 1200L
        2 -> 2800L
        3 -> 6000L
        4 -> 14000L
        else -> 28000L
    }

    fun formatClock(timeOfDay: Float): String {
        val totalMinutes = ((timeOfDay % 1f) * 24f * 60f).toInt()
        val hour24 = (totalMinutes / 60) % 24
        val minute = (totalMinutes % 60 / 15) * 15
        val suffix = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, suffix)
    }
}

data class RequirementStatus(
    val label: String,
    val current: String,
    val met: Boolean,
    val progress: Float
)
