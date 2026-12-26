package com.example.game.engine

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.model.*
import kotlin.math.*

/**
 * High-craft 2.5D/3D Isometric Depth-Sorted Open World Renderer.
 * All drawing uses dynamic DrawScope dimensions and smooth world-to-screen projection.
 */
object WorldRenderer {

    private const val TILE_W = 54f
    private const val TILE_H = 27f

    fun worldToScreen(
        wx: Float,
        wy: Float,
        wz: Float = 0f,
        camX: Float,
        camY: Float,
        zoom: Float,
        centerX: Float,
        centerY: Float
    ): Offset {
        val dx = wx - camX
        val dy = wy - camY
        val sx = centerX + (dx - dy) * (TILE_W * 0.5f * zoom)
        val sy = centerY + (dx + dy) * (TILE_H * 0.5f * zoom) - wz * zoom
        return Offset(sx, sy)
    }

    fun screenToWorld(
        sx: Float,
        sy: Float,
        camX: Float,
        camY: Float,
        zoom: Float,
        centerX: Float,
        centerY: Float
    ): Offset {
        val px = (sx - centerX) / (TILE_W * 0.5f * zoom)
        val py = (sy - centerY) / (TILE_H * 0.5f * zoom)
        val dx = (px + py) * 0.5f
        val dy = (py - px) * 0.5f
        return Offset(camX + dx, camY + dy)
    }

    private data class DrawItem(val depth: Float, val draw: DrawScope.() -> Unit)

    fun render(
        scope: DrawScope,
        uiState: GameUiState,
        npcs: List<NpcVillager>,
        tapTarget: Offset?
    ) = with(scope) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val z = uiState.zoom
        val camX = uiState.cameraX
        val camY = uiState.cameraY
        val time = uiState.worldTimeSec
        val save = uiState.save

        // 1. Atmospheric sky/earth backdrop
        val dayPhase = save.timeOfDay
        val nightAmount = calculateNightFactor(dayPhase)
        val bgTop = lerpColor(Color(0xFF1A4736), Color(0xFF0A1622), nightAmount)
        val bgBot = lerpColor(Color(0xFF285C43), Color(0xFF102430), nightAmount)
        drawRect(
            brush = Brush.verticalGradient(listOf(bgTop, bgBot))
        )

        // 2. Visible terrain tiles (culled to screen bounds for silky 60 FPS)
        val minTx = (camX - 24f / z).toInt().coerceAtLeast(0)
        val maxTx = (camX + 24f / z).toInt().coerceAtMost(WorldMap.WORLD_WIDTH - 1)
        val minTy = (camY - 24f / z).toInt().coerceAtLeast(0)
        val maxTy = (camY + 24f / z).toInt().coerceAtMost(WorldMap.WORLD_HEIGHT - 1)

        val diamond = Path()
        val hw = TILE_W * 0.5f * z
        val hh = TILE_H * 0.5f * z

        for (tx in minTx..maxTx) {
            for (ty in minTy..maxTy) {
                val p = worldToScreen(tx + 0.5f, ty + 0.5f, 0f, camX, camY, z, cx, cy)
                if (p.x < -hw * 2 || p.x > w + hw * 2 || p.y < -hh * 2 || p.y > h + hh * 2) continue

                val tile = WorldMap.getTileType(tx, ty)
                val jitter = ((tx * 37 + ty * 17) % 10) * 0.008f
                val baseColor = when (tile) {
                    TileType.GRASS -> Color(
                        (0.32f + jitter).coerceAtMost(1f),
                        (0.56f + jitter).coerceAtMost(1f),
                        (0.24f + jitter * 0.5f).coerceAtMost(1f)
                    )
                    TileType.FOREST_FLOOR -> Color(
                        (0.18f + jitter).coerceAtMost(1f),
                        (0.41f + jitter).coerceAtMost(1f),
                        (0.20f + jitter * 0.5f).coerceAtMost(1f)
                    )
                    TileType.DIRT_ROAD -> Color(0xFFC08E57)
                    TileType.ASPHALT_ROAD -> Color(0xFF3E4752)
                    TileType.BOULEVARD -> Color(0xFFD6BE96)
                    TileType.SAND -> Color(0xFFD9C08B)
                    TileType.PLAZA_STONE -> Color(0xFFC9B79C)
                    TileType.MARBLE -> if ((tx + ty) % 2 == 0) Color(0xFFF3ECE0) else Color(0xFFE7DAC5)
                    TileType.PIER -> Color(0xFF8A5A32)
                    TileType.WATER -> {
                        val wave = (sin(time * 2.1f + tx * 0.9f + ty * 0.7f) + 1f) * 0.5f
                        lerpColor(Color(0xFF0E7490), Color(0xFF22A699), wave * 0.6f)
                    }
                }

                diamond.reset()
                diamond.moveTo(p.x, p.y - hh - 0.6f)
                diamond.lineTo(p.x + hw + 0.6f, p.y)
                diamond.lineTo(p.x, p.y + hh + 0.6f)
                diamond.lineTo(p.x - hw - 0.6f, p.y)
                diamond.close()
                drawPath(diamond, baseColor)

                // Road lane dashes
                if (tile == TileType.ASPHALT_ROAD && (tx % 2 == 0) && ty == 22) {
                    drawLine(
                        color = Color(0xFFFBBF24).copy(alpha = 0.65f),
                        start = Offset(p.x - hw * 0.25f, p.y - hh * 0.25f),
                        end = Offset(p.x + hw * 0.25f, p.y + hh * 0.25f),
                        strokeWidth = 2f * z
                    )
                }
                // Animated water shimmer lines & swimming fish silhouettes
                if (tile == TileType.WATER && (tx + ty) % 3 == 0) {
                    val shimmer = sin(time * 3f + tx * 1.4f + ty) * 6f * z
                    drawLine(
                        color = Color.White.copy(alpha = 0.25f),
                        start = Offset(p.x - 8f * z + shimmer, p.y),
                        end = Offset(p.x + 8f * z + shimmer, p.y),
                        strokeWidth = 1.6f * z
                    )
                    if ((tx * 7 + ty) % 11 == 0) {
                        val fx = sin(time * 1.4f + tx) * 9f * z
                        drawOval(
                            color = Color(0xFF064E3B).copy(alpha = 0.45f),
                            topLeft = Offset(p.x + fx - 5f * z, p.y - 2f * z),
                            size = Size(10f * z, 4f * z)
                        )
                    }
                }
                // Subtle plank lines on wooden fishing pier
                if (tile == TileType.PIER) {
                    drawLine(
                        color = Color(0xFF5D3A1A),
                        start = Offset(p.x - hw * 0.5f, p.y),
                        end = Offset(p.x + hw * 0.5f, p.y),
                        strokeWidth = 1.5f * z
                    )
                }
            }
        }

