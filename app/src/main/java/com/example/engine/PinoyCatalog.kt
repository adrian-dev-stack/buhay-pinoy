package com.example.engine

import com.example.model.EducationLevel
import com.example.model.SavedLife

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
        "Cebu City",
        "Davao City",
        "Iloilo City",
        "Baguio City",
        "Cavite",
        "Laguna",
        "Pampanga",
        "Bacolod",
        "Cagayan de Oro"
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
        DegreeOption("Information Technology", false, "High-paying dev jobs at WFH opportunities."),
        DegreeOption("Business Administration", false, "Swak sa corporate Makati/BGC o sariling negosyo."),
        DegreeOption("Hospitality & Tourism", false, "Fast track sa hotels, cruise ships, at Dubai.")
    )

    val careers = listOf(
        CareerOption(
            id = "FAST_FOOD",
            title = "Fast Food Service Crew",
            category = "Local",
            monthlySalaryPesos = 14_500L,
            minAge = 18,
            description = "Masipag na simula — may libreng crew meal at experience!"
        ),
        CareerOption(
            id = "DELIVERY_RIDER",
            title = "Delivery Rider",
            category = "Local",
            monthlySalaryPesos = 20_500L,
            minAge = 18,
            description = "Hawakan ang sariling oras, ingat lang sa ulan at traffic."
        ),
        CareerOption(
            id = "TESDA_TECH",
            title = "Certified Technician (TESDA)",
            category = "Skilled",
            monthlySalaryPesos = 26_000L,
            minAge = 18,
            requiresTesda = true,
            description = "In-demand electrician/mechanic dahil sa TESDA NC II."
        ),
        CareerOption(
            id = "BPO_AGENT",
            title = "BPO Call Center Agent",
            category = "BPO",
            monthlySalaryPesos = 25_000L,
            minAge = 18,
            minSmarts = 45,
            description = "Graveyard shift, malakas ang night diff at HMO benefits."
        ),
        CareerOption(
            id = "BPO_TL",
            title = "BPO Team Leader",
            category = "BPO",
            monthlySalaryPesos = 46_000L,
            minAge = 21,
            minSmarts = 60,
            description = "Ikaw na ang nag-coach ng agents at nagbabantay ng metrics."
        ),
        CareerOption(
            id = "CORP_ANALYST",
            title = "Makati Corporate Analyst",
            category = "Corporate",
            monthlySalaryPesos = 32_000L,
            minAge = 21,
            minSmarts = 58,
            requiresCollege = true,
            description = "Smart casual sa Ayala, iced coffee sa umaga, Excel sa gabi."
        ),
        CareerOption(
            id = "SOFTWARE_DEV",
            title = "Software Developer (WFH)",
            category = "Corporate",
            monthlySalaryPesos = 58_000L,
            minAge = 21,
            minSmarts = 70,
            requiresCollege = true,
            requiredDegree = "Information Technology",
            description = "Remote work, mataas ang sahod, kailangan lang ng Fiber Wi-Fi."
        ),
        CareerOption(
            id = "PRC_PRO",
            title = "PRC Licensed Professional",
            category = "Licensed",
            monthlySalaryPesos = 48_000L,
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
            monthlySalaryPesos = 72_000L,
            minAge = 21,
            minSmarts = 45,
            isOfw = true,
            placementCostPesos = 25_000L,
            description = "Tax-free sahod sa UAE, pero nakaka-homesick tuwing Pasko."
        ),
        CareerOption(
            id = "OFW_JAPAN",
            title = "OFW — Japan Skilled Worker",
            category = "OFW",
            monthlySalaryPesos = 105_000L,
            minAge = 21,
            minSmarts = 55,
            requiresTesda = true,
            isOfw = true,
            placementCostPesos = 35_000L,
            description = "Mataas ang yen remittance para sa may TESDA certification!"
        ),
        CareerOption(
            id = "OFW_NURSE_ABROAD",
            title = "OFW — Senior Nurse / Pro Abroad",
            category = "OFW",
            monthlySalaryPesos = 155_000L,
            minAge = 23,
            minSmarts = 70,
            requiresCollege = true,
            requiresPrc = true,
            isOfw = true,
            placementCostPesos = 45_000L,
            description = "Dream career abroad para sa PRC passers — mabilis ang ipon!"
        ),
        CareerOption(
            id = "CONTENT_CREATOR",
            title = "Content Creator / Vlogger",
            category = "Creative",
            monthlySalaryPesos = 34_000L,
            minAge = 16,
            minSmarts = 40,
            description = "TikTok & YouTube vlogs — malakas ang brand deals kapag viral!"
        ),
        CareerOption(
            id = "BARANGAY_KAGAWAD",
            title = "Barangay Kagawad",
            category = "Public",
            monthlySalaryPesos = 28_000L,
            minAge = 21,
            minSmarts = 50,
            description = "Lingkod-bayan sa barangay hall — bida sa fiesta at projects!"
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
            id = "FULLTIME_NEGOSYO",
            title = "Sari-Sari Store Owner",
            category = "Negosyo",
            monthlySalaryPesos = 12_000L,
            minAge = 18,
            description = "Full-time bantay sa sariling tindahan — boss mo sarili mo!"
        )
    )

    fun eligibilityMessage(life: SavedLife, career: CareerOption): String? {
        if (life.age < career.minAge) return "Kailangan edad ${career.minAge}+"
        if (life.smarts < career.minSmarts) return "Kailangan Talino ${career.minSmarts}+"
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
        if (career.placementCostPesos > 0L && life.cashPesos < career.placementCostPesos) {
            return "Kailangan ₱${career.placementCostPesos} pang-placement/docs"
        }
        if (career.id == "FULLTIME_NEGOSYO" && life.sariSariLevel < 1L) {
            return "Magtayo muna ng Sari-Sari Store"
        }
        return null
    }
}
