package com.example.engine

import com.example.model.DoctorOption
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
import com.example.model.PinoyDiet
import com.example.model.PinoyIllness
import com.example.model.PinoyMilestone
import com.example.model.SavedLife
import com.example.model.SchoolClubType
import com.example.model.SchoolType
import com.example.model.StartingAgeStage
import com.example.model.StatDeltaFeedback
import com.example.model.ValidIdType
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
        // Snapshot the player's choices from the past year BEFORE resetting cooldowns!
        val prevActions = life.extraState().yearlyActions
        val nextYearNum = (life.extraState().calendarYear + 1).coerceAtMost(2200)
        val nextInflation = (life.extraState().inflationTenthsPct + Random.nextInt(-6, 7)).coerceIn(22, 62)
        var extra = life.extraState().copy(
            yearlyActions = emptyMap(),
            calendarYear = nextYearNum,
            inflationTenthsPct = nextInflation
        )

        // 0. Jail sentence countdown
        if (extra.isInJail) {
            val remainingJail = (extra.jailYearsLeft - 1).coerceAtLeast(0)
            extra = extra.copy(jailYearsLeft = remainingJail)
            if (remainingJail == 0) {
                careerTitle = "Bagong Laya (Pili ng Trabaho)"
                happiness += 16
                logs.add(
                    JournalEntry(
                        newAge.toInt(),
                        EventCategory.LIFE,
                        "LAYA KA NA!! Tapos na ang sentensya mo sa kulungan — oras na para sa bagong buhay!"
                    ).encode()
                )
            } else {
                happiness -= 3
                logs.add(
                    JournalEntry(
                        newAge.toInt(),
                        EventCategory.LIFE,
                        "Isang taon ulit sa loob ng selda ($remainingJail taon na lang bago lumaya)."
                    ).encode()
                )
            }
        }

        // Senior Citizen OSCA Milestone at Age 60
        if (newAge == 60L) {
            happiness += 5
            logs.add(
                JournalEntry(
                    newAge.toInt(),
                    EventCategory.CULTURE,
                    "SENIOR CITIZEN KA NA (OSCA ID Unlocked)! May 20% Senior Discount ka na sa pagkain, tubig, doktor, at kwalipikado sa SSS Pension!"
                ).encode()
            )
        }

        // 1. Annual Income, 13th Month Pay (PD 851), Mandatory Payroll Deductions, Investments & Bills Settlement (Age 18+)
        if (newAge >= 18L) {
            val baseAnnualIncome = life.totalMonthlyIncome() * 12L
            val thirteenthMonth = life.estimated13thMonthPay()
            val holidayGastos = life.estimatedHolidayGastos()
            val netThirteenth = life.net13thMonthAfterHolidays()
            val totalAnnualIncome = baseAnnualIncome + thirteenthMonth

            val bills = life.monthlyBills()
            val annualBills = bills.totalPesos * 12L
            val payroll = life.mandatoryPayrollDeductions()

            if (thirteenthMonth > 0L) {
                logs.add(
                    JournalEntry(
                        newAge.toInt(),
                        EventCategory.WORK,
                        "13th Month Pay (PD 851): +${formatPesos(thirteenthMonth)} minus Pasko/Noche Buena/Aguinaldo (-${formatPesos(holidayGastos)}) = Net +${formatPesos(netThirteenth)}!"
                    ).encode()
                )
            }

            // Auto-enroll formal PH employees in SSS, PhilHealth & Pag-IBIG
            if (life.isFormalPhilippineEmployee()) {
                val govIds = setOf(ValidIdType.SSS, ValidIdType.PHILHEALTH, ValidIdType.PAGIBIG)
                if (!extra.ownedIds.containsAll(govIds)) {
                    extra = extra.copy(ownedIds = extra.ownedIds + govIds)
                }
            }

            // Pag-IBIG MP2 (Realistic 6.5% - 7.5% annual tax-free dividend) & Digital Bank (4.5%)
            if (extra.mp2BalancePesos > 0L) {
                val mp2RateTenths = Random.nextInt(65, 76)
                val mp2Rate = mp2RateTenths / 1000.0
                val dividend = (extra.mp2BalancePesos * mp2Rate).toLong().coerceAtLeast(1L)
                extra = extra.copy(mp2BalancePesos = extra.mp2BalancePesos + dividend)
                logs.add(
                    JournalEntry(
                        newAge.toInt(),
                        EventCategory.BILLS,
                        "Pag-IBIG MP2 Dividend (${mp2RateTenths / 10.0}% tax-free): +${formatPesos(dividend)}! Total MP2: ${formatPesos(extra.mp2BalancePesos)}."
                    ).encode()
                )
            }
            if (extra.digitalBankPesos > 0L) {
                val interest = (extra.digitalBankPesos * 0.045).toLong().coerceAtLeast(1L)
                extra = extra.copy(digitalBankPesos = extra.digitalBankPesos + interest)
            }

            // Tuition if currently in college
            val tuition = if (!extra.isInJail && edu == EducationLevel.COLLEGE) life.school().yearlyTuitionPesos else 0L

            val totalAnnualOutflow = annualBills + tuition + holidayGastos
            val netYearCash = totalAnnualIncome - totalAnnualOutflow
            cash += netYearCash

            if (totalAnnualIncome > 0L || totalAnnualOutflow > 0L) {
                val netLabel = formatPesos(netYearCash, showPlus = true)
                val dedSummary = if (payroll.totalPesos > 0L) {
                    " (kasama ang SSS/PhilHealth/Pag-IBIG/Tax: ${formatPesos(payroll.totalPesos * 12L)}/yr)"
                } else ""
                logs.add(
                    JournalEntry(
                        newAge.toInt(),
                        EventCategory.BILLS,
                        "Taunang budget ($nextYearNum, CPI ${extra.inflationPercent}%): Kita ${formatPesos(totalAnnualIncome)} vs Bayarin & Gastos ${formatPesos(totalAnnualOutflow)}$dedSummary = Net $netLabel."
                    ).encode()
                )
            }

            // Legitimate SSS/Pag-IBIG/Bank Salary Loan (10% APR) settlement
            if (extra.bankLoanPesos > 0L) {
                val paidBank = (bills.bankLoanMonthlyPesos * 12L).coerceAtMost(extra.bankLoanPesos)
                var remainingBank = (extra.bankLoanPesos - paidBank).coerceAtLeast(0L)
                if (remainingBank > 0L) {
                    remainingBank += (remainingBank * 0.10).toLong()
                    extra = extra.copy(bankLoanPesos = remainingBank)
                } else {
                    extra = extra.copy(bankLoanPesos = 0L, creditScore = (extra.creditScore + 28).coerceIn(300, 850))
                    happiness += 5
                    logs.add(
                        JournalEntry(
                            newAge.toInt(),
                            EventCategory.BILLS,
                            "Fully paid na ang SSS/Bank Salary Loan mo! Tumaas ang Philippine Credit Score mo (+28)!"
                        ).encode()
                    )
                }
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

            // Dynamic Philippine Credit Score adjustment
            var csDelta = 0
            if (unpaidBills == 0L && !powerCut && debt56 == 0L) csDelta += 10
            if (extra.ownedIds.size >= 3) csDelta += 4
            if (extra.mp2BalancePesos + extra.digitalBankPesos >= 50_000L) csDelta += 4
            if (unpaidBills > 0L || powerCut) csDelta -= 30
            if (debt56 > 0L) csDelta -= 18
            if (extra.hasCriminalRecord) csDelta -= 12
            extra = extra.copy(creditScore = (extra.creditScore + csDelta).coerceIn(300, 850))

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
            if (life.workingAbroad && !extra.isInJail) {
                happiness -= 3 // homesickness
                familyTies += 2
                val newAbroadYears = extra.yearsAbroad + 1
                extra = extra.copy(yearsAbroad = newAbroadYears)
                if (newAbroadYears == 5 && !extra.hasDualCitizenship) {
                    logs.add(
                        JournalEntry(
                            newAge.toInt(),
                            EventCategory.WORK,
                            "5 TAON KA NANG OFW ABROAD! Pwede ka nang mag-apply ng PR / Dual Citizenship sa Diskarte tab!"
                        ).encode()
                    )
                }
            }
            if (monthlySalary > 0L) {
                careerYears += 1L
                // Realistic biennial merit increase capped at 3x base career salary
                if (careerYears % 2L == 0L) {
                    val baseSal = PinoyCatalog.careerById(careerId)?.monthlySalaryPesos ?: monthlySalary
                    val maxSalary = (baseSal * 3L).coerceAtLeast(monthlySalary)
                    val raise = (monthlySalary * 0.05).toLong().coerceIn(800L, 12_000L)
                    monthlySalary = (monthlySalary + raise).coerceAtMost(maxSalary)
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

        // Real Estate Appreciation, Pet Aging & School Club Growth
        if (extra.properties.isNotEmpty()) {
            extra = extra.copy(
                properties = extra.properties.map { it.copy(yearsHeld = (it.yearsHeld + 1).coerceAtMost(60)) }
            )
        }
        extra.pet?.let { pet ->
            val nextPetAge = pet.age + 1
            if (nextPetAge >= 13 && Random.nextInt(100) < 35) {
                extra = extra.copy(pet = null)
                happiness -= 12
                logs.add(
                    JournalEntry(
                        newAge.toInt(),
                        EventCategory.FAMILY,
                        "Paalam, ${pet.name} (${pet.type.label}, Edad $nextPetAge)... Mapayapang tumawid sa Rainbow Bridge. Salamat sa lahat ng saya."
                    ).encode()
                )
            } else {
                val updatedPet = pet.copy(
                    age = nextPetAge,
                    happiness = (pet.happiness - 6).coerceIn(10, 100),
                    health = (pet.health - 5).coerceIn(15, 100)
                )
                extra = extra.copy(pet = updatedPet)
                if (updatedPet.happiness >= 60) {
                    happiness += 3
                }
            }
        }
        if (extra.schoolClub != SchoolClubType.NONE && newAge in 12L..22L && !extra.isInJail) {
            extra = extra.copy(clubYears = extra.clubYears + 1)
            when (extra.schoolClub) {
                SchoolClubType.BASKETBALL_VARSITY -> {
                    health += 4
                    looks += 3
                }
                SchoolClubType.ESPORTS_TEAM -> {
                    smarts += 3
                    happiness += 4
                }
                SchoolClubType.BAND_THEATER -> {
                    looks += 4
                    happiness += 3
                }
                SchoolClubType.STUDENT_COUNCIL -> {
                    smarts += 4
                    familyTies += 3
                }
                SchoolClubType.NONE -> Unit
            }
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
                    if (careerId == "STUDENT" || careerId == "UNEMPLOYED" || monthlySalary <= 0L) {
                        careerId = "UNEMPLOYED"
                        careerTitle = "Fresh Graduate (${life.degree})"
                    }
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

        // 3. Relationships Aging & Connected Choice-Driven Stat Simulation!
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

        val didGym = (prevActions["gym"] ?: 0) > 0
        val didDoc = (prevActions["doc"] ?: 0) > 0
        val didTravel = (prevActions["travel"] ?: 0) > 0
        val didSelfCare = didGym || didDoc || didTravel
        val didBonding = (prevActions["fam_bond"] ?: 0) > 0 ||
            (prevActions["fiesta"] ?: 0) > 0 ||
            didTravel ||
            prevActions.keys.any { it.startsWith("r_") }
        val didLearn = (prevActions["study"] ?: 0) > 0 || edu == EducationLevel.COLLEGE || newAge < 18L
        val didGroom = (prevActions["ukay"] ?: 0) > 0 || didGym
        val hustleCount = (prevActions["raise"] ?: 0) + (prevActions["live"] ?: 0) + (prevActions["vlog"] ?: 0) + (prevActions["crime"] ?: 0)
        val activeIncomeStreams = (if (monthlySalary > 0L) 1 else 0) +
            (if (life.sariSariLevel > 0L) 1 else 0) +
            (if (extra.extraNegosyo != com.example.model.ExtraNegosyoType.NONE) 1 else 0) +
            extra.properties.size.coerceAtMost(3)
        val isWealthy = life.netWorthPesos() >= 2_000_000L || monthlySalary >= 120_000L
        val isHighStressJob = careerId.startsWith("BPO") || careerId == "DELIVERY_RIDER" || careerId == "FAST_FOOD" || extra.isInJail
        val hasCarComfort = !extra.isInJail && (extra.vehicle == com.example.model.VehicleTier.USED_SEDAN || extra.vehicle == com.example.model.VehicleTier.SUV)

        val lifestyleNotes = mutableListOf<String>()

        when {
            newAge < 18L -> {
                health += Random.nextInt(-3, 3)
                happiness += Random.nextInt(-4, 4)
                looks += Random.nextInt(-3, 3)
                smarts += if ((prevActions["study"] ?: 0) > 0) Random.nextInt(2, 5) else Random.nextInt(-2, 2)
            }
            else -> {
                // A. Health: reflects self-care, work stress, wealth lifestyle, and natural aging
                val ageWear = when {
                    newAge >= 75L -> Random.nextInt(8, 13)
                    newAge >= 60L -> Random.nextInt(6, 10)
                    newAge >= 45L -> Random.nextInt(4, 7)
                    newAge >= 30L -> Random.nextInt(3, 6)
                    else -> Random.nextInt(1, 4)
                }
                val sedentaryToll = if (!didSelfCare) Random.nextInt(3, 6) else 0
                val jobToll = if (isHighStressJob) Random.nextInt(3, 5) else if (monthlySalary > 0L) 1 else 0
                val wealthHealthToll = if (isWealthy && !didGym && !didDoc) Random.nextInt(2, 5) else 0
                val comfortRelief = if (hasCarComfort) 1 else 0
                health -= (ageWear + sedentaryToll + jobToll + wealthHealthToll - comfortRelief).coerceAtLeast(1)

                if (!didSelfCare && newAge >= 22L) {
                    lifestyleNotes.add("walang gym/check-up")
                }

                // B. Happiness: Money does NOT buy happiness! Wealth pressure, burnout, & neglect hurt Saya
                happiness -= Random.nextInt(3, 6) // natural adulting fatigue
                if (isWealthy) {
                    // Golden handcuffs: managing assets, taxes, fake friends & relatives asking balato
                    val tycoonStress = if (didTravel || didBonding) Random.nextInt(1, 3) else Random.nextInt(4, 8)
                    happiness -= tycoonStress
                    if (!didTravel && !didBonding) {
                        lifestyleNotes.add("mayaman pero puro stress at kulang sa pahinga")
                    }
                }
                if (activeIncomeStreams >= 3 || hustleCount >= 3) {
                    happiness -= Random.nextInt(3, 6)
                    health -= Random.nextInt(2, 4)
                    lifestyleNotes.add("sobrang busy sa trabaho/negosyo")
                }
                val isUnemployedNoIncome = !extra.isInJail && newAge >= 22L && activeIncomeStreams == 0 && edu != EducationLevel.COLLEGE
                if (isUnemployedNoIncome) {
                    happiness -= 6
                    lifestyleNotes.add("walang trabaho/kita")
                }
                if (debt56 > 0L || unpaidBills > 0L || powerCut) {
                    happiness -= 5
                    health -= 3
                    lifestyleNotes.add("stress sa utang/bayarin")
                }
                if (didTravel) {
                    happiness += 3
                }

                // C. Family Ties: Presence > Money! Neglecting bonding drains Pamilya & Saya even if rich
                if (!didBonding) {
                    familyTies -= Random.nextInt(5, 9)
                    happiness -= Random.nextInt(3, 6)
                    lifestyleNotes.add("kulang sa bonding sa pamilya/partner")
                } else {
                    familyTies += Random.nextInt(1, 3)
                    happiness += 2
                }

                // D. Smarts: Mental sharpness decays when you don't study or read
                if (newAge >= 22L && !didLearn) {
                    val skilledJob = careerId in setOf("SOFTWARE_DEV", "PRC_PRO", "CORP_ANALYST", "BPO_TL", "SENATOR", "CITY_MAYOR")
                    smarts -= if (skilledJob) Random.nextInt(1, 4) else Random.nextInt(3, 6)
                }

                // E. Looks: Natural grooming & aging drift unless maintaining Porma
                val looksDrift = if (!didGroom) Random.nextInt(4, 8) else Random.nextInt(1, 3)
                val ageLooksDrift = if (newAge >= 40L) Random.nextInt(1, 4) else 0
                val vehicleBoost = if (!extra.isInJail && extra.vehicle.looksPerYear > 0) 1 else 0
                looks = looks - looksDrift - ageLooksDrift + vehicleBoost + (if (didGym) 2 else 0)

                // E2. Filipino Diet & Nutrition Effect
                health += extra.diet.healthPerYear
                happiness += extra.diet.happinessPerYear
                looks += extra.diet.looksPerYear
                if (extra.diet == PinoyDiet.TIPID_CANTON) {
                    lifestyleNotes.add("puro instant/tipid diet")
                } else if (extra.diet == PinoyDiet.SOSYAL_GRABFOOD) {
                    lifestyleNotes.add("maalat/matamis na food delivery")
                }

                // E3. Active Philippine Illness Drain OR New Diagnosis Risk
                if (extra.hasActiveIllness) {
                    health -= extra.activeIllness.healthDrainPerYear
                    happiness -= extra.activeIllness.happinessDrainPerYear
                    lifestyleNotes.add("may ${extra.activeIllness.label}")
                    logs.add(
                        JournalEntry(
                            newAge.toInt(),
                            EventCategory.LIFE,
                            "May ${extra.activeIllness.label} ka pa rin (-${extra.activeIllness.healthDrainPerYear} Health, -${extra.activeIllness.happinessDrainPerYear} Saya). Magpatingin sa Doktor!"
                        ).encode()
                    )
                } else if (!extra.isInJail) {
                    val illnessRoll = Random.nextInt(100)
                    val newlySick: PinoyIllness? = when {
                        health < 55 && illnessRoll < 22 -> if (Random.nextBoolean()) PinoyIllness.DENGUE else PinoyIllness.TRANGKASO
                        (newAge >= 42L || extra.diet == PinoyDiet.SOSYAL_GRABFOOD || extra.diet == PinoyDiet.TIPID_CANTON) && !didGym && illnessRoll < 14 ->
                            if (Random.nextBoolean()) PinoyIllness.HYPERTENSION else PinoyIllness.DIABETES
                        (activeIncomeStreams >= 3 || (isWealthy && !didBonding && !didTravel)) && illnessRoll < 15 ->
                            PinoyIllness.BURNOUT_ANXIETY
                        extra.vehicle == com.example.model.VehicleTier.COMMUTE && life.hometown in setOf("Metro Manila", "Quezon City", "Makati / BGC") && illnessRoll < 9 ->
                            PinoyIllness.ASTHMA
                        else -> null
                    }
                    if (newlySick != null) {
                        extra = extra.copy(activeIllness = newlySick)
                        health -= 5
                        happiness -= 5
                        lifestyleNotes.add("dinapuan ng ${newlySick.label}")
                        logs.add(
                            JournalEntry(
                                newAge.toInt(),
                                EventCategory.LIFE,
                                "SAKIT ALERT: Na-diagnose ka ng ${newlySick.label}! ${newlySick.description}"
                            ).encode()
                        )
                    }
                }

                // E4. Realistic PH Weather (Typhoon Habagat / El Niño Heatwave)
                if (!extra.isInJail && Random.nextInt(100) < 16) {
                    if (Random.nextBoolean()) {
                        val damage = if (life.housing() == HousingTier.BEDSPACE || life.housing() == HousingTier.PARENTS_HOUSE) 2_000L else 6_500L
                        cash = (cash - damage).coerceAtLeast(0L)
                        happiness -= 3
                        logs.add(
                            JournalEntry(
                                newAge.toInt(),
                                EventCategory.CULTURE,
                                "Malakas na Super Typhoon / Habagat sa ${life.hometown}! Emergency groceries at repair: -${formatPesos(damage)}."
                            ).encode()
                        )
                    } else {
                        val extraElectric = if (life.electric() == ElectricTier.FULL_AIRCON) 3_500L else 1_200L
                        cash = (cash - extraElectric).coerceAtLeast(0L)
                        health -= 2
                        logs.add(
                            JournalEntry(
                                newAge.toInt(),
                                EventCategory.CULTURE,
                                "Matinding El Niño heat index (43°C) sa Pilipinas! Dagdag bayad sa kuryente at tubig: -${formatPesos(extraElectric)}."
                            ).encode()
                        )
                    }
                }

                // F. Cross-Stat Interconnection (Every stat affects the others realistically!)
                if (health < 55) {
                    happiness -= 5
                    looks -= 4
                    lifestyleNotes.add("mahina ang katawan kaya apektado ang saya")
                }
                if (happiness < 45) {
                    health -= 4
                    smarts -= 3
                }
                if (familyTies < 50) {
                    happiness -= 5
                }
                if (looks < 40) {
                    happiness -= 2
                }
                if (extra.hasCriminalRecord && !extra.isInJail) {
                    happiness -= 2
                    familyTies -= 2
                }
            }
        }

        // Clamp stats
        health = health.coerceIn(0, 100)
        happiness = happiness.coerceIn(0, 100)
        smarts = smarts.coerceIn(0, 100)
        looks = looks.coerceIn(0, 100)
        familyTies = familyTies.coerceIn(0, 100)

        // Log a clear cause-and-effect lifestyle reflection so the player sees WHY stats moved!
        val dHealthPre = health - life.health.toInt()
        val dHappyPre = happiness - life.happiness.toInt()
        val dSmartsPre = smarts - life.smarts.toInt()
        val dLooksPre = looks - life.looks.toInt()
        val dFamilyPre = familyTies - life.familyTies.toInt()
        if (newAge >= 18L && (lifestyleNotes.isNotEmpty() || dHealthPre <= -4 || dHappyPre <= -4)) {
            val reasons = if (lifestyleNotes.isNotEmpty()) {
                lifestyleNotes.take(2).joinToString(" at ")
            } else {
                "normal na pagod at edad"
            }
            val deltaList = buildList {
                if (dHealthPre != 0) add("Health ${signed(dHealthPre)}")
                if (dHappyPre != 0) add("Saya ${signed(dHappyPre)}")
                if (dSmartsPre != 0) add("Talino ${signed(dSmartsPre)}")
                if (dLooksPre != 0) add("Porma ${signed(dLooksPre)}")
                if (dFamilyPre != 0) add("Pamilya ${signed(dFamilyPre)}")
            }.joinToString(", ")
            logs.add(
                JournalEntry(
                    newAge.toInt(),
                    EventCategory.LIFE,
                    "Kalagayan ngayong taon ($reasons): $deltaList."
                ).encode()
            )
        }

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

        val rawUpdated = life.copy(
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
            journalEntries = life.withJournalAndRelationships(logs, relYear.people, extra)
        )
        val (updated, unlockedBadges) = PinoyWorldEngine.syncMilestones(rawUpdated)

        val shouldAiTwist = alive && newAge >= 10L && (newAge % 3L == 0L)
        val handcraftedEvent = if (alive && !shouldAiTwist) {
            PinoyEventDeck.pickContextualEvent(updated)
        } else {
            null
        }

        val dHealth = (updated.health - life.health).toInt()
        val dHappy = (updated.happiness - life.happiness).toInt()
        val dSmarts = (updated.smarts - life.smarts).toInt()
        val dLooks = (updated.looks - life.looks).toInt()
        val dFamily = (updated.familyTies - life.familyTies).toInt()
        val statSummary = buildList {
            if (dHealth != 0) add("Health ${signed(dHealth)}")
            if (dHappy != 0) add("Saya ${signed(dHappy)}")
            if (dSmarts != 0) add("Talino ${signed(dSmarts)}")
            if (dLooks != 0) add("Porma ${signed(dLooks)}")
            if (dFamily != 0) add("Pamilya ${signed(dFamily)}")
        }.take(4).joinToString(", ")

        val badgeNote = unlockedBadges.firstOrNull()?.let { " • Medalya: ${it.title}!" } ?: ""
        val statPart = if (statSummary.isNotBlank()) " • $statSummary" else ""
        val fbText = if (!alive) {
            "Paalam, ${life.characterName} (Edad $newAge)"
        } else {
            "Edad $newAge$statPart$badgeNote"
        }

        return YearAdvanceOutcome(
            updatedLife = updated,
            triggeredEvent = handcraftedEvent,
            shouldRequestAiTwist = shouldAiTwist,
            feedback = StatDeltaFeedback(fbText, alive && dHealth >= -6 && dHappy >= -6)
        )
    }

    fun applyChoice(life: SavedLife, event: LifeEvent, choice: EventChoice): ActionOutcome {
        // Interconnected ripple effects on choices too (severe health/family/stress hits ripple across stats!)
        val rippleHealth = if (choice.happinessDelta <= -10) -2 else 0
        val rippleHappy = (if (choice.healthDelta <= -8) -2 else 0) + (if (choice.familyDelta <= -10) -3 else 0)
        val rippleLooks = if (choice.healthDelta <= -10) -2 else 0

        val effHealth = choice.healthDelta + rippleHealth
        val effHappy = choice.happinessDelta + rippleHappy
        val effLooks = choice.looksDelta + rippleLooks

        val newCash = (life.cashPesos + choice.cashDeltaPesos).coerceIn(-50_000_000L, 999_999_999L)
        val newDebt = (life.debt56Pesos + choice.debtDeltaPesos).coerceIn(0L, 99_999_999L)
        val newHealth = (life.health + effHealth).coerceIn(0L, 100L)
        val newHappiness = (life.happiness + effHappy).coerceIn(0L, 100L)
        val newSmarts = (life.smarts + choice.smartsDelta).coerceIn(0L, 100L)
        val newLooks = (life.looks + effLooks).coerceIn(0L, 100L)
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
        val extra = life.extraState()
        val hasPagIbig = ValidIdType.PAGIBIG in extra.ownedIds
        val ownHouseDown = if (hasPagIbig) 100_000L else 150_000L
        if (tier == HousingTier.OWN_HOUSE && life.cashPesos < ownHouseDown && life.housing() != HousingTier.OWN_HOUSE) {
            return ActionOutcome(
                life,
                StatDeltaFeedback("Kailangan ng ${formatPesos(ownHouseDown)} downpayment para sa Pag-IBIG house!", false)
            )
        }
        val downpayment = if (tier == HousingTier.OWN_HOUSE && life.housing() != HousingTier.OWN_HOUSE) ownHouseDown else 0L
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
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Sa jail library ka mag-aral habang nakakulong!", false))
        if (extra.remainingUses("study", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Brain-overload na! Max 2x review/aral kada taon — mag-+1 Taon muna!", false))
        }
        val gain = Random.nextInt(4, 9)
        val log = JournalEntry(life.age.toInt(), EventCategory.SCHOOL, "Nag-aral nang mabuti at nag-review sa library (+$gain Talino).").encode()
        return ActionOutcome(
            life.copy(
                smarts = (life.smarts + gain).coerceIn(0L, 100L),
                happiness = (life.happiness - 2).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(extra.withActionUsed("study"), log)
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

    fun resolveStateUniversityExam(
        life: SavedLife,
        degree: DegreeOption,
        score: Int,
        total: Int,
        passed: Boolean
    ): ActionOutcome {
        if (life.age < 18L) {
            return ActionOutcome(life, StatDeltaFeedback("Tapusin muna ang High School (edad 18)!", false))
        }
        if (!passed) {
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.SCHOOL,
                "Hindi ka nakapasa sa State University Entrance Exam para sa ${degree.name} ($score/$total). Mag-review ulit o subukan ang Private College / TESDA!"
            ).encode()
            return ActionOutcome(
                life.copy(
                    happiness = (life.happiness - 4).coerceIn(0L, 100L),
                    smarts = (life.smarts + 1).coerceIn(0L, 100L),
                    journalEntries = life.appendJournal(log)
                ),
                StatDeltaFeedback("Hindi natanggap sa State U ($score/$total) • Subukan ulit!", false)
            )
        }
        val fee = if (life.cashPesos >= 1_500L) 1_500L else 0L
        val perfectBonus = if (score == total) 4 else 0
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.SCHOOL,
            if (score == total) "PERFECT SCORE ($score/$total) SA STATE U EXAM!! Iskolar ng Bayan ka na sa kursong ${degree.name}!"
            else "PASADO SA STATE U EXAM ($score/$total)!! Iskolar ng Bayan ka na sa kursong ${degree.name}!"
        ).encode()
        return ActionOutcome(
            life.copy(
                educationLevel = EducationLevel.COLLEGE.name,
                schoolType = SchoolType.STATE_U.name,
                degree = degree.name,
                careerId = "STUDENT",
                careerTitle = "College Student (${degree.name})",
                monthlySalaryPesos = 0L,
                cashPesos = (life.cashPesos - fee).coerceAtLeast(0L),
                smarts = (life.smarts + 8 + perfectBonus).coerceIn(0L, 100L),
                happiness = (life.happiness + 12 + perfectBonus).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("Accepted sa State U ($score/$total)! Iskolar ng Bayan!", true)
        )
    }

    fun resolveTesdaAssessment(
        life: SavedLife,
        score: Int,
        total: Int,
        passed: Boolean
    ): ActionOutcome {
        if (life.tesdaCertified) {
            return ActionOutcome(life, StatDeltaFeedback("May TESDA NC II Certificate ka na!", true))
        }
        if (!passed) {
            val retakeFee = 1_000L.coerceAtMost(life.cashPesos.coerceAtLeast(0L))
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.SCHOOL,
                "Hindi ka nakapasa sa TESDA NC II Practical Assessment ($score/$total). Practice pa at mag-retake!"
            ).encode()
            return ActionOutcome(
                life.copy(
                    cashPesos = life.cashPesos - retakeFee,
                    smarts = (life.smarts + 2).coerceIn(0L, 100L),
                    happiness = (life.happiness - 3).coerceIn(0L, 100L),
                    journalEntries = life.appendJournal(log)
                ),
                StatDeltaFeedback("Bagsak sa TESDA Assessment ($score/$total) • Subok ulit!", false)
            )
        }
        val cost = 3_500L
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ₱3,500 para sa TESDA NC II assessment at tools.", false))
        }
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.SCHOOL,
            "PASADO SA TESDA NC II ASSESSMENT ($score/$total)! Pwede ka na sa skilled local jobs o OFW!"
        ).encode()
        return ActionOutcome(
            life.copy(
                tesdaCertified = true,
                educationLevel = if (life.education() == EducationLevel.HIGH_SCHOOL) EducationLevel.TESDA.name else life.educationLevel,
                cashPesos = life.cashPesos - cost,
                smarts = (life.smarts + 6).coerceIn(0L, 100L),
                happiness = (life.happiness + 8).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback("TESDA NC II Certified ($score/$total)! +6 Talino", true)
        )
    }

    fun resolvePrcBoardExam(
        life: SavedLife,
        score: Int,
        total: Int,
        passed: Boolean
    ): ActionOutcome {
        if (life.prcLicensed) {
            return ActionOutcome(life, StatDeltaFeedback("PRC Licensed ka na, lods!", true))
        }
        if (life.education() != EducationLevel.GRADUATE) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan College Graduate bago mag-PRC Board Exam!", false))
        }
        if (!PinoyCatalog.degreeHasPrcBoard(life.degree)) {
            return ActionOutcome(life, StatDeltaFeedback("Walang PRC Board Exam ang kursong ${life.degree} sa Pilipinas!", false))
        }
        val reviewCost = 15_000L
        if (life.cashPesos < reviewCost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ₱15,000 para sa PRC Review Center at exam fee.", false))
        }
        val perfectBonus = if (passed && score == total) 4 else 0
        val logText = if (passed) {
            if (score == total) "PRC BOARD TOPNOTCHER VIBES ($score/$total)!! Lisensyadong ${life.degree} ka na!"
            else "PASADO SA PRC BOARD EXAM ($score/$total)! May lisensya ka na sa ${life.degree}!"
        } else {
            "Hindi ka nakapasa sa PRC Board Exam ($score/$total). Review ulit at laban sa susunod na exam!"
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.SCHOOL, logText).encode()
        return ActionOutcome(
            life.copy(
                prcLicensed = passed,
                cashPesos = life.cashPesos - reviewCost,
                smarts = (life.smarts + if (passed) 8 + perfectBonus else 3).coerceIn(0L, 100L),
                happiness = (life.happiness + if (passed) 18 + perfectBonus else -8).coerceIn(0L, 100L),
                familyTies = (life.familyTies + if (passed) 14 else 2).coerceIn(0L, 100L),
                journalEntries = life.appendJournal(log)
            ),
            StatDeltaFeedback(
                if (passed) "PRC BOARD PASSER ($score/$total)! +18 Saya" else "Bagsak sa PRC Exam ($score/$total) • Review ulit!",
                passed
            )
        )
    }

    fun resolveJobInterview(
        life: SavedLife,
        career: CareerOption,
        score: Int,
        total: Int,
        passed: Boolean
    ): ActionOutcome {
        val blocker = PinoyCatalog.eligibilityMessage(life, career)
        if (blocker != null) {
            return ActionOutcome(life, StatDeltaFeedback(blocker, false))
        }
        if (!passed) {
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.WORK,
                "Hindi ka natanggap sa job interview para sa ${career.title} ($score/$total). Practice pa at mag-apply ulit!"
            ).encode()
            return ActionOutcome(
                life.copy(
                    happiness = (life.happiness - 4).coerceIn(0L, 100L),
                    journalEntries = life.appendJournal(log)
                ),
                StatDeltaFeedback("Rejected sa Interview ($score/$total) • Subok ulit!", false)
            )
        }
        val newCash = life.cashPesos - career.placementCostPesos
        val hiredBase = life.copy(
            careerId = career.id,
            careerTitle = career.title,
            monthlySalaryPesos = career.monthlySalaryPesos,
            careerYears = 0L,
            workingAbroad = career.isOfw,
            cashPesos = newCash,
            happiness = (life.happiness + 9).coerceIn(0L, 100L)
        )
        val extra = hiredBase.extraState()
        val updatedExtra = if (hiredBase.isFormalPhilippineEmployee()) {
            extra.copy(ownedIds = extra.ownedIds + setOf(ValidIdType.SSS, ValidIdType.PHILHEALTH, ValidIdType.PAGIBIG))
        } else {
            extra
        }
        val payrollNote = if (hiredBase.isFormalPhilippineEmployee()) {
            val ded = hiredBase.mandatoryPayrollDeductions()
            " (Auto-enrolled sa SSS, PhilHealth & Pag-IBIG — mandatory deduction: ${formatPesos(ded.totalPesos)}/mo)"
        } else ""
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.WORK,
            "PASADO SA INTERVIEW ($score/$total)! Na-hire ka bilang ${career.title} (${formatPesos(career.monthlySalaryPesos)}/mo)!$payrollNote"
        ).encode()
        return ActionOutcome(
            hiredBase.copy(journalEntries = hiredBase.withExtraState(updatedExtra, log)),
            StatDeltaFeedback("Hired ($score/$total): ${career.title}! ${formatPesos(career.monthlySalaryPesos)}/mo", true)
        )
    }

    fun takePrcBoardExam(life: SavedLife): ActionOutcome {
        if (!PinoyCatalog.degreeHasPrcBoard(life.degree)) {
            return ActionOutcome(life, StatDeltaFeedback("Walang PRC Board Exam ang kursong ${life.degree} sa Pilipinas!", false))
        }
        val passChance = (life.smarts.toInt() + 10).coerceIn(30, 96)
        val passed = Random.nextInt(100) < passChance
        return resolvePrcBoardExam(life, if (passed) 2 else 1, 3, passed)
    }

    fun applyForCareer(life: SavedLife, career: CareerOption): ActionOutcome {
        val blocker = PinoyCatalog.eligibilityMessage(life, career)
        if (blocker != null) {
            return ActionOutcome(life, StatDeltaFeedback(blocker, false))
        }
        val newCash = life.cashPesos - career.placementCostPesos
        val hiredBase = life.copy(
            careerId = career.id,
            careerTitle = career.title,
            monthlySalaryPesos = career.monthlySalaryPesos,
            careerYears = 0L,
            workingAbroad = career.isOfw,
            cashPesos = newCash,
            happiness = (life.happiness + 8).coerceIn(0L, 100L)
        )
        val extra = hiredBase.extraState()
        val updatedExtra = if (hiredBase.isFormalPhilippineEmployee()) {
            extra.copy(ownedIds = extra.ownedIds + setOf(ValidIdType.SSS, ValidIdType.PHILHEALTH, ValidIdType.PAGIBIG))
        } else {
            extra
        }
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.WORK,
            "Na-hire ka bilang ${career.title} (${formatPesos(career.monthlySalaryPesos)}/mo)!"
        ).encode()
        return ActionOutcome(
            hiredBase.copy(journalEntries = hiredBase.withExtraState(updatedExtra, log)),
            StatDeltaFeedback("Hired: ${career.title}! ${formatPesos(career.monthlySalaryPesos)}/mo", true)
        )
    }

    fun workHarderAndAskRaise(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) {
            return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        }
        if (life.monthlySalaryPesos <= 0L) {
            return ActionOutcome(life, StatDeltaFeedback("Mag-apply muna sa trabaho sa Job Board!", false))
        }
        if (extra.remainingUses("raise", 1) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("1x lang kada taon ang annual appraisal/raise request — mag-+1 Taon muna!", false))
        }
        val baseSal = PinoyCatalog.careerById(life.careerId)?.monthlySalaryPesos ?: life.monthlySalaryPesos
        val maxSalary = (baseSal * 3L).coerceAtLeast(life.monthlySalaryPesos)
        val atCap = life.monthlySalaryPesos >= maxSalary
        val promoted = !atCap && Random.nextInt(100) < (38 + life.smarts.toInt() / 3)
        val pct = Random.nextDouble(0.06, 0.11)
        val rawRaise = if (promoted) (life.monthlySalaryPesos * pct).toLong().coerceIn(1_000L, 15_000L) else 0L
        val finalSalary = (life.monthlySalaryPesos + rawRaise).coerceAtMost(maxSalary)
        val actualRaise = (finalSalary - life.monthlySalaryPesos).coerceAtLeast(0L)
        val nextExtra = extra.withActionUsed("raise")
        val logText = when {
            actualRaise > 0L -> "Annual Appraisal: Na-promote at may salary increase! +${formatPesos(actualRaise)}/mo sa sahod mo!"
            atCap -> "Top pay band ka na sa posisyong ito (${formatPesos(life.monthlySalaryPesos)}/mo)! Mag-apply sa mas mataas na career sa Job Board!"
            else -> "Nag-overtime ka buong buwan — nakita ni Boss ang sipag pero next year pa ang salary review."
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.WORK, logText).encode()
        return ActionOutcome(
            life.copy(
                monthlySalaryPesos = finalSalary,
                health = (life.health - 5).coerceIn(0L, 100L),
                happiness = (life.happiness + if (actualRaise > 0L) 8 else -2).coerceIn(0L, 100L),
                smarts = (life.smarts + 2).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(nextExtra, log)
            ),
            StatDeltaFeedback(
                when {
                    actualRaise > 0L -> "Annual Raise: +${formatPesos(actualRaise)}/mo! (-5 Health)"
                    atCap -> "Max salary band na! Lipat ng mas mataas na career!"
                    else -> "Walang raise ngayong taon (-5 Health, +2 Talino)"
                },
                actualRaise > 0L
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
            1 -> 20_000L
            2 -> 40_000L
            3 -> 75_000L
            4 -> 125_000L
            else -> 200_000L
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
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Hintayin ang Araw ng Dalaw sa kulungan!", false))
        if (extra.remainingUses("fam_bond", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("2x family bonding na ngayong taon — mag-+1 Taon muna!", false))
        }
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
            extraLogs = listOf(log),
            extraOverride = extra.withActionUsed("fam_bond")
        )
        return ActionOutcome(
            boosted,
            StatDeltaFeedback("+8 Pamilya (All) • +7 Saya", true)
        )
    }

    fun sendExtraPadala(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (extra.remainingUses("padala", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("2x extra padala na ngayong taon — mag-+1 Taon muna!", false))
        }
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
            extraLogs = listOf(log),
            extraOverride = extra.withActionUsed("padala")
        )
        return ActionOutcome(
            boosted,
            StatDeltaFeedback("-₱5,000 • +12 Pamilya • +6 Saya", true)
        )
    }

    fun hostBarangayFiesta(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (extra.remainingUses("fiesta", 1) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Tapos na ang Barangay Fiesta ngayong taon (1/1) — next year ulit!", false))
        }
        val cost = 25_000L
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ₱25,000 pang-whole lechon, handaan at videoke sa Fiesta!", false))
        }
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.CULTURE,
            "Nagpahanda ka ng whole lechon at videoke sa Barangay Fiesta (₱25,000)! Buong angkan at barkada busog!"
        ).encode()
        val boosted = PinoyRelationshipEngine.boostAllRelationships(
            life = life.copy(
                cashPesos = life.cashPesos - cost,
                familyTies = (life.familyTies + 15).coerceIn(0L, 100L),
                happiness = (life.happiness + 14).coerceIn(0L, 100L)
            ),
            familyBoost = 12,
            friendBoost = 12,
            extraLogs = listOf(log),
            extraOverride = extra.withActionUsed("fiesta")
        )
        return ActionOutcome(
            boosted,
            StatDeltaFeedback("Fiesta Hit! -₱25,000 • +15 Pamilya • +14 Saya", true)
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
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (life.age < 16L) {
            return ActionOutcome(life, StatDeltaFeedback("Edad 16+ para mag-live selling!", false))
        }
        if (extra.remainingUses("live", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Sold out na ang stocks mo ngayong taon (2/2) — mag-+1 Taon muna!", false))
        }
        val wifiBoost = if (life.wifi() == WifiTier.FIBER_PLAN) 1.35 else 1.0
        val viral = Random.nextInt(100) < (22 + life.looks.toInt() / 4)
        val profit = ((if (viral) Random.nextInt(5_000, 14_000) else Random.nextInt(1_200, 4_500)) * wifiBoost).toLong()
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.HUSTLE,
            if (viral) "MINE! MINE! Nag-viral ang live selling mo — kumita ka ng ${formatPesos(profit)}!"
            else "Naka-benta ka sa online live selling at kumita ng ${formatPesos(profit)}!"
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos + profit,
                health = (life.health - 4).coerceIn(0L, 100L),
                happiness = (life.happiness + if (viral) 8 else 3).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(extra.withActionUsed("live"), log)
            ),
            StatDeltaFeedback("Live Selling: +${formatPesos(profit)} • -4 Health", true)
        )
    }

    fun playPeryaColorGame(life: SavedLife, chosenColor: String): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (extra.remainingUses("perya", 5) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Sarado na ang perya sa barangay ngayong taon (5/5 plays)!", false))
        }
        val bet = 100L
        if (life.cashPesos < bet) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ₱100 pampusta sa Perya Color Game!", false))
        }
        val colors = listOf("Pula", "Asul", "Dilaw", "Berde", "Puti", "Pink")
        val rolls = List(3) { colors.random() }
        val matches = rolls.count { it == chosenColor }
        val delta = when (matches) {
            3 -> 300L
            2 -> 200L
            1 -> 100L
            else -> -bet
        }
        val rollStr = rolls.joinToString(" • ")
        val msg = when (matches) {
            3 -> "TRIPLE $chosenColor SA PERYA!! ($rollStr) Panalo ka ng +₱300!"
            2 -> "Double $chosenColor sa Color Game! ($rollStr) Panalo +₱200!"
            1 -> "Tumama ng isang $chosenColor sa Color Game! ($rollStr) Panalo +₱100!"
            else -> "Talo sa Color Game ($chosenColor vs $rollStr). Bawi na lang (-₱100)!"
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.CULTURE, msg).encode()
        val updated = PinoyWorldEngine.syncMilestones(
            life.copy(
                cashPesos = life.cashPesos + delta,
                happiness = (life.happiness + if (matches > 0) 3 + matches else -2).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(extra.withActionUsed("perya"), log)
            ),
            explicitUnlock = if (matches > 0) PinoyMilestone.MARITES_SURVIVOR else null
        ).first
        return ActionOutcome(
            updated,
            StatDeltaFeedback(
                if (matches > 0) "Color Game ($rollStr): +${formatPesos(delta)}!" else "Talo ($rollStr) -₱100",
                matches > 0
            )
        )
    }

    fun buyLotto658(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (extra.remainingUses("lotto", 5) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Max 5 PCSO Lotto 6/58 tickets kada taon — hinay-hinay lang!", false))
        }
        val ticketCost = 20L
        if (life.cashPesos < ticketCost) {
            return ActionOutcome(life, StatDeltaFeedback("Wala kang ₱20 pambili ng PCSO Lotto 6/58!", false))
        }
        val roll = Random.nextInt(5000)
        val (prize, msg) = when {
            roll == 777 -> 50_000_000L to "ULTRA LOTTO 6/58 JACKPOT!! Nanalo ka ng ₱50,000,000!! Libre mo na buong barangay!"
            roll < 15 -> 25_000L to "Naka-5 numbers ka sa 6/58 Lotto! Nanalo ka ng ₱25,000!"
            roll < 120 -> 2_000L to "Naka-4 numbers ka sa Lotto! Nanalo ka ng ₱2,000!"
            roll < 500 -> 100L to "Naka-3 numbers (Balik-taya)! Nanalo ka ng ₱100 sa PCSO Lotto!"
            else -> 0L to "Bokya ang numero mo sa PCSO 6/58 Lotto (₱20). Bawi next draw!"
        }
        val net = prize - ticketCost
        val log = JournalEntry(life.age.toInt(), EventCategory.HUSTLE, msg).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = (life.cashPesos + net).coerceAtMost(999_999_999L),
                happiness = (life.happiness + if (prize > 0L) 10 else -1).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(extra.withActionUsed("lotto"), log)
            ),
            StatDeltaFeedback(if (prize > 0L) "PCSO Lotto Win! +${formatPesos(prize)}" else "Bokya sa Lotto (-₱20)", prize > 0L)
        )
    }

    fun visitDoctor(life: SavedLife, option: DoctorOption): ActionOutcome {
        if (!life.alive) return ActionOutcome(life, StatDeltaFeedback("Tapos na ang buhay na ito.", false))
        val extra = life.extraState()
        if (extra.remainingUses("doc", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("2x check-up/treatment na ngayong taon — magpahinga muna at mag-+1 Taon!", false))
        }
        if (life.health >= 100L && !extra.hasActiveIllness && option != DoctorOption.ALBULARYO) {
            return ActionOutcome(life, StatDeltaFeedback("Malakas ka na (100/100 Health) at walang sakit!", true))
        }
        val hasPhilHealth = ValidIdType.PHILHEALTH in extra.ownedIds
        val hasHmo = life.hasCompanyHmo()
        val hasSenior = life.hasSeniorOsca()
        var discountFactor = 1.0
        val discountTags = mutableListOf<String>()
        if (option == DoctorOption.PRIVATE_CLINIC || option == DoctorOption.PRIVATE_HOSPITAL) {
            if (hasPhilHealth) {
                discountFactor *= 0.60
                discountTags.add("PhilHealth 40%")
            }
            if (hasHmo) {
                discountFactor *= 0.65
                discountTags.add("HMO 35%")
            }
            if (hasSenior) {
                discountFactor *= 0.80
                discountTags.add("Senior 20%")
            }
        }
        val discountedCost = (option.costPesos * discountFactor).toLong()
        if (life.cashPesos < discountedCost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ${formatPesos(discountedCost)} para sa ${option.label}.", false))
        }

        val newCash = life.cashPesos - discountedCost
        val phNote = if (discountTags.isNotEmpty()) " (${discountTags.joinToString(" + ")} off!)" else ""
        val cureChance = when (option) {
            DoctorOption.BARANGAY_HEALTH_CENTER -> 55
            DoctorOption.PRIVATE_CLINIC -> 82
            DoctorOption.PRIVATE_HOSPITAL -> 96
            DoctorOption.ALBULARYO -> 25
        }
        val curedIllness = extra.hasActiveIllness && Random.nextInt(100) < cureChance
        val curedName = extra.activeIllness.label
        val cureNote = when {
            curedIllness -> " Gumaling na ang $curedName mo!!"
            extra.hasActiveIllness -> " Hindi pa lubusang gumaling ang $curedName — kailangan ng mas malakas na gamutan."
            else -> ""
        }

        val (healthDelta, happyDelta, logText, positive) = when (option) {
            DoctorOption.BARANGAY_HEALTH_CENTER -> {
                val gain = Random.nextInt(8, 15)
                Quad(
                    gain,
                    if (curedIllness) 6 else 2,
                    "Nagpa-checkup ka nang libre sa Barangay Health Center at binigyan ng gamot (+$gain Health).$cureNote",
                    true
                )
            }
            DoctorOption.PRIVATE_CLINIC -> {
                val gain = Random.nextInt(20, 29)
                Quad(
                    gain,
                    if (curedIllness) 10 else 5,
                    "Nagpatingin ka sa doktor sa Private Clinic (${formatPesos(discountedCost)}$phNote) at uminom ng tamang reseta (+$gain Health).$cureNote",
                    true
                )
            }
            DoctorOption.PRIVATE_HOSPITAL -> {
                val gain = Random.nextInt(38, 51)
                Quad(
                    gain,
                    if (curedIllness) 14 else 8,
                    "Executive check-up at full treatment sa Private Hospital (${formatPesos(discountedCost)}$phNote)! (+$gain Health)!$cureNote",
                    true
                )
            }
            DoctorOption.ALBULARYO -> {
                val worked = Random.nextInt(100) < 55
                if (worked) {
                    val gain = Random.nextInt(14, 21)
                    Quad(
                        gain,
                        5,
                        "Nagpahilot at nagpatawas ka sa albularyo — gumaan ang pakiramdam mo (+$gain Health)!$cureNote",
                        true
                    )
                } else {
                    Quad(
                        -6,
                        -4,
                        "Nagpatawas ka sa albularyo pero mas sumama ang pakiramdam (-6 Health)! Pumunta na raw sa totoong doktor!",
                        false
                    )
                }
            }
        }

        val nextExtra = extra.withActionUsed("doc").let {
            if (curedIllness) it.copy(activeIllness = PinoyIllness.NONE) else it
        }
        val newHealth = (life.health + healthDelta).coerceIn(1L, 100L)
        val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, logText).encode()
        val costPart = if (discountedCost > 0L) " • -${formatPesos(discountedCost)}" else " • Libre"
        val cureBanner = if (curedIllness) " • Gumaling sa $curedName!" else ""
        return ActionOutcome(
            life.copy(
                cashPesos = newCash,
                health = newHealth,
                happiness = (life.happiness + happyDelta).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(nextExtra, log)
            ),
            StatDeltaFeedback("${signed(healthDelta)} Health$cureBanner$costPart", positive)
        )
    }

    fun selectDiet(life: SavedLife, diet: PinoyDiet): ActionOutcome {
        val extra = life.extraState()
        if (extra.diet == diet) return ActionOutcome(life, StatDeltaFeedback("Iyan na ang diet mo ngayon.", true))
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.BILLS,
            "Nagpalit ka ng diet plan: ${diet.label} (${formatPesos(diet.monthlyPesos)}/mo)."
        ).encode()
        return ActionOutcome(
            life.copy(journalEntries = life.withExtraState(extra.copy(diet = diet), log)),
            StatDeltaFeedback("Diet: ${diet.label}", true)
        )
    }

    fun takeSalaryLoan(life: SavedLife, amountPesos: Long): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Hindi makakapag-loan habang nakakulong.", false))
        if (life.age < 18L) return ActionOutcome(life, StatDeltaFeedback("Edad 18+ lang pwede mag-apply ng SSS/Bank Loan.", false))
        val hasGovId = ValidIdType.SSS in extra.ownedIds || ValidIdType.PAGIBIG in extra.ownedIds
        if (!hasGovId) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng SSS o Pag-IBIG ID bago mag-Salary Loan!", false))
        }
        if (extra.creditScore < 620) {
            return ActionOutcome(life, StatDeltaFeedback("Credit Score mo (${extra.creditScore}) ay mababa pa (need 620+).", false))
        }
        val cleanAmt = amountPesos.coerceIn(10_000L, 250_000L)
        val newLoan = (extra.bankLoanPesos + cleanAmt).coerceAtMost(500_000L)
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.BILLS,
            "Approved ang SSS/Bank Salary Loan mo: +${formatPesos(cleanAmt)} (10% APR — hamak na mas mababa kaysa 5-6!)."
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = (life.cashPesos + cleanAmt).coerceAtMost(999_999_999L),
                journalEntries = life.withExtraState(extra.copy(bankLoanPesos = newLoan), log)
            ),
            StatDeltaFeedback("Salary Loan Approved! +${formatPesos(cleanAmt)}", true)
        )
    }

    fun repaySalaryLoan(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.bankLoanPesos <= 0L) return ActionOutcome(life, StatDeltaFeedback("Wala kang Salary Loan na babayaran.", true))
        val payment = life.cashPesos.coerceAtMost(extra.bankLoanPesos)
        if (payment <= 0L) return ActionOutcome(life, StatDeltaFeedback("Wala kang sapat na cash pambayad ng loan.", false))
        val rem = (extra.bankLoanPesos - payment).coerceAtLeast(0L)
        val csGain = if (rem == 0L) 22 else 8
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.BILLS,
            "Nagbayad ka ng ${formatPesos(payment)} sa SSS/Bank Loan (natitira: ${formatPesos(rem)}). Credit Score +$csGain!"
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - payment,
                happiness = (life.happiness + if (rem == 0L) 6 else 2).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(
                    extra.copy(bankLoanPesos = rem, creditScore = (extra.creditScore + csGain).coerceIn(300, 850)),
                    log
                )
            ),
            StatDeltaFeedback(if (rem == 0L) "Paid off SSS/Bank Loan! (+$csGain Credit)" else "Nabawasan ang Loan ng ${formatPesos(payment)}", true)
        )
    }

    fun resignCurrentJob(life: SavedLife): ActionOutcome {
        if (life.monthlySalaryPesos <= 0L) {
            return ActionOutcome(life, StatDeltaFeedback("Wala kang aktibong trabaho na pagre-resign-an.", false))
        }
        val oldTitle = life.careerTitle
        val extra = life.extraState()
        val curedBurnout = extra.activeIllness == PinoyIllness.BURNOUT_ANXIETY
        val nextExtra = if (curedBurnout) extra.copy(activeIllness = PinoyIllness.NONE) else extra
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.WORK,
            "Nag-file ka ng resignation bilang $oldTitle para magpahinga o maghanap ng mas magandang opportunity!" +
                if (curedBurnout) " Nawala ang burnout mo!" else ""
        ).encode()
        return ActionOutcome(
            life.copy(
                careerId = "UNEMPLOYED",
                careerTitle = "Nagpapahinga / Job Hunting",
                monthlySalaryPesos = 0L,
                careerYears = 0L,
                workingAbroad = false,
                happiness = (life.happiness + 7).coerceIn(0L, 100L),
                health = (life.health + 4).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(nextExtra, log)
            ),
            StatDeltaFeedback("Nag-resign sa $oldTitle • +7 Saya • +4 Health", true)
        )
    }

    fun doFreelanceRaket(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (life.age < 15L) return ActionOutcome(life, StatDeltaFeedback("Edad 15+ pwede mag-freelance raket!", false))
        if (extra.remainingUses("raket", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Puno na ang raket schedule mo (2/2/yr) — mag-+1 Taon muna!", false))
        }
        val wifiBonus = when (life.wifi()) {
            WifiTier.FIBER_PLAN -> 1.35
            WifiTier.PREPAID_DATA -> 1.0
            WifiTier.NONE -> 0.65
        }
        val basePay = (1_800L + life.smarts * 75L) * wifiBonus
        val pay = (basePay * Random.nextDouble(0.85, 1.35)).toLong().coerceIn(1_200L, 28_000L)
        val gigs = listOf("graphic design", "video editing", "math tutoring", "data encoding", "event hosting", "social media captions")
        val gig = gigs.random()
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.HUSTLE,
            "Sumideline ka sa $gig raket! Kumita ng +${formatPesos(pay)} (+2 Talino, -3 Health sa puyat)."
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = (life.cashPesos + pay).coerceAtMost(999_999_999L),
                smarts = (life.smarts + 2).coerceIn(0L, 100L),
                health = (life.health - 3).coerceIn(0L, 100L),
                happiness = (life.happiness + 3).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(extra.withActionUsed("raket"), log)
            ),
            StatDeltaFeedback("Raket Paid! +${formatPesos(pay)} • +2 Talino", true)
        )
    }

    fun doBayanihanOrSimba(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (extra.remainingUses("simba", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Nagawa mo na ang Simba/Bayanihan (2/2/yr) — balik next year!", false))
        }
        val curedBurnout = extra.activeIllness == PinoyIllness.BURNOUT_ANXIETY && Random.nextInt(100) < 40
        val nextExtra = extra.withActionUsed("simba").copy(
            barangayBlotterCount = (extra.barangayBlotterCount - 1).coerceAtLeast(0),
            activeIllness = if (curedBurnout) PinoyIllness.NONE else extra.activeIllness
        )
        val activities = listOf(
            "Nagsimba ka kasama ang pamilya at nag-almusal ng pandesal pagkatapos — gumaan ang dibdib mo!",
            "Sumali ka sa barangay cleanup drive at feeding program — purong bayanihan spirit!",
            "Nag-meditate at nagpasalamat ka sa tahimik na kapilya — nabawasan ang stress sa buhay!"
        )
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.CULTURE,
            activities.random() + if (curedBurnout) " Nawala ang burnout mo!" else ""
        ).encode()
        return ActionOutcome(
            life.copy(
                happiness = (life.happiness + 9).coerceIn(0L, 100L),
                familyTies = (life.familyTies + 5).coerceIn(0L, 100L),
                health = (life.health + 3).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(nextExtra, log)
            ),
            StatDeltaFeedback("Simba & Bayanihan! +9 Saya • +5 Pamilya • +3 Health", true)
        )
    }

    fun gymAndHealthCheckup(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Sa selda ka mag-workout habang nakakulong!", false))
        if (extra.remainingUses("gym", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Overtrained na ang katawan (2/2 gym sessions/yr) — mag-+1 Taon muna!", false))
        }
        val cost = 2_500L
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ₱2,500 para sa gym membership & healthy meal prep.", false))
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "Nag-gym, nag-meal prep, at umiwas sa sobrang matamis (₱2,500)!").encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - cost,
                health = (life.health + 12).coerceIn(0L, 100L),
                looks = (life.looks + 5).coerceIn(0L, 100L),
                happiness = (life.happiness + 4).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(extra.withActionUsed("gym"), log)
            ),
            StatDeltaFeedback("+12 Kalusugan • +5 Porma • -₱2,500", true)
        )
    }

    fun ukayGlowUp(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (extra.remainingUses("ukay", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Puno na ang closet mo ngayong taon (2/2 glow-ups) — mag-+1 Taon muna!", false))
        }
        val cost = 900L
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ₱900 para sa barbero at ukay-ukay OOTD glow up.", false))
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.CULTURE, "Nag-ukay hunting at nagpagupit sa barbero (₱900) — bagong porma!").encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - cost,
                looks = (life.looks + 11).coerceIn(0L, 100L),
                happiness = (life.happiness + 6).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(extra.withActionUsed("ukay"), log)
            ),
            StatDeltaFeedback("Glow Up! +11 Porma • +6 Saya • -₱900", true)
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

    private data class Quad(
        val healthDelta: Int,
        val happyDelta: Int,
        val logText: String,
        val positive: Boolean
    )

    private fun signed(v: Int): String = if (v > 0) "+$v" else "$v"
}
