package com.example.game.engine

import com.example.game.model.LandmarkActionType
import com.example.game.model.NpcVillager
import com.example.game.model.WorldLandmark
import com.example.game.model.WorldRegion
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

enum class TileType {
    GRASS,
    FOREST_FLOOR,
    DIRT_ROAD,
    ASPHALT_ROAD,
    BOULEVARD,
    WATER,
    SAND,
    PLAZA_STONE,
    MARBLE,
    PIER
}

enum class PropType {
    PALM_TREE,
    BANYAN_TREE,
    BAMBOO_CLUSTER,
    BUSH,
    MARIGOLD_ARCH,
    STREET_LAMP,
    ROCK,
    LOTUS_PAD,
    FLOWER_PATCH,
    BEE_HIVE_TREE
}

data class WorldProp(
    val type: PropType,
    val x: Float,
    val y: Float,
    val scale: Float = 1f,
    val seed: Float = 0f
)

object WorldMap {
    const val WORLD_WIDTH = 66
    const val WORLD_HEIGHT = 48

    val LANDMARKS: List<WorldLandmark> = listOf(
        // Village (West)
        WorldLandmark(
            id = "home",
            title = "Your Home",
            actionLabel = "REST & HEAL",
            actionType = LandmarkActionType.HOME_REST,
            x = 9.5f, y = 23.0f, radius = 3.0f,
            region = WorldRegion.VILLAGE
        ),
        WorldLandmark(
            id = "neighbor_farm",
            title = "Neighbor's Farm",
            actionLabel = "WORK (₹35-55)",
            actionType = LandmarkActionType.LABOR_FARM,
            x = 16.5f, y = 27.0f, radius = 3.2f,
            region = WorldRegion.VILLAGE
        ),

        // Forest & Honey Grove (North-West)
        WorldLandmark(
            id = "bamboo_grove",
            title = "Bamboo Grove",
            actionLabel = "CUT BAMBOO",
            actionType = LandmarkActionType.CHOP_BAMBOO,
            x = 9.5f, y = 10.5f, radius = 3.2f,
            region = WorldRegion.FOREST, minLevel = 1
        ),
        WorldLandmark(
            id = "herb_patch",
            title = "Medicinal Herbs",
            actionLabel = "GATHER HERBS",
            actionType = LandmarkActionType.COLLECT_HERBS,
            x = 16.5f, y = 10.0f, radius = 3.0f,
            region = WorldRegion.FOREST, minLevel = 2
        ),
        WorldLandmark(
            id = "honey_hive",
            title = "Forest Honey Hives",
            actionLabel = "COLLECT HONEY",
            actionType = LandmarkActionType.COLLECT_HONEY,
            x = 13.0f, y = 6.5f, radius = 3.0f,
            region = WorldRegion.FOREST, minLevel = 2
        ),

        // Sacred River Ghat (South-West)
        WorldLandmark(
            id = "fishing_ghat",
            title = "Sacred River Ghat",
            actionLabel = "FISH NOW",
            actionType = LandmarkActionType.FISH_RIVER,
            x = 11.5f, y = 36.8f, radius = 3.5f,
            region = WorldRegion.RIVER, minLevel = 1
        ),

        // Fertile Farmlands (Center-West) - 6 plots
        WorldLandmark("plot_0", "Farm Plot 1", "FARM PLOT", LandmarkActionType.FARM_PLOT, 22.0f, 22.0f, 2.5f, WorldRegion.FARMS, 3, 0),
        WorldLandmark("plot_1", "Farm Plot 2", "FARM PLOT", LandmarkActionType.FARM_PLOT, 26.0f, 22.0f, 2.5f, WorldRegion.FARMS, 3, 1),
        WorldLandmark("plot_2", "Farm Plot 3", "FARM PLOT", LandmarkActionType.FARM_PLOT, 22.0f, 26.5f, 2.5f, WorldRegion.FARMS, 3, 2),
        WorldLandmark("plot_3", "Farm Plot 4", "FARM PLOT", LandmarkActionType.FARM_PLOT, 26.0f, 26.5f, 2.5f, WorldRegion.FARMS, 3, 3),
        WorldLandmark("plot_4", "Farm Plot 5", "FARM PLOT", LandmarkActionType.FARM_PLOT, 22.0f, 31.0f, 2.5f, WorldRegion.FARMS, 4, 4),
        WorldLandmark("plot_5", "Farm Plot 6", "FARM PLOT", LandmarkActionType.FARM_PLOT, 26.0f, 31.0f, 2.5f, WorldRegion.FARMS, 4, 5),

        // Livestock Pen
        WorldLandmark(
            id = "livestock_pen",
            title = "Livestock Farm",
            actionLabel = "LIVESTOCK",
            actionType = LandmarkActionType.LIVESTOCK_PEN,
            x = 24.0f, y = 16.5f, radius = 3.2f,
            region = WorldRegion.FARMS, minLevel = 4
        ),

        // Village Market Square (Center)
        WorldLandmark(
            id = "mandi_market",
            title = "Mandi Market",
            actionLabel = "TRADE GOODS",
            actionType = LandmarkActionType.MANDI_MARKET,
            x = 35.0f, y = 21.5f, radius = 3.4f,
            region = WorldRegion.MARKET
        ),
        WorldLandmark(
            id = "vehicle_showroom",
            title = "Wheels Showroom",
            actionLabel = "VEHICLES",
            actionType = LandmarkActionType.SHOWROOM_VEHICLES,
            x = 35.5f, y = 28.5f, radius = 3.2f,
            region = WorldRegion.MARKET
        ),

        // Industry & Business Hub (Center-East South)
        WorldLandmark(
            id = "business_hub",
            title = "Empire & Factories",
            actionLabel = "BUILD EMPIRE",
            actionType = LandmarkActionType.BUSINESS_HUB,
            x = 45.5f, y = 33.0f, radius = 3.8f,
            region = WorldRegion.INDUSTRY, minLevel = 5
        ),

        // Social Welfare & Panchayat Plaza (Center-East North)
        WorldLandmark(
            id = "welfare_center",
            title = "Welfare & Schools",
            actionLabel = "WELFARE HUB",
            actionType = LandmarkActionType.WELFARE_CENTER,
            x = 44.5f, y = 11.5f, radius = 3.6f,
            region = WorldRegion.WELFARE
        ),
        WorldLandmark(
            id = "election_stage",
            title = "Panchayat Rally Stage",
            actionLabel = "ELECTION",
            actionType = LandmarkActionType.ELECTION_STAGE,
            x = 50.0f, y = 13.0f, radius = 3.4f,
            region = WorldRegion.WELFARE
        ),

        // Capital City & Parliament (East)
        WorldLandmark(
            id = "parliament",
            title = "Grand Parliament",
            actionLabel = "GOVERN & LEAD",
            actionType = LandmarkActionType.PARLIAMENT_HALL,
            x = 58.0f, y = 22.0f, radius = 4.4f,
            region = WorldRegion.CAPITAL
        )
    )