        // 3. Draw tap-to-walk ripple indicator on ground
        if (tapTarget != null) {
            val tp = worldToScreen(tapTarget.x, tapTarget.y, 0f, camX, camY, z, cx, cy)
            val pulse = (sin(time * 8f) + 1f) * 0.5f
            drawOval(
                color = Color(0xFFFACC15).copy(alpha = 0.45f + pulse * 0.35f),
                topLeft = Offset(tp.x - (14f + pulse * 8f) * z, tp.y - (7f + pulse * 4f) * z),
                size = Size((28f + pulse * 16f) * z, (14f + pulse * 8f) * z),
                style = Stroke(width = 2.5f * z)
            )
        }

        // 4. Draw golden highlight ring on nearby landmark
        uiState.nearbyLandmark?.let { lm ->
            val lp = worldToScreen(lm.x, lm.y, 0f, camX, camY, z, cx, cy)
            val pulse = (sin(time * 5.2f) + 1f) * 0.5f
            val r = (lm.radius * 18f + pulse * 6f) * z
            drawOval(
                color = Color(0xFFFBBF24).copy(alpha = 0.3f + pulse * 0.25f),
                topLeft = Offset(lp.x - r, lp.y - r * 0.5f),
                size = Size(r * 2f, r),
                style = Stroke(width = 3.2f * z)
            )
            drawOval(
                color = Color(0xFFFACC15).copy(alpha = 0.14f),
                topLeft = Offset(lp.x - r, lp.y - r * 0.5f),
                size = Size(r * 2f, r)
            )
        }

        // 5. Draw subtle diegetic mission compass arrow around player pointing to objective
        val playerScreen = worldToScreen(save.playerX, save.playerY, 0f, camX, camY, z, cx, cy)
        val missionDx = uiState.activeMissionTargetX - save.playerX
        val missionDy = uiState.activeMissionTargetY - save.playerY
        if (hypot(missionDx, missionDy) > 3.2f) {
            val targetScreen = worldToScreen(
                uiState.activeMissionTargetX,
                uiState.activeMissionTargetY,
                0f, camX, camY, z, cx, cy
            )
            val ang = atan2(targetScreen.y - playerScreen.y, targetScreen.x - playerScreen.x)
            val arrowDist = 42f * z
            val ax = playerScreen.x + cos(ang) * arrowDist
            val ay = playerScreen.y + sin(ang) * (arrowDist * 0.65f)
            val arrowPath = Path().apply {
                moveTo(ax + cos(ang) * 11f * z, ay + sin(ang) * 11f * z)
                lineTo(ax + cos(ang + 2.4f) * 8f * z, ay + sin(ang + 2.4f) * 8f * z)
                lineTo(ax + cos(ang - 2.4f) * 8f * z, ay + sin(ang - 2.4f) * 8f * z)
                close()
            }
            drawPath(arrowPath, Color(0xFFFACC15))
            drawPath(arrowPath, Color(0xFF133A2E), style = Stroke(width = 1.6f * z))
        }

        // 6. Build depth-sorted draw queue (props, buildings, farm plots, animals, NPCs, player)
        val queue = ArrayList<DrawItem>(160)

        fun isOnScreen(p: Offset, margin: Float = 160f): Boolean =
            p.x > -margin * z && p.x < w + margin * z && p.y > -margin * z && p.y < h + margin * z

        // World props
        WorldMap.PROPS.forEach { prop ->
            val sp = worldToScreen(prop.x, prop.y, 0f, camX, camY, z, cx, cy)
            if (!isOnScreen(sp, 110f)) return@forEach
            queue.add(DrawItem(prop.x + prop.y) {
                drawProp(prop, sp, z, time, nightAmount)
            })
        }

        // Player Home (visually upgrades from Mud Hut -> Brick House -> Bungalow -> Villa -> Mansion -> PM Residence!)
        run {
            val hp = worldToScreen(9.5f, 22.0f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(hp, 220f)) {
                queue.add(DrawItem(9.5f + 22.0f) {
                    drawPlayerHome(hp, save.homeTier, z, time, nightAmount)
                })
            }
        }

        // Neighbor Farm Field & Barn
        run {
            val np = worldToScreen(16.5f, 27.0f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(np, 200f)) {
                queue.add(DrawItem(16.5f + 26.8f) {
                    drawNeighborFarm(np, z, time)
                })
            }
        }

        // Fishing Boat at Pier
        run {
            val bp = worldToScreen(13.2f, 39.2f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(bp, 140f)) {
                queue.add(DrawItem(13.2f + 39.2f) {
                    drawWoodenBoat(bp, z, time)
                })
            }
        }

        // Farm Plots (6 interactive plots!)
        WorldMap.LANDMARKS.filter { it.actionType == LandmarkActionType.FARM_PLOT }.forEach { lm ->
            val plot = save.farmPlots.getOrNull(lm.plotIndex) ?: return@forEach
            val pp = worldToScreen(lm.x, lm.y, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(pp, 140f)) {
                queue.add(DrawItem(lm.x + lm.y - 0.5f) {
                    drawFarmPlot(pp, plot, z, time)
                })
            }
        }

        // Livestock Pen & animated animals
        run {
            val lp = worldToScreen(24.0f, 16.5f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(lp, 180f)) {
                queue.add(DrawItem(24.0f + 16.5f) {
                    drawLivestockPen(lp, save, z, time)
                })
            }
        }

        // Village Market Colorful Stalls
        run {
            val mp = worldToScreen(35.0f, 20.5f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(mp, 220f)) {
                queue.add(DrawItem(35.0f + 20.5f) {
                    drawMarketComplex(mp, save, z, time, nightAmount)
                })
            }
        }

