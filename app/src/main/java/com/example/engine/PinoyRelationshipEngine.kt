package com.example.engine

import com.example.model.DatingCandidate
import com.example.model.EventCategory
import com.example.model.FamilyTier
import com.example.model.JournalEntry
import com.example.model.PadalaTier
import com.example.model.PersonRelationship
import com.example.model.PinoyExtraState
import com.example.model.RelationshipAction
import com.example.model.RelationshipRole
import com.example.model.SavedLife
import com.example.model.StatDeltaFeedback
import com.example.model.ValidIdType
import com.example.model.formatPesos
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

data class RelationshipYearResult(
    val people: List<PersonRelationship>,
    val parentsAlive: Boolean,
    val partnerName: String,
    val childrenCount: Long,
    val familyTiesDelta: Int,
    val happinessDelta: Int,
    val inheritancePesos: Long
)

object PinoyRelationshipEngine {

    private fun extractSurname(fullName: String): String {
        val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (parts.size >= 2) parts.drop(1).joinToString(" ") else "Dela Cruz"
    }

    private fun newId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().take(6)}"

    fun createInitialRelationships(
        characterName: String,
        startingAge: Int,
        familyTier: FamilyTier
    ): List<PersonRelationship> {
        val surname = extractSurname(characterName)
        val baseFamily = (76 + familyTier.familyBonus).coerceIn(50, 96)
        val baseGenerosity = when (familyTier) {
            FamilyTier.MAY_KAYA -> 78
            FamilyTier.WORKING_CLASS -> 60
            FamilyTier.ISKOLAR -> 48
        }

        val momAge = (startingAge + Random.nextInt(23, 31)).coerceAtMost(90)
        val dadAge = (startingAge + Random.nextInt(25, 34)).coerceAtMost(92)
        val momAlive = !(startingAge >= 45 && Random.nextInt(100) < 25)
        val dadAlive = !(startingAge >= 45 && Random.nextInt(100) < 35)

        val momName = "${PinoyCatalog.motherFirstNames.random()} $surname"
        val dadName = "${PinoyCatalog.fatherFirstNames.random()} $surname"

        val list = mutableListOf(
            PersonRelationship(
                id = newId("mom"),
                name = momName,
                role = RelationshipRole.MOTHER,
                age = momAge,
                relationship = (baseFamily + Random.nextInt(-6, 8)).coerceIn(40, 100),
                generosity = (baseGenerosity + Random.nextInt(-10, 16)).coerceIn(25, 98),
                craziness = Random.nextInt(15, 55),
                alive = momAlive
            ),
            PersonRelationship(
                id = newId("dad"),
                name = dadName,
                role = RelationshipRole.FATHER,
                age = dadAge,
                relationship = (baseFamily + Random.nextInt(-10, 6)).coerceIn(35, 100),
                generosity = (baseGenerosity + Random.nextInt(-12, 14)).coerceIn(20, 95),
                craziness = Random.nextInt(15, 60),
                alive = dadAlive
            )
        )

        // 1 to 2 siblings
        val siblingCount = Random.nextInt(1, 3)
        val usedSiblings = mutableSetOf<String>()
        repeat(siblingCount) { idx ->
            val first = PinoyCatalog.siblingFirstNames.filterNot { it in usedSiblings }.random()
            usedSiblings.add(first)
            val offset = if (idx == 0) Random.nextInt(2, 6) else -Random.nextInt(1, 5)
            val sibAge = (startingAge + offset).coerceIn(1, 80)
            list.add(
                PersonRelationship(
                    id = newId("sib"),
                    name = "$first $surname",
                    role = RelationshipRole.SIBLING,
                    age = sibAge,
                    relationship = Random.nextInt(55, 90),
                    generosity = Random.nextInt(35, 75),
                    craziness = Random.nextInt(25, 80),
                    alive = true
                )
            )
        }

        // 1 to 2 barkada / classmates
        val friendCount = if (startingAge >= 12) 2 else 1
        val usedFriends = mutableSetOf<String>()
        repeat(friendCount) {
            val first = PinoyCatalog.friendFirstNames.filterNot { it in usedFriends }.random()
            usedFriends.add(first)
            val friendSurname = PinoyCatalog.surnames.random()
            list.add(
                PersonRelationship(
                    id = newId("frd"),
                    name = "$first $friendSurname",
                    role = RelationshipRole.FRIEND,
                    age = (startingAge + Random.nextInt(-1, 3)).coerceAtLeast(5),
                    relationship = Random.nextInt(60, 88),
                    generosity = Random.nextInt(35, 80),
                    craziness = Random.nextInt(30, 85),
                    alive = true
                )
            )
        }

        // Optional coworker if starting as a working adult or midlife
        if (startingAge >= 22) {
            val first = PinoyCatalog.friendFirstNames.filterNot { it in usedFriends }.random()
            val coSurname = PinoyCatalog.surnames.random()
            list.add(
                PersonRelationship(
                    id = newId("wrk"),
                    name = "$first $coSurname",
                    role = RelationshipRole.COWORKER,
                    age = (startingAge + Random.nextInt(-2, 6)).coerceAtLeast(20),
                    relationship = Random.nextInt(48, 76),
                    generosity = Random.nextInt(30, 70),
                    craziness = Random.nextInt(20, 70),
                    alive = true
                )
            )
        }

        return list
    }

    /**
     * Resolves persisted relationships or deterministically upgrades legacy saves (such as lives
     * created before the BitLife Relationships update) without mutating Firestore until the next action.
     */
    fun resolveRelationships(life: SavedLife): List<PersonRelationship> {
        if (life.hasStoredRelationships()) {
            return life.storedRelationships()
        }
        val seed = (life.id.ifBlank { life.characterName }).hashCode().toLong()
        val rng = Random(seed)
        val surname = extractSurname(life.characterName)
        val age = life.age.toInt()
        val baseRel = life.familyTies.toInt().coerceIn(30, 95)

        val list = mutableListOf(
            PersonRelationship(
                id = "legacy_mom",
                name = "${PinoyCatalog.motherFirstNames[rng.nextInt(PinoyCatalog.motherFirstNames.size)]} $surname",
                role = RelationshipRole.MOTHER,
                age = (age + 26).coerceAtMost(92),
                relationship = (baseRel + 4).coerceIn(25, 100),
                generosity = 68,
                craziness = 32,
                alive = life.parentsAlive
            ),
            PersonRelationship(
                id = "legacy_dad",
                name = "${PinoyCatalog.fatherFirstNames[rng.nextInt(PinoyCatalog.fatherFirstNames.size)]} $surname",
                role = RelationshipRole.FATHER,
                age = (age + 29).coerceAtMost(95),
                relationship = (baseRel - 2).coerceIn(25, 100),
                generosity = 62,
                craziness = 38,
                alive = life.parentsAlive
            ),
            PersonRelationship(
                id = "legacy_sib",
                name = "${PinoyCatalog.siblingFirstNames[rng.nextInt(PinoyCatalog.siblingFirstNames.size)]} $surname",
                role = RelationshipRole.SIBLING,
                age = (age + 3).coerceAtLeast(1),
                relationship = (baseRel - 6).coerceIn(30, 95),
                generosity = 55,
                craziness = 50,
                alive = true
            ),
            PersonRelationship(
                id = "legacy_frd",
                name = "${PinoyCatalog.friendFirstNames[rng.nextInt(PinoyCatalog.friendFirstNames.size)]} ${PinoyCatalog.surnames[rng.nextInt(PinoyCatalog.surnames.size)]}",
                role = RelationshipRole.FRIEND,
                age = age.coerceAtLeast(6),
                relationship = 72,
                generosity = 58,
                craziness = 55,
                alive = true
            )
        )

        if (life.partnerName.isNotBlank()) {
            list.add(
                0,
                PersonRelationship(
                    id = "legacy_partner",
                    name = life.partnerName,
                    role = RelationshipRole.PARTNER,
                    age = age.coerceAtLeast(18),
                    relationship = 78,
                    generosity = 65,
                    craziness = 40,
                    alive = true,
                    yearsTogether = 1
                )
            )
        }

        val kids = life.childrenCount.toInt().coerceIn(0, 8)
        for (i in 0 until kids) {
            val babyFirst = PinoyCatalog.babyFirstNames[i % PinoyCatalog.babyFirstNames.size]
            list.add(
                PersonRelationship(
                    id = "legacy_kid_$i",
                    name = "$babyFirst $surname",
                    role = RelationshipRole.CHILD,
                    age = (i + 1).coerceAtMost(age),
                    relationship = 92,
                    generosity = 45,
                    craziness = 40,
                    alive = true
                )
            )
        }

        return list
    }

    fun ageUpRelationships(
        life: SavedLife,
        newAge: Int,
        padalaTier: PadalaTier,
        visibleLogs: MutableList<String>
    ): RelationshipYearResult {
        val current = resolveRelationships(life)
        var happinessDelta = 0
        var familyDelta = 0
        var inheritance = 0L

        val updated = current.map { person ->
            if (!person.alive) return@map person

            val nextAge = (person.age + 1).coerceAtMost(115)
            val nextYears = if (person.role.isRomanticActive() || person.role == RelationshipRole.FRIEND || person.role == RelationshipRole.COWORKER) {
                person.yearsTogether + 1
            } else {
                person.yearsTogether
            }

            // Natural annual relationship drift
            val drift = when (person.role) {
                RelationshipRole.MOTHER, RelationshipRole.FATHER -> {
                    if (newAge >= 18) padalaTier.familyDeltaPerYear.coerceIn(-4, 6) else 1
                }
                RelationshipRole.SIBLING -> if (newAge >= 18 && padalaTier != PadalaTier.NONE) 1 else -1
                RelationshipRole.PARTNER, RelationshipRole.FIANCE, RelationshipRole.SPOUSE -> -2
                RelationshipRole.CHILD -> if (nextAge <= 12) 1 else -1
                RelationshipRole.FRIEND, RelationshipRole.COWORKER -> -2
                RelationshipRole.EX -> 0
            }
            var nextRel = (person.relationship + drift).coerceIn(0, 100)
            var nextRole = person.role

            // Mortality check for elderly loved ones
            val deathChance = when {
                nextAge >= 96 -> 100
                nextAge >= 78 -> (nextAge - 74) * 6
                nextAge >= 68 -> (nextAge - 66) * 3
                else -> 0
            }
            if (deathChance > 0 && Random.nextInt(100) < deathChance) {
                happinessDelta -= if (person.role.isImmediateFamily() || person.role.isRomanticActive()) 16 else 8
                val pamana = if (person.role == RelationshipRole.MOTHER || person.role == RelationshipRole.FATHER) {
                    when (life.familyBackground()) {
                        FamilyTier.MAY_KAYA -> Random.nextLong(60_000L, 180_000L)
                        FamilyTier.WORKING_CLASS -> Random.nextLong(15_000L, 50_000L)
                        FamilyTier.ISKOLAR -> Random.nextLong(3_000L, 12_000L)
                    }
                } else {
                    0L
                }
                inheritance += pamana
                val pamanaText = if (pamana > 0L) " Nag-iwan siya ng pamana na ${formatPesos(pamana)}." else ""
                visibleLogs.add(
                    JournalEntry(
                        newAge,
                        EventCategory.FAMILY,
                        "Pumanaw na si ${person.role.label} ${person.name} sa edad na $nextAge.$pamanaText"
                    ).encode()
                )
                return@map person.copy(
                    age = nextAge,
                    alive = false,
                    yearsTogether = nextYears
                )
            }

            // Romantic anniversary celebrations!
            if (person.role.isRomanticActive() && nextYears in setOf(5, 10, 20, 25)) {
                val annivLabel = when (nextYears) {
                    25 -> "Silver Anniversary (25 Years!)"
                    else -> "${nextYears}th Anniversary"
                }
                nextRel = (nextRel + 10).coerceIn(0, 100)
                happinessDelta += 8
                visibleLogs.add(
                    JournalEntry(
                        newAge,
                        EventCategory.FAMILY,
                        "Happy $annivLabel niyo ni ${person.name}! Nag-celebrate kayo nang masaya (+8 Saya)!"
                    ).encode()
                )
            }

            // Romantic breakup risk if partner relationship drops dangerously low
            if (person.role.isRomanticActive() && nextRel < 15 && Random.nextInt(100) < 60) {
                nextRole = RelationshipRole.EX
                nextRel = nextRel.coerceAtMost(10)
                happinessDelta -= 14
                visibleLogs.add(
                    JournalEntry(
                        newAge,
                        EventCategory.FAMILY,
                        "Nakipaghiwalay na sa'yo si ${person.name} dahil nanlamig na raw ang relasyon niyo."
                    ).encode()
                )
            }

            person.copy(
                role = nextRole,
                age = nextAge,
                relationship = nextRel,
                yearsTogether = nextYears
            )
        }

        val livingParents = updated.any { (it.role == RelationshipRole.MOTHER || it.role == RelationshipRole.FATHER) && it.alive }
        val activePartner = updated.firstOrNull { it.alive && it.role.isRomanticActive() }?.name.orEmpty()
        val childCount = updated.count { it.role == RelationshipRole.CHILD }.toLong()

        val livingFamily = updated.filter { it.alive && (it.role.isImmediateFamily() || it.role.isRomanticActive()) }
        if (livingFamily.isNotEmpty()) {
            val avg = livingFamily.map { it.relationship }.average().roundToInt()
            familyDelta = ((avg - life.familyTies.toInt()) / 4).coerceIn(-6, 6)
        }

        return RelationshipYearResult(
            people = updated,
            parentsAlive = livingParents,
            partnerName = activePartner,
            childrenCount = childCount,
            familyTiesDelta = familyDelta,
            happinessDelta = happinessDelta,
            inheritancePesos = inheritance
        )
    }

    fun generateDatingCandidates(life: SavedLife): List<DatingCandidate> {
        val playerAge = life.age.toInt().coerceAtLeast(18)
        val existingNames = resolveRelationships(life).map { it.name }.toSet()
        val picked = mutableListOf<DatingCandidate>()
        val usedFirst = mutableSetOf<String>()
        repeat(3) {
            val first = PinoyCatalog.partnerNames.filterNot { it in usedFirst }.randomOrNull()
                ?: PinoyCatalog.partnerNames.random()
            usedFirst.add(first)
            val fullName = "$first ${PinoyCatalog.surnames.random()}".let {
                if (it in existingNames) "$first ${PinoyCatalog.surnames.random()}" else it
            }
            val minAge = (playerAge - 4).coerceAtLeast(18)
            val maxAge = (playerAge + 5).coerceAtMost(75)
            picked.add(
                DatingCandidate(
                    id = newId("date"),
                    name = fullName,
                    age = Random.nextInt(minAge, maxAge + 1),
                    job = PinoyCatalog.datingJobs.random(),
                    looks = Random.nextInt(45, 96),
                    generosity = Random.nextInt(30, 95),
                    craziness = Random.nextInt(15, 85)
                )
            )
        }
        return picked
    }

    fun askOutCandidate(life: SavedLife, candidate: DatingCandidate): ActionOutcome {
        if (!life.alive) return ActionOutcome(life, StatDeltaFeedback("Tapos na ang buhay na ito.", false))
        if (life.age < 18L) {
            return ActionOutcome(life, StatDeltaFeedback("Aral muna sabi ni Mama! Edad 18+ bago mag-jowa.", false))
        }
        val people = resolveRelationships(life).toMutableList()
        val existingPartner = people.firstOrNull { it.alive && it.role.isRomanticActive() }
        if (existingPartner != null) {
            return ActionOutcome(
                life,
                StatDeltaFeedback("May ${existingPartner.role.label} ka na (${existingPartner.name})! Loyal muna!", false)
            )
        }

        val chance = (50 + life.looks.toInt() / 3 + candidate.generosity / 5).coerceIn(35, 92)
        val accepted = Random.nextInt(100) < chance
        return if (accepted) {
            val newPartner = PersonRelationship(
                id = newId("jowa"),
                name = candidate.name,
                role = RelationshipRole.PARTNER,
                age = candidate.age,
                relationship = Random.nextInt(64, 84),
                generosity = candidate.generosity,
                craziness = candidate.craziness,
                alive = true,
                yearsTogether = 0
            )
            people.add(0, newPartner)
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.FAMILY,
                "May ka-match ka! Official na kayo ni ${candidate.name} (${candidate.job}, Edad ${candidate.age})!"
            ).encode()
            val updated = syncLifeWithRelationships(
                life = life.copy(happiness = (life.happiness + 14).coerceIn(0L, 100L)),
                people = people,
                extraLogs = listOf(log)
            )
            ActionOutcome(updated, StatDeltaFeedback("Official na kayo ni ${candidate.name}! +14 Saya", true))
        } else {
            val log = JournalEntry(
                life.age.toInt(),
                EventCategory.FAMILY,
                "Sinubukan mong i-date si ${candidate.name}, pero 'seen-zoned' ka lang. Bawi next time!"
            ).encode()
            val updated = syncLifeWithRelationships(
                life = life.copy(happiness = (life.happiness - 4).coerceIn(0L, 100L)),
                people = people,
                extraLogs = listOf(log)
            )
            ActionOutcome(updated, StatDeltaFeedback("Na-friendzone ni ${candidate.name}! (-4 Saya)", false))
        }
    }

    fun makeNewFriend(life: SavedLife): ActionOutcome {
        if (!life.alive) return ActionOutcome(life, StatDeltaFeedback("Tapos na ang buhay na ito.", false))
        val extra = life.extraState()
        if (extra.isInJail) return ActionOutcome(life, StatDeltaFeedback("Nakakulong ka ngayon.", false))
        if (extra.remainingUses("friend", 2) <= 0) {
            return ActionOutcome(life, StatDeltaFeedback("Max 2 bagong tropa lang kada taon — mag-+1 Taon muna!", false))
        }
        val people = resolveRelationships(life).toMutableList()
        if (people.count { it.alive && (it.role == RelationshipRole.FRIEND || it.role == RelationshipRole.COWORKER) } >= 6) {
            return ActionOutcome(life, StatDeltaFeedback("Ang dami mo nang barkada! Alagaan muna sila.", false))
        }
        val existingNames = people.map { it.name }.toSet()
        val first = PinoyCatalog.friendFirstNames.random()
        val surname = PinoyCatalog.surnames.random()
        val fullName = if ("$first $surname" in existingNames) "${PinoyCatalog.partnerNames.random()} $surname" else "$first $surname"
        val isCoworker = life.monthlySalaryPesos > 0L && Random.nextBoolean()
        val role = if (isCoworker) RelationshipRole.COWORKER else RelationshipRole.FRIEND
        val friendAge = (life.age.toInt() + Random.nextInt(-2, 4)).coerceAtLeast(6)

        people.add(
            PersonRelationship(
                id = newId(if (isCoworker) "wrk" else "frd"),
                name = fullName,
                role = role,
                age = friendAge,
                relationship = Random.nextInt(55, 78),
                generosity = Random.nextInt(35, 85),
                craziness = Random.nextInt(25, 85),
                alive = true
            )
        )
        val contextText = if (isCoworker) {
            "Naging close kayo ng katrabaho mong si $fullName dahil sa parehong overtime at kape!"
        } else {
            "May bago kang barkada — si $fullName! Instant tropa sa lakaran!"
        }
        val log = JournalEntry(life.age.toInt(), EventCategory.FAMILY, contextText).encode()
        val updated = syncLifeWithRelationships(
            life = life.copy(happiness = (life.happiness + 6).coerceIn(0L, 100L)),
            people = people,
            extraLogs = listOf(log),
            extraOverride = extra.withActionUsed("friend")
        )
        return ActionOutcome(updated, StatDeltaFeedback("Bagong ${role.label}: $fullName! +6 Saya", true))
    }

    fun interactWithPerson(
        life: SavedLife,
        personId: String,
        action: RelationshipAction
    ): ActionOutcome {
        if (!life.alive) return ActionOutcome(life, StatDeltaFeedback("Tapos na ang buhay na ito.", false))
        val extra = life.extraState()
        val people = resolveRelationships(life).toMutableList()
        val idx = people.indexOfFirst { it.id == personId }
        if (idx == -1) return ActionOutcome(life, StatDeltaFeedback("Hindi makita ang taong ito.", false))
        val target = people[idx]

        if (!target.alive && action != RelationshipAction.VISIT_GRAVE) {
            return ActionOutcome(life, StatDeltaFeedback("Pumanaw na si ${target.name}. Bisitahin na lang ang puntod niya.", false))
        }

        val isMilestoneAction = action in setOf(
            RelationshipAction.PROPOSE,
            RelationshipAction.MARRY_CIVIL,
            RelationshipAction.MARRY_CHURCH,
            RelationshipAction.HAVE_BABY,
            RelationshipAction.BREAK_UP
        )
        val relActionKey = "r_${target.id.take(12)}"
        if (!isMilestoneAction && extra.remainingUses(relActionKey, 2) <= 0) {
            return ActionOutcome(
                life,
                StatDeltaFeedback("Nakipag-bonding ka na kay ${target.name} nang 2x ngayong taon — mag-+1 Taon muna!", false)
            )
        }

        val hasPhilHealth = ValidIdType.PHILHEALTH in extra.ownedIds
        val cost = if (action == RelationshipAction.HAVE_BABY && hasPhilHealth) {
            (action.costPesos * 0.60).toLong()
        } else {
            action.costPesos
        }
        if (cost > 0L && life.cashPesos < cost) {
            return ActionOutcome(life, StatDeltaFeedback("Kailangan ng ${formatPesos(cost)} para sa ${action.label}.", false))
        }

        val nextExtra = if (isMilestoneAction) extra else extra.withActionUsed(relActionKey)

        var cash = life.cashPesos - cost
        var health = life.health.toInt()
        var happiness = life.happiness.toInt()
        var familyTies = life.familyTies.toInt()
        var updatedPerson = target
        var feedback: StatDeltaFeedback
        val logText: String

        when (action) {
            RelationshipAction.CONVERSATION -> {
                val topics = listOf(
                    "nagkwentuhan tungkol sa chismis sa barangay",
                    "nag-usap tungkol sa mga pangarap at plano sa buhay",
                    "nagtawanan tungkol sa trending na Pinoy memes",
                    "nag-debate kung aling sisig at milk tea ang pinakamasarap"
                )
                val delta = Random.nextInt(6, 13)
                updatedPerson = target.copy(relationship = (target.relationship + delta).coerceIn(0, 100))
                happiness += 3
                logText = "Kinausap mo si ${target.role.label} ${target.name} — ${topics.random()}!"
                feedback = StatDeltaFeedback("${target.name}: +$delta Relasyon • +3 Saya", true)
            }

            RelationshipAction.SPEND_TIME -> {
                val activities = listOf(
                    "nag-milk tea at window shopping sa mall",
                    "nag-videoke hanggang mapaos",
                    "kumain ng street food (fishball, kwek-kwek, at gulaman)",
                    "nanood ng pelikula at nagkwentuhan buong hapon"
                )
                val delta = Random.nextInt(10, 17)
                updatedPerson = target.copy(relationship = (target.relationship + delta).coerceIn(0, 100))
                happiness += 6
                if (target.role.isImmediateFamily()) familyTies += 4
                logText = "Nag-bonding kayo ni ${target.name} — ${activities.random()}!"
                feedback = StatDeltaFeedback("Bonding with ${target.name}: +$delta Relasyon • +6 Saya", true)
            }

            RelationshipAction.COMPLIMENT -> {
                val liked = Random.nextInt(100) >= (target.craziness / 5)
                val delta = if (liked) Random.nextInt(5, 12) else -3
                updatedPerson = target.copy(relationship = (target.relationship + delta).coerceIn(0, 100))
                happiness += if (liked) 3 else -1
                logText = if (liked) {
                    "Pinuri mo si ${target.name} — kilig na kilig at tuwang-tuwa siya!"
                } else {
                    "Pinuri mo si ${target.name}, pero akala niya may kailangan ka lang daw!"
                }
                feedback = StatDeltaFeedback(
                    if (liked) "${target.name}: +$delta Relasyon" else "Duda si ${target.name} ($delta Relasyon)",
                    liked
                )
            }

            RelationshipAction.GIVE_GIFT -> {
                val gifts = listOf("box ng ensaymada", "pabango", "bagong sapatos", "special food basket", "cake")
                val delta = Random.nextInt(15, 25)
                updatedPerson = target.copy(relationship = (target.relationship + delta).coerceIn(0, 100))
                happiness += 5
                if (target.role.isImmediateFamily()) familyTies += 5
                logText = "Binigyan mo ng ${gifts.random()} si ${target.name} (${formatPesos(cost)})! Sobrang na-appreciate niya!"
                feedback = StatDeltaFeedback("Regalo kay ${target.name}: +$delta Relasyon", true)
            }

            RelationshipAction.ASK_MONEY -> {
                if (target.role == RelationshipRole.CHILD && target.age < 18) {
                    return ActionOutcome(life, StatDeltaFeedback("Bata pa si ${target.name}, wala pa siyang sahod!", false))
                }
                val chance = ((target.relationship * 0.5) + (target.generosity * 0.5) - 18).roundToInt().coerceIn(8, 88)
                if (Random.nextInt(100) < chance) {
                    val maxGift = when (target.role) {
                        RelationshipRole.MOTHER, RelationshipRole.FATHER -> when (life.familyBackground()) {
                            FamilyTier.MAY_KAYA -> 15_000L
                            FamilyTier.WORKING_CLASS -> 6_000L
                            FamilyTier.ISKOLAR -> 2_500L
                        }
                        RelationshipRole.SPOUSE, RelationshipRole.PARTNER, RelationshipRole.FIANCE -> 8_000L
                        else -> 4_500L
                    }
                    val amount = Random.nextLong(1_000L, maxGift.coerceAtLeast(1_500L))
                    cash += amount
                    updatedPerson = target.copy(relationship = (target.relationship - 3).coerceIn(0, 100))
                    happiness += 4
                    logText = "Humingi ka ng tulong kay ${target.name} at binigyan ka ng ${formatPesos(amount)}!"
                    feedback = StatDeltaFeedback("Binigyan ka ni ${target.name} ng +${formatPesos(amount)}!", true)
                } else {
                    updatedPerson = target.copy(relationship = (target.relationship - 8).coerceIn(0, 100))
                    happiness -= 3
                    logText = "Humingi ka ng pera kay ${target.name}, pero tumanggi siya: 'Gipit din ako ngayon, magtipid ka!'"
                    feedback = StatDeltaFeedback("Tumanggi si ${target.name} (-8 Relasyon)", false)
                }
            }

            RelationshipAction.ARGUE -> {
                val drop = Random.nextInt(18, 29)
                val newRel = (target.relationship - drop).coerceIn(0, 100)
                val retaliated = target.craziness >= 68 && Random.nextInt(100) < 40
                happiness -= 6
                if (retaliated) health -= 5
                if (target.role.isImmediateFamily()) familyTies -= 6

                if (target.role.isRomanticActive() && newRel < 15) {
                    updatedPerson = target.copy(role = RelationshipRole.EX, relationship = newRel)
                    happiness -= 10
                    logText = "Nagkaroon kayo ng matinding away ni ${target.name} — nakipaghiwalay na siya sa'yo!"
                    feedback = StatDeltaFeedback("Nag-break na kayo ni ${target.name}!", false)
                } else {
                    updatedPerson = target.copy(relationship = newRel)
                    logText = if (retaliated) {
                        "Nag-away kayo ni ${target.name} at nagkasigawan nang malala! (-$drop Relasyon, -5 Health)"
                    } else {
                        "Nagkatampuhan at nag-away kayo ni ${target.name}. (-$drop Relasyon)"
                    }
                    feedback = StatDeltaFeedback("Away kay ${target.name}: -$drop Relasyon", false)
                }
            }

            RelationshipAction.DATE -> {
                val delta = Random.nextInt(14, 22)
                updatedPerson = target.copy(relationship = (target.relationship + delta).coerceIn(0, 100))
                happiness += 10
                familyTies += 4
                logText = "Nag-romantic samgyupsal at coffee date kayo ni ${target.name}! Kilig overload!"
                feedback = StatDeltaFeedback("Kilig date with ${target.name}: +$delta Relasyon • +10 Saya", true)
            }

            RelationshipAction.PROPOSE -> {
                if (life.age < 18L) {
                    return ActionOutcome(life, StatDeltaFeedback("Edad 18+ bago mag-propose!", false))
                }
                if (target.role != RelationshipRole.PARTNER) {
                    return ActionOutcome(life, StatDeltaFeedback("Engaged o kasal na kayo ni ${target.name}!", false))
                }
                val accepted = target.relationship >= 60 && Random.nextInt(100) < (target.relationship + 12)
                if (accepted) {
                    updatedPerson = target.copy(
                        role = RelationshipRole.FIANCE,
                        relationship = (target.relationship + 16).coerceIn(0, 100)
                    )
                    happiness += 18
                    familyTies += 8
                    logText = "SHE/HE SAID YES!! Nag-propose ka kay ${target.name} at engaged na kayo!"
                    feedback = StatDeltaFeedback("ENGAGED with ${target.name}! +18 Saya", true)
                } else {
                    cash += cost / 2 // returned ring
                    updatedPerson = target.copy(relationship = (target.relationship - 14).coerceIn(0, 100))
                    happiness -= 12
                    logText = "Nag-propose ka kay ${target.name}, pero sabi niya 'Hindi pa ako ready...' (Na-refund kalahati ng singsing)."
                    feedback = StatDeltaFeedback("Tinanggihan ang proposal (-14 Relasyon)", false)
                }
            }

            RelationshipAction.MARRY_CIVIL, RelationshipAction.MARRY_CHURCH -> {
                if (target.role != RelationshipRole.FIANCE && target.role != RelationshipRole.PARTNER) {
                    return ActionOutcome(life, StatDeltaFeedback("Kasal na kayo ni ${target.name}!", false))
                }
                val isGrand = action == RelationshipAction.MARRY_CHURCH
                updatedPerson = target.copy(
                    role = RelationshipRole.SPOUSE,
                    relationship = (target.relationship + if (isGrand) 25 else 16).coerceIn(0, 100)
                )
                happiness += if (isGrand) 26 else 18
                familyTies += if (isGrand) 20 else 12
                logText = if (isGrand) {
                    "MABUHAY ANG BAGONG KASAL! Grand church wedding + lechon reception niyo ni ${target.name}! Buong angkan umiyak sa tuwa!"
                } else {
                    "MABUHAY ANG BAGONG KASAL! Simple pero puno ng pagmamahal ang civil wedding niyo ni ${target.name}!"
                }
                feedback = StatDeltaFeedback("Kasal na kayo ni ${target.name}! +${if (isGrand) 26 else 18} Saya", true)
            }

            RelationshipAction.HAVE_BABY -> {
                if (!target.role.isRomanticActive()) {
                    return ActionOutcome(life, StatDeltaFeedback("Partner o asawa lang ang pwedeng kasama magka-baby!", false))
                }
                if (life.childrenCount >= 8L) {
                    return ActionOutcome(life, StatDeltaFeedback("Ang dami niyo nang anak — basketball team na!", false))
                }
                val surname = extractSurname(life.characterName)
                val usedKidNames = people.filter { it.role == RelationshipRole.CHILD }.map { it.name }.toSet()
                val babyFirst = PinoyCatalog.babyFirstNames.firstOrNull { "$it $surname" !in usedKidNames }
                    ?: PinoyCatalog.babyFirstNames.random()
                val babyName = "$babyFirst $surname"
                people.add(
                    PersonRelationship(
                        id = newId("kid"),
                        name = babyName,
                        role = RelationshipRole.CHILD,
                        age = 0,
                        relationship = 100,
                        generosity = Random.nextInt(40, 85),
                        craziness = Random.nextInt(25, 75),
                        alive = true
                    )
                )
                updatedPerson = target.copy(relationship = (target.relationship + 12).coerceIn(0, 100))
                happiness += 16
                familyTies += 14
                logText = "Welcome to the world, Baby $babyName! Dumagdag ang saya (at gatas/diaper budget) niyo ni ${target.name}!"
                feedback = StatDeltaFeedback("Welcome Baby $babyName! +16 Saya", true)
            }

            RelationshipAction.BREAK_UP -> {
                updatedPerson = target.copy(
                    role = RelationshipRole.EX,
                    relationship = (target.relationship - 45).coerceIn(0, 25)
                )
                happiness -= 12
                logText = "Nakipaghiwalay ka na kay ${target.name}. Masakit, pero tuloy ang Buhay Pinoy!"
                feedback = StatDeltaFeedback("Hiwalay na kayo ni ${target.name} (-12 Saya)", false)
            }

            RelationshipAction.VISIT_GRAVE -> {
                happiness += 6
                familyTies += 6
                logText = "Nag-alay ka ng bulaklak at dasal sa puntod ni ${target.role.label} ${target.name}."
                feedback = StatDeltaFeedback("Nabisita si ${target.name} (+6 Saya • +6 Pamilya)", true)
            }
        }

        people[idx] = updatedPerson
        val log = JournalEntry(life.age.toInt(), EventCategory.FAMILY, logText).encode()
        val updated = syncLifeWithRelationships(
            life = life.copy(
                cashPesos = cash.coerceIn(-50_000_000L, 999_999_999L),
                health = health.coerceIn(0, 100).toLong(),
                happiness = happiness.coerceIn(0, 100).toLong(),
                familyTies = familyTies.coerceIn(0, 100).toLong()
            ),
            people = people,
            extraLogs = listOf(log),
            extraOverride = nextExtra
        )
        return ActionOutcome(updated, feedback)
    }

    fun boostAllRelationships(
        life: SavedLife,
        familyBoost: Int,
        friendBoost: Int,
        extraLogs: List<String>,
        extraOverride: PinoyExtraState? = null
    ): SavedLife {
        val people = resolveRelationships(life).map { p ->
            if (!p.alive) return@map p
            val delta = when {
                p.role.isImmediateFamily() || p.role.isRomanticActive() -> familyBoost
                p.role == RelationshipRole.FRIEND || p.role == RelationshipRole.COWORKER -> friendBoost
                else -> 0
            }
            p.copy(relationship = (p.relationship + delta).coerceIn(0, 100))
        }
        return syncLifeWithRelationships(life, people, extraLogs, extraOverride)
    }

    fun syncLifeWithRelationships(
        life: SavedLife,
        people: List<PersonRelationship>,
        extraLogs: List<String> = emptyList(),
        extraOverride: PinoyExtraState? = null
    ): SavedLife {
        val livingParents = people.any { (it.role == RelationshipRole.MOTHER || it.role == RelationshipRole.FATHER) && it.alive }
        val activePartner = people.firstOrNull { it.alive && it.role.isRomanticActive() }?.name.orEmpty()
        val childCount = people.count { it.role == RelationshipRole.CHILD }.toLong().coerceIn(0L, 15L)
        val mergedJournal = life.withJournalAndRelationships(
            visibleEntries = life.visibleJournalRaw() + extraLogs,
            relationships = people,
            extraOverride = extraOverride
        )
        return life.copy(
            parentsAlive = livingParents,
            partnerName = activePartner,
            childrenCount = childCount,
            journalEntries = mergedJournal
        )
    }
}
