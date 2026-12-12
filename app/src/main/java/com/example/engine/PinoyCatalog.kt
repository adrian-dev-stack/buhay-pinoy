package com.example.engine

import com.example.model.EducationLevel
import com.example.model.SavedLife
import com.example.model.SchoolClubType
import com.example.model.ValidIdType

data class CareerOption(
    val id: String,
    val title: String,
    val category: String,
    val monthlySalaryPesos: Long,
    val minAge: Int = 18,
    val minSmarts: Int = 0,
    val requiresCollege: Boolean = false,
    val requiresPrc: Boolean = false,
    val requiresTesda: Boolean = false,
    val requiredDegree: String? = null,
    val isOfw: Boolean = false,
    val placementCostPesos: Long = 0L,
    val description: String
)

data class DegreeOption(
    val name: String,
    val hasPrcBoard: Boolean,
    val description: String
)

object PinoyCatalog {
    val hometowns = listOf(
        "Metro Manila",
        "Makati / BGC",
        "Quezon City",
        "Cebu City",
        "Davao City",
        "Iloilo City",
        "Baguio City",
        "Cavite",
        "Laguna",
        "Pampanga",
        "Bacolod",
        "Cagayan de Oro",
        "Tagaytay / Batangas",
        "Palawan",
        "Zamboanga City"
    )

    val sampleNames = listOf(
        "Juan Dela Cruz",
        "Maria Clara Reyes",
        "Carlo Mendoza",
        "Bea Villanueva",
        "Mateo Bautista",
        "Sofia Garcia",
        "Paolo Lim",
        "Trish Morales",
        "Miguel Santos",
        "Bianca Aquino",
        "Josh Tan",
        "Aira Mercado"
    )

    val partnerNames = listOf(
        "Camille", "Marco", "Katrina", "Daniel", "Clarisse", "Rafael", "Joy", "Nico", "Mika", "Gab",
        "Cheska", "Enzo", "Andrea", "Liam", "Trixie", "Kyle", "Shaina", "Vince", "Bea", "Jomar"
    )

    val motherFirstNames = listOf(
        "Marites", "Lorna", "Elena", "Teresita", "Rosario", "Liza", "Evelyn", "Gloria", "Nenita", "Cora"
    )

    val fatherFirstNames = listOf(
        "Roberto", "Danilo", "Ramon", "Eduardo", "Arturo", "Nestor", "Renato", "Ernesto", "Ferdinand", "Lito"
    )

    val siblingFirstNames = listOf(
        "Junjun", "Aira", "Kuya Mark", "Ate Jen", "Kenji", "Mica", "Paolo", "Chloe", "Ian", "Gela"
    )

    val friendFirstNames = listOf(
        "Bogs", "Tine", "Jepoy", "Kaye", "Renz", "Yna", "Macmac", "Dianne", "Cyrus", "Pia", "Lester", "Migs"
    )

    val babyFirstNames = listOf(
        "Lucas", "Zoe", "Mateo", "Caleb", "Chloe", "Noah", "Amara", "Nathan", "Kiana", "Liam", "Sienna", "Gavin"
    )

    val surnames = listOf(
        "Dela Cruz", "Reyes", "Santos", "Mendoza", "Garcia", "Bautista", "Villanueva", "Aquino", "Lim", "Tan", "Morales", "Mercado"
    )

    val datingJobs = listOf(
        "Barista", "BPO Specialist", "Graphic Designer", "Nurse", "Teacher", "Software Dev",
        "Accountant", "Food Vlogger", "Event Planner", "Chef", "Architect", "Online Seller"
    )

    val degrees = listOf(
        DegreeOption("Nursing", true, "Malakas ang demand locally at pang-OFW pagka-PRC!"),
        DegreeOption("Accountancy", true, "Pwedeng CPA auditor o corporate finance manager."),
        DegreeOption("Civil Engineering", true, "Pang-construction, infrastructure, at abroad."),
        DegreeOption("Education (BSED/BEED)", true, "May PRC LET Board Exam — DepEd public school & private teacher!"),
        DegreeOption("Architecture", true, "May PRC ALE Board Exam — bahay, condo, at urban design!"),
        DegreeOption("Information Technology", false, "High-paying dev jobs at WFH opportunities."),
        DegreeOption("Business Administration", false, "Swak sa corporate Makati/BGC o sariling negosyo."),
        DegreeOption("Hospitality & Tourism", false, "Fast track sa hotels, cruise ships, at Dubai."),
        DegreeOption("Communication / Media Arts", false, "PR, journalism, TV production, at digital marketing!")
    )

