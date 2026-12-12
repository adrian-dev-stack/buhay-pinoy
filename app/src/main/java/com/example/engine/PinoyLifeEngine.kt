package com.example.engine

import com.example.model.EducationLevel
import com.example.model.ElectricTier
import com.example.model.EventCategory
import com.example.model.EventChoice
import com.example.model.FamilyTier
import com.example.model.GenderOption
import com.example.model.HousingTier
import com.example.model.JournalEntry
import com.example.model.LifeEvent
import com.example.model.LifeLegacy
import com.example.model.PadalaTier
import com.example.model.SavedLife
import com.example.model.SchoolType
import com.example.model.StartingAgeStage
import com.example.model.StatDeltaFeedback
import com.example.model.WifiTier
import com.example.model.formatPesos
import kotlin.random.Random

data class YearAdvanceOutcome(
    val updatedLife: SavedLife,
    val triggeredEvent: LifeEvent?,
    val shouldRequestAiTwist: Boolean,
    val feedback: StatDeltaFeedback
)

data class ActionOutcome(
    val updatedLife: SavedLife,
    val feedback: StatDeltaFeedback
)

object PinoyLifeEngine {

    fun createNewLife(
        userId: String,
        name: String,
        gender: GenderOption,
        hometown: String,
        familyTier: FamilyTier,
        startingAge: Int = 6
    ): SavedLife {
        val cleanName = name.trim().take(40).ifBlank { PinoyCatalog.sampleNames.random() }
        val clampedAge = startingAge.coerceIn(6, 55)
        val stage = StartingAgeStage.forAge(clampedAge)
        val health = (Random.nextInt(75, 96) - if (clampedAge >= 35) 5 else 0).coerceIn(55, 100).toLong()
        val happiness = Random.nextInt(72, 95).toLong()
        val smarts = (Random.nextInt(55, 82) + familyTier.smartsBonus).coerceIn(30, 100).toLong()
        val looks = Random.nextInt(55, 90).toLong()
        val familyTies = (Random.nextInt(72, 92) + familyTier.familyBonus).coerceIn(40, 100).toLong()
        val schoolType = if (familyTier == FamilyTier.MAY_KAYA) SchoolType.PRIVATE else SchoolType.PUBLIC

        val eduLevel: EducationLevel
        val degreeName: String
        val careerId: String
        val careerTitle: String
        val monthlySalary: Long
        val careerYears: Long
        val startCash: Long
        val housing: HousingTier
        val padala: PadalaTier

        when (stage) {
            StartingAgeStage.CHILD -> {
                eduLevel = EducationLevel.ELEMENTARY
                degreeName = "NONE"
                careerId = "STUDENT"
                careerTitle = "Grade School Student"
                monthlySalary = 0L
                careerYears = 0L
                startCash = familyTier.startingCash
                housing = HousingTier.PARENTS_HOUSE
                padala = PadalaTier.NONE
            }
            StartingAgeStage.TEEN -> {
                eduLevel = EducationLevel.HIGH_SCHOOL
                degreeName = "NONE"
                careerId = "STUDENT"
                careerTitle = "High School Student"
                monthlySalary = 0L
                careerYears = 0L
                startCash = familyTier.startingCash + (clampedAge - 6) * 750L
                housing = HousingTier.PARENTS_HOUSE
                padala = PadalaTier.NONE
            }
            StartingAgeStage.YOUNG_ADULT -> {
                eduLevel = EducationLevel.HIGH_SCHOOL
                degreeName = "NONE"
                careerId = "UNEMPLOYED"
                careerTitle = "SHS Graduate (Pili ng Path!)"
                monthlySalary = 0L
                careerYears = 0L
                startCash = familyTier.startingCash + 8_500L
                housing = HousingTier.PARENTS_HOUSE
                padala = PadalaTier.NONE
            }
            StartingAgeStage.ADULT -> {
                eduLevel = EducationLevel.GRADUATE
                degreeName = PinoyCatalog.degrees.random().name
                if (clampedAge >= 26) {
                    careerId = "CORP_ANALYST"
                    careerTitle = "Makati Corporate Analyst"
                    monthlySalary = 32_000L
                    careerYears = (clampedAge - 24).coerceAtLeast(1).toLong()
                } else {
                    careerId = "UNEMPLOYED"
                    careerTitle = "Fresh Graduate ($degreeName)"
                    monthlySalary = 0L
                    careerYears = 0L
                }
                startCash = familyTier.startingCash + 25_000L
                housing = if (clampedAge >= 26) HousingTier.BEDSPACE else HousingTier.PARENTS_HOUSE
                padala = if (clampedAge >= 26) PadalaTier.MODEST else PadalaTier.NONE
            }
            StartingAgeStage.MIDLIFE -> {
                eduLevel = EducationLevel.GRADUATE
                degreeName = PinoyCatalog.degrees.random().name
                careerId = "CORP_ANALYST"
                careerTitle = "Senior Corporate Specialist"
                monthlySalary = 44_000L
                careerYears = (clampedAge - 25).coerceAtLeast(5).toLong()
                startCash = familyTier.startingCash + 85_000L
                housing = HousingTier.APARTMENT
                padala = PadalaTier.MODEST
            }
        }

        val initialRelationships = PinoyRelationshipEngine.createInitialRelationships(
            characterName = cleanName,
            startingAge = clampedAge,
            familyTier = familyTier
        )
        val hasLivingParent = initialRelationships.any {
            (it.role == com.example.model.RelationshipRole.MOTHER || it.role == com.example.model.RelationshipRole.FATHER) && it.alive
        }
        val initialEntry = JournalEntry(
            age = clampedAge,
            category = EventCategory.LIFE,
            text = "Mabuhay, $cleanName! Simula ng iyong Buhay Pinoy sa $hometown bilang ${stage.label} (Edad $clampedAge, ${familyTier.label})."
        ).encode()

        val baseLife = SavedLife(
            userId = userId,
            characterName = cleanName,
            gender = gender.name,
            hometown = hometown,
            familyTier = familyTier.name,
            age = clampedAge.toLong(),
            alive = true,
            health = health,
            happiness = happiness,
            smarts = smarts,
            looks = looks,
            familyTies = familyTies,
            cashPesos = startCash,
            housingTier = housing.name,
            electricTier = if (familyTier == FamilyTier.MAY_KAYA) ElectricTier.AIRCON_NIGHT.name else ElectricTier.ELECTRIC_FAN.name,
            wifiTier = if (familyTier == FamilyTier.ISKOLAR) WifiTier.PREPAID_DATA.name else WifiTier.FIBER_PLAN.name,
            padalaTier = if (hasLivingParent) padala.name else PadalaTier.NONE.name,
            educationLevel = eduLevel.name,
            schoolType = schoolType.name,
            degree = degreeName,
            careerId = careerId,
            careerTitle = careerTitle,
            monthlySalaryPesos = monthlySalary,
            careerYears = careerYears,
            parentsAlive = hasLivingParent
        )
        return baseLife.copy(
            journalEntries = baseLife.withJournalAndRelationships(listOf(initialEntry), initialRelationships)
        )
    }

