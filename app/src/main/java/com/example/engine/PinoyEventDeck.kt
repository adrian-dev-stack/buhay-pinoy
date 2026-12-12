package com.example.engine

import com.example.model.EventCategory
import com.example.model.EventChoice
import com.example.model.LifeEvent
import com.example.model.SavedLife
import kotlin.random.Random

object PinoyEventDeck {

    fun pickContextualEvent(life: SavedLife): LifeEvent {
        val pool = mutableListOf<LifeEvent>()

        when {
            life.age < 13L -> pool += childhoodEvents()
            life.age in 13L..17L -> pool += teenEvents()
            else -> {
                pool += adultUniversalEvents(life)
                if (life.careerId.startsWith("BPO")) pool += bpoEvents()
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
}
