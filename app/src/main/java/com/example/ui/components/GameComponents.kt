package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.HorizontalDivider
import com.example.R
import com.example.audio.PinoyAudioManager
import com.example.engine.PinoyCatalog
import com.example.engine.PinoyRelationshipEngine
import com.example.model.ActiveQuizChallenge
import com.example.model.DoctorOption
import com.example.model.EventCategory
import com.example.model.EventChoice
import com.example.model.FamilyTier
import com.example.model.GenderOption
import com.example.model.HousingTier
import com.example.model.LifeEvent
import com.example.model.LifeLegacy
import com.example.model.PendingArrest
import com.example.model.PersonRelationship
import com.example.model.PinoyMilestone
import com.example.model.RelationshipRole
import com.example.model.SavedLife
import com.example.model.SchoolClubType
import com.example.model.StartingAgeStage
import com.example.model.ValidIdType
import com.example.model.formatPesos
import kotlin.math.roundToInt
import com.example.ui.theme.FiestaRoyalBlue
import com.example.ui.theme.JeepneyCrimson
import com.example.ui.theme.ManilaSunGold
import com.example.ui.theme.PesoMonoStyle
import com.example.ui.theme.PinoyAmber
import com.example.ui.theme.PinoyGreen
import com.example.ui.theme.PinoyPurple
import com.example.ui.theme.PinoyRed
import com.example.ui.theme.TropicalTeal

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterHeaderCard(
    life: SavedLife,
    modifier: Modifier = Modifier,
    onCardClick: () -> Unit = {},
    onIllnessClick: () -> Unit = {}
) {
    val netMonthly = life.netMonthlyCashflow()
    val extra = life.extraState()
    val socioClass = life.socioEconomicClass()
    val netWorth = life.netWorthPesos()

    Card(
        onClick = onCardClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("character_header_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (extra.hasActiveIllness) 1.5.dp else 1.dp,
            color = if (extra.hasActiveIllness) PinoyRed.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Jeepney-styled Avatar Badge
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(JeepneyCrimson, ManilaSunGold)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = life.characterName.take(1).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = life.characterName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Edad ${life.age} • ${extra.calendarYear}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Work,
                            contentDescription = "Role",
                            tint = FiestaRoyalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = life.careerTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Hometown",
                            tint = JeepneyCrimson,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = buildString {
                                append(life.hometown)
                                if (life.workingAbroad) append(" • OFW")
                                append(" • ${socioClass.badgeTag}")
                                append(" • Buod ›")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Cash & Net Cashflow Column
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatPesos(life.cashPesos),
                        style = PesoMonoStyle.copy(fontSize = 15.sp),
                        color = if (life.cashPesos >= 0L) PinoyGreen else PinoyRed
                    )
                    if (life.age >= 18L) {
                        Text(
                            text = "Net ${formatPesos(netMonthly, showPlus = true)}/mo",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (netMonthly >= 0L) TropicalTeal else PinoyRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "Baon & Ipon",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (netWorth != life.cashPesos) {
                        Text(
                            text = "NW ${formatPesos(netWorth)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            val hasBadges = extra.hasActiveIllness || life.powerCutActive || life.debt56Pesos > 0L ||
                extra.bankLoanPesos > 0L || life.unpaidBillsPesos > 0L || extra.isInJail ||
                extra.generation > 1 || extra.hasDualCitizenship || life.hasCompanyHmo() || life.hasSeniorOsca()
            if (hasBadges) {
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (extra.hasActiveIllness) {
                        AlertPill(
                            text = "SAKIT: ${extra.activeIllness.label} (Doktor →)",
                            bg = PinoyRed.copy(alpha = 0.16f),
                            fg = PinoyRed,
                            icon = Icons.Filled.LocalHospital,
                            onClick = onIllnessClick
                        )
                    }
                    if (extra.isInJail) {
                        AlertPill(
                            text = "NAKAKULONG (${extra.jailYearsLeft} yrs)",
                            bg = PinoyRed.copy(alpha = 0.16f),
                            fg = PinoyRed
                        )
                    }
                    if (life.hasCompanyHmo()) {
                        AlertPill(
                            text = "HMO Active",
                            bg = PinoyGreen.copy(alpha = 0.14f),
                            fg = PinoyGreen
                        )
                    }
                    if (life.hasSeniorOsca()) {
                        AlertPill(
                            text = "OSCA Senior -20%",
                            bg = FiestaRoyalBlue.copy(alpha = 0.14f),
                            fg = FiestaRoyalBlue
                        )
                    }
                    if (extra.hasDualCitizenship) {
                        AlertPill(
                            text = "Dual Citizen",
                            bg = TropicalTeal.copy(alpha = 0.16f),
                            fg = TropicalTeal
                        )
                    }
                    if (extra.generation > 1) {
                        AlertPill(
                            text = "Gen ${extra.generation}",
                            bg = FiestaRoyalBlue.copy(alpha = 0.14f),
                            fg = FiestaRoyalBlue
                        )
                    }
                    if (life.powerCutActive) {
                        AlertPill(
                            text = "NAPUTULAN NG MERALCO!",
                            bg = PinoyRed.copy(alpha = 0.14f),
                            fg = PinoyRed,
                            icon = Icons.Filled.Bolt
                        )
                    }
                    if (life.unpaidBillsPesos > 0L) {
                        AlertPill(
                            text = "Unpaid: ${formatPesos(life.unpaidBillsPesos)}",
                            bg = PinoyAmber.copy(alpha = 0.16f),
                            fg = PinoyAmber
                        )
                    }
                    if (life.debt56Pesos > 0L) {
                        AlertPill(
                            text = "5-6: ${formatPesos(life.debt56Pesos)}",
                            bg = PinoyRed.copy(alpha = 0.12f),
                            fg = PinoyRed
                        )
                    }
                    if (extra.bankLoanPesos > 0L) {
                        AlertPill(
                            text = "Bank Loan: ${formatPesos(extra.bankLoanPesos)}",
                            bg = PinoyAmber.copy(alpha = 0.15f),
                            fg = PinoyAmber
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertPill(
    text: String,
    bg: Color,
    fg: Color,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun VitalStatsStrip(
    life: SavedLife,
    modifier: Modifier = Modifier
) {
    var prevStats by remember(life.id) {
        mutableStateOf(
            listOf(
                life.health.toInt(),
                life.happiness.toInt(),
                life.smarts.toInt(),
                life.looks.toInt(),
                life.familyTies.toInt()
            )
        )
    }
    var deltas by remember(life.id) { mutableStateOf(listOf(0, 0, 0, 0, 0)) }
    var selectedTipIndex by remember(life.id) { mutableStateOf<Int?>(null) }

    val currentStats = listOf(
        life.health.toInt(),
        life.happiness.toInt(),
        life.smarts.toInt(),
        life.looks.toInt(),
        life.familyTies.toInt()
    )

    LaunchedEffect(currentStats) {
        val diff = currentStats.indices.map { i -> currentStats[i] - prevStats[i] }
        prevStats = currentStats
        if (diff.any { it != 0 }) {
            deltas = diff
            delay(2600L)
            deltas = listOf(0, 0, 0, 0, 0)
        }
    }

    val extra = life.extraState()
    val tips = listOf(
        "Health: Bumaba kung walang gym/check-up, may ${if (extra.hasActiveIllness) extra.activeIllness.label else "sakit"}, o puro instant food. Mag-Doktor, Gym, o Healthy Diet!",
        "Saya: Hindi nabibili ng yaman lang! Nakaka-stress ang sobrang trabaho o utang. Mag-Travel, Simba/Bayanihan, o Bonding sa pamilya!",
        "Talino: Bumababa pag hindi nag-aaral. Mag-Review/Study, Freelance Raket, o mag-aral ng College/TESDA!",
        "Porma: Kailangan ng grooming at pahinga. Mag-Ukay Glow Up, Gym, o Healthy Meal Prep!",
        "Pamilya: Oras > Pera! Kahit mayaman ka, bumababa ito pag walang bonding sa Relasyon tab."
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (selectedTipIndex != null) {
                val idx = selectedTipIndex!!
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .clickable { selectedTipIndex = null }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tips[idx],
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close tip",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatMeter(
                    label = "Health",
                    value = currentStats[0],
                    delta = deltas[0],
                    icon = Icons.Filled.Favorite,
                    selected = selectedTipIndex == 0,
                    onClick = {
                        PinoyAudioManager.playTap()
                        selectedTipIndex = if (selectedTipIndex == 0) null else 0
                    },
                    modifier = Modifier.weight(1f)
                )
                StatMeter(
                    label = "Saya",
                    value = currentStats[1],
                    delta = deltas[1],
                    icon = Icons.Filled.SentimentVerySatisfied,
                    selected = selectedTipIndex == 1,
                    onClick = {
                        PinoyAudioManager.playTap()
                        selectedTipIndex = if (selectedTipIndex == 1) null else 1
                    },
                    modifier = Modifier.weight(1f)
                )
                StatMeter(
                    label = "Talino",
                    value = currentStats[2],
                    delta = deltas[2],
                    icon = Icons.Filled.Psychology,
                    selected = selectedTipIndex == 2,
                    onClick = {
                        PinoyAudioManager.playTap()
                        selectedTipIndex = if (selectedTipIndex == 2) null else 2
                    },
                    modifier = Modifier.weight(1f)
                )
                StatMeter(
                    label = "Porma",
                    value = currentStats[3],
                    delta = deltas[3],
                    icon = Icons.Filled.Face,
                    selected = selectedTipIndex == 3,
                    onClick = {
                        PinoyAudioManager.playTap()
                        selectedTipIndex = if (selectedTipIndex == 3) null else 3
                    },
                    modifier = Modifier.weight(1f)
                )
                StatMeter(
                    label = "Pamilya",
                    value = currentStats[4],
                    delta = deltas[4],
                    icon = Icons.Filled.Groups,
                    selected = selectedTipIndex == 4,
                    onClick = {
                        PinoyAudioManager.playTap()
                        selectedTipIndex = if (selectedTipIndex == 4) null else 4
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatMeter(
    label: String,
    value: Int,
    delta: Int,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (value.coerceIn(0, 100) / 100f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = label
    )
    val barColor = when {
        value >= 65 -> PinoyGreen
        value >= 35 -> PinoyAmber
        else -> PinoyRed
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) barColor.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, tint = barColor, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(2.dp))
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (delta != 0) {
                Spacer(Modifier.width(2.dp))
                Text(
                    text = if (delta > 0) "+$delta" else "$delta",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = if (delta > 0) PinoyGreen else PinoyRed
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = barColor,
            trackColor = barColor.copy(alpha = 0.18f),
            strokeCap = StrokeCap.Round
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (selected) barColor else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
fun LifeEventDialog(
    event: LifeEvent,
    onChoose: (EventChoice) -> Unit
) {
    Dialog(
        onDismissRequest = { /* Mandatory decision like BitLife */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
                width = if (event.isAiGenerated) 2.dp else 1.dp,
                color = if (event.isAiGenerated) ManilaSunGold else MaterialTheme.colorScheme.outline
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Surface(
                    color = if (event.isAiGenerated) ManilaSunGold.copy(alpha = 0.22f)
                    else categoryColor(event.category).copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        if (event.isAiGenerated) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = "AI Twist",
                                tint = ManilaSunGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = if (event.isAiGenerated) "AI SURPRISE PLOT TWIST" else event.category.badge.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (event.isAiGenerated) Color(0xFF8A5200) else categoryColor(event.category)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = event.storyTaglish,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(18.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    event.choices.forEachIndexed { index, choice ->
                        Button(
                            onClick = { onChoose(choice) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("event_choice_$index"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when (index) {
                                    0 -> MaterialTheme.colorScheme.primary
                                    1 -> FiestaRoyalBlue
                                    else -> TropicalTeal
                                }
                            )
                        ) {
                            Text(
                                text = choice.label,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewLifeDialog(
    onDismiss: () -> Unit,
    onCreate: (String, GenderOption, String, FamilyTier, Int) -> Unit
) {
    var name by remember { mutableStateOf(PinoyCatalog.sampleNames.random()) }
    var gender by remember { mutableStateOf(GenderOption.MALE) }
    var hometown by remember { mutableStateOf(PinoyCatalog.hometowns.first()) }
    var familyTier by remember { mutableStateOf(FamilyTier.WORKING_CLASS) }
    var startingAge by remember { mutableIntStateOf(StartingAgeStage.CHILD.defaultAge) }
    val selectedStage = StartingAgeStage.forAge(startingAge)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Bagong Buhay Pinoy",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 40) name = it },
                        label = { Text("Pangalan ng Karakter") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("character_name_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = { name = PinoyCatalog.sampleNames.random() },
                        modifier = Modifier.testTag("randomize_name_button")
                    ) {
                        Icon(Icons.Filled.Casino, contentDescription = "Random Pinoy name", tint = ManilaSunGold)
                    }
                }

                Text("Simulang Edad / Yugto", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    StartingAgeStage.entries.forEach { stage ->
                        FilterChip(
                            selected = selectedStage == stage,
                            onClick = { startingAge = stage.defaultAge },
                            label = {
                                Text(
                                    text = stage.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.testTag("age_stage_${stage.name.lowercase()}")
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${selectedStage.label} (${selectedStage.ageRangeLabel})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Edad $startingAge",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = selectedStage.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = startingAge.toFloat(),
                            onValueChange = { startingAge = it.roundToInt().coerceIn(6, 55) },
                            valueRange = 6f..55f,
                            modifier = Modifier.testTag("starting_age_slider")
                        )
                    }
                }

                Text("Kasarian", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GenderOption.entries.forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text(g.label) }
                        )
                    }
                }

                Text("Probinsya / Lungsod", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PinoyCatalog.hometowns.take(6).forEach { city ->
                        FilterChip(
                            selected = hometown == city,
                            onClick = { hometown = city },
                            label = { Text(city, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Pamilyang Pinagmulan", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FamilyTier.entries.forEach { tier ->
                        val selected = familyTier == tier
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { familyTier = tier }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(tier.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Start: ${formatPesos(tier.startingCash)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PinoyGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = tier.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onCreate(name, gender, hometown, familyTier, startingAge) },
                        enabled = name.isNotBlank(),
                        modifier = Modifier.testTag("start_new_life_confirm_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Simulan (Edad $startingAge)!")
                    }
                }
            }
        }
    }
}

@Composable
fun DeathLegacyDialog(
    legacy: LifeLegacy,
    livingChildren: List<PersonRelationship> = emptyList(),
    onContinueAsChild: (PersonRelationship) -> Unit = {},
    onArchive: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Filled.EmojiEvents,
                contentDescription = "Pinoy Life Ribbon",
                tint = ManilaSunGold,
                modifier = Modifier.size(40.dp)
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = legacy.ribbonTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = JeepneyCrimson
                )
                Text(
                    text = "${legacy.characterName} • Edad ${legacy.finalAge}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(legacy.causeOfDeath, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = legacy.ribbonSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Net Worth: ${formatPesos(legacy.netWorthPesos)}",
                            style = PesoMonoStyle.copy(fontSize = 14.sp),
                            color = if (legacy.netWorthPesos >= 0L) PinoyGreen else PinoyRed
                        )
                        Text(
                            "Pinakamataas na Role: ${legacy.highestCareer}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        legacy.highlights.take(4).forEach { h ->
                            Text("• $h", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                if (livingChildren.isNotEmpty()) {
                    Surface(
                        color = TropicalTeal.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TropicalTeal.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Ituloy bilang Anak (Next Generation!)",
                                style = MaterialTheme.typography.titleSmall,
                                color = TropicalTeal
                            )
                            Text(
                                text = "Ipamana ang ipon, bahay, at negosyo sa isa sa mga anak mo:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            livingChildren.take(4).forEach { kid ->
                                Button(
                                    onClick = { onContinueAsChild(kid) },
                                    colors = ButtonDefaults.buttonColors(containerColor = TropicalTeal),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Play as ${kid.name} (Edad ${kid.age})")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onArchive,
                modifier = Modifier.testTag("archive_legacy_button")
            ) {
                Text("I-save sa Legacy Hall")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Isara") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudHubBottomSheet(
    lives: List<SavedLife>,
    legacies: List<LifeLegacy>,
    activeLifeId: String?,
    onSelectLife: (String) -> Unit,
    onDeleteLife: (String) -> Unit,
    onDeleteLegacy: (String) -> Unit,
    onCreateNewLifeClick: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Fiesta Header Art
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_fiesta_banner_1797104962825),
                    contentDescription = "Filipino barangay fiesta banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xBB231914))))
                )
                Text(
                    text = "Trophy Case & Cloud Saves",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                )
            }

            // Compute unlocked Pinoy Milestones across all saved lives (including live state checks!)
            val unlockedMilestones = remember(lives) {
                val set = mutableSetOf<PinoyMilestone>()
                lives.forEach { slot ->
                    val ex = slot.extraState()
                    set.addAll(ex.milestones)
                    if (slot.netWorthPesos() >= 1_000_000L) set.add(PinoyMilestone.FIRST_MILYONARYO)
                    if (slot.prcLicensed) set.add(PinoyMilestone.BOARD_PASSER)
                    if (ex.ownedIds.size >= ValidIdType.entries.size) set.add(PinoyMilestone.COMPLETE_IDS)
                    if (ex.properties.size >= 2) set.add(PinoyMilestone.PAUPAHAN_TYCOON)
                    if ((ex.pet?.happiness ?: 0) >= 90) set.add(PinoyMilestone.PET_LOVER)
                    if (slot.partnerName.isNotBlank() && slot.familyTies >= 90L) set.add(PinoyMilestone.SANA_ALL)
                    if (ex.vloggerFollowers >= 100_000L) set.add(PinoyMilestone.VIRAL_VLOGGER)
                    if (slot.careerId in setOf("PRO_PBA_PLAYER", "PRO_ESPORTS", "OPM_ARTISTA", "SENATOR")) set.add(PinoyMilestone.FAME_STAR)
                    if (ex.hasDualCitizenship) set.add(PinoyMilestone.GLOBAL_PINOY)
                    if (ex.generation >= 2) set.add(PinoyMilestone.DYNASTY_LEGACY)
                }
                set.toSet()
            }

            var hubSection by remember { mutableIntStateOf(0) } // 0 = Medalya, 1 = Saves, 2 = Legacy
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = hubSection == 0,
                    onClick = { hubSection = 0 },
                    label = { Text("Medalya (${unlockedMilestones.size}/${PinoyMilestone.entries.size})") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = hubSection == 1,
                    onClick = { hubSection = 1 },
                    label = { Text("Saves (${lives.size})") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = hubSection == 2,
                    onClick = { hubSection = 2 },
                    label = { Text("Legacy (${legacies.size})") },
                    modifier = Modifier.weight(1f)
                )
            }

            if (hubSection == 0) {
                // Mga Medalyang Pinoy Trophy Case
                val progress = unlockedMilestones.size.toFloat() / PinoyMilestone.entries.size.toFloat()
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ManilaSunGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ManilaSunGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Mga Medalyang Pinoy", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${unlockedMilestones.size} / ${PinoyMilestone.entries.size} Unlocked",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = PinoyAmber
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = ManilaSunGold,
                            trackColor = ManilaSunGold.copy(alpha = 0.2f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                PinoyMilestone.entries.forEach { badge ->
                    val earned = badge in unlockedMilestones
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (earned) PinoyGreen.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        border = BorderStroke(
                            1.dp,
                            if (earned) PinoyGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (earned) Icons.Filled.EmojiEvents else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (earned) ManilaSunGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (earned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = badge.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (earned) {
                                Surface(
                                    color = PinoyGreen.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "UNLOCKED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = PinoyGreen,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (hubSection == 1) {
                Button(
                    onClick = {
                        onDismiss()
                        onCreateNewLifeClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("hub_new_life_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Gumawa ng Bagong Buhay")
                }

                Text("Mga Aktibong Buhay (${lives.size})", style = MaterialTheme.typography.titleMedium)
                if (lives.isEmpty()) {
                    Text(
                        "Wala pang naka-save na buhay. Gumawa ng bago para magsimula!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    lives.forEach { slot ->
                        val isCurrent = slot.id == activeLifeId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectLife(slot.id)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${slot.characterName} (Edad ${slot.age})",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        "${slot.careerTitle} • ${formatPesos(slot.cashPesos)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteLife(slot.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete save", tint = PinoyRed)
                                }
                            }
                        }
                    }
                }
            } else {
                Text("Pinoy Legacy Hall (${legacies.size})", style = MaterialTheme.typography.titleMedium)
                if (legacies.isEmpty()) {
                    Text(
                        "Tapusin ang isang buhay para kumolekta ng Pinoy Life Ribbons dito!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    legacies.forEach { leg ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ManilaSunGold)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${leg.ribbonTitle} — ${leg.characterName}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        "Edad ${leg.finalAge} • ${leg.highestCareer} • ${formatPesos(leg.netWorthPesos)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                IconButton(onClick = { onDeleteLegacy(leg.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete legacy", tint = PinoyRed)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorClinicBottomSheet(
    life: SavedLife,
    onSelectOption: (DoctorOption) -> Unit,
    onDismiss: () -> Unit
) {
    val healthVal = life.health.toInt().coerceIn(0, 100)
    val healthColor = when {
        healthVal >= 65 -> PinoyGreen
        healthVal >= 35 -> PinoyAmber
        else -> PinoyRed
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(healthColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalHospital,
                        contentDescription = "Doctor",
                        tint = healthColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Klinika & Ospital", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Kalusugan: $healthVal/100 • Cash: ${formatPesos(life.cashPesos)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { healthVal / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = healthColor,
                trackColor = healthColor.copy(alpha = 0.18f),
                strokeCap = StrokeCap.Round
            )

            val extra = life.extraState()
            if (extra.hasActiveIllness) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PinoyRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, PinoyRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Aktibong Sakit: ${extra.activeIllness.label}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = PinoyRed
                        )
                        Text(
                            text = extra.activeIllness.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Yearly Drain: -${extra.activeIllness.healthDrainPerYear} Health • -${extra.activeIllness.happinessDrainPerYear} Saya kung hindi gagamutin!",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PinoyRed
                        )
                    }
                }
            }

            val hasPhilHealth = ValidIdType.PHILHEALTH in extra.ownedIds
            val hasHmo = life.hasCompanyHmo()
            val hasSenior = life.hasSeniorOsca()
            val discountTags = buildList {
                if (hasPhilHealth) add("PhilHealth 40%")
                if (hasHmo) add("HMO 35%")
                if (hasSenior) add("Senior 20%")
            }
            var discountFactor = 1.0
            if (hasPhilHealth) discountFactor *= 0.60
            if (hasHmo) discountFactor *= 0.65
            if (hasSenior) discountFactor *= 0.80

            DoctorOption.entries.forEach { option ->
                val actualCost = if (option == DoctorOption.PRIVATE_CLINIC || option == DoctorOption.PRIVATE_HOSPITAL) {
                    (option.costPesos * discountFactor).toLong()
                } else {
                    option.costPesos
                }
                val canAfford = life.cashPesos >= actualCost
                val curePct = when (option) {
                    DoctorOption.BARANGAY_HEALTH_CENTER -> 55
                    DoctorOption.PRIVATE_CLINIC -> 82
                    DoctorOption.PRIVATE_HOSPITAL -> 96
                    DoctorOption.ALBULARYO -> 25
                }
                val tint = when (option) {
                    DoctorOption.BARANGAY_HEALTH_CENTER -> TropicalTeal
                    DoctorOption.PRIVATE_CLINIC -> FiestaRoyalBlue
                    DoctorOption.PRIVATE_HOSPITAL -> PinoyGreen
                    DoctorOption.ALBULARYO -> PinoyAmber
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_option_${option.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(option.label, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            val extraHint = buildString {
                                append(option.healthHint)
                                if (extra.hasActiveIllness) append(" • $curePct% Cure")
                                if (actualCost < option.costPesos && discountTags.isNotEmpty()) {
                                    append(" • ${discountTags.joinToString("+")} Off")
                                }
                            }
                            Text(
                                text = extraHint,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = tint
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { onSelectOption(option) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(containerColor = tint),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (actualCost == 0L) "Libre" else formatPesos(actualCost),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArrestTrialDialog(
    arrest: PendingArrest,
    currentCash: Long,
    onPayBail: () -> Unit,
    onDefendPrivateLawyer: () -> Unit,
    onDefendPao: () -> Unit,
    onPleadGuilty: () -> Unit
) {
    val reducedYears = (arrest.sentenceYears / 2).coerceAtLeast(1)
    Dialog(
        onDismissRequest = { /* Mandatory court/bail decision */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, PinoyRed),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = PinoyRed.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "ARESTADO NG PULIS!",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = PinoyRed,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = arrest.crime.label,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = arrest.headline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Posibleng Sentensya: ${arrest.sentenceYears} taon sa kulungan",
                            style = MaterialTheme.typography.labelLarge,
                            color = PinoyRed
                        )
                        Text(
                            text = "Piyansa (Bail): ${formatPesos(arrest.bailPesos)} • Cash mo: ${formatPesos(currentCash)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onPayBail,
                    enabled = currentCash >= arrest.bailPesos,
                    colors = ButtonDefaults.buttonColors(containerColor = PinoyAmber),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("arrest_pay_bail_button")
                ) {
                    Text("Mag-Piyansa / Bail (${formatPesos(arrest.bailPesos)})")
                }

                Button(
                    onClick = onDefendPrivateLawyer,
                    enabled = currentCash >= 25_000L,
                    colors = ButtonDefaults.buttonColors(containerColor = FiestaRoyalBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("arrest_private_lawyer_button")
                ) {
                    Text("Private Lawyer (₱25,000 • 1/3 Quiz to Win!)")
                }

                Button(
                    onClick = onDefendPao,
                    colors = ButtonDefaults.buttonColors(containerColor = TropicalTeal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("arrest_pao_defense_button")
                ) {
                    Text("Ipagtanggol ang Sarili / PAO (Libre • 2/3 Quiz)")
                }

                OutlinedButton(
                    onClick = onPleadGuilty,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("arrest_plead_guilty_button")
                ) {
                    Text("Umamin / Plead Guilty ($reducedYears yrs kulong)", color = PinoyRed)
                }
            }
        }
    }
}

@Composable
fun QuizChallengeDialog(
    quiz: ActiveQuizChallenge,
    onSubmitResult: (Int) -> Unit,
    onCancel: () -> Unit
) {
    var questionIndex by remember(quiz) { mutableIntStateOf(0) }
    var selectedChoice by remember(quiz, questionIndex) { mutableStateOf<Int?>(null) }
    var correctCount by remember(quiz) { mutableIntStateOf(0) }

    val currentQuestion = quiz.questions.getOrNull(questionIndex) ?: return
    val isAnswered = selectedChoice != null
    val isLastQuestion = questionIndex == quiz.questions.lastIndex

    Dialog(
        onDismissRequest = { /* Keep exam focused unless user explicitly cancels before starting */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, FiestaRoyalBlue.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = FiestaRoyalBlue.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Quiz,
                                contentDescription = null,
                                tint = FiestaRoyalBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Tanong ${questionIndex + 1} / ${quiz.questions.size}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = FiestaRoyalBlue
                            )
                        }
                    }

                    Surface(
                        color = PinoyGreen.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Tama: $correctCount • Pass: ${quiz.passScore}/${quiz.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PinoyGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { (questionIndex + 1).toFloat() / quiz.questions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = FiestaRoyalBlue,
                    trackColor = FiestaRoyalBlue.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round
                )

                Text(
                    text = quiz.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (questionIndex == 0 && !isAnswered) {
                    Text(
                        text = quiz.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = currentQuestion.prompt,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                val letters = listOf("A", "B", "C", "D")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentQuestion.choices.forEachIndexed { idx, choiceText ->
                        val isSelected = selectedChoice == idx
                        val isCorrect = idx == currentQuestion.correctIndex

                        val borderColor = when {
                            !isAnswered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            isCorrect -> PinoyGreen
                            isSelected && !isCorrect -> PinoyRed
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }
                        val bgColor = when {
                            !isAnswered -> MaterialTheme.colorScheme.surface
                            isCorrect -> PinoyGreen.copy(alpha = 0.15f)
                            isSelected && !isCorrect -> PinoyRed.copy(alpha = 0.14f)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bgColor,
                            border = BorderStroke(if (isAnswered && (isCorrect || isSelected)) 2.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isAnswered) {
                                    selectedChoice = idx
                                    if (idx == currentQuestion.correctIndex) {
                                        correctCount += 1
                                        PinoyAudioManager.playPositive()
                                    } else {
                                        PinoyAudioManager.playNegative()
                                    }
                                }
                                .testTag("quiz_choice_$idx")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isAnswered && isCorrect -> PinoyGreen
                                                isAnswered && isSelected -> PinoyRed
                                                else -> FiestaRoyalBlue.copy(alpha = 0.14f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isAnswered && isCorrect) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Tama", tint = Color.White, modifier = Modifier.size(16.dp))
                                    } else if (isAnswered && isSelected) {
                                        Icon(Icons.Filled.Close, contentDescription = "Mali", tint = Color.White, modifier = Modifier.size(16.dp))
                                    } else {
                                        Text(
                                            text = letters.getOrElse(idx) { "${idx + 1}" },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = FiestaRoyalBlue
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = choiceText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (isAnswered) {
                    val gotItRight = selectedChoice == currentQuestion.correctIndex
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (gotItRight) PinoyGreen.copy(alpha = 0.13f) else PinoyRed.copy(alpha = 0.12f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (gotItRight) "Tama ang sagot mo!" else "Mali ang sagot!",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (gotItRight) PinoyGreen else PinoyRed
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = currentQuestion.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (questionIndex == 0 && !isAnswered) {
                        TextButton(onClick = onCancel) {
                            Text("Umatras")
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    Button(
                        onClick = {
                            if (isLastQuestion) {
                                onSubmitResult(correctCount)
                            } else {
                                questionIndex += 1
                            }
                        },
                        enabled = isAnswered,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("quiz_next_button")
                    ) {
                        Text(if (isLastQuestion) "Tingnan ang Resulta" else "Susunod →")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LifeSummaryBottomSheet(
    life: SavedLife,
    onOpenDoctor: () -> Unit,
    onDismiss: () -> Unit
) {
    val extra = life.extraState()
    val bills = life.monthlyBills()
    val payroll = life.mandatoryPayrollDeductions()
    val people = remember(life.id, life.journalEntries, life.partnerName, life.childrenCount, life.parentsAlive) {
        PinoyRelationshipEngine.resolveRelationships(life)
    }
    val livingPeople = people.filter { it.alive }
    val partner = livingPeople.firstOrNull { it.role.isRomanticActive() }
    val livingParents = livingPeople.count { it.role == RelationshipRole.MOTHER || it.role == RelationshipRole.FATHER }
    val barkadaCount = livingPeople.count { it.role == RelationshipRole.FRIEND || it.role == RelationshipRole.COWORKER }
    val netMonthly = life.netMonthlyCashflow()
    val projectedYear = life.projectedAnnualNetSavings()
    val netWorth = life.netWorthPesos()
    val colPct = (life.regionalColMultiplier() * 100).toInt()
    val efMonths = life.emergencyFundMonths()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Identity Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(JeepneyCrimson, ManilaSunGold))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = life.characterName.take(1).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Buod ng Buhay",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = life.characterName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${GenderOption.fromRaw(life.gender).label} • Edad ${life.age} (${extra.calendarYear}) • Gen ${extra.generation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${life.hometown} (COL $colPct%) • ${life.socioEconomicClass().label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = FiestaRoyalBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Status Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (extra.hasActiveIllness) {
                    AlertPill(
                        text = "SAKIT: ${extra.activeIllness.label} (Doktor →)",
                        bg = PinoyRed.copy(alpha = 0.16f),
                        fg = PinoyRed,
                        icon = Icons.Filled.LocalHospital,
                        onClick = {
                            onDismiss()
                            onOpenDoctor()
                        }
                    )
                } else {
                    AlertPill("Walang Sakit", PinoyGreen.copy(alpha = 0.14f), PinoyGreen)
                }
                if (ValidIdType.PHILHEALTH in extra.ownedIds) {
                    AlertPill("PhilHealth -40%", TropicalTeal.copy(alpha = 0.14f), TropicalTeal)
                }
                if (life.hasCompanyHmo()) {
                    AlertPill("Company HMO -35%", PinoyGreen.copy(alpha = 0.14f), PinoyGreen)
                }
                if (life.hasSeniorOsca()) {
                    AlertPill("OSCA Senior -20%", FiestaRoyalBlue.copy(alpha = 0.14f), FiestaRoyalBlue)
                }
                if (extra.hasDualCitizenship) {
                    AlertPill("Dual Citizen", PinoyPurple.copy(alpha = 0.14f), PinoyPurple)
                }
                if (life.workingAbroad) {
                    AlertPill("OFW (${extra.yearsAbroad} yrs)", FiestaRoyalBlue.copy(alpha = 0.14f), FiestaRoyalBlue)
                }
            }

            // 1. Vital Stats Card
            SummarySectionCard(title = "Kalagayan & Stats") {
                SummaryStatRow("Kalusugan (Health)", life.health.toInt())
                SummaryStatRow("Kasiyahan (Saya)", life.happiness.toInt())
                SummaryStatRow("Talino (Smarts)", life.smarts.toInt())
                SummaryStatRow("Porma (Looks)", life.looks.toInt())
                SummaryStatRow("Pamilya Ties", life.familyTies.toInt())
            }

            // 2. Exact Salary, Bills & +1 TAON Cashflow Math
            SummarySectionCard(title = "Sahod, Bayarin & +1 TAON Math") {
                SummaryKeyVal("Gross Buwanang Sahod", "${formatPesos(life.monthlySalaryPesos)}/mo", PinoyGreen)
                val sideIncome = (life.totalMonthlyIncome() - life.monthlySalaryPesos).coerceAtLeast(0L)
                if (sideIncome > 0L) {
                    SummaryKeyVal("Negosyo / Paupahan / Pension", "+${formatPesos(sideIncome)}/mo", TropicalTeal)
                }
                if (payroll.totalPesos > 0L) {
                    SummaryKeyVal("SSS + PhilHealth + Pag-IBIG + Tax", "-${formatPesos(payroll.totalPesos)}/mo", PinoyRed)
                }
                val livingCostsOnly = (bills.totalPesos - payroll.totalPesos).coerceAtLeast(0L)
                if (life.age >= 18L) {
                    SummaryKeyVal(
                        label = "Buwanang Bills, Pagkain & Essentials",
                        value = "-${formatPesos(livingCostsOnly)}/mo",
                        valueColor = JeepneyCrimson
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    SummaryKeyVal(
                        label = "Net Buwanang Ipon (Net/mo)",
                        value = "${formatPesos(netMonthly, showPlus = true)}/mo",
                        valueColor = if (netMonthly >= 0L) PinoyGreen else PinoyRed,
                        bold = true
                    )
                    SummaryKeyVal("× 12 Buwan", formatPesos(netMonthly * 12L, showPlus = true))
                    if (life.estimated13thMonthPay() > 0L) {
                        SummaryKeyVal(
                            label = "+ 13th Month (${formatPesos(life.estimated13thMonthPay())}) - Pasko (${formatPesos(life.estimatedHolidayGastos())})",
                            value = formatPesos(life.net13thMonthAfterHolidays(), showPlus = true),
                            valueColor = TropicalTeal
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    SummaryKeyVal(
                        label = "Projected Cash sa +1 TAON",
                        value = formatPesos(projectedYear, showPlus = true),
                        valueColor = if (projectedYear >= 0L) PinoyGreen else PinoyRed,
                        bold = true
                    )
                } else {
                    SummaryKeyVal("Annual Baon Ipon (+1 TAON)", formatPesos(projectedYear, showPlus = true), PinoyGreen, bold = true)
                }
            }

            // 3. Net Worth, Assets & Credit Card
            SummarySectionCard(title = "Ari-arian, Ipon & Credit Score") {
                SummaryKeyVal("Liquid Cash", formatPesos(life.cashPesos), PinoyGreen)
                if (extra.mp2BalancePesos > 0L) {
                    SummaryKeyVal("Pag-IBIG MP2 (6.5–7.5% tax-free)", formatPesos(extra.mp2BalancePesos), TropicalTeal)
                }
                if (extra.digitalBankPesos > 0L) {
                    SummaryKeyVal("High-Yield Digital Bank (4.5%)", formatPesos(extra.digitalBankPesos), FiestaRoyalBlue)
                }
                if (extra.properties.isNotEmpty()) {
                    SummaryKeyVal("Paupahan (${extra.properties.size} properties)", formatPesos(life.realEstatePortfolioValue()), FiestaRoyalBlue)
                }
                if (life.housing() == HousingTier.OWN_HOUSE) {
                    SummaryKeyVal("Sariling Bahay Equity", formatPesos(2_500_000L))
                }
                if (extra.vehicle.resaleValuePesos() > 0L) {
                    SummaryKeyVal("Sasakyan (${extra.vehicle.label})", formatPesos(extra.vehicle.resaleValuePesos()))
                }
                if (life.debt56Pesos > 0L) {
                    SummaryKeyVal("5-6 Utang (20%)", "-${formatPesos(life.debt56Pesos)}", PinoyRed)
                }
                if (extra.bankLoanPesos > 0L) {
                    SummaryKeyVal("SSS / Bank Salary Loan (10%)", "-${formatPesos(extra.bankLoanPesos)}", PinoyAmber)
                }
                if (life.unpaidBillsPesos > 0L) {
                    SummaryKeyVal("Unpaid Bills", "-${formatPesos(life.unpaidBillsPesos)}", PinoyRed)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                SummaryKeyVal("Total Net Worth", formatPesos(netWorth), PinoyGreen, bold = true)
                SummaryKeyVal("PH Credit Score", "${extra.creditScore} / 850 (${life.creditScoreLabel()})", FiestaRoyalBlue)
                SummaryKeyVal(
                    label = "Emergency Fund & CPI Inflation",
                    value = String.format(java.util.Locale.US, "%.1f mos • CPI %.1f%%", efMonths, extra.inflationPercent)
                )
            }

            // 4. Education, Career & Adulting IDs
            SummarySectionCard(title = "Edukasyon, Karera & Valid IDs") {
                SummaryKeyVal("Kasalukuyang Trabaho", "${life.careerTitle} (${life.careerYears} yrs)")
                SummaryKeyVal(
                    label = "Edukasyon",
                    value = buildString {
                        append(life.education().label)
                        if (life.degree != "NONE") append(" • ${life.degree}")
                    }
                )
                SummaryKeyVal(
                    label = "Lisensya & Sertipiko",
                    value = buildList {
                        if (life.prcLicensed) add("PRC Passer")
                        if (life.tesdaCertified) add("TESDA NC II")
                        if (extra.schoolClub != SchoolClubType.NONE) add(extra.schoolClub.label)
                    }.ifEmpty { listOf("Wala pa") }.joinToString(" • ")
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Philippine Valid IDs (${extra.ownedIds.size}/${ValidIdType.entries.size})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (extra.ownedIds.isEmpty()) "Wala pa" else extra.ownedIds.joinToString(" • ") { it.name.replace("_", " ") },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = FiestaRoyalBlue
                    )
                }
                if (extra.criminalRecordCount > 0 || extra.barangayBlotterCount > 0) {
                    SummaryKeyVal(
                        label = "Legal Record",
                        value = "Criminal: ${extra.criminalRecordCount} • Blotter: ${extra.barangayBlotterCount}",
                        valueColor = PinoyRed
                    )
                }
            }

            // 5. Family, Lifestyle & Trophies
            SummarySectionCard(title = "Pamilya, Lifestyle & Medalya") {
                SummaryKeyVal(
                    label = "Love Life",
                    value = partner?.let { "${it.role.label}: ${it.name} (${it.yearsTogether} yrs)" } ?: "Single"
                )
                SummaryKeyVal("Pamilya & Barkada", "$livingParents Magulang • ${life.childrenCount} Anak • $barkadaCount Barkada")
                SummaryKeyVal("Alagang Pet", extra.pet?.let { "${it.name} (${it.type.label}, ${it.age}y)" } ?: "Wala")
                SummaryKeyVal("Tirahan & Kuryente", "${life.housing().label} • ${life.electric().label}")
                SummaryKeyVal("Pagkain / Diet Plan", extra.diet.label)
                SummaryKeyVal("Biyahe & Vlogger", "${extra.travelsCount} trips • ${extra.vloggerFollowers} followers")
                SummaryKeyVal(
                    label = "Mga Medalyang Pinoy",
                    value = "${extra.milestones.size} / ${PinoyMilestone.entries.size} Unlocked",
                    valueColor = PinoyAmber,
                    bold = true
                )
            }

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("close_life_summary_button")
            ) {
                Text("Isara ang Buod")
            }
        }
    }
}

@Composable
private fun SummarySectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SummaryStatRow(label: String, value: Int) {
    val barColor = when {
        value >= 65 -> PinoyGreen
        value >= 35 -> PinoyAmber
        else -> PinoyRed
    }
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = "$value / 100",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }
        LinearProgressIndicator(
            progress = { value.coerceIn(0, 100) / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = barColor,
            trackColor = barColor.copy(alpha = 0.16f),
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun SummaryKeyVal(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f).padding(end = 10.dp)
        )
        Text(
            text = value,
            style = if (bold) PesoMonoStyle.copy(fontSize = 13.sp) else MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

fun categoryColor(category: EventCategory): Color = when (category) {
    EventCategory.LIFE -> FiestaRoyalBlue
    EventCategory.BILLS -> PinoyRed
    EventCategory.WORK -> TropicalTeal
    EventCategory.SCHOOL -> Color(0xFF2563EB)
    EventCategory.FAMILY -> JeepneyCrimson
    EventCategory.HUSTLE -> PinoyAmber
    EventCategory.CULTURE -> Color(0xFFEA580C)
    EventCategory.AI_TWIST -> PinoyPurple
}
