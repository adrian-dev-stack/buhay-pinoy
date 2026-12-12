package com.example.engine

import com.example.model.CrimeOption
import com.example.model.EducationLevel
import com.example.model.ElectricTier
import com.example.model.EventCategory
import com.example.model.ExtraNegosyoType
import com.example.model.GenderOption
import com.example.model.HousingTier
import com.example.model.JournalEntry
import com.example.model.OwnedProperty
import com.example.model.PadalaTier
import com.example.model.PendingArrest
import com.example.model.PersonRelationship
import com.example.model.PetCompanion
import com.example.model.PetType
import com.example.model.PinoyExtraState
import com.example.model.PinoyMilestone
import com.example.model.RealEstateType
import com.example.model.RelationshipRole
import com.example.model.SavedLife
import com.example.model.SchoolClubType
import com.example.model.SchoolType
import com.example.model.StartingAgeStage
import com.example.model.StatDeltaFeedback
import com.example.model.TravelDestination
import com.example.model.ValidIdType
import com.example.model.VehicleTier
import com.example.model.WifiTier
import com.example.model.formatPesos
import java.util.UUID
import kotlin.random.Random

data class CrimeAttemptResult(
    val actionOutcome: ActionOutcome,
    val pendingArrest: PendingArrest? = null
)

object PinoyWorldEngine {

    // --- VALID IDS & GOV'T BENEFITS ---

    fun acquireValidId(life: SavedLife, idType: ValidIdType): ActionOutcome {
        if (!life.alive) return ActionOutcome(life, StatDeltaFeedback("Tapos na ang buhay na ito.", false))
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka — hindi ka makakakuha ng ID ngayon.", false))
        if (idType in extra.ownedIds) return ActionOutcome(life, StatDeltaFeedback("May ${idType.label} ka na!", true))
        if (idType != ValidIdType.NATIONAL_ID && life.age < 18L) {
            return ActionOutcome(life, StatDeltaFeedback("Edad 18+ bago kumuha ng ${idType.label}.", false))
        }
        if (idType == ValidIdType.PASSPORT && ValidIdType.NATIONAL_ID !in extra.ownedIds && ValidIdType.LTO_LICENSE !in extra.ownedIds) {
            return ActionOutcome(life, StatDeltaFeedback("Classic PH rule: Kumuha muna ng National ID o LTO License bago Passport!", false))
        }
        if (life.cashPesos < idType.costPesos) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ${formatPesos(idType.costPesos)} para sa ${idType.label}.", false))
        }

