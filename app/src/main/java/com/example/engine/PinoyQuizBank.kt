package com.example.engine

import com.example.model.ActiveQuizChallenge
import com.example.model.CrimeOption
import com.example.model.QuizChallengeType
import com.example.model.QuizQuestion

object PinoyQuizBank {

    private val stateUniversityQuestions = listOf(
        QuizQuestion(
            prompt = "Kung ₱150 ang isang kilo ng bigas at bumili ka ng 3 kilo, magkano ang sukli mo sa ₱500?",
            choices = listOf("₱50", "₱100", "₱150", "₱350"),
            correctIndex = 0,
            explanation = "3 × ₱150 = ₱450, kaya ₱500 - ₱450 = ₱50 ang sukli."
        ),
        QuizQuestion(
            prompt = "Sino ang Pambansang Bayani na sumulat ng 'Noli Me Tángere' at 'El Filibusterismo'?",
            choices = listOf("Andres Bonifacio", "Dr. José Rizal", "Emilio Aguinaldo", "Apolinario Mabini"),
            correctIndex = 1,
            explanation = "Si Dr. José Rizal ang may-akda ng Noli Me Tángere at El Filibusterismo."
        ),
        QuizQuestion(
            prompt = "Ano ang halaga ng x sa equation na: 2x + 6 = 16?",
            choices = listOf("3", "5", "8", "10"),
            correctIndex = 1,
            explanation = "2x = 16 - 6 = 10, kaya x = 5."
        ),
        QuizQuestion(
            prompt = "Anong proseso ang ginagamit ng mga halaman upang gumawa ng pagkain mula sa sikat ng araw?",
            choices = listOf("Evaporation", "Photosynthesis", "Condensation", "Respiration"),
            correctIndex = 1,
            explanation = "Photosynthesis ang paggawa ng pagkain ng halaman gamit ang sikat ng araw, tubig, at CO2."
        ),
        QuizQuestion(
            prompt = "Ilan ang bituin sa watawat ng Pilipinas na kumakatawan sa Luzon, Visayas, at Mindanao?",
            choices = listOf("2", "3", "5", "8"),
            correctIndex = 1,
            explanation = "Tatlong bituin (Luzon, Visayas, Mindanao) at 8 sinag ng araw."
        ),
        QuizQuestion(
            prompt = "Magkano ang 15% ng 200?",
            choices = listOf("15", "20", "30", "45"),
            correctIndex = 2,
            explanation = "0.15 × 200 = 30."
        ),
        QuizQuestion(
            prompt = "Alin sa mga pangungusap ang may tamang English grammar?",
            choices = listOf(
                "She don't like coffee.",
                "She doesn't like coffee.",
                "She didn't liked coffee.",
                "She not likes coffee."
            ),
            correctIndex = 1,
            explanation = "'She doesn't like coffee.' ang tamang singular subject-verb agreement."
        ),
        QuizQuestion(
            prompt = "Ano ang pinakamalaking pulo sa Pilipinas?",
            choices = listOf("Mindanao", "Palawan", "Luzon", "Cebu"),
            correctIndex = 2,
            explanation = "Luzon ang pinakamalaking pulo sa Pilipinas."
        ),
        QuizQuestion(
            prompt = "Aling planeta ang pinakamalapit sa Araw?",
            choices = listOf("Venus", "Mars", "Mercury", "Earth"),
            correctIndex = 2,
            explanation = "Mercury ang unang planeta at pinakamalapit sa Araw."
        ),
        QuizQuestion(
            prompt = "Ano ang pambansang wika ng Pilipinas ayon sa 1987 Constitution?",
            choices = listOf("English", "Cebuano", "Filipino", "Spanish"),
            correctIndex = 2,
            explanation = "Filipino ang opisyal na pambansang wika ng Pilipinas."
        )
    )