    fun advanceYear(life: SavedLife): YearAdvanceOutcome {
        if (!life.alive) {
            return YearAdvanceOutcome(life, null, false, StatDeltaFeedback("Tapos na ang buhay na ito.", false))
        }

        val newAge = (life.age + 1L).coerceAtMost(120L)
        val logs = life.visibleJournalRaw().toMutableList()

        var health = life.health.toInt()
        var happiness = life.happiness.toInt()
        var smarts = life.smarts.toInt()
        var looks = life.looks.toInt()
        var familyTies = life.familyTies.toInt()
        var cash = life.cashPesos
        var debt56 = life.debt56Pesos
        var unpaidBills = life.unpaidBillsPesos
        var powerCut = life.powerCutActive
        var edu = life.education()
        var careerId = life.careerId
        var careerTitle = life.careerTitle
        var monthlySalary = life.monthlySalaryPesos
        var careerYears = life.careerYears
        var parentsAlive = life.parentsAlive

        // 1. Annual Income & Monthly Bills Settlement (Age 18+)
        if (newAge >= 18L) {
            val baseAnnualIncome = life.totalMonthlyIncome() * 12L
            val thirteenthMonth = if (monthlySalary > 0L && careerId != "FULLTIME_NEGOSYO") monthlySalary else 0L
            val totalAnnualIncome = baseAnnualIncome + thirteenthMonth

            val bills = life.monthlyBills()
            val annualBills = bills.totalPesos * 12L

            // Tuition if currently in college
            val tuition = if (edu == EducationLevel.COLLEGE) life.school().yearlyTuitionPesos else 0L

            val netYearCash = totalAnnualIncome - annualBills - tuition
            cash += netYearCash

            if (totalAnnualIncome > 0L || annualBills > 0L) {
                val netLabel = formatPesos(netYearCash, showPlus = true)
                logs.add(
                    JournalEntry(
                        newAge.toInt(),
                        EventCategory.BILLS,
                        "Taunang budget: Kita ${formatPesos(totalAnnualIncome)} vs Bayarin (Meralco, tubig, Wi-Fi, renta, padala) ${formatPesos(annualBills + tuition)} = Net $netLabel."
                    ).encode()
                )
            }

            // 5-6 debt repayment or compounding interest
            if (debt56 > 0L) {
                val paidLoan = (bills.loan56MonthlyPesos * 12L).coerceAtMost(debt56)
                debt56 = (debt56 - paidLoan).coerceAtLeast(0L)
                if (debt56 > 0L) {
                    val interest = (debt56 * 0.20).toLong()
                    debt56 += interest
                    logs.add(
                        JournalEntry(
                            newAge.toInt(),
                            EventCategory.BILLS,
                            "May natitira ka pang 5-6 utang (${formatPesos(debt56)} kasama ang 20% tubo)."
                        ).encode()
                    )
                } else {
                    happiness += 6
                    logs.add(
                        JournalEntry(
                            newAge.toInt(),
                            EventCategory.BILLS,
                            "Sa wakas! Bayad na nang buo ang 5-6 utang mo!"
                        ).encode()
                    )
                }
            }

            // Overdue bills / Meralco disconnection check
            if (cash < 0L) {
                val shortfall = -cash
                unpaidBills += shortfall
                cash = 0L
                happiness -= 6
                if (unpaidBills >= 12_000L && !powerCut) {
                    powerCut = true
                    happiness -= 10
                    health -= 5
                    logs.add(
                        JournalEntry(
                            newAge.toInt(),
                            EventCategory.BILLS,
                            "Naputulan ng Meralco! Umabot sa ${formatPesos(unpaidBills)} ang unpaid bills mo. Magbayad agad sa Bayarin tab!"
                        ).encode()
                    )
                } else {
                    logs.add(
                        JournalEntry(
                            newAge.toInt(),
                            EventCategory.BILLS,
                            "Kulang ang cash sa bayarin! Nadagdagan ang unpaid bills mo (${formatPesos(unpaidBills)})."
                        ).encode()
                    )
                }
            } else if (powerCut) {
                happiness -= 5
                health -= 3
            }

            // Lifestyle & Padala effects
            happiness += life.housing().happinessPerYear + life.electric().happinessPerYear
            smarts += life.wifi().smartsPerYear
            if (parentsAlive) {
                familyTies += life.padala().familyDeltaPerYear
            }
            if (life.workingAbroad) {
                happiness -= 3 // homesickness
                familyTies += 2
            }
            if (monthlySalary > 0L) {
                careerYears += 1L
                // Small yearly merit increase
                if (careerYears % 2L == 0L) {
                    val raise = (monthlySalary * 0.06).toLong().coerceAtLeast(1_000L)
                    monthlySalary += raise
                }
            }
        } else {
            // Childhood baon savings
            val baon = when (life.familyBackground()) {
                FamilyTier.ISKOLAR -> 300L
                FamilyTier.WORKING_CLASS -> 1_000L
                FamilyTier.MAY_KAYA -> 4_500L
            }
            cash += baon
            smarts += if (life.school() == SchoolType.PRIVATE) 2 else 1
        }

        // 2. Education Milestones
        when (newAge) {
            12L -> {
                edu = EducationLevel.HIGH_SCHOOL
                careerTitle = "High School Student"
                logs.add(
                    JournalEntry(
                        12,
                        EventCategory.SCHOOL,
                        "Graduate ka na sa Elementary! High School life na — handa ka na sa group projects at exams!"
                    ).encode()
                )
            }
            18L -> {
                careerTitle = "SHS Graduate (Pili ng Path!)"
                logs.add(
                    JournalEntry(
                        18,
                        EventCategory.SCHOOL,
                        "18 ka na! Pwede ka nang mag-State U, College, TESDA, o dumiretso sa trabaho at bayaran ang sariling bills!"
                    ).encode()
                )
            }
            22L -> {
                if (edu == EducationLevel.COLLEGE) {
                    edu = EducationLevel.GRADUATE
                    careerId = "UNEMPLOYED"
                    careerTitle = "Fresh Graduate (${life.degree})"
                    happiness += 10
                    familyTies += 10
                    logs.add(
                        JournalEntry(
                            22,
                            EventCategory.SCHOOL,
                            "SABLAY / GRADUATION DAY! College graduate ka na sa ${life.degree}! Time for PRC Board Exam o job hunting!"
                        ).encode()
                    )
                }
            }
            60L -> {
                happiness += 8
                logs.add(
                    JournalEntry(
                        60,
                        EventCategory.CULTURE,
                        "Senior Citizen ID unlocked! May 20% discount ka na sa gamot, kainan, at biyahe!"
                    ).encode()
                )
            }
        }

        // 3. Relationships Aging (Parents, Siblings, Partner/Spouse, Kids, Barkada) & Natural Aging
        val relYear = PinoyRelationshipEngine.ageUpRelationships(
            life = life,
            newAge = newAge.toInt(),
            padalaTier = life.padala(),
            visibleLogs = logs
        )
        parentsAlive = relYear.parentsAlive
        happiness += relYear.happinessDelta
        familyTies += relYear.familyTiesDelta
        cash += relYear.inheritancePesos

        if (newAge >= 55L) {
            health -= Random.nextInt(1, 5)
            looks -= Random.nextInt(1, 3)
        }
        if (newAge >= 70L) {
            health -= Random.nextInt(2, 6)
        }

        // Clamp stats
        health = health.coerceIn(0, 100)
        happiness = happiness.coerceIn(0, 100)
        smarts = smarts.coerceIn(0, 100)
        looks = looks.coerceIn(0, 100)
        familyTies = familyTies.coerceIn(0, 100)

        // 4. Mortality check
        var alive = true
        var causeOfDeath = ""
        val oldAgeDeath = newAge >= 80L && Random.nextInt(100) < ((newAge - 76L) * 7).toInt()
        if (health <= 0) {
            alive = false
            causeOfDeath = if (powerCut || debt56 > 50_000L) {
                "Bumigay ang katawan dahil sa matinding stress at pagod sa edad na $newAge."
            } else {
                "Bumagsak ang kalusugan sa edad na $newAge."
            }
        } else if (oldAgeDeath || newAge >= 102L) {
            alive = false
            causeOfDeath = "Mapayapang pumanaw sa katandaan sa edad na $newAge sa ${life.hometown}."
        }

        if (!alive) {
            logs.add(JournalEntry(newAge.toInt(), EventCategory.LIFE, causeOfDeath).encode())
        }

        val updated = life.copy(
            age = newAge,
            alive = alive,
            health = health.toLong(),
            happiness = happiness.toLong(),
            smarts = smarts.toLong(),
            looks = looks.toLong(),
            familyTies = familyTies.toLong(),
            cashPesos = cash.coerceIn(-50_000_000L, 999_999_999L),
            debt56Pesos = debt56.coerceIn(0L, 99_999_999L),
            unpaidBillsPesos = unpaidBills.coerceIn(0L, 99_999_999L),
            powerCutActive = powerCut,
            educationLevel = edu.name,
            careerId = careerId,
            careerTitle = careerTitle,
            monthlySalaryPesos = monthlySalary,
            careerYears = careerYears,
            parentsAlive = parentsAlive,
            partnerName = relYear.partnerName,
            childrenCount = relYear.childrenCount,
            causeOfDeath = causeOfDeath,
            journalEntries = life.withJournalAndRelationships(logs, relYear.people)
        )

        val shouldAiTwist = alive && newAge >= 10L && (newAge % 3L == 0L)
        val handcraftedEvent = if (alive && !shouldAiTwist) {
            PinoyEventDeck.pickContextualEvent(updated)
        } else {
            null
        }

        val fbText = if (!alive) {
            "Paalam, ${life.characterName} (Edad $newAge)"
        } else {
            "Edad $newAge • Cash: ${formatPesos(updated.cashPesos)}"
        }

        return YearAdvanceOutcome(
            updatedLife = updated,
            triggeredEvent = handcraftedEvent,
            shouldRequestAiTwist = shouldAiTwist,
            feedback = StatDeltaFeedback(fbText, alive)
        )
    }