    val INITIAL_NPCS: List<NpcVillager> = listOf(
        NpcVillager(
            id = 1,
            name = "Kaka Ramesh",
            role = "Village Elder",
            x = 12.8f, y = 24.5f, homeX = 12.8f, homeY = 24.5f,
            colorHex = 0xFFE2D4B7,
            dialogue = listOf(
                "Every mighty banyan tree begins as a humble seed, beta. Work steadily on the farm!",
                "Once you gather ₹260, explore the Bamboo Grove up north and River Ghat down south.",
                "Our village needs a leader who truly knows the soil. Never forget your roots."
            ),
            phaseOffset = 0.2f
        ),
        NpcVillager(
            id = 2,
            name = "Sunita Didi",
            role = "Mandi Trader",
            x = 33.0f, y = 23.0f, homeX = 33.0f, homeY = 23.0f,
            colorHex = 0xFFEA580C,
            dialogue = listOf(
                "Prices swing every new morning! Watch the green ▲ arrows before selling big batches.",
                "Fresh river fish and golden forest honey fetch top rupees from town buyers!",
                "Buy your own kirana shop at Level 5 and let your money work while you rest."
            ),
            phaseOffset = 1.4f
        ),
        NpcVillager(
            id = 3,
            name = "Forest Officer Arjun",
            role = "Eco Ranger",
            x = 12.0f, y = 13.0f, homeX = 12.0f, homeY = 13.0f,
            colorHex = 0xFF15803D,
            dialogue = listOf(
                "Harvest only mature bamboo poles legally so our green grove thrives forever.",
                "Wear care near the honey hives — collect gently for pure golden honey!"
            ),
            phaseOffset = 2.6f
        ),
        NpcVillager(
            id = 4,
            name = "Meera Devi",
            role = "Social Organizer",
            x = 42.0f, y = 14.0f, homeX = 42.0f, homeY = 14.0f,
            colorHex = 0xFF0E7C7B,
            dialogue = listOf(
                "Wealth means little until a village has clean wells, schools, and a hospital.",
                "Build trust through welfare projects and the people will carry you to Parliament!"
            ),
            phaseOffset = 3.8f
        ),
        NpcVillager(
            id = 5,
            name = "Mohan Bhai",
            role = "Tractor Mechanic",
            x = 36.8f, y = 26.8f, homeX = 36.8f, homeY = 26.8f,
            colorHex = 0xFF3B82F6,
            dialogue = listOf(
                "A bicycle saves hours every day! Save up for a tractor to boost every harvest by +50%.",
                "From mud paths to highways — your ride tells the story of your rise!"
            ),
            phaseOffset = 5.0f
        )
    )