    private val nursingPrcQuestions = listOf(
        QuizQuestion(
            prompt = "Ano ang pinaka-epektibong unang hakbang para maiwasan ang pagkalat ng impeksyon sa ospital?",
            choices = listOf("Pag-inom ng bitamina", "Tamang paghuhugas ng kamay", "Pagbukas ng bintana", "Pag-inom ng tubig"),
            correctIndex = 1,
            explanation = "Hand hygiene / tamang paghuhugas ng kamay ang #1 defense laban sa infection."
        ),
        QuizQuestion(
            prompt = "Ano ang normal na resting heart rate (pulso) ng isang malusog na adult?",
            choices = listOf("20–40 bpm", "60–100 bpm", "120–160 bpm", "180–200 bpm"),
            correctIndex = 1,
            explanation = "60 hanggang 100 beats per minute ang normal adult resting heart rate."
        ),
        QuizQuestion(
            prompt = "Ano ang normal na body temperature ng tao sa Celsius?",
            choices = listOf("34.0°C", "37.0°C", "39.5°C", "41.0°C"),
            correctIndex = 1,
            explanation = "Humigit-kumulang 36.5°C–37.5°C (37°C average) ang normal body temperature."
        ),
        QuizQuestion(
            prompt = "Aling blood type ang kilalang 'Universal Red Blood Cell Donor'?",
            choices = listOf("AB+", "O-", "A+", "B-"),
            correctIndex = 1,
            explanation = "Type O Negative (O-) ay walang A, B, o Rh antigens sa red blood cells."
        ),
        QuizQuestion(
            prompt = "Aling organ ang pangunahing nagbo-bomba ng dugo sa buong katawan?",
            choices = listOf("Baga (Lungs)", "Puso (Heart)", "Atay (Liver)", "Bato (Kidney)"),
            correctIndex = 1,
            explanation = "Ang puso ang nagbo-bomba ng dugo sa circulatory system."
        )
    )

    private val accountancyPrcQuestions = listOf(
        QuizQuestion(
            prompt = "Ano ang pangunahing Accounting Equation?",
            choices = listOf(
                "Assets = Liabilities + Equity",
                "Assets + Liabilities = Equity",
                "Revenue = Assets - Equity",
                "Cash = Profit + Debt"
            ),
            correctIndex = 0,
            explanation = "Laging balanse ang Balance Sheet: Assets = Liabilities + Owner's Equity."
        ),
        QuizQuestion(
            prompt = "Ano ang karaniwang standard Value-Added Tax (VAT) rate sa Pilipinas?",
            choices = listOf("5%", "8%", "12%", "20%"),
            correctIndex = 2,
            explanation = "12% ang standard VAT rate sa Pilipinas."
        ),
        QuizQuestion(
            prompt = "Ano ang normal balance ng Cash account sa accounting ledger?",
            choices = listOf("Credit", "Debit", "Zero", "Equity"),
            correctIndex = 1,
            explanation = "Ang Cash ay isang Asset, kaya Debit ang normal balance nito."
        ),
        QuizQuestion(
            prompt = "Aling financial statement ang nagpapakita ng kita (Revenue) at gastos (Expenses) sa loob ng isang period?",
            choices = listOf("Balance Sheet", "Income Statement", "Trial Balance", "Bank Reconciliation"),
            correctIndex = 1,
            explanation = "Income Statement (Profit & Loss) ang nagpapakita ng revenues minus expenses."
        ),
        QuizQuestion(
            prompt = "Ano ang tawag sa unti-unting pagbaba ng halaga ng equipment o gusali bawat taon?",
            choices = listOf("Inflation", "Depreciation", "Dividend", "Liquidity"),
            correctIndex = 1,
            explanation = "Depreciation ang pag-allocate ng cost ng tangible fixed asset sa useful life nito."
        )
    )