    fun applyChoice(life: SavedLife, event: LifeEvent, choice: EventChoice): ActionOutcome {
        val newCash = (life.cashPesos + choice.cashDeltaPesos).coerceIn(-50_000_000L, 999_999_999L)
        val newDebt = (life.debt56Pesos + choice.debtDeltaPesos).coerceIn(0L, 99_999_999L)
        val newHealth = (life.health + choice.healthDelta).coerceIn(0L, 100L)
        val newHappiness = (life.happiness + choice.happinessDelta).coerceIn(0L, 100L)
        val newSmarts = (life.smarts + choice.smartsDelta).coerceIn(0L, 100L)
        val newLooks = (life.looks + choice.looksDelta).coerceIn(0L, 100L)
        val newFamily = (life.familyTies + choice.familyDelta).coerceIn(0L, 100L)

        val entry = JournalEntry(
            age = life.age.toInt(),
            category = if (event.isAiGenerated) EventCategory.AI_TWIST else event.category,
            text = "${event.title}: ${choice.outcomeTaglish}"
        ).encode()

        val alive = newHealth > 0L
        val cod = if (!alive) "Hindi kinaya ng katawan ang nangyari sa edad na ${life.age}." else life.causeOfDeath

        val updated = life.copy(
            alive = alive,
            causeOfDeath = cod,
            cashPesos = newCash,
            debt56Pesos = newDebt,
            health = newHealth,
            happiness = newHappiness,
            smarts = newSmarts,
            looks = newLooks,
            familyTies = newFamily,
            journalEntries = life.appendJournal(entry)
        )

        val parts = buildList {
            if (choice.cashDeltaPesos != 0L) add(formatPesos(choice.cashDeltaPesos, showPlus = true))
            if (choice.debtDeltaPesos != 0L) add("5-6 ${formatPesos(choice.debtDeltaPesos, showPlus = true)}")
            if (choice.healthDelta != 0) add("${signed(choice.healthDelta)} Kalusugan")
            if (choice.happinessDelta != 0) add("${signed(choice.happinessDelta)} Saya")
            if (choice.smartsDelta != 0) add("${signed(choice.smartsDelta)} Talino")
            if (choice.looksDelta != 0) add("${signed(choice.looksDelta)} Porma")
            if (choice.familyDelta != 0) add("${signed(choice.familyDelta)} Pamilya")
        }
        val summary = if (parts.isEmpty()) choice.outcomeTaglish else parts.joinToString(" • ")
        val positive = (choice.cashDeltaPesos >= 0L && choice.happinessDelta >= 0 && choice.healthDelta >= 0)
        return ActionOutcome(updated, StatDeltaFeedback(summary, positive))
    }

