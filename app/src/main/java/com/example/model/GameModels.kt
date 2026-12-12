package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

enum class GenderOption(val label: String) {
    MALE("Lalaki"),
    FEMALE("Babae"),
    NON_BINARY("Non-Binary");

    companion object {
        fun fromRaw(raw: String): GenderOption =
            entries.firstOrNull { it.name == raw } ?: MALE
    }
}

enum class StartingAgeStage(
    val label: String,
    val ageRangeLabel: String,
    val defaultAge: Int,
    val minAge: Int,
    val maxAge: Int,
    val subtitle: String
) {
    CHILD(
        label = "Batang Paslit",
        ageRangeLabel = "Edad 6–11",
        defaultAge = 6,
        minAge = 6,
        maxAge = 11,
        subtitle = "Classic start — Grade School, baon, at simula sa pagkabata."
    ),
    TEEN(
        label = "High School / Teen",
        ageRangeLabel = "Edad 12–17",
        defaultAge = 14,
        minAge = 12,
        maxAge = 17,
        subtitle = "Barkada, crush, exam stress, at prep para sa college."
    ),
    YOUNG_ADULT(
        label = "Young Adult",
        ageRangeLabel = "Edad 18–21",
        defaultAge = 18,
        minAge = 18,
        maxAge = 21,
        subtitle = "SHS grad — rekta College, TESDA, BPO, o Dating!"
    ),
    ADULT(
        label = "Working Adult",
        ageRangeLabel = "Edad 22–34",
        defaultAge = 24,
        minAge = 22,
        maxAge = 34,
        subtitle = "College grad na — handa sa karera, bills, at pagpapakasal."
    ),
    MIDLIFE(
        label = "Tito / Tita Era",
        ageRangeLabel = "Edad 35–55",
        defaultAge = 38,
        minAge = 35,
        maxAge = 55,
        subtitle = "May ipon at experience — negosyo, OFW, o midlife plot twist!"
    );

    companion object {
        fun forAge(age: Int): StartingAgeStage =
            entries.firstOrNull { age in it.minAge..it.maxAge }
                ?: if (age < 6) CHILD else MIDLIFE
    }
}

enum class RelationshipSection(val title: String) {
    ROMANCE("Pag-ibig"),
    FAMILY("Pamilya"),
    CHILDREN("Mga Anak"),
    FRIENDS("Barkada & Kaibigan"),
    EXES("Mga Ex")
}

enum class RelationshipRole(
    val label: String,
    val section: RelationshipSection
) {
    MOTHER("Nanay", RelationshipSection.FAMILY),
    FATHER("Tatay", RelationshipSection.FAMILY),
    SIBLING("Kapatid", RelationshipSection.FAMILY),
    PARTNER("Jowa", RelationshipSection.ROMANCE),
    FIANCE("Fiancé(e)", RelationshipSection.ROMANCE),
    SPOUSE("Asawa", RelationshipSection.ROMANCE),
    EX("Ex", RelationshipSection.EXES),
    CHILD("Anak", RelationshipSection.CHILDREN),
    FRIEND("Barkada", RelationshipSection.FRIENDS),
    COWORKER("Katrabaho", RelationshipSection.FRIENDS);

    fun isRomanticActive(): Boolean = this == PARTNER || this == FIANCE || this == SPOUSE
    fun isImmediateFamily(): Boolean = this == MOTHER || this == FATHER || this == SIBLING || this == CHILD || this == SPOUSE

    companion object {
        fun fromRaw(raw: String): RelationshipRole =
            entries.firstOrNull { it.name == raw } ?: FRIEND
    }
}

data class PersonRelationship(
    val id: String,
    val name: String,
    val role: RelationshipRole,
    val age: Int,
    val relationship: Int,
    val generosity: Int = 55,
    val craziness: Int = 35,
    val alive: Boolean = true,
    val yearsTogether: Int = 0
)