    private val civilEngPrcQuestions = listOf(
        QuizQuestion(
            prompt = "Ano ang SI unit ng Force (lakas) sa physics at structural engineering?",
            choices = listOf("Watt", "Newton", "Joule", "Volt"),
            correctIndex = 1,
            explanation = "Newton (N) ang SI unit ng force (mass × acceleration)."
        ),
        QuizQuestion(
            prompt = "Alin sa mga ito ang vertical structural member na pangunahing sumasalo ng compression load?",
            choices = listOf("Column (Haligi)", "Window Sill", "Gutter", "Paint Coat"),
            correctIndex = 0,
            explanation = "Ang Column o haligi ang vertical member na nagdadala ng load pababa sa footing."
        ),
        QuizQuestion(
            prompt = "Sa right triangle na may sides 3m at 4m, gaano kahaba ang hypotenuse?",
            choices = listOf("5m", "6m", "7m", "12m"),
            correctIndex = 0,
            explanation = "Pythagorean theorem: √(3² + 4²) = √25 = 5m."
        ),
        QuizQuestion(
            prompt = "Bakit nilalagyan ng steel rebar (bakal) ang concrete sa gusali?",
            choices = listOf(
                "Para mas bumigat lang",
                "Para dagdagan ang tensile strength ng concrete",
                "Para mas mabilis matuyo ang pintura",
                "Para hindi na kailangan ng semento"
            ),
            correctIndex = 1,
            explanation = "Malakas ang concrete sa compression pero mahina sa tension — bakal ang sumasalo ng tension."
        ),
        QuizQuestion(
            prompt = "Ano ang pangunahing sangkap ng concrete mix bukod sa tubig at buhangin/graba?",
            choices = listOf("Cement (Semento)", "Asin", "Asukal", "Langis"),
            correctIndex = 0,
            explanation = "Cement + water + aggregates (sand & gravel) ang bumubuo sa concrete."
        )
    )

    private val tesdaQuestions = listOf(
        QuizQuestion(
            prompt = "Bago mag-ayos ng electrical wiring sa bahay, ano ang PINAKAUNANG dapat gawin?",
            choices = listOf(
                "Basain ang kamay",
                "I-off ang main circuit breaker",
                "Hawakan agad ang live wire",
                "Buksan lahat ng ilaw"
            ),
            correctIndex = 1,
            explanation = "Safety first! Laging i-off ang main circuit breaker bago gumawa sa electrical lines."
        ),
        QuizQuestion(
            prompt = "Ano ang ibig sabihin ng PPE sa workshop at construction sites?",
            choices = listOf(
                "Public Power Energy",
                "Personal Protective Equipment",
                "Philippine Project Entry",
                "Practical Pipe Engine"
            ),
            correctIndex = 1,
            explanation = "Personal Protective Equipment (helmet, gloves, goggles, safety shoes) ang nagpoprotekta sa worker."
        ),
        QuizQuestion(
            prompt = "Sa paggamit ng fire extinguisher, ano ang ibig sabihin ng 'PASS'?",
            choices = listOf(
                "Push, Aim, Shake, Spray",
                "Pull, Aim, Squeeze, Sweep",
                "Point, Activate, Stop, Stand",
                "Press, Alert, Spray, Save"
            ),
            correctIndex = 1,
            explanation = "Pull the pin, Aim at the base, Squeeze the handle, Sweep side to side."
        ),
        QuizQuestion(
            prompt = "Anong gamit ang sinusukat ang voltage, current, at resistance ng circuit?",
            choices = listOf("Hammer", "Multimeter", "Plumb Bob", "Spirit Level"),
            correctIndex = 1,
            explanation = "Multimeter (VOM) ang ginagamit ng technicians sa pagsukat ng voltage at continuity."
        ),
        QuizQuestion(
            prompt = "Bakit mahalagang paghiwalayin ang hilaw na karne at gulay sa kusina o food service?",
            choices = listOf(
                "Para mas mahal ang presyo",
                "Para maiwasan ang cross-contamination at food poisoning",
                "Para mas matagal maluto",
                "Wala namang epekto"
            ),
            correctIndex = 1,
            explanation = "Pinipigilan nito ang paglipat ng bacteria mula sa hilaw na karne papunta sa pagkain."
        )
    )

    private val softwareDevInterviewQuestions = listOf(
        QuizQuestion(
            prompt = "Tech Interview: Ano ang ibig sabihin ng HTTP Status Code 404?",
            choices = listOf("Success / OK", "Not Found", "Server Rebooting", "Payment Required"),
            correctIndex = 1,
            explanation = "404 Not Found — hindi mahanap ng server ang hinihinging resource."
        ),
        QuizQuestion(
            prompt = "Tech Interview: Para saan ginagamit ang Git sa software development?",
            choices = listOf(
                "Pag-edit ng video",
                "Version control at team collaboration sa code",
                "Pagpapabilis ng Wi-Fi router",
                "Pag-print ng ID"
            ),
            correctIndex = 1,
            explanation = "Git ang standard version control system para ma-track ang changes sa source code."
        ),
        QuizQuestion(
            prompt = "Tech Interview: Ano ang dalawang posibleng value ng isang Boolean data type?",
            choices = listOf("0 at 9", "true at false", "yes at maybe", "A at Z"),
            correctIndex = 1,
            explanation = "Boolean ay nagho-hold lang ng true o false."
        ),
        QuizQuestion(
            prompt = "Tech Interview: Ano ang ibig sabihin ng HTML?",
            choices = listOf(
                "HyperText Markup Language",
                "High Tech Machine Logic",
                "Home Tool Multi Link",
                "Hyper Transfer Mail Line"
            ),
            correctIndex = 0,
            explanation = "HyperText Markup Language ang standard language para sa web pages."
        )
    )

