package com.example.game.model

import com.squareup.moshi.JsonClass

enum class ResourceType(
    val displayName: String,
    val basePrice: Long,
    val emoji: String,
    val category: String
) {
    BAMBOO("Bamboo", 45L, "🎋", "Forest"),
    HERBS("Wild Herbs", 70L, "🌿", "Forest"),
    FISH("River Fish", 65L, "🐟", "River"),
    HONEY("Forest Honey", 120L, "🍯", "Forest"),
    RICE("Rice", 95L, "🌾", "Crop"),
    POTATO("Potato", 60L, "🥔", "Crop"),
    ONION("Onion", 75L, "🧅", "Crop"),
    VEGETABLES("Vegetables", 85L, "🥬", "Crop"),
    MILK("Cow Milk", 140L, "🥛", "Livestock"),
    GOAT_MILK("Goat Milk", 180L, "🧀", "Livestock"),
    EGGS("Farm Eggs", 55L, "🥚", "Livestock"),
    TEXTILES("Textiles", 420L, "🧵", "Industry"),
    GOODS("Tech Goods", 1250L, "📦", "Industry")
}

enum class CropType(
    val displayName: String,
    val seedCost: Long,
    val growSeconds: Float,
    val yieldResource: ResourceType,
    val yieldQty: Int,
    val minLevel: Int
) {
    RICE("Rice", 40L, 14f, ResourceType.RICE, 2, 3),
    POTATO("Potato", 25L, 10f, ResourceType.POTATO, 3, 3),
    ONION("Onion", 30L, 11f, ResourceType.ONION, 2, 3),
    VEGETABLES("Vegetables", 35L, 12f, ResourceType.VEGETABLES, 3, 3)
}

enum class AnimalType(
    val displayName: String,
    val cost: Long,
    val produce: ResourceType,
    val intervalSeconds: Float,
    val minLevel: Int,
    val passiveBonus: Long
) {
    CHICKEN("Chicken", 350L, ResourceType.EGGS, 14f, 4, 15L),
    GOAT("Goat", 950L, ResourceType.GOAT_MILK, 18f, 4, 45L),
    COW("Cow", 2200L, ResourceType.MILK, 20f, 4, 95L)
}

enum class VehicleType(
    val displayName: String,
    val cost: Long,
    val speedMultiplier: Float,
    val minLevel: Int,
    val description: String
) {
    NONE("On Foot", 0L, 1.0f, 1, "Walking barefoot or in old sandals"),
    BICYCLE("Bicycle", 650L, 1.45f, 2, "Quick travel across village dirt paths"),
    TRACTOR("Tractor", 4800L, 1.65f, 4, "Boosts farm harvest yield +50%"),
    PICKUP("Pickup Van", 14000L, 1.95f, 6, "Hauls business cargo faster"),
    LUXURY_SUV("Luxury SUV", 65000L, 2.25f, 7, "Respected businessman ride +approval"),
    LUXURY_SEDAN("Grand Sedan", 280000L, 2.5f, 8, "Executive comfort across city avenues"),
    OFFICIAL_CONVOY("Official Convoy", 1500000L, 2.85f, 12, "Siren-escorted VIP state motorcade")
}

enum class HomeTier(
    val tier: Int,
    val displayName: String,
    val cost: Long,
    val maxEnergy: Int,
    val minLevel: Int,
    val description: String
) {
    MUD_HUT(0, "Mud Hut", 0L, 100, 1, "Small thatched clay hut in the village"),
    BRICK_HOUSE(1, "Brick House", 1800L, 120, 3, "Sturdy pucca home with tiled roof"),
    BUNGALOW(2, "Village Bungalow", 18000L, 140, 5, "Spacious porch & courtyard garden"),
    LUXURY_VILLA(3, "Luxury Villa", 120000L, 165, 7, "Two-storey marble villa with balcony"),
    MANSION(4, "Grand Mansion", 1200000L, 190, 9, "Estate palace with fountains & lawn"),
    OFFICIAL_RESIDENCE(5, "PM Residence", 0L, 220, 15, "Iconic safeguarded national residence")
}