        val updatedExtra = extra.copy(ownedIds = extra.ownedIds + idType)
        val msg = when (idType) {
            ValidIdType.NATIONAL_ID -> "Nakuha mo na ang National ID (PhilSys)! Papel muna pero valid na sa bangko at DFA!"
            ValidIdType.PHILHEALTH -> "Registered ka na sa PhilHealth! May 40% discount ka na sa Private Clinic at Hospital!"
            ValidIdType.SSS -> "SSS Member ka na! Makakakuha ka ng ₱8,500/mo SSS Pension pag edad 60+!"
            ValidIdType.PAGIBIG -> "Pag-IBIG Member ka na! Unlocked na ang Pag-IBIG MP2 (7%/yr) at ₱30k discount sa Bahay!"
            ValidIdType.PASSPORT -> "Nakalusot sa DFA appointment! May Philippine Passport ka na — pwede ka nang mag-OFW!"
            ValidIdType.LTO_LICENSE -> "May LTO Driver's License ka na! Pwede ka nang bumili ng Motor o Kotse!"
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, msg).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - idType.costPesos,
                happiness = (life.happiness + 4).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("${idType.label} Unlocked!", true)
        )
    }

    fun resolveLtoExam(life: SavedLife, score: Int, total: Int, passed: Boolean): ActionOutcome {
        val extra = life.extraState()
        if (ValidIdType.LTO_LICENSE in extra.ownedIds) {
            return ActionOutcome(life, StatDeltaFeedback("May LTO Driver's License ka na!", true))
        }
        if (!passed) {
            val fee = 500L.coerceAtMost(life.cashPesos.coerceAtLeast(0L))
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.LIFE,
                "Bagsak sa LTO Driver's License Written Exam ($score/$total). Review ng road signs at subok ulit!"
            ).encode()
            return ActionOutcome(
                life.copy(
                    cashPesos = life.cashPesos - fee,
                    happiness = (life.happiness - 3).coerceIn(0L, 100L),
                    journalEntries = life.withExtraState(extra, log)
                ),
                StatDeltaFeedback("Bagsak sa LTO Exam ($score/$total) • Subok ulit!", false)
            )
        }
        if (life.cashPesos < ValidIdType.LTO_LICENSE.costPesos) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ₱1,500 para sa LTO license fee.", false))
        }
        val updatedExtra = extra.copy(ownedIds = extra.ownedIds + ValidIdType.LTO_LICENSE)
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.LIFE,
            "PASADO SA LTO EXAM ($score/$total)!! May LTO Driver's License ka na — pwede ka nang bumili ng Motor o Kotse!"
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - ValidIdType.LTO_LICENSE.costPesos,
                happiness = (life.happiness + 8).coerceIn(0L, 100L),
                smarts = (life.smarts + 3).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("LTO License Unlocked ($score/$total)!", true)
        )
    }

    // --- VEHICLES & COMMUTE ---

    fun selectVehicle(life: SavedLife, tier: VehicleTier): ActionOutcome {
        if (!life.alive) return ActionOutcome(life, StatDeltaFeedback("Tapos na ang buhay na ito.", false))
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka — bawal bumili ng sasakyan.", false))
        if (extra.vehicle == tier) return ActionOutcome(life, StatDeltaFeedback("Gamit mo na ang ${tier.label}.", true))
        if (tier != VehicleTier.COMMUTE && life.age < 18L) {
            return ActionOutcome(life, StatDeltaFeedback("Edad 18+ bago bumili ng sasakyan!", false))
        }
        if (tier != VehicleTier.COMMUTE && ValidIdType.LTO_LICENSE !in extra.ownedIds) {
            return ActionOutcome(life, StatDeltaFeedback("Kumuha muna ng LTO Driver's License bago bumili ng ${tier.label}!", false))
        }

        val tradeIn = extra.vehicle.resaleValuePesos()
        val netCost = tier.purchasePricePesos - tradeIn
        if (netCost > 0L && life.cashPesos < netCost) {
            return ActionOutcome(
                life,
                StatDeltaFeedback("Kailangan ng ${formatPesos(netCost)} (kasama trade-in) para sa ${tier.label}.", false)
            )
        }

        val updatedExtra = extra.copy(vehicle = tier)
        val msg = if (tier == VehicleTier.COMMUTE) {
            "Ibinenta mo ang sasakyan (+${formatPesos(tradeIn)}) at balik-commute sa Jeepney/MRT."
        } else {
            "BAGONG SASAKYAN! Nabili mo na ang ${tier.label}! Iwas siksikan sa EDSA!"
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.BILLS, msg).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = (life.cashPesos - netCost).coerceIn(-50_000_000L, 999_999_999L),
                looks = (life.looks + if (tier != VehicleTier.COMMUTE) tier.looksPerYear else 0).coerceIn(0L, 100L),
                happiness = (life.happiness + if (tier != VehicleTier.COMMUTE) 10 else -2).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("Sasakyan: ${tier.label}!", true)
        )
    }

    // --- INVESTMENTS, PALUWAGAN & EXTRA NEGOSYO ---

    fun depositMp2(life: SavedLife, amount: Long): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (ValidIdType.PAGIBIG !in extra.ownedIds) {
            return ActionOutcome(life, StatDeltaFeedback("Kumuha muna ng Pag-IBIG Fund membership sa Valid IDs!", false))
        }
        if (amount < 500L) {
            return ActionOutcome(life, StatDeltaFeedback("Minimum ₱500 ang Pag-IBIG MP2 deposit!", false))
        }
        if (life.cashPesos < amount) {
            return ActionOutcome(life, StatDeltaFeedback("Kulang ang cash para maghulog ng ${formatPesos(amount)} sa MP2.", false))
        }
        val firstMp2ThisYear = extra.remainingUses("mp2_dep", 1) > 0
        val updatedExtra = extra
            .copy(mp2BalancePesos = (extra.mp2BalancePesos + amount).coerceAtMost(999_999_999L))
            .withActionUsed("mp2_dep")
        val log = JournalEntry(life.age.toInt(), EventCategory.BILLS, "Naghulog ka ng ${formatPesos(amount)} sa Pag-IBIG MP2 (7% tax-free/yr)!").encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - amount,
                smarts = (life.smarts + if (firstMp2ThisYear) 1 else 0).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("MP2 +${formatPesos(amount)} (Total: ${formatPesos(updatedExtra.mp2BalancePesos)})", true)
        )
    }

    fun withdrawMp2(life: SavedLife, requestedAmount: Long = Long.MAX_VALUE): ActionOutcome {
        val extra = life.extraState()
        if (extra.mp2BalancePesos <= 0L) return ActionOutcome(life, StatDeltaFeedback("Zero ang MP2 balance mo.", false))
        val amount = requestedAmount.coerceIn(1L, extra.mp2BalancePesos)
        val updatedExtra = extra.copy(mp2BalancePesos = extra.mp2BalancePesos - amount)
        val log = JournalEntry(life.age.toInt(), EventCategory.BILLS, "Nag-withdraw ka ng ${formatPesos(amount)} mula sa Pag-IBIG MP2 savings!").encode()
        return ActionOutcome(
            life.copy(
                cashPesos = (life.cashPesos + amount).coerceAtMost(999_999_999L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("MP2 Withdrawn: +${formatPesos(amount)}", true)
        )
    }

    fun depositDigitalBank(life: SavedLife, amount: Long): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (amount < 500L) {
            return ActionOutcome(life, StatDeltaFeedback("Minimum ₱500 ang Digital Bank deposit!", false))
        }
        if (life.cashPesos < amount) {
            return ActionOutcome(life, StatDeltaFeedback("Kulang ang cash para sa ${formatPesos(amount)} deposit.", false))
        }
        val updatedExtra = extra.copy(digitalBankPesos = (extra.digitalBankPesos + amount).coerceAtMost(999_999_999L))
        val log = JournalEntry(life.age.toInt(), EventCategory.BILLS, "Nag-save ka ng ${formatPesos(amount)} sa High-Yield Digital Bank (4.5%/yr).").encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - amount,
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("Digital Bank +${formatPesos(amount)} (Total: ${formatPesos(updatedExtra.digitalBankPesos)})", true)
        )
    }

    fun withdrawDigitalBank(life: SavedLife, requestedAmount: Long = Long.MAX_VALUE): ActionOutcome {
        val extra = life.extraState()
        if (extra.digitalBankPesos <= 0L) return ActionOutcome(life, StatDeltaFeedback("Walang laman ang Digital Bank mo.", false))
        val amount = requestedAmount.coerceIn(1L, extra.digitalBankPesos)
        val updatedExtra = extra.copy(digitalBankPesos = extra.digitalBankPesos - amount)
        val log = JournalEntry(life.age.toInt(), EventCategory.BILLS, "Nag-withdraw ka ng ${formatPesos(amount)} mula sa Digital Bank.").encode()
        return ActionOutcome(
            life.copy(
                cashPesos = (life.cashPesos + amount).coerceAtMost(999_999_999L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("Digital Bank Withdrawn: +${formatPesos(amount)}", true)
        )
    }

    fun joinPaluwagan(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (extra.remainingUses("paluwagan", 1) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Tapos na ang Paluwagan cycle ngayong taon (1/1) — mag-+1 Taon muna!", false))
        }
        val entry = 5_000L
        if (life.cashPesos < entry) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ₱5,000 pampaluwagan!", false))
        }
        val nextExtra = extra.withActionUsed("paluwagan")
        val scammed = Random.nextInt(100) < 22
        return if (scammed) {
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.HUSTLE,
                "SCAM ALERT!! Tinakbo ni Mareng Marites ang Paluwagan niyo! Nawala ang ₱5,000 mo!"
            ).encode()
            ActionOutcome(
                life.copy(
                    cashPesos = life.cashPesos - entry,
                    happiness = (life.happiness - 10).coerceIn(0L, 100L),
                    journalEntries = life.withExtraState(nextExtra, log)
                ),
                StatDeltaFeedback("Tinakbo ang Paluwagan! -₱5,000 (-10 Saya)", false)
            )
        } else {
            val payout = Random.nextLong(8_500L, 12_500L)
            val profit = payout - entry
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.HUSTLE,
                "Ikaw ang nabunot sa Paluwagan! Nakakuha ka ng ${formatPesos(payout)} (+${formatPesos(profit)} kita)!"
            ).encode()
            val updated = syncMilestones(
                life.copy(
                    cashPesos = life.cashPesos + profit,
                    happiness = (life.happiness + 8).coerceIn(0L, 100L),
                    journalEntries = life.withExtraState(nextExtra, log)
                ),
                explicitUnlock = PinoyMilestone.MARITES_SURVIVOR
            ).first
            ActionOutcome(
                updated,
                StatDeltaFeedback("Paluwagan Payout! +${formatPesos(profit)}!", true)
            )
        }
    }

    fun openExtraNegosyo(life: SavedLife, type: ExtraNegosyoType): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (life.age < 18L) return ActionOutcome(life, StatDeltaFeedback("Edad 18+ bago magtayo ng negosyo!", false))
        if (extra.extraNegosyo == type) return ActionOutcome(life, StatDeltaFeedback("Bukas na ang ${type.label} mo!", true))
        if (life.cashPesos < type.setupCostPesos) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ${formatPesos(type.setupCostPesos)} puhunan para sa ${type.label}.", false))
        }
        val updatedExtra = extra.copy(extraNegosyo = type)
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.HUSTLE,
            "GRAND OPENING! Bukas na ang iyong ${type.label} (${formatPesos(type.monthlyIncomePesos)}/mo passive income)!"
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - type.setupCostPesos,
                happiness = (life.happiness + 10).coerceIn(0L, 100L),
                smarts = (life.smarts + 4).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("${type.label} Unlocked! +${formatPesos(type.monthlyIncomePesos)}/mo", true)
        )
    }

    // --- VLOGGER / INFLUENCER STUDIO ---

    fun postVlog(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Bawal mag-vlog sa loob ng selda!", false))
        if (life.age < 15L) return ActionOutcome(life, StatDeltaFeedback("Edad 15+ para mag-vlogging channel!", false))
        if (extra.remainingUses("vlog", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("2 major vlogs/brand deals max kada taon — mag-+1 Taon muna!", false))
        }
        val viral = Random.nextInt(100) < (22 + life.looks.toInt() / 4)
        val gained = if (viral) Random.nextLong(4_000L, 18_000L) else Random.nextLong(250L, 2_000L)
        val newFollowers = extra.vloggerFollowers + gained
        val adIncome = ((newFollowers / 1_000L) * 250L).coerceIn(300L, 35_000L)
        val updatedExtra = extra.copy(vloggerFollowers = newFollowers).withActionUsed("vlog")
        val msg = if (viral) {
            "VIRAL VLOG!! +${gained} followers (Total: $newFollowers)! Kumita ka ng ${formatPesos(adIncome)} sa ads at brand deal!"
        } else {
            "Nag-upload ka ng bagong Pinoy vlog (+$gained followers, Total: $newFollowers) at kumita ng ${formatPesos(adIncome)}!"
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.HUSTLE, msg).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos + adIncome,
                happiness = (life.happiness + if (viral) 8 else 3).coerceIn(0L, 100L),
                looks = (life.looks + 1).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("Vlog: +$gained followers • +${formatPesos(adIncome)}", true)
        )
    }

    // --- CRIME, 50% ARREST, BAIL, COURT DEFENSE & JAIL ---

    fun commitCrime(life: SavedLife, crime: CrimeOption): CrimeAttemptResult {
        if (!life.alive) return CrimeAttemptResult(ActionOutcome(life, StatDeltaFeedback("Tapos na ang buhay na ito.", false)))
        val extra = life.extraState()
        if (extra.isInJail) {
            return CrimeAttemptResult(ActionOutcome(life, StatDeltaFeedback("Nakakulong ka na! Tapusin muna ang sentensya o tumakas.", false)))
        }
        if (life.age < 15L) {
            return CrimeAttemptResult(ActionOutcome(life, StatDeltaFeedback("Bata ka pa! Edad 15+ bago ang madilim na landas.", false)))
        }
        if (extra.remainingUses("crime", 2) <= 0) {
            return CrimeAttemptResult(ActionOutcome(life, StatDeltaFeedback("Mainit na ang mata ng pulis (max 2x/yr) — mag-+1 Taon muna!", false)))
        }

        // Exact 50% arrest chance as requested!
        val caught = Random.nextBoolean()
        if (caught) {
            val years = Random.nextInt(crime.minJailYears, crime.maxJailYears + 1)
            val headline = when (crime) {
                CrimeOption.PETTY_THEFT -> "HULI KA NG TANOD AT PULIS! Nahuli ka habang nag-snatch / shoplift!"
                CrimeOption.ONLINE_SCAM -> "NBI ENTRAPMENT OPERATION! Natunton ka ng Cybercrime Division dahil sa estafa!"
                CrimeOption.ILLEGAL_DRUGS -> "BUY-BUST OPERATION! Nahuli ka ng pulis dahil sa bawal na gamot!"
                CrimeOption.HEAVY_ASSAULT -> "ARESTADO KA SA MATINDING KRIMEN! Nakapalibot ang mga pulis — haharap ka sa korte!"
            }
            val pending = PendingArrest(
                crime = crime,
                headline = headline,
                bailPesos = crime.bailPesos,
                sentenceYears = years
            )
            return CrimeAttemptResult(
                actionOutcome = ActionOutcome(life, StatDeltaFeedback("HULI NG PULIS! Pumili: Piyansa o Korte!", false)),
                pendingArrest = pending
            )
        }

        // Got away with it (50%)
        val updatedExtra = extra.copy(barangayBlotterCount = extra.barangayBlotterCount + 1).withActionUsed("crime")
        return when (crime) {
            CrimeOption.PETTY_THEFT -> {
                val loot = Random.nextLong(2_500L, 8_500L)
                val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "Nakatakas ka sa snatching at nakakuha ng ${formatPesos(loot)}, pero nakonsensya ka.").encode()
                CrimeAttemptResult(
                    ActionOutcome(
                        life.copy(
                            cashPesos = life.cashPesos + loot,
                            familyTies = (life.familyTies - 5).coerceIn(0L, 100L),
                            journalEntries = life.withExtraState(updatedExtra, log)
                        ),
                        StatDeltaFeedback("Nakalusot! +${formatPesos(loot)} • -5 Pamilya", false)
                    )
                )
            }
            CrimeOption.ONLINE_SCAM -> {
                val loot = Random.nextLong(18_000L, 45_000L)
                val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "Nakalusot ang online budol scheme mo (+${formatPesos(loot)}), pero mainit ang pangalan mo sa social media!").encode()
                CrimeAttemptResult(
                    ActionOutcome(
                        life.copy(
                            cashPesos = life.cashPesos + loot,
                            familyTies = (life.familyTies - 8).coerceIn(0L, 100L),
                            journalEntries = life.withExtraState(updatedExtra, log)
                        ),
                        StatDeltaFeedback("Nakalusot sa Estafa: +${formatPesos(loot)} • -8 Pamilya", false)
                    )
                )
            }
            CrimeOption.ILLEGAL_DRUGS -> {
                val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "Gumamit ka ng bawal na gamot — pansamantalang saya (+15 Saya) pero matinding bawas sa kalusugan (-18 Health)!").encode()
                CrimeAttemptResult(
                    ActionOutcome(
                        life.copy(
                            health = (life.health - 18).coerceIn(1L, 100L),
                            happiness = (life.happiness + 15).coerceIn(0L, 100L),
                            smarts = (life.smarts - 6).coerceIn(0L, 100L),
                            familyTies = (life.familyTies - 8).coerceIn(0L, 100L),
                            journalEntries = life.withExtraState(updatedExtra, log)
                        ),
                        StatDeltaFeedback("Bisyo: +15 Saya • -18 Health • -6 Talino", false)
                    )
                )
            }
            CrimeOption.HEAVY_ASSAULT -> {
                val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "Nakatakas ka sa matinding krimen laban sa kaaway mo, pero habambuhay kang hindi mapakali.").encode()
                CrimeAttemptResult(
                    ActionOutcome(
                        life.copy(
                            happiness = (life.happiness - 14).coerceIn(0L, 100L),
                            familyTies = (life.familyTies - 22).coerceIn(0L, 100L),
                            health = (life.health - 8).coerceIn(1L, 100L),
                            journalEntries = life.withExtraState(updatedExtra, log)
                        ),
                        StatDeltaFeedback("Nakatakas sa pulis, pero -22 Pamilya • -14 Saya", false)
                    )
                )
            }
        }
    }

    fun payBail(life: SavedLife, arrest: PendingArrest): ActionOutcome {
        if (life.cashPesos < arrest.bailPesos) {
            return ActionOutcome(life, StatDeltaFeedback("Kulang ang cash para sa piyansa (${formatPesos(arrest.bailPesos)})!", false))
        }
        val extra = life.extraState()
        val updatedExtra = extra.copy(criminalRecordCount = extra.criminalRecordCount + 1)
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.LIFE,
            "Nagbayad ka ng piyansa (${formatPesos(arrest.bailPesos)}) para sa kasong ${arrest.crime.label}! Nakalaya ka pero may hit ka na sa NBI!"
        ).encode()
        return ActionOutcome(
            life.copy(
                cashPesos = life.cashPesos - arrest.bailPesos,
                happiness = (life.happiness - 6).coerceIn(0L, 100L),
                familyTies = (life.familyTies - 10).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("Nakapag-piyansa (-${formatPesos(arrest.bailPesos)}) • May NBI Hit", false)
        )
    }

    fun pleadGuilty(life: SavedLife, arrest: PendingArrest): ActionOutcome {
        val reducedYears = (arrest.sentenceYears / 2).coerceAtLeast(1)
        return sendToJail(
            life = life,
            crime = arrest.crime,
            years = reducedYears,
            reason = "Umamin ka sa korte (${arrest.crime.label}) kaya nabawasan ang hatol: $reducedYears taon sa kulungan."
        )
    }

    fun resolveCourtDefense(
        life: SavedLife,
        crime: CrimeOption,
        sentenceYears: Int,
        score: Int,
        total: Int,
        passed: Boolean
    ): ActionOutcome {
        return if (passed) {
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.LIFE,
                "NOT GUILTY / ACQUITTED ($score/$total)!! Naipanalo ang depensa mo sa kasong ${crime.label} — malaya ka at walang criminal record!"
            ).encode()
            ActionOutcome(
                life.copy(
                    happiness = (life.happiness + 12).coerceIn(0L, 100L),
                    journalEntries = life.appendJournal(log)
                ),
                StatDeltaFeedback("ACQUITTED ($score/$total)! Malaya ka!", true)
            )
        } else {
            sendToJail(
                life = life,
                crime = crime,
                years = sentenceYears,
                reason = "GUILTY ($score/$total)! Natalo ang depensa mo sa korte para sa ${crime.label} — sentensyado ka ng $sentenceYears taon sa kulungan!"
            )
        }
    }

    private fun sendToJail(
        life: SavedLife,
        crime: CrimeOption,
        years: Int,
        reason: String
    ): ActionOutcome {
        val extra = life.extraState()
        val updatedExtra = extra.copy(
            jailYearsLeft = extra.jailYearsLeft + years,
            criminalRecordCount = extra.criminalRecordCount + 1
        )
        val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, reason).encode()
        return ActionOutcome(
            life.copy(
                careerId = "UNEMPLOYED",
                careerTitle = "Inmate (Nakakulong)",
                monthlySalaryPesos = 0L,
                workingAbroad = false,
                happiness = (life.happiness - 22).coerceIn(0L, 100L),
                familyTies = (life.familyTies - 15).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("NAKAKULONG: $years taon (${crime.label})", false)
        )
    }

    fun jailWorkout(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.remainingUses("j_gym", 1) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Nakapag-workout ka na sa selda ngayong taon — mag-+1 Taon muna!", false))
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "Nag-pushups at workout ka sa bakuran ng kulungan (+8 Health, +4 Porma).").encode()
        return ActionOutcome(
            life.copy(
                health = (life.health + 8).coerceIn(0L, 100L),
                looks = (life.looks + 4).coerceIn(0L, 100L),
                happiness = (life.happiness + 3).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(extra.withActionUsed("j_gym"), log)
            ),
            StatDeltaFeedback("Jail Workout: +8 Health • +4 Porma", true)
        )
    }

    fun jailStudy(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.remainingUses("j_study", 1) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Nakapag-basa ka na sa jail library ngayong taon — mag-+1 Taon muna!", false))
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.SCHOOL, "Nagbasa ka ng mga libro sa jail library para magbagong-buhay (+7 Talino).").encode()
        return ActionOutcome(
            life.copy(
                smarts = (life.smarts + 7).coerceIn(0L, 100L),
                happiness = (life.happiness + 2).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(extra.withActionUsed("j_study"), log)
            ),
            StatDeltaFeedback("Jail Library: +7 Talino", true)
        )
    }

    fun applyParole(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (!extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Hindi ka nakakulong!", true))
        if (extra.remainingUses("j_parole", 1) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("1x lang kada taon pwede mag-apply ng Parole — mag-+1 Taon muna!", false))
        }
        val baseExtra = extra.withActionUsed("j_parole")
        val granted = Random.nextInt(100) < 45
        return if (granted) {
            val cut = Random.nextInt(1, 3)
            val remaining = (baseExtra.jailYearsLeft - cut).coerceAtLeast(0)
            val updatedExtra = baseExtra.copy(jailYearsLeft = remaining)
            val released = remaining == 0
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.LIFE,
                if (released) "GRANTED ANG PAROLE!! Laya ka na sa kulungan — magbagong-buhay!"
                else "Good Conduct Time Allowance! Nabawasan ng $cut taon ang sentensya mo ($remaining yrs left)."
            ).encode()
            ActionOutcome(
                life.copy(
                    careerTitle = if (released) "Bagong Laya (Pili ng Trabaho)" else life.careerTitle,
                    happiness = (life.happiness + if (released) 20 else 8).coerceIn(0L, 100L),
                    journalEntries = life.withExtraState(updatedExtra, log)
                ),
                StatDeltaFeedback(if (released) "LAYA KA NA (Parole)!" else "Nabawasan ng $cut taon!", true)
            )
        } else {
            val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "Denied ang parole request mo ngayon. Magpakabait muna sa loob.").encode()
            ActionOutcome(
                life.copy(
                    happiness = (life.happiness - 4).coerceIn(0L, 100L),
                    journalEntries = life.withExtraState(baseExtra, log)
                ),
                StatDeltaFeedback("Parole Denied (-4 Saya)", false)
            )
        }
    }

    fun attemptJailEscape(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (!extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Hindi ka nakakulong!", true))
        if (extra.remainingUses("j_escape", 1) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Higpit ng bantay ngayong taon (1x escape attempt/yr) — mag-+1 Taon muna!", false))
        }
        val baseExtra = extra.withActionUsed("j_escape")
        val escaped = Random.nextInt(100) < 28
        return if (escaped) {
            val updatedExtra = baseExtra.copy(jailYearsLeft = 0)
            val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "PRISON BREAK!! Nakatakas ka sa kulungan! Ingat sa pagtatago!").encode()
            val updated = syncMilestones(
                life.copy(
                    careerTitle = "Pugante / Bagong Simula",
                    happiness = (life.happiness + 18).coerceIn(0L, 100L),
                    journalEntries = life.withExtraState(updatedExtra, log)
                ),
                explicitUnlock = PinoyMilestone.JAILBREAK_LEGEND
            ).first
            ActionOutcome(
                updated,
                StatDeltaFeedback("NAKATAKAS SA KULUNGAN!! +18 Saya", true)
            )
        } else {
            val updatedExtra = baseExtra.copy(jailYearsLeft = baseExtra.jailYearsLeft + 2)
            val log = JournalEntry(life.age.toInt(), EventCategory.LIFE, "HULI SA PAGTAKAS! Nadagdagan ng +2 taon ang sentensya mo (${updatedExtra.jailYearsLeft} yrs left)!").encode()
            ActionOutcome(
                life.copy(
                    health = (life.health - 12).coerceIn(1L, 100L),
                    happiness = (life.happiness - 10).coerceIn(0L, 100L),
                    journalEntries = life.withExtraState(updatedExtra, log)
                ),
                StatDeltaFeedback("Nahuli! +2 Taon sa Kulungan • -12 Health", false)
            )
        }
    }

    // --- REAL ESTATE & PAUPAHAN LANDLORD EMPIRE ---

    fun buyProperty(life: SavedLife, type: RealEstateType): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (life.age < 18L) return ActionOutcome(life, StatDeltaFeedback("Edad 18+ bago makabili ng lupa o paupahan!", false))
        if (extra.properties.size >= 12) {
            return ActionOutcome(life, StatDeltaFeedback("Max 12 properties na ang hawak mo — benta muna bago bumili uli!", false))
        }
        if (life.cashPesos < type.purchasePricePesos) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ${formatPesos(type.purchasePricePesos)} para sa ${type.label}.", false))
        }
        val newProp = OwnedProperty(
            id = "prop_${UUID.randomUUID().toString().take(6)}",
            type = type,
            yearsHeld = 0
        )
        val updatedExtra = extra.copy(properties = extra.properties + newProp)
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.BILLS,
            "LANDLORD ERA! Bumili ka ng ${type.label} (${formatPesos(type.purchasePricePesos)}) — +${formatPesos(type.monthlyRentPesos)}/mo passive rent!"
        ).encode()
        val updated = syncMilestones(
            life.copy(
                cashPesos = life.cashPesos - type.purchasePricePesos,
                happiness = (life.happiness + 10).coerceIn(0L, 100L),
                smarts = (life.smarts + 3).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            )
        ).first
        return ActionOutcome(updated, StatDeltaFeedback("Bumili ng ${type.label}! +${formatPesos(type.monthlyRentPesos)}/mo", true))
    }

    fun sellProperty(life: SavedLife, propertyId: String): ActionOutcome {
        val extra = life.extraState()
        val target = extra.properties.firstOrNull { it.id == propertyId }
            ?: return ActionOutcome(life, StatDeltaFeedback("Hindi mahanap ang property na iyon.", false))
        val saleValue = target.currentValuePesos()
        val profit = saleValue - target.type.purchasePricePesos
        val updatedExtra = extra.copy(properties = extra.properties.filterNot { it.id == propertyId })
        val profitNote = if (profit > 0L) " (Tubo: +${formatPesos(profit)}!)" else ""
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.BILLS,
            "PROPERTY FLIPPED! Naibenta mo ang ${target.type.label} (${target.yearsHeld} yrs held) sa halagang ${formatPesos(saleValue)}$profitNote!"
        ).encode()
        val updated = syncMilestones(
            life.copy(
                cashPesos = (life.cashPesos + saleValue).coerceAtMost(999_999_999L),
                happiness = (life.happiness + 6).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            )
        ).first
        return ActionOutcome(updated, StatDeltaFeedback("Naibenta: +${formatPesos(saleValue)}$profitNote", true))
    }

    // --- PINOY PET ADOPTION (ASPIN / PUSPIN / FUR BABIES) ---

    fun adoptPet(life: SavedLife, type: PetType): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Bawal mag-alaga ng pet sa kulungan!", false))
        if (extra.pet != null) {
            return ActionOutcome(life, StatDeltaFeedback("Alagaan muna si ${extra.pet.name} (${extra.pet.type.label})!", false))
        }
        if (life.cashPesos < type.adoptionCostPesos) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ${formatPesos(type.adoptionCostPesos)} pang-adopt kay ${type.label}.", false))
        }
        val petName = type.defaultNames.random()
        val newPet = PetCompanion(type = type, name = petName, age = 1, happiness = 88, health = 95)
        val updatedExtra = extra.copy(pet = newPet)
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.FAMILY,
            "FUR PARENT ERA! Inampon mo si $petName (${type.label})! Sobrang saya sa bahay!"
        ).encode()
        val updated = syncMilestones(
            life.copy(
                cashPesos = life.cashPesos - type.adoptionCostPesos,
                happiness = (life.happiness + 12).coerceIn(0L, 100L),
                familyTies = (life.familyTies + 5).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            )
        ).first
        return ActionOutcome(updated, StatDeltaFeedback("Welcome home, $petName! +12 Saya", true))
    }

    fun careForPet(life: SavedLife, vetVisit: Boolean): ActionOutcome {
        val extra = life.extraState()
        val pet = extra.pet ?: return ActionOutcome(life, StatDeltaFeedback("Wala ka pang alagang pet!", false))
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        val actionKey = if (vetVisit) "pet_vet" else "pet_care"
        val maxUses = if (vetVisit) 1 else 2
        if (extra.remainingUses(actionKey, maxUses) <= 0) {
            return ActionOutcome(
                life,
                StatDeltaFeedback(
                    if (vetVisit) "Na-checkup na sa vet si ${pet.name} ngayong taon!" else "Busog at pagod na si ${pet.name} (2/2 ngayong taon)!",
                    false
                )
            )
        }
        val cost = if (vetVisit) 1_800L else 450L
        if (life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ${formatPesos(cost)} para kay ${pet.name}.", false))
        }
        val updatedPet = if (vetVisit) {
            pet.copy(health = 100, happiness = (pet.happiness + 10).coerceAtMost(100))
        } else {
            pet.copy(
                happiness = (pet.happiness + 22).coerceAtMost(100),
                health = (pet.health + 8).coerceAtMost(100)
            )
        }
        val updatedExtra = extra.copy(pet = updatedPet).withActionUsed(actionKey)
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.LIFE,
            if (vetVisit) {
                "Dinala mo sa vet si ${pet.name} (${formatPesos(cost)}). Healthy at kumpleto bakuna na!"
            } else {
                "Pinakain ng dog/cat food at pinasyal mo si ${pet.name} (${formatPesos(cost)})! Tuwang-tuwa!"
            }
        ).encode()
        val updated = syncMilestones(
            life.copy(
                cashPesos = life.cashPesos - cost,
                happiness = (life.happiness + if (vetVisit) 5 else 9).coerceIn(0L, 100L),
                health = (life.health + if (vetVisit) 1 else 4).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            )
        ).first
        val fb = if (vetVisit) "${pet.name} Vet Checkup Done! Health 100%" else "${pet.name} Happy (${updatedPet.happiness}%)! +9 Saya"
        return ActionOutcome(updated, StatDeltaFeedback(fb, true))
    }

    // --- SCHOOL ORGS, BARKADA & UAAP/NCAA VARSITY ---

    fun joinSchoolClub(life: SavedLife, club: SchoolClubType): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (life.age < 12L || life.age > 23L) {
            return ActionOutcome(life, StatDeltaFeedback("Para sa High School at College students (Edad 12–23) ang School Orgs!", false))
        }
        if (extra.schoolClub == club) {
            return ActionOutcome(life, StatDeltaFeedback("Member ka na ng ${club.label}!", true))
        }
        val updatedExtra = extra.copy(schoolClub = club, clubYears = extra.clubYears.coerceAtLeast(1))
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.SCHOOL,
            "SUMALI SA ORG! Official member ka na ng ${club.label}! Dagdag stats taon-taon at unlock ng special career!"
        ).encode()
        return ActionOutcome(
            life.copy(
                happiness = (life.happiness + 8).coerceIn(0L, 100L),
                looks = (life.looks + 4).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            StatDeltaFeedback("Joined ${club.label}!", true)
        )
    }

    // --- TRAVEL, STAYCATIONS & OFW DUAL CITIZENSHIP ---

    fun goOnTravel(life: SavedLife, dest: TravelDestination): ActionOutcome {
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka — bawal bumiyahe!", false))
        if (extra.remainingUses("travel", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Ubos na ang VL leaves mo ngayong taon (2/2 trips) — mag-+1 Taon muna!", false))
        }
        if (dest.requiresPassport && ValidIdType.PASSPORT !in extra.ownedIds) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng DFA Passport (sa Bayarin tab) para sa ${dest.label}!", false))
        }
        if (life.cashPesos < dest.costPesos) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ${formatPesos(dest.costPesos)} para sa ${dest.label}.", false))
        }
        val updatedExtra = extra.copy(travelsCount = extra.travelsCount + 1).withActionUsed("travel")
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.CULTURE,
            "TRAVEL GOALS! Nagbakasyon ka sa ${dest.label} (${formatPesos(dest.costPesos)})! Puno ng memories at Instagram photos!"
        ).encode()
        val updated = syncMilestones(
            life.copy(
                cashPesos = life.cashPesos - dest.costPesos,
                happiness = (life.happiness + dest.happinessGain).coerceIn(0L, 100L),
                health = (life.health + dest.healthGain).coerceIn(0L, 100L),
                looks = (life.looks + dest.looksGain).coerceIn(0L, 100L),
                familyTies = (life.familyTies + dest.familyGain).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            )
        ).first
        return ActionOutcome(
            updated,
            StatDeltaFeedback("${dest.label}! +${dest.happinessGain} Saya • +${dest.healthGain} Health", true)
        )
    }

    fun applyDualCitizenship(life: SavedLife): ActionOutcome {
        val extra = life.extraState()
        if (extra.hasDualCitizenship) return ActionOutcome(life, StatDeltaFeedback("Dual Citizen ka na!", true))
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (extra.hasCriminalRecord) return ActionOutcome(life, StatDeltaFeedback("Hindi pumapasa sa immigration ang may criminal record!", false))
        if (ValidIdType.PASSPORT !in extra.ownedIds) return ActionOutcome(life, StatDeltaFeedback("Kailangan ng DFA Passport!", false))
        if (extra.yearsAbroad < 5) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan 5+ taon nang OFW abroad (ngayon: ${extra.yearsAbroad}/5 yrs).", false))
        }
        val fee = 120_000L
        if (life.cashPesos < fee) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ₱120,000 immigration processing fee!", false))
        }
        val salaryBonus = if (life.workingAbroad) (life.monthlySalaryPesos * 0.25).toLong() else 0L
        val updatedExtra = extra.copy(hasDualCitizenship = true)
        val log = JournalEntry(
            life.age.toInt(),
            EventCategory.WORK,
            "PR / DUAL CITIZENSHIP APPROVED! Global Pinoy ka na! Na-petition mo ang pamilya mo" +
                (if (salaryBonus > 0L) " at tumaas ang sahod mo ng +${formatPesos(salaryBonus)}/mo!" else "!")
        ).encode()
        val updated = syncMilestones(
            life.copy(
                cashPesos = life.cashPesos - fee,
                monthlySalaryPesos = (life.monthlySalaryPesos + salaryBonus).coerceAtMost(10_000_000L),
                happiness = (life.happiness + 18).coerceIn(0L, 100L),
                familyTies = (life.familyTies + 15).coerceIn(0L, 100L),
                journalEntries = life.withExtraState(updatedExtra, log)
            ),
            explicitUnlock = PinoyMilestone.GLOBAL_PINOY
        ).first
        return ActionOutcome(updated, StatDeltaFeedback("DUAL CITIZEN APPROVED! +18 Saya • Global Pinoy!", true))
    }

    // --- PINOY LIFE MILESTONES & TROPHY CASE ---

    fun syncMilestones(
        life: SavedLife,
        explicitUnlock: PinoyMilestone? = null
    ): Pair<SavedLife, List<PinoyMilestone>> {
        val extra = life.extraState()
        val unlocked = extra.milestones.toMutableSet()
        val newlyUnlocked = mutableListOf<PinoyMilestone>()

        fun check(milestone: PinoyMilestone, condition: Boolean) {
            if (condition && milestone !in unlocked) {
                unlocked.add(milestone)
                newlyUnlocked.add(milestone)
            }
        }

        if (explicitUnlock != null) check(explicitUnlock, true)
        check(PinoyMilestone.FIRST_MILYONARYO, life.netWorthPesos() >= 1_000_000L)
        check(PinoyMilestone.BOARD_PASSER, life.prcLicensed)
        check(PinoyMilestone.COMPLETE_IDS, extra.ownedIds.size >= ValidIdType.entries.size)
        check(PinoyMilestone.PAUPAHAN_TYCOON, extra.properties.size >= 2)
        check(PinoyMilestone.PET_LOVER, (extra.pet?.happiness ?: 0) >= 90)
        check(PinoyMilestone.SANA_ALL, life.partnerName.isNotBlank() && life.familyTies >= 90L)
        check(PinoyMilestone.VIRAL_VLOGGER, extra.vloggerFollowers >= 100_000L)
        check(
            PinoyMilestone.FAME_STAR,
            life.careerId in setOf("PRO_PBA_PLAYER", "PRO_ESPORTS", "OPM_ARTISTA", "SENATOR", "STARTUP_FOUNDER")
        )
        check(PinoyMilestone.GLOBAL_PINOY, extra.hasDualCitizenship)
        check(PinoyMilestone.DYNASTY_LEGACY, extra.generation >= 2)
        check(
            PinoyMilestone.DEBT_FREE_PINOY,
            life.age >= 18L && life.debt56Pesos == 0L && extra.bankLoanPesos == 0L && life.cashPesos >= 250_000L
        )
        check(PinoyMilestone.HEALTH_BUFF, life.age >= 50L && life.health >= 85L)
        check(
            PinoyMilestone.GENEROUS_ANAK,
            (life.padala() == com.example.model.PadalaTier.BREADWINNER || life.padala() == com.example.model.PadalaTier.GENEROUS) &&
                life.familyTies >= 95L
        )
        check(PinoyMilestone.CREDIT_VIP, extra.creditScore >= 760)

        if (newlyUnlocked.isEmpty()) return life to emptyList()

        val logs = newlyUnlocked.map { m ->
            JournalEntry(
                life.age.toInt(),
                EventCategory.CULTURE,
                "MEDALYA UNLOCKED: '${m.title}' — ${m.subtitle}"
            ).encode()
        }
        val nextExtra = extra.copy(milestones = unlocked)
        return life.copy(
            journalEntries = life.withExtraState(nextExtra, *logs.toTypedArray())
        ) to newlyUnlocked
    }

    // --- MULTI-GENERATION LEGACY ("CONTINUE AS YOUR ANAK") ---

    fun createNextGenerationLife(
        userId: String,
        parentLife: SavedLife,
        child: PersonRelationship
    ): SavedLife {
        val parentExtra = parentLife.extraState()
        val parentPeople = PinoyRelationshipEngine.resolveRelationships(parentLife)
        val livingChildrenCount = parentPeople.count { it.role == RelationshipRole.CHILD && it.alive }.coerceAtLeast(1)

        val totalLiquid = (parentLife.cashPesos + parentExtra.mp2BalancePesos + parentExtra.digitalBankPesos).coerceAtLeast(0L)
        val inheritedCash = (totalLiquid / livingChildrenCount).coerceAtLeast(5_000L).coerceAtMost(999_999_999L)
        val childAge = child.age.coerceIn(6, 55)
        val stage = StartingAgeStage.forAge(childAge)

        val inheritedHousing = if (parentLife.housing() == HousingTier.OWN_HOUSE) HousingTier.OWN_HOUSE else HousingTier.PARENTS_HOUSE
        val nextExtra = PinoyExtraState(
            ownedIds = if (childAge >= 18) setOf(ValidIdType.NATIONAL_ID) else emptySet(),
            vehicle = if (childAge >= 18) parentExtra.vehicle else VehicleTier.COMMUTE,
            extraNegosyo = parentExtra.extraNegosyo,
            generation = parentExtra.generation + 1,
            properties = parentExtra.properties,
            milestones = parentExtra.milestones + PinoyMilestone.DYNASTY_LEGACY
        )

        // Build child's relationship roster preserving deceased parent + remaining spouse + siblings!
        val nextPeople = mutableListOf<PersonRelationship>()
        nextPeople.add(
            PersonRelationship(
                id = "gen_parent_${UUID.randomUUID().toString().take(5)}",
                name = parentLife.characterName,
                role = if (parentLife.gender == GenderOption.FEMALE.name) RelationshipRole.MOTHER else RelationshipRole.FATHER,
                age = parentLife.age.toInt(),
                relationship = child.relationship,
                generosity = 80,
                craziness = 30,
                alive = false
            )
        )
        parentPeople.firstOrNull { it.role.isRomanticActive() && it.alive }?.let { otherParent ->
            nextPeople.add(
                otherParent.copy(
                    id = "gen_parent2_${UUID.randomUUID().toString().take(5)}",
                    role = if (parentLife.gender == GenderOption.FEMALE.name) RelationshipRole.FATHER else RelationshipRole.MOTHER,
                    relationship = Random.nextInt(70, 95)
                )
            )
        }
        parentPeople.filter { it.role == RelationshipRole.CHILD && it.id != child.id }.forEach { sib ->
            nextPeople.add(
                sib.copy(
                    id = "gen_sib_${UUID.randomUUID().toString().take(5)}",
                    role = RelationshipRole.SIBLING,
                    relationship = Random.nextInt(60, 90)
                )
            )
        }
        // Add a fresh barkada for the new generation
        nextPeople.add(
            PersonRelationship(
                id = "gen_frd_${UUID.randomUUID().toString().take(5)}",
                name = "${PinoyCatalog.friendFirstNames.random()} ${PinoyCatalog.surnames.random()}",
                role = RelationshipRole.FRIEND,
                age = childAge,
                relationship = Random.nextInt(65, 85),
                generosity = 55,
                craziness = 50,
                alive = true
            )
        )

        val (edu, degree, careerTitle) = when (stage) {
            StartingAgeStage.CHILD -> Triple(EducationLevel.ELEMENTARY, "NONE", "Grade School Student")
            StartingAgeStage.TEEN -> Triple(EducationLevel.HIGH_SCHOOL, "NONE", "High School Student")
            StartingAgeStage.YOUNG_ADULT -> Triple(EducationLevel.HIGH_SCHOOL, "NONE", "SHS Graduate (Gen ${nextExtra.generation})")
            else -> {
                val deg = PinoyCatalog.degrees.random().name
                Triple(EducationLevel.GRADUATE, deg, "Fresh Graduate ($deg)")
            }
        }

        val hasLivingParent = nextPeople.any { (it.role == RelationshipRole.MOTHER || it.role == RelationshipRole.FATHER) && it.alive }
        val log = JournalEntry(
            age = childAge,
            category = EventCategory.FAMILY,
            text = "GENERATION ${nextExtra.generation}: Itinuloy mo ang pamana ni ${parentLife.characterName}! Nagmana ka ng ${formatPesos(inheritedCash)}" +
                (if (inheritedHousing == HousingTier.OWN_HOUSE) ", sariling bahay" else "") +
                (if (parentExtra.properties.isNotEmpty()) ", ${parentExtra.properties.size} paupahan property" else "") +
                (if (parentLife.sariSariLevel > 0L) ", at Sari-Sari Store Level ${parentLife.sariSariLevel}" else "") + "!"
        ).encode()

        val base = SavedLife(
            userId = userId,
            characterName = child.name.take(40),
            gender = GenderOption.entries.random().name,
            hometown = parentLife.hometown,
            familyTier = parentLife.familyTier,
            age = childAge.toLong(),
            alive = true,
            health = Random.nextInt(80, 98).toLong(),
            happiness = 78L,
            smarts = Random.nextInt(62, 90).toLong(),
            looks = Random.nextInt(60, 92).toLong(),
            familyTies = 85L,
            cashPesos = inheritedCash,
            housingTier = inheritedHousing.name,
            electricTier = ElectricTier.ELECTRIC_FAN.name,
            wifiTier = WifiTier.FIBER_PLAN.name,
            padalaTier = PadalaTier.NONE.name,
            educationLevel = edu.name,
            schoolType = SchoolType.PUBLIC.name,
            degree = degree,
            careerId = if (childAge < 18) "STUDENT" else "UNEMPLOYED",
            careerTitle = careerTitle,
            sariSariLevel = parentLife.sariSariLevel,
            parentsAlive = hasLivingParent
        )
        return base.copy(
            journalEntries = base.withJournalAndRelationships(
                visibleEntries = listOf(log),
                relationships = nextPeople,
                extraOverride = nextExtra
            )
        )
    }
}