    private val bpoInterviewQuestions = listOf(
        QuizQuestion(
            prompt = "BPO Interview: Galit na galit ang customer sa linya. Ano ang PINAKATAMANG unang gawin?",
            choices = listOf(
                "Sigawan din para tumahimik",
                "Makinig nang kalmado, magpakita ng empathy, at alamin ang problema",
                "Babaan agad ng telepono",
                "Sabihing kasalanan niya iyon"
            ),
            correctIndex = 1,
            explanation = "Active listening at empathy ang susi sa pag-de-escalate ng irate caller."
        ),
        QuizQuestion(
            prompt = "BPO Interview: Nanghihingi ng customer account password ang ibang caller nang walang verification. Ano gagawin mo?",
            choices = listOf(
                "Ibigay agad para mabilis",
                "Huwag ibigay at sundin ang strict identity verification at data privacy policy",
                "I-post sa group chat",
                "Hulaan na lang ang sagot"
            ),
            correctIndex = 1,
            explanation = "Data privacy at account verification ay non-negotiable sa BPO industry."
        ),
        QuizQuestion(
            prompt = "BPO Interview: Alin ang pinaka-propesyonal na closing statement sa call?",
            choices = listOf(
                "'Sige bye na, gutom na ako.'",
                "'Is there anything else I can help you with today? Thank you for calling!'",
                "'Tapos na 'yan, huwag ka na tumawag.'",
                "'Okay na siguro 'yan.'"
            ),
            correctIndex = 1,
            explanation = "Magalang, malinaw, at customer-focused na closing ang hinahanap ng QA!"
        ),
        QuizQuestion(
            prompt = "BPO Interview: Kung hindi mo alam ang sagot sa tanong ng customer, ano ang dapat gawin?",
            choices = listOf(
                "Mag-imbento ng sagot",
                "Magpaalam nang maayos na i-hold sila saglit at i-check ang tamang info sa knowledge base o TL",
                "I-mute nang 10 minuto nang walang paalam",
                "Sabihing 'Google mo na lang'"
            ),
            correctIndex = 1,
            explanation = "Laging accurate info! Humingi ng permission bago mag-hold at i-verify ang sagot."
        )
    )

    private val ofwInterviewQuestions = listOf(
        QuizQuestion(
            prompt = "OFW Readiness: Bago magbayad sa recruitment agency, saan mo dapat i-verify kung legal sila?",
            choices = listOf(
                "Sa random Facebook comment lang",
                "Sa DMW (Department of Migrant Workers / dating POEA) official list",
                "Sa kapitbahay lang",
                "Hindi na kailangan i-check"
            ),
            correctIndex = 1,
            explanation = "Laging i-verify ang lisensya ng agency at job order sa DMW para iwas illegal recruitment."
        ),
        QuizQuestion(
            prompt = "OFW Readiness: May nag-alok ng trabaho abroad pero 'Tourist Visa' daw muna ang gagamitin. Tama ba ito?",
            choices = listOf(
                "Oo, mas mabilis daw",
                "Hindi! Dapat legal na Employment / Work Visa ang gamitin",
                "Pwede basta may picture sa airport",
                "Bahala na pagdating doon"
            ),
            correctIndex = 1,
            explanation = "Delikado at ilegal magtrabaho gamit ang tourist visa — dapat proper work visa at OEC."
        ),
        QuizQuestion(
            prompt = "OFW Readiness: Kung magkaproblema ka sa employer sa ibang bansa, kanino ka pwedeng humingi ng tulong?",
            choices = listOf(
                "Philippine Embassy / Migrant Workers Office (MWO) at OWWA",
                "Magtago na lang at huwag sabihin kahit kanino",
                "Ibigay ang passport sa kahit sino",
                "Umutang ulit ng malaki"
            ),
            correctIndex = 0,
            explanation = "Ang Philippine Embassy, MWO, at OWWA ang opisyal na sandalan ng mga OFW abroad."
        ),
        QuizQuestion(
            prompt = "OFW Readiness: Ano ang pinakamatalinong gawin sa malaking bahagi ng unang remittance sahod mo?",
            choices = listOf(
                "Ubusin lahat sa luho agad",
                "Mag-budget para sa pamilya at magtabi ng sariling emergency savings",
                "Ipautang lahat nang walang kasulatan",
                "Itaya lahat sa sugal"
            ),
            correctIndex = 1,
            explanation = "Mahalaga ang padala, pero kailangan din ng OFW ng sariling emergency fund at ipon!"
        )
    )