    // --- BILLS & BANK ACTIONS ---

    fun updateHousing(life: SavedLife, tier: HousingTier): ActionOutcome {
        if (tier == HousingTier.OWN_HOUSE && life.cashPesos < 120_000L && life.housing() != HousingTier.OWN_HOUSE) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ₱120,000 downpayment para sa Pag-IBIG house!", false))
        }
        val downpayment = if (tier == HousingTier.OWN_HOUSE && life.housing() != HousingTier.OWN_HOUSE) 120_000L else 0L
        val log = JournalEntry(life.age.toInt(), EventCategory.BILLS, "Lumipat ka sa ${tier.label} (${formatPesos(tier.monthlyRentPesos)}/mo).").encode()
        return ActionOutcome(
            life.copy(
                housingTier = tier.name,
                cashPesos = life.cashPesos - downpayment,
                happiness = (life.happiness + if (tier == HousingTier.OWN_HOUSE) 12 else 2).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("Bagong tirahan: ${tier.label}", true)
        )
    }

    fun updateElectric(life: SavedLife, tier: ElectricTier): ActionOutcome {
        return ActionOutcome(
            life.copy(electricTier = tier.name),
            StatDeltaFeedback("Meralco plan: ${tier.label} (${formatPesos(tier.monthlyPesos)}/mo)", true)
        )
    }

    fun updateWifi(life: SavedLife, tier: WifiTier): ActionOutcome {
        return ActionOutcome(
            life.copy(wifiTier = tier.name),
            StatDeltaFeedback("Internet plan: ${tier.label} (${formatPesos(tier.monthlyPesos)}/mo)", true)
        )
    }

    fun updatePadala(life: SavedLife, tier: PadalaTier): ActionOutcome {
        return ActionOutcome(
            life.copy(padalaTier = tier.name),
            StatDeltaFeedback("Padala sa pamilya: ${tier.label} (${formatPesos(tier.monthlyPesos)}/mo)", true)
        )
    }

