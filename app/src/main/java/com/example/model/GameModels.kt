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
    GIVE_GIFT("Bigyan ng Regalo", 1_000L),
    ASK_MONEY("Humingi ng Pera / Pautang"),
    ARGUE("Makipag-Away / Asarin"),
    DATE("Mag-Date (Samgyup/Sine)", 1_800L),
    PROPOSE("Mag-Propose (Singsing)", 25_000L),
    MARRY_CIVIL("Civil Wedding", 25_000L),
    MARRY_CHURCH("Church & Lechon Kasal", 180_000L),
    HAVE_BABY("Magka-Baby (Hospital)", 45_000L),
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

enum class DoctorOption(
    val label: String,
    val costPesos: Long,
    val subtitle: String,
    val healthHint: String
) {
    BARANGAY_HEALTH_CENTER(
        label = "Barangay Health Center",
        costPesos = 0L,
        subtitle = "Libreng check-up at basic na gamot sa barangay.",
        healthHint = "+8 to +14 Health"
    ),
    PRIVATE_CLINIC(
        label = "Private Clinic / Doktor",
        costPesos = 1_200L,
        subtitle = "Konsulta sa doktor (₱600–₱800) at kumpletong reseta.",
        healthHint = "+20 to +28 Health"
    ),
    PRIVATE_HOSPITAL(
        label = "Private Hospital Executive Care",
        costPesos = 12_000L,
        subtitle = "Lab tests, specialist, at mabilis na recovery pag malala.",
        healthHint = "+38 to +50 Health"
    ),
    ALBULARYO(
        label = "Albularyo / Hilot sa Kanto",
        costPesos = 250L,
        subtitle = "Baka gumaling sa tawas at hilot... o baka mas lumala!",
        healthHint = "Risky: +16 or -6 Health"
    )
}

data class QuizQuestion(
    val prompt: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanation: String
)

enum class QuizChallengeType {
    STATE_U_ENTRANCE,
    PRC_BOARD_EXAM,
    TESDA_ASSESSMENT,
    JOB_INTERVIEW,
    LTO_EXAM,
    COURT_DEFENSE
}

data class ActiveQuizChallenge(
    val type: QuizChallengeType,
    val title: String,
    val subtitle: String,
    val passScore: Int,
    val questions: List<QuizQuestion>,
    val degreeName: String? = null,
    val careerId: String? = null,
    val crimeOption: CrimeOption? = null,
    val sentenceYears: Int = 0
)

enum class ValidIdType(
    val label: String,
    val costPesos: Long,
    val benefitSummary: String
) {
    NATIONAL_ID("National ID (PhilSys)", 0L, "Libre — 3 taon bago plastic card pero valid kahit papel!"),
    PHILHEALTH("PhilHealth Member", 500L, "40% discount sa Private Clinic, Hospital & Baby Delivery!"),
    SSS("SSS Member", 760L, "₱8,500/mo SSS Pension pagtuntong ng Edad 60+!"),
    PAGIBIG("Pag-IBIG Fund", 200L, "Unlock Pag-IBIG MP2 (7%/yr) + ₱50k discount sa Bahay!"),
    LTO_LICENSE("LTO Driver's License", 2_500L, "TDC/PDC + LTO Exam Quiz — unlock Motor at Kotse!"),
    PASSPORT("DFA Passport", 1_200L, "Kailangan para sa OFW jobs at international travel!");

    companion object {
        fun fromRaw(raw: String): ValidIdType? = entries.firstOrNull { it.name == raw }
    }
}

enum class VehicleTier(
    val label: String,
    val purchasePricePesos: Long,
    val monthlyCostPesos: Long,
    val looksPerYear: Int,
    val description: String
) {
    COMMUTE("Jeepney / MRT Commuter", 0L, 0L, 0, "Tipid pero ingat sa 3-hour EDSA traffic at siksikan."),
    SCOOTER("Motorcycle (Click / NMAX)", 95_000L, 2_200L, 3, "Iwas traffic! +₱6,000/mo bonus kapag Delivery Rider."),
    USED_SEDAN("Used Sedan (Vios / Wigo)", 420_000L, 8_500L, 6, "Aircon sa biyahe, gas/PMS & parking ready!"),
    SUV("Brand New SUV (Fortuner)", 1_950_000L, 18_000L, 10, "Big-time sa subdivision! Malakas sa porma, gas at toll.");

    fun resaleValuePesos(): Long = (purchasePricePesos * 0.65).toLong()

    companion object {
        fun fromRaw(raw: String): VehicleTier = entries.firstOrNull { it.name == raw } ?: COMMUTE
    }
}