    fun getTileType(x: Int, y: Int): TileType {
        // River winding across the south-west and south
        val riverCenterY = 39.5f + sin(x * 0.14f) * 1.9f
        if (x in 0..34 && y > riverCenterY && y < riverCenterY + 6.5f) {
            return TileType.WATER
        }
        // Wooden fishing pier
        if (x in 10..12 && y in 36..40) {
            return TileType.PIER
        }
        // Sandy riverbank
        if (x in 0..36 && y >= riverCenterY - 1.5f && y <= riverCenterY + 0.2f) {
            return TileType.SAND
        }

        // Grand Capital Marble Boulevard
        if (x in 52..63 && y in 16..28) {
            if (x in 54..61 && y in 18..26) return TileType.MARBLE
            return TileType.BOULEVARD
        }

        // Asphalt East-West Highway (Market -> Capital)
        if (y in 21..23 && x in 32..54) return TileType.ASPHALT_ROAD
        // Asphalt branches to Welfare & Industry
        if (x in 44..47 && y in 11..35) return TileType.ASPHALT_ROAD
        // Market Plaza Stone
        if (x in 31..39 && y in 18..29) return TileType.PLAZA_STONE
        // Welfare Stone Plaza
        if (x in 41..52 && y in 8..15) return TileType.PLAZA_STONE
        // Industry Stone Concrete
        if (x in 41..52 && y in 29..39) return TileType.PLAZA_STONE

        // Dirt roads connecting village -> forest -> river -> farms -> market
        if (y in 22..24 && x in 6..32) return TileType.DIRT_ROAD
        if (x in 10..12 && y in 8..36) return TileType.DIRT_ROAD
        if (y in 26..28 && x in 12..28) return TileType.DIRT_ROAD
        if (x in 23..25 && y in 16..31) return TileType.DIRT_ROAD
        if (y in 10..12 && x in 10..18) return TileType.DIRT_ROAD

        // Lush forest floor NW
        if (x in 2..20 && y in 2..16) return TileType.FOREST_FLOOR

        return TileType.GRASS
    }

    fun isWalkable(x: Float, y: Float): Boolean {
        if (x < 2.2f || x > WORLD_WIDTH - 2.2f || y < 2.2f || y > WORLD_HEIGHT - 2.2f) return false
        val tx = x.toInt()
        val ty = y.toInt()
        val tile = getTileType(tx, ty)
        return tile != TileType.WATER
    }

