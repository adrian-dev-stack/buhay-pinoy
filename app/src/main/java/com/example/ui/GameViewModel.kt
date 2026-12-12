package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiEventRepository
import com.example.data.CloudSaveRepository
import com.example.engine.ActionOutcome
import com.example.engine.CareerOption
import com.example.engine.DegreeOption
import com.example.engine.PinoyCatalog
import com.example.engine.PinoyLifeEngine
import com.example.engine.PinoyPlotTwistDeck
import com.example.engine.PinoyQuizBank
import com.example.engine.PinoyRelationshipEngine
import com.example.engine.PinoyWorldEngine
import com.example.model.ActiveQuizChallenge
import com.example.model.CrimeOption
import com.example.model.DatingCandidate
import com.example.model.DoctorOption
import com.example.model.EducationLevel
import com.example.model.ElectricTier
import com.example.model.EventChoice
import com.example.model.ExtraNegosyoType
import com.example.model.FamilyTier
import com.example.model.GameTab
import com.example.model.GenderOption
import com.example.model.HousingTier
import com.example.model.LifeEvent
import com.example.model.LifeLegacy
import com.example.model.PadalaTier
import com.example.model.PendingArrest
import com.example.model.PersonRelationship
import com.example.model.PetType
import com.example.model.PinoyDiet
import com.example.model.QuizChallengeType
import com.example.model.RealEstateType
import com.example.model.RelationshipAction
import com.example.model.SavedLife
import com.example.model.SchoolClubType
import com.example.model.StatDeltaFeedback
import com.example.model.TravelDestination
import com.example.model.ValidIdType
import com.example.model.VehicleTier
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

    private val _activeQuiz = MutableStateFlow<ActiveQuizChallenge?>(null)
    val activeQuiz: StateFlow<ActiveQuizChallenge?> = _activeQuiz.asStateFlow()

    private val _pendingArrest = MutableStateFlow<PendingArrest?>(null)
    val pendingArrest: StateFlow<PendingArrest?> = _pendingArrest.asStateFlow()

    fun selectTab(tab: GameTab) {
        _selectedTab.value = tab
    }

    fun selectLife(lifeId: String) {
        _selectedLifeId.value = lifeId
        _pendingEvent.value = null
        _deathLegacyPreview.value = null
        _datingCandidates.value = emptyList()
        _activeQuiz.value = null
        _pendingArrest.value = null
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
        _pendingEvent.value = PinoyPlotTwistDeck.pickPlotTwist(current)
    }

    private fun requestAiSurpriseEvent(life: SavedLife) {
        viewModelScope.launch {
            _aiTwistState.value = AiTwistState.Loading
            val result = aiRepo.generateSurpriseEvent(life)
            result.onSuccess { event ->
                _aiTwistState.value = AiTwistState.Idle
                _pendingEvent.value = event
            }.onFailure {
                // Seamlessly deliver one of the 30 rich Taglish Plot Twists when Gemini AI is unavailable/offline
                _aiTwistState.value = AiTwistState.Idle
                _pendingEvent.value = PinoyPlotTwistDeck.pickPlotTwist(life)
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

    fun enrollCollege(degree: DegreeOption, tryStateU: Boolean) {
        val current = activeLife.value ?: return
        if (!current.alive) return
        if (current.age < 18L) {
            showFeedback(StatDeltaFeedback("Tapusin muna ang High School (edad 18)!", false))
            return
        }
        if (tryStateU) {
            _activeQuiz.value = PinoyQuizBank.buildStateUniversityExam(degree)
        } else {
            runLifeAction { PinoyLifeEngine.enrollCollege(it, degree, false) }
        }
    }

    fun enrollTesda() {
        val current = activeLife.value ?: return
        if (!current.alive) return
        if (current.age < 17L) {
            showFeedback(StatDeltaFeedback("Kailangan edad 17+ para sa TESDA NC II.", false))
            return
        }
        if (current.tesdaCertified) {
            showFeedback(StatDeltaFeedback("May TESDA NC II Certificate ka na!", true))
            return
        }
        if (current.cashPesos < 3_500L) {
            showFeedback(StatDeltaFeedback("Kailangan ng ₱3,500 para sa TESDA NC II assessment at tools.", false))
            return
        }
        _activeQuiz.value = PinoyQuizBank.buildTesdaAssessment()
    }

    fun takePrcBoardExam() {
        val current = activeLife.value ?: return
        if (!current.alive) return
        if (current.prcLicensed) {
            showFeedback(StatDeltaFeedback("PRC Licensed ka na, lods!", true))
            return
        }
        if (current.education() != EducationLevel.GRADUATE) {
            showFeedback(StatDeltaFeedback("Kailangan College Graduate bago mag-PRC Board Exam!", false))
            return
        }
        if (!PinoyCatalog.degreeHasPrcBoard(current.degree)) {
            showFeedback(StatDeltaFeedback("Walang PRC Board Exam ang kursong ${current.degree} sa Pilipinas!", false))
            return
        }
        if (current.cashPesos < 15_000L) {
            showFeedback(StatDeltaFeedback("Kailangan ₱15,000 para sa PRC Review Center at exam fee.", false))
            return
        }
        _activeQuiz.value = PinoyQuizBank.buildPrcBoardExam(current.degree)
    }

    fun applyCareer(career: CareerOption) {
        val current = activeLife.value ?: return
        if (!current.alive) return
        val blocker = PinoyCatalog.eligibilityMessage(current, career)
        if (blocker != null) {
            showFeedback(StatDeltaFeedback(blocker, false))
            return
        }
        if (PinoyCatalog.careerRequiresInterview(career)) {
            _activeQuiz.value = PinoyQuizBank.buildJobInterview(career)
        } else {
            runLifeAction { PinoyLifeEngine.applyForCareer(it, career) }
        }
    }

    fun submitQuizResult(correctCount: Int) {
        val quiz = _activeQuiz.value ?: return
        _activeQuiz.value = null
        val total = quiz.questions.size
        val passed = correctCount >= quiz.passScore
        when (quiz.type) {
            QuizChallengeType.STATE_U_ENTRANCE -> {
                val deg = quiz.degreeName?.let { PinoyCatalog.degreeOptionFor(it) } ?: return
                runLifeAction { PinoyLifeEngine.resolveStateUniversityExam(it, deg, correctCount, total, passed) }
            }
            QuizChallengeType.TESDA_ASSESSMENT -> {
                runLifeAction { PinoyLifeEngine.resolveTesdaAssessment(it, correctCount, total, passed) }
            }
            QuizChallengeType.PRC_BOARD_EXAM -> {
                runLifeAction { PinoyLifeEngine.resolvePrcBoardExam(it, correctCount, total, passed) }
            }
            QuizChallengeType.JOB_INTERVIEW -> {
                val career = quiz.careerId?.let { PinoyCatalog.careerById(it) } ?: return
                runLifeAction { PinoyLifeEngine.resolveJobInterview(it, career, correctCount, total, passed) }
            }
            QuizChallengeType.LTO_EXAM -> {
                runLifeAction { PinoyWorldEngine.resolveLtoExam(it, correctCount, total, passed) }
            }
            QuizChallengeType.COURT_DEFENSE -> {
                val crime = quiz.crimeOption ?: return
                runLifeAction {
                    PinoyWorldEngine.resolveCourtDefense(it, crime, quiz.sentenceYears, correctCount, total, passed)
                }
            }
        }
    }

    fun cancelQuiz() {
        _activeQuiz.value = null
    }

    fun workHarderAndAskRaise() = runLifeAction { PinoyLifeEngine.workHarderAndAskRaise(it) }
    fun upgradeSariSariStore() = runLifeAction { PinoyLifeEngine.upgradeSariSariStore(it) }

    fun visitDoctor(option: DoctorOption) = runLifeAction { PinoyLifeEngine.visitDoctor(it, option) }

    // --- Valid IDs, Vehicles, Investments, Negosyo & Vlogger ---

    fun acquireValidId(idType: ValidIdType) {
        val current = activeLife.value ?: return
        if (!current.alive) return
        if (idType == ValidIdType.LTO_LICENSE) {
            val extra = current.extraState()
            if (extra.isInJail) {
                showFeedback(StatDeltaFeedback("Nakakulong ka — bawal kumuha ng LTO License ngayon.", false))
                return
            }
            if (ValidIdType.LTO_LICENSE in extra.ownedIds) {
                showFeedback(StatDeltaFeedback("May LTO Driver's License ka na!", true))
                return
            }
            if (current.age < 18L) {
                showFeedback(StatDeltaFeedback("Edad 18+ bago kumuha ng LTO Driver's License.", false))
                return
            }
            if (current.cashPesos < ValidIdType.LTO_LICENSE.costPesos) {
                showFeedback(StatDeltaFeedback("Kailangan ng ₱2,500 para sa LTO TDC/PDC, Exam & License.", false))
                return
            }
            _activeQuiz.value = PinoyQuizBank.buildLtoExam()
        } else {
            runLifeAction { PinoyWorldEngine.acquireValidId(it, idType) }
        }
    }

    fun selectVehicle(tier: VehicleTier) = runLifeAction { PinoyWorldEngine.selectVehicle(it, tier) }
    fun depositMp2(amount: Long) = runLifeAction { PinoyWorldEngine.depositMp2(it, amount) }
    fun withdrawMp2(amount: Long = Long.MAX_VALUE) = runLifeAction { PinoyWorldEngine.withdrawMp2(it, amount) }
    fun depositDigitalBank(amount: Long) = runLifeAction { PinoyWorldEngine.depositDigitalBank(it, amount) }
    fun withdrawDigitalBank(amount: Long = Long.MAX_VALUE) = runLifeAction { PinoyWorldEngine.withdrawDigitalBank(it, amount) }
    fun joinPaluwagan() = runLifeAction { PinoyWorldEngine.joinPaluwagan(it) }
    fun openExtraNegosyo(type: ExtraNegosyoType) = runLifeAction { PinoyWorldEngine.openExtraNegosyo(it, type) }
    fun postVlog() = runLifeAction { PinoyWorldEngine.postVlog(it) }

    // --- Crime, 50% Arrest, Bail, Court Defense & Jail ---

    fun commitCrime(crime: CrimeOption) {
        val current = activeLife.value ?: return
        if (!current.alive) return
        val res = PinoyWorldEngine.commitCrime(current, crime)
        if (res.pendingArrest != null) {
            val marked = current.copy(
                journalEntries = current.withExtraState(current.extraState().withActionUsed("crime"))
            )
            persistLifeUpdate(marked, res.actionOutcome.feedback)
            _pendingArrest.value = res.pendingArrest
        } else {
            if (res.actionOutcome.updatedLife != current) {
                persistLifeUpdate(res.actionOutcome.updatedLife, res.actionOutcome.feedback)
            } else {
                showFeedback(res.actionOutcome.feedback)
            }
        }
    }

    fun payBailForArrest() {
        val arrest = _pendingArrest.value ?: return
        val current = activeLife.value ?: return
        if (current.cashPesos < arrest.bailPesos) {
            showFeedback(StatDeltaFeedback("Kulang ang cash para sa piyansa!", false))
            return
        }
        _pendingArrest.value = null
        runLifeAction { PinoyWorldEngine.payBail(it, arrest) }
    }

    fun pleadGuiltyForArrest() {
        val arrest = _pendingArrest.value ?: return
        _pendingArrest.value = null
        runLifeAction { PinoyWorldEngine.pleadGuilty(it, arrest) }
    }

    fun defendArrestInCourt(withPrivateLawyer: Boolean) {
        val arrest = _pendingArrest.value ?: return
        val current = activeLife.value ?: return
        val lawyerFee = 25_000L
        if (withPrivateLawyer) {
            if (current.cashPesos < lawyerFee) {
                showFeedback(StatDeltaFeedback("Kailangan ng ₱25,000 para sa Private Lawyer (o piliin ang Libreng PAO)!", false))
                return
            }
            val paid = current.copy(cashPesos = current.cashPesos - lawyerFee)
            persistLifeUpdate(paid, StatDeltaFeedback("Private Lawyer Hired (-₱25,000) • 1/3 lang kailangan!", true))
        }
        _pendingArrest.value = null
        _activeQuiz.value = PinoyQuizBank.buildCourtDefense(
            crime = arrest.crime,
            sentenceYears = arrest.sentenceYears,
            withPrivateLawyer = withPrivateLawyer
        )
    }

    fun jailWorkout() = runLifeAction { PinoyWorldEngine.jailWorkout(it) }
    fun jailStudy() = runLifeAction { PinoyWorldEngine.jailStudy(it) }
    fun applyParole() = runLifeAction { PinoyWorldEngine.applyParole(it) }
    fun attemptJailEscape() = runLifeAction { PinoyWorldEngine.attemptJailEscape(it) }

    // --- Multi-Generation Legacy ("Continue as Anak") ---

    fun continueAsChild(child: PersonRelationship) {
        val parent = activeLife.value ?: return
        val legacy = _deathLegacyPreview.value ?: PinoyLifeEngine.buildLegacy(parent)
        viewModelScope.launch {
            _isSaving.value = true
            cloudRepo.archiveLegacy(legacy)
            val nextGenLife = PinoyWorldEngine.createNextGenerationLife(
                userId = currentUserId,
                parentLife = parent,
                child = child
            )
            val createRes = cloudRepo.createLife(nextGenLife)
            _isSaving.value = false
            createRes.onSuccess { newId ->
                _deathLegacyPreview.value = null
                if (parent.id.isNotBlank()) {
                    cloudRepo.deleteLife(parent.id)
                }
                _selectedLifeId.value = newId
                _pendingEvent.value = null
                _pendingArrest.value = null
                _activeQuiz.value = null
                _selectedTab.value = GameTab.LIFE
                showFeedback(
                    StatDeltaFeedback(
                        "Gen ${nextGenLife.extraState().generation}: Naglalaro na bilang ${nextGenLife.characterName}!",
                        true
                    )
                )
            }.onFailure { err ->
                _errorBanner.value = err.localizedMessage ?: "Hindi maituloy bilang anak."
            }
        }
    }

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

    // --- Real Estate / Paupahan, Pets, School Clubs, Travel & Dual Citizenship ---

    fun buyProperty(type: RealEstateType) = runLifeAction { PinoyWorldEngine.buyProperty(it, type) }
    fun sellProperty(propertyId: String) = runLifeAction { PinoyWorldEngine.sellProperty(it, propertyId) }
    fun adoptPet(type: PetType) = runLifeAction { PinoyWorldEngine.adoptPet(it, type) }
    fun careForPet(vetVisit: Boolean) = runLifeAction { PinoyWorldEngine.careForPet(it, vetVisit) }
    fun joinSchoolClub(club: SchoolClubType) = runLifeAction { PinoyWorldEngine.joinSchoolClub(it, club) }
    fun goOnTravel(dest: TravelDestination) = runLifeAction { PinoyWorldEngine.goOnTravel(it, dest) }
    fun applyDualCitizenship() = runLifeAction { PinoyWorldEngine.applyDualCitizenship(it) }

    // --- Filipino Realism Actions (Diet, Salary Loan, Resign, Freelance Raket, Simba/Bayanihan) ---

    fun selectDiet(diet: PinoyDiet) = runLifeAction { PinoyLifeEngine.selectDiet(it, diet) }
    fun takeSalaryLoan(amountPesos: Long) = runLifeAction { PinoyLifeEngine.takeSalaryLoan(it, amountPesos) }
    fun repaySalaryLoan() = runLifeAction { PinoyLifeEngine.repaySalaryLoan(it) }
    fun resignCurrentJob() = runLifeAction { PinoyLifeEngine.resignCurrentJob(it) }
    fun doFreelanceRaket() = runLifeAction { PinoyLifeEngine.doFreelanceRaket(it) }
    fun doBayanihanOrSimba() = runLifeAction { PinoyLifeEngine.doBayanihanOrSimba(it) }

    private fun persistLifeUpdate(updated: SavedLife, feedback: StatDeltaFeedback) {
        val (synced, unlockedBadges) = PinoyWorldEngine.syncMilestones(updated)
        val finalFeedback = if (unlockedBadges.isNotEmpty() && !feedback.summary.contains("Medalya")) {
            feedback.copy(summary = "${feedback.summary} • Medalya: ${unlockedBadges.first().title}!")
        } else {
            feedback
        }
        showFeedback(finalFeedback)
        viewModelScope.launch {
            if (synced.id.isBlank()) return@launch
            cloudRepo.updateLife(synced).onFailure { err ->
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