        // Vehicle Showroom
        run {
            val vp = worldToScreen(35.5f, 29.0f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(vp, 180f)) {
                queue.add(DrawItem(35.5f + 29.0f) {
                    drawIsoBuilding(vp, 82f * z, 46f * z, 36f * z, Color(0xFF1E3A5F), Color(0xFF28527A), Color(0xFFF59E0B), nightAmount)
                    drawLabelTag(Offset(vp.x, vp.y - 54f * z), "SHOWROOM", Color(0xFFF59E0B), z)
                })
            }
        }

        // Industry & Business Empire Buildings
        run {
            val ip = worldToScreen(45.5f, 33.5f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(ip, 260f)) {
                queue.add(DrawItem(45.5f + 33.5f) {
                    drawBusinessDistrict(ip, save, z, time, nightAmount)
                })
            }
        }

        // Social Welfare & Panchayat Plaza
        run {
            val wp = worldToScreen(44.5f, 11.0f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(wp, 240f)) {
                queue.add(DrawItem(44.5f + 11.0f) {
                    drawWelfareDistrict(wp, save, z, time, nightAmount)
                })
            }
        }

        // Election Stage
        run {
            val ep = worldToScreen(50.2f, 12.8f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(ep, 180f)) {
                queue.add(DrawItem(50.2f + 12.8f) {
                    drawRallyStage(ep, z, time, nightAmount)
                })
            }
        }

        // Grand Fictional Parliament Complex (Capital!)
        run {
            val cp = worldToScreen(58.0f, 21.8f, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(cp, 340f)) {
                queue.add(DrawItem(58.0f + 21.8f) {
                    drawGrandParliament(cp, z, time, nightAmount, save.level >= 15)
                })
            }
        }

        // NPCs walking gently
        npcs.forEach { npc ->
            val np = worldToScreen(npc.x, npc.y, 0f, camX, camY, z, cx, cy)
            if (isOnScreen(np, 100f)) {
                queue.add(DrawItem(npc.x + npc.y) {
                    drawNpcCharacter(np, npc, z, time)
                })
            }
        }

        // Player Avatar + Vehicle
        queue.add(DrawItem(save.playerX + save.playerY + 0.05f) {
            drawPlayerCharacter(
                p = playerScreen,
                save = save,
                z = z,
                facing = uiState.playerFacing,
                isMoving = uiState.isMoving,
                walkCycle = uiState.walkCycle,
                nightAmount = nightAmount
            )
        })

        // Sort strictly back-to-front
        queue.sortBy { it.depth }
        queue.forEach { it.draw(this) }