enum class BusinessType(
    val displayName: String,
    val cost: Long,
    val incomePerTick: Long,
    val workerCost: Long,
    val workerBonus: Long,
    val maxWorkers: Int,
    val minLevel: Int,
    val approvalGain: Int,
    val description: String
) {
    GROCERY_SHOP("Grocery Shop", 3200L, 110L, 400L, 55L, 4, 5, 2, "Village kirana shop serving daily needs"),
    FISH_STALL("Fish Business", 4500L, 165L, 500L, 75L, 4, 5, 2, "Fresh river fish market & cold boxes"),
    VEG_MANDI("Vegetable Stall", 3800L, 140L, 450L, 65L, 4, 5, 2, "Fresh farm produce stand in town square"),
    WAREHOUSE("Logistics Warehouse", 16000L, 520L, 1400L, 210L, 5, 6, 3, "Bulk grain & goods storage facility"),
    TRANSPORT_FLEET("Transport Company", 28000L, 950L, 2400L, 380L, 6, 6, 4, "Trucks connecting village to city markets"),
    TEXTILE_FACTORY("Textile Factory", 95000L, 3200L, 6000L, 1100L, 8, 7, 5, "Produces cotton & silk textiles at scale"),
    CITY_TOWER("Commercial Tower", 380000L, 12500L, 18000L, 4200L, 8, 8, 6, "Multi-floor offices & retail plaza"),
    TECH_CONGLOMERATE("Tech Conglomerate", 1800000L, 55000L, 65000L, 18000L, 10, 9, 8, "Nationwide manufacturing & tech empire")
}

enum class WelfareProject(
    val displayName: String,
    val cost: Long,
    val approvalGain: Int,
    val minLevel: Int,
    val category: String,
    val passiveImpact: String
) {
    VILLAGE_WELL("Clean Water Well", 1200L, 4, 4, "Village", "Clean drinking water for village families"),
    GRAIN_AID("Poor Relief Drive", 8000L, 7, 10, "Social", "Free food kits & winter blankets for villagers"),
    VILLAGE_SCHOOL("Village School", 45000L, 10, 10, "Education", "Educates children & raises youth opportunity"),
    RURAL_HOSPITAL("Rural Hospital", 120000L, 13, 10, "Health", "Free checkups & emergency care"),
    PANCHAYAT_ROADS("Paved Roads & Solar", 220000L, 11, 11, "Village", "Solar street lamps & all-weather roads"),
    STATE_HIGHWAY("District Highway", 850000L, 12, 12, "State", "Boosts trade income +20%"),
    FARM_SUBSIDY("Digital Farm Mission", 1400000L, 14, 13, "State", "Modern seeds & direct MSP support"),
    METRO_RAIL("Capital Metro Rail", 3200000L, 16, 14, "State", "Rapid clean transit across districts"),
    GREEN_ENERGY("National Solar Grid", 6500000L, 18, 15, "National", "Clean power for millions of homes"),
    SPACE_MISSION("Bharat Space Leap", 12000000L, 22, 15, "National", "Satellite connectivity & global pride")
}

enum class ElectionTier(
    val title: String,
    val targetLevel: Int,
    val rivalName: String,
    val campaignCost: Long,
    val requiredApproval: Int,
    val seatsLabel: String
) {
    PANCHAYAT("Panchayat Pradhan", 11, "Thakur Vikram", 35000L, 32, "Village Wards"),
    MLA("MLA (District)", 12, "Rao Mahendra", 250000L, 48, "Constituency Booths"),
    MINISTER("State Minister", 13, "Seth Rajendra", 900000L, 62, "Assembly Coalition"),
    CHIEF_MINISTER("Chief Minister", 14, "Neta Devendra", 2600000L, 74, "State Seats"),
    PRIME_MINISTER("Prime Minister of India", 15, "Rival Alliance", 6000000L, 86, "Parliament Seats")
}

