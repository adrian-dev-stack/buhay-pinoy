package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiEventRepository
import com.example.data.CloudSaveRepository
import com.example.engine.ActionOutcome
import com.example.engine.CareerOption
import com.example.engine.DegreeOption
import com.example.engine.PinoyEventDeck
import com.example.engine.PinoyLifeEngine
import com.example.engine.PinoyRelationshipEngine
import com.example.model.DatingCandidate
import com.example.model.ElectricTier
import com.example.model.EventChoice
import com.example.model.FamilyTier
import com.example.model.GameTab
import com.example.model.GenderOption
import com.example.model.HousingTier
import com.example.model.LifeEvent
import com.example.model.LifeLegacy
import com.example.model.PadalaTier
import com.example.model.RelationshipAction
import com.example.model.SavedLife
import com.example.model.StatDeltaFeedback
import com.example.model.WifiTier
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "GameViewModel"

sealed interface CloudDataState<out T> {
    data object Loading : CloudDataState<Nothing>
    data class Success<T>(val data: T) : CloudDataState<T>
    data class Error(val message: String) : CloudDataState<Nothing>
}

sealed interface AiTwistState {
    data object Idle : AiTwistState
    data object Loading : AiTwistState
    data class Error(val message: String) : AiTwistState
}

class GameViewModel(
    private val cloudRepo: CloudSaveRepository,
    private val aiRepo: AiEventRepository,
    private val currentUserId: String
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val livesState: StateFlow<CloudDataState<List<SavedLife>>> = retryTrigger
        .flatMapLatest {
            cloudRepo.observeLives(currentUserId)
                .map<List<SavedLife>, CloudDataState<List<SavedLife>>> { CloudDataState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (!cloudRepo.isAuthenticatedAs(currentUserId)) {
                        // Ignore transient PERMISSION_DENIED emitted while signing out
                        emit(CloudDataState.Loading)
                        return@catch
                    }
                    val root = firestoreError ?: error
                    Log.w(TAG, "Error observing saved lives", root)
                    emit(CloudDataState.Error(root.message ?: "Hindi ma-load ang cloud saves."))
                }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(stopTimeoutMillis = 0L, replayExpirationMillis = 0L),
            CloudDataState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val legaciesState: StateFlow<CloudDataState<List<LifeLegacy>>> = retryTrigger
        .flatMapLatest {
            cloudRepo.observeLegacies(currentUserId)
                .map<List<LifeLegacy>, CloudDataState<List<LifeLegacy>>> { CloudDataState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (!cloudRepo.isAuthenticatedAs(currentUserId)) {
                        // Ignore transient PERMISSION_DENIED emitted while signing out
                        emit(CloudDataState.Loading)
                        return@catch
                    }
                    val root = firestoreError ?: error
                    Log.w(TAG, "Error observing legacies", root)
                    emit(CloudDataState.Error(root.message ?: "Hindi ma-load ang Legacy Archive."))
                }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(stopTimeoutMillis = 0L, replayExpirationMillis = 0L),
            CloudDataState.Loading
        )

    private val _selectedLifeId = MutableStateFlow<String?>(null)

    val activeLife: StateFlow<SavedLife?> = combine(livesState, _selectedLifeId) { state, selectedId ->
        val list = (state as? CloudDataState.Success)?.data ?: return@combine null
        if (selectedId != null) {
            list.firstOrNull { it.id == selectedId }
                ?: list.firstOrNull { it.alive }
                ?: list.firstOrNull()
        } else {
            list.firstOrNull { it.alive } ?: list.firstOrNull()
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(stopTimeoutMillis = 0L, replayExpirationMillis = 0L),
        null
    )

    fun retryCloudLoad() {
        retryTrigger.value += 1
    }

    private val _selectedTab = MutableStateFlow(GameTab.LIFE)
    val selectedTab: StateFlow<GameTab> = _selectedTab.asStateFlow()

    private val _pendingEvent = MutableStateFlow<LifeEvent?>(null)
    val pendingEvent: StateFlow<LifeEvent?> = _pendingEvent.asStateFlow()

    private val _aiTwistState = MutableStateFlow<AiTwistState>(AiTwistState.Idle)
    val aiTwistState: StateFlow<AiTwistState> = _aiTwistState.asStateFlow()

    private val _feedback = MutableStateFlow<StatDeltaFeedback?>(null)
    val feedback: StateFlow<StatDeltaFeedback?> = _feedback.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _deathLegacyPreview = MutableStateFlow<LifeLegacy?>(null)
    val deathLegacyPreview: StateFlow<LifeLegacy?> = _deathLegacyPreview.asStateFlow()

    private val _datingCandidates = MutableStateFlow<List<DatingCandidate>>(emptyList())
    val datingCandidates: StateFlow<List<DatingCandidate>> = _datingCandidates.asStateFlow()

    fun selectTab(tab: GameTab) {
        _selectedTab.value = tab
    }

    fun selectLife(lifeId: String) {
        _selectedLifeId.value = lifeId
        _pendingEvent.value = null
        _deathLegacyPreview.value = null
        _datingCandidates.value = emptyList()
        _aiTwistState.value = AiTwistState.Idle
        _selectedTab.value = GameTab.LIFE
    }

    fun dismissError() {
        _errorBanner.value = null
    }

    fun dismissAiError() {
        _aiTwistState.value = AiTwistState.Idle
    }

    fun createNewLife(
        name: String,
        gender: GenderOption,
        hometown: String,
        familyTier: FamilyTier,
        startingAge: Int = 6
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val newLife = PinoyLifeEngine.createNewLife(
                userId = currentUserId,
                name = name,
                gender = gender,
                hometown = hometown,
                familyTier = familyTier,
                startingAge = startingAge
            )
            val result = cloudRepo.createLife(newLife)
            _isSaving.value = false
            result.onSuccess { newId ->
                _selectedLifeId.value = newId
                _pendingEvent.value = null
                _deathLegacyPreview.value = null
                _datingCandidates.value = emptyList()
                _selectedTab.value = GameTab.LIFE
                showFeedback(StatDeltaFeedback("Bagong Buhay: ${newLife.characterName} (Edad ${newLife.age})!", true))
            }.onFailure { err ->
                _errorBanner.value = err.localizedMessage ?: "Hindi mai-save ang bagong buhay."
            }
        }
    }

    fun deleteLife(lifeId: String) {
        viewModelScope.launch {
            cloudRepo.deleteLife(lifeId).onFailure { err ->
                _errorBanner.value = err.localizedMessage ?: "Hindi mabura ang save slot."
            }
        }
    }

    fun deleteLegacy(legacyId: String) {
        viewModelScope.launch {
            cloudRepo.deleteLegacy(legacyId).onFailure { err ->
                _errorBanner.value = err.localizedMessage ?: "Hindi mabura ang legacy record."
            }
        }
    }

    fun ageUpOneYear() {
        val current = activeLife.value ?: return
        if (!current.alive) {
            _deathLegacyPreview.value = PinoyLifeEngine.buildLegacy(current)
            return
        }
        if (_pendingEvent.value != null || _aiTwistState.value is AiTwistState.Loading) return

        val outcome = PinoyLifeEngine.advanceYear(current)
        persistLifeUpdate(outcome.updatedLife, outcome.feedback)

        if (!outcome.updatedLife.alive) {
            _deathLegacyPreview.value = PinoyLifeEngine.buildLegacy(outcome.updatedLife)
            return
        }

        if (outcome.shouldRequestAiTwist) {
            requestAiSurpriseEvent(outcome.updatedLife)
        } else if (outcome.triggeredEvent != null) {
            _pendingEvent.value = outcome.triggeredEvent
        }
    }

    fun triggerAiPlotTwistNow() {
        val current = activeLife.value ?: return
        if (!current.alive) return
        if (_aiTwistState.value is AiTwistState.Loading) return
        requestAiSurpriseEvent(current)
    }

    fun fallbackToHandcraftedEventAfterAiError() {
        val current = activeLife.value ?: return
        _aiTwistState.value = AiTwistState.Idle
        _pendingEvent.value = PinoyEventDeck.pickContextualEvent(current)
    }

    private fun requestAiSurpriseEvent(life: SavedLife) {
        viewModelScope.launch {
            _aiTwistState.value = AiTwistState.Loading
            val result = aiRepo.generateSurpriseEvent(life)
            result.onSuccess { event ->
                _aiTwistState.value = AiTwistState.Idle
                _pendingEvent.value = event
            }.onFailure { err ->
                _aiTwistState.value = AiTwistState.Error(
                    err.localizedMessage ?: "Hindi maka-connect sa AI story director."
                )
            }
        }
    }

    fun resolveEventChoice(choice: EventChoice) {
        val current = activeLife.value ?: return
        val event = _pendingEvent.value ?: return
        _pendingEvent.value = null
        val outcome = PinoyLifeEngine.applyChoice(current, event, choice)
        persistLifeUpdate(outcome.updatedLife, outcome.feedback)
        if (!outcome.updatedLife.alive) {
            _deathLegacyPreview.value = PinoyLifeEngine.buildLegacy(outcome.updatedLife)
        }
    }

    fun archiveFinishedLifeAndClose() {
        val current = activeLife.value ?: return
        val legacy = _deathLegacyPreview.value ?: PinoyLifeEngine.buildLegacy(current)
        viewModelScope.launch {
            _isSaving.value = true
            val res = cloudRepo.archiveLegacy(legacy)
            _isSaving.value = false
            res.onSuccess {
                _deathLegacyPreview.value = null
                if (current.id.isNotBlank()) {
                    cloudRepo.deleteLife(current.id)
                }
                showFeedback(StatDeltaFeedback("Na-save sa Legacy Archive: ${legacy.ribbonTitle}", true))
            }.onFailure { err ->
                _errorBanner.value = err.localizedMessage ?: "Hindi mai-archive ang legacy."
            }
        }
    }

    fun dismissDeathPreview() {
        _deathLegacyPreview.value = null
    }

    // --- Tab Action Wrappers ---

    private fun runLifeAction(action: (SavedLife) -> ActionOutcome) {
        val current = activeLife.value ?: return
        if (!current.alive) return
        val outcome = action(current)
        if (outcome.updatedLife != current) {
            persistLifeUpdate(outcome.updatedLife, outcome.feedback)
        } else {
            showFeedback(outcome.feedback)
        }
    }

    fun setHousing(tier: HousingTier) = runLifeAction { PinoyLifeEngine.updateHousing(it, tier) }
    fun setElectric(tier: ElectricTier) = runLifeAction { PinoyLifeEngine.updateElectric(it, tier) }
    fun setWifi(tier: WifiTier) = runLifeAction { PinoyLifeEngine.updateWifi(it, tier) }
    fun setPadala(tier: PadalaTier) = runLifeAction { PinoyLifeEngine.updatePadala(it, tier) }
    fun payUnpaidBills() = runLifeAction { PinoyLifeEngine.payUnpaidBills(it) }
    fun borrow56(amount: Long) = runLifeAction { PinoyLifeEngine.borrow56Loan(it, amount) }
    fun repay56() = runLifeAction { PinoyLifeEngine.repay56Loan(it) }

    fun studyHard() = runLifeAction { PinoyLifeEngine.studyHard(it) }
    fun enrollCollege(degree: DegreeOption, tryStateU: Boolean) =
        runLifeAction { PinoyLifeEngine.enrollCollege(it, degree, tryStateU) }
    fun enrollTesda() = runLifeAction { PinoyLifeEngine.enrollTesda(it) }
    fun takePrcBoardExam() = runLifeAction { PinoyLifeEngine.takePrcBoardExam(it) }
    fun applyCareer(career: CareerOption) = runLifeAction { PinoyLifeEngine.applyForCareer(it, career) }
    fun workHarderAndAskRaise() = runLifeAction { PinoyLifeEngine.workHarderAndAskRaise(it) }
    fun upgradeSariSariStore() = runLifeAction { PinoyLifeEngine.upgradeSariSariStore(it) }

    fun spendTimeWithFamily() = runLifeAction { PinoyLifeEngine.spendTimeWithFamily(it) }
    fun sendExtraPadala() = runLifeAction { PinoyLifeEngine.sendExtraPadala(it) }
    fun hostFiesta() = runLifeAction { PinoyLifeEngine.hostBarangayFiesta(it) }
    fun findPartnerOrDate() = runLifeAction { PinoyLifeEngine.findPartnerOrDate(it) }
    fun welcomeBaby() = runLifeAction { PinoyLifeEngine.welcomeBaby(it) }

    fun interactWithPerson(personId: String, action: RelationshipAction) =
        runLifeAction { PinoyRelationshipEngine.interactWithPerson(it, personId, action) }

    fun makeNewFriend() = runLifeAction { PinoyRelationshipEngine.makeNewFriend(it) }

    fun openDatingFinder() {
        val current = activeLife.value ?: return
        if (!current.alive) return
        if (current.age < 18L) {
            showFeedback(StatDeltaFeedback("Aral muna sabi ni Mama! Edad 18+ bago mag-jowa.", false))
            return
        }
        val activePartner = PinoyRelationshipEngine.resolveRelationships(current)
            .firstOrNull { it.alive && it.role.isRomanticActive() }
        if (activePartner != null) {
            showFeedback(StatDeltaFeedback("May ${activePartner.role.label} ka na (${activePartner.name})!", false))
            return
        }
        _datingCandidates.value = PinoyRelationshipEngine.generateDatingCandidates(current)
    }

    fun refreshDatingCandidates() {
        val current = activeLife.value ?: return
        _datingCandidates.value = PinoyRelationshipEngine.generateDatingCandidates(current)
    }

    fun dismissDatingFinder() {
        _datingCandidates.value = emptyList()
    }

    fun askOutCandidate(candidate: DatingCandidate) {
        _datingCandidates.value = emptyList()
        runLifeAction { PinoyRelationshipEngine.askOutCandidate(it, candidate) }
    }

    fun liveOnlineSelling() = runLifeAction { PinoyLifeEngine.doLiveOnlineSelling(it) }
    fun playPeryaColorGame(chosenColor: String) = runLifeAction { PinoyLifeEngine.playPeryaColorGame(it, chosenColor) }
    fun buyLotto658() = runLifeAction { PinoyLifeEngine.buyLotto658(it) }
    fun gymAndCheckup() = runLifeAction { PinoyLifeEngine.gymAndHealthCheckup(it) }
    fun ukayGlowUp() = runLifeAction { PinoyLifeEngine.ukayGlowUp(it) }

    private fun persistLifeUpdate(updated: SavedLife, feedback: StatDeltaFeedback) {
        showFeedback(feedback)
        viewModelScope.launch {
            if (updated.id.isBlank()) return@launch
            cloudRepo.updateLife(updated).onFailure { err ->
                _errorBanner.value = err.localizedMessage ?: "Hindi na-sync sa cloud ang pagbabago."
            }
        }
    }

    private fun showFeedback(fb: StatDeltaFeedback) {
        _feedback.value = fb
        viewModelScope.launch {
            delay(3200L)
            if (_feedback.value == fb) {
                _feedback.value = null
            }
        }
    }
}