    val PROPS: List<WorldProp> by lazy {
        val list = mutableListOf<WorldProp>()
        var seedCounter = 1

        fun nextSeed(): Float {
            seedCounter = (seedCounter * 1103515245 + 12345) and 0x7FFFFFFF
            return (seedCounter % 1000) / 1000f
        }

        fun clearOfLandmarks(px: Float, py: Float, pad: Float = 3.2f): Boolean {
            return LANDMARKS.none { hypot(it.x - px, it.y - py) < pad }
        }

        // Dense bamboo grove in NW
        for (i in 0..22) {
            val px = 3.5f + nextSeed() * 15f
            val py = 3.0f + nextSeed() * 11.5f
            if (getTileType(px.toInt(), py.toInt()) == TileType.FOREST_FLOOR && clearOfLandmarks(px, py, 2.2f)) {
                val type = when {
                    i % 5 == 0 -> PropType.BEE_HIVE_TREE
                    i % 3 == 0 -> PropType.BANYAN_TREE
                    else -> PropType.BAMBOO_CLUSTER
                }
                list.add(WorldProp(type, px, py, 0.85f + nextSeed() * 0.4f, nextSeed()))
            }
        }

        // Village coconut palms & banyan
        val villageTrees = listOf(
            5.5f to 20.5f, 6.2f to 26.5f, 14.5f to 20.5f, 18.0f to 20.0f,
            4.5f to 31.0f, 16.5f to 32.5f, 7.5f to 34.5f, 15.0f to 34.5f,
            19.5f to 16.5f, 29.0f to 15.5f, 29.5f to 33.5f, 19.5f to 34.5f,
            2.5f to 23.0f, 3.0f to 16.0f, 27.5f to 11.5f, 31.5f to 12.0f
        )
        villageTrees.forEachIndexed { idx, (tx, ty) ->
            val type = if (idx % 3 == 0) PropType.BANYAN_TREE else PropType.PALM_TREE
            list.add(WorldProp(type, tx, ty, 0.9f + (idx % 3) * 0.14f, idx * 0.37f))
        }

        // Street lamps along main asphalt highway & plazas
        listOf(33f to 20.2f, 39f to 20.2f, 44f to 20.2f, 50f to 20.2f, 53f to 18f, 53f to 26f,
            42f to 15.2f, 49f to 15.2f, 42f to 28.5f, 49f to 28.5f).forEachIndexed { i, (lx, ly) ->
            list.add(WorldProp(PropType.STREET_LAMP, lx, ly, 1f, i * 0.2f))
        }

        // Marigold decorative arches entering Market & Parliament
        list.add(WorldProp(PropType.MARIGOLD_ARCH, 31.5f, 22.0f, 1f, 0f))
        list.add(WorldProp(PropType.MARIGOLD_ARCH, 53.0f, 22.0f, 1.15f, 0.5f))

        // Lotus pads on the river
        for (i in 0..14) {
            val rx = 3.5f + i * 2.1f
            val ry = 40.5f + sin(rx * 0.14f) * 1.9f + (nextSeed() - 0.5f) * 3.0f
            if (getTileType(rx.toInt(), ry.toInt()) == TileType.WATER) {
                list.add(WorldProp(PropType.LOTUS_PAD, rx, ry, 0.8f + nextSeed() * 0.5f, nextSeed()))
            }
        }

        // Flower patches & bushes across open grass
        for (i in 0..38) {
            val fx = 3.5f + nextSeed() * 58f
            val fy = 3.5f + nextSeed() * 34f
            val t = getTileType(fx.toInt(), fy.toInt())
            if ((t == TileType.GRASS || t == TileType.FOREST_FLOOR) && clearOfLandmarks(fx, fy, 3.0f)) {
                val pType = when (i % 4) {
                    0 -> PropType.FLOWER_PATCH
                    1 -> PropType.BUSH
                    2 -> PropType.PALM_TREE
                    else -> PropType.ROCK
                }
                if (pType != PropType.PALM_TREE || abs(fx - 24f) > 5f) {
                    list.add(WorldProp(pType, fx, fy, 0.75f + nextSeed() * 0.45f, nextSeed()))
                }
            }
        }

        // Ornamental trees flanking Capital Boulevard
        for (cy in listOf(13.5f, 30.5f)) {
            for (cx in listOf(55f, 58f, 61f)) {
                list.add(WorldProp(PropType.PALM_TREE, cx, cy, 1.05f, cx * 0.1f))
            }
        }

        list
    }
}