enum class WorldRegion(
    val displayName: String,
    val centerX: Float,
    val centerY: Float,
    val colorHex: Long,
    val unlockLevel: Int,
    val subtitle: String
) {
    VILLAGE("Mud Hut Village", 11f, 24f, 0xFFC25B3A, 1, "Home, Neighbor Farms & Well"),
    FOREST("Bamboo & Honey Grove", 11f, 10f, 0xFF2D6A4F, 2, "Legal Bamboo, Herbs & Hives"),
    RIVER("Sacred River Ghat", 11f, 39f, 0xFF0E7C7B, 2, "Fishing Pier & Boating"),
    FARMS("Fertile Farmlands", 24f, 26f, 0xFF65A30D, 3, "Crop Plots & Livestock Pens"),
    MARKET("Village Market Square", 35f, 22f, 0xFFF59E0B, 1, "Mandi, Kirana & Hiring Post"),
    INDUSTRY("Business & Factory Hub", 46f, 34f, 0xFF64748B, 6, "Warehouses, Fleet & Factories"),
    WELFARE("Panchayat & Social Plaza", 46f, 12f, 0xFF22A699, 10, "School, Hospital & Rally Stage"),
    CAPITAL("Capital & Parliament", 58f, 22f, 0xFFD97706, 12, "Grand Dome, Secretariat & Metro")
}

enum class LandmarkActionType {
    HOME_REST,
    LABOR_FARM,
    CHOP_BAMBOO,
    COLLECT_HERBS,
    COLLECT_HONEY,
    FISH_RIVER,
    FARM_PLOT,
    LIVESTOCK_PEN,
    MANDI_MARKET,
    BUSINESS_HUB,
    SHOWROOM_VEHICLES,
    WELFARE_CENTER,
    ELECTION_STAGE,
    PARLIAMENT_HALL,
    NPC_TALK
}

data class LevelSpec(
    val level: Int,
    val title: String,
    val era: String,
    val tagline: String,
    val requiredCash: Long,
    val requiredApproval: Int,
    val objectiveSummary: String,
    val requiredBusinesses: Int = 0,
    val requiredPlots: Int = 0,
    val requiredProjects: Int = 0,
    val requiredElection: ElectionTier? = null,
    val rewardCash: Long = 0L
)

@JsonClass(generateAdapter = true)
data class FarmPlotState(
    val plotId: Int,
    val unlocked: Boolean = false,
    val cropName: String? = null,
    val progress: Float = 0f, // 0f to 1f
    val ready: Boolean = false
)

@JsonClass(generateAdapter = true)
data class BusinessState(
    val typeName: String,
    val owned: Boolean = false,
    val workers: Int = 0
)

@JsonClass(generateAdapter = true)
data class GameSaveData(
    val playerName: String = "Aarav",
    val level: Int = 1,
    val cash: Long = 100L,
    val totalEarned: Long = 100L,
    val energy: Float = 100f,
    val approval: Int = 5,
    val day: Int = 1,
    val timeOfDay: Float = 0.28f, // 0..1 (0.25 = sunrise, 0.5 = noon, 0.78 = sunset)
    val playerX: Float = 10.5f,
    val playerY: Float = 25.5f,
    val homeTier: Int = 0,
    val currentVehicle: String = VehicleType.NONE.name,
    val ownedVehicles: List<String> = listOf(VehicleType.NONE.name),
    val inventory: Map<String, Int> = emptyMap(),
    val farmPlots: List<FarmPlotState> = List(6) { FarmPlotState(plotId = it) },
    val animals: Map<String, Int> = emptyMap(),
    val animalTimers: Map<String, Float> = emptyMap(),
    val businesses: List<BusinessState> = emptyList(),
    val completedProjects: List<String> = emptyList(),
    val wonElections: List<String> = emptyList(),
    val wageShiftsDone: Int = 0,
    val resourcesGathered: Int = 0,
    val cropsHarvested: Int = 0,
    val fishCaught: Int = 0,
    val honeyCollected: Int = 0,
    val rallyCount: Int = 0,
    val marketSalesTotal: Long = 0L,
    val soundEnabled: Boolean = true,
    val reachedPMVictory: Boolean = false,
    val activeSpeechCount: Int = 0
) {
    fun getVehicleEnum(): VehicleType =
        runCatching { VehicleType.valueOf(currentVehicle) }.getOrDefault(VehicleType.NONE)

    fun getHomeEnum(): HomeTier =
        HomeTier.entries.find { it.tier == homeTier } ?: HomeTier.MUD_HUT

    fun ownedBusinessTypes(): Set<BusinessType> =
        businesses.filter { it.owned }.mapNotNull { runCatching { BusinessType.valueOf(it.typeName) }.getOrNull() }.toSet()

    fun getBusinessWorkers(type: BusinessType): Int =
        businesses.find { it.typeName == type.name }?.workers ?: 0

    fun getInventoryCount(type: ResourceType): Int = inventory[type.name] ?: 0

    fun getAnimalCount(type: AnimalType): Int = animals[type.name] ?: 0

    fun hasProject(project: WelfareProject): Boolean = completedProjects.contains(project.name)

    fun hasWonElection(tier: ElectionTier): Boolean = wonElections.contains(tier.name)
}