    val careers = listOf(
        CareerOption(
            id = "FAST_FOOD",
            title = "Fast Food Service Crew",
            category = "Local",
            monthlySalaryPesos = 16_500L,
            minAge = 18,
            description = "Metro Manila min wage (₱645/day) — may libreng crew meal at experience!"
        ),
        CareerOption(
            id = "DELIVERY_RIDER",
            title = "Delivery Rider",
            category = "Local",
            monthlySalaryPesos = 22_000L,
            minAge = 18,
            description = "Hawakan ang sariling oras, ingat lang sa ulan at traffic."
        ),
        CareerOption(
            id = "TNVS_DRIVER",
            title = "TNVS Grab / Jeepney Driver",
            category = "Local",
            monthlySalaryPesos = 28_000L,
            minAge = 20,
            description = "Mas malaki ang kita (+₱10k/mo) kapag may sarili kang Sedan o SUV!"
        ),
        CareerOption(
            id = "VA_FREELANCER",
            title = "Virtual Assistant / WFH Freelancer",
            category = "Creative",
            monthlySalaryPesos = 42_000L,
            minAge = 18,
            minSmarts = 58,
            description = "US/AU client rates mula sa bahay — kailangan ng Fiber Wi-Fi at matibay na kape!"
        ),
        CareerOption(
            id = "HEALTH_WORKER",
            title = "Barangay Health / Clinic Nurse",
            category = "Licensed",
            monthlySalaryPesos = 24_000L,
            minAge = 21,
            minSmarts = 55,
            requiresCollege = true,
            description = "Frontliner sa komunidad — may HMO at PhilHealth benefits!"
        ),
        CareerOption(
            id = "DEPED_TEACHER",
            title = "Public School Teacher (DepEd — LPT)",
            category = "Licensed",
            monthlySalaryPesos = 29_000L,
            minAge = 21,
            minSmarts = 62,
            requiresCollege = true,
            requiresPrc = true,
            requiredDegree = "Education (BSED/BEED)",
            description = "Teacher I SG-11! Stable government benefits, chalk allowance, at 13th month!"
        ),
        CareerOption(
            id = "TESDA_TECH",
            title = "Certified Technician (TESDA)",
            category = "Skilled",
            monthlySalaryPesos = 25_000L,
            minAge = 18,
            requiresTesda = true,
            description = "In-demand electrician/mechanic dahil sa TESDA NC II."
        ),
        CareerOption(
            id = "BPO_AGENT",
            title = "BPO Call Center Agent",
            category = "BPO",
            monthlySalaryPesos = 24_000L,
            minAge = 18,
            minSmarts = 45,
            description = "Graveyard shift, malakas ang night diff at HMO benefits."
        ),
        CareerOption(
            id = "BPO_TL",
            title = "BPO Team Leader",
            category = "BPO",
            monthlySalaryPesos = 45_000L,
            minAge = 21,
            minSmarts = 60,
            description = "Ikaw na ang nag-coach ng agents at nagbabantay ng metrics."
        ),
        CareerOption(
            id = "CORP_ANALYST",
            title = "Makati Corporate Analyst",
            category = "Corporate",
            monthlySalaryPesos = 30_000L,
            minAge = 21,
            minSmarts = 58,
            requiresCollege = true,
            description = "Smart casual sa Ayala, iced coffee sa umaga, Excel sa gabi."
        ),
        CareerOption(
            id = "SOFTWARE_DEV",
            title = "Software Developer (WFH)",
            category = "Corporate",
            monthlySalaryPesos = 55_000L,
            minAge = 21,
            minSmarts = 70,
            requiresCollege = true,
            requiredDegree = "Information Technology",
            description = "Remote work, mataas ang sahod, kailangan lang ng Fiber Wi-Fi."
        ),
        CareerOption(
            id = "STARTUP_FOUNDER",
            title = "Tech / PH Startup Founder",
            category = "Corporate",
            monthlySalaryPesos = 185_000L,
            minAge = 24,
            minSmarts = 80,
            requiresCollege = true,
            placementCostPesos = 150_000L,
            description = "BGC pitch decks, angel investors, at high-risk/high-reward Pinoy tech!"
        ),
        CareerOption(
            id = "PRC_PRO",
            title = "PRC Licensed Professional",
            category = "Licensed",
            monthlySalaryPesos = 38_000L,
            minAge = 22,
            minSmarts = 65,
            requiresCollege = true,
            requiresPrc = true,
            description = "Respetadong Nurse, CPA, o Engineer na may PRC ID!"
        ),
        CareerOption(
            id = "OFW_DUBAI",
            title = "OFW — Dubai Service Specialist",
            category = "OFW",
            monthlySalaryPesos = 68_000L,
            minAge = 21,
            minSmarts = 45,
            isOfw = true,
            placementCostPesos = 35_000L,
            description = "Tax-free sahod sa UAE, pero nakaka-homesick tuwing Pasko."
        ),
        CareerOption(
            id = "OFW_JAPAN",
            title = "OFW — Japan Skilled Worker",
            category = "OFW",
            monthlySalaryPesos = 100_000L,
            minAge = 21,
            minSmarts = 55,
            requiresTesda = true,
            isOfw = true,
            placementCostPesos = 55_000L,
            description = "Mataas ang yen remittance para sa may TESDA certification!"
        ),
        CareerOption(
            id = "OFW_NURSE_ABROAD",
            title = "OFW — Senior Nurse / Pro Abroad",
            category = "OFW",
            monthlySalaryPesos = 165_000L,
            minAge = 23,
            minSmarts = 70,
            requiresCollege = true,
            requiresPrc = true,
            isOfw = true,
            placementCostPesos = 75_000L,
            description = "Dream career abroad para sa PRC passers — mabilis ang ipon!"
        ),
        CareerOption(
            id = "CONTENT_CREATOR",
            title = "Content Creator / Vlogger",
            category = "Creative",
            monthlySalaryPesos = 26_000L,
            minAge = 16,
            minSmarts = 40,
            description = "TikTok & YouTube vlogs — malakas ang brand deals kapag viral!"
        ),
        CareerOption(
            id = "BARANGAY_KAGAWAD",
            title = "Barangay Kagawad",
            category = "Public",
            monthlySalaryPesos = 22_000L,
            minAge = 21,
            minSmarts = 50,
            description = "Lingkod-bayan sa barangay hall — bida sa fiesta at projects!"
        ),
        CareerOption(
            id = "BARANGAY_CAPTAIN",
            title = "Barangay Captain (Kapitan)",
            category = "Public",
            monthlySalaryPesos = 38_000L,
            minAge = 25,
            minSmarts = 58,
            placementCostPesos = 40_000L,
            description = "Punong Barangay! Ikaw ang boss sa barangay hall at Lupong Tagapamayapa!"
        ),
        CareerOption(
            id = "CITY_MAYOR",
            title = "City Mayor",
            category = "Public",
            monthlySalaryPesos = 145_000L,
            minAge = 30,
            minSmarts = 70,
            requiresCollege = true,
            placementCostPesos = 250_000L,
            description = "Ikaw na ang nag-a-announce ng 'Walang Pasok!' sa buong lungsod!"
        ),
        CareerOption(
            id = "SENATOR",
            title = "Senador ng Pilipinas",
            category = "Public",
            monthlySalaryPesos = 295_000L,
            minAge = 35,
            minSmarts = 78,
            requiresCollege = true,
            placementCostPesos = 800_000L,
            description = "National politics (SG-31)! Gumawa ng batas at mag-debate sa Senado!"
        ),
        CareerOption(
            id = "OFW_SEAFARER",
            title = "OFW — Seafarer / Cruise Crew",
            category = "OFW",
            monthlySalaryPesos = 118_000L,
            minAge = 21,
            minSmarts = 50,
            requiresTesda = true,
            isOfw = true,
            placementCostPesos = 30_000L,
            description = "Sakay ng barko libot ang mundo — dolyar ang padala sa pamilya!"
        ),
        CareerOption(
            id = "PRO_PBA_PLAYER",
            title = "Pro PBA Basketball Player",
            category = "Fame",
            monthlySalaryPesos = 220_000L,
            minAge = 19,
            minSmarts = 40,
            description = "Drafted sa PBA! Unlock via UAAP/NCAA Basketball Varsity o Health 85+ & Porma 75+!"
        ),
        CareerOption(
            id = "PRO_ESPORTS",
            title = "Pro Esports Athlete (MLBB / Valo)",
            category = "Fame",
            monthlySalaryPesos = 145_000L,
            minAge = 17,
            minSmarts = 65,
            description = "MPL / International tournament prize pools! Unlock via Esports Varsity o Talino 85+!"
        ),
        CareerOption(
            id = "OPM_ARTISTA",
            title = "OPM Singer / Teleserye Artista",
            category = "Fame",
            monthlySalaryPesos = 260_000L,
            minAge = 18,
            minSmarts = 45,
            description = "Primetime bida & Araneta concert! Unlock via Band/Theater Guild, Porma 85+, o 50k+ Followers!"
        ),
        CareerOption(
            id = "FULLTIME_NEGOSYO",
            title = "Sari-Sari Store Owner",
            category = "Negosyo",
            monthlySalaryPesos = 12_000L,
            minAge = 18,
            description = "Full-time bantay sa sariling tindahan — boss mo sarili mo!"
        )
    )

