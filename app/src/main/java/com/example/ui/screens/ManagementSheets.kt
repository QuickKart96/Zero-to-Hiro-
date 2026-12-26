package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.GameCatalog
import com.example.game.engine.WorldMap
import com.example.game.model.*
import com.example.game.viewmodel.GameViewModel
import com.example.ui.theme.*

@Composable
fun ActiveSheetHost(
    uiState: GameUiState,
    viewModel: GameViewModel
) {
    if (uiState.activeSheet == ActiveSheet.NONE) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable { viewModel.closeSheet() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = EmeraldSurface,
            border = BorderStroke(1.5.dp, EmeraldHighlight),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .fillMaxHeight(0.76f)
                .clickable(enabled = false) {}
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SheetHeader(
                    title = when (uiState.activeSheet) {
                        ActiveSheet.MISSIONS -> "15-Level Journey"
                        ActiveSheet.MARKET -> "Mandi Market & Bag"
                        ActiveSheet.FARM_PLOTS -> "Farmland Plots"
                        ActiveSheet.EMPIRE -> "Empire, Livestock & Homes"
                        ActiveSheet.VEHICLES -> "Wheels Showroom"
                        ActiveSheet.POLITICS -> "Welfare, Elections & Parliament"
                        ActiveSheet.MAP -> "Open World Map"
                        ActiveSheet.SETTINGS -> "Game Menu"
                        ActiveSheet.NONE -> ""
                    },
                    onClose = { viewModel.closeSheet() }
                )

                when (uiState.activeSheet) {
                    ActiveSheet.MISSIONS -> MissionsSheetBody(uiState, viewModel)
                    ActiveSheet.MARKET -> MarketSheetBody(uiState, viewModel)
                    ActiveSheet.FARM_PLOTS -> FarmPlotsSheetBody(uiState, viewModel)
                    ActiveSheet.EMPIRE -> EmpireSheetBody(uiState, viewModel)
                    ActiveSheet.VEHICLES -> VehiclesSheetBody(uiState, viewModel)
                    ActiveSheet.POLITICS -> PoliticsSheetBody(uiState, viewModel)
                    ActiveSheet.MAP -> WorldMapSheetBody(uiState, viewModel)
                    ActiveSheet.SETTINGS -> SettingsSheetBody(uiState, viewModel)
                    ActiveSheet.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun SheetHeader(title: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = GoldCoin)
        IconButton(onClick = onClose, modifier = Modifier.testTag("sheet_close_button")) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = IvoryLight)
        }
    }
    HorizontalDivider(color = EmeraldHighlight)
}