data class FloatingPopup(
    val id: Long,
    val worldX: Float,
    val worldY: Float,
    val text: String,
    val colorHex: Long,
    val age: Float = 0f,
    val duration: Float = 1.6f
)

data class WorldParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val colorHex: Long,
    val size: Float
)

data class MinigameFishingState(
    val active: Boolean = false,
    val phase: FishingPhase = FishingPhase.CASTING,
    val progress: Float = 0f,
    val biteWindow: Float = 0f,
    val message: String = "Casting line into Sacred River..."
)

enum class FishingPhase { CASTING, WAITING, BITE, CAUGHT, MISSED }

data class MinigameElectionState(
    val active: Boolean = false,
    val tier: ElectionTier = ElectionTier.PANCHAYAT,
    val playerVotes: Int = 50,
    val rivalVotes: Int = 50,
    val secondsLeft: Float = 12f,
    val ralliesTapped: Int = 0,
    val finished: Boolean = false,
    val won: Boolean = false
)

enum class ActiveSheet {
    NONE,
    MISSIONS,
    MARKET,
    EMPIRE,
    FARM_PLOTS,
    POLITICS,
    MAP,
    VEHICLES,
    SETTINGS
}

data class WorldLandmark(
    val id: String,
    val title: String,
    val actionLabel: String,
    val actionType: LandmarkActionType,
    val x: Float,
    val y: Float,
    val radius: Float = 2.8f,
    val region: WorldRegion,
    val minLevel: Int = 1,
    val plotIndex: Int = -1
)

data class NpcVillager(
    val id: Int,
    val name: String,
    val role: String,
    val x: Float,
    val y: Float,
    val homeX: Float,
    val homeY: Float,
    val colorHex: Long,
    val dialogue: List<String>,
    val phaseOffset: Float
)

data class GameUiState(
    val isLoaded: Boolean = false,
    val showTitleScreen: Boolean = true,
    val hasExistingSave: Boolean = false,
    val save: GameSaveData = GameSaveData(),
    val marketPrices: Map<String, Long> = ResourceType.entries.associate { it.name to it.basePrice },
    val marketTrends: Map<String, Int> = ResourceType.entries.associate { it.name to 0 },
    val nearbyLandmark: WorldLandmark? = null,
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val activeNpc: NpcVillager? = null,
    val npcLine: String = "",
    val fishingState: MinigameFishingState = MinigameFishingState(),
    val electionState: MinigameElectionState = MinigameElectionState(),
    val levelUpPopup: LevelSpec? = null,
    val showVictoryModal: Boolean = false,
    val toastMessage: String? = null,
    val zoom: Float = 1.0f,
    val cameraX: Float = 10.5f,
    val cameraY: Float = 25.5f,
    val isMoving: Boolean = false,
    val playerFacing: Float = 0f, // radians
    val walkCycle: Float = 0f,
    val worldTimeSec: Float = 0f,
    val popups: List<FloatingPopup> = emptyList(),
    val particles: List<WorldParticle> = emptyList(),
    val canPromote: Boolean = false,
    val nextLevelSpec: LevelSpec? = null,
    val activeMissionTargetX: Float = 16f,
    val activeMissionTargetY: Float = 27f,
    val activeMissionHint: String = "Work on neighbor's farm to earn daily wages",
    val passiveIncomePerCycle: Long = 0L
)