    fun payUnpaidBills(life: SavedLife): ActionOutcome {
        if (life.unpaidBillsPesos <= 0L) {
            return ActionOutcome(life, StatDeltaFeedback("Wala kang overdue bills—good payer!", true))
        }
        val payable = life.unpaidBillsPesos.coerceAtMost(life.cashPesos.coerceAtLeast(0L))
        if (payable <= 0L) {
            return ActionOutcome(life, StatDeltaFeedback("Wala kang cash pambayad. Mag-sideline o humiram muna!", false))
        }
        val remaining = life.unpaidBillsPesos - payable
        val restored = life.powerCutActive && remaining == 0L
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.BILLS,
            if (restored) "Bayad na ang ${formatPesos(payable)} bills! Naibalik na ang kuryente sa bahay!"
            else "Nagbayad ka ng ${formatPesos(payable)} sa overdue bills."
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - payable,
                unpaidBillsPesos = remaining,
                powerCutActive = if (remaining == 0L) false else life.powerCutActive,
                happiness = (life.happiness + if (restored) 10 else 3).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback(
                if (restored) "May kuryente na ulit! +10 Saya" else "Nabayaran ${formatPesos(payable)} bills",
                true
            )
        )
    }

    fun borrow56Loan(life: SavedLife, amount: Long): ActionOutcome {
        val totalOwed = (amount * 1.2).toLong() // classic 20% 5-6 interest
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.BILLS,
            "Umutang ka ng ${formatPesos(amount)} sa 5-6 (kabuuang babayaran: ${formatPesos(totalOwed)})."
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos + amount,
                debt56Pesos = (life.debt56Pesos + totalOwed).coerceAtMost(99_999_999L),
                happiness = (life.happiness - 3).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("Nakuha ${formatPesos(amount)} cash • 5-6 Utang +${formatPesos(totalOwed)}", false)
        )
    }

    fun repay56Loan(life: SavedLife): ActionOutcome {
        if (life.debt56Pesos <= 0L) {
            return ActionOutcome(life, StatDeltaFeedback("Zero ang 5-6 utang mo!", true))
        }
        val pay = life.debt56Pesos.coerceAtMost(life.cashPesos.coerceAtLeast(0L))
        if (pay <= 0L) {
            return ActionOutcome(life, StatDeltaFeedback("Kulang ang cash pambayad sa 5-6.", false))
        }
        val remaining = life.debt56Pesos - pay
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.BILLS,
            if (remaining == 0L) "Fully paid na ang 5-6 loan mo! Malaya ka na sa kolektor!"
            else "Naghulog ka ng ${formatPesos(pay)} sa 5-6 loan (natitira: ${formatPesos(remaining)})."
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - pay,
                debt56Pesos = remaining,
                happiness = (life.happiness + if (remaining == 0L) 10 else 4).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback(
                if (remaining == 0L) "5-6 Utang Fully Paid! +10 Saya" else "Nabayaran ${formatPesos(pay)} sa 5-6",
                true
            )
        )
    }

    // --- EDUCATION & CAREER ACTIONS ---

    fun studyHard(life: SavedLife): ActionOutcome {
        val gain = Random.nextInt(4, 9)
        val log = JournalEntry(life.age.toInt(), EventCategory.SCHOOL, "Nag-aral nang mabuti at nag-review sa library (+$gain Talino).").encode()
        return ActionOutcome(
            life.copy(
                smarts = (life.smarts + gain).coerceIn(0L, 100L),
                happiness = (life.happiness - 2).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("+$gain Talino • -2 Saya", true)
        )
    }

    fun enrollCollege(life: SavedLife, degree: DegreeOption, tryStateU: Boolean): ActionOutcome {
        if (life.age < 18L) {
            return ActionOutcome(life, StatDeltaFeedback("Tapusin muna ang High School (edad 18)!", false))
        }
        val passedStateU = tryStateU && (life.smarts >= 62L || Random.nextInt(100) < life.smarts.toInt())
        val school = when {
            tryStateU && passedStateU -> SchoolType.STATE_U
            tryStateU && !passedStateU -> SchoolType.PUBLIC
            else -> SchoolType.PRIVATE
        }
        if (school == SchoolType.PRIVATE && life.cashPesos < 15_000L) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ₱15,000 enrollment fee para sa Private College!", false))
        }
        val fee = if (school == SchoolType.PRIVATE) 15_000L else 1_500L
        val msg = if (tryStateU && passedStateU) {
            "PASADO SA STATE U! Iskolar ng Bayan ka na sa kursong ${degree.name}!"
        } else if (tryStateU) {
            "Hindi nakapasok sa State U cut-off, pero naka-enroll ka sa local college (${degree.name})."
        } else {
            "Naka-enroll ka na sa Private University para sa ${degree.name}!"
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.SCHOOL, msg).encode()
        return ActionOutcome(
            life.copy(
                educationLevel = EducationLevel.COLLEGE.name,
                schoolType = school.name,
                degree = degree.name,
                careerId = "STUDENT",
                careerTitle = "College Student (${degree.name})",
                monthlySalaryPesos = 0L,
                cashPesos = (life.cashPesos - fee).coerceAtLeast(0L),
                smarts = (life.smarts + if (passedStateU) 8 else 4).coerceIn(0L, 100L),
                happiness = (life.happiness + if (passedStateU) 10 else 3).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback(if (passedStateU) "Iskolar ng Bayan! (${degree.name})" else "Enrolled sa ${degree.name}", true)
        )
    }

    fun enrollTesda(life: SavedLife): ActionOutcome {
        if (life.age < 17L) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan edad 17+ para sa TESDA NC II.", false))
        }
        if (life.tesdaCertified) {
            return ActionOutcome(life, StatDeltaFeedback("May TESDA NC II Certificate ka na!", true))
        }
        val cost = 2_500L
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ₱2,500 para sa TESDA assessment at tools.", false))
        }
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.SCHOOL,
            "Natapos mo ang TESDA NC II Certification! Pwede ka na sa skilled local jobs o Japan OFW!"
        ).encode()
        return ActionOutcome(
            life.copy(
                tesdaCertified = true,
                educationLevel = if (life.education() == EducationLevel.HIGH_SCHOOL) EducationLevel.TESDA.name else life.educationLevel,
                cashPesos = life.cashPesos - cost,
                smarts = (life.smarts + 6).coerceIn(0L, 100L),
                happiness = (life.happiness + 6).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("TESDA NC II Certified! +6 Talino", true)
        )
    }

    fun takePrcBoardExam(life: SavedLife): ActionOutcome {
        if (life.prcLicensed) {
            return ActionOutcome(life, StatDeltaFeedback("PRC Licensed ka na, lods!", true))
        }
        if (life.education() != EducationLevel.GRADUATE) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan College Graduate bago mag-PRC Board Exam!", false))
        }
        val reviewCost = 8_000L
        if (life.cashPesos < reviewCost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ₱8,000 para sa PRC Review Center at exam fee.", false))
        }
        val passChance = (life.smarts.toInt() + 10).coerceIn(30, 96)
        val passed = Random.nextInt(100) < passChance
        val logText = if (passed) {
            "PASADO SA PRC BOARD EXAM! May lisensya ka na sa ${life.degree}! Iyak sa tuwa ang buong pamilya!"
        } else {
            "Sayang, kinulang ng konti sa PRC Board Exam. Laban ulit—mag-review pa para tumaas ang Talino!"
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.SCHOOL, logText).encode()
        return ActionOutcome(
            life.copy(
                prcLicensed = passed,
                cashPesos = life.cashPesos - reviewCost,
                smarts = (life.smarts + if (passed) 8 else 4).coerceIn(0L, 100L),
                happiness = (life.happiness + if (passed) 18 else -8).coerceIn(0L, 100L),
                familyTies = (life.familyTies + if (passed) 14 else 2).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback(
                if (passed) "PRC BOARD PASSER! +18 Saya +14 Pamilya" else "Hindi pinalad—review pa at subok ulit!",
                passed
            )
        )
    }

    fun applyForCareer(life: SavedLife, career: CareerOption): ActionOutcome {
        val blocker = PinoyCatalog.eligibilityMessage(life, career)
        if (blocker != null) {
            return ActionOutcome(life, StatDeltaFeedback(blocker, false))
        }
        val newCash = life.cashPesos - career.placementCostPesos
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.WORK,
            "Na-hire ka bilang ${career.title} (${formatPesos(career.monthlySalaryPesos)}/mo)!"
        ).encode()
        return ActionOutcome(
            life.copy(
                careerId = career.id,
                careerTitle = career.title,
                monthlySalaryPesos = career.monthlySalaryPesos,
                careerYears = 0L,
                workingAbroad = career.isOfw,
                cashPesos = newCash,
                happiness = (life.happiness + 8).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("Hired: ${career.title}! ${formatPesos(career.monthlySalaryPesos)}/mo", true)
        )
    }

    fun workHarderAndAskRaise(life: SavedLife): ActionOutcome {
        if (life.monthlySalaryPesos <= 0L) {
            return ActionOutcome(life, StatDeltaFeedback("Mag-apply muna sa trabaho sa Job Board!", false))
        }
        val promoted = Random.nextInt(100) < (35 + life.smarts.toInt() / 2)
        val raise = if (promoted) (life.monthlySalaryPesos * 0.15).toLong().coerceAtLeast(2_500L) else 0L
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.WORK,
            if (promoted) "Na-promote at may salary increase! +${formatPesos(raise)}/mo sa sahod mo!"
            else "Nag-overtime ka buong buwan—nakita ni Boss ang sipag pero next cycle pa ang increase."
        ).encode()
        return ActionOutcome(
            life.copy(
                monthlySalaryPesos = life.monthlySalaryPesos + raise,
                health = (life.health - 4).coerceIn(0L, 100L),
                happiness = (life.happiness + if (promoted) 9 else -2).coerceIn(0L, 100L),
                smarts = (life.smarts + 2).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback(
                if (promoted) "Salary Increase +${formatPesos(raise)}/mo!" else "Walang raise muna, pero +2 Talino",
                promoted
            )
        )
    }

    fun upgradeSariSariStore(life: SavedLife): ActionOutcome {
        if (life.age < 18L) {
            return ActionOutcome(life, StatDeltaFeedback("Edad 18+ bago mag-manage ng Sari-Sari Store.", false))
        }
        val nextLevel = life.sariSariLevel + 1L
        if (nextLevel > 5L) {
            return ActionOutcome(life, StatDeltaFeedback("Max Level na ang Mini-Grocery & Piso-WiFi Hub mo!", true))
        }
        val cost = when (nextLevel.toInt()) {
            1 -> 15_000L
            2 -> 30_000L
            3 -> 55_000L
            4 -> 90_000L
            else -> 140_000L
        }
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ${formatPesos(cost)} puhunan para sa Level $nextLevel.", false))
        }
        val storeLabel = when (nextLevel.toInt()) {
            1 -> "Maliit na Sari-Sari Store"
            2 -> "Tindahan + Halo-Halo & Load"
            3 -> "Sari-Sari + GCash & Piso-WiFi"
            4 -> "Neighborhood Mini-Mart"
            else -> "Barangay Super Mini-Grocery"
        }
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.HUSTLE,
            "Negosyo Upgrade! May $storeLabel ka na — dagdag passive income buwan-buwan!"
        ).encode()
        return ActionOutcome(
            life.copy(
                sariSariLevel = nextLevel,
                cashPesos = life.cashPesos - cost,
                happiness = (life.happiness + 8).coerceIn(0L, 100L),
                smarts = (life.smarts + 4).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("$storeLabel Unlocked! (${formatPesos(life.copy(sariSariLevel = nextLevel).sariSariMonthlyIncome())}/mo)", true)
        )
    }

    // --- PAMILYA & RELATIONSHIPS ACTIONS ---

    fun spendTimeWithFamily(life: SavedLife): ActionOutcome {
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.FAMILY,
            "Nag-Sunday lunch at karaoke bonding kasama ang buong pamilya! Mas tumibay ang samahan."
        ).encode()
        val boosted = PinoyRelationshipEngine.boostAllRelationships(
            life = life.copy(
                familyTies = (life.familyTies + 8).coerceIn(0L, 100L),
                happiness = (life.happiness + 7).coerceIn(0L, 100L)
            ),
            familyBoost = 8,
            friendBoost = 0,
            extraLogs = listOf(log)
        )
        return ActionOutcome(
            boosted,
            StatDeltaFeedback("+8 Pamilya (All) • +7 Saya", true)
        )
    }

    fun sendExtraPadala(life: SavedLife): ActionOutcome {
        val amount = 5_000L
        if (life.cashPesos < amount) {
            return ActionOutcome(life, StatDeltaFeedback("Kulang ang cash para sa ₱5,000 extra padala.", false))
        }
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.FAMILY,
            "Nagpadala ka ng extra ₱5,000 pang-grocery at gamot sa pamilya. Sobrang thankful sina Nanay!"
        ).encode()
        val boosted = PinoyRelationshipEngine.boostAllRelationships(
            life = life.copy(
                cashPesos = life.cashPesos - amount,
                familyTies = (life.familyTies + 12).coerceIn(0L, 100L),
                happiness = (life.happiness + 6).coerceIn(0L, 100L)
            ),
            familyBoost = 12,
            friendBoost = 0,
            extraLogs = listOf(log)
        )
        return ActionOutcome(
            boosted,
            StatDeltaFeedback("-₱5,000 • +12 Pamilya • +6 Saya", true)
        )
    }

    fun hostBarangayFiesta(life: SavedLife): ActionOutcome {
        val cost = 12_000L
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ₱12,000 pang-lechon at handaan sa Fiesta!", false))
        }
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.CULTURE,
            "Nagpahanda ka ng lechon at videoke sa Barangay Fiesta! Buong angkan at barkada busog!"
        ).encode()
        val boosted = PinoyRelationshipEngine.boostAllRelationships(
            life = life.copy(
                cashPesos = life.cashPesos - cost,
                familyTies = (life.familyTies + 15).coerceIn(0L, 100L),
                happiness = (life.happiness + 14).coerceIn(0L, 100L)
            ),
            familyBoost = 12,
            friendBoost = 12,
            extraLogs = listOf(log)
        )
        return ActionOutcome(
            boosted,
            StatDeltaFeedback("Fiesta Hit! +15 Pamilya • +12 Barkada • +14 Saya", true)
        )
    }

    fun findPartnerOrDate(life: SavedLife): ActionOutcome {
        val people = PinoyRelationshipEngine.resolveRelationships(life)
        val activePartner = people.firstOrNull { it.alive && it.role.isRomanticActive() }
        if (activePartner != null) {
            return PinoyRelationshipEngine.interactWithPerson(
                life = life,
                personId = activePartner.id,
                action = com.example.model.RelationshipAction.DATE
            )
        }
        val candidate = PinoyRelationshipEngine.generateDatingCandidates(life).first()
        return PinoyRelationshipEngine.askOutCandidate(life, candidate)
    }

    fun welcomeBaby(life: SavedLife): ActionOutcome {
        val people = PinoyRelationshipEngine.resolveRelationships(life)
        val activePartner = people.firstOrNull { it.alive && it.role.isRomanticActive() }
            ?: return ActionOutcome(life, StatDeltaFeedback("Maghanap muna ng partner bago magka-baby!", false))
        return PinoyRelationshipEngine.interactWithPerson(
            life = life,
            personId = activePartner.id,
            action = com.example.model.RelationshipAction.HAVE_BABY
        )
    }

    // --- HUSTLES & LIFESTYLE ACTIONS ---

    fun doLiveOnlineSelling(life: SavedLife): ActionOutcome {
        if (life.age < 16L) {
            return ActionOutcome(life, StatDeltaFeedback("Edad 16+ para mag-live selling!", false))
        }
        val wifiBoost = if (life.wifi() == WifiTier.FIBER_PLAN) 1.4 else 1.0
        val viral = Random.nextInt(100) < (25 + life.looks.toInt() / 3)
        val profit = ((if (viral) Random.nextInt(6_000, 18_000) else Random.nextInt(1_500, 5_500)) * wifiBoost).toLong()
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.HUSTLE,
            if (viral) "MINE! MINE! Nag-viral ang live selling mo — kumita ka ng ${formatPesos(profit)}!"
            else "Naka-benta ka sa online live selling at kumita ng ${formatPesos(profit)}!"
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos + profit,
                health = (life.health - 3).coerceIn(0L, 100L),
                happiness = (life.happiness + if (viral) 9 else 3).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("Live Selling: +${formatPesos(profit)}!", true)
        )
    }

    fun playPeryaColorGame(life: SavedLife, chosenColor: String): ActionOutcome {
        val bet = 500L
        if (life.cashPesos < bet) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ₱500 pampusta sa Perya Color Game!", false))
        }
        val colors = listOf("Pula", "Asul", "Dilaw", "Berde", "Puti", "Pink")
        val rolls = List(3) { colors.random() }
        val matches = rolls.count { it == chosenColor }
        val delta = when (matches) {
            3 -> 2_500L
            2 -> 1_000L
            1 -> 500L
            else -> -bet
        }
        val rollStr = rolls.joinToString(" • ")
        val msg = when (matches) {
            3 -> "TRIPLE $chosenColor SA PERYA!! ($rollStr) Panalo ka ng +₱2,500!"
            2 -> "Double $chosenColor sa Color Game! ($rollStr) Panalo +₱1,000!"
            1 -> "Tumama ng isang $chosenColor sa Color Game! ($rollStr) Panalo +₱500!"
            else -> "Talo sa Color Game ($chosenColor vs $rollStr). Bawi na lang!"
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.CULTURE, msg).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos + delta,
                happiness = (life.happiness + if (matches > 0) 4 + matches * 2 else -3).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback(
                if (matches > 0) "Color Game ($rollStr): +${formatPesos(delta)}!" else "Talo ($rollStr) -₱500",
                matches > 0
            )
        )
    }

    fun buyLotto658(life: SavedLife): ActionOutcome {
        val ticketCost = 200L
        if (life.cashPesos < ticketCost) {
            return ActionOutcome(life, StatDeltaFeedback("Wala kang ₱200 pambili ng Lotto 6/58!", false))
        }
        val roll = Random.nextInt(1000)
        val (prize, msg) = when {
            roll == 777 -> 2_500_000L to "JACKPOT SA 6/58 LOTTO!! Nanalo ka ng ₱2,500,000! Libre mo na buong barangay!"
            roll < 15 -> 25_000L to "Naka-4 numbers ka sa Lotto! Nanalo ka ng ₱25,000!"
            roll < 90 -> 1_500L to "Balik-taya plus bonus! Nanalo ka ng ₱1,500 sa Lotto!"
            else -> 0L to "Bokya ang numero mo sa 6/58 Lotto. Bawi next draw!"
        }
        val net = prize - ticketCost
        val log = JournalEntry(life.age.toInt(), EventCategory.HUSTLE, msg).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos + net,
                happiness = (life.happiness + if (prize > 0L) 12 else -2).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback(if (prize > 0L) "Lotto Win! +${formatPesos(prize)}" else "Bokya sa Lotto (-₱200)", prize > 0L)
        )
    }

    fun gymAndHealthCheckup(life: SavedLife): ActionOutcome {
        val cost = 1_500L
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ₱1,500 para sa gym at check-up.", false))
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "Nag-workout, nagpa-checkup, at umiwas sa sobrang matamis!").encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - cost,
                health = (life.health + 12).coerceIn(0L, 100L),
                looks = (life.looks + 5).coerceIn(0L, 100L),
                happiness = (life.happiness + 4).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("+12 Kalusugan • +5 Porma • -₱1,500", true)
        )
    }

    fun ukayGlowUp(life: SavedLife): ActionOutcome {
        val cost = 1_200L
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ₱1,200 para sa ukay-ukay at haircut glow up.", false))
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.CULTURE, "Nag-ukay hunting at nagpagupit sa barbero — bagong porma!").encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - cost,
                looks = (life.looks + 11).coerceIn(0L, 100L),
                happiness = (life.happiness + 6).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("Glow Up! +11 Porma • +6 Saya", true)
        )
    }

    fun buildLegacy(life: SavedLife): LifeLegacy {
        val netWorth = life.netWorthPesos()
        val (ribbonTitle, ribbonSubtitle) = when {
            netWorth >= 5_000_000L -> "Hustler ng Bayan" to "Milyonaryong Pinoy na umangat dahil sa sipag at diskarte!"
            life.workingAbroad -> "Bayani ng Pamilya (OFW)" to "Nagsakripisyo sa abroad para sa kinabukasan ng mga mahal sa buhay."
            life.sariSariLevel >= 3L -> "Sari-Sari Tycoon" to "Pinalago ang tindahan sa kanto hanggang naging haligi ng barangay."
            life.prcLicensed -> "PRC Board Passer" to "Nag-aral nang todo at naglingkod nang marangal bilang lisensyadong propesyonal."
            life.debt56Pesos >= 30_000L -> "Survivor ng 5-6" to "Maraming dumaan na bayarin pero hindi sumuko sa hamon ng buhay."
            life.familyTies >= 85L -> "Certified Breadwinner" to "Pamilya ang laging una — minahal ng buong angkan hanggang dulo."
            else -> "Tunay na Pinoy" to "Namuhay nang may ngiti, tapang, at pag-asa sa ${life.hometown}."
        }

        val highlights = buildList {
            add("Hometown: ${life.hometown}")
            if (life.degree != "NONE") add("Course: ${life.degree}")
            if (life.prcLicensed) add("Passed PRC Board Exam")
            if (life.tesdaCertified) add("TESDA NC II Certified")
            if (life.sariSariLevel > 0L) add("Sari-Sari Store Level ${life.sariSariLevel}")
            if (life.partnerName.isNotBlank()) add("Partner: ${life.partnerName} (${life.childrenCount} anak)")
            add("Final Net Worth: ${formatPesos(netWorth)}")
        }.take(10)

        return LifeLegacy(
            userId = life.userId,
            characterName = life.characterName,
            hometown = life.hometown,
            finalAge = life.age,
            netWorthPesos = netWorth,
            highestCareer = life.careerTitle,
            ribbonTitle = ribbonTitle,
            ribbonSubtitle = ribbonSubtitle,
            causeOfDeath = life.causeOfDeath.ifBlank { "Mapayapang natapos ang makulay na buhay." },
            highlights = highlights
        )
    }

    private fun signed(v: Int): String = if (v > 0) "+$v" else "$v"
}