    private val generalCareerInterviewQuestions = listOf(
        QuizQuestion(
            prompt = "Job Interview: Malapit na ang deadline ng team project pero mukhang kukulangin ka sa oras. Ano gagawin mo?",
            choices = listOf(
                "Mag-absent na lang sa araw ng deadline",
                "Mag-communicate agad sa manager/team para ma-prioritize o makahingi ng tulong",
                "Sisihin ang katrabaho",
                "Magpasa ng blankong file"
            ),
            correctIndex = 1,
            explanation = "Maagang komunikasyon at accountability ang hinahanap ng employers."
        ),
        QuizQuestion(
            prompt = "Job Interview: Nakakita ka ng pagkakamali sa report na ikaw ang gumawa. Ano ang tamang aksyon?",
            choices = listOf(
                "Itago at umasang walang makakapansin",
                "Aminin agad, itama ang mali, at siguraduhing hindi mauulit",
                "Ilagay ang pangalan ng iba",
                "I-delete ang buong folder"
            ),
            correctIndex = 1,
            explanation = "Integrity at ownership sa trabaho ang nagpapaangat ng karera."
        ),
        QuizQuestion(
            prompt = "Job Interview: Bakit mahalaga ang teamwork sa opisina o barangay?",
            choices = listOf(
                "Para may mapagpasahan ng lahat ng trabaho",
                "Mas mabilis, mas pulido, at mas magaan ang resulta kapag nagtutulungan",
                "Para mas mahaba ang chismisan",
                "Hindi naman kailangan ang teamwork"
            ),
            correctIndex = 1,
            explanation = "Collaboration ang nagpapalakas sa bawat organisasyon."
        ),
        QuizQuestion(
            prompt = "Job Interview: May conflict ka sa katrabaho tungkol sa isang task. Paano mo ito aayusin?",
            choices = listOf(
                "Mag-parinig sa social media",
                "Kausapin siya nang pribado at mahinahon para magkasundo sa solusyon",
                "Huwag na lang siya pansinin habambuhay",
                "Gumawa ng chismis sa pantry"
            ),
            correctIndex = 1,
            explanation = "Professional, private, at calm communication ang tamang conflict resolution."
        )
    )

