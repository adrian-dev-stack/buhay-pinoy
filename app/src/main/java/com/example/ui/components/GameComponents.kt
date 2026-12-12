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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Psychology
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.R
import com.example.engine.PinoyCatalog
import com.example.model.EventCategory
import com.example.model.EventChoice
import com.example.model.FamilyTier
import com.example.model.GenderOption
import com.example.model.LifeEvent
import com.example.model.LifeLegacy
import com.example.model.SavedLife
import com.example.model.StartingAgeStage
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

@Composable
fun CharacterHeaderCard(
    life: SavedLife,
    modifier: Modifier = Modifier
) {
    val netMonthly = life.netMonthlyCashflow()
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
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
                                text = "Edad ${life.age}",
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
                            text = if (life.workingAbroad) "${life.hometown} • OFW Abroad" else life.hometown,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Cash Column
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatPesos(life.cashPesos),
                        style = PesoMonoStyle.copy(fontSize = 16.sp),
                        color = if (life.cashPesos >= 0L) PinoyGreen else PinoyRed
                    )
                    if (life.age >= 18L) {
                        Text(
                            text = "${formatPesos(netMonthly, showPlus = true)}/mo",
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
                }
            }

            if (life.powerCutActive || life.debt56Pesos > 0L || life.unpaidBillsPesos > 0L) {
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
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
    icon: ImageVector? = null
) {
    Surface(color = bg, shape = RoundedCornerShape(50)) {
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
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatMeter("Health", life.health.toInt(), Icons.Filled.Favorite, Modifier.weight(1f))
            StatMeter("Saya", life.happiness.toInt(), Icons.Filled.SentimentVerySatisfied, Modifier.weight(1f))
            StatMeter("Talino", life.smarts.toInt(), Icons.Filled.Psychology, Modifier.weight(1f))
            StatMeter("Porma", life.looks.toInt(), Icons.Filled.Face, Modifier.weight(1f))
            StatMeter("Pamilya", life.familyTies.toInt(), Icons.Filled.Groups, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatMeter(
    label: String,
    value: Int,
    icon: ImageVector,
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
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, tint = barColor, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(3.dp))
            Text(
                text = "$value",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    text = "Cloud Saves & Legacy Hall",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                )
            }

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

            Spacer(Modifier.height(4.dp))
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
            Spacer(Modifier.height(24.dp))
        }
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
