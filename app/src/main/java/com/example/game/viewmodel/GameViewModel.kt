package com.example.game.viewmodel

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.SoundEngine
import com.example.game.data.GameCatalog
import com.example.game.data.GameDatabase
import com.example.game.data.GameRepository
import com.example.game.engine.WorldMap
import com.example.game.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.*
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(GameDatabase.getInstance(application).saveDao())
    val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _npcs = MutableStateFlow(WorldMap.INITIAL_NPCS)
    val npcs: StateFlow<List<NpcVillager>> = _npcs.asStateFlow()

    private val _tapTarget = MutableStateFlow<Offset?>(null)
    val tapTarget: StateFlow<Offset?> = _tapTarget.asStateFlow()

    private var joystickX = 0f
    private var joystickY = 0f
    private var passiveIncomeTimer = 0f
    private var saveTimer = 0f
    private var popupIdCounter = 1L
    private var toastClearJob: kotlinx.coroutines.Job? = null
    private var npcCooldown = 0f

    init {
        viewModelScope.launch {
            val existing = repository.loadGame()
            if (existing != null) {
                soundEngine.enabled = existing.soundEnabled
                refreshDerivedState(
                    existing,
                    hasExistingSave = true,
                    showTitle = true
                )
            } else {
                refreshDerivedState(
                    GameSaveData(),
                    hasExistingSave = false,
                    showTitle = true
                )
            }
        }
    }

    fun startNewGame() {
        soundEngine.playClick()
        val fresh = GameSaveData()
        _tapTarget.value = null
        refreshDerivedState(fresh, hasExistingSave = true, showTitle = false)
        saveNow(fresh)
        showToast("Welcome! You have ₹100. Work at Neighbor's Farm first!")
    }

    fun continueGame() {
        soundEngine.playClick()
        _uiState.update { it.copy(showTitleScreen = false) }
    }

    fun openTitleScreen() {
        soundEngine.playClick()
        saveNow(_uiState.value.save)
        _uiState.update { it.copy(showTitleScreen = true, activeSheet = ActiveSheet.NONE) }
    }

    fun setJoystick(x: Float, y: Float) {
        joystickX = x.coerceIn(-1f, 1f)
        joystickY = y.coerceIn(-1f, 1f)
        if (hypot(joystickX, joystickY) > 0.12f) {
            _tapTarget.value = null
        }
    }

    fun setTapWorldTarget(worldPos: Offset) {
        if (WorldMap.isWalkable(worldPos.x, worldPos.y)) {
            _tapTarget.value = worldPos
        }
    }

    fun adjustZoom(delta: Float) {
        _uiState.update { it.copy(zoom = (it.zoom + delta).coerceIn(0.65f, 1.55f)) }
    }

    fun toggleSound() {
        val next = !_uiState.value.save.soundEnabled
        soundEngine.enabled = next
        if (next) soundEngine.playClick()
        updateSave { it.copy(soundEnabled = next) }
    }

    fun openSheet(sheet: ActiveSheet) {
        soundEngine.playClick()
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.NONE) }
    }

    fun dismissNpc() {
        _uiState.update { it.copy(activeNpc = null, npcLine = "") }
    }

    fun dismissLevelUp() {
        _uiState.update { it.copy(levelUpPopup = null) }
    }

    fun dismissVictory() {
        _uiState.update { it.copy(showVictoryModal = false) }
    }

    fun tickFrame(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        val current = _uiState.value
        if (!current.isLoaded) return

        val worldTime = current.worldTimeSec + dt
        if (npcCooldown > 0f) npcCooldown -= dt

        // Gently animate NPC villagers around their home points
        _npcs.value = WorldMap.INITIAL_NPCS.map { base ->
            val ox = sin(worldTime * 0.45f + base.phaseOffset) * 1.1f
            val oy = cos(worldTime * 0.35f + base.phaseOffset) * 0.8f
            base.copy(x = base.homeX + ox, y = base.homeY + oy)
        }

        // On title screen, gently pan camera over village-to-city
        if (current.showTitleScreen) {
            val panX = 18f + sin(worldTime * 0.12f) * 10f
            val panY = 23f + cos(worldTime * 0.09f) * 3f
            _uiState.update { it.copy(worldTimeSec = worldTime, cameraX = panX, cameraY = panY) }
            return
        }

        // Advance active Fishing Minigame
        if (current.fishingState.active) {
            tickFishing(dt)
        }

        // Advance active Election Battle Minigame
        if (current.electionState.active && !current.electionState.finished) {
            tickElection(dt)
        }

        var save = current.save
        var moveX = 0f
        var moveY = 0f
        var moving = false

        // Freeze movement while modal/minigame overlays are open
        val canMove = current.activeSheet == ActiveSheet.NONE &&
            !current.fishingState.active &&
            !current.electionState.active &&
            current.activeNpc == null &&
            current.levelUpPopup == null &&
            !current.showVictoryModal

        if (canMove) {
            val mag = hypot(joystickX, joystickY)
            if (mag > 0.1f) {
                // Convert screen-space joystick (right/down) into isometric world axes
                val isoDx = joystickX + joystickY
                val isoDy = joystickY - joystickX
                val norm = hypot(isoDx, isoDy).coerceAtLeast(0.001f)
                moveX = (isoDx / norm) * mag
                moveY = (isoDy / norm) * mag
                moving = true
            } else {
                _tapTarget.value?.let { target ->
                    val dx = target.x - save.playerX
                    val dy = target.y - save.playerY
                    val dist = hypot(dx, dy)
                    if (dist < 0.35f) {
                        _tapTarget.value = null
                    } else {
                        moveX = dx / dist
                        moveY = dy / dist
                        moving = true
                    }
                }
            }
        }

        var px = save.playerX
        var py = save.playerY
        var facing = current.playerFacing
        var walkCycle = current.walkCycle

        if (moving) {
            val speed = 4.6f * save.getVehicleEnum().speedMultiplier
            val nextX = px + moveX * speed * dt
            val nextY = py + moveY * speed * dt
            if (WorldMap.isWalkable(nextX, py)) px = nextX
            if (WorldMap.isWalkable(px, nextY)) py = nextY
            facing = atan2(moveY, moveX)
            walkCycle += dt * (9f + save.getVehicleEnum().speedMultiplier * 2.5f)
        }

        // Smooth camera follow
        val camX = current.cameraX + (px - current.cameraX) * (dt * 6f).coerceAtMost(1f)
        val camY = current.cameraY + (py - current.cameraY) * (dt * 6f).coerceAtMost(1f)

        // Advance Day-Night clock (~100s per in-game day)
        var timeOfDay = save.timeOfDay + dt * 0.010f
        var day = save.day
        var marketPrices = current.marketPrices
        var marketTrends = current.marketTrends
        if (timeOfDay >= 1f) {
            timeOfDay -= 1f
            day += 1
            val fluctuated = fluctuateMarketPrices()
            marketPrices = fluctuated.first
            marketTrends = fluctuated.second
            addPopup(px, py, "Day $day", 0xFFFACC15)
        }

        // Crop Growth ticks
        var plotsChanged = false
        val updatedPlots = save.farmPlots.map { plot ->
            if (plot.unlocked && plot.cropName != null && !plot.ready) {
                val crop = runCatching { CropType.valueOf(plot.cropName) }.getOrNull()
                if (crop != null) {
                    val speedBoost = if (save.getVehicleEnum() == VehicleType.TRACTOR) 1.35f else 1.0f
                    val nextProg = (plot.progress + (dt / crop.growSeconds) * speedBoost).coerceAtMost(1f)
                    plotsChanged = true
                    plot.copy(progress = nextProg, ready = nextProg >= 1f)
                } else plot
            } else plot
        }

        // Livestock auto-produce inventory
        val inv = save.inventory.toMutableMap()
        val timers = save.animalTimers.toMutableMap()
        var animalProduced = false
        AnimalType.entries.forEach { animal ->
            val count = save.getAnimalCount(animal)
            if (count > 0) {
                val t = (timers[animal.name] ?: 0f) + dt
                if (t >= animal.intervalSeconds) {
                    timers[animal.name] = 0f
                    inv[animal.produce.name] = (inv[animal.produce.name] ?: 0) + count
                    animalProduced = true
                    addPopup(24f, 16.5f, "+$count ${animal.produce.emoji}", 0xFF4ADE80)
                } else {
                    timers[animal.name] = t
                }
            }
        }

        // Passive Business & Livestock Income every 6s
        val passiveIncome = GameCatalog.calculatePassiveIncome(save)
        var cash = save.cash
        var totalEarned = save.totalEarned
        passiveIncomeTimer += dt
        if (passiveIncome > 0 && passiveIncomeTimer >= 6f) {
            passiveIncomeTimer = 0f
            cash += passiveIncome
            totalEarned += passiveIncome
            addPopup(px, py, "+${GameCatalog.formatCompact(passiveIncome)}", 0xFFFACC15)
        }

        // Subtle dust particles when moving fast
        val nextParticles = current.particles.mapNotNull { pt ->
            val nl = pt.life - dt
            if (nl <= 0f) null
            else pt.copy(x = pt.x + pt.vx * dt, y = pt.y + pt.vy * dt, life = nl)
        }.toMutableList()
        if (moving && Random.nextFloat() < 0.22f) {
            nextParticles.add(
                WorldParticle(
                    x = px + (Random.nextFloat() - 0.5f) * 0.4f,
                    y = py + (Random.nextFloat() - 0.5f) * 0.4f,
                    vx = (Random.nextFloat() - 0.5f) * 0.8f,
                    vy = (Random.nextFloat() - 0.5f) * 0.6f,
                    life = 0.45f,
                    maxLife = 0.45f,
                    colorHex = if (save.getVehicleEnum() == VehicleType.NONE) 0xFFD6B88D else 0xFFE2E8F0,
                    size = 3.2f
                )
            )
        }

        // Floating popup aging
        val nextPopups = current.popups.mapNotNull { pop ->
            val na = pop.age + dt
            if (na >= pop.duration) null else pop.copy(age = na)
        }

        // Proximity Landmark check
        val nearby = WorldMap.LANDMARKS
            .filter { hypot(it.x - px, it.y - py) <= it.radius }
            .minByOrNull { hypot(it.x - px, it.y - py) }

        val updatedSave = save.copy(
            playerX = px,
            playerY = py,
            timeOfDay = timeOfDay,
            day = day,
            cash = cash,
            totalEarned = totalEarned,
            farmPlots = if (plotsChanged) updatedPlots else save.farmPlots,
            inventory = if (animalProduced) inv else save.inventory,
            animalTimers = timers
        )

        val guidance = GameCatalog.getMissionGuidance(updatedSave)
        val canPromote = GameCatalog.canPromote(updatedSave)

        _uiState.update {
            it.copy(
                save = updatedSave,
                cameraX = camX,
                cameraY = camY,
                isMoving = moving,
                playerFacing = facing,
                walkCycle = walkCycle,
                worldTimeSec = worldTime,
                nearbyLandmark = nearby,
                marketPrices = marketPrices,
                marketTrends = marketTrends,
                particles = nextParticles,
                popups = nextPopups,
                canPromote = canPromote,
                nextLevelSpec = GameCatalog.getNextLevelSpec(updatedSave.level),
                activeMissionTargetX = guidance.first,
                activeMissionTargetY = guidance.second,
                activeMissionHint = guidance.third,
                passiveIncomePerCycle = passiveIncome
            )
        }

        // Periodic auto-save every 10s
        saveTimer += dt
        if (saveTimer >= 10f) {
            saveTimer = 0f
            saveNow(updatedSave)
        }
    }

    fun triggerNearbyAction() {
        val state = _uiState.value
        val nearby = state.nearbyLandmark
        if (nearby == null) {
            // Check if standing near an NPC villager
            val npc = _npcs.value.minByOrNull { hypot(it.x - state.save.playerX, it.y - state.save.playerY) }
            if (npc != null && hypot(npc.x - state.save.playerX, npc.y - state.save.playerY) <= 2.8f) {
                soundEngine.playClick()
                val line = npc.dialogue[Random.nextInt(npc.dialogue.size)]
                _uiState.update { it.copy(activeNpc = npc, npcLine = line) }
            } else {
                showToast("Walk to a glowing landmark to interact!")
            }
            return
        }

        when (nearby.actionType) {
            LandmarkActionType.HOME_REST -> restAtHome()
            LandmarkActionType.LABOR_FARM -> doFarmLabor()
            LandmarkActionType.CHOP_BAMBOO -> gatherResource(ResourceType.BAMBOO, 10f, 1..2)
            LandmarkActionType.COLLECT_HERBS -> gatherResource(ResourceType.HERBS, 12f, 1..2)
            LandmarkActionType.COLLECT_HONEY -> gatherResource(ResourceType.HONEY, 14f, 1..1)
            LandmarkActionType.FISH_RIVER -> startFishingMinigame()
            LandmarkActionType.FARM_PLOT -> handleFarmPlotTap(nearby.plotIndex)
            LandmarkActionType.LIVESTOCK_PEN -> openSheet(ActiveSheet.EMPIRE)
            LandmarkActionType.MANDI_MARKET -> openSheet(ActiveSheet.MARKET)
            LandmarkActionType.BUSINESS_HUB -> openSheet(ActiveSheet.EMPIRE)
            LandmarkActionType.SHOWROOM_VEHICLES -> openSheet(ActiveSheet.VEHICLES)
            LandmarkActionType.WELFARE_CENTER -> openSheet(ActiveSheet.POLITICS)
            LandmarkActionType.ELECTION_STAGE -> openSheet(ActiveSheet.POLITICS)
            LandmarkActionType.PARLIAMENT_HALL -> openSheet(ActiveSheet.POLITICS)
            LandmarkActionType.NPC_TALK -> Unit
        }
    }

    private fun restAtHome() {
        val maxE = _uiState.value.save.getHomeEnum().maxEnergy.toFloat()
        soundEngine.playHarvest()
        updateSave {
            it.copy(
                energy = maxE,
                day = it.day + 1,
                timeOfDay = 0.28f
            )
        }
        val fluct = fluctuateMarketPrices()
        _uiState.update { it.copy(marketPrices = fluct.first, marketTrends = fluct.second) }
        addPopup(_uiState.value.save.playerX, _uiState.value.save.playerY, "Rested! +Energy", 0xFF4ADE80)
        spawnBurst(_uiState.value.save.playerX, _uiState.value.save.playerY, 0xFF4ADE80)
        showToast("Fresh morning! Energy restored & Mandi prices updated.")
    }

    private fun doFarmLabor() {
        val s = _uiState.value.save
        if (s.energy < 12f) {
            soundEngine.playError()
            showToast("Low energy! Rest at your Mud Hut to recover.")
            return
        }
        val wage = (38L..58L).random() + (s.level - 1) * 12L
        soundEngine.playCoin()
        updateSave {
            it.copy(
                cash = it.cash + wage,
                totalEarned = it.totalEarned + wage,
                energy = (it.energy - 12f).coerceAtLeast(0f),
                wageShiftsDone = it.wageShiftsDone + 1,
                approval = (it.approval + if (it.wageShiftsDone % 3 == 0) 1 else 0).coerceAtMost(100)
            )
        }
        addPopup(s.playerX, s.playerY, "+₹$wage", 0xFFFACC15)
        spawnBurst(s.playerX, s.playerY, 0xFFFACC15)
    }

    private fun gatherResource(type: ResourceType, energyCost: Float, qtyRange: IntRange) {
        val s = _uiState.value.save
        if (s.energy < energyCost) {
            soundEngine.playError()
            showToast("Low energy! Rest at home to recover.")
            return
        }
        val qty = qtyRange.random()
        soundEngine.playHarvest()
        updateSave {
            val inv = it.inventory.toMutableMap()
            inv[type.name] = (inv[type.name] ?: 0) + qty
            it.copy(
                inventory = inv,
                energy = (it.energy - energyCost).coerceAtLeast(0f),
                resourcesGathered = it.resourcesGathered + qty,
                honeyCollected = it.honeyCollected + if (type == ResourceType.HONEY) qty else 0
            )
        }
        addPopup(s.playerX, s.playerY, "+$qty ${type.emoji}", 0xFF4ADE80)
        spawnBurst(s.playerX, s.playerY, 0xFF84CC16)
    }

    // --- FISHING MINIGAME ---
    fun startFishingMinigame() {
        val s = _uiState.value.save
        if (s.energy < 8f) {
            soundEngine.playError()
            showToast("Too tired to fish. Rest at home!")
            return
        }
        soundEngine.playSplash()
        _uiState.update {
            it.copy(
                fishingState = MinigameFishingState(
                    active = true,
                    phase = FishingPhase.WAITING,
                    progress = 0f,
                    biteWindow = 1.8f + Random.nextFloat() * 1.4f,
                    message = "Line cast! Wait for a ripple..."
                )
            )
        }
    }

    private fun tickFishing(dt: Float) {
        val f = _uiState.value.fishingState
        when (f.phase) {
            FishingPhase.WAITING -> {
                val left = f.biteWindow - dt
                if (left <= 0f) {
                    soundEngine.playSplash()
                    _uiState.update {
                        it.copy(
                            fishingState = f.copy(
                                phase = FishingPhase.BITE,
                                biteWindow = 1.9f,
                                message = "FISH ON! TAP CATCH NOW!"
                            )
                        )
                    }
                } else {
                    _uiState.update { it.copy(fishingState = f.copy(biteWindow = left)) }
                }
            }
            FishingPhase.BITE -> {
                val left = f.biteWindow - dt
                if (left <= 0f) {
                    _uiState.update {
                        it.copy(
                            fishingState = f.copy(
                                phase = FishingPhase.MISSED,
                                message = "It slipped away! Try again."
                            )
                        )
                    }
                } else {
                    _uiState.update { it.copy(fishingState = f.copy(biteWindow = left)) }
                }
            }
            else -> Unit
        }
    }

    fun tapFishingAction() {
        val f = _uiState.value.fishingState
        when (f.phase) {
            FishingPhase.BITE -> {
                val caughtQty = (1..2).random()
                soundEngine.playCoin()
                updateSave {
                    val inv = it.inventory.toMutableMap()
                    inv[ResourceType.FISH.name] = (inv[ResourceType.FISH.name] ?: 0) + caughtQty
                    it.copy(
                        inventory = inv,
                        energy = (it.energy - 8f).coerceAtLeast(0f),
                        fishCaught = it.fishCaught + caughtQty,
                        resourcesGathered = it.resourcesGathered + caughtQty
                    )
                }
                addPopup(_uiState.value.save.playerX, _uiState.value.save.playerY, "+$caughtQty 🐟", 0xFF38BDF8)
                _uiState.update {
                    it.copy(
                        fishingState = f.copy(
                            phase = FishingPhase.CAUGHT,
                            message = "Caught $caughtQty fresh River Fish!"
                        )
                    )
                }
            }
            FishingPhase.WAITING -> {
                _uiState.update {
                    it.copy(fishingState = f.copy(phase = FishingPhase.MISSED, message = "Pulled too early! Wait for bite."))
                }
            }
            FishingPhase.CAUGHT, FishingPhase.MISSED -> {
                _uiState.update { it.copy(fishingState = MinigameFishingState(active = false)) }
            }
            else -> Unit
        }
    }

    fun closeFishing() {
        _uiState.update { it.copy(fishingState = MinigameFishingState(active = false)) }
    }

    // --- FARM PLOTS ---
    private fun handleFarmPlotTap(plotIndex: Int) {
        val plot = _uiState.value.save.farmPlots.getOrNull(plotIndex) ?: return
        if (plot.unlocked && plot.ready && plot.cropName != null) {
            harvestPlot(plotIndex)
        } else {
            openSheet(ActiveSheet.FARM_PLOTS)
        }
    }

    fun unlockPlot(plotIndex: Int) {
        val s = _uiState.value.save
        val cost = GameCatalog.getPlotCost(plotIndex)
        if (s.cash < cost) {
            soundEngine.playError()
            showToast("Need ${GameCatalog.formatRupees(cost)} to buy this farmland!")
            return
        }
        soundEngine.playCoin()
        updateSave {
            val plots = it.farmPlots.map { p ->
                if (p.plotId == plotIndex) p.copy(unlocked = true) else p
            }
            it.copy(cash = it.cash - cost, farmPlots = plots, approval = (it.approval + 1).coerceAtMost(100))
        }
        addPopup(s.playerX, s.playerY, "Plot #${plotIndex + 1} Bought!", 0xFF4ADE80)
    }

    fun plantCrop(plotIndex: Int, crop: CropType) {
        val s = _uiState.value.save
        if (s.cash < crop.seedCost) {
            soundEngine.playError()
            showToast("Need ${GameCatalog.formatRupees(crop.seedCost)} for seeds!")
            return
        }
        soundEngine.playHarvest()
        updateSave {
            val plots = it.farmPlots.map { p ->
                if (p.plotId == plotIndex) p.copy(cropName = crop.name, progress = 0f, ready = false) else p
            }
            it.copy(cash = it.cash - crop.seedCost, farmPlots = plots)
        }
        showToast("Planted ${crop.displayName}!")
    }

    fun harvestPlot(plotIndex: Int) {
        val s = _uiState.value.save
        val plot = s.farmPlots.getOrNull(plotIndex) ?: return
        val crop = plot.cropName?.let { runCatching { CropType.valueOf(it) }.getOrNull() } ?: return
        if (!plot.ready) return
        val tractorBonus = if (s.getVehicleEnum() == VehicleType.TRACTOR || s.ownedVehicles.contains(VehicleType.TRACTOR.name)) 1.5f else 1f
        val qty = (crop.yieldQty * tractorBonus).roundToInt().coerceAtLeast(1)
        soundEngine.playCoin()
        updateSave {
            val inv = it.inventory.toMutableMap()
            inv[crop.yieldResource.name] = (inv[crop.yieldResource.name] ?: 0) + qty
            val plots = it.farmPlots.map { p ->
                if (p.plotId == plotIndex) p.copy(cropName = null, progress = 0f, ready = false) else p
            }
            it.copy(
                inventory = inv,
                farmPlots = plots,
                cropsHarvested = it.cropsHarvested + qty
            )
        }
        addPopup(s.playerX, s.playerY, "+$qty ${crop.yieldResource.emoji}", 0xFFFACC15)
        spawnBurst(s.playerX, s.playerY, 0xFFFACC15)
    }

    // --- MARKET TRADING ---
    fun sellResource(type: ResourceType, qty: Int) {
        val s = _uiState.value.save
        val have = s.getInventoryCount(type)
        val sellQty = qty.coerceAtMost(have)
        if (sellQty <= 0) return
        val unitPrice = _uiState.value.marketPrices[type.name] ?: type.basePrice
        val total = unitPrice * sellQty
        soundEngine.playCoin()
        updateSave {
            val inv = it.inventory.toMutableMap()
            val rem = have - sellQty
            if (rem <= 0) inv.remove(type.name) else inv[type.name] = rem
            it.copy(
                inventory = inv,
                cash = it.cash + total,
                totalEarned = it.totalEarned + total,
                marketSalesTotal = it.marketSalesTotal + total
            )
        }
        addPopup(s.playerX, s.playerY, "+${GameCatalog.formatCompact(total)}", 0xFFFACC15)
    }

    fun sellAllResources() {
        val s = _uiState.value.save
        if (s.inventory.isEmpty()) return
        var earned = 0L
        s.inventory.forEach { (key, count) ->
            val price = _uiState.value.marketPrices[key] ?: 50L
            earned += price * count
        }
        soundEngine.playCoin()
        updateSave {
            it.copy(
                inventory = emptyMap(),
                cash = it.cash + earned,
                totalEarned = it.totalEarned + earned,
                marketSalesTotal = it.marketSalesTotal + earned
            )
        }
        addPopup(s.playerX, s.playerY, "+${GameCatalog.formatCompact(earned)}", 0xFFFACC15)
        showToast("Sold all goods for ${GameCatalog.formatRupees(earned)}!")
    }

    // --- LIVESTOCK, VEHICLES, HOMES, BUSINESSES ---
    fun buyAnimal(animal: AnimalType) {
        val s = _uiState.value.save
        if (s.cash < animal.cost) {
            soundEngine.playError()
            showToast("Need ${GameCatalog.formatRupees(animal.cost)}!")
            return
        }
        soundEngine.playCoin()
        updateSave {
            val map = it.animals.toMutableMap()
            map[animal.name] = (map[animal.name] ?: 0) + 1
            it.copy(cash = it.cash - animal.cost, animals = map)
        }
        showToast("Added 1 ${animal.displayName} to your farm!")
    }

    fun buyOrEquipVehicle(vehicle: VehicleType) {
        val s = _uiState.value.save
        if (s.ownedVehicles.contains(vehicle.name)) {
            soundEngine.playClick()
            updateSave { it.copy(currentVehicle = vehicle.name) }
            showToast("Now riding: ${vehicle.displayName}")
            return
        }
        if (s.cash < vehicle.cost) {
            soundEngine.playError()
            showToast("Need ${GameCatalog.formatRupees(vehicle.cost)}!")
            return
        }
        soundEngine.playLevelUp()
        val approvalBoost = if (vehicle.minLevel >= 7) 4 else 1
        updateSave {
            it.copy(
                cash = it.cash - vehicle.cost,
                ownedVehicles = it.ownedVehicles + vehicle.name,
                currentVehicle = vehicle.name,
                approval = (it.approval + approvalBoost).coerceAtMost(100)
            )
        }
        showToast("Purchased & equipped ${vehicle.displayName}!")
    }

    fun upgradeHome(target: HomeTier) {
        val s = _uiState.value.save
        if (target.tier <= s.homeTier) return
        if (s.cash < target.cost) {
            soundEngine.playError()
            showToast("Need ${GameCatalog.formatRupees(target.cost)}!")
            return
        }
        soundEngine.playLevelUp()
        updateSave {
            it.copy(
                cash = it.cash - target.cost,
                homeTier = target.tier,
                energy = target.maxEnergy.toFloat(),
                approval = (it.approval + 3).coerceAtMost(100)
            )
        }
        showToast("Home upgraded to ${target.displayName}!")
    }

    fun buyBusiness(type: BusinessType) {
        val s = _uiState.value.save
        if (s.ownedBusinessTypes().contains(type)) return
        if (s.cash < type.cost) {
            soundEngine.playError()
            showToast("Need ${GameCatalog.formatRupees(type.cost)}!")
            return
        }
        soundEngine.playLevelUp()
        updateSave {
            val next = it.businesses.toMutableList()
            next.add(BusinessState(type.name, owned = true, workers = 1))
            it.copy(
                cash = it.cash - type.cost,
                businesses = next,
                approval = (it.approval + type.approvalGain).coerceAtMost(100)
            )
        }
        showToast("Opened ${type.displayName}! Passive income active.")
    }

    fun hireWorker(type: BusinessType) {
        val s = _uiState.value.save
        val current = s.getBusinessWorkers(type)
        if (current >= type.maxWorkers) return
        if (s.cash < type.workerCost) {
            soundEngine.playError()
            showToast("Need ${GameCatalog.formatRupees(type.workerCost)} to hire!")
            return
        }
        soundEngine.playCoin()
        updateSave {
            val next = it.businesses.map { b ->
                if (b.typeName == type.name) b.copy(workers = b.workers + 1) else b
            }
            it.copy(cash = it.cash - type.workerCost, businesses = next)
        }
        showToast("Hired worker for ${type.displayName}!")
    }

    // --- WELFARE & GOVERNANCE ---
    fun buildWelfareProject(project: WelfareProject) {
        val s = _uiState.value.save
        if (s.hasProject(project)) return
        if (s.cash < project.cost) {
            soundEngine.playError()
            showToast("Need ${GameCatalog.formatRupees(project.cost)}!")
            return
        }
        soundEngine.playLevelUp()
        updateSave {
            it.copy(
                cash = it.cash - project.cost,
                completedProjects = it.completedProjects + project.name,
                approval = (it.approval + project.approvalGain).coerceAtMost(100)
            )
        }
        addPopup(s.playerX, s.playerY, "+${project.approvalGain}% Support", 0xFF22A699)
        showToast("Completed ${project.displayName}! Public love grows!")
    }

    fun deliverPublicSpeech() {
        val s = _uiState.value.save
        if (s.energy < 15f) {
            soundEngine.playError()
            showToast("Rest at home before giving a speech!")
            return
        }
        soundEngine.playRallyDrum()
        updateSave {
            it.copy(
                energy = (it.energy - 15f).coerceAtLeast(0f),
                approval = (it.approval + 3).coerceAtMost(100),
                activeSpeechCount = it.activeSpeechCount + 1
            )
        }
        addPopup(s.playerX, s.playerY, "+3% Support!", 0xFFF59E0B)
        showToast("Inspiring rally speech! Villagers cheer your vision.")
    }

    // --- ELECTIONS MINIGAME ---
    fun startElectionCampaign(tier: ElectionTier) {
        val s = _uiState.value.save
        if (s.hasWonElection(tier)) return
        if (s.cash < tier.campaignCost) {
            soundEngine.playError()
            showToast("Need ${GameCatalog.formatRupees(tier.campaignCost)} for campaign!")
            return
        }
        if (s.approval < tier.requiredApproval) {
            soundEngine.playError()
            showToast("Build support to ${tier.requiredApproval}% first!")
            return
        }
        soundEngine.playRallyDrum()
        val headStart = ((s.approval - tier.requiredApproval) * 2).coerceIn(0, 22)
        updateSave { it.copy(cash = it.cash - tier.campaignCost, rallyCount = it.rallyCount + 1) }
        _uiState.update {
            it.copy(
                activeSheet = ActiveSheet.NONE,
                electionState = MinigameElectionState(
                    active = true,
                    tier = tier,
                    playerVotes = 52 + headStart,
                    rivalVotes = 48,
                    secondsLeft = 10f,
                    ralliesTapped = 0,
                    finished = false,
                    won = false
                )
            )
        }
    }

    fun tapRallyVote() {
        val e = _uiState.value.electionState
        if (!e.active || e.finished) return
        soundEngine.playRallyDrum()
        _uiState.update {
            it.copy(
                electionState = e.copy(
                    playerVotes = e.playerVotes + 6,
                    ralliesTapped = e.ralliesTapped + 1
                )
            )
        }
    }

    private fun tickElection(dt: Float) {
        val e = _uiState.value.electionState
        val left = (e.secondsLeft - dt).coerceAtLeast(0f)
        val rivalGain = if (Random.nextFloat() < dt * 2.8f) (3..6).random() else 0
        val newRival = e.rivalVotes + rivalGain
        if (left <= 0f) {
            val won = e.playerVotes >= newRival
            if (won) {
                soundEngine.playVictory()
                updateSave {
                    it.copy(
                        wonElections = (it.wonElections + e.tier.name).distinct(),
                        approval = (it.approval + 5).coerceAtMost(100)
                    )
                }
            } else {
                soundEngine.playError()
            }
            _uiState.update {
                it.copy(
                    electionState = e.copy(
                        rivalVotes = newRival,
                        secondsLeft = 0f,
                        finished = true,
                        won = won
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    electionState = e.copy(
                        rivalVotes = newRival,
                        secondsLeft = left
                    )
                )
            }
        }
    }

    fun closeElectionOverlay() {
        _uiState.update { it.copy(electionState = MinigameElectionState(active = false)) }
    }

    // --- LEVEL PROGRESSION ---
    fun promoteLevel() {
        val s = _uiState.value.save
        val next = GameCatalog.getNextLevelSpec(s.level) ?: return
        if (!GameCatalog.canPromote(s)) {
            soundEngine.playError()
            showToast("Complete all requirements to unlock ${next.title}!")
            return
        }
        val newHome = if (next.level == 15) HomeTier.OFFICIAL_RESIDENCE.tier else s.homeTier
        val updated = s.copy(
            level = next.level,
            cash = s.cash + next.rewardCash,
            totalEarned = s.totalEarned + next.rewardCash,
            homeTier = newHome,
            energy = HomeTier.entries.find { it.tier == newHome }?.maxEnergy?.toFloat() ?: s.energy,
            reachedPMVictory = next.level == 15 || s.reachedPMVictory
        )
        if (next.level == 15) {
            soundEngine.playVictory()
        } else {
            soundEngine.playLevelUp()
        }
        spawnBurst(s.playerX, s.playerY, 0xFFFACC15)
        refreshDerivedState(updated, hasExistingSave = true, showTitle = false)
        saveNow(updated)
        _uiState.update {
            it.copy(
                levelUpPopup = if (next.level < 15) next else null,
                showVictoryModal = next.level == 15
            )
        }
    }

    fun fastTravelTo(region: WorldRegion) {
        soundEngine.playClick()
        _tapTarget.value = null
        updateSave { it.copy(playerX = region.centerX, playerY = region.centerY) }
        _uiState.update {
            it.copy(
                activeSheet = ActiveSheet.NONE,
                cameraX = region.centerX,
                cameraY = region.centerY
            )
        }
        showToast("Traveled to ${region.displayName}")
    }

    private fun fluctuateMarketPrices(): Pair<Map<String, Long>, Map<String, Int>> {
        val prices = mutableMapOf<String, Long>()
        val trends = mutableMapOf<String, Int>()
        ResourceType.entries.forEach { res ->
            val factor = 0.78f + Random.nextFloat() * 0.50f
            val newPrice = (res.basePrice * factor).roundToLong().coerceAtLeast(10L)
            prices[res.name] = newPrice
            trends[res.name] = when {
                newPrice > res.basePrice * 1.05 -> 1
                newPrice < res.basePrice * 0.95 -> -1
                else -> 0
            }
        }
        return prices to trends
    }

    private fun updateSave(transform: (GameSaveData) -> GameSaveData) {
        val next = transform(_uiState.value.save)
        refreshDerivedState(next, hasExistingSave = true, showTitle = _uiState.value.showTitleScreen)
        saveNow(next)
    }

    private fun refreshDerivedState(save: GameSaveData, hasExistingSave: Boolean, showTitle: Boolean) {
        val guidance = GameCatalog.getMissionGuidance(save)
        _uiState.update {
            it.copy(
                isLoaded = true,
                showTitleScreen = showTitle,
                hasExistingSave = hasExistingSave,
                save = save,
                canPromote = GameCatalog.canPromote(save),
                nextLevelSpec = GameCatalog.getNextLevelSpec(save.level),
                activeMissionTargetX = guidance.first,
                activeMissionTargetY = guidance.second,
                activeMissionHint = guidance.third,
                passiveIncomePerCycle = GameCatalog.calculatePassiveIncome(save)
            )
        }
    }

    private fun saveNow(data: GameSaveData) {
        viewModelScope.launch { repository.saveGame(data) }
    }

    private fun addPopup(x: Float, y: Float, text: String, colorHex: Long) {
        val id = popupIdCounter++
        _uiState.update {
            it.copy(popups = it.popups + FloatingPopup(id, x, y, text, colorHex))
        }
    }

    private fun spawnBurst(x: Float, y: Float, colorHex: Long) {
        val burst = List(12) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val spd = 1.6f + Random.nextFloat() * 2.4f
            WorldParticle(
                x = x, y = y,
                vx = cos(angle) * spd,
                vy = sin(angle) * spd,
                life = 0.65f,
                maxLife = 0.65f,
                colorHex = colorHex,
                size = 4.2f
            )
        }
        _uiState.update { it.copy(particles = it.particles + burst) }
    }

    private fun showToast(msg: String) {
        toastClearJob?.cancel()
        _uiState.update { it.copy(toastMessage = msg) }
        toastClearJob = viewModelScope.launch {
            delay(2800)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.clearSave()
            val fresh = GameSaveData()
            soundEngine.enabled = true
            _tapTarget.value = null
            refreshDerivedState(fresh, hasExistingSave = false, showTitle = true)
            showToast("Progress reset.")
        }
    }
}