@Composable
private fun MissionsSheetBody(uiState: GameUiState, vm: GameViewModel) {
    val save = uiState.save
    val next = uiState.nextLevelSpec

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (next != null) {
            item {
                val reqs = GameCatalog.getLevelRequirementsList(save, next)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = EmeraldCard,
                    border = BorderStroke(1.5.dp, SaffronPrimary)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("NEXT: Lvl ${next.level} ${next.title}", style = MaterialTheme.typography.titleMedium, color = GoldCoin)
                            Text("+${GameCatalog.formatCompact(next.rewardCash)}", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                        }
                        Text(next.tagline, style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                        reqs.forEach { req ->
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(req.label, style = MaterialTheme.typography.labelMedium, color = if (req.met) EmeraldSuccess else IvoryLight)
                                    Text(req.current, style = MaterialTheme.typography.labelMedium, color = if (req.met) EmeraldSuccess else GoldCoin)
                                }
                                LinearProgressIndicator(
                                    progress = { req.progress },
                                    color = if (req.met) EmeraldSuccess else SaffronPrimary,
                                    trackColor = EmeraldDeep,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                        if (uiState.canPromote) {
                            Button(
                                onClick = { vm.closeSheet(); vm.promoteLevel() },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = EmeraldDeep),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("sheet_promote_button")
                            ) {
                                Text("PROMOTE TO ${next.title.uppercase()}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        items(GameCatalog.LEVELS) { spec ->
            val reached = save.level >= spec.level
            val isCurrent = save.level == spec.level
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isCurrent) EmeraldHighlight else if (reached) EmeraldCard else EmeraldDeep,
                border = BorderStroke(1.dp, if (isCurrent) GoldCoin else EmeraldHighlight.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (reached) SaffronPrimary else EmeraldCard,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("${spec.level}", fontWeight = FontWeight.Bold, color = if (reached) EmeraldDeep else IvoryMuted)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(spec.title, style = MaterialTheme.typography.titleMedium, color = if (reached) IvoryLight else IvoryMuted)
                        Text(spec.objectiveSummary, style = MaterialTheme.typography.bodyMedium, color = IvoryMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (reached) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Reached", tint = EmeraldSuccess, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketSheetBody(uiState: GameUiState, vm: GameViewModel) {
    val save = uiState.save
    val totalItems = save.inventory.values.sum()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Bag: $totalItems items", style = MaterialTheme.typography.titleMedium, color = IvoryLight)
                Text("Prices update every morning", style = MaterialTheme.typography.labelSmall, color = IvoryMuted)
            }
            Button(
                onClick = { vm.sellAllResources() },
                enabled = totalItems > 0,
                colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = EmeraldDeep),
                modifier = Modifier.heightIn(min = 48.dp).testTag("sell_all_button")
            ) {
                Text("SELL ALL", style = MaterialTheme.typography.labelLarge)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ResourceType.entries) { res ->
                val count = save.getInventoryCount(res)
                val price = uiState.marketPrices[res.name] ?: res.basePrice
                val trend = uiState.marketTrends[res.name] ?: 0
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldCard,
                    border = BorderStroke(1.dp, if (count > 0) SaffronPrimary.copy(alpha = 0.5f) else EmeraldHighlight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(res.emoji, fontSize = 24.sp)
                            Column {
                                Text(res.displayName, style = MaterialTheme.typography.titleMedium, color = IvoryLight)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(GameCatalog.formatRupees(price), style = MaterialTheme.typography.labelMedium, color = GoldCoin)
                                    val tTxt = when (trend) { 1 -> "▲ High"; -1 -> "▼ Low"; else -> "— Avg" }
                                    val tCol = when (trend) { 1 -> EmeraldSuccess; -1 -> TerracottaWarm; else -> IvoryMuted }
                                    Text(tTxt, style = MaterialTheme.typography.labelSmall, color = tCol)
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("x$count", style = MaterialTheme.typography.titleMedium, color = if (count > 0) IvoryLight else IvoryMuted)
                            Button(
                                onClick = { vm.sellResource(res, count) },
                                enabled = count > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Sell", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmPlotsSheetBody(uiState: GameUiState, vm: GameViewModel) {
    val save = uiState.save
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(save.farmPlots) { plot ->
            val cost = GameCatalog.getPlotCost(plot.plotId)
            val crop = plot.cropName?.let { runCatching { CropType.valueOf(it) }.getOrNull() }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldCard,
                border = BorderStroke(1.dp, if (plot.ready) GoldCoin else EmeraldHighlight)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Agricultural Plot #${plot.plotId + 1}", style = MaterialTheme.typography.titleMedium, color = IvoryLight)
                        if (!plot.unlocked) {
                            Button(
                                onClick = { vm.unlockPlot(plot.plotId) },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Buy ${GameCatalog.formatCompact(cost)}")
                            }
                        } else if (plot.ready && crop != null) {
                            Button(
                                onClick = { vm.harvestPlot(plot.plotId) },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = EmeraldDeep),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("HARVEST ${crop.yieldResource.emoji}")
                            }
                        } else if (crop != null) {
                            Text("${crop.displayName} ${(plot.progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                        }
                    }

                    if (plot.unlocked && crop != null && !plot.ready) {
                        LinearProgressIndicator(
                            progress = { plot.progress },
                            color = EmeraldSuccess,
                            trackColor = EmeraldDeep,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }

                    if (plot.unlocked && crop == null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            CropType.entries.forEach { c ->
                                OutlinedButton(
                                    onClick = { vm.plantCrop(plot.plotId, c) },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, SaffronPrimary.copy(alpha = 0.6f)),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("${c.yieldResource.emoji}\n₹${c.seedCost}", fontSize = 11.sp, color = IvoryLight)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmpireSheetBody(uiState: GameUiState, vm: GameViewModel) {
    val save = uiState.save
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Businesses", "Livestock", "Homes")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab, containerColor = EmeraldDeep, contentColor = GoldCoin) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when (tab) {
                0 -> items(BusinessType.entries) { biz ->
                    val owned = save.ownedBusinessTypes().contains(biz)
                    val workers = save.getBusinessWorkers(biz)
                    Surface(shape = RoundedCornerShape(16.dp), color = EmeraldCard, border = BorderStroke(1.dp, if (owned) EmeraldSuccess else EmeraldHighlight)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(biz.displayName, style = MaterialTheme.typography.titleMedium, color = IvoryLight)
                                Text("+${GameCatalog.formatCompact(biz.incomePerTick)}/tick", style = MaterialTheme.typography.labelMedium, color = GoldCoin)
                            }
                            Text(biz.description, style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                if (!owned) {
                                    Text("Unlocks best at Lvl ${biz.minLevel}", style = MaterialTheme.typography.labelSmall, color = PeacockBright)
                                    Button(
                                        onClick = { vm.buyBusiness(biz) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Buy ${GameCatalog.formatCompact(biz.cost)}")
                                    }
                                } else {
                                    Text("Workers: $workers/${biz.maxWorkers}", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                                    if (workers < biz.maxWorkers) {
                                        OutlinedButton(
                                            onClick = { vm.hireWorker(biz) },
                                            border = BorderStroke(1.dp, GoldCoin),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Hire ${GameCatalog.formatCompact(biz.workerCost)}", color = GoldCoin)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> items(AnimalType.entries) { animal ->
                    val count = save.getAnimalCount(animal)
                    Surface(shape = RoundedCornerShape(16.dp), color = EmeraldCard, border = BorderStroke(1.dp, EmeraldHighlight)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${animal.produce.emoji} ${animal.displayName} (Own $count)", style = MaterialTheme.typography.titleMedium, color = IvoryLight)
                                Text("Produces ${animal.produce.displayName} + ${GameCatalog.formatRupees(animal.passiveBonus)}/tick", style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                            }
                            Button(
                                onClick = { vm.buyAnimal(animal) },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(GameCatalog.formatCompact(animal.cost))
                            }
                        }
                    }
                }
                2 -> items(HomeTier.entries.filter { it != HomeTier.OFFICIAL_RESIDENCE }) { home ->
                    val isCurrent = save.homeTier == home.tier
                    val owned = save.homeTier >= home.tier
                    Surface(shape = RoundedCornerShape(16.dp), color = EmeraldCard, border = BorderStroke(1.dp, if (isCurrent) GoldCoin else EmeraldHighlight)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(home.displayName, style = MaterialTheme.typography.titleMedium, color = if (isCurrent) GoldCoin else IvoryLight)
                                Text("${home.description} • Max Energy ${home.maxEnergy}", style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                            }
                            if (owned) {
                                Text(if (isCurrent) "Active" else "Upgraded", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                            } else {
                                Button(
                                    onClick = { vm.upgradeHome(home) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(GameCatalog.formatCompact(home.cost))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VehiclesSheetBody(uiState: GameUiState, vm: GameViewModel) {
    val save = uiState.save
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(VehicleType.entries) { v ->
            val owned = save.ownedVehicles.contains(v.name)
            val active = save.currentVehicle == v.name
            Surface(shape = RoundedCornerShape(16.dp), color = EmeraldCard, border = BorderStroke(1.5.dp, if (active) GoldCoin else EmeraldHighlight)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${v.displayName} (${v.speedMultiplier}x)", style = MaterialTheme.typography.titleMedium, color = if (active) GoldCoin else IvoryLight)
                        Text(v.description, style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                    }
                    Button(
                        onClick = { vm.buyOrEquipVehicle(v) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) EmeraldSuccess else SaffronPrimary,
                            contentColor = EmeraldDeep
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(when { active -> "Riding"; owned -> "Equip"; else -> GameCatalog.formatCompact(v.cost) })
                    }
                }
            }
        }
    }
}

@Composable
private fun PoliticsSheetBody(uiState: GameUiState, vm: GameViewModel) {
    val save = uiState.save
    var tab by remember { mutableIntStateOf(0) }
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab, containerColor = EmeraldDeep, contentColor = GoldCoin) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Welfare Projects") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Elections (${save.wonElections.size}/5)") })
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = PeacockTeal.copy(alpha = 0.35f), border = BorderStroke(1.dp, PeacockBright)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Public Support: ${save.approval}%", style = MaterialTheme.typography.titleMedium, color = IvoryLight)
                            Text("Deliver a speech to rally villagers (+3%)", style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                        }
                        Button(
                            onClick = { vm.deliverPublicSpeech() },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = EmeraldDeep),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("speech_button")
                        ) {
                            Text("SPEECH")
                        }
                    }
                }
            }
            if (tab == 0) {
                items(WelfareProject.entries) { proj ->
                    val done = save.hasProject(proj)
                    Surface(shape = RoundedCornerShape(16.dp), color = EmeraldCard, border = BorderStroke(1.dp, if (done) EmeraldSuccess else EmeraldHighlight)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(proj.displayName, style = MaterialTheme.typography.titleMedium, color = IvoryLight)
                                Text("${proj.passiveImpact} • +${proj.approvalGain}% Support", style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                            }
                            if (done) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Built", tint = EmeraldSuccess)
                            } else {
                                Button(
                                    onClick = { vm.buildWelfareProject(proj) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(GameCatalog.formatCompact(proj.cost))
                                }
                            }
                        }
                    }
                }
            } else {
                items(ElectionTier.entries) { tier ->
                    val won = save.hasWonElection(tier)
                    Surface(shape = RoundedCornerShape(16.dp), color = EmeraldCard, border = BorderStroke(1.dp, if (won) GoldCoin else EmeraldHighlight)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(tier.title, style = MaterialTheme.typography.titleMedium, color = if (won) GoldCoin else IvoryLight)
                                Text(if (won) "WON" else "${tier.requiredApproval}% req", style = MaterialTheme.typography.labelLarge, color = if (won) EmeraldSuccess else PeacockBright)
                            }
                            Text("Rival: ${tier.rivalName} • Cost ${GameCatalog.formatCompact(tier.campaignCost)}", style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                            if (!won) {
                                Button(
                                    onClick = { vm.startElectionCampaign(tier) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = EmeraldDeep),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Text("RUN CAMPAIGN & ELECTION")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldMapSheetBody(uiState: GameUiState, vm: GameViewModel) {
    val save = uiState.save
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmeraldDeep,
                border = BorderStroke(1.5.dp, EmeraldHighlight),
                modifier = Modifier.fillMaxWidth().height(170.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    val sx = size.width / WorldMap.WORLD_WIDTH
                    val sy = size.height / WorldMap.WORLD_HEIGHT
                    // River strip hint
                    drawRect(Color(0xFF0E7490).copy(alpha = 0.55f), topLeft = Offset(0f, 38f * sy), size = androidx.compose.ui.geometry.Size(34f * sx, 6f * sy))
                    // Regions
                    WorldRegion.entries.forEach { reg ->
                        drawCircle(Color(reg.colorHex), radius = 12f, center = Offset(reg.centerX * sx, reg.centerY * sy))
                    }
                    // Mission Target Ping
                    drawCircle(GoldCoin, radius = 9f, center = Offset(uiState.activeMissionTargetX * sx, uiState.activeMissionTargetY * sy), style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                    // Player dot
                    drawCircle(Color.White, radius = 7f, center = Offset(save.playerX * sx, save.playerY * sy))
                }
            }
        }
        items(WorldRegion.entries) { region ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldCard,
                border = BorderStroke(1.dp, Color(region.colorHex).copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth().clickable { vm.fastTravelTo(region) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(region.displayName, style = MaterialTheme.typography.titleMedium, color = IvoryLight)
                        Text(region.subtitle, style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = SaffronPrimary) {
                        Text("GO", style = MaterialTheme.typography.labelLarge, color = EmeraldDeep, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSheetBody(uiState: GameUiState, vm: GameViewModel) {
    val save = uiState.save
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(shape = RoundedCornerShape(16.dp), color = EmeraldCard) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Progress Snapshot", style = MaterialTheme.typography.titleMedium, color = GoldCoin)
                Text("Level ${save.level}/15 • ${GameCatalog.getLevelSpec(save.level).title}", color = IvoryLight)
                Text("Total Earned: ${GameCatalog.formatRupees(save.totalEarned)}", color = IvoryMuted)
                Text("Farm Shifts: ${save.wageShiftsDone} • Fish Caught: ${save.fishCaught} • Crops: ${save.cropsHarvested}", style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                Text("Businesses: ${save.ownedBusinessTypes().size} • Projects: ${save.completedProjects.size} • Elections Won: ${save.wonElections.size}/5", style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
            }
        }

        Button(
            onClick = { vm.toggleSound() },
            colors = ButtonDefaults.buttonColors(containerColor = PeacockTeal, contentColor = IvoryLight),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (save.soundEnabled) "Audio: ON (Tap to Mute)" else "Audio: OFF (Tap to Enable)")
        }

        OutlinedButton(
            onClick = { vm.openSheet(ActiveSheet.VEHICLES) },
            border = BorderStroke(1.dp, SaffronPrimary),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Open Vehicles Showroom (${save.getVehicleEnum().displayName})", color = GoldCoin)
        }

        OutlinedButton(
            onClick = { vm.openTitleScreen() },
            border = BorderStroke(1.dp, IvoryLight.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Save & Return to Title", color = IvoryLight)
        }

        Spacer(modifier = Modifier.weight(1f))

        if (!confirmReset) {
            TextButton(onClick = { confirmReset = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Reset All Progress", color = CrimsonAlert)
            }
        } else {
            Button(
                onClick = { confirmReset = false; vm.resetAllProgress() },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = IvoryLight),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("CONFIRM RESET TO ₹100 MUD HUT")
            }
        }
    }
}
