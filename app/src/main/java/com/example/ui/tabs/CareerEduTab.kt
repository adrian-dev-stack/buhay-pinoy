package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CareerOption
import com.example.engine.DegreeOption
import com.example.engine.PinoyCatalog
import com.example.model.EducationLevel
import com.example.model.SavedLife
import com.example.model.SchoolClubType
import com.example.model.formatPesos
import com.example.ui.theme.FiestaRoyalBlue
import com.example.ui.theme.ManilaSunGold
import com.example.ui.theme.PesoMonoStyle
import com.example.ui.theme.PinoyAmber
import com.example.ui.theme.PinoyGreen
import com.example.ui.theme.PinoyPurple
import com.example.ui.theme.TropicalTeal

@Composable
fun CareerEduTab(
    life: SavedLife,
    onStudyHard: () -> Unit,
    onEnrollCollege: (DegreeOption, Boolean) -> Unit,
    onEnrollTesda: () -> Unit,
    onTakePrcBoardExam: () -> Unit,
    onJoinSchoolClub: (SchoolClubType) -> Unit,
    onApplyCareer: (CareerOption) -> Unit,
    onWorkHarder: () -> Unit,
    onUpgradeSariSari: () -> Unit,
    onResignJob: () -> Unit = {}
) {
    val extra = life.extraState()
    var selectedDegree by remember { mutableStateOf(PinoyCatalog.degrees.first()) }
    var showCollegePicker by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Lahat") }
    var eligibleOnly by remember { mutableStateOf(false) }
    var showResignDialog by remember { mutableStateOf(false) }

    val jobCategories = remember {
        listOf("Lahat") + PinoyCatalog.careers.map { it.category }.distinct()
    }
    val filteredCareers = remember(life, selectedCategory, eligibleOnly) {
        PinoyCatalog.careers.filter { c ->
            val catOk = selectedCategory == "Lahat" || c.category == selectedCategory
            val eligOk = !eligibleOnly || PinoyCatalog.eligibilityMessage(life, c) == null
            catOk && eligOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Education, State U, TESDA & PRC Board Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, FiestaRoyalBlue.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.School, contentDescription = "Education", tint = FiestaRoyalBlue)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Edukasyon & Lisensya", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = buildString {
                                    append(life.education().label)
                                    if (life.degree != "NONE") append(" • ${life.degree}")
                                    if (life.prcLicensed) append(" • PRC Passer")
                                    if (life.tesdaCertified) append(" • TESDA NC II")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val studyLeft = extra.remainingUses("study", 2)
                        Button(
                            onClick = onStudyHard,
                            enabled = !extra.isInJail && studyLeft > 0,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FiestaRoyalBlue),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("study_hard_button")
                        ) {
                            Text(if (studyLeft > 0) "Mag-aral ($studyLeft/2)" else "Aral Done (Next Yr)")
                        }
                        if (!life.tesdaCertified && life.age >= 17L) {
                            OutlinedButton(
                                onClick = onEnrollTesda,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("enroll_tesda_button")
                            ) {
                                Text("TESDA (₱3.5k)")
                            }
                        }
                    }

                    if (life.age >= 18L && life.education() != EducationLevel.COLLEGE && life.education() != EducationLevel.GRADUATE) {
                        OutlinedButton(
                            onClick = { showCollegePicker = !showCollegePicker },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("toggle_college_picker_button")
                        ) {
                            Text(if (showCollegePicker) "Itago ang College Courses" else "Mag-College (State U o Private)")
                        }

                        if (showCollegePicker) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PinoyCatalog.degrees.forEach { deg ->
                                    FilterChip(
                                        selected = selectedDegree == deg,
                                        onClick = { selectedDegree = deg },
                                        label = {
                                            Text(
                                                if (deg.hasPrcBoard) "${deg.name} (May PRC Board)" else "${deg.name} (Walang PRC Board)",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Text(
                                    text = selectedDegree.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            onEnrollCollege(selectedDegree, true)
                                            showCollegePicker = false
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = TropicalTeal),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("enroll_state_u_button")
                                    ) {
                                        Text("State U Exam")
                                    }
                                    Button(
                                        onClick = {
                                            onEnrollCollege(selectedDegree, false)
                                            showCollegePicker = false
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("enroll_private_college_button")
                                    ) {
                                        Text("Private (₱15k)")
                                    }
                                }
                            }
                        }
                    }

                    if (life.education() == EducationLevel.GRADUATE && !life.prcLicensed) {
                        if (PinoyCatalog.degreeHasPrcBoard(life.degree)) {
                            Button(
                                onClick = onTakePrcBoardExam,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ManilaSunGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("take_prc_exam_button")
                            ) {
                                Icon(Icons.Filled.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Mag-PRC Board Exam (₱15,000 Review)",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else if (life.degree != "NONE") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = TropicalTeal.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, TropicalTeal.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Non-Board Course (${life.degree}) — Walang PRC Board Exam sa Pilipinas. Diretso ka na mag-apply sa Job Board!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // School Orgs, Barkada & UAAP/NCAA Varsity Card
        if (life.age in 12L..23L || extra.schoolClub != SchoolClubType.NONE) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, PinoyPurple.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = "School Varsity & Orgs", tint = PinoyPurple)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("School Orgs & UAAP / NCAA Varsity", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (extra.schoolClub != SchoolClubType.NONE) {
                                        "Org Mo: ${extra.schoolClub.label} (${extra.clubYears} yr${if (extra.clubYears != 1) "s" else ""})"
                                    } else {
                                        "Sumali habang edad 12–23 para i-unlock ang Pro PBA, Esports, Artista, o Politics!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (life.age in 12L..23L) {
                            SchoolClubType.entries.filter { it != SchoolClubType.NONE }.forEach { club ->
                                val joined = extra.schoolClub == club
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (joined) PinoyPurple.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (joined) BorderStroke(1.dp, PinoyPurple.copy(alpha = 0.45f)) else null
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(club.label, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = club.description,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { onJoinSchoolClub(club) },
                                            enabled = !joined && !extra.isInJail,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (joined) PinoyGreen else PinoyPurple
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("join_club_${club.name.lowercase()}")
                                        ) {
                                            Text(if (joined) "Member" else "Sali", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Current Job & Raise + Sari-Sari Store Negosyo
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, TropicalTeal.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Work, contentDescription = "Current Career", tint = TropicalTeal)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(life.careerTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Sahod: ${formatPesos(life.monthlySalaryPesos)}/mo • ${life.careerYears} taon",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (life.monthlySalaryPesos > 0L) {
                        val raiseLeft = extra.remainingUses("raise", 1)
                        val yearsIntoCycle = (life.careerYears % 2L).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (life.hasCompanyHmo()) {
                                Surface(
                                    color = PinoyGreen.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Company HMO Active (-35% Ospital)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = PinoyGreen,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Auto-Raise: ${yearsIntoCycle}/2 yrs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { if (yearsIntoCycle == 0) 0.5f else 1.0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = TropicalTeal,
                            trackColor = TropicalTeal.copy(alpha = 0.18f),
                            strokeCap = StrokeCap.Round
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onWorkHarder,
                                enabled = !extra.isInJail && raiseLeft > 0,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TropicalTeal),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("work_harder_raise_button")
                            ) {
                                Icon(Icons.Filled.TrendingUp, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (raiseLeft > 0) "Hingi ng Raise (1x/yr)"
                                    else "Raise Done (Next Yr)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            OutlinedButton(
                                onClick = { showResignDialog = true },
                                enabled = !extra.isInJail,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("resign_job_button")
                            ) {
                                Text("Resign", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    // Sari-Sari Store Passive Income Builder
                    Surface(
                        color = PinoyAmber.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Storefront, contentDescription = "Sari-sari store", tint = PinoyAmber)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (life.sariSariLevel == 0L) "Magtayo ng Sari-Sari Store"
                                    else "Sari-Sari Store Level ${life.sariSariLevel}/5",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (life.sariSariLevel == 0L) "Passive income buwan-buwan (₱20k puhunan)"
                                    else "Kita: ${formatPesos(life.sariSariMonthlyIncome())}/mo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = onUpgradeSariSari,
                                enabled = life.age >= 18L && life.sariSariLevel < 5L,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("upgrade_sarisari_button")
                            ) {
                                Text(if (life.sariSariLevel == 0L) "Buksan" else if (life.sariSariLevel >= 5L) "MAX" else "Upgrade")
                            }
                        }
                    }
                }
            }
        }

        // Pinoy Job Board (Fame, Politics, BPO, OFW, Corporate, Licensed, Local)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pinoy Job Board (${filteredCareers.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FilterChip(
                        selected = eligibleOnly,
                        onClick = { eligibleOnly = !eligibleOnly },
                        label = { Text("Eligible Lang", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("job_eligible_only_chip")
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(jobCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        if (filteredCareers.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Walang trabaho na tugma sa filter ngayon. I-off ang 'Eligible Lang' para makita ang requirements!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        items(filteredCareers, key = { it.id }) { career ->
            val blocker = PinoyCatalog.eligibilityMessage(life, career)
            val isCurrent = life.careerId == career.id
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (isCurrent) PinoyGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (career.isOfw) {
                                Icon(
                                    Icons.Filled.FlightTakeoff,
                                    contentDescription = "OFW",
                                    tint = FiestaRoyalBlue,
                                    modifier = Modifier.padding(end = 6.dp)
                                )
                            }
                            Text(career.title, style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            text = "${formatPesos(career.monthlySalaryPesos)}/mo",
                            style = PesoMonoStyle.copy(fontSize = 13.sp),
                            color = PinoyGreen
                        )
                    }
                    Text(
                        text = career.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = blocker ?: career.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (blocker != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Button(
                            onClick = { onApplyCareer(career) },
                            enabled = blocker == null && !isCurrent,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("apply_career_${career.id}")
                        ) {
                            val label = when {
                                isCurrent -> "Current Job"
                                PinoyCatalog.careerRequiresInterview(career) -> "Apply (Interview)"
                                else -> "Apply"
                            }
                            Text(label)
                        }
                    }
                }
            }
        }
    }

    if (showResignDialog) {
        AlertDialog(
            onDismissRequest = { showResignDialog = false },
            title = { Text("Mag-Resign sa Trabaho?") },
            text = {
                Text(
                    "Sigurado ka bang magre-resign bilang ${life.careerTitle} (${formatPesos(life.monthlySalaryPesos)}/mo)? Mawawalan ka ng monthly salary hanggang makahanap ng bagong trabaho, pero bababa ang burnout at stress mo!"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResignDialog = false
                        onResignJob()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Oo, Mag-Resign")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResignDialog = false }) {
                    Text("Huwag Muna")
                }
            }
        )
    }
}
