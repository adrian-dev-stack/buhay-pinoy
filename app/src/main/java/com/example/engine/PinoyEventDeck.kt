package com.example.engine

import com.example.model.EventCategory
import com.example.model.EventChoice
import com.example.model.LifeEvent
import com.example.model.PetCompanion
import com.example.model.SavedLife
import com.example.model.SchoolClubType
import kotlin.random.Random

object PinoyEventDeck {

    fun pickContextualEvent(life: SavedLife): LifeEvent {
        val extra = life.extraState()
        if (extra.isInJail) {
            return jailEvents().random()
        }
        val pool = mutableListOf<LifeEvent>()

        when {
            life.age < 13L -> pool += childhoodEvents()
            life.age in 13L..17L -> {
                pool += teenEvents()
                if (extra.schoolClub != SchoolClubType.NONE) pool += schoolClubEvents(extra.schoolClub)
            }
            else -> {
                pool += adultUniversalEvents(life)
                pool += everydayFilipinoEvents()
                if (life.age >= 20L) pool += berMonthsAndCulturalEvents()
                if (life.age <= 23L && extra.schoolClub != SchoolClubType.NONE) pool += schoolClubEvents(extra.schoolClub)
                if (extra.properties.isNotEmpty()) pool += landlordEvents()
                extra.pet?.let { pool += petEvents(it) }
                if (life.careerId.startsWith("BPO")) pool += bpoEvents()
                if (life.careerId == "CONTENT_CREATOR" || extra.vloggerFollowers >= 5_000L) pool += vloggerEvents()
                if (life.workingAbroad) pool += ofwEvents()
                if (life.sariSariLevel > 0L) pool += sariSariEvents()
                if (life.debt56Pesos > 0L) pool += debt56Events()
                if (life.unpaidBillsPesos > 0L || life.powerCutActive) pool += billCrisisEvents()
            }
        }

        return pool[Random.nextInt(pool.size)]
    }

