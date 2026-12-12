package com.example.ui.tabs

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.engine.PinoyRelationshipEngine
import com.example.model.CrimeOption
import com.example.model.DatingCandidate
import com.example.model.ExtraNegosyoType
import com.example.model.PersonRelationship
import com.example.model.PetType
import com.example.model.RelationshipAction
import com.example.model.RelationshipRole
import com.example.model.RelationshipSection
import com.example.model.SavedLife
import com.example.model.TravelDestination
import com.example.model.ValidIdType
import com.example.model.formatPesos
import com.example.ui.theme.FiestaRoyalBlue
import com.example.ui.theme.JeepneyCrimson
import com.example.ui.theme.ManilaSunGold
import com.example.ui.theme.ManilaSunGoldDark
import com.example.ui.theme.PinoyAmber
import com.example.ui.theme.PinoyGreen
import com.example.ui.theme.PinoyPurple
import com.example.ui.theme.PinoyRed
import com.example.ui.theme.TropicalTeal

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FamilyTab(
    life: SavedLife,
    onInteractWithPerson: (String, RelationshipAction) -> Unit,
    onOpenDatingFinder: () -> Unit,
    onMakeNewFriend: () -> Unit,
    onSpendTimeWithFamily: () -> Unit,
    onSendExtraPadala: () -> Unit,
    onHostFiesta: () -> Unit,
    onAdoptPet: (PetType) -> Unit,
    onCareForPet: (Boolean) -> Unit
) {
    val extra = life.extraState()
    val people = remember(life.id, life.journalEntries, life.partnerName, life.childrenCount, life.parentsAlive) {
        PinoyRelationshipEngine.resolveRelationships(life)
    }
    var selectedPersonId by remember(life.id) { mutableStateOf<String?>(null) }
    val selectedPerson = people.firstOrNull { it.id == selectedPersonId }

    val livingPeople = people.filter { it.alive }
    val deceasedPeople = people.filter { !it.alive }
    val hasActivePartner = livingPeople.any { it.role.isRomanticActive() }

    val groupedLiving = RelationshipSection.entries.mapNotNull { section ->
        val list = livingPeople.filter { it.role.section == section }
        if (list.isEmpty()) null else section to list
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // BitLife-style Quick Actions Header (Find Love, Make Friend, Spend Time With All, Fiesta)
        item(key = "rel_actions_header") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, JeepneyCrimson.copy(alpha = 0.28f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mga Relasyon", style = MaterialTheme.typography.titleLarge)
                            val partnerObj = livingPeople.firstOrNull { it.role.isRomanticActive() }
                            val romanticStatus = partnerObj?.let { "${it.role.label}: ${it.name}" } ?: "Single"
                            val barkadaCount = livingPeople.count { it.role == RelationshipRole.FRIEND || it.role == RelationshipRole.COWORKER }
                            val avgBond = if (livingPeople.isNotEmpty()) livingPeople.map { it.relationship }.average().toInt() else 0
                            Text(
                                text = "$romanticStatus • ${life.childrenCount} Anak • $barkadaCount Barkada • Avg Bond $avgBond%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${livingPeople.size} mahal sa buhay • Family Ties ${life.familyTies}/100",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = JeepneyCrimson.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (hasActivePartner) "Taken" else "Single",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = JeepneyCrimson,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenDatingFinder,
                            enabled = !hasActivePartner,
                            colors = ButtonDefaults.buttonColors(containerColor = JeepneyCrimson),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("find_date_button")
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (hasActivePartner) "May Partner" else "Hanap Jowa",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }

                        FilledTonalButton(
                            onClick = onMakeNewFriend,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("make_friend_button")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Bagong Tropa",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSpendTimeWithFamily,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("family_bonding_button")
                        ) {
                            Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(15.dp), tint = TropicalTeal)
                            Spacer(Modifier.width(5.dp))
                            Text("Bonding Lahat", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = onSendExtraPadala,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("send_extra_padala_button")
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(15.dp), tint = JeepneyCrimson)
                            Spacer(Modifier.width(5.dp))
                            Text("Padala ₱5k", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = onHostFiesta,
                            enabled = !extra.isInJail && extra.remainingUses("fiesta", 1) > 0,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("host_fiesta_button")
                        ) {
                            Icon(Icons.Filled.Celebration, contentDescription = null, modifier = Modifier.size(15.dp), tint = ManilaSunGoldDark)
                            Spacer(Modifier.width(5.dp))
                            Text(
                                if (extra.remainingUses("fiesta", 1) > 0) "Fiesta ₱25k" else "Fiesta Done",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        // Pinoy Pet Companion Card (Aspin / Puspin / Shih Tzu / Corgi)
        item(key = "pinoy_pet_card") {
            val pet = extra.pet
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, PinoyAmber.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Pets, contentDescription = "Pinoy Pet", tint = PinoyAmber)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (pet != null) "Alagang Pet: ${pet.name}" else "Mag-Ampon ng Pet (Aspin / Puspin)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (pet != null) {
                                    "${pet.type.label} • Edad ${pet.age}" + if (pet.type.guardsHouse) " • Bantay-Bahay" else ""
                                } else {
                                    "Loyal na kasama sa bahay! Dagdag Saya taon-taon at bantay laban sa akyat-bahay!"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (pet != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Saya: ${pet.happiness}%", style = MaterialTheme.typography.labelSmall, color = PinoyGreen)
                                LinearProgressIndicator(
                                    progress = { pet.happiness / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                    color = PinoyGreen,
                                    trackColor = PinoyGreen.copy(alpha = 0.16f),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Health: ${pet.health}%", style = MaterialTheme.typography.labelSmall, color = FiestaRoyalBlue)
                                LinearProgressIndicator(
                                    progress = { pet.health / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                    color = FiestaRoyalBlue,
                                    trackColor = FiestaRoyalBlue.copy(alpha = 0.16f),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val careLeft = extra.remainingUses("pet_care", 2)
                            val vetLeft = extra.remainingUses("pet_vet", 1)
                            Button(
                                onClick = { onCareForPet(false) },
                                enabled = !extra.isInJail && careLeft > 0 && life.cashPesos >= 450L,
                                colors = ButtonDefaults.buttonColors(containerColor = PinoyAmber),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    if (careLeft > 0) "Pakain ₱450 ($careLeft/2)" else "Busog na",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            OutlinedButton(
                                onClick = { onCareForPet(true) },
                                enabled = !extra.isInJail && vetLeft > 0 && life.cashPesos >= 1_800L,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    if (vetLeft > 0) "Vet ₱1.8k" else "Vet Done",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    } else {
                        PetType.entries.forEach { petType ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(petType.label, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = petType.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { onAdoptPet(petType) },
                                        enabled = !extra.isInJail && life.cashPesos >= petType.adoptionCostPesos,
                                        colors = ButtonDefaults.buttonColors(containerColor = PinoyAmber),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("adopt_pet_${petType.name.lowercase()}")
                                    ) {
                                        Text(formatPesos(petType.adoptionCostPesos), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Grouped BitLife-style Person Cards
        groupedLiving.forEach { (section, sectionPeople) ->
            item(key = "header_${section.name}") {
                Text(
                    text = section.title.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                )
            }
            items(sectionPeople, key = { it.id }) { person ->
                PersonRelationshipRow(
                    person = person,
                    onClick = { selectedPersonId = person.id }
                )
            }
        }

        if (deceasedPeople.isNotEmpty()) {
            item(key = "header_deceased") {
                Text(
                    text = "SA ALAALA (PASSED AWAY)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp, top = 6.dp)
                )
            }
            items(deceasedPeople, key = { it.id }) { person ->
                PersonRelationshipRow(
                    person = person,
                    onClick = { selectedPersonId = person.id }
                )
            }
        }
    }

    if (selectedPerson != null) {
        PersonActionBottomSheet(
            life = life,
            person = selectedPerson,
            onAction = { action ->
                onInteractWithPerson(selectedPerson.id, action)
                if (action == RelationshipAction.BREAK_UP) {
                    selectedPersonId = null
                }
            },
            onDismiss = { selectedPersonId = null }
        )
    }
}

@Composable
private fun PersonRelationshipRow(
    person: PersonRelationship,
    onClick: () -> Unit
) {
    val barColor = when {
        !person.alive -> Color.Gray
        person.relationship >= 65 -> PinoyGreen
        person.relationship >= 35 -> PinoyAmber
        else -> PinoyRed
    }
    val avatarColor = when {
        !person.alive -> Color.Gray
        person.role.isRomanticActive() -> JeepneyCrimson
        person.role == RelationshipRole.CHILD -> FiestaRoyalBlue
        person.role.isImmediateFamily() -> TropicalTeal
        person.role == RelationshipRole.EX -> Color(0xFF7C6F64)
        else -> PinoyPurple
    }
    val animatedProgress by animateFloatAsState(
        targetValue = (person.relationship.coerceIn(0, 100) / 100f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "rel_${person.id}"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("person_row_${person.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, avatarColor.copy(alpha = 0.24f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(avatarColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = person.name.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = avatarColor
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = person.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = avatarColor.copy(alpha = 0.13f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = person.role.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = avatarColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                val subtitle = if (!person.alive) {
                    "Pumanaw sa edad ${person.age} • Tap para bisitahin"
                } else {
                    val yrs = if (person.yearsTogether > 0 && (person.role.isRomanticActive() || person.role == RelationshipRole.FRIEND)) {
                        " • ${person.yearsTogether} yr${if (person.yearsTogether > 1) "s" else ""}"
                    } else ""
                    "Edad ${person.age}$yrs • Relasyon ${person.relationship}%"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (person.alive) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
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
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Interact",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonActionBottomSheet(
    life: SavedLife,
    person: PersonRelationship,
    onAction: (RelationshipAction) -> Unit,
    onDismiss: () -> Unit
) {
    val barColor = when {
        !person.alive -> Color.Gray
        person.relationship >= 65 -> PinoyGreen
        person.relationship >= 35 -> PinoyAmber
        else -> PinoyRed
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(barColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = person.name.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = barColor
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(person.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (person.alive) "${person.role.label} • Edad ${person.age}" else "${person.role.label} • Sa Alaala (Edad ${person.age})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (person.alive) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Relasyon", style = MaterialTheme.typography.labelMedium)
                            Text("${person.relationship}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = barColor)
                        }
                        LinearProgressIndicator(
                            progress = { person.relationship / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = barColor,
                            trackColor = barColor.copy(alpha = 0.18f),
                            strokeCap = StrokeCap.Round
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pagkamapagbigay: ${person.generosity}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Kalog / Drama: ${person.craziness}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Romantic milestones first for Partner / Fiancé / Spouse
                if (person.role.isRomanticActive()) {
                    PersonActionRow(
                        icon = Icons.Filled.Favorite,
                        tint = JeepneyCrimson,
                        title = RelationshipAction.DATE.label,
                        subtitle = "Samgyupsal, coffee, o sine date (${formatPesos(RelationshipAction.DATE.costPesos)})",
                        onClick = { onAction(RelationshipAction.DATE) }
                    )
                    if (person.role == RelationshipRole.PARTNER && life.age >= 18L) {
                        PersonActionRow(
                            icon = Icons.Filled.AutoAwesome,
                            tint = ManilaSunGoldDark,
                            title = RelationshipAction.PROPOSE.label,
                            subtitle = "Bumili ng singsing (${formatPesos(RelationshipAction.PROPOSE.costPesos)}) • Mas mataas ang chance pag 60%+ Relasyon",
                            onClick = { onAction(RelationshipAction.PROPOSE) }
                        )
                    }
                    if (person.role == RelationshipRole.FIANCE) {
                        PersonActionRow(
                            icon = Icons.Filled.Celebration,
                            tint = TropicalTeal,
                            title = RelationshipAction.MARRY_CIVIL.label,
                            subtitle = "Simple at sulit na kasal (${formatPesos(RelationshipAction.MARRY_CIVIL.costPesos)})",
                            onClick = { onAction(RelationshipAction.MARRY_CIVIL) }
                        )
                        PersonActionRow(
                            icon = Icons.Filled.Celebration,
                            tint = ManilaSunGoldDark,
                            title = RelationshipAction.MARRY_CHURCH.label,
                            subtitle = "Grand church wedding + lechon reception (${formatPesos(RelationshipAction.MARRY_CHURCH.costPesos)})",
                            onClick = { onAction(RelationshipAction.MARRY_CHURCH) }
                        )
                    }
                    PersonActionRow(
                        icon = Icons.Filled.ChildFriendly,
                        tint = FiestaRoyalBlue,
                        title = RelationshipAction.HAVE_BABY.label,
                        subtitle = "Palakihin ang pamilya (${formatPesos(RelationshipAction.HAVE_BABY.costPesos)} hospital fund)",
                        onClick = { onAction(RelationshipAction.HAVE_BABY) }
                    )
                }

                // Core BitLife interactions
                PersonActionRow(
                    icon = Icons.Filled.ChatBubbleOutline,
                    tint = FiestaRoyalBlue,
                    title = RelationshipAction.CONVERSATION.label,
                    subtitle = "Libre • Kwentuhan tungkol sa buhay at chismis",
                    onClick = { onAction(RelationshipAction.CONVERSATION) }
                )
                PersonActionRow(
                    icon = Icons.Filled.Diversity3,
                    tint = TropicalTeal,
                    title = RelationshipAction.SPEND_TIME.label,
                    subtitle = "Libre • Milk tea, videoke, o street food bonding",
                    onClick = { onAction(RelationshipAction.SPEND_TIME) }
                )
                PersonActionRow(
                    icon = Icons.Filled.ThumbUp,
                    tint = PinoyGreen,
                    title = RelationshipAction.COMPLIMENT.label,
                    subtitle = "Libre • Lambingin at puriin",
                    onClick = { onAction(RelationshipAction.COMPLIMENT) }
                )
                PersonActionRow(
                    icon = Icons.Filled.CardGiftcard,
                    tint = PinoyPurple,
                    title = RelationshipAction.GIVE_GIFT.label,
                    subtitle = "Bigyan ng regalo (${formatPesos(RelationshipAction.GIVE_GIFT.costPesos)}) — malaking boost!",
                    onClick = { onAction(RelationshipAction.GIVE_GIFT) }
                )
                if (!(person.role == RelationshipRole.CHILD && person.age < 18)) {
                    PersonActionRow(
                        icon = Icons.Filled.AttachMoney,
                        tint = ManilaSunGoldDark,
                        title = RelationshipAction.ASK_MONEY.label,
                        subtitle = "Subukan manghingi o umutang (depende sa closeness)",
                        onClick = { onAction(RelationshipAction.ASK_MONEY) }
                    )
                }
                PersonActionRow(
                    icon = Icons.Filled.Warning,
                    tint = PinoyRed,
                    title = RelationshipAction.ARGUE.label,
                    subtitle = "Drama mode! Bababa ang relasyon at baka mag-away kayo",
                    onClick = { onAction(RelationshipAction.ARGUE) }
                )
                if (person.role.isRomanticActive()) {
                    PersonActionRow(
                        icon = Icons.Filled.HeartBroken,
                        tint = PinoyRed,
                        title = RelationshipAction.BREAK_UP.label,
                        subtitle = "Tapusin ang relasyon niyo ni ${person.name}",
                        onClick = { onAction(RelationshipAction.BREAK_UP) }
                    )
                }
            } else {
                PersonActionRow(
                    icon = Icons.Filled.LocalFlorist,
                    tint = TropicalTeal,
                    title = RelationshipAction.VISIT_GRAVE.label,
                    subtitle = "Libre • Magdasal at mag-alay ng bulaklak (+Saya, +Pamilya)",
                    onClick = { onAction(RelationshipAction.VISIT_GRAVE) }
                )
            }
        }
    }
}

@Composable
private fun PersonActionRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DatingFinderDialog(
    candidates: List<DatingCandidate>,
    onAskOut: (DatingCandidate) -> Unit,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pinoy Dating Finder",
                            style = MaterialTheme.typography.titleLarge,
                            color = JeepneyCrimson
                        )
                        Text(
                            text = "Pumili ng ka-match at i-date!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onRefresh,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh matches", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Iba Pa", style = MaterialTheme.typography.labelSmall)
                    }
                }

                candidates.forEach { candidate ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, JeepneyCrimson.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${candidate.name} (${candidate.age})",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = candidate.job,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onAskOut(candidate) },
                                    colors = ButtonDefaults.buttonColors(containerColor = JeepneyCrimson),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text("I-Date!", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Porma: ${candidate.looks}%", style = MaterialTheme.typography.labelSmall, color = FiestaRoyalBlue)
                                Text("Mabait: ${candidate.generosity}%", style = MaterialTheme.typography.labelSmall, color = PinoyGreen)
                                Text("Kalog: ${candidate.craziness}%", style = MaterialTheme.typography.labelSmall, color = PinoyAmber)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Isara") }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HustleTab(
    life: SavedLife,
    onOpenDoctorClinic: () -> Unit,
    onLiveOnlineSelling: () -> Unit,
    onPostVlog: () -> Unit,
    onJoinPaluwagan: () -> Unit,
    onOpenExtraNegosyo: (ExtraNegosyoType) -> Unit,
    onPlayPeryaColorGame: (String) -> Unit,
    onBuyLotto: () -> Unit,
    onGymCheckup: () -> Unit,
    onUkayGlowUp: () -> Unit,
    onGoOnTravel: (TravelDestination) -> Unit,
    onApplyDualCitizenship: () -> Unit,
    onCommitCrime: (CrimeOption) -> Unit,
    onJailWorkout: () -> Unit,
    onJailStudy: () -> Unit,
    onApplyParole: () -> Unit,
    onAttemptJailEscape: () -> Unit,
    onTriggerAiTwist: () -> Unit,
    onFreelanceRaket: () -> Unit = {},
    onBayanihanOrSimba: () -> Unit = {}
) {
    val extra = life.extraState()
    val hasPhilHealth = ValidIdType.PHILHEALTH in extra.ownedIds
    val peryaColors = listOf(
        "Pula" to JeepneyCrimson,
        "Asul" to FiestaRoyalBlue,
        "Dilaw" to ManilaSunGold,
        "Berde" to PinoyGreen,
        "Puti" to Color(0xFF6B7280),
        "Pink" to Color(0xFFDB2777)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Jail Mode Control Panel (when currently incarcerated!)
        if (extra.isInJail) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PinoyRed.copy(alpha = 0.11f)),
                    border = BorderStroke(1.5.dp, PinoyRed)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Warning, contentDescription = "In Jail", tint = PinoyRed)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "NAKAKULONG (${extra.jailYearsLeft} taon pa)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PinoyRed
                                )
                                Text(
                                    text = "Mag-ehersisyo, magbasa, mag-apply ng parole, o sumubok tumakas!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onJailWorkout,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Workout", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(
                                onClick = onJailStudy,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Library", style = MaterialTheme.typography.labelSmall) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onApplyParole,
                                colors = ButtonDefaults.buttonColors(containerColor = TropicalTeal),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Apply Parole", style = MaterialTheme.typography.labelSmall) }
                            Button(
                                onClick = onAttemptJailEscape,
                                colors = ButtonDefaults.buttonColors(containerColor = PinoyRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Tumakas (28%)", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }

        item {
            val medicalSub = buildString {
                if (extra.hasActiveIllness) {
                    append("SAKIT ALERT: ${extra.activeIllness.label}! ")
                } else {
                    append("Health: ${life.health}/100")
                }
                val discounts = buildList {
                    if (hasPhilHealth) add("PhilHealth")
                    if (life.hasCompanyHmo()) add("HMO")
                    if (life.hasSeniorOsca()) add("Senior -20%")
                }
                if (discounts.isNotEmpty()) {
                    append(" • ${discounts.joinToString("+")} Active!")
                } else {
                    append(" • Health Center, Clinic, Hospital & Albularyo")
                }
            }
            PinoyActionCard(
                icon = Icons.Filled.LocalHospital,
                tint = if (extra.hasActiveIllness || life.health <= 50L) PinoyRed else TropicalTeal,
                title = if (extra.hasActiveIllness) "Magpagamot: ${extra.activeIllness.label}" else "Pumunta sa Doktor / Ospital",
                subtitle = medicalSub,
                buttonLabel = if (extra.hasActiveIllness) "Gamutin" else "Doktor",
                testTag = "open_doctor_clinic_button",
                onClick = onOpenDoctorClinic
            )
        }

        if (!extra.isInJail) {
            item {
                val simbaLeft = extra.remainingUses("simba", 2)
                PinoyActionCard(
                    icon = Icons.Filled.VolunteerActivism,
                    tint = PinoyGreen,
                    title = "Mag-Simba / Barangay Bayanihan (Libre)",
                    subtitle = "Max 2x/yr • Pampagaan ng loob (+9 Saya, +5 Pamilya, +3 Health) at nakakabawas ng burnout!",
                    buttonLabel = if (simbaLeft > 0) "Go ($simbaLeft/2)" else "Done",
                    testTag = "bayanihan_simba_button",
                    onClick = onBayanihanOrSimba
                )
            }

            item {
                val raketLeft = extra.remainingUses("raket", 2)
                PinoyActionCard(
                    icon = Icons.Filled.WorkOutline,
                    tint = TropicalTeal,
                    title = "Freelance Raket / Sideline (Base sa Talino)",
                    subtitle = "Max 2x/yr • Tutoring, video edit, encoding — mas mataas bayad kung mataas Talino at naka-Fiber Wi-Fi!",
                    buttonLabel = if (raketLeft > 0) "Raket ($raketLeft/2)" else "Done",
                    testTag = "freelance_raket_button",
                    onClick = onFreelanceRaket
                )
            }

            item {
                val vlogLeft = extra.remainingUses("vlog", 2)
                PinoyActionCard(
                    icon = Icons.Filled.Videocam,
                    tint = JeepneyCrimson,
                    title = "Pinoy Vlogger Studio (${extra.vloggerFollowers} followers)",
                    subtitle = "Max 2x/yr • Lumalaki ang kita sa ads at brand deals habang dumadami followers!",
                    buttonLabel = if (vlogLeft > 0) "Upload ($vlogLeft/2)" else "Done",
                    testTag = "post_vlog_button",
                    onClick = onPostVlog
                )
            }

            item {
                val liveLeft = extra.remainingUses("live", 2)
                PinoyActionCard(
                    icon = Icons.Filled.Videocam,
                    tint = FiestaRoyalBlue,
                    title = "Online Live Selling ('Mine! Mine!')",
                    subtitle = "Max 2x/yr • Mag-live ng pre-loved clothes at snacks! Mas malaki kita sa Fiber Wi-Fi.",
                    buttonLabel = if (liveLeft > 0) "Live ($liveLeft/2)" else "Done",
                    testTag = "live_selling_button",
                    onClick = onLiveOnlineSelling
                )
            }

            item {
                val palLeft = extra.remainingUses("paluwagan", 1)
                PinoyActionCard(
                    icon = Icons.Filled.Groups,
                    tint = ManilaSunGoldDark,
                    title = "Paluwagan sa Opisina / Kanto (₱5,000)",
                    subtitle = "1x/yr cycle • 78% chance manalo ng ₱8.5k–₱12.5k payout — pero 22% chance takbuhin ni Marites!",
                    buttonLabel = if (palLeft > 0) "Sali ₱5k" else "Done",
                    testTag = "join_paluwagan_button",
                    onClick = onJoinPaluwagan
                )
            }

            // Dagdag Pinoy Negosyo Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, TropicalTeal.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Dagdag Pinoy Negosyo (Active: ${extra.extraNegosyo.label})",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Buksan bukod sa Sari-Sari Store para sa malaking buwanang passive income!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ExtraNegosyoType.entries.filter { it != ExtraNegosyoType.NONE }.forEach { neg ->
                            val owned = extra.extraNegosyo == neg
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (owned) PinoyGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(neg.label, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${neg.description} (+${formatPesos(neg.monthlyIncomePesos)}/mo)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { onOpenExtraNegosyo(neg) },
                                        enabled = !owned && life.age >= 18L && life.cashPesos >= neg.setupCostPesos,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (owned) PinoyGreen else TropicalTeal
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            if (owned) "Bukas" else formatPesos(neg.setupCostPesos),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Barangay Perya Color Game Mini-Game
            item {
                val peryaLeft = extra.remainingUses("perya", 5)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ManilaSunGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Casino, contentDescription = "Perya Color Game", tint = ManilaSunGoldDark)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Barangay Perya: Color Game (₱100 • $peryaLeft/5)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Pumili ng kulay — 1 match +₱100, Double +₱200, Triple +₱300!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            peryaColors.forEach { (label, color) ->
                                Button(
                                    onClick = { onPlayPeryaColorGame(label) },
                                    enabled = peryaLeft > 0,
                                    colors = ButtonDefaults.buttonColors(containerColor = color),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("perya_color_${label.lowercase()}")
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                val lottoLeft = extra.remainingUses("lotto", 5)
                PinoyActionCard(
                    icon = Icons.Filled.ConfirmationNumber,
                    tint = PinoyAmber,
                    title = "PCSO Ultra Lotto 6/58 (₱20 • $lottoLeft/5)",
                    subtitle = "Tunay na presyo ng PCSO ticket! Baka ikaw na ang ₱50,000,000 jackpot winner!",
                    buttonLabel = if (lottoLeft > 0) "Taya ₱20" else "Done",
                    testTag = "buy_lotto_button",
                    onClick = onBuyLotto
                )
            }

            item {
                val gymLeft = extra.remainingUses("gym", 2)
                PinoyActionCard(
                    icon = Icons.Filled.FitnessCenter,
                    tint = PinoyGreen,
                    title = "Gym & Healthy Meal Prep (₱2,500 • $gymLeft/2)",
                    subtitle = "Alagaan ang katawan laban sa aging & stress (+12 Health, +5 Porma).",
                    buttonLabel = if (gymLeft > 0) "Workout" else "Done",
                    testTag = "gym_checkup_button",
                    onClick = onGymCheckup
                )
            }

            item {
                val ukayLeft = extra.remainingUses("ukay", 2)
                PinoyActionCard(
                    icon = Icons.Filled.Checkroom,
                    tint = FiestaRoyalBlue,
                    title = "Ukay-Ukay & Barbero Glow Up (₱900 • $ukayLeft/2)",
                    subtitle = "₱250 barbero + ₱650 ukay OOTD makeover (+11 Porma, +6 Saya).",
                    buttonLabel = if (ukayLeft > 0) "Glow Up" else "Done",
                    testTag = "ukay_glowup_button",
                    onClick = onUkayGlowUp
                )
            }

            // Pinoy Travel, Staycations & OFW Dual Citizenship
            item {
                val hasPassport = ValidIdType.PASSPORT in extra.ownedIds
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, FiestaRoyalBlue.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Flight, contentDescription = "Travel & Staycation", tint = FiestaRoyalBlue)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Travel & Bakasyon (${extra.travelsCount} trips)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Tanggal stress at boost ng Saya, Health, Porma, at Pamilya!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        TravelDestination.entries.forEach { dest ->
                            val lockedByPassport = dest.requiresPassport && !hasPassport
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dest.label, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = if (lockedByPassport) {
                                                "Kailangan ng DFA Passport (sa Bayarin tab)!"
                                            } else {
                                                dest.description
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (lockedByPassport) PinoyRed else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { onGoOnTravel(dest) },
                                        enabled = !lockedByPassport && life.cashPesos >= dest.costPesos,
                                        colors = ButtonDefaults.buttonColors(containerColor = FiestaRoyalBlue),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("travel_${dest.name.lowercase()}")
                                    ) {
                                        Text(formatPesos(dest.costPesos), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        // OFW PR / Dual Citizenship Migration Path
                        if (life.workingAbroad || extra.yearsAbroad > 0 || extra.hasDualCitizenship) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = TropicalTeal.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, TropicalTeal.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Public, contentDescription = "Dual Citizenship", tint = TropicalTeal)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (extra.hasDualCitizenship) {
                                                "Dual Citizen / PR Approved!"
                                            } else {
                                                "OFW Migration → PR / Dual Citizenship"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TropicalTeal
                                        )
                                        Text(
                                            text = if (extra.hasDualCitizenship) {
                                                "Global Pinoy status unlocked (+25% OFW salary & petition perk)!"
                                            } else {
                                                "OFW Tenure: ${extra.yearsAbroad}/5 yrs • Kailangan 5+ yrs abroad, Passport, malinis na NBI & ₱120k."
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!extra.hasDualCitizenship) {
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = onApplyDualCitizenship,
                                            enabled = extra.yearsAbroad >= 5 && hasPassport && !extra.hasCriminalRecord && life.cashPesos >= 120_000L,
                                            colors = ButtonDefaults.buttonColors(containerColor = TropicalTeal),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("Apply", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Madilim na Landas (Crime & Vice — 50% Arrest, Bail or Court Defense!)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PinoyRed.copy(alpha = 0.07f)),
                    border = BorderStroke(1.2.dp, PinoyRed.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Warning, contentDescription = "Crime", tint = PinoyRed)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Madilim na Landas (Crime & Vice)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PinoyRed
                                )
                                Text(
                                    text = "50% chance mahuli ng pulis! Pwede mag-piyansa (bail) o ipagtanggol ang sarili sa korte!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        CrimeOption.entries.forEach { crime ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, PinoyRed.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(crime.label, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = crime.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { onCommitCrime(crime) },
                                        enabled = life.age >= 15L,
                                        colors = ButtonDefaults.buttonColors(containerColor = PinoyRed),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("crime_${crime.name.lowercase()}")
                                    ) {
                                        Text("Gawin", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            PinoyActionCard(
                icon = Icons.Filled.AutoAwesome,
                tint = PinoyPurple,
                title = "Random AI Plot Twist",
                subtitle = "Humingi ng fresh Taglish life dilemma mula sa AI Story Director ngayon!",
                buttonLabel = "Plot Twist",
                testTag = "hustle_ai_twist_button",
                onClick = onTriggerAiTwist
            )
        }
    }
}

@Composable
private fun PinoyActionCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    buttonLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = tint)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = tint),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(buttonLabel, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