enum class RelationshipAction(
    val label: String,
    val costPesos: Long = 0L
) {
    CONVERSATION("Kausapin / Chismis"),
    SPEND_TIME("Mag-Bonding / Lakad"),
    COMPLIMENT("Puriin / Lambing"),
    GIVE_GIFT("Bigyan ng Regalo", 1_500L),
    ASK_MONEY("Humingi ng Pera / Pautang"),
    ARGUE("Makipag-Away / Asarin"),
    DATE("Mag-Date (Samgyup/Sine)", 1_500L),
    PROPOSE("Mag-Propose (Singsing)", 15_000L),
    MARRY_CIVIL("Civil Wedding", 15_000L),
    MARRY_CHURCH("Church & Lechon Kasal", 65_000L),
    HAVE_BABY("Magka-Baby (Hospital)", 20_000L),
    BREAK_UP("Makipag-Hiwalay"),
    VISIT_GRAVE("Mag-alay ng Bulaklak")
}

data class DatingCandidate(
    val id: String,
    val name: String,
    val age: Int,
    val job: String,
    val looks: Int,
    val generosity: Int,
    val craziness: Int
)

const val REL_META_PREFIX = "__REL_V1__|"

object RelationshipCodec {
    private fun sanitize(text: String): String =
        text.replace("~", "-").replace(";", ",").replace("|", "-").replace("\n", " ").trim()

    fun encode(people: List<PersonRelationship>): String {
        val body = people.take(24).joinToString(";") { p ->
            listOf(
                sanitize(p.id),
                sanitize(p.name).take(32),
                p.role.name,
                p.age.coerceIn(0, 120).toString(),
                p.relationship.coerceIn(0, 100).toString(),
                p.generosity.coerceIn(0, 100).toString(),
                p.craziness.coerceIn(0, 100).toString(),
                if (p.alive) "1" else "0",
                p.yearsTogether.coerceIn(0, 100).toString()
            ).joinToString("~")
        }
        return "$REL_META_PREFIX$body"
    }

    fun decode(raw: String): List<PersonRelationship> {
        if (!raw.startsWith(REL_META_PREFIX)) return emptyList()
        val body = raw.removePrefix(REL_META_PREFIX)
        if (body.isBlank()) return emptyList()
        return body.split(";").mapNotNull { token ->
            val parts = token.split("~")
            if (parts.size < 8) return@mapNotNull null
            PersonRelationship(
                id = parts[0].ifBlank { "rel_${token.hashCode()}" },
                name = parts[1].ifBlank { "Kaibigan" },
                role = RelationshipRole.fromRaw(parts[2]),
                age = parts[3].toIntOrNull() ?: 20,
                relationship = (parts[4].toIntOrNull() ?: 50).coerceIn(0, 100),
                generosity = (parts[5].toIntOrNull() ?: 50).coerceIn(0, 100),
                craziness = (parts[6].toIntOrNull() ?: 35).coerceIn(0, 100),
                alive = parts[7] == "1",
                yearsTogether = parts.getOrNull(8)?.toIntOrNull() ?: 0
            )
        }
    }
}

enum class FamilyTier(
    val label: String,
    val subtitle: String,
    val startingCash: Long,
    val smartsBonus: Int,
    val familyBonus: Int
) {
    ISKOLAR(
        label = "Iskolar / Kayod",
        subtitle = "Simple lang ang simula, mataas ang diskarte at pangarap.",
        startingCash = 500L,
        smartsBonus = 10,
        familyBonus = 10
    ),
    WORKING_CLASS(
        label = "Middle / Sakto Lang",
        subtitle = "May kuryente, may pabaon, pero bawal magsayang ng piso.",
        startingCash = 5_000L,
        smartsBonus = 5,
        familyBonus = 5
    ),
    MAY_KAYA(
        label = "May-Kaya",
        subtitle = "Komportable ang bahay at mas madali ang private school.",
        startingCash = 35_000L,
        smartsBonus = 8,
        familyBonus = 0
    );

    companion object {
        fun fromRaw(raw: String): FamilyTier =
            entries.firstOrNull { it.name == raw } ?: WORKING_CLASS
    }
}

enum class HousingTier(
    val label: String,
    val monthlyRentPesos: Long,
    val happinessPerYear: Int,
    val description: String
) {
    PARENTS_HOUSE("Bahay ng Magulang", 0L, 1, "Libre upa pero may kasamang sermon at utos."),
    BEDSPACE("Bedspace / Boarding", 3_500L, -1, "Tipid sa upa malapit sa sakayan, shared CR."),
    APARTMENT("Apartment (2BR)", 10_500L, 2, "May privacy at sariling kusina."),
    CONDO("BGC / Makati Condo", 24_000L, 4, "Malapit sa opisina, may pool at gym."),
    OWN_HOUSE("Sariling Bahay (Pag-IBIG)", 14_500L, 5, "Amortization pero habambuhay na investment.");

    companion object {
        fun fromRaw(raw: String): HousingTier =
            entries.firstOrNull { it.name == raw } ?: PARENTS_HOUSE
    }
}