    private val ltoExamQuestions = listOf(
        QuizQuestion(
            prompt = "LTO Exam: Ano ang ibig sabihin ng Double Solid Yellow Line sa gitna ng kalsada?",
            choices = listOf(
                "Pwede mag-overtake kahit kailan",
                "Bawal mag-overtake o tumawid sa kabilang lane",
                "Parking area ito",
                "Fast lane para sa motorsiklo"
            ),
            correctIndex = 1,
            explanation = "Ang double solid yellow line ay mahigpit na nagbabawal ng overtaking sa magkabilang direksyon."
        ),
        QuizQuestion(
            prompt = "LTO Exam: Ano ang ibig sabihin ng kumikislap na DILAW (flashing yellow) na traffic light?",
            choices = listOf(
                "Bilis-bilisan ang takbo",
                "Magbagal at magpatuloy nang may dobleng pag-iingat",
                "Bawal na pumasok sa kalsada",
                "Mag-U-turn agad"
            ),
            correctIndex = 1,
            explanation = "Flashing yellow light = Proceed with caution (magbagal at tingnan ang intersection)."
        ),
        QuizQuestion(
            prompt = "LTO Exam: Ayon sa Anti-Distracted Driving Act (RA 10913), pwede ka bang mag-text habang nagda-drive?",
            choices = listOf(
                "Oo, kapag mabilis ka mag-type",
                "Hindi! Bawal gumamit ng cellphone habang nagmamaneho o naka-red light",
                "Pwede kapag gabi lang",
                "Pwede sa expressway lang"
            ),
            correctIndex = 1,
            explanation = "Bawal ang paghawak at pag-text sa cellphone habang nagmamaneho sa ilalim ng RA 10913."
        ),
        QuizQuestion(
            prompt = "LTO Exam: Sino ang may Right of Way sa pedestrian lane (zebra crossing)?",
            choices = listOf(
                "Mga tumatawid na tao (pedestrians)",
                "Ang pinakamalaking SUV",
                "Ang pinakamaingay bumusina",
                "Ang motorsiklong nagmamadali"
            ),
            correctIndex = 0,
            explanation = "Laging may right of way ang pedestrians sa pedestrian crossing."
        ),
        QuizQuestion(
            prompt = "LTO Exam: Anong hugis ang karaniwang STOP sign sa kalsada?",
            choices = listOf("Bilog", "Octagon (8 sides)", "Parihaba", "Tatsulok"),
            correctIndex = 1,
            explanation = "Pulang octagon ang standard STOP sign para madaling makilala kahit sa likod."
        )
    )

    private val courtDefenseQuestions = listOf(
        QuizQuestion(
            prompt = "Court Defense: Ayon sa 1987 Philippine Constitution, ano ang estado ng akusado hangga't hindi napapatunayang nagkasala?",
            choices = listOf(
                "Guilty agad",
                "Presumed innocent until proven guilty beyond reasonable doubt",
                "Kulong muna nang walang hearing",
                "Depende sa dami ng likes sa social media"
            ),
            correctIndex = 1,
            explanation = "Presumption of innocence ang pangunahing karapatan ng bawat mamamayan sa korte."
        ),
        QuizQuestion(
            prompt = "Court Defense: Ano ang 'Miranda Rights' kapag inaaresto ang isang tao?",
            choices = listOf(
                "Karapatang manahimik (remain silent) at kumuha ng abogado",
                "Karapatang tumakbo palayo sa pulis",
                "Karapatang huwag na humarap sa korte",
                "Libreng pagkain sa restaurant"
            ),
            correctIndex = 0,
            explanation = "May karapatan kang manahimik at magkaroon ng competent, independent counsel (abogado)."
        ),
        QuizQuestion(
            prompt = "Court Defense: Aling dokumento ang karaniwang kailangan ng pulis bago maghalughog sa loob ng bahay?",
            choices = listOf("Barangay flyer", "Search Warrant mula sa Hukom (Judge)", "Receipt sa grocery", "ID sa gym"),
            correctIndex = 1,
            explanation = "Kailangan ng valid Search Warrant na inisyu ng judge maliban sa limitadong legal exceptions."
        ),
        QuizQuestion(
            prompt = "Court Defense: Ano ang tawag sa 'Alibi' defense sa paglilitis?",
            choices = listOf(
                "Pagpapatunay na wala ka sa lugar ng krimen nang mangyari ito",
                "Pag-amin sa lahat ng paratang",
                "Pagbabayad ng multa sa traffic",
                "Pag-post ng vlog sa korte"
            ),
            correctIndex = 0,
            explanation = "Ang alibi ay ebidensyang nasa ibang lugar ka nang mangyari ang insidente."
        ),
        QuizQuestion(
            prompt = "Court Defense: Kung wala kang pambayad ng private lawyer, sinong ahensya ng gobyerno ang nagbibigay ng libreng abogado?",
            choices = listOf("MMDA", "PAO (Public Attorney's Office)", "PAGASA", "LTO"),
            correctIndex = 1,
            explanation = "Ang Public Attorney's Office (PAO) ang nagbibigay ng libreng legal defense sa kwalipikadong Pilipino."
        )
    )