    private fun childhoodEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "kid_baon",
            title = "Piso-Piso sa Baon",
            category = EventCategory.SCHOOL,
            storyTaglish = "Binigyan ka ni Nanay ng ₱50 baon sa school. May nagtitinda ng fishball, kikiam, at ice scramble sa labas ng gate!",
            choices = listOf(
                EventChoice("c1", "Ipon sa alkansya ang kalahati", "Disiplinado ka kahit bata pa! Naka-ipon ka ng ₱1,200 sa buong taon.", cashDeltaPesos = 1200, smartsDelta = 4, familyDelta = 5),
                EventChoice("c2", "Libre ang barkada ng fishball", "Sobrang saya ng recess niyo! Instant sikat ka sa section niyo.", happinessDelta = 10, looksDelta = 3, cashDeltaPesos = -200),
                EventChoice("c3", "Bumili ng reviewer notebook", "Nag-top ka sa quiz kinabukasan! Proud si Teacher.", smartsDelta = 8, happinessDelta = 2)
            )
        ),
        LifeEvent(
            id = "kid_palengke",
            title = "Utos ni Mama sa Palengke",
            category = EventCategory.FAMILY,
            storyTaglish = "Pinabili ka ni Mama ng toyo at sibuyas sa tindahan ni Aling Nena. Sabi niya, 'Pag may sukli, sa'yo na!'",
            choices = listOf(
                EventChoice("c1", "Bumalik agad at isauli ang sukli", "Natuwa si Mama sa pagiging honest mo at binigyan ka pa ng dagdag na ₱300!", cashDeltaPesos = 300, familyDelta = 10, happinessDelta = 4),
                EventChoice("c2", "Bumili ng kendi sa sukli", "Sarap ng Haw-Haw at Mik-Mik! Medyo sumakit lang ngipin mo.", happinessDelta = 8, healthDelta = -3),
                EventChoice("c3", "Nag-computer shop muna saglit", "Na-late ka ng uwi kaya nakatikim ka ng sermon, pero enjoy ang Dota!", happinessDelta = 6, familyDelta = -7)
            )
        ),
        LifeEvent(
            id = "kid_typhoon",
            title = "Walang Pasok! Signal No. 3",
            category = EventCategory.CULTURE,
            storyTaglish = "Nag-announce si Mayor ng class suspension dahil sa bagyo! Malakas ang ulan at nag-brownout sa barangay.",
            choices = listOf(
                EventChoice("c1", "Mag-champorado at board games with family", "Ang sarap ng mainit na champorado habang nagkukuwentuhan sa kandila!", familyDelta = 9, happinessDelta = 8, healthDelta = 2),
                EventChoice("c2", "Maligo sa ulan sa labas", "Sobrang saya magtampisaw sa baha, kaso nagka-sipon ka kinabukasan.", happinessDelta = 10, healthDelta = -8),
                EventChoice("c3", "Magbasa ng libro gamit ang flashlight", "Kahit brownout, tuloy ang aral! Tumaas ang grades mo.", smartsDelta = 7, familyDelta = 3)
            )
        )
    )

    private fun teenEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "teen_group_project",
            title = "Pabigat sa Group Project",
            category = EventCategory.SCHOOL,
            storyTaglish = "Bukas na ang deadline ng research paper niyo pero seen-zoned lang ng tatlong kagrupo mo ang GC!",
            choices = listOf(
                EventChoice("c1", "Bubuhatin ko na lang lahat magdamag", "Puyat ka pero 98 ang grade niyo! Napansin ng teacher ang galing mo.", smartsDelta = 10, healthDelta = -6, happinessDelta = 3),
                EventChoice("c2", "Tanggalin sila sa title page", "Matapang! Nag-drama sila sa GC pero patas ang nakuha mong marka.", smartsDelta = 6, happinessDelta = 5, looksDelta = 2),
                EventChoice("c3", "Mag-ambagan na lang ng pambili ng pancit canton", "Nag-overnight kayo sa bahay mo at sabay-sabay tinapos—solid bonding!", cashDeltaPesos = -400, happinessDelta = 9, smartsDelta = 4)
            )
        ),
        LifeEvent(
            id = "teen_js_prom",
            title = "JS Prom at OOTD Budget",
            category = EventCategory.CULTURE,
            storyTaglish = "Malapit na ang JS Prom! Gusto mo mag-shine pero tight ang budget ng pamilya ngayong buwan.",
            choices = listOf(
                EventChoice("c1", "Mag-ukay-ukay at mag-DIY styling", "Grabe ang drip mo sa ₱600 lang! Daming nagpa-picture sa'yo.", cashDeltaPesos = -600, looksDelta = 11, happinessDelta = 9, familyDelta = 5),
                EventChoice("c2", "Magpa-rent ng designer suit/gown", "Pak na pak ang entrance mo, pero nabawasan ang ipon ng bahay.", cashDeltaPesos = -3500, looksDelta = 14, happinessDelta = 7, familyDelta = -4),
                EventChoice("c3", "Skip prom at mag-review para sa entrance exam", "Sayang ang party pero ang taas ng mock exam score mo!", smartsDelta = 11, happinessDelta = -4)
            )
        ),
        LifeEvent(
            id = "teen_commute",
            title = "Baha at Trapik Pauwi",
            category = EventCategory.LIFE,
            storyTaglish = "Stranded ka sa sakayan ng jeep dahil biglang bumuhos ang ulan at hanggang tuhod ang baha!",
            choices = listOf(
                EventChoice("c1", "Mag-abang ng libreng sakay ng barangay", "Nakasakay ka nang libre at nakauwi nang ligtas! Tipid pa.", happinessDelta = 5, familyDelta = 3),
                EventChoice("c2", "Lumusong sa baha para makauwi agad", "Basang-basa ang sapatos mo at nagkalagnat ka ng dalawang araw.", healthDelta = -10, happinessDelta = -5),
                EventChoice("c3", "Mag-tricycle special trip kahit mahal", "Presyong ginto si Kuya pero tuyo kang nakauwi!", cashDeltaPesos = -350, healthDelta = 2, happinessDelta = 3)
            )
        )
    )

    private fun adultUniversalEvents(life: SavedLife): List<LifeEvent> = listOf(
        LifeEvent(
            id = "meralco_summer",
            title = "Bill Shock sa Meralco!",
            category = EventCategory.BILLS,
            storyTaglish = "Sobrang init ng summer kaya laging bukas ang electric fan at ref. Pagdating ng Meralco bill, halos doble ang singil: +₱4,200!",
            choices = listOf(
                EventChoice("c1", "Bayaran agad para walang aberya", "Masakit sa bulsa pero kampante ka na hindi mapuputulan.", cashDeltaPesos = -4200, happinessDelta = -3, smartsDelta = 2),
                EventChoice("c2", "Mag-tipid mode at mag-mall muna sa tanghali", "Naka-bawas ka sa kuryente at nag-aircon ka pa sa mall!", cashDeltaPesos = -2200, happinessDelta = 4),
                EventChoice("c3", "Hiram muna sa 5-6 pambayad ng kuryente", "Nabayaran ang Meralco pero may bago kang utang na may tubo!", debtDeltaPesos = 5000, happinessDelta = -5)
            )
        ),
        LifeEvent(
            id = "tita_utang",
            title = "Chat ni Tita: 'Kumusta ka na?'",
            category = EventCategory.FAMILY,
            storyTaglish = "Biglang nag-PM si Tita Baby na dalawang taon mo nang hindi nakakausap: 'Anak, baka may extra ₱6,000 ka diyan? Balik ko sa kinsenas!'",
            choices = listOf(
                EventChoice("c1", "Pahiramin ng ₱6,000 (Utang na loob)", "Sobrang thankful si Tita, pero alam nating lahat na 'thank you' na lang ang balik niyan.", cashDeltaPesos = -6000, familyDelta = 12, happinessDelta = -4),
                EventChoice("c2", "Magbigay ng ₱1,500 na tulong lang", "Honest ka na sakto lang budget mo. Naintindihan naman ni Tita.", cashDeltaPesos = -1500, familyDelta = 5, smartsDelta = 3),
                EventChoice("c3", "Mag-reply ng 'Short din po ako sa bills, Tita'", "Medyo nagtampo siya sa reunion pero protektado ang savings mo!", familyDelta = -8, smartsDelta = 5, happinessDelta = 2)
            )
        ),
        LifeEvent(
            id = "fiesta_karaoke",
            title = "Barangay Fiesta & Videoke",
            category = EventCategory.CULTURE,
            storyTaglish = "Fiesta sa ${life.hometown}! May lechon, pancit, at videoke sa kanto. Niyaya ka ng mga kapitbahay na mag-ambag at kumanta ng 'My Way'.",
            choices = listOf(
                EventChoice("c1", "Mag-ambag ng ₱2,500 at bumirit ng Aegis", "Standing ovation ang buong kanto! Score 99 sa videoke at daming take-out!", cashDeltaPesos = -2500, happinessDelta = 14, familyDelta = 8),
                EventChoice("c2", "Maki-kain lang at tumulong maghugas", "Busog na busog sa lumpia at natuwa ang mga tita sa kasipagan mo.", happinessDelta = 8, familyDelta = 6),
                EventChoice("c3", "Mag-stay sa bahay para magpahinga", "Tahimik ang gabi mo at nakabawi ka ng tulog.", healthDelta = 7, happinessDelta = 2, familyDelta = -3)
            )
        ),
        LifeEvent(
            id = "bonus_13th",
            title = "13th Month Pay Temptation!",
            category = EventCategory.WORK,
            storyTaglish = "Dumating na ang December bonus at 12.12 sale sa online shopping apps! Puno na ang cart mo ng gadgets at sapatos.",
            choices = listOf(
                EventChoice("c1", "I-save 80% sa bangko, treat sarili ng konti", "Galing ng financial discipline! Lumaki ang emergency fund mo.", cashDeltaPesos = 8500, smartsDelta = 6, happinessDelta = 6),
                EventChoice("c2", "Check out lahat + Noche Buena feast!", "Ang saya ng Pasko ng pamilya at pogi/ganda ng bagong gamit mo!", cashDeltaPesos = -4500, happinessDelta = 14, looksDelta = 7, familyDelta = 10),
                EventChoice("c3", "I-invest sa dagdag na skill course", "Nagawa mong productive ang holiday break — tumaas ang market value mo!", cashDeltaPesos = -1500, smartsDelta = 10, happinessDelta = 3)
            )
        ),
        LifeEvent(
            id = "edsa_traffic",
            title = "3-Hour Carmageddon",
            category = EventCategory.LIFE,
            storyTaglish = "Biyernes ng gabi, payday, at umuulan pa! Tatlong oras nang hindi gumagalaw ang bus sa highway.",
            choices = listOf(
                EventChoice("c1", "Makinig sa podcast at magbasa sa phone", "Hindi nasayang ang oras mo sa trapik—may natutunan ka pa.", smartsDelta = 5, happinessDelta = 2),
                EventChoice("c2", "Bumaba at mag-book ng moto-taxi", "Nakarating ka nang mabilis pero mahal ang surge fare!", cashDeltaPesos = -450, happinessDelta = 6),
                EventChoice("c3", "Mag-rant sa social media hanggang makauwi", "Maraming nag-relate pero tumaas lang ang stress mo.", healthDelta = -4, happinessDelta = -5)
            )
        ),
        LifeEvent(
            id = "family_reunion",
            title = "Reunion Tanong: 'Kelan Ka Mag-aasawa?'",
            category = EventCategory.FAMILY,
            storyTaglish = "Sa family reunion, sabay-sabay na nagtanong ang mga tita kung bakit wala ka pang sariling bahay, kotse, o jowa.",
            choices = listOf(
                EventChoice("c1", "Ngiti lang sabay kuha ng pangalawang plato ng lechon", "Unbothered king/queen! Masarap ang balat ng lechon, deadma sa chismis.", happinessDelta = 9, healthDelta = -2, familyDelta = 4),
                EventChoice("c2", "Mag-flex ng career at savings goals", "Napahanga mo si Lolo at binigyan ka pa ng aguinaldo!", cashDeltaPesos = 2000, looksDelta = 4, happinessDelta = 7),
                EventChoice("c3", "Mag-walk out nang maaga", "Nakaluwag sa dibdib pero pinag-usapan ka sa group chat.", happinessDelta = 3, familyDelta = -9)
            )
        ),
        LifeEvent(
            id = "open_minded_networking",
            title = "Coffee Invite: 'Open-Minded Ka Ba?'",
            category = EventCategory.HUSTLE,
            storyTaglish = "Nagyaya ng kape ang dating kaklase mo — biglang naglabas ng whiteboard at PowerPoint ng 'Double Your Money in 30 Days' networking!",
            choices = listOf(
                EventChoice("c1", "Umiwas agad at sabihing may urgent errand", "Ligtas ang ipon mo! Nalaman mo next month na scam pala iyon!", smartsDelta = 6, happinessDelta = 4),
                EventChoice("c2", "Mag-join ng ₱10,000 starter package", "Aray! Puro sabon at kape lang ang bumalik — nabudol ka!", cashDeltaPesos = -10000, happinessDelta = -10, smartsDelta = 2),
                EventChoice("c3", "Ubusin muna ang libreng kape bago umalis", "Nakalibre ka pa ng iced latte at nakatakas nang maayos!", happinessDelta = 6, smartsDelta = 3)
            )
        ),
        LifeEvent(
            id = "barangay_videoke_feud",
            title = "Barangay Hall: Harap kay Kapitan!",
            category = EventCategory.CULTURE,
            storyTaglish = "Alas-2 na ng madaling araw pero bumibirit pa rin ng 'Touch By Touch' ang kapitbahay niyo! Nagka-initan at umabot sa Lupong Tagapamayapa!",
            choices = listOf(
                EventChoice("c1", "Makipag-ayos nang mahinahon sa harap ni Kap", "Nagka-bati kayo at binigyan pa kayo ng kapitbahay ng pansit!", familyDelta = 4, happinessDelta = 6, smartsDelta = 3),
                EventChoice("c2", "Mag-viral livestream habang nakikipag-sagutan", "Trending ka sa Facebook, pero stress ang inabot mo.", happinessDelta = -2, looksDelta = 2, familyDelta = -5),
                EventChoice("c3", "Bumili ng earplugs at matulog na lang", "Tahimik ang buhay — walang stress, walang barangay blotter!", cashDeltaPesos = -250, healthDelta = 5, happinessDelta = 3)
            )
        )
    )

    private fun berMonthsAndCulturalEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "ber_months_ninong",
            title = "Pasko Na! 10 Inaanak sa Pinto!",
            category = EventCategory.CULTURE,
            storyTaglish = "December 25! Kumakatok na ang 10 mong inaanak kasama ang mga kumare mo na may dalang malaking Tupperware: 'Mano po, Ninong/Ninang!'",
            choices = listOf(
                EventChoice("c1", "Mamigay ng tig-₱500 aguinaldo (₱5,000 total)", "Ikaw ang paboritong Ninong/Ninang sa buong barangay! Puno ng blessing!", cashDeltaPesos = -5000, happinessDelta = 12, familyDelta = 12),
                EventChoice("c2", "Magbigay ng tig-₱150 + candies (₱1,500)", "Sakto sa budget at nakangiti pa rin ang mga bata!", cashDeltaPesos = -1500, happinessDelta = 7, familyDelta = 5),
                EventChoice("c3", "Magkunwaring tulog at patayin ang ilaw", "Nakatipid ka pero pinag-usapan ka sa GC ng mga kumare!", happinessDelta = 2, familyDelta = -8)
            )
        ),
        LifeEvent(
            id = "habagat_flood",
            title = "Super Typhoon & Habagat Baha!",
            category = EventCategory.LIFE,
            storyTaglish = "Signal No. 3! Hanggang tuhod ang baha sa kanto, walang kuryente, at nagka-tulo ang bubong ng bahay.",
            choices = listOf(
                EventChoice("c1", "Magpa-ayos agad ng bubong & mag-stock ng pagkain (₱4,000)", "Ligtas at tuyo ang pamilya buong bagyo!", cashDeltaPesos = -4000, healthDelta = 5, familyDelta = 8),
                EventChoice("c2", "Mag-DIY tapal at mag-instant noodles muna", "Nakatipid pero napagod at medyo sinipon ka.", cashDeltaPesos = -600, healthDelta = -6, happinessDelta = -2),
                EventChoice("c3", "Tumulong sa barangay relief packing", "Bayanihan spirit! Hinangaan ka ng buong komunidad.", happinessDelta = 10, familyDelta = 10, healthDelta = -3)
            )
        ),
        LifeEvent(
            id = "ola_temptation",
            title = "Text Blast: 'Instant ₱15k Online Loan!'",
            category = EventCategory.BILLS,
            storyTaglish = "May nag-text na unregistered Online Lending App (OLA): 'Approved ka na ng ₱15,000 in 5 minutes — 1 valid ID lang!'",
            choices = listOf(
                EventChoice("c1", "I-delete at i-block agad — iwas harassment!", "Matalinong desisyon! Iwas sa 40% hidden interest at contact-list spam!", smartsDelta = 6, happinessDelta = 4),
                EventChoice("c2", "Subukan manghiram ng ₱15,000", "Nakuha mo ang cash pero grabe ang tubo at araw-araw na text blast!", cashDeltaPesos = 15000, debtDeltaPesos = 22000, happinessDelta = -10)
            )
        )
    )

    private fun vloggerEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "vlogger_cancel_culture",
            title = "Trending Issue! Cancel Culture Alert!",
            category = EventCategory.HUSTLE,
            storyTaglish = "Na-splice ang isang clip mo sa vlog at biglang trending ka sa X at TikTok! Humihingi ng paliwanag ang mga netizens!",
            choices = listOf(
                EventChoice("c1", "Mag-upload ng sincere apology video (naka-white t-shirt)", "Tinanggap ng netizens ang humility mo — bumalik ang tiwala ng sponsors!", happinessDelta = 5, smartsDelta = 5, cashDeltaPesos = 6000),
                EventChoice("c2", "Mag-sponsor ng charity feeding program", "Instant redemption arc! Dumami pa lalo ang fans mo!", cashDeltaPesos = -8000, happinessDelta = 12, looksDelta = 5, familyDelta = 6),
                EventChoice("c3", "Makipag-away sa comment section", "Lalong lumaki ang issue at nag-pull out ang isang brand deal!", cashDeltaPesos = -12000, happinessDelta = -12)
            )
        )
    )

    private fun jailEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "jail_yard",
            title = "Buhay sa Selda: Mayor ng Kosa",
            category = EventCategory.LIFE,
            storyTaglish = "Mainit at siksikan sa selda. Tinanong ka ng lider ng mga kosa kung anong gagawin mo habang nakakulong.",
            choices = listOf(
                EventChoice("c1", "Maging tahimik, mag-ehersisyo, at magbasa ng libro", "Nirespeto ka ng mga kosa at lumakas pa ang katawan at isip mo.", healthDelta = 6, smartsDelta = 6, happinessDelta = 2),
                EventChoice("c2", "Tumulong magluto sa kusina ng kulungan", "Nakakuha ka ng extra rasyon at good conduct record!", healthDelta = 4, happinessDelta = 5),
                EventChoice("c3", "Makipag-away sa ibang preso", "Nasugatan ka sa rambol at na-solitary ka nang isang linggo!", healthDelta = -14, happinessDelta = -10)
            )
        ),
        LifeEvent(
            id = "jail_dalaw",
            title = "Araw ng Dalaw",
            category = EventCategory.FAMILY,
            storyTaglish = "May bumisita sa'yo sa kulungan na may dalang lutong-bahay na adobo at pandesal.",
            choices = listOf(
                EventChoice("c1", "Humingi ng tawad at mangakong magbabagong-buhay", "Naiyak kayo pareho — nagbigay ito ng lakas ng loob para magbago.", happinessDelta = 10, familyDelta = 10),
                EventChoice("c2", "Humingi ng konting pambili ng sabon at gamit", "Binigyan ka ng ₱1,500 na baon sa loob.", cashDeltaPesos = 1500, familyDelta = 2)
            )
        )
    )

    private fun bpoEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "bpo_irate",
            title = "Irate Customer sa Graveyard Shift",
            category = EventCategory.WORK,
            storyTaglish = "Alas-tres ng madaling araw, may galit na customer sa linya na gusto magpa-supervisor kahit hindi mo kasalanan.",
            choices = listOf(
                EventChoice("c1", "Kalma lang + world-class Pinoy empathy", "Na-de-escalate mo! Binigyan ka ng 100% CSAT at ₱5,000 performance bonus!", cashDeltaPesos = 5000, smartsDelta = 5, happinessDelta = 8),
                EventChoice("c2", "I-mute at uminom ng pangatlong iced coffee", "Nakalusot ang call pero nanginginig na kamay mo sa kape.", healthDelta = -7, cashDeltaPesos = 1000),
                EventChoice("c3", "I-transfer agad sa Team Leader", "Nakahinga ka nang maluwag pero medyo nainis ang TL mo.", happinessDelta = 3, smartsDelta = -2)
            )
        )
    )

    private fun ofwEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "ofw_balikbayan",
            title = "Balikbayan Box Request",
            category = EventCategory.FAMILY,
            storyTaglish = "Malapit na ang Pasko at nagpadala ng listahan ang mga kamag-anak sa Pilipinas—chocolates, pabango, at rubber shoes!",
            choices = listOf(
                EventChoice("c1", "Punuin ang Jumbo Balikbayan Box!", "Naiyak sa tuwa sina Mama sa video call! Sobrang sulit ang pagod mo abroad.", cashDeltaPesos = -16000, familyDelta = 16, happinessDelta = 10),
                EventChoice("c2", "Magpadala ng essentials at cash remittance", "Praktikal at matalino—mas nagamit nila pambayad ng bills at tuition.", cashDeltaPesos = -8500, familyDelta = 10, smartsDelta = 4),
                EventChoice("c3", "Mag-ipon muna dahil mahal ang bayarin abroad", "Naintindihan naman ni Nanay kahit medyo nagtampo ang ibang pinsan.", familyDelta = -5, smartsDelta = 5)
            )
        )
    )

    private fun sariSariEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "sarisari_lista",
            title = "Mare: 'Palista Muna sa Tindahan'",
            category = EventCategory.HUSTLE,
            storyTaglish = "Si Mareng Tess ay may ₱1,800 na utang pa sa sari-sari store mo, pero gusto ulit umutang ng isang case ng softdrinks at bigas.",
            choices = listOf(
                EventChoice("c1", "Mag-paskil ng 'Bawal Utang, Bukas Na Lang'", "Nainis si Mare pero safe ang puhunan mo at tuloy ang tubo!", cashDeltaPesos = 3500, smartsDelta = 5, happinessDelta = 3),
                EventChoice("c2", "Pautangin ng bigas lang dahil naaawa ka", "Mabait ka talaga—bumalik din si Mare at nagbayad ng kalahati next week.", cashDeltaPesos = -600, familyDelta = 4, happinessDelta = 5),
                EventChoice("c3", "Mag-alok ng GCash Cash-In/Out service", "Genius! Dumami ang suki mo sa tindahan at kumita ka ng extra ₱7,000!", cashDeltaPesos = 7000, smartsDelta = 7, happinessDelta = 7)
            )
        )
    )

    private fun debt56Events(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "debt_collector",
            title = "Tok-Tok sa Gate: Singilan ng 5-6!",
            category = EventCategory.BILLS,
            storyTaglish = "Narinig mo na ang motor sa labas—nandiyan na ang kolektor ng 5-6 para sa hulog mo ngayong buwan!",
            choices = listOf(
                EventChoice("c1", "Magbayad ng extra ₱5,000 sa utang", "Lumiit nang husto ang 5-6 mo! Mas mahimbing na tulog mo.", cashDeltaPesos = -5000, debtDeltaPesos = -6000, happinessDelta = 6),
                EventChoice("c2", "Makiusap na sa susunod na sahod na lang", "Pumayag siya pero dinagdagan niya ng ₱1,500 na penalty.", debtDeltaPesos = 1500, happinessDelta = -6, healthDelta = -3),
                EventChoice("c3", "Magtago sa loob at patayin ang ilaw", "Hindi ka nahuli ngayon pero sobrang nakaka-stress!", debtDeltaPesos = 2500, happinessDelta = -10, healthDelta = -5)
            )
        )
    )

    private fun billCrisisEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "bill_disconnection",
            title = "Notice of Disconnection!",
            category = EventCategory.BILLS,
            storyTaglish = "May pulang papel sa gate—final notice mula sa utility company dahil sa mga hindi nabayarang bills!",
            choices = listOf(
                EventChoice("c1", "Mag-sideline weekend gig pambayad", "Napagod ka pero kumita ka ng ₱6,000 para mabawasan ang bayarin!", cashDeltaPesos = 6000, healthDelta = -5, smartsDelta = 3),
                EventChoice("c2", "Humingi ng tulong sa pamilya", "Nag-ambag ang kapatid mo ng ₱4,000 para makabangon ka.", cashDeltaPesos = 4000, familyDelta = -4, happinessDelta = 3),
                EventChoice("c3", "Balewalain muna ngayong linggo", "Mas lumaki ang stress at init sa bahay.", happinessDelta = -9, healthDelta = -4)
            )
        )
    )

    private fun landlordEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "paupahan_pasaway_tenant",
            title = "Pasaway na Tenant sa Paupahan!",
            category = EventCategory.BILLS,
            storyTaglish = "Dalawang buwan nang hindi nagbabayad ng upa ang tenant mo sa paupahan — at nagpa-videoke pa hanggang 2 AM kagabi!",
            choices = listOf(
                EventChoice("c1", "Kausapin nang maayos sa Barangay Hall", "Nakiusap ang tenant at nagbayad ng kalahati (+₱8,000) bago lumipat!", cashDeltaPesos = 8_000, smartsDelta = 3, happinessDelta = 4),
                EventChoice("c2", "Bigyan ng 1-week grace period", "Na-touch siya sa bait mo at binayaran nang buo (+₱12,000) pagka-sweldo!", cashDeltaPesos = 12_000, familyDelta = 3, happinessDelta = 7),
                EventChoice("c3", "Pa-renovate at taasan ang upa sa bagong tenant", "Gumastos ka ng ₱10,000 sa pintura pero mas maayos ang bagong umuupa!", cashDeltaPesos = -10_000, looksDelta = 3, happinessDelta = 5)
            )
        ),
        LifeEvent(
            id = "paupahan_staycation_boom",
            title = "Holiday Staycation Peak Season!",
            category = EventCategory.HUSTLE,
            storyTaglish = "Fully booked ang mga paupahan mo dahil sa long weekend at concert malapit sa area!",
            choices = listOf(
                EventChoice("c1", "Mag-offer ng Welcome Basket & Free Wi-Fi", "5-star review! Dagdag +₱16,000 extra booking income ngayong season!", cashDeltaPesos = 16_000, happinessDelta = 8, smartsDelta = 2),
                EventChoice("c2", "I-save sa emergency maintenance fund", "Handa ang property mo sa ulan at tag-init! +₱9,000 net profit.", cashDeltaPesos = 9_000, smartsDelta = 4, happinessDelta = 4)
            )
        )
    )

    private fun petEvents(pet: PetCompanion): List<LifeEvent> = listOf(
        LifeEvent(
            id = "pet_akyat_bahay",
            title = if (pet.type.guardsHouse) "Heroic ${pet.name}! Akyat-Bahay Foiled!" else "Viral Moment ni ${pet.name}!",
            category = EventCategory.LIFE,
            storyTaglish = if (pet.type.guardsHouse) {
                "May gumagapang na akyat-bahay sa bakod ng 2 AM! Biglang tumahol nang malakas si ${pet.name} at hinabol ang magnanakaw!"
            } else {
                "Nag-video ka kay ${pet.name} habang natutulog sa ibabaw ng laptop mo — biglang nag-viral sa TikTok!"
            },
            choices = if (pet.type.guardsHouse) listOf(
                EventChoice("c1", "Bigyan ng lechon manok treat si ${pet.name}!", "Good boy/girl ${pet.name}! Ligtas ang bahay at gamit mo, pinuri pa ng kapitbahay!", cashDeltaPesos = -350, happinessDelta = 12, familyDelta = 6),
                EventChoice("c2", "I-report sa Barangay Tanod para mas safe", "Rumesponde agad ang tanod at nag-patrol sa kalye niyo!", happinessDelta = 8, smartsDelta = 3)
            ) else listOf(
                EventChoice("c1", "Tanggapin ang pet food brand collab!", "Kumita si ${pet.name} ng ₱7,500 pang-cat/dog food niya buong taon!", cashDeltaPesos = 7_500, happinessDelta = 10, looksDelta = 4),
                EventChoice("c2", "I-enjoy lang ang cute memories", "Good vibes lang buong linggo dahil kay ${pet.name}!", happinessDelta = 12, familyDelta = 5)
            )
        )
    )

    private fun schoolClubEvents(club: SchoolClubType): List<LifeEvent> = listOf(
        LifeEvent(
            id = "club_highlight_${club.name.lowercase()}",
            title = when (club) {
                SchoolClubType.BASKETBALL_VARSITY -> "UAAP / NCAA Championship Buzzer Beater!"
                SchoolClubType.ESPORTS_TEAM -> "Campus MLBB / Esports Finals!"
                SchoolClubType.BAND_THEATER -> "School Fair Battle of the Bands!"
                SchoolClubType.STUDENT_COUNCIL -> "Student Council General Assembly!"
                SchoolClubType.NONE -> "School Org Day!"
            },
            category = EventCategory.SCHOOL,
            storyTaglish = when (club) {
                SchoolClubType.BASKETBALL_VARSITY -> "Tabla ang score sa huling 5 segundo ng Finals! Nasa kamay mo ang bola at puno ang Araneta crowd!"
                SchoolClubType.ESPORTS_TEAM -> "Game 5 na ng Grand Finals! Naka-stream sa Facebook Gaming at 15,000 ang nanonood!"
                SchoolClubType.BAND_THEATER -> "Turn niyo na sa stage sa School Fair! May talent scout mula sa record label sa audience!"
                SchoolClubType.STUDENT_COUNCIL -> "Nag-protesta ang mga estudyante sa mahal na canteen food — ikaw ang representative sa admin!"
                SchoolClubType.NONE -> "Oras na para makisali sa school activities!"
            },
            choices = listOf(
                EventChoice("c1", "Ibigay ang 110% clutch performance!", "PANALO! Trending ka sa buong campus at napansin ka ng pro scouts!", happinessDelta = 14, looksDelta = 8, smartsDelta = 5, healthDelta = 4),
                EventChoice("c2", "I-share ang spotlight sa buong team/org", "Solid ang teamwork at lumakas ang respeto ng buong barkada sa'yo!", happinessDelta = 10, familyDelta = 6, smartsDelta = 5),
                EventChoice("c3", "Mag-shoot ng vlog / backstage reel", "Dumami ang fans mo online at kumita pa ng konting sponsor prize (+₱4,000)!", cashDeltaPesos = 4_000, looksDelta = 6, happinessDelta = 8)
            )
        )
    )

    private fun everydayFilipinoEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "ph_11_11_sale",
            title = "11.11 Mega Online Sale Budol!",
            category = EventCategory.HUSTLE,
            storyTaglish = "Midnight na at puno ang shopping cart mo ng gadgets, skincare, at 'Free Shipping' vouchers! May ₱6,500 check-out total.",
            choices = listOf(
                EventChoice("c1", "I-checkout lahat! Deserve mo 'yan (-₱6,500)", "Ang saya mag-unbox ng parcels buong linggo! Dagdag porma pero nabawasan ang ipon.", cashDeltaPesos = -6_500, happinessDelta = 9, looksDelta = 4),
                EventChoice("c2", "Bilhin lang ang totoong kailangan (-₱1,200)", "Smart Pinoy shopper! May nabili ka pa rin nang hindi nasira ang budget.", cashDeltaPesos = -1_200, smartsDelta = 4, happinessDelta = 4),
                EventChoice("c3", "I-close ang app at i-transfer sa ipon", "Self-control level 99! Walang impulse budol ngayong buwan!", smartsDelta = 6, happinessDelta = 2)
            )
        ),
        LifeEvent(
            id = "ph_videoke_curfew",
            title = "Kapitbahay: 'My Way' ng 1:00 AM!",
            category = EventCategory.CULTURE,
            storyTaglish = "May trabaho ka pa bukas ng 7 AM pero todo birit pa rin sa videoke ang kapitbahay niyo kahit pasado hatinggabi na!",
            choices = listOf(
                EventChoice("c1", "Mag-report nang maayos sa Barangay Tanod", "Pinakiusapan ng tanod ang kapitbahay at pinatay ang speaker — nakatulog ka nang mahimbing!", healthDelta = 5, happinessDelta = 6, smartsDelta = 2),
                EventChoice("c2", "Maki-kanta na lang at maki-pulutan!", "Laughtrip hanggang 2 AM! Mas close kayo ng kapitbahay pero puyat ka kinabukasan.", happinessDelta = 9, healthDelta = -6, familyDelta = 3),
                EventChoice("c3", "Mag-earplugs at tiisin na lang", "Medyo puyat pero tahimik at walang gulo sa street.", healthDelta = -3, happinessDelta = -2)
            )
        ),
        LifeEvent(
            id = "ph_gov_offline",
            title = "Government Window: 'Offline Po System'",
            category = EventCategory.LIFE,
            storyTaglish = "Pumila ka ng 6 AM sa branch para mag-ayos ng government records — pero pagdating sa window ng 11 AM, biglang nag-offline ang system!",
            choices = listOf(
                EventChoice("c1", "Gamitin ang online portal / eGovPH app", "Mas mabilis pala online! Naayos mo ang papers mo nang walang init ng ulo!", smartsDelta = 6, happinessDelta = 7),
                EventChoice("c2", "Maghintay nang mahinahon at magkape muna (-₱180)", "Bumalik ang system ng 1:30 PM at natapos din ang papeles mo!", cashDeltaPesos = -180, happinessDelta = 4, healthDelta = -2),
                EventChoice("c3", "Mag-rant nang malakas sa pila", "Tumaas lang ang BP mo at na-videohan ka pa ng ibang nakapila.", healthDelta = -5, happinessDelta = -7)
            )
        ),
        LifeEvent(
            id = "ph_kris_kringle",
            title = "Office / Barkada Christmas Kris Kringle!",
            category = EventCategory.CULTURE,
            storyTaglish = "Theme ng exchange gift: 'Something useful worth ₱500' — pero nabunot mo ang pinaka-choosy sa grupo!",
            choices = listOf(
                EventChoice("c1", "Magregalo ng tumbler / coffee gift set (-₱650)", "Sobrang nagustuhan niya! Napuri ka ng buong team sa Christmas party!", cashDeltaPesos = -650, happinessDelta = 8, familyDelta = 4, looksDelta = 2),
                EventChoice("c2", "Magregalo ng funny mug + chocolate (-₱450)", "Tawanan lahat sa party! Swak sa budget at masaya!", cashDeltaPesos = -450, happinessDelta = 6),
                EventChoice("c3", "I-recycle ang lumang towel sa bahay", "Nahalata nila sa lumang kahon! Medyo nakakahiya sa party.", happinessDelta = -5, looksDelta = -4)
            )
        ),
        LifeEvent(
            id = "ph_streetfood_trip",
            title = "Tuhog-Tuhog: Isaw, Kwek-Kwek & Gulaman!",
            category = EventCategory.CULTURE,
            storyTaglish = "Uwian na at amoy na amoy ang bagong ihaw na isaw, betamax, kwek-kwek, at malamig na sago't gulaman sa kanto!",
            choices = listOf(
                EventChoice("c1", "Food trip kasama ang pamilya/barkada (-₱320)", "Pinakamasarap talaga ang street food pag may sukang maanghang! Pure Pinoy joy!", cashDeltaPesos = -320, happinessDelta = 10, familyDelta = 5, healthDelta = -1),
                EventChoice("c2", "Konting kwek-kwek lang pang-merienda (-₱80)", "Sakto lang sa craving at hindi mabigat sa tiyan!", cashDeltaPesos = -80, happinessDelta = 5),
                EventChoice("c3", "Umuwi na lang at kumain ng gulay sa bahay", "Disiplinado sa health at tipid pa!", healthDelta = 4, smartsDelta = 2)
            )
        ),
        LifeEvent(
            id = "ph_typhoon_commute",
            title = "Ulan sa Rush Hour — Zero Jeep & Surge Grab!",
            category = EventCategory.LIFE,
            storyTaglish = "Bumuhos ang malakas na ulan ng 6 PM! Baha na sa kanto, punuan lahat ng jeep, at ₱680 ang surge rate sa ride-hailing app!",
            choices = listOf(
                EventChoice("c1", "Mag-book ng ride-hailing para ligtas (-₱680)", "Tuyo ka nakauwi at nakaiwas sa leptospirosis at trangkaso!", cashDeltaPesos = -680, healthDelta = 4, happinessDelta = 5),
                EventChoice("c2", "Magpalipas ng ulan sa mall/café muna (-₱220)", "Humupa ang baha ng 8 PM at nakauwi ka nang maayos!", cashDeltaPesos = -220, smartsDelta = 3, happinessDelta = 3),
                EventChoice("c3", "Lumusong sa baha para makauwi agad", "Basa lahat ng sapatos mo at nilagnat ka kinabukasan!", healthDelta = -9, happinessDelta = -6, looksDelta = -3)
            )
        ),
        LifeEvent(
            id = "ph_jeepney_bayad",
            title = "Classic Jeepney: 'Bayad Po! Pakisuyo!'",
            category = EventCategory.CULTURE,
            storyTaglish = "Nasa gitna ka ng punong jeepney at tatlong pasahero sa dulo ang nag-aabot ng ₱500 bill para sa ₱15 pamasahe. Nagkakagulo sa sukli!",
            choices = listOf(
                EventChoice("c1", "Maging maaasahang taga-abot at taga-bilang ng sukli", "Nagpasalamat si Manong Driver at lahat ng pasahero! Good karma buong araw!", happinessDelta = 7, smartsDelta = 3),
                EventChoice("c2", "Mag-abot lang nang tahimik habang naka-earphones", "Smooth na biyahe hanggang babaan!", happinessDelta = 2)
            )
        ),
        LifeEvent(
            id = "ph_mall_weekend",
            title = "Linggo sa Aircon Mall (Pampalamig!)",
            category = EventCategory.CULTURE,
            storyTaglish = "40°C ang init sa labas kaya nagyaya ang pamilya na mag-mall sa Linggo para magpalamig at kumain sa food court!",
            choices = listOf(
                EventChoice("c1", "Libre ang buong pamilya sa food court & halo-halo (-₱1,800)", "Ang saya ng Linggo niyo! Presko sa mall at busog ang lahat!", cashDeltaPesos = -1_800, familyDelta = 9, happinessDelta = 9, healthDelta = 2),
                EventChoice("c2", "Window shopping + ice cream lang (-₱350)", "Tipid pero quality time pa rin kasama ang mahal sa buhay!", cashDeltaPesos = -350, familyDelta = 5, happinessDelta = 6),
                EventChoice("c3", "Manatili sa bahay at mag-electric fan", "Nakatipid pero medyo mainit at bored buong araw.", happinessDelta = -3)
            )
        )
    )
}