enum class ElectricTier(
    val label: String,
    val monthlyPesos: Long,
    val happinessPerYear: Int,
    val description: String
) {
    TIPID_FAN("Tipid Mode (1 Fan)", 1_400L, -2, "Patay ilaw sa umaga, electric fan sa gabi."),
    ELECTRIC_FAN("Standard Bahay", 3_200L, 0, "Ref, TV, at electric fan buong araw."),
    AIRCON_NIGHT("Inverter Aircon (Gabi)", 5_800L, 2, "Presko ang tulog kahit summer sa Maynila."),
    FULL_AIRCON("24/7 Aircon + Appliances", 10_500L, 4, "Malamig parang mall, pero nakakagulat ang Meralco!");

    companion object {
        fun fromRaw(raw: String): ElectricTier =
            entries.firstOrNull { it.name == raw } ?: ELECTRIC_FAN
    }
}

enum class WifiTier(
    val label: String,
    val monthlyPesos: Long,
    val smartsPerYear: Int,
    val description: String
) {
    NONE("Walang Internet", 0L, -1, "Piso-WiFi lang sa kanto kapag kailangan."),
    PREPAID_DATA("Prepaid Load / Promo", 600L, 0, "Sakto pang-chat, TikTok, at online banking."),
    FIBER_PLAN("Fiber Unli Wi-Fi", 1_699L, 2, "Swak sa WFH, online selling, at streaming.");

    companion object {
        fun fromRaw(raw: String): WifiTier =
            entries.firstOrNull { it.name == raw } ?: PREPAID_DATA
    }
}