    fun degreeOptionFor(degreeName: String): DegreeOption? =
        degrees.firstOrNull { it.name.equals(degreeName, ignoreCase = true) }

    fun degreeHasPrcBoard(degreeName: String): Boolean =
        degreeOptionFor(degreeName)?.hasPrcBoard == true

    fun careerById(careerId: String): CareerOption? =
        careers.firstOrNull { it.id == careerId }

    fun careerRequiresInterview(career: CareerOption): Boolean =
        career.id !in setOf("FAST_FOOD", "DELIVERY_RIDER", "TNVS_DRIVER", "FULLTIME_NEGOSYO")

    fun eligibilityMessage(life: SavedLife, career: CareerOption): String? {
        val extra = life.extraState()
        if (extra.isInJail) return "Nakakulong ka pa (${extra.jailYearsLeft} yrs left)"
        val studentLeaderPerk = extra.schoolClub == SchoolClubType.STUDENT_COUNCIL && career.category == "Public"
        val effectiveMinAge = if (studentLeaderPerk) (career.minAge - 3).coerceAtLeast(18) else career.minAge
        val effectiveMinSmarts = if (studentLeaderPerk) (career.minSmarts - 5).coerceAtLeast(35) else career.minSmarts
        if (life.age < effectiveMinAge) return "Kailangan edad $effectiveMinAge+"
        if (life.smarts < effectiveMinSmarts) return "Kailangan Talino $effectiveMinSmarts+"
        if (career.id == "PRO_PBA_PLAYER" && extra.schoolClub != SchoolClubType.BASKETBALL_VARSITY && (life.health < 85L || life.looks < 75L)) {
            return "Kailangan Basketball Varsity o Health 85+ & Porma 75+"
        }
        if (career.id == "PRO_ESPORTS" && extra.schoolClub != SchoolClubType.ESPORTS_TEAM && life.smarts < 85L) {
            return "Kailangan Esports Varsity o Talino 85+"
        }
        if (career.id == "OPM_ARTISTA" && extra.schoolClub != SchoolClubType.BAND_THEATER && life.looks < 85L && extra.vloggerFollowers < 50_000L) {
            return "Kailangan Band/Theater Guild, Porma 85+, o 50k+ Followers"
        }
        if (career.requiresCollege && life.education() != EducationLevel.GRADUATE) {
            return "Kailangan College Graduate"
        }
        if (career.requiresTesda && !life.tesdaCertified) {
            return "Kailangan ng TESDA NC II Cert"
        }
        if (career.requiresPrc && !life.prcLicensed) {
            return "Kailangan pumasa sa PRC Board Exam"
        }
        if (career.requiredDegree != null && life.degree != career.requiredDegree) {
            return "Para sa ${career.requiredDegree} grads"
        }
        if (career.isOfw && ValidIdType.PASSPORT !in extra.ownedIds) {
            return "Kailangan ng DFA Passport (sa Bayarin tab)"
        }
        if (extra.hasCriminalRecord && career.category in setOf("Corporate", "Licensed", "OFW", "Public")) {
            return "May hit sa NBI Clearance (Criminal Record)"
        }
        if (career.placementCostPesos > 0L && life.cashPesos < career.placementCostPesos) {
            return "Kailangan ₱${career.placementCostPesos} pang-placement/campaign"
        }
        if (career.id == "FULLTIME_NEGOSYO" && life.sariSariLevel < 1L) {
            return "Magtayo muna ng Sari-Sari Store"
        }
        return null
    }
}