    private val educationLetQuestions = listOf(
        QuizQuestion(
            prompt = "PRC LET (Education): Alin sa mga sumusunod ang pangunahing batas na nagtatag ng K-12 Basic Education Program sa Pilipinas?",
            choices = listOf(
                "RA 10533 (Enhanced Basic Education Act of 2013)",
                "RA 9003 (Ecological Solid Waste Act)",
                "RA 10913 (Anti-Distracted Driving Act)",
                "RA 7394 (Consumer Act)"
            ),
            correctIndex = 0,
            explanation = "Ang RA 10533 ang Enhanced Basic Education Act of 2013 na nagpatupad ng K-12 curriculum."
        ),
        QuizQuestion(
            prompt = "PRC LET (Education): Ano ang tawag sa pag-assess ng estudyante HABANG nagtuturo para agad malaman ang kahinaan nila?",
            choices = listOf(
                "Summative Assessment",
                "Formative Assessment",
                "Placement Exam",
                "Entrance Exam"
            ),
            correctIndex = 1,
            explanation = "Formative assessment ang ginagamit habang nagaganap ang pagtuturo para magbigay ng agarang feedback."
        ),
        QuizQuestion(
            prompt = "PRC LET (Education): Ayon sa Code of Ethics for Professional Teachers, ano ang dapat gawin ng guro kapag nahihirapan ang mag-aaral?",
            choices = listOf(
                "Pahiyain sa harap ng buong klase",
                "Bigyan ng patas na gabay, remedial help, at respeto",
                "Huwag na lang pansinin hanggang matapos ang taon",
                "Bawasan agad ang grades nang walang dahilan"
            ),
            correctIndex = 1,
            explanation = "Dapat laging propesyonal, makatarungan, at mapagkalinga ang guro sa bawat estudyante."
        ),
        QuizQuestion(
            prompt = "PRC LET (Education): Sino ang may-akda ng 'Noli Me Tangere' at 'El Filibusterismo' na itinuturo sa ilalim ng Rizal Law (RA 1425)?",
            choices = listOf("Andres Bonifacio", "Dr. Jose P. Rizal", "Apolinario Mabini", "Emilio Jacinto"),
            correctIndex = 1,
            explanation = "Si Dr. Jose P. Rizal ang pambansang bayani na sumulat ng Noli Me Tangere at El Filibusterismo."
        )
    )

    private val architectureAleQuestions = listOf(
        QuizQuestion(
            prompt = "PRC ALE (Architecture): Anong batas sa Pilipinas ang kilala bilang National Building Code of the Philippines?",
            choices = listOf("PD 1096", "RA 10963", "PD 851", "RA 8293"),
            correctIndex = 0,
            explanation = "Ang Presidential Decree No. 1096 (PD 1096) ang National Building Code of the Philippines."
        ),
        QuizQuestion(
            prompt = "PRC ALE (Architecture): Sa tropical Philippine architecture (tulad ng Bahay Kubo at Bahay na Bato), bakit mahalaga ang malalaking bintana at mataas na kisame?",
            choices = listOf(
                "Para mas mainit sa loob",
                "Para sa passive cooling at natural cross-ventilation laban sa init ng Pilipinas",
                "Para mas mahal ang pintura",
                "Para walang makapasok na liwanag"
            ),
            correctIndex = 1,
            explanation = "Natural cross-ventilation at passive cooling ang pundasyon ng tropical architecture sa Pilipinas."
        ),
        QuizQuestion(
            prompt = "PRC ALE (Architecture): Ano ang pangunahing layunin ng BP 344 (Accessibility Law) sa disenyo ng mga gusali sa Pilipinas?",
            choices = listOf(
                "Pampaganda lang ng facade",
                "Masiguro na accessible at ligtas ang gusali para sa Persons with Disabilities (PWDs) at Seniors",
                "Dagdagan ang parking fee",
                "Bawasan ang bilang ng hagdan"
            ),
            correctIndex = 1,
            explanation = "Ang Batas Pambansa Blg. 344 ay nag-aatas ng ramps, handrails, at accessible facilities para sa PWDs."
        ),
        QuizQuestion(
            prompt = "PRC ALE (Architecture): Anong sukat sa plano ang karaniwang ginagamit para ipakita ang relasyon ng gusali sa kalsada at katabing lote?",
            choices = listOf("Site Development Plan", "Electrical Riser Diagram", "Door Schedule", "Plumbing Isometric"),
            correctIndex = 0,
            explanation = "Ang Site Development Plan ang nagpapakita ng lote, setbacks, building footprint, at kalsada."
        )
    )