        // 7. Particles (dust, golden sparks, smoke, splash)
        uiState.particles.forEach { pt ->
            val sp = worldToScreen(pt.x, pt.y, 12f * (1f - pt.life / pt.maxLife), camX, camY, z, cx, cy)
            val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = Color(pt.colorHex).copy(alpha = alpha),
                radius = pt.size * z,
                center = sp
            )
        }

        // 8. Floating birds flying across the open sky
        for (b in 0..4) {
            val bx = ((time * (28f + b * 4f) + b * 240f) % (w + 180f)) - 90f
            val by = h * (0.14f + b * 0.06f) + sin(time * 2f + b) * 18f
            val flap = sin(time * 9f + b * 2f) * 5f
            val bp = Path().apply {
                moveTo(bx - 10f, by + flap)
                quadraticTo(bx - 4f, by - 5f, bx, by)
                quadraticTo(bx + 4f, by - 5f, bx + 10f, by + flap)
            }
            drawPath(bp, Color(0xFF1F2937).copy(alpha = 0.55f), style = Stroke(width = 1.8f))
        }

        // 9. Atmospheric Day-Night lighting wash & Night Fireflies
        val tint = when {
            dayPhase < 0.24f -> Color(0xFF0F172A).copy(alpha = 0.42f * (1f - dayPhase / 0.24f))
            dayPhase < 0.34f -> Color(0xFFFFB703).copy(alpha = 0.14f * (1f - abs(dayPhase - 0.29f) / 0.05f))
            dayPhase < 0.72f -> Color.Transparent
            dayPhase < 0.85f -> Color(0xFFE8751A).copy(alpha = 0.20f * (1f - abs(dayPhase - 0.78f) / 0.07f))
            else -> Color(0xFF0B132B).copy(alpha = 0.42f)
        }
        if (tint != Color.Transparent) {
            drawRect(tint)
        }
        if (nightAmount > 0.35f) {
            for (f in 0..16) {
                val fx = ((f * 131 + sin(time * 0.6f + f) * 40f) % w + w) % w
                val fy = ((f * 89 + cos(time * 0.8f + f * 1.3f) * 30f) % h + h) % h
                val glow = (sin(time * 4f + f * 2.1f) + 1f) * 0.5f
                drawCircle(
                    color = Color(0xFFFDE047).copy(alpha = glow * nightAmount * 0.7f),
                    radius = (2f + glow * 2.5f),
                    center = Offset(fx, fy)
                )
            }
        }

        // 10. Floating reward popups (+₹45, +1 Bamboo, etc.)
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = (16f * z).coerceIn(22f, 44f)
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        }
        uiState.popups.forEach { pop ->
            val progress = (pop.age / pop.duration).coerceIn(0f, 1f)
            val sp = worldToScreen(pop.worldX, pop.worldY, 44f + progress * 48f, camX, camY, z, cx, cy)
            val alpha = ((1f - progress) * 255).toInt().coerceIn(0, 255)
            paint.color = android.graphics.Color.argb(alpha, 14, 44, 34)
            drawContext.canvas.nativeCanvas.drawText(pop.text, sp.x + 2f, sp.y + 2f, paint)
            val col = Color(pop.colorHex)
            paint.color = android.graphics.Color.argb(
                alpha,
                (col.red * 255).toInt(),
                (col.green * 255).toInt(),
                (col.blue * 255).toInt()
            )
            drawContext.canvas.nativeCanvas.drawText(pop.text, sp.x, sp.y, paint)
        }
    }

    private fun DrawScope.drawProp(prop: WorldProp, p: Offset, z: Float, time: Float, night: Float) {
        val s = prop.scale * z
        val sway = sin(time * 1.8f + prop.seed * 6f) * 3f * s
        when (prop.type) {
            PropType.PALM_TREE -> {
                drawOval(Color.Black.copy(alpha = 0.22f), Offset(p.x - 14f * s, p.y - 4f * s), Size(28f * s, 11f * s))
                drawLine(Color(0xFF7A5230), p, Offset(p.x + sway * 0.6f, p.y - 42f * s), strokeWidth = 5f * s)
                for (i in 0..5) {
                    val a = i * (PI / 3.0).toFloat() + sin(time + prop.seed) * 0.08f
                    val tipX = p.x + sway + cos(a) * 20f * s
                    val tipY = p.y - 42f * s + sin(a) * 11f * s + 6f * s
                    drawLine(
                        color = if (i % 2 == 0) Color(0xFF2D6A4F) else Color(0xFF40916C),
                        start = Offset(p.x + sway * 0.6f, p.y - 42f * s),
                        end = Offset(tipX, tipY),
                        strokeWidth = 4.2f * s
                    )
                }
            }
            PropType.BANYAN_TREE -> {
                drawOval(Color.Black.copy(alpha = 0.25f), Offset(p.x - 26f * s, p.y - 8f * s), Size(52f * s, 20f * s))
                drawRect(Color(0xFF6B4423), Offset(p.x - 6f * s, p.y - 26f * s), Size(12f * s, 26f * s))
                drawCircle(Color(0xFF1B5E3A), 22f * s, Offset(p.x + sway * 0.3f, p.y - 36f * s))
                drawCircle(Color(0xFF2D7D4E), 16f * s, Offset(p.x - 12f * s + sway * 0.3f, p.y - 30f * s))
                drawCircle(Color(0xFF3E9B5F), 15f * s, Offset(p.x + 12f * s + sway * 0.3f, p.y - 32f * s))
            }
            PropType.BAMBOO_CLUSTER -> {
                drawOval(Color.Black.copy(alpha = 0.18f), Offset(p.x - 12f * s, p.y - 4f * s), Size(24f * s, 9f * s))
                for (i in -1..1) {
                    val bx = p.x + i * 6f * s
                    drawLine(Color(0xFF65A30D), Offset(bx, p.y), Offset(bx + sway * 0.7f, p.y - (32f + i * 4f) * s), strokeWidth = 3.2f * s)
                    drawCircle(Color(0xFF84CC16), 5f * s, Offset(bx + sway * 0.7f, p.y - (34f + i * 4f) * s))
                }
            }
            PropType.BEE_HIVE_TREE -> {
                drawOval(Color.Black.copy(alpha = 0.22f), Offset(p.x - 20f * s, p.y - 6f * s), Size(40f * s, 14f * s))
                drawRect(Color(0xFF5D3A1A), Offset(p.x - 4f * s, p.y - 28f * s), Size(8f * s, 28f * s))
                drawCircle(Color(0xFF2D6A4F), 19f * s, Offset(p.x, p.y - 36f * s))
                // Hanging golden honey hive
                drawOval(Color(0xFFF59E0B), Offset(p.x + 8f * s, p.y - 24f * s), Size(9f * s, 11f * s))
                // Buzzing bees
                for (b in 0..2) {
                    val ba = time * 4f + b * 2.1f + prop.seed
                    drawCircle(
                        Color(0xFFFACC15),
                        1.8f * s,
                        Offset(p.x + 12f * s + cos(ba) * 10f * s, p.y - 19f * s + sin(ba * 1.4f) * 6f * s)
                    )
                }
            }
            PropType.STREET_LAMP -> {
                drawLine(Color(0xFF334155), p, Offset(p.x, p.y - 30f * s), strokeWidth = 2.6f * s)
                drawCircle(Color(0xFFFEF08A), 3.6f * s, Offset(p.x, p.y - 32f * s))
                if (night > 0.2f) {
                    drawCircle(
                        Color(0xFFFACC15).copy(alpha = 0.25f * night),
                        24f * s,
                        Offset(p.x, p.y - 20f * s)
                    )
                }
            }
            PropType.MARIGOLD_ARCH -> {
                drawRect(Color(0xFFB45309), Offset(p.x - 24f * s, p.y - 38f * s), Size(5f * s, 38f * s))
                drawRect(Color(0xFFB45309), Offset(p.x + 19f * s, p.y - 38f * s), Size(5f * s, 38f * s))
                drawRoundRect(Color(0xFFF59E0B), Offset(p.x - 26f * s, p.y - 42f * s), Size(52f * s, 7f * s), CornerRadius(4f * s))
                for (g in -3..3) {
                    drawCircle(if (g % 2 == 0) Color(0xFFFFB703) else Color(0xFFEA580C), 3.4f * s, Offset(p.x + g * 6.5f * s, p.y - 34f * s))
                }
            }
            PropType.LOTUS_PAD -> {
                drawOval(Color(0xFF15803D), Offset(p.x - 8f * s, p.y - 4f * s), Size(16f * s, 8f * s))
                if (prop.seed > 0.4f) {
                    drawCircle(Color(0xFFF472B6), 3.2f * s, Offset(p.x, p.y - 1f * s))
                }
            }
            PropType.BUSH -> {
                drawCircle(Color(0xFF2D6A4F), 8f * s, Offset(p.x, p.y - 4f * s))
                drawCircle(Color(0xFF40916C), 6f * s, Offset(p.x + 5f * s, p.y - 2f * s))
            }
            PropType.FLOWER_PATCH -> {
                for (i in -1..1) {
                    drawCircle(
                        when (i) { -1 -> Color(0xFFFFB703); 0 -> Color(0xFFFB7185); else -> Color(0xFFFDE047) },
                        2.8f * s,
                        Offset(p.x + i * 5f * s, p.y - (i % 2) * 3f * s)
                    )
                }
            }
            PropType.ROCK -> {
                drawOval(Color(0xFF64748B), Offset(p.x - 8f * s, p.y - 5f * s), Size(16f * s, 9f * s))
                drawOval(Color(0xFF94A3B8), Offset(p.x - 5f * s, p.y - 6f * s), Size(9f * s, 5f * s))
            }
        }
    }

    private fun DrawScope.drawPlayerHome(p: Offset, tier: Int, z: Float, time: Float, night: Float) {
        when (tier) {
            0 -> {
                // Iconic Starting Mud Hut with warm thatched roof!
                drawIsoBuilding(p, 56f * z, 36f * z, 22f * z, Color(0xFFB5835A), Color(0xFF966844), Color(0xFFD4A34D), night)
                // Thatched peak
                val roof = Path().apply {
                    moveTo(p.x, p.y - 48f * z)
                    lineTo(p.x + 34f * z, p.y - 22f * z)
                    lineTo(p.x, p.y - 6f * z)
                    lineTo(p.x - 34f * z, p.y - 22f * z)
                    close()
                }
                drawPath(roof, Color(0xFFC5913D))
                drawPath(roof, Color(0xFF8A5D1B), style = Stroke(1.8f * z))
                drawLabelTag(Offset(p.x, p.y - 56f * z), "MUD HUT", Color(0xFFE5A960), z)
            }
            1 -> {
                // Brick House
                drawIsoBuilding(p, 64f * z, 40f * z, 30f * z, Color(0xFFC25B3A), Color(0xFF9E4427), Color(0xFF7C2D12), night)
                drawLabelTag(Offset(p.x, p.y - 58f * z), "BRICK HOUSE", Color(0xFFF59E0B), z)
            }
            2 -> {
                // Village Bungalow
                drawIsoBuilding(p, 76f * z, 46f * z, 38f * z, Color(0xFFFAF5EC), Color(0xFFE0D5C1), Color(0xFF0E7C7B), night)
                drawLabelTag(Offset(p.x, p.y - 68f * z), "BUNGALOW", Color(0xFF22A699), z)
            }
            3 -> {
                // Luxury Villa
                drawIsoBuilding(p, 88f * z, 52f * z, 52f * z, Color(0xFFFFFBF2), Color(0xFFE3D8C6), Color(0xFFD97706), night)
                drawIsoBuilding(Offset(p.x, p.y - 26f * z), 54f * z, 32f * z, 28f * z, Color(0xFFFFFFFF), Color(0xFFE5DDD0), Color(0xFFF59E0B), night)
                drawLabelTag(Offset(p.x, p.y - 82f * z), "LUXURY VILLA", Color(0xFFFACC15), z)
            }
            else -> {
                // Grand Mansion / PM Official Residence
                drawIsoBuilding(p, 102f * z, 60f * z, 56f * z, Color(0xFFFFF8EC), Color(0xFFE2D3B8), Color(0xFFB45309), night)
                drawDome(Offset(p.x, p.y - 56f * z), 24f * z, Color(0xFFFFFBF2), Color(0xFFF59E0B))
                val label = if (tier >= 5) "PM RESIDENCE" else "GRAND MANSION"
                drawLabelTag(Offset(p.x, p.y - 98f * z), label, Color(0xFFFACC15), z)
            }
        }
        // Subtle chimney wisp
        val smokeY = p.y - 52f * z - ((time * 16f) % 24f) * z
        drawCircle(Color.White.copy(alpha = 0.25f), 4f * z, Offset(p.x + 12f * z, smokeY))
    }

    private fun DrawScope.drawNeighborFarm(p: Offset, z: Float, time: Float) {
        // Lush swaying paddy field lines
        val field = Path().apply {
            moveTo(p.x, p.y - 36f * z)
            lineTo(p.x + 68f * z, p.y)
            lineTo(p.x, p.y + 36f * z)
            lineTo(p.x - 68f * z, p.y)
            close()
        }
        drawPath(field, Color(0xFF4D7C0F))
        drawPath(field, Color(0xFF84CC16), style = Stroke(2f * z))
        val sway = sin(time * 2.4f) * 2.5f * z
        for (i in -3..3) {
            val sx = p.x + i * 11f * z
            drawLine(Color(0xFFA3E635), Offset(sx, p.y + 12f * z - abs(i) * 2f * z), Offset(sx + sway, p.y - 10f * z - abs(i) * 2f * z), 2.5f * z)
        }
        drawLabelTag(Offset(p.x, p.y - 44f * z), "WORK FARM", Color(0xFF84CC16), z)
    }

    private fun DrawScope.drawWoodenBoat(p: Offset, z: Float, time: Float) {
        val bob = sin(time * 2.2f) * 3f * z
        drawOval(Color(0xFF6B3E1E), Offset(p.x - 22f * z, p.y - 8f * z + bob), Size(44f * z, 16f * z))
        drawOval(Color(0xFF9A5B2F), Offset(p.x - 16f * z, p.y - 5f * z + bob), Size(32f * z, 10f * z))
    }

    private fun DrawScope.drawFarmPlot(p: Offset, plot: FarmPlotState, z: Float, time: Float) {
        val diamond = Path().apply {
            moveTo(p.x, p.y - 24f * z)
            lineTo(p.x + 48f * z, p.y)
            lineTo(p.x, p.y + 24f * z)
            lineTo(p.x - 48f * z, p.y)
            close()
        }
        if (!plot.unlocked) {
            drawPath(diamond, Color(0xFF52794A).copy(alpha = 0.7f))
            drawPath(diamond, Color(0xFFE5C158), style = Stroke(2f * z))
            drawLabelTag(Offset(p.x, p.y - 12f * z), "BUY PLOT", Color(0xFFFACC15), z)
        } else {
            drawPath(diamond, Color(0xFF6D4C32))
            drawPath(diamond, Color(0xFFA16207), style = Stroke(2f * z))
            if (plot.cropName != null) {
                val sway = sin(time * 3f + plot.plotId) * 2f * z
                val stageColor = when {
                    plot.ready -> Color(0xFFFACC15)
                    plot.progress > 0.5f -> Color(0xFF65A30D)
                    else -> Color(0xFF4ADE80)
                }
                val h = (6f + plot.progress * 18f) * z
                for (r in -2..2) {
                    val rx = p.x + r * 11f * z
                    drawLine(stageColor, Offset(rx, p.y + 4f * z), Offset(rx + sway, p.y + 4f * z - h), 3.4f * z)
                }
                if (plot.ready) {
                    drawLabelTag(Offset(p.x, p.y - 28f * z), "HARVEST!", Color(0xFFFACC15), z)
                }
            }
        }
    }

    private fun DrawScope.drawLivestockPen(p: Offset, save: GameSaveData, z: Float, time: Float) {
        val fence = Path().apply {
            moveTo(p.x, p.y - 30f * z)
            lineTo(p.x + 60f * z, p.y)
            lineTo(p.x, p.y + 30f * z)
            lineTo(p.x - 60f * z, p.y)
            close()
        }
        drawPath(fence, Color(0xFF8B7355).copy(alpha = 0.55f))
        drawPath(fence, Color(0xFF6B4423), style = Stroke(3.2f * z))
        val cows = save.getAnimalCount(AnimalType.COW).coerceAtMost(3)
        val goats = save.getAnimalCount(AnimalType.GOAT).coerceAtMost(3)
        val chicks = save.getAnimalCount(AnimalType.CHICKEN).coerceAtMost(4)
        for (i in 0 until cows) {
            val ox = cos(time * 0.5f + i * 2f) * 16f * z
            drawOval(Color(0xFFFAF5EC), Offset(p.x + ox - 8f * z, p.y - 10f * z), Size(16f * z, 10f * z))
            drawCircle(Color(0xFF78350F), 3.5f * z, Offset(p.x + ox + 4f * z, p.y - 6f * z))
        }
        for (i in 0 until goats) {
            val ox = sin(time * 0.7f + i * 1.5f) * 18f * z
            drawOval(Color(0xFFD6D3D1), Offset(p.x + ox - 5f * z, p.y + 4f * z), Size(11f * z, 7f * z))
        }
        for (i in 0 until chicks) {
            val ox = cos(time * 1.4f + i * 1.1f) * 20f * z
            drawCircle(Color(0xFFFDE047), 3.2f * z, Offset(p.x + ox, p.y + 12f * z))
        }
        drawLabelTag(Offset(p.x, p.y - 38f * z), "LIVESTOCK", Color(0xFFD6A85C), z)
    }

    private fun DrawScope.drawMarketComplex(p: Offset, save: GameSaveData, z: Float, time: Float, night: Float) {
        // Vibrant colorful market stalls
        drawIsoBuilding(Offset(p.x - 42f * z, p.y + 8f * z), 42f * z, 28f * z, 20f * z, Color(0xFFFFF7ED), Color(0xFFFED7AA), Color(0xFFEA580C), night)
        drawIsoBuilding(Offset(p.x + 42f * z, p.y + 8f * z), 42f * z, 28f * z, 20f * z, Color(0xFFECFEFF), Color(0xFFA5F3FC), Color(0xFF0E7C7B), night)
        drawIsoBuilding(p, 58f * z, 38f * z, 28f * z, Color(0xFFFFFBEB), Color(0xFFFDE68A), Color(0xFFD97706), night)
        drawLabelTag(Offset(p.x, p.y - 44f * z), "MANDI MARKET", Color(0xFFF59E0B), z)
    }

    private fun DrawScope.drawBusinessDistrict(p: Offset, save: GameSaveData, z: Float, time: Float, night: Float) {
        val owned = save.ownedBusinessTypes()
        // Base Warehouse / Office
        drawIsoBuilding(Offset(p.x - 36f * z, p.y), 54f * z, 34f * z, 34f * z, Color(0xFF94A3B8), Color(0xFF64748B), Color(0xFF334155), night)
        // Factory with smokestack when unlocked
        val hasFactory = owned.contains(BusinessType.TEXTILE_FACTORY) || save.level >= 7
        val fHeight = if (hasFactory) 58f * z else 32f * z
        drawIsoBuilding(p, 60f * z, 38f * z, fHeight, Color(0xFFCBD5E1), Color(0xFF94A3B8), Color(0xFF475569), night)
        if (hasFactory) {
            drawRect(Color(0xFF475569), Offset(p.x + 12f * z, p.y - fHeight - 24f * z), Size(10f * z, 26f * z))
            val sy = p.y - fHeight - 28f * z - ((time * 20f) % 28f) * z
            drawCircle(Color(0xFFE2E8F0).copy(alpha = 0.55f), 7f * z, Offset(p.x + 17f * z, sy))
        }
        // Commercial Glass Tower
        if (owned.contains(BusinessType.CITY_TOWER) || owned.contains(BusinessType.TECH_CONGLOMERATE) || save.level >= 8) {
            drawIsoBuilding(Offset(p.x + 48f * z, p.y - 6f * z), 46f * z, 32f * z, 96f * z, Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFFE0F2FE), night)
        }
        drawLabelTag(Offset(p.x, p.y - fHeight - 36f * z), "EMPIRE HUB", Color(0xFF38BDF8), z)
    }

    private fun DrawScope.drawWelfareDistrict(p: Offset, save: GameSaveData, z: Float, time: Float, night: Float) {
        val hasSchool = save.hasProject(WelfareProject.VILLAGE_SCHOOL)
        val hasHospital = save.hasProject(WelfareProject.RURAL_HOSPITAL)
        drawIsoBuilding(
            Offset(p.x - 28f * z, p.y + 4f * z),
            54f * z, 34f * z, 30f * z,
            if (hasSchool) Color(0xFFFEF3C7) else Color(0xFFD6D3D1),
            if (hasSchool) Color(0xFFFDE68A) else Color(0xFFA8A29E),
            Color(0xFF0E7C7B), night
        )
        drawIsoBuilding(
            Offset(p.x + 32f * z, p.y + 6f * z),
            52f * z, 32f * z, 34f * z,
            if (hasHospital) Color(0xFFFFFFFF) else Color(0xFFCBD5E1),
            Color(0xFFE2E8F0),
            if (hasHospital) Color(0xFFDC2626) else Color(0xFF64748B), night
        )
        if (hasHospital) {
            drawRect(Color(0xFFDC2626), Offset(p.x + 29f * z, p.y - 20f * z), Size(6f * z, 16f * z))
            drawRect(Color(0xFFDC2626), Offset(p.x + 24f * z, p.y - 15f * z), Size(16f * z, 6f * z))
        }
        drawLabelTag(Offset(p.x, p.y - 46f * z), "SOCIAL PLAZA", Color(0xFF22A699), z)
    }

    private fun DrawScope.drawRallyStage(p: Offset, z: Float, time: Float, night: Float) {
        drawIsoBuilding(p, 64f * z, 38f * z, 12f * z, Color(0xFFB45309), Color(0xFF92400E), Color(0xFFF59E0B), night)
        // Festive banners swaying
        val wave = sin(time * 4f) * 3f * z
        drawLine(Color(0xFFF97316), Offset(p.x - 24f * z, p.y - 12f * z), Offset(p.x - 24f * z, p.y - 36f * z), 3f * z)
        drawLine(Color(0xFF22C55E), Offset(p.x + 24f * z, p.y - 12f * z), Offset(p.x + 24f * z, p.y - 36f * z), 3f * z)
        drawLine(Color(0xFFFACC15), Offset(p.x - 24f * z, p.y - 34f * z), Offset(p.x + 24f * z, p.y - 34f * z + wave), 2.5f * z)
        drawLabelTag(Offset(p.x, p.y - 44f * z), "RALLY STAGE", Color(0xFFF59E0B), z)
    }

    private fun DrawScope.drawGrandParliament(p: Offset, z: Float, time: Float, night: Float, isPM: Boolean) {
        // Reflecting Fountain pool in front
        val fx = p.x - 58f * z
        val fy = p.y + 34f * z
        drawOval(Color(0xFF0EA5E9).copy(alpha = 0.7f), Offset(fx - 26f * z, fy - 12f * z), Size(52f * z, 24f * z))
        val spray = sin(time * 5f) * 4f * z
        drawCircle(Color.White.copy(alpha = 0.75f), (5f + spray * 0.3f) * z, Offset(fx, fy - 8f * z))

        // Grand Sandstone Circular Base + Main Hall
        drawIsoBuilding(p, 134f * z, 78f * z, 52f * z, Color(0xFFF3DEC0), Color(0xFFD8B88E), Color(0xFFC29B6B), night)
        // Colonnade stripes
        for (c in -4..4) {
            drawLine(
                Color(0xFFFFF8EC).copy(alpha = 0.85f),
                Offset(p.x + c * 12f * z, p.y - 6f * z - abs(c) * 2f * z),
                Offset(p.x + c * 12f * z, p.y - 46f * z - abs(c) * 2f * z),
                3f * z
            )
        }
        // Central iconic Dome
        drawDome(Offset(p.x, p.y - 52f * z), 38f * z, Color(0xFFFFFBF2), Color(0xFFF59E0B))
        // Spire
        drawLine(Color(0xFFFACC15), Offset(p.x, p.y - 88f * z), Offset(p.x, p.y - 108f * z), 3f * z)
        // Glow halo when player becomes Prime Minister!
        if (isPM) {
            val pulse = (sin(time * 3f) + 1f) * 0.5f
            drawCircle(
                Color(0xFFFACC15).copy(alpha = 0.14f + pulse * 0.1f),
                85f * z,
                Offset(p.x, p.y - 50f * z)
            )
        }
        drawLabelTag(Offset(p.x, p.y - 114f * z), "PARLIAMENT", Color(0xFFFACC15), z)
    }

    private fun DrawScope.drawDome(center: Offset, radius: Float, mainColor: Color, trimColor: Color) {
        drawArc(
            color = mainColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f)
        )
        drawOval(
            color = trimColor,
            topLeft = Offset(center.x - radius, center.y - radius * 0.25f),
            size = Size(radius * 2f, radius * 0.5f)
        )
    }

    private fun DrawScope.drawIsoBuilding(
        p: Offset,
        width: Float,
        depth: Float,
        height: Float,
        leftColor: Color,
        rightColor: Color,
        roofColor: Color,
        night: Float
    ) {
        val hw = width * 0.5f
        val hd = depth * 0.5f
        // Ground shadow
        val shadow = Path().apply {
            moveTo(p.x, p.y - hd)
            lineTo(p.x + hw + 10f, p.y + 4f)
            lineTo(p.x + 8f, p.y + hd + 6f)
            lineTo(p.x - hw, p.y)
            close()
        }
        drawPath(shadow, Color.Black.copy(alpha = 0.22f))

        // Left wall
        val left = Path().apply {
            moveTo(p.x - hw, p.y)
            lineTo(p.x, p.y + hd)
            lineTo(p.x, p.y + hd - height)
            lineTo(p.x - hw, p.y - height)
            close()
        }
        drawPath(left, leftColor)

        // Right wall
        val right = Path().apply {
            moveTo(p.x, p.y + hd)
            lineTo(p.x + hw, p.y)
            lineTo(p.x + hw, p.y - height)
            lineTo(p.x, p.y + hd - height)
            close()
        }
        drawPath(right, rightColor)

        // Roof
        val roof = Path().apply {
            moveTo(p.x, p.y - hd - height)
            lineTo(p.x + hw, p.y - height)
            lineTo(p.x, p.y + hd - height)
            lineTo(p.x - hw, p.y - height)
            close()
        }
        drawPath(roof, roofColor)

        // Glowing warm windows at night / subtle daytime glass
        val winColor = if (night > 0.25f) Color(0xFFFDE047) else Color(0xFF1E293B).copy(alpha = 0.55f)
        drawRect(winColor, Offset(p.x - hw * 0.55f, p.y - height * 0.45f), Size(width * 0.14f, height * 0.25f))
        drawRect(winColor, Offset(p.x + hw * 0.30f, p.y - height * 0.45f), Size(width * 0.14f, height * 0.25f))
    }

    private fun DrawScope.drawNpcCharacter(p: Offset, npc: NpcVillager, z: Float, time: Float) {
        val bob = abs(sin(time * 3f + npc.phaseOffset)) * 2.5f * z
        drawOval(Color.Black.copy(alpha = 0.25f), Offset(p.x - 7f * z, p.y - 3f * z), Size(14f * z, 6f * z))
        // Body
        drawRoundRect(Color(npc.colorHex), Offset(p.x - 5.5f * z, p.y - 19f * z - bob), Size(11f * z, 15f * z), CornerRadius(3f * z))
        // Head
        drawCircle(Color(0xFFC68652), 5.2f * z, Offset(p.x, p.y - 24f * z - bob))
        drawCircle(Color(0xFF1F2937), 3.6f * z, Offset(p.x, p.y - 27f * z - bob))
    }

    private fun DrawScope.drawPlayerCharacter(
        p: Offset,
        save: GameSaveData,
        z: Float,
        facing: Float,
        isMoving: Boolean,
        walkCycle: Float,
        nightAmount: Float
    ) {
        val vehicle = save.getVehicleEnum()
        val bob = if (isMoving) abs(sin(walkCycle)) * 4f * z else 0f

        // Ground shadow
        val shW = if (vehicle == VehicleType.NONE) 16f else 36f
        drawOval(Color.Black.copy(alpha = 0.32f), Offset(p.x - shW * 0.5f * z, p.y - 5f * z), Size(shW * z, 10f * z))

        // Render vehicle under player if riding/driving
        if (vehicle != VehicleType.NONE) {
            val vColor = when (vehicle) {
                VehicleType.BICYCLE -> Color(0xFF22A699)
                VehicleType.TRACTOR -> Color(0xFFDC2626)
                VehicleType.PICKUP -> Color(0xFFEA580C)
                VehicleType.LUXURY_SUV -> Color(0xFF1E293B)
                VehicleType.LUXURY_SEDAN -> Color(0xFFF8FAFC)
                VehicleType.OFFICIAL_CONVOY -> Color(0xFF0F172A)
                else -> Color.Transparent
            }
            if (nightAmount > 0.25f && vehicle != VehicleType.BICYCLE) {
                val hx = p.x + cos(facing) * 42f * z
                val hy = p.y + sin(facing) * 28f * z
                drawCircle(Color(0xFFFEF08A).copy(alpha = 0.25f), 26f * z, Offset(hx, hy))
            }
            drawRoundRect(
                color = vColor,
                topLeft = Offset(p.x - 19f * z, p.y - 16f * z - bob * 0.3f),
                size = Size(38f * z, 15f * z),
                cornerRadius = CornerRadius(6f * z)
            )
            drawCircle(Color(0xFF111827), 5.5f * z, Offset(p.x - 12f * z, p.y - 2f * z))
            drawCircle(Color(0xFF111827), 5.5f * z, Offset(p.x + 12f * z, p.y - 2f * z))
            if (vehicle == VehicleType.OFFICIAL_CONVOY) {
                // Iconic subtle roof beacon for official convoy
                drawCircle(Color(0xFFEF4444), 3.4f * z, Offset(p.x, p.y - 20f * z))
            }
        }

        val yOff = if (vehicle != VehicleType.NONE) 10f * z else 0f

        // Outfit visually upgrades with player's level!
        val kurtaColor = when {
            save.level >= 12 -> Color(0xFF0E4D64) // Nehru jacket teal
            save.level >= 7 -> Color(0xFF1E293B) // Tailored suit
            save.level >= 4 -> Color(0xFFFAF5EC) // Crisp white kurta
            save.level >= 2 -> Color(0xFF22A699) // Village shirt
            else -> Color(0xFFD6B88D) // Poor farmer old kurta
        }

        // Golden glow ring beneath player so they always pop clearly on the map
        drawOval(
            color = Color(0xFFFACC15).copy(alpha = 0.5f),
            topLeft = Offset(p.x - 14f * z, p.y - 7f * z),
            size = Size(28f * z, 12f * z),
            style = Stroke(width = 2.2f * z)
        )

        // Torso
        drawRoundRect(
            color = kurtaColor,
            topLeft = Offset(p.x - 7f * z, p.y - 23f * z - bob - yOff),
            size = Size(14f * z, 18f * z),
            cornerRadius = CornerRadius(4f * z)
        )
        // Gamcha / Saffron scarf accent
        if (save.level <= 2 || save.level >= 10) {
            drawRect(
                color = if (save.level >= 10) Color(0xFFF59E0B) else Color(0xFFEA580C),
                topLeft = Offset(p.x - 7f * z, p.y - 22f * z - bob - yOff),
                size = Size(4.5f * z, 15f * z)
            )
        }
        // Head
        drawCircle(Color(0xFFC68652), 6.5f * z, Offset(p.x, p.y - 29f * z - bob - yOff))
        drawCircle(Color(0xFF111827), 4.6f * z, Offset(p.x, p.y - 32.5f * z - bob - yOff))
        // Golden crown/aura pip for Level 15 PM
        if (save.level >= 15) {
            drawCircle(Color(0xFFFACC15), 4f * z, Offset(p.x, p.y - 42f * z - bob - yOff))
        }
    }

    private fun DrawScope.drawLabelTag(center: Offset, text: String, accent: Color, z: Float) {
        val textSize = (11f * z).coerceIn(15f, 26f)
        val padX = 10f
        val estW = text.length * textSize * 0.56f + padX * 2f
        val h = textSize + 10f
        drawRoundRect(
            color = Color(0xFF0E2C22).copy(alpha = 0.85f),
            topLeft = Offset(center.x - estW * 0.5f, center.y - h * 0.5f),
            size = Size(estW, h),
            cornerRadius = CornerRadius(h * 0.5f)
        )
        drawRoundRect(
            color = accent.copy(alpha = 0.8f),
            topLeft = Offset(center.x - estW * 0.5f, center.y - h * 0.5f),
            size = Size(estW, h),
            cornerRadius = CornerRadius(h * 0.5f),
            style = Stroke(width = 1.6f)
        )
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.WHITE
            textAlign = android.graphics.Paint.Align.CENTER
            this.textSize = textSize
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        }
        drawContext.canvas.nativeCanvas.drawText(text, center.x, center.y + textSize * 0.34f, paint)
    }

    private fun calculateNightFactor(dayPhase: Float): Float {
        return when {
            dayPhase in 0.32f..0.72f -> 0f
            dayPhase in 0.72f..0.88f -> (dayPhase - 0.72f) / 0.16f
            dayPhase in 0.16f..0.32f -> 1f - (dayPhase - 0.16f) / 0.16f
            else -> 1f
        }.coerceIn(0f, 1f)
    }

    private fun lerpColor(a: Color, b: Color, t: Float): Color {
        val k = t.coerceIn(0f, 1f)
        return Color(
            red = a.red + (b.red - a.red) * k,
            green = a.green + (b.green - a.green) * k,
            blue = a.blue + (b.blue - a.blue) * k,
            alpha = a.alpha + (b.alpha - a.alpha) * k
        )
    }
}