enum class ExtraNegosyoType(
    val label: String,
    val setupCostPesos: Long,
    val monthlyIncomePesos: Long,
    val description: String
) {
    NONE("Wala pa", 0L, 0L, "Magbukas ng dagdag na Pinoy business bukod sa Sari-Sari Store."),
    PARES_STALL("Pares Overload / Tapsilogan", 45_000L, 12_000L, "Pila ang riders at estudyante gabi-gabi!"),
    MILK_TEA_CART("Iced Coffee / Milk Tea Cart", 85_000L, 18_000L, "Patok sa Gen Z malapit sa school at BPO!"),
    PISO_NET("Piso-Net / Computer Shop", 120_000L, 24_000L, "Puno ng mga kabataan tuwing walang pasok!"),
    WATER_STATION("Water Refilling Station", 220_000L, 38_000L, "Araw-araw kailangan ng buong barangay — steady income!");

    fun assetValuePesos(): Long = (setupCostPesos * 0.75).toLong()

    companion object {
        fun fromRaw(raw: String): ExtraNegosyoType = entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class CrimeOption(
    val label: String,
    val subtitle: String,
    val bailPesos: Long,
    val minJailYears: Int,
    val maxJailYears: Int
) {
    PETTY_THEFT(
        label = "Mang-Snatch / Shoplift",
        subtitle = "Mabilisang pera (₱2.5k–₱8k), pero 50% huli ng pulis!",
        bailPesos = 15_000L,
        minJailYears = 1,
        maxJailYears = 2
    ),
    ONLINE_SCAM(
        label = "Estafa / Online Budol",
        subtitle = "Malaking pera (₱18k–₱45k), pero 50% NBI entrapment!",
        bailPesos = 45_000L,
        minJailYears = 3,
        maxJailYears = 5
    ),
    ILLEGAL_DRUGS(
        label = "Gumamit ng Bawal na Gamot",
        subtitle = "Pansamantalang high (+15 Saya, -18 Health), 50% buy-bust / kulong!",
        bailPesos = 80_000L,
        minJailYears = 4,
        maxJailYears = 8
    ),
    HEAVY_ASSAULT(
        label = "Matinding Krimen / Patayin ang Kaaway",
        subtitle = "Extreme BitLife chaos! 50% huli ng pulis (10–20 yrs kulong, ₱250k bail)!",
        bailPesos = 250_000L,
        minJailYears = 10,
        maxJailYears = 20
    )
}

data class PendingArrest(
    val crime: CrimeOption,
    val headline: String,
    val bailPesos: Long,
    val sentenceYears: Int
)

data class MandatoryDeductions(
    val sssPesos: Long = 0L,
    val philHealthPesos: Long = 0L,
    val pagIbigPesos: Long = 0L,
    val withholdingTaxPesos: Long = 0L
) {
    val totalPesos: Long
        get() = sssPesos + philHealthPesos + pagIbigPesos + withholdingTaxPesos
}

enum class RealEstateType(
    val label: String,
    val purchasePricePesos: Long,
    val monthlyRentPesos: Long,
    val appreciationRatePerYear: Double,
    val description: String
) {
    BEDSPACE_UNIT(
        label = "Paupahang Kwarto / Bedspace",
        purchasePricePesos = 350_000L,
        monthlyRentPesos = 5_500L,
        appreciationRatePerYear = 0.05,
        description = "Malapit sa sakayan — laging may estudyante o worker na umuupa!"
    ),
    PROVINCE_FARM_LOT(
        label = "Farm Lot & Kubo sa Probinsya",
        purchasePricePesos = 650_000L,
        monthlyRentPesos = 11_000L,
        appreciationRatePerYear = 0.065,
        description = "Tahimik na lupa — may ani at tumataas ang zonal value taon-taon!"
    ),
    STUDIO_CONDO(
        label = "Studio Condo (QC / Mandaluyong / BGC)",
        purchasePricePesos = 2_800_000L,
        monthlyRentPesos = 25_000L,
        appreciationRatePerYear = 0.07,
        description = "Patok sa Airbnb staycation at BPO expats!"
    ),
    APARTMENT_BUILDING(
        label = "4-Door Apartment (Paupahan)",
        purchasePricePesos = 5_500_000L,
        monthlyRentPesos = 64_000L,
        appreciationRatePerYear = 0.08,
        description = "Ultimate Pinoy retirement dream — taga-singil ka na lang ng renta!"
    );

    companion object {
        fun fromRaw(raw: String): RealEstateType? = entries.firstOrNull { it.name == raw }
    }
}

data class OwnedProperty(
    val id: String,
    val type: RealEstateType,
    val yearsHeld: Int = 0
) {
    fun currentValuePesos(): Long {
        var value = type.purchasePricePesos.toDouble()
        repeat(yearsHeld.coerceIn(0, 50)) {
            value *= (1.0 + type.appreciationRatePerYear)
        }
        return value.toLong().coerceAtMost(80_000_000L)
    }
}

enum class PetType(
    val label: String,
    val adoptionCostPesos: Long,
    val guardsHouse: Boolean,
    val defaultNames: List<String>,
    val description: String
) {
    ASPIN(
        label = "Aspin (Asong Pinoy Rescue)",
        adoptionCostPesos = 500L,
        guardsHouse = true,
        defaultNames = listOf("Bantay", "Brownie", "Tagpi", "Blackie"),
        description = "Loyal na bantay-bahay! Anti-rabies ready at tinatakot ang akyat-bahay!"
    ),
    PUSPIN(
        label = "Puspin (Pusang Pinoy Rescue)",
        adoptionCostPesos = 350L,
        guardsHouse = false,
        defaultNames = listOf("Mingming", "Muning", "Choco", "Kikay"),
        description = "Tipid sa pagkain, tagahuli ng daga, at stress-reliever pag-uwi!"
    ),
    SHIH_TZU(
        label = "Shih Tzu (Alagang Sosyalin)",
        adoptionCostPesos = 15_000L,
        guardsHouse = false,
        defaultNames = listOf("Princess", "Mochi", "Bella", "Snowy"),
        description = "Naka-diaper sa mall — lakas makadagdag ng Porma at Saya!"
    ),
    CORGI(
        label = "Corgi (BGC Fur Baby)",
        adoptionCostPesos = 45_000L,
        guardsHouse = true,
        defaultNames = listOf("Waffles", "Biscuit", "Milo", "Pandesal"),
        description = "Viral sa TikTok ang cute na lakad — +Saya at +Porma taon-taon!"
    );

    companion object {
        fun fromRaw(raw: String): PetType? = entries.firstOrNull { it.name == raw }
    }
}

data class PetCompanion(
    val type: PetType,
    val name: String,
    val age: Int = 1,
    val happiness: Int = 85,
    val health: Int = 90
)

enum class SchoolClubType(
    val label: String,
    val unlockedCareerId: String,
    val description: String
) {
    NONE("Walang Org", "", "Sumali sa org habang High School o College para sa Fame Career!"),
    BASKETBALL_VARSITY(
        label = "UAAP / NCAA Basketball Varsity",
        unlockedCareerId = "PRO_PBA_PLAYER",
        description = "+Health & +Porma taon-taon! Unlock ang Pro PBA Basketball Player path!"
    ),
    ESPORTS_TEAM(
        label = "Esports / MLBB Varsity Team",
        unlockedCareerId = "PRO_ESPORTS",
        description = "+Talino & +Saya taon-taon! Unlock ang Pro Esports Athlete path!"
    ),
    BAND_THEATER(
        label = "School Band & Theater Guild",
        unlockedCareerId = "OPM_ARTISTA",
        description = "+Porma & +Saya taon-taon! Unlock ang OPM Singer / Artista path!"
    ),
    STUDENT_COUNCIL(
        label = "Supreme Student Council",
        unlockedCareerId = "BARANGAY_CAPTAIN",
        description = "+Talino & Leadership! Mas mabilis umakyat sa Barangay & National Politics!"
    );

    companion object {
        fun fromRaw(raw: String): SchoolClubType = entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class TravelDestination(
    val label: String,
    val costPesos: Long,
    val requiresPassport: Boolean,
    val happinessGain: Int,
    val healthGain: Int,
    val looksGain: Int,
    val familyGain: Int,
    val description: String
) {
    BAGUIO_TAGAYTAY(
        label = "Baguio / Tagaytay Roadtrip",
        costPesos = 8_500L,
        requiresPassport = false,
        happinessGain = 14,
        healthGain = 6,
        looksGain = 3,
        familyGain = 8,
        description = "Gas/bus, transient, bulalo at strawberry taho!"
    ),
    BORACAY_SIARGAO(
        label = "Boracay / Siargao Beach Trip",
        costPesos = 28_000L,
        requiresPassport = false,
        happinessGain = 22,
        healthGain = 10,
        looksGain = 8,
        familyGain = 10,
        description = "Roundtrip flight, 3D2N hotel, island hopping at sunset!"
    ),
    JAPAN_KOREA(
        label = "Japan / Korea / HK Trip",
        costPesos = 85_000L,
        requiresPassport = true,
        happinessGain = 30,
        healthGain = 12,
        looksGain = 12,
        familyGain = 14,
        description = "Kailangan ng DFA Passport! Flights, visa, hotel, ramen at pasalubong!"
    ),
    EUROPE_USA(
        label = "Europe / USA Dream Tour",
        costPesos = 280_000L,
        requiresPassport = true,
        happinessGain = 40,
        healthGain = 15,
        looksGain = 16,
        familyGain = 18,
        description = "Long-haul flight, visa, Eiffel Tower & Times Square bucket list!"
    )
}

enum class PinoyIllness(
    val label: String,
    val healthDrainPerYear: Int,
    val happinessDrainPerYear: Int,
    val description: String
) {
    NONE("Walang Sakit", 0, 0, "Malusog ang pangangatawan mo ngayon."),
    TRANGKASO("Trangkaso / Severe Flu", 6, 4, "Mataas na lagnat at sakit ng katawan — kailangan ng pahinga at gamot."),
    DENGUE("Dengue Fever", 12, 8, "Bumababa ang platelets dahil sa kagat ng lamok — magpa-ospital agad!"),
    HYPERTENSION("High Blood / Hypertension", 8, 5, "Mataas ang BP dahil sa stress, puyat, at maalat/mamantika na pagkain."),
    DIABETES("Type 2 Diabetes", 9, 6, "Mataas ang blood sugar — kailangan ng maintenance medicine at healthy diet."),
    ASTHMA("Asthma / Chronic Ubo", 6, 5, "Hapo sa usok ng traffic at polusyon — kailangan ng inhaler at check-up."),
    BURNOUT_ANXIETY("Burnout & Anxiety", 5, 11, "Pagod ang isip sa kakatrabaho at bills — kailangan ng pahinga, therapy, o bakasyon.");

    companion object {
        fun fromRaw(raw: String): PinoyIllness =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class PinoyDiet(
    val label: String,
    val monthlyPesos: Long,
    val healthPerYear: Int,
    val happinessPerYear: Int,
    val looksPerYear: Int,
    val description: String
) {
    TIPID_CANTON(
        label = "Tipid (Pancit Canton & Sardinas)",
        monthlyPesos = 3_400L,
        healthPerYear = -4,
        happinessPerYear = -2,
        looksPerYear = -1,
        description = "Pinakamura sa budget, pero mataas sa sodium at nakakasira ng health!"
    ),
    LUTONG_BAHAY(
        label = "Lutong Bahay / Karinderya",
        monthlyPesos = 6_800L,
        healthPerYear = 0,
        happinessPerYear = 1,
        looksPerYear = 0,
        description = "Classic kanin + ulam sa karinderya o palengke — balanse sa bulsa."
    ),
    HEALTHY_GULAY(
        label = "Healthy Meal Prep (Gulay & Isda)",
        monthlyPesos = 12_500L,
        healthPerYear = 4,
        happinessPerYear = 1,
        looksPerYear = 2,
        description = "Fresh gulay, isda, prutas, at low-sugar — iwas high blood at maganda balat!"
    ),
    SOSYAL_GRABFOOD(
        label = "GrabFood / Samgyup / Milk Tea",
        monthlyPesos = 23_000L,
        healthPerYear = -3,
        happinessPerYear = 4,
        looksPerYear = -1,
        description = "Masarap araw-araw pero mabigat sa bulsa at may risk ng high blood!"
    );

    companion object {
        fun fromRaw(raw: String): PinoyDiet =
            entries.firstOrNull { it.name == raw } ?: LUTONG_BAHAY
    }
}

enum class PinoySocioClass(
    val label: String,
    val badgeTag: String
) {
    SURVIVAL("Survival / Kayod", "Survival"),
    LOW_INCOME("Low-Income", "Low-Income"),
    LOWER_MIDDLE("Lower-Middle Class", "Lower-Mid"),
    MIDDLE_CLASS("Middle Class", "Middle Class"),
    UPPER_MIDDLE("Upper-Middle Class", "Upper-Mid"),
    ALTA_MAYAMAN("Mayaman / Alta", "Mayaman"),
    TYCOON("Pinoy Tycoon", "Tycoon")
}

enum class PinoyMilestone(
    val title: String,
    val subtitle: String
) {
    FIRST_MILYONARYO("Self-Made Milyonaryo", "Umabot ng ₱1,000,000+ Net Worth!"),
    BOARD_PASSER("PRC Board Passer", "Pumasa sa Philippine PRC Board Exam!"),
    COMPLETE_IDS("Adulting PH Master", "Nakumpleto ang lahat ng 6 Valid IDs!"),
    PAUPAHAN_TYCOON("Paupahan Landlord", "Nagmamay-ari ng 2+ rental properties!"),
    PET_LOVER("Fur Parent ng Taon", "Nag-ampon ng alaga na 90+ ang Saya!"),
    SANA_ALL("Sana All!", "Kasal na may 90+ Pamilya Ties!"),
    VIRAL_VLOGGER("Pinoy Viral Star", "Umabot ng 100,000+ Vlogger Followers!"),
    FAME_STAR("Pambansang Idolo", "Naging Pro PBA, Esports Pro, Artista, o Senador!"),
    GLOBAL_PINOY("Dual Citizen / Global Pinoy", "Nakuha ang PR / Dual Citizenship abroad!"),
    JAILBREAK_LEGEND("Jailbreak Legend", "Matagumpay na nakatakas sa kulungan!"),
    MARITES_SURVIVOR("Certified Diskarte", "Nanalo sa Paluwagan o Perya Color Game!"),
    DYNASTY_LEGACY("Pinoy Dynasty", "Itinuloy ang lahi bilang Anak (Gen 2+)!"),
    DEBT_FREE_PINOY("Utang-Free Pinoy", "Zero 5-6 & Bank Loan na may ₱250,000+ Liquid Cash!"),
    HEALTH_BUFF("Malakas na Senior", "Umabot sa edad 50+ na 85+ pa rin ang Health!"),
    GENEROUS_ANAK("Dakilang Breadwinner", "Breadwinner/Generous padala na 95+ ang Pamilya Ties!"),
    CREDIT_VIP("VIP Credit Score", "Umabot ng 760+ Philippine Credit Score!");

    companion object {
        fun fromRaw(raw: String): PinoyMilestone? = entries.firstOrNull { it.name == raw }
    }
}

data class PinoyExtraState(
    val ownedIds: Set<ValidIdType> = emptySet(),
    val vehicle: VehicleTier = VehicleTier.COMMUTE,
    val mp2BalancePesos: Long = 0L,
    val digitalBankPesos: Long = 0L,
    val extraNegosyo: ExtraNegosyoType = ExtraNegosyoType.NONE,
    val vloggerFollowers: Long = 0L,
    val jailYearsLeft: Int = 0,
    val criminalRecordCount: Int = 0,
    val barangayBlotterCount: Int = 0,
    val generation: Int = 1,
    val properties: List<OwnedProperty> = emptyList(),
    val pet: PetCompanion? = null,
    val schoolClub: SchoolClubType = SchoolClubType.NONE,
    val clubYears: Int = 0,
    val yearsAbroad: Int = 0,
    val hasDualCitizenship: Boolean = false,
    val travelsCount: Int = 0,
    val milestones: Set<PinoyMilestone> = emptySet(),
    val yearlyActions: Map<String, Int> = emptyMap(),
    val activeIllness: PinoyIllness = PinoyIllness.NONE,
    val diet: PinoyDiet = PinoyDiet.LUTONG_BAHAY,
    val creditScore: Int = 650,
    val bankLoanPesos: Long = 0L,
    val calendarYear: Int = 2025,
    val inflationTenthsPct: Int = 35
) {
    val isInJail: Boolean get() = jailYearsLeft > 0
    val hasCriminalRecord: Boolean get() = criminalRecordCount > 0
    val hasActiveIllness: Boolean get() = activeIllness != PinoyIllness.NONE
    val inflationPercent: Double get() = (inflationTenthsPct.coerceIn(15, 95)) / 10.0

    fun actionUses(key: String): Int = yearlyActions[key] ?: 0
    fun remainingUses(key: String, maxPerYear: Int): Int = (maxPerYear - actionUses(key)).coerceAtLeast(0)
    fun withActionUsed(key: String): PinoyExtraState =
        copy(yearlyActions = yearlyActions + (key to (actionUses(key) + 1)))
}

const val REL_META_PREFIX = "__REL_V1__|"
const val EXT_META_PREFIX = "__EXT_V1__|"

object ExtraStateCodec {
    private fun cleanToken(raw: String): String =
        raw.replace(":", "").replace(",", "").replace(";", "").replace("|", "").replace("=", "").trim()

    fun encode(state: PinoyExtraState): String {
        val ids = state.ownedIds.joinToString(",") { it.name }
        val props = state.properties.take(12).joinToString(",") { p ->
            "${cleanToken(p.id)}:${p.type.name}:${p.yearsHeld.coerceIn(0, 60)}"
        }
        val petRaw = state.pet?.let { p ->
            "${p.type.name}:${cleanToken(p.name).take(20)}:${p.age.coerceIn(0, 30)}:${p.happiness.coerceIn(0, 100)}:${p.health.coerceIn(0, 100)}"
        }.orEmpty()
        val ms = state.milestones.joinToString(",") { it.name }
        val act = state.yearlyActions.entries
            .filter { it.value > 0 }
            .take(30)
            .joinToString(",") { "${cleanToken(it.key)}:${it.value}" }
        val parts = listOf(
            "ids=$ids",
            "veh=${state.vehicle.name}",
            "mp2=${state.mp2BalancePesos.coerceAtLeast(0L)}",
            "dig=${state.digitalBankPesos.coerceAtLeast(0L)}",
            "neg=${state.extraNegosyo.name}",
            "fol=${state.vloggerFollowers.coerceAtLeast(0L)}",
            "jail=${state.jailYearsLeft.coerceAtLeast(0)}",
            "crim=${state.criminalRecordCount.coerceAtLeast(0)}",
            "blot=${state.barangayBlotterCount.coerceAtLeast(0)}",
            "gen=${state.generation.coerceAtLeast(1)}",
            "props=$props",
            "pet=$petRaw",
            "club=${state.schoolClub.name}",
            "clubY=${state.clubYears.coerceAtLeast(0)}",
            "abroadY=${state.yearsAbroad.coerceAtLeast(0)}",
            "dual=${if (state.hasDualCitizenship) 1 else 0}",
            "trav=${state.travelsCount.coerceAtLeast(0)}",
            "ms=$ms",
            "act=$act",
            "ill=${state.activeIllness.name}",
            "diet=${state.diet.name}",
            "cs=${state.creditScore.coerceIn(300, 850)}",
            "bloan=${state.bankLoanPesos.coerceAtLeast(0L)}",
            "yr=${state.calendarYear.coerceIn(2020, 2200)}",
            "inf=${state.inflationTenthsPct.coerceIn(15, 95)}"
        )
        return "$EXT_META_PREFIX${parts.joinToString(";")}"
    }

    @Volatile private var lastDecodedRaw: String? = null
    @Volatile private var lastDecodedState: PinoyExtraState? = null

    fun decode(raw: String): PinoyExtraState {
        if (!raw.startsWith(EXT_META_PREFIX)) return PinoyExtraState()
        if (raw == lastDecodedRaw) {
            lastDecodedState?.let { return it }
        }
        val map = raw.removePrefix(EXT_META_PREFIX)
            .split(";")
            .mapNotNull { token ->
                val idx = token.indexOf('=')
                if (idx <= 0) null else token.substring(0, idx) to token.substring(idx + 1)
            }
            .toMap()

        val ownedIds = map["ids"].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .mapNotNull { ValidIdType.fromRaw(it) }
            .toSet()

        val properties = map["props"].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .mapIndexedNotNull { idx, item ->
                val segs = item.split(":")
                if (segs.size < 3) return@mapIndexedNotNull null
                val type = RealEstateType.fromRaw(segs[1]) ?: return@mapIndexedNotNull null
                OwnedProperty(
                    id = segs[0].ifBlank { "prop_$idx" },
                    type = type,
                    yearsHeld = segs[2].toIntOrNull()?.coerceIn(0, 60) ?: 0
                )
            }

        val pet = map["pet"].orEmpty().takeIf { it.isNotBlank() }?.let { rawPet ->
            val segs = rawPet.split(":")
            val type = segs.getOrNull(0)?.let { PetType.fromRaw(it) } ?: return@let null
            PetCompanion(
                type = type,
                name = segs.getOrNull(1).orEmpty().ifBlank { type.defaultNames.first() },
                age = segs.getOrNull(2)?.toIntOrNull()?.coerceIn(0, 30) ?: 1,
                happiness = segs.getOrNull(3)?.toIntOrNull()?.coerceIn(0, 100) ?: 85,
                health = segs.getOrNull(4)?.toIntOrNull()?.coerceIn(0, 100) ?: 90
            )
        }

        val milestones = map["ms"].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .mapNotNull { PinoyMilestone.fromRaw(it) }
            .toSet()

        val yearlyActions = map["act"].orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .mapNotNull { entry ->
                val segs = entry.split(":")
                if (segs.size < 2) null else segs[0] to (segs[1].toIntOrNull()?.coerceAtLeast(0) ?: 0)
            }
            .filter { it.first.isNotBlank() && it.second > 0 }
            .toMap()

        return PinoyExtraState(
            ownedIds = ownedIds,
            vehicle = VehicleTier.fromRaw(map["veh"].orEmpty()),
            mp2BalancePesos = map["mp2"]?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
            digitalBankPesos = map["dig"]?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
            extraNegosyo = ExtraNegosyoType.fromRaw(map["neg"].orEmpty()),
            vloggerFollowers = map["fol"]?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
            jailYearsLeft = map["jail"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            criminalRecordCount = map["crim"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            barangayBlotterCount = map["blot"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            generation = map["gen"]?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            properties = properties,
            pet = pet,
            schoolClub = SchoolClubType.fromRaw(map["club"].orEmpty()),
            clubYears = map["clubY"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            yearsAbroad = map["abroadY"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            hasDualCitizenship = map["dual"] == "1",
            travelsCount = map["trav"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            milestones = milestones,
            yearlyActions = yearlyActions,
            activeIllness = PinoyIllness.fromRaw(map["ill"].orEmpty()),
            diet = PinoyDiet.fromRaw(map["diet"].orEmpty()),
            creditScore = map["cs"]?.toIntOrNull()?.coerceIn(300, 850) ?: 650,
            bankLoanPesos = map["bloan"]?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
            calendarYear = map["yr"]?.toIntOrNull()?.coerceIn(2020, 2200) ?: 2025,
            inflationTenthsPct = map["inf"]?.toIntOrNull()?.coerceIn(15, 95) ?: 35
        ).also {
            lastDecodedRaw = raw
            lastDecodedState = it
        }
    }
}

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

    @Volatile private var lastRelRaw: String? = null
    @Volatile private var lastRelList: List<PersonRelationship>? = null

    fun decode(raw: String): List<PersonRelationship> {
        if (!raw.startsWith(REL_META_PREFIX)) return emptyList()
        if (raw == lastRelRaw) {
            lastRelList?.let { return it }
        }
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
        }.also {
            lastRelRaw = raw
            lastRelList = it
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
    PARENTS_HOUSE("Bahay ng Magulang", 0L, 0, "Libre upa pero may kasamang sermon at utos."),
    BEDSPACE("Bedspace / Boarding", 4_500L, -2, "Tipid sa upa malapit sa sakayan, shared CR."),
    APARTMENT("Apartment (2BR)", 14_000L, 1, "May privacy at sariling kusina."),
    CONDO("BGC / Makati Condo", 32_000L, 1, "Malapit sa opisina, may pool at gym — mahal ang assoc dues."),
    OWN_HOUSE("Sariling Bahay (Pag-IBIG)", 18_500L, 2, "Amortization pero habambuhay na investment.");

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
    TIPID_FAN("Tipid Mode (1 Fan)", 1_500L, -2, "Patay ilaw sa umaga, electric fan sa gabi."),
    ELECTRIC_FAN("Standard Bahay", 3_800L, 0, "Ref, TV, at electric fan buong araw."),
    AIRCON_NIGHT("Inverter Aircon (Gabi)", 6_800L, 1, "Presko ang tulog kahit summer sa Maynila."),
    FULL_AIRCON("24/7 Aircon + Appliances", 13_500L, 1, "Malamig parang mall, pero nakakagulat ang Meralco!");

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
    FIBER_PLAN("Fiber Unli Wi-Fi", 1_699L, 0, "Swak sa WFH, online selling, at streaming.");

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
    MODEST("Konting Tulong", 3_500L, 0, "Pang-grocery at gamot nina Mama at Papa."),
    BREADWINNER("Full Breadwinner", 10_000L, 1, "Sagot mo ang bills at tuition ng kapatid."),
    GENEROUS("Generous / Balikbayan", 22_000L, 2, "Malaking tulong, pero kailangan pa rin ng oras at bonding!");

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
    PRIVATE("Private School", 65_000L);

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
    val loan56MonthlyPesos: Long,
    val vehicleMonthlyPesos: Long = 0L,
    val mandatoryDeductionsPesos: Long = 0L,
    val bankLoanMonthlyPesos: Long = 0L,
    val personalEssentialsPesos: Long = 0L
) {
    val totalPesos: Long
        get() = rentPesos + meralcoPesos + waterPesos + wifiPesos +
            foodAndCommutePesos + padalaPesos + loan56MonthlyPesos +
            vehicleMonthlyPesos + mandatoryDeductionsPesos + bankLoanMonthlyPesos +
            personalEssentialsPesos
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

    fun extraState(): PinoyExtraState {
        val raw = journalEntries.lastOrNull { it.startsWith(EXT_META_PREFIX) } ?: return PinoyExtraState()
        return ExtraStateCodec.decode(raw)
    }

    fun isFormalPhilippineEmployee(): Boolean {
        if (monthlySalaryPesos <= 0L || workingAbroad || extraState().isInJail) return false
        return careerId !in setOf("FULLTIME_NEGOSYO", "CONTENT_CREATOR", "DELIVERY_RIDER", "TNVS_DRIVER", "VA_FREELANCER")
    }

    fun hasCompanyHmo(): Boolean {
        if (!isFormalPhilippineEmployee()) return false
        return careerId in setOf("BPO_AGENT", "BPO_TL", "CORP_ANALYST", "SOFTWARE_DEV", "PRC_PRO", "STARTUP_FOUNDER", "HEALTH_WORKER", "DEPED_TEACHER")
    }

    fun hasSeniorOsca(): Boolean = age >= 60L

    fun regionalColMultiplier(): Double = when (hometown) {
        "Metro Manila", "Makati / BGC", "Quezon City" -> 1.10
        "Cebu City", "Davao City", "Tagaytay / Batangas" -> 0.96
        else -> 0.86
    }

    fun estimated13thMonthPay(): Long =
        if (isFormalPhilippineEmployee()) monthlySalaryPesos else 0L

    fun estimatedHolidayGastos(): Long {
        val thirteenth = estimated13thMonthPay()
        if (thirteenth <= 0L) return 0L
        // Realistic Filipino December gastos: Noche Buena, Aguinaldo, Kris Kringle & gifts (~40% of 13th month)
        return (thirteenth * 0.40).toLong().coerceIn(3_000L, 45_000L).coerceAtMost(thirteenth)
    }

    fun net13thMonthAfterHolidays(): Long =
        (estimated13thMonthPay() - estimatedHolidayGastos()).coerceAtLeast(0L)

    fun projectedAnnualNetSavings(): Long {
        if (age < 18L) {
            return when (familyBackground()) {
                FamilyTier.ISKOLAR -> 300L
                FamilyTier.WORKING_CLASS -> 1_000L
                FamilyTier.MAY_KAYA -> 4_500L
            }
        }
        val extra = extraState()
        val tuition = if (!extra.isInJail && education() == EducationLevel.COLLEGE) school().yearlyTuitionPesos else 0L
        return (netMonthlyCashflow() * 12L) + net13thMonthAfterHolidays() - tuition
    }

    fun socioEconomicClass(): PinoySocioClass {
        val nw = netWorthPesos()
        val inc = totalMonthlyIncome()
        return when {
            nw >= 25_000_000L || inc >= 400_000L -> PinoySocioClass.TYCOON
            nw >= 5_000_000L || inc >= 180_000L -> PinoySocioClass.ALTA_MAYAMAN
            nw >= 1_200_000L || inc >= 85_000L -> PinoySocioClass.UPPER_MIDDLE
            nw >= 300_000L || inc >= 40_000L -> PinoySocioClass.MIDDLE_CLASS
            inc >= 22_000L || nw >= 60_000L -> PinoySocioClass.LOWER_MIDDLE
            inc >= 12_000L -> PinoySocioClass.LOW_INCOME
            else -> PinoySocioClass.SURVIVAL
        }
    }

    fun emergencyFundMonths(): Double {
        val bills = monthlyBills().totalPesos
        if (bills <= 0L) return if (cashPesos > 0L) 12.0 else 0.0
        val liquid = (cashPesos + extraState().digitalBankPesos).coerceAtLeast(0L)
        return (liquid.toDouble() / bills.toDouble()).coerceIn(0.0, 99.0)
    }

    fun creditScoreLabel(): String = when (extraState().creditScore) {
        in 750..850 -> "Excellent (VIP)"
        in 680..749 -> "Good"
        in 580..679 -> "Fair"
        else -> "High Risk"
    }

    fun mandatoryPayrollDeductions(): MandatoryDeductions {
        if (!isFormalPhilippineEmployee()) return MandatoryDeductions()
        val salary = monthlySalaryPesos
        val sss = (salary * 0.045).toLong().coerceIn(225L, 1_350L)
        val philHealth = (salary * 0.025).toLong().coerceIn(250L, 2_500L)
        val pagIbig = 200L
        val taxable = (salary - sss - philHealth - pagIbig).coerceAtLeast(0L)
        // Philippine TRAIN Law monthly withholding tax brackets
        val tax = when {
            taxable <= 20_833L -> 0L
            taxable <= 33_333L -> ((taxable - 20_833L) * 0.15).toLong()
            taxable <= 66_667L -> 1_875L + ((taxable - 33_333L) * 0.20).toLong()
            else -> 8_541L + ((taxable - 66_667L) * 0.25).toLong()
        }
        return MandatoryDeductions(
            sssPesos = sss,
            philHealthPesos = philHealth,
            pagIbigPesos = pagIbig,
            withholdingTaxPesos = tax
        )
    }

    fun sssPensionMonthly(): Long {
        val extra = extraState()
        if (age < 60L || extra.isInJail || ValidIdType.SSS !in extra.ownedIds) return 0L
        val tenureBonus = (careerYears.coerceAtMost(25L) * 320L)
        return 8_500L + tenureBonus
    }

    fun deliveryVehicleBonus(): Long {
        val extra = extraState()
        if (extra.isInJail) return 0L
        return when {
            careerId == "DELIVERY_RIDER" && extra.vehicle == VehicleTier.SCOOTER -> 6_000L
            careerId == "TNVS_DRIVER" && (extra.vehicle == VehicleTier.USED_SEDAN || extra.vehicle == VehicleTier.SUV) -> 10_000L
            else -> 0L
        }
    }

    fun sariSariMonthlyIncome(): Long = when (sariSariLevel.toInt()) {
        1 -> 4_500L
        2 -> 9_500L
        3 -> 16_500L
        4 -> 26_000L
        5 -> 42_000L
        else -> 0L
    }

    fun paupahanMonthlyIncome(): Long =
        extraState().properties.sumOf { it.type.monthlyRentPesos }

    fun realEstatePortfolioValue(): Long =
        extraState().properties.sumOf { it.currentValuePesos() }

    fun totalMonthlyIncome(): Long {
        val extra = extraState()
        val activeSalary = if (extra.isInJail) 0L else monthlySalaryPesos
        val negosyoIncome = if (extra.isInJail) (sariSariMonthlyIncome() / 2L) else sariSariMonthlyIncome() + extra.extraNegosyo.monthlyIncomePesos
        return activeSalary + negosyoIncome + paupahanMonthlyIncome() + deliveryVehicleBonus() + sssPensionMonthly()
    }

    fun monthlyBills(): MonthlyBillsBreakdown {
        val extra = extraState()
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
        val loanMonthly = if (debt56Pesos > 0L) (debt56Pesos / 10L).coerceAtLeast(1_000L) else 0L
        val bankLoanMonthly = if (extra.bankLoanPesos > 0L) (extra.bankLoanPesos / 20L).coerceAtLeast(1_200L) else 0L
        if (extra.isInJail) {
            return MonthlyBillsBreakdown(
                rentPesos = 0L,
                meralcoPesos = 0L,
                waterPesos = 0L,
                wifiPesos = 0L,
                foodAndCommutePesos = 0L,
                padalaPesos = 0L,
                loan56MonthlyPesos = loanMonthly,
                bankLoanMonthlyPesos = bankLoanMonthly
            )
        }
        val seniorDiscount = if (age >= 60L) 0.80 else 1.0
        val col = regionalColMultiplier()
        val inflationBoost = 1.0 + ((extra.calendarYear - 2025).coerceIn(0, 40) * 0.008)
        // Working adults living at parents' house realistically contribute Ambag sa Bahay
        val parentsHouseShare = if (housing() == HousingTier.PARENTS_HOUSE && totalMonthlyIncome() >= 14_000L) 3_500L else 0L
        val rent = if (housing() == HousingTier.PARENTS_HOUSE) {
            parentsHouseShare
        } else {
            (housing().monthlyRentPesos * col).toLong()
        }
        val meralcoBase = if (housing() == HousingTier.PARENTS_HOUSE) {
            (electric().monthlyPesos * 0.5).toLong()
        } else {
            electric().monthlyPesos
        }
        val meralco = (meralcoBase * inflationBoost).toLong()
        val baseWater = when {
            housing() == HousingTier.PARENTS_HOUSE -> 450L
            housing() == HousingTier.BEDSPACE -> 350L
            else -> 850L + (childrenCount * 200L)
        }
        val water = (baseWater * seniorDiscount).toLong()
        val wifi = wifi().monthlyPesos
        val commuteBase = if (extra.vehicle == VehicleTier.COMMUTE) 3_200L else 1_200L
        val baseFood = extra.diet.monthlyPesos + commuteBase + (childrenCount * 3_500L) + if (workingAbroad) 8_000L else 0L
        val foodCommute = (baseFood * col * seniorDiscount * inflationBoost).toLong()
        // Realistic PH adult monthly essentials: toiletries, laundry, clothes, coffee/merienda, social & misc
        val lifestyleCreep = (totalMonthlyIncome() * 0.08).toLong().coerceIn(0L, 28_000L)
        val personalEssentials = ((3_600L + lifestyleCreep) * col * seniorDiscount * inflationBoost).toLong()
        val padala = if (parentsAlive) padala().monthlyPesos else 0L
        val vehicleCost = extra.vehicle.monthlyCostPesos
        val payrollDed = mandatoryPayrollDeductions().totalPesos
        return MonthlyBillsBreakdown(
            rentPesos = rent,
            meralcoPesos = meralco,
            waterPesos = water,
            wifiPesos = wifi,
            foodAndCommutePesos = foodCommute,
            padalaPesos = padala,
            loan56MonthlyPesos = loanMonthly,
            vehicleMonthlyPesos = vehicleCost,
            mandatoryDeductionsPesos = payrollDed,
            bankLoanMonthlyPesos = bankLoanMonthly,
            personalEssentialsPesos = personalEssentials
        )
    }

    fun netMonthlyCashflow(): Long = totalMonthlyIncome() - monthlyBills().totalPesos

    fun netWorthPesos(): Long {
        val extra = extraState()
        val houseEquity = if (housing() == HousingTier.OWN_HOUSE) 2_500_000L else 0L
        val storeValue = sariSariLevel * 45_000L
        val investments = extra.mp2BalancePesos + extra.digitalBankPesos
        val assets = extra.vehicle.resaleValuePesos() + extra.extraNegosyo.assetValuePesos() + realEstatePortfolioValue()
        return (cashPesos + houseEquity + storeValue + investments + assets - debt56Pesos - extra.bankLoanPesos - unpaidBillsPesos)
            .coerceIn(-50_000_000L, 999_999_999L)
    }

    fun visibleJournalRaw(): List<String> = journalEntries.filterNot {
        it.startsWith(REL_META_PREFIX) || it.startsWith(EXT_META_PREFIX)
    }

    fun parsedJournal(): List<JournalEntry> = visibleJournalRaw().map { JournalEntry.decode(it) }

    fun hasStoredRelationships(): Boolean = journalEntries.any { it.startsWith(REL_META_PREFIX) }

    fun storedRelationships(): List<PersonRelationship> {
        val raw = journalEntries.lastOrNull { it.startsWith(REL_META_PREFIX) } ?: return emptyList()
        return RelationshipCodec.decode(raw)
    }

    fun appendJournal(vararg newEntries: String): List<String> {
        val relMeta = journalEntries.lastOrNull { it.startsWith(REL_META_PREFIX) }
        val extMeta = journalEntries.lastOrNull { it.startsWith(EXT_META_PREFIX) }
        val visible = (visibleJournalRaw() + newEntries.toList()).takeLast(95)
        return buildList {
            addAll(visible)
            if (relMeta != null) add(relMeta)
            if (extMeta != null) add(extMeta)
        }
    }

    fun withJournalAndRelationships(
        visibleEntries: List<String>,
        relationships: List<PersonRelationship>,
        extraOverride: PinoyExtraState? = null
    ): List<String> {
        val visible = visibleEntries
            .filterNot { it.startsWith(REL_META_PREFIX) || it.startsWith(EXT_META_PREFIX) }
            .takeLast(95)
        val extMeta = if (extraOverride != null) {
            ExtraStateCodec.encode(extraOverride)
        } else {
            journalEntries.lastOrNull { it.startsWith(EXT_META_PREFIX) }
        }
        return buildList {
            addAll(visible)
            add(RelationshipCodec.encode(relationships))
            if (extMeta != null) add(extMeta)
        }
    }

    fun withExtraState(
        extra: PinoyExtraState,
        vararg newEntries: String
    ): List<String> {
        val relMeta = journalEntries.lastOrNull { it.startsWith(REL_META_PREFIX) }
        val visible = (visibleJournalRaw() + newEntries.toList()).takeLast(95)
        return buildList {
            addAll(visible)
            if (relMeta != null) add(relMeta)
            add(ExtraStateCodec.encode(extra))
        }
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