    private fun pickQuestions(bank: List<QuizQuestion>): List<QuizQuestion> =
        bank.shuffled().take(3)

    fun buildStateUniversityExam(degree: DegreeOption): ActiveQuizChallenge = ActiveQuizChallenge(
        type = QuizChallengeType.STATE_U_ENTRANCE,
        title = "State University Entrance Exam",
        subtitle = "Sagutin nang tama ang hindi bababa sa 2 sa 3 tanong para matanggap sa ${degree.name} bilang Iskolar ng Bayan!",
        passScore = 2,
        questions = pickQuestions(stateUniversityQuestions),
        degreeName = degree.name
    )

    fun buildPrcBoardExam(degreeName: String): ActiveQuizChallenge {
        val bank = when {
            degreeName.contains("Nursing", ignoreCase = true) -> nursingPrcQuestions
            degreeName.contains("Accountancy", ignoreCase = true) -> accountancyPrcQuestions
            degreeName.contains("Civil", ignoreCase = true) -> civilEngPrcQuestions
            degreeName.contains("Education", ignoreCase = true) -> educationLetQuestions
            degreeName.contains("Architecture", ignoreCase = true) -> architectureAleQuestions
            else -> stateUniversityQuestions
        }
        return ActiveQuizChallenge(
            type = QuizChallengeType.PRC_BOARD_EXAM,
            title = "PRC Board Exam ($degreeName)",
            subtitle = "Kailangan ng hindi bababa sa 2/3 tamang sagot para makapasa at makakuha ng PRC License!",
            passScore = 2,
            questions = pickQuestions(bank),
            degreeName = degreeName
        )
    }

    fun buildTesdaAssessment(): ActiveQuizChallenge = ActiveQuizChallenge(
        type = QuizChallengeType.TESDA_ASSESSMENT,
        title = "TESDA NC II Practical Assessment",
        subtitle = "Sagutin ang 2 sa 3 practical & safety questions para makuha ang TESDA NC II Certificate!",
        passScore = 2,
        questions = pickQuestions(tesdaQuestions)
    )

    fun buildJobInterview(career: CareerOption): ActiveQuizChallenge {
        val bank = when {
            career.id == "SOFTWARE_DEV" -> softwareDevInterviewQuestions
            career.category.equals("BPO", ignoreCase = true) -> bpoInterviewQuestions
            career.isOfw -> ofwInterviewQuestions
            else -> generalCareerInterviewQuestions
        }
        return ActiveQuizChallenge(
            type = QuizChallengeType.JOB_INTERVIEW,
            title = "Job Interview: ${career.title}",
            subtitle = "Sagutin nang tama ang hindi bababa sa 2 sa 3 tanong ng HR para matanggap sa trabaho!",
            passScore = 2,
            questions = pickQuestions(bank),
            careerId = career.id
        )
    }

    fun buildLtoExam(): ActiveQuizChallenge = ActiveQuizChallenge(
        type = QuizChallengeType.LTO_EXAM,
        title = "LTO Driver's License Written Exam",
        subtitle = "Sagutin nang tama ang hindi bababa sa 2 sa 3 road-safety questions para makuha ang LTO License!",
        passScore = 2,
        questions = pickQuestions(ltoExamQuestions)
    )

    fun buildCourtDefense(
        crime: CrimeOption,
        sentenceYears: Int,
        withPrivateLawyer: Boolean
    ): ActiveQuizChallenge = ActiveQuizChallenge(
        type = QuizChallengeType.COURT_DEFENSE,
        title = if (withPrivateLawyer) "Korte: Private Lawyer Defense" else "Korte: PAO / Self-Defense",
        subtitle = if (withPrivateLawyer) {
            "Kumuha ka ng Private Lawyer! Kailangan lang ng 1 sa 3 tamang legal defense para ma-ACQUIT sa ${crime.label}!"
        } else {
            "Ipagtanggol ang sarili sa korte! Kailangan ng 2 sa 3 tamang sagot para hindi makulong ng $sentenceYears taon!"
        },
        passScore = if (withPrivateLawyer) 1 else 2,
        questions = pickQuestions(courtDefenseQuestions),
        crimeOption = crime,
        sentenceYears = sentenceYears
    )
}