enum class PadalaTier(
    val label: String,
    val monthlyPesos: Long,
    val familyDeltaPerYear: Int,
    val description: String
) {
    NONE("Walang Padala", 0L, -4, "Solo muna ang budget — baka magtampo sina Nanay."),
    MODEST("Konting Tulong", 3_000L, 2, "Pang-grocery at gamot nina Mama at Papa."),
    BREADWINNER("Full Breadwinner", 8_500L, 5, "Sagot mo ang bills at tuition ng kapatid."),
    GENEROUS("Generous / Balikbayan", 18_000L, 9, "Buong angkan masaya — ikaw ang paborito sa reunion!");

    companion object {
        fun fromRaw(raw: String): PadalaTier =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class EducationLevel(val label: String) {
    ELEMENTARY("Elementary"),
    HIGH_SCHOOL("High School / SHS"),
    TESDA("TESDA Vocational"),
    COLLEGE("College Student"),
    GRADUATE("College Graduate");

    companion object {
        fun fromRaw(raw: String): EducationLevel =
            entries.firstOrNull { it.name == raw } ?: ELEMENTARY
    }
}

enum class SchoolType(val label: String, val yearlyTuitionPesos: Long) {
    PUBLIC("Public School", 0L),
    STATE_U("State University (Iskolar)", 4_000L),
    PRIVATE("Private School", 42_000L);

    companion object {
        fun fromRaw(raw: String): SchoolType =
            entries.firstOrNull { it.name == raw } ?: PUBLIC
    }
}

enum class EventCategory(val badge: String) {
    LIFE("Buhay"),
    BILLS("Bayarin"),
    WORK("Trabaho"),
    SCHOOL("Eskwela"),
    FAMILY("Pamilya"),
    HUSTLE("Diskarte"),
    CULTURE("Kultura"),
    AI_TWIST("AI Plot Twist");

    companion object {
        fun fromRaw(raw: String): EventCategory =
            entries.firstOrNull { it.name == raw.uppercase() } ?: LIFE
    }
}

enum class GameTab(val label: String) {
    LIFE("Kwento"),
    BILLS("Bayarin"),
    CAREER("Trabaho"),
    FAMILY("Relasyon"),
    HUSTLE("Diskarte")
}

data class JournalEntry(
    val age: Int,
    val category: EventCategory,
    val text: String
) {
    fun encode(): String {
        val clean = text.replace("|", "-").replace("\n", " ").take(260)
        return "$age|${category.name}|$clean"
    }

    companion object {
        fun decode(raw: String): JournalEntry {
            val parts = raw.split("|", limit = 3)
            if (parts.size < 3) {
                return JournalEntry(0, EventCategory.LIFE, raw)
            }
            val age = parts[0].toIntOrNull() ?: 0
            val cat = EventCategory.fromRaw(parts[1])
            return JournalEntry(age, cat, parts[2])
        }
    }
}

data class MonthlyBillsBreakdown(
    val rentPesos: Long,
    val meralcoPesos: Long,
    val waterPesos: Long,
    val wifiPesos: Long,
    val foodAndCommutePesos: Long,
    val padalaPesos: Long,
    val loan56MonthlyPesos: Long
) {
    val totalPesos: Long
        get() = rentPesos + meralcoPesos + waterPesos + wifiPesos + foodAndCommutePesos + padalaPesos + loan56MonthlyPesos
}

data class EventChoice(
    val id: String,
    val label: String,
    val outcomeTaglish: String,
    val cashDeltaPesos: Long = 0L,
    val debtDeltaPesos: Long = 0L,
    val healthDelta: Int = 0,
    val happinessDelta: Int = 0,
    val smartsDelta: Int = 0,
    val looksDelta: Int = 0,
    val familyDelta: Int = 0
)

data class LifeEvent(
    val id: String,
    val title: String,
    val category: EventCategory,
    val storyTaglish: String,
    val choices: List<EventChoice>,
    val isAiGenerated: Boolean = false
)

data class StatDeltaFeedback(
    val summary: String,
    val isPositive: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class SavedLife(
    @DocumentId val id: String = "",
    val userId: String = "",
    val characterName: String = "Juan Dela Cruz",
    val gender: String = GenderOption.MALE.name,
    val hometown: String = "Metro Manila",
    val familyTier: String = FamilyTier.WORKING_CLASS.name,
    val age: Long = 6L,
    val alive: Boolean = true,
    val health: Long = 85L,
    val happiness: Long = 80L,
    val smarts: Long = 70L,
    val looks: Long = 65L,
    val familyTies: Long = 85L,
    val cashPesos: Long = 1000L,
    val debt56Pesos: Long = 0L,
    val unpaidBillsPesos: Long = 0L,
    val powerCutActive: Boolean = false,
    val housingTier: String = HousingTier.PARENTS_HOUSE.name,
    val electricTier: String = ElectricTier.ELECTRIC_FAN.name,
    val wifiTier: String = WifiTier.PREPAID_DATA.name,
    val padalaTier: String = PadalaTier.NONE.name,
    val educationLevel: String = EducationLevel.ELEMENTARY.name,
    val schoolType: String = SchoolType.PUBLIC.name,
    val degree: String = "NONE",
    val prcLicensed: Boolean = false,
    val tesdaCertified: Boolean = false,
    val careerId: String = "STUDENT",
    val careerTitle: String = "Grade School Student",
    val monthlySalaryPesos: Long = 0L,
    val careerYears: Long = 0L,
    val workingAbroad: Boolean = false,
    val sariSariLevel: Long = 0L,
    val partnerName: String = "",
    val childrenCount: Long = 0L,
    val parentsAlive: Boolean = true,
    val causeOfDeath: String = "",
    val journalEntries: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun housing(): HousingTier = HousingTier.fromRaw(housingTier)
    fun electric(): ElectricTier = ElectricTier.fromRaw(electricTier)
    fun wifi(): WifiTier = WifiTier.fromRaw(wifiTier)
    fun padala(): PadalaTier = PadalaTier.fromRaw(padalaTier)
    fun education(): EducationLevel = EducationLevel.fromRaw(educationLevel)
    fun school(): SchoolType = SchoolType.fromRaw(schoolType)
    fun familyBackground(): FamilyTier = FamilyTier.fromRaw(familyTier)

    fun sariSariMonthlyIncome(): Long = when (sariSariLevel.toInt()) {
        1 -> 4_500L
        2 -> 9_500L
        3 -> 16_500L
        4 -> 26_000L
        5 -> 42_000L
        else -> 0L
    }

    fun totalMonthlyIncome(): Long = monthlySalaryPesos + sariSariMonthlyIncome()

    fun monthlyBills(): MonthlyBillsBreakdown {
        // Minors (under 18) don't pay full adult household bills yet; parents cover basic home costs
        if (age < 18L) {
            return MonthlyBillsBreakdown(
                rentPesos = 0L,
                meralcoPesos = 0L,
                waterPesos = 0L,
                wifiPesos = 0L,
                foodAndCommutePesos = 0L,
                padalaPesos = 0L,
                loan56MonthlyPesos = 0L
            )
        }
        val rent = housing().monthlyRentPesos
        val meralco = if (housing() == HousingTier.PARENTS_HOUSE) {
            (electric().monthlyPesos * 0.5).toLong()
        } else {
            electric().monthlyPesos
        }
        val water = when {
            housing() == HousingTier.PARENTS_HOUSE -> 350L
            housing() == HousingTier.BEDSPACE -> 300L
            else -> 650L + (childrenCount * 150L)
        }
        val wifi = wifi().monthlyPesos
        val foodCommute = 4_200L + (childrenCount * 2_200L) + if (workingAbroad) 3_500L else 0L
        val padala = if (parentsAlive) padala().monthlyPesos else 0L
        val loanMonthly = if (debt56Pesos > 0L) (debt56Pesos / 10L).coerceAtLeast(1_000L) else 0L
        return MonthlyBillsBreakdown(
            rentPesos = rent,
            meralcoPesos = meralco,
            waterPesos = water,
            wifiPesos = wifi,
            foodAndCommutePesos = foodCommute,
            padalaPesos = padala,
            loan56MonthlyPesos = loanMonthly
        )
    }

    fun netMonthlyCashflow(): Long = totalMonthlyIncome() - monthlyBills().totalPesos

    fun netWorthPesos(): Long {
        val houseEquity = if (housing() == HousingTier.OWN_HOUSE) 850_000L else 0L
        val storeValue = sariSariLevel * 45_000L
        return (cashPesos + houseEquity + storeValue - debt56Pesos - unpaidBillsPesos)
            .coerceIn(-50_000_000L, 999_999_999L)
    }

    fun visibleJournalRaw(): List<String> = journalEntries.filterNot { it.startsWith(REL_META_PREFIX) }

    fun parsedJournal(): List<JournalEntry> = visibleJournalRaw().map { JournalEntry.decode(it) }

    fun hasStoredRelationships(): Boolean = journalEntries.any { it.startsWith(REL_META_PREFIX) }

    fun storedRelationships(): List<PersonRelationship> {
        val raw = journalEntries.lastOrNull { it.startsWith(REL_META_PREFIX) } ?: return emptyList()
        return RelationshipCodec.decode(raw)
    }

    fun appendJournal(vararg newEntries: String): List<String> {
        val meta = journalEntries.lastOrNull { it.startsWith(REL_META_PREFIX) }
        val visible = (visibleJournalRaw() + newEntries.toList()).takeLast(100)
        return if (meta != null) visible + meta else visible
    }

    fun withJournalAndRelationships(
        visibleEntries: List<String>,
        relationships: List<PersonRelationship>
    ): List<String> {
        val visible = visibleEntries.filterNot { it.startsWith(REL_META_PREFIX) }.takeLast(100)
        return visible + RelationshipCodec.encode(relationships)
    }

    fun toCreateMap(ownerUid: String): Map<String, Any> = mapOf(
        "userId" to ownerUid,
        "characterName" to characterName.trim().take(40).ifBlank { "Juan Dela Cruz" },
        "gender" to gender,
        "hometown" to hometown.trim().take(40).ifBlank { "Metro Manila" },
        "familyTier" to familyTier,
        "age" to age.coerceIn(0L, 120L),
        "alive" to alive,
        "health" to health.coerceIn(0L, 100L),
        "happiness" to happiness.coerceIn(0L, 100L),
        "smarts" to smarts.coerceIn(0L, 100L),
        "looks" to looks.coerceIn(0L, 100L),
        "familyTies" to familyTies.coerceIn(0L, 100L),
        "cashPesos" to cashPesos.coerceIn(-50_000_000L, 999_999_999L),
        "debt56Pesos" to debt56Pesos.coerceIn(0L, 99_999_999L),
        "unpaidBillsPesos" to unpaidBillsPesos.coerceIn(0L, 99_999_999L),
        "powerCutActive" to powerCutActive,
        "housingTier" to housingTier,
        "electricTier" to electricTier,
        "wifiTier" to wifiTier,
        "padalaTier" to padalaTier,
        "educationLevel" to educationLevel,
        "schoolType" to schoolType,
        "degree" to degree.take(50),
        "prcLicensed" to prcLicensed,
        "tesdaCertified" to tesdaCertified,
        "careerId" to careerId.take(40).ifBlank { "STUDENT" },
        "careerTitle" to careerTitle.take(60).ifBlank { "Estudyante" },
        "monthlySalaryPesos" to monthlySalaryPesos.coerceIn(0L, 10_000_000L),
        "careerYears" to careerYears.coerceIn(0L, 90L),
        "workingAbroad" to workingAbroad,
        "sariSariLevel" to sariSariLevel.coerceIn(0L, 5L),
        "partnerName" to partnerName.take(40),
        "childrenCount" to childrenCount.coerceIn(0L, 15L),
        "parentsAlive" to parentsAlive,
        "causeOfDeath" to causeOfDeath.take(120),
        "journalEntries" to journalEntries.takeLast(120),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "age" to age.coerceIn(0L, 120L),
        "alive" to alive,
        "health" to health.coerceIn(0L, 100L),
        "happiness" to happiness.coerceIn(0L, 100L),
        "smarts" to smarts.coerceIn(0L, 100L),
        "looks" to looks.coerceIn(0L, 100L),
        "familyTies" to familyTies.coerceIn(0L, 100L),
        "cashPesos" to cashPesos.coerceIn(-50_000_000L, 999_999_999L),
        "debt56Pesos" to debt56Pesos.coerceIn(0L, 99_999_999L),
        "unpaidBillsPesos" to unpaidBillsPesos.coerceIn(0L, 99_999_999L),
        "powerCutActive" to powerCutActive,
        "housingTier" to housingTier,
        "electricTier" to electricTier,
        "wifiTier" to wifiTier,
        "padalaTier" to padalaTier,
        "educationLevel" to educationLevel,
        "schoolType" to schoolType,
        "degree" to degree.take(50),
        "prcLicensed" to prcLicensed,
        "tesdaCertified" to tesdaCertified,
        "careerId" to careerId.take(40).ifBlank { "STUDENT" },
        "careerTitle" to careerTitle.take(60).ifBlank { "Estudyante" },
        "monthlySalaryPesos" to monthlySalaryPesos.coerceIn(0L, 10_000_000L),
        "careerYears" to careerYears.coerceIn(0L, 90L),
        "workingAbroad" to workingAbroad,
        "sariSariLevel" to sariSariLevel.coerceIn(0L, 5L),
        "partnerName" to partnerName.take(40),
        "childrenCount" to childrenCount.coerceIn(0L, 15L),
        "parentsAlive" to parentsAlive,
        "causeOfDeath" to causeOfDeath.take(120),
        "journalEntries" to journalEntries.takeLast(120),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class LifeLegacy(
    @DocumentId val id: String = "",
    val userId: String = "",
    val characterName: String = "",
    val hometown: String = "",
    val finalAge: Long = 0L,
    val netWorthPesos: Long = 0L,
    val highestCareer: String = "",
    val ribbonTitle: String = "",
    val ribbonSubtitle: String = "",
    val causeOfDeath: String = "",
    val highlights: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> = mapOf(
        "userId" to ownerUid,
        "characterName" to characterName.trim().take(40).ifBlank { "Juan Dela Cruz" },
        "hometown" to hometown.trim().take(40).ifBlank { "Metro Manila" },
        "finalAge" to finalAge.coerceIn(0L, 120L),
        "netWorthPesos" to netWorthPesos.coerceIn(-50_000_000L, 999_999_999L),
        "highestCareer" to highestCareer.trim().take(60).ifBlank { "Mamamayan" },
        "ribbonTitle" to ribbonTitle.trim().take(60).ifBlank { "Buhay Pinoy" },
        "ribbonSubtitle" to ribbonSubtitle.trim().take(140).ifBlank { "Isang makulay na paglalakbay." },
        "causeOfDeath" to causeOfDeath.trim().take(140).ifBlank { "Pumanaw nang mapayapa." },
        "highlights" to highlights.take(10),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

fun formatPesos(amount: Long, showPlus: Boolean = false): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    val absStr = nf.format(kotlin.math.abs(amount))
    return when {
        amount < 0L -> "-₱$absStr"
        amount > 0L && showPlus -> "+₱$absStr"
        else -> "₱$absStr"
    }
}
