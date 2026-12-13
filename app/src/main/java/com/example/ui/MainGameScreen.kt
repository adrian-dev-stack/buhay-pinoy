package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.audio.PinoyAudioManager
import com.example.data.AiEventRepository
import com.example.data.CloudSaveRepository
import com.example.engine.PinoyRelationshipEngine
import com.example.model.GameTab
import com.example.model.LifeLegacy
import com.example.model.RelationshipRole
import com.example.model.SavedLife
import com.example.ui.auth.signOutUser
import com.example.ui.components.ArrestTrialDialog
import com.example.ui.components.CharacterHeaderCard
import com.example.ui.components.CloudHubBottomSheet
import com.example.ui.components.DeathLegacyDialog
import com.example.ui.components.DoctorClinicBottomSheet
import com.example.ui.components.LifeEventDialog
import com.example.ui.components.LifeSummaryBottomSheet
import com.example.ui.components.NewLifeDialog
import com.example.ui.components.QuizChallengeDialog
import com.example.ui.components.VitalStatsStrip
import com.example.ui.tabs.BillsBankTab
import com.example.ui.tabs.CareerEduTab
import com.example.ui.tabs.DatingFinderDialog
import com.example.ui.tabs.FamilyTab
import com.example.ui.tabs.HustleTab
import com.example.ui.tabs.LifeStoryTab
import com.example.ui.theme.JeepneyCrimson
import com.example.ui.theme.ManilaSunGold
import com.example.ui.theme.PinoyGreen
import com.example.ui.theme.PinoyRed
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainGameScreen(
    currentUserId: String,
    userDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GameViewModel(
                    cloudRepo = CloudSaveRepository(db),
                    aiRepo = AiEventRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val livesState by viewModel.livesState.collectAsStateWithLifecycle()
    val legaciesState by viewModel.legaciesState.collectAsStateWithLifecycle()
    val activeLife by viewModel.activeLife.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val pendingEvent by viewModel.pendingEvent.collectAsStateWithLifecycle()
    val aiTwistState by viewModel.aiTwistState.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val errorBanner by viewModel.errorBanner.collectAsStateWithLifecycle()
    val deathLegacy by viewModel.deathLegacyPreview.collectAsStateWithLifecycle()
    val datingCandidates by viewModel.datingCandidates.collectAsStateWithLifecycle()
    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
    val pendingArrest by viewModel.pendingArrest.collectAsStateWithLifecycle()

    var showNewLifeDialog by remember { mutableStateOf(false) }
    var showCloudHubSheet by remember { mutableStateOf(false) }
    var showDoctorSheet by remember { mutableStateOf(false) }
    var showAudioDialog by remember { mutableStateOf(false) }
    var showLifeSummarySheet by remember { mutableStateOf(false) }

    val musicEnabled by PinoyAudioManager.musicEnabled.collectAsStateWithLifecycle()
    val sfxEnabled by PinoyAudioManager.sfxEnabled.collectAsStateWithLifecycle()
    val darkModeOverride by PinoyAudioManager.darkModeOverride.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(pendingArrest) {
        if (pendingArrest != null) {
            PinoyAudioManager.playSiren()
        }
    }

    LaunchedEffect(pendingEvent?.id) {
        if (pendingEvent != null) {
            PinoyAudioManager.playTap()
        }
    }

    LaunchedEffect(feedback) {
        val fb = feedback ?: return@LaunchedEffect
        val summary = fb.summary
        when {
            summary.contains("Medalya", ignoreCase = true) ||
                summary.contains("PASADO", ignoreCase = true) ||
                summary.contains("JACKPOT", ignoreCase = true) ||
                summary.contains("DUAL CITIZEN", ignoreCase = true) ||
                summary.contains("TOPNOTCHER", ignoreCase = true) -> PinoyAudioManager.playTrophy()
            summary.contains("HULI", ignoreCase = true) ||
                summary.contains("NAKAKULONG", ignoreCase = true) ||
                summary.contains("SCAM", ignoreCase = true) ||
                summary.contains("Tinakbo", ignoreCase = true) -> PinoyAudioManager.playSiren()
            summary.contains("₱") && fb.isPositive -> PinoyAudioManager.playCash()
            fb.isPositive -> PinoyAudioManager.playPositive()
            else -> PinoyAudioManager.playNegative()
        }
    }

    val savedLives: List<SavedLife> = (livesState as? CloudDataState.Success)?.data ?: emptyList()
    val legacies: List<LifeLegacy> = (legaciesState as? CloudDataState.Success)?.data ?: emptyList()

    // Return to main story feed when pressing system back from secondary tabs
    BackHandler(enabled = selectedTab != GameTab.LIFE) {
        PinoyAudioManager.playTap()
        viewModel.selectTab(GameTab.LIFE)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = "Buhay Pinoy",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (userDisplayName.isNotBlank()) {
                            Text(
                                text = "Cloud: $userDisplayName",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            PinoyAudioManager.playTap()
                            showAudioDialog = true
                        },
                        modifier = Modifier.testTag("top_audio_button")
                    ) {
                        Icon(
                            imageVector = if (musicEnabled || sfxEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = "Tunog at Musika",
                            tint = if (musicEnabled || sfxEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    if (activeLife?.alive == true) {
                        IconButton(
                            onClick = {
                                PinoyAudioManager.playTap()
                                showDoctorSheet = true
                            },
                            modifier = Modifier.testTag("top_doctor_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalHospital,
                                contentDescription = "Go to Doctor",
                                tint = if ((activeLife?.health ?: 100L) <= 50L) PinoyRed else PinoyGreen
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            PinoyAudioManager.playTap()
                            showCloudHubSheet = true
                        },
                        modifier = Modifier.testTag("open_cloud_hub_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Cloud Saves and Legacy Hall",
                            tint = ManilaSunGold
                        )
                    }
                    IconButton(
                        onClick = {
                            PinoyAudioManager.playTap()
                            showNewLifeDialog = true
                        },
                        modifier = Modifier.testTag("top_new_life_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Start New Life",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = {
                            PinoyAudioManager.playTap()
                            signOutUser(context, scope)
                        },
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            val life = activeLife
            if (life != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        VitalStatsStrip(life = life)
                    }

                    // Prominent BitLife-style +1 Taon Action Bar + Tabs
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        NavigationBarItem(
                            selected = selectedTab == GameTab.LIFE,
                            onClick = {
                                PinoyAudioManager.playTap()
                                viewModel.selectTab(GameTab.LIFE)
                            },
                            icon = { Icon(Icons.Filled.AutoStories, contentDescription = "Kwento") },
                            label = { Text(GameTab.LIFE.label) },
                            modifier = Modifier.testTag("tab_life")
                        )
                        NavigationBarItem(
                            selected = selectedTab == GameTab.BILLS,
                            onClick = {
                                PinoyAudioManager.playTap()
                                viewModel.selectTab(GameTab.BILLS)
                            },
                            icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = "Bayarin") },
                            label = { Text(GameTab.BILLS.label) },
                            modifier = Modifier.testTag("tab_bills")
                        )

                        // Central "+1 Taon" Age-Up Action Button
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    PinoyAudioManager.playAgeUp()
                                    viewModel.ageUpOneYear()
                                },
                                enabled = aiTwistState !is AiTwistState.Loading && pendingEvent == null,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (life.alive) JeepneyCrimson else ManilaSunGold
                                ),
                                modifier = Modifier
                                    .size(62.dp)
                                    .testTag("age_up_button"),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (life.alive) "+1" else "END",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (life.alive) "TAON" else "SAVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        NavigationBarItem(
                            selected = selectedTab == GameTab.CAREER,
                            onClick = {
                                PinoyAudioManager.playTap()
                                viewModel.selectTab(GameTab.CAREER)
                            },
                            icon = { Icon(Icons.Filled.Work, contentDescription = "Trabaho") },
                            label = { Text(GameTab.CAREER.label) },
                            modifier = Modifier.testTag("tab_career")
                        )
                        NavigationBarItem(
                            selected = selectedTab == GameTab.FAMILY || selectedTab == GameTab.HUSTLE,
                            onClick = {
                                PinoyAudioManager.playTap()
                                val next = if (selectedTab == GameTab.FAMILY) GameTab.HUSTLE else GameTab.FAMILY
                                viewModel.selectTab(next)
                            },
                            icon = {
                                Icon(
                                    if (selectedTab == GameTab.HUSTLE) Icons.Filled.LocalFireDepartment else Icons.Filled.Groups,
                                    contentDescription = "Pamilya at Diskarte"
                                )
                            },
                            label = {
                                Text(if (selectedTab == GameTab.HUSTLE) GameTab.HUSTLE.label else GameTab.FAMILY.label)
                            },
                            modifier = Modifier.testTag("tab_family_hustle")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 14.dp)
            ) {
                if (errorBanner != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = errorBanner!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.dismissError() }) {
                                Text("OK")
                            }
                        }
                    }
                }

                when (val state = livesState) {
                    is CloudDataState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(12.dp))
                                Text("Nilo-load ang cloud saves mo...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    is CloudDataState.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Text(
                                    text = "Hindi ma-load ang Cloud Saves",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PinoyRed
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = { viewModel.retryCloudLoad() },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Subukan Ulit")
                                }
                            }
                        }
                    }

                    is CloudDataState.Success -> {
                        val life = activeLife
                        if (life == null) {
                            EmptyLifeHeroState(
                                legacyCount = legacies.size,
                                onCreateNewLife = { showNewLifeDialog = true },
                                onOpenLegacyHall = { showCloudHubSheet = true }
                            )
                        } else {
                            val extra = life.extraState()
                            CharacterHeaderCard(
                                life = life,
                                onCardClick = {
                                    PinoyAudioManager.playTap()
                                    showLifeSummarySheet = true
                                },
                                onIllnessClick = {
                                    PinoyAudioManager.playTap()
                                    showDoctorSheet = true
                                }
                            )
                            Spacer(Modifier.height(8.dp))

                            if (life.alive && (life.health <= 50L || extra.hasActiveIllness)) {
                                Surface(
                                    color = PinoyRed.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalHospital,
                                            contentDescription = "Low health warning",
                                            tint = PinoyRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (extra.hasActiveIllness) {
                                                "May ${extra.activeIllness.label} ka! Magpagamot agad sa Doktor!"
                                            } else {
                                                "Bumababa ang Health mo (${life.health}/100)! Magpa-doktor na!"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PinoyRed,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = { showDoctorSheet = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = PinoyRed),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("Doktor", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }

                            // Secondary toggle pill when in Pamilya / Diskarte tab
                            if (selectedTab == GameTab.FAMILY || selectedTab == GameTab.HUSTLE) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.selectTab(GameTab.FAMILY) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selectedTab == GameTab.FAMILY) JeepneyCrimson else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (selectedTab == GameTab.FAMILY) Color.White else MaterialTheme.colorScheme.onSurface
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("subtab_family")
                                    ) {
                                        Text("Relasyon")
                                    }
                                    Button(
                                        onClick = { viewModel.selectTab(GameTab.HUSTLE) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selectedTab == GameTab.HUSTLE) JeepneyCrimson else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (selectedTab == GameTab.HUSTLE) Color.White else MaterialTheme.colorScheme.onSurface
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("subtab_hustle")
                                    ) {
                                        Text("Diskarte & Perya")
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                when (selectedTab) {
                                    GameTab.LIFE -> LifeStoryTab(
                                        life = life,
                                        aiTwistState = aiTwistState,
                                        onTriggerAiTwist = { viewModel.triggerAiPlotTwistNow() },
                                        onFallbackHandcrafted = { viewModel.fallbackToHandcraftedEventAfterAiError() },
                                        onDismissAiError = { viewModel.dismissAiError() }
                                    )

                                    GameTab.BILLS -> BillsBankTab(
                                        life = life,
                                        onSelectHousing = viewModel::setHousing,
                                        onSelectElectric = viewModel::setElectric,
                                        onSelectWifi = viewModel::setWifi,
                                        onSelectPadala = viewModel::setPadala,
                                        onPayUnpaidBills = viewModel::payUnpaidBills,
                                        onBorrow56 = viewModel::borrow56,
                                        onRepay56 = viewModel::repay56,
                                        onAcquireValidId = viewModel::acquireValidId,
                                        onSelectVehicle = viewModel::selectVehicle,
                                        onDepositMp2 = viewModel::depositMp2,
                                        onWithdrawMp2 = { amt -> viewModel.withdrawMp2(amt) },
                                        onDepositDigitalBank = viewModel::depositDigitalBank,
                                        onWithdrawDigitalBank = { amt -> viewModel.withdrawDigitalBank(amt) },
                                        onBuyProperty = viewModel::buyProperty,
                                        onSellProperty = viewModel::sellProperty,
                                        onSelectDiet = viewModel::selectDiet,
                                        onTakeSalaryLoan = viewModel::takeSalaryLoan,
                                        onRepaySalaryLoan = viewModel::repaySalaryLoan
                                    )

                                    GameTab.CAREER -> CareerEduTab(
                                        life = life,
                                        onStudyHard = viewModel::studyHard,
                                        onEnrollCollege = viewModel::enrollCollege,
                                        onEnrollTesda = viewModel::enrollTesda,
                                        onTakePrcBoardExam = viewModel::takePrcBoardExam,
                                        onJoinSchoolClub = viewModel::joinSchoolClub,
                                        onApplyCareer = viewModel::applyCareer,
                                        onWorkHarder = viewModel::workHarderAndAskRaise,
                                        onUpgradeSariSari = viewModel::upgradeSariSariStore,
                                        onResignJob = viewModel::resignCurrentJob
                                    )

                                    GameTab.FAMILY -> FamilyTab(
                                        life = life,
                                        onInteractWithPerson = viewModel::interactWithPerson,
                                        onOpenDatingFinder = viewModel::openDatingFinder,
                                        onMakeNewFriend = viewModel::makeNewFriend,
                                        onSpendTimeWithFamily = viewModel::spendTimeWithFamily,
                                        onSendExtraPadala = viewModel::sendExtraPadala,
                                        onHostFiesta = viewModel::hostFiesta,
                                        onAdoptPet = viewModel::adoptPet,
                                        onCareForPet = viewModel::careForPet
                                    )

                                    GameTab.HUSTLE -> HustleTab(
                                        life = life,
                                        onOpenDoctorClinic = { showDoctorSheet = true },
                                        onLiveOnlineSelling = viewModel::liveOnlineSelling,
                                        onPostVlog = viewModel::postVlog,
                                        onJoinPaluwagan = viewModel::joinPaluwagan,
                                        onOpenExtraNegosyo = viewModel::openExtraNegosyo,
                                        onPlayPeryaColorGame = viewModel::playPeryaColorGame,
                                        onBuyLotto = viewModel::buyLotto658,
                                        onGymCheckup = viewModel::gymAndCheckup,
                                        onUkayGlowUp = viewModel::ukayGlowUp,
                                        onGoOnTravel = viewModel::goOnTravel,
                                        onApplyDualCitizenship = viewModel::applyDualCitizenship,
                                        onCommitCrime = viewModel::commitCrime,
                                        onJailWorkout = viewModel::jailWorkout,
                                        onJailStudy = viewModel::jailStudy,
                                        onApplyParole = viewModel::applyParole,
                                        onAttemptJailEscape = viewModel::attemptJailEscape,
                                        onTriggerAiTwist = {
                                            viewModel.selectTab(GameTab.LIFE)
                                            viewModel.triggerAiPlotTwistNow()
                                        },
                                        onFreelanceRaket = viewModel::doFreelanceRaket,
                                        onBayanihanOrSimba = viewModel::doBayanihanOrSimba
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Animated Stat Delta Toast
            AnimatedVisibility(
                visible = feedback != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp, start = 20.dp, end = 20.dp)
            ) {
                feedback?.let { fb ->
                    Surface(
                        color = if (fb.isPositive) PinoyGreen else PinoyRed,
                        shape = RoundedCornerShape(50),
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = fb.summary,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // Active Choice Modal (Handcrafted or AI Surprise Event)
    pendingEvent?.let { event ->
        LifeEventDialog(
            event = event,
            onChoose = viewModel::resolveEventChoice
        )
    }

    // End of Life Legacy Ribbon & Multi-Gen Continue as Anak Dialog
    deathLegacy?.let { leg ->
        val livingChildren = activeLife?.let { life ->
            PinoyRelationshipEngine.resolveRelationships(life)
                .filter { it.role == RelationshipRole.CHILD && it.alive }
        } ?: emptyList()
        DeathLegacyDialog(
            legacy = leg,
            livingChildren = livingChildren,
            onContinueAsChild = viewModel::continueAsChild,
            onArchive = {
                viewModel.archiveFinishedLifeAndClose()
            },
            onDismiss = viewModel::dismissDeathPreview
        )
    }

    pendingArrest?.let { arrest ->
        ArrestTrialDialog(
            arrest = arrest,
            currentCash = activeLife?.cashPesos ?: 0L,
            onPayBail = viewModel::payBailForArrest,
            onDefendPrivateLawyer = { viewModel.defendArrestInCourt(withPrivateLawyer = true) },
            onDefendPao = { viewModel.defendArrestInCourt(withPrivateLawyer = false) },
            onPleadGuilty = viewModel::pleadGuiltyForArrest
        )
    }

    activeQuiz?.let { quiz ->
        QuizChallengeDialog(
            quiz = quiz,
            onSubmitResult = viewModel::submitQuizResult,
            onCancel = viewModel::cancelQuiz
        )
    }

    if (showDoctorSheet) {
        val current = activeLife
        if (current != null) {
            DoctorClinicBottomSheet(
                life = current,
                onSelectOption = { opt ->
                    viewModel.visitDoctor(opt)
                },
                onDismiss = { showDoctorSheet = false }
            )
        }
    }

    if (showLifeSummarySheet) {
        val current = activeLife
        if (current != null) {
            LifeSummaryBottomSheet(
                life = current,
                onOpenDoctor = { showDoctorSheet = true },
                onDismiss = { showLifeSummarySheet = false }
            )
        }
    }

    if (datingCandidates.isNotEmpty()) {
        DatingFinderDialog(
            candidates = datingCandidates,
            onAskOut = viewModel::askOutCandidate,
            onRefresh = viewModel::refreshDatingCandidates,
            onDismiss = viewModel::dismissDatingFinder
        )
    }

    if (showNewLifeDialog) {
        NewLifeDialog(
            onDismiss = { showNewLifeDialog = false },
            onCreate = { name, gender, city, tier, startingAge ->
                showNewLifeDialog = false
                viewModel.createNewLife(name, gender, city, tier, startingAge)
            }
        )
    }

    if (showCloudHubSheet) {
        CloudHubBottomSheet(
            lives = savedLives,
            legacies = legacies,
            activeLifeId = activeLife?.id,
            onSelectLife = viewModel::selectLife,
            onDeleteLife = viewModel::deleteLife,
            onDeleteLegacy = viewModel::deleteLegacy,
            onCreateNewLifeClick = { showNewLifeDialog = true },
            onDismiss = { showCloudHubSheet = false }
        )
    }

    if (showAudioDialog) {
        AudioSettingsDialog(
            musicEnabled = musicEnabled,
            sfxEnabled = sfxEnabled,
            darkModeOverride = darkModeOverride,
            onToggleMusic = { PinoyAudioManager.setMusicEnabled(it) },
            onToggleSfx = { PinoyAudioManager.setSfxEnabled(it) },
            onSelectDarkMode = { PinoyAudioManager.setDarkModeOverride(it) },
            onTestSfx = { PinoyAudioManager.playTrophy() },
            onDismiss = { showAudioDialog = false }
        )
    }
}

@Composable
private fun AudioSettingsDialog(
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    darkModeOverride: Boolean?,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onSelectDarkMode: (Boolean?) -> Unit,
    onTestSfx: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Settings, Theme & Tunog",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "I-customize ang Manila theme, background music, at sound effects ng Buhay Pinoy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tema (Manila Theme)", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = darkModeOverride == null,
                            onClick = { onSelectDarkMode(null) },
                            label = { Text("Auto", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = darkModeOverride == false,
                            onClick = { onSelectDarkMode(false) },
                            label = { Text("Umaga", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = darkModeOverride == true,
                            onClick = { onSelectDarkMode(true) },
                            label = { Text("Gabi", style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Background Music", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Pinoy chill acoustic loop",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = musicEnabled,
                        onCheckedChange = onToggleMusic,
                        modifier = Modifier.testTag("switch_bgm")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = PinoyGreen
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Sound Effects (SFX)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Tap, cash, +1 taon, medalya, sirena",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = sfxEnabled,
                        onCheckedChange = onToggleSfx,
                        modifier = Modifier.testTag("switch_sfx")
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tip: I-tap ang kahit anong stat bar (Health, Saya, Talino, Porma, Pamilya) sa ibaba para makita kung paano ito palakasin!",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onTestSfx,
                enabled = sfxEnabled
            ) {
                Text("Test SFX")
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Okay")
            }
        }
    )
}

@Composable
private fun EmptyLifeHeroState(
    legacyCount: Int,
    onCreateNewLife: () -> Unit,
    onOpenLegacyHall: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_fiesta_banner_1797104962825),
            contentDescription = "Barangay fiesta celebration",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Wala pang Buhay Pinoy!",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Simulan ang sarili mong kwento — mula baon sa school hanggang Meralco bills, PRC board exam, BPO, OFW, at sari-sari store!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onCreateNewLife,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("empty_start_new_life_button")
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Simulan ang Bagong Buhay", style = MaterialTheme.typography.titleMedium)
        }
        if (legacyCount > 0) {
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onOpenLegacyHall) {
                Text("Tingnan ang Legacy Hall ($legacyCount)")
            }
        }
    }
}
