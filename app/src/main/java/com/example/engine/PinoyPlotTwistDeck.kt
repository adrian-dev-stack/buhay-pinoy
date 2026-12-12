package com.example.engine

import com.example.model.EventCategory
import com.example.model.EventChoice
import com.example.model.LifeEvent
import com.example.model.SavedLife
import kotlin.random.Random

/**
 * 30 handcrafted, richly written Taglish Random AI Plot Twists with realistic Philippine Peso
 * trade-offs and interconnected health, happiness, smarts, looks, and family consequences.
 */
object PinoyPlotTwistDeck {

    val promptThemes: List<String> = listOf(
        "viral dashcam moment on EDSA",
        "unexpected networking pitch at a BGC coffee shop",
        "finding a lost wallet inside a jeepney",
        "a Tito pitching a sketchy crypto/sabong app",
        "relatives suddenly asking for balato after seeing your success",
        "a sudden high blood pressure / cholesterol health scare",
        "catching a neighbor with an illegal Meralco jumper",
        "Marites fake news drama in the Barangay GC",
        "returning a delivery/Grab driver's lost smartphone",
        "sudden flash flood in Espana / C5 with your laptop",
        "finding vintage coins & old documents in Lola's attic",
        "unpaid mandatory weekend team building on Mama's birthday",
        "sketchy street food isaw dare gone wrong",
        "receiving an accidental ₱25,000 GCash wrong send",
        "rescuing a shivering stray puppy outside 7-Eleven",
        "office crush drama right before the Christmas party",
        "a surprise BIR / City Hall compliance letter",
        "getting scouted as a teleserye extra at the mall",
        "neighbor blasting 'My Way' karaoke at 3 AM",
        "best friend begging you to be a loan co-maker",
        "mystery COD parcel scam arriving at your gate",
        "2 AM midlife burnout questioning wealth vs happiness",
        "SK Chairman asking you to sponsor Barangay Basketball Liga",
        "midnight Piso Fare seat sale madness",
        "helping a lost Lolo at the LRT station",
        "a cutthroat price war with a rival local business",
        "family land dispute (away sa lupa) during reunion",
        "viral honest food review causing cafe owner drama",
        "sudden brownout during your biggest deadline",
        "high school bully asking for a job referral at reunion"
    )

    fun pickPlotTwist(life: SavedLife): LifeEvent {
        val recentText = life.parsedJournal().takeLast(25).joinToString(" ") { it.text }.lowercase()
        val all = buildAll30Twists(life)
        val ageFiltered = if (life.age < 18L) {
            all.filter { it.id in teenSafeIds }
        } else {
            all
        }
        val fresh = ageFiltered.filterNot { twist ->
            recentText.contains(twist.title.lowercase().take(18))
        }
        val pool = fresh.ifEmpty { ageFiltered }
        return pool[Random.nextInt(pool.size)]
    }

    private val teenSafeIds = setOf(
        "twist_01_edsa_viral",
        "twist_03_jeep_wallet",
        "twist_08_marites_gc",
        "twist_09_driver_phone",
        "twist_10_flash_flood",
        "twist_11_lola_baul",
        "twist_13_street_food",
        "twist_14_gcash_wrong_send",
        "twist_15_stray_puppy",
        "twist_18_teleserye_extra",
        "twist_19_videoke_3am",
        "twist_21_cod_scam",
        "twist_23_liga_sponsor",
        "twist_25_lost_lolo",
        "twist_28_food_review",
        "twist_29_brownout_deadline"
    )

    private fun buildAll30Twists(life: SavedLife): List<LifeEvent> {
        val isRich = life.netWorthPesos() >= 1_500_000L
        return listOf(
            // 1
            LifeEvent(
                id = "twist_01_edsa_viral",
                title = "Viral Dashcam Hero sa EDSA!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "May nasiraang lola sa gitna ng EDSA traffic habang umuulan. Nakatutok pala ang dashcam ng sasakyan sa likod mo!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t1a", "Bumaba at itulak ang sasakyan sa gilid", "Basang-basa ka at medyo napagod, pero nag-viral ang kabaitan mo sa TikTok!", healthDelta = -4, happinessDelta = 12, looksDelta = 4, familyDelta = 8),
                    EventChoice("t1b", "Tumawag agad ng MMDA at magbigay ng ₱500 pamasahe", "Mabilis rumesponde ang MMDA at sobrang nagpasalamat si Lola!", cashDeltaPesos = -500, smartsDelta = 4, happinessDelta = 7, familyDelta = 4),
                    EventChoice("t1c", "Bumusina lang at dumaan sa gilid", "Nakaiwas ka sa ulan pero na-bash sa viral clip ang plate number mo!", happinessDelta = -8, looksDelta = -5, familyDelta = -4)
                )
            ),
            // 2
            LifeEvent(
                id = "twist_02_open_minded",
                title = "'Open-Minded Ka Ba?' sa Starbucks",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Niyaya ka ng college classmate mo mag-kape sa BGC para 'mag-catch up'. Pag-upo mo, biglang naglabas ng whiteboard at PowerPoint ng networking!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t2a", "Mag-order ng ₱250 kape at tumanggi nang maayos", "Ligtas ang ipon mo at naka-libre ka pa ng chismis tungkol sa batch niyo!", cashDeltaPesos = -250, smartsDelta = 5, happinessDelta = 4),
                    EventChoice("t2b", "Mag-invest ng ₱15,000 'starter package'", "Aray! Nawala agad sa chat ang upline mo — natuto ka ng mahal na leksyon!", cashDeltaPesos = -15_000, happinessDelta = -12, smartsDelta = 3),
                    EventChoice("t2c", "Umalis agad at mag-kunwaring may emergency", "Smooth escape! Naka-tipid ka ng oras at pera, medyo awkward lang sa GC.", happinessDelta = 3, smartsDelta = 2)
                )
            ),
            // 3
            LifeEvent(
                id = "twist_03_jeep_wallet",
                title = "Naiwang Wallet sa Jeepney!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Pagbaba mo ng jeep, may nakita kang leather wallet sa upuan — may lamang ₱18,000 cash, ATM cards, at PRC ID ng isang nurse!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t3a", "Hanapin sa Facebook at isauli nang buo", "Umiyak sa tuwa ang nurse dahil pang-ospital pala ng anak niya 'yon! Binigyan ka ng ₱2,000 reward!", cashDeltaPesos = 2_000, happinessDelta = 15, familyDelta = 8),
                    EventChoice("t3b", "I-turn over sa barangay / police station", "Tamang proseso at ligtas! Gumaan ang loob mo buong linggo.", smartsDelta = 4, happinessDelta = 8),
                    EventChoice("t3c", "Kunin ang ₱18,000 at itapon ang wallet", "May extra cash ka, pero habambuhay kang inusig ng konsensya at karma.", cashDeltaPesos = 18_000, happinessDelta = -14, familyDelta = -10)
                )
            ),
            // 4
            LifeEvent(
                id = "twist_04_tito_crypto",
                title = "Secret 'Double Your Money' App ni Tito",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Pinakita ni Tito Boy ang bagong 'AI Crypto-Sabong' app niya. Sabi niya doble raw agad ang ₱25,000 sa loob ng 7 araw!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t4a", "Balaan si Tito na Ponzi scam 'yan", "Nagtampo muna si Tito pero nung nag-shutdown ang app next week, nagpasalamat siya!", smartsDelta = 6, familyDelta = 7, happinessDelta = 5),
                    EventChoice("t4b", "Sumubok ng ₱25,000 dahil sa FOMO", "Nag-maintenance kuno ang app kinabukasan — goodbye ₱25,000!", cashDeltaPesos = -25_000, happinessDelta = -14, healthDelta = -4),
                    EventChoice("t4c", "Deadma at ilibre na lang si Tito ng kape", "Walang away, walang scam! Peaceful Sunday lunch.", cashDeltaPesos = -400, happinessDelta = 3, familyDelta = 3)
                )
            ),
            // 5
            LifeEvent(
                id = "twist_05_balato_angkan",
                title = "Biglaang 'Balato' Tsunami ng Angkan!",
                category = EventCategory.AI_TWIST,
                storyTaglish = if (isRich) {
                    "Kumalat sa buong angkan na milyonaryo ka na! Biglang 12 pinsan at ninong ang nag-DM ng 'Hi pamangkin, baka naman may extra pang-tuition at motor!'"
                } else {
                    "Nakita ng mga kamag-anak ang bagong post mo sa Facebook! Sunod-sunod ang DM na humihingi ng 'konting tulong' at pautang!"
                },
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t5a", "Mag-set ng boundaries at tumulong lang sa totoong gipit", "Medyo nagtampo ang ibang marites, pero nirespeto ka ng tunay na pamilya!", cashDeltaPesos = -5_000, smartsDelta = 6, happinessDelta = 5, familyDelta = 2),
                    EventChoice("t5b", "Magbigay sa lahat para walang masabi (-₱35,000)", "Bida ka ngayon sa GC, pero na-stress ka dahil mas dumami pa ang humihingi!", cashDeltaPesos = -35_000, happinessDelta = -8, familyDelta = 8),
                    EventChoice("t5c", "I-mute ang GC at mag-private ng social media", "Tahimik ang buhay at ligtas ang ipon, pero tinawag kang 'suplado' sa reunion.", happinessDelta = 6, familyDelta = -9)
                )
            ),
            // 6
            LifeEvent(
                id = "twist_06_high_blood",
                title = "High Blood & Cholesterol Scare!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Puro lechon, sisig, iced coffee, at puyat ka nitong nakaraan. Biglang sumakit ang batok mo at umikot ang paningin mo habang naglalakad!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t6a", "Magpa-lab test agad at mag-diet ng gulay (-₱4,500)", "Naagapan ang hypertension! Mas magaan ang pakiramdam at pumayat ka pa!", cashDeltaPesos = -4_500, healthDelta = 10, looksDelta = 5, happinessDelta = 4),
                    EventChoice("t6b", "Uminom lang ng tubig at itulog na lang", "Lumala ang hilo kinabukasan — warning sign na talaga ng katawan mo!", healthDelta = -12, happinessDelta = -6),
                    EventChoice("t6c", "Mag-hire ng nutritionist at home workout coach (-₱12,000)", "Best investment sa sarili! Bumaba ang BP at ang lakas ng energy mo!", cashDeltaPesos = -12_000, healthDelta = 15, looksDelta = 7, happinessDelta = 6)
                )
            ),
            // 7
            LifeEvent(
                id = "twist_07_meralco_jumper",
                title = "Nahuling Jumper sa Metro ng Kuryente!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Nagtataka ka bakit ₱14,000 ang Meralco bill mo kahit tipid ka! Pagtingin mo sa poste, naka-tap pala ang aircon ng kapitbahay sa linya mo!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t7a", "I-report agad sa Meralco at Barangay Hall", "Pinutol ang jumper at pinagbayad sila ng ₱8,000 danyos! Medyo galit lang kapitbahay.", cashDeltaPesos = 8_000, smartsDelta = 5, happinessDelta = 6),
                    EventChoice("t7b", "Kausapin nang mahinahon at singilin ng kalahati", "Nahiya sila at nagbayad ng ₱5,000 nang walang gulo sa kalye!", cashDeltaPesos = 5_000, happinessDelta = 7, familyDelta = 3),
                    EventChoice("t7c", "Hayaan na lang para walang away", "Tuloy ang laki ng Meralco bill mo at sobrang nakaka-high blood!", cashDeltaPesos = -6_000, happinessDelta = -10, healthDelta = -4)
                )
            ),
            // 8
            LifeEvent(
                id = "twist_08_marites_gc",
                title = "Fake News ni Mareng Marites sa GC!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Nag-send ng blurred photo si Mareng Marites sa Homeowners GC at pinagkakalat na baon ka raw sa utang at may kabit!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t8a", "Mag-lapag ng resibo at calm statement sa GC", "Boom! Napahiya si Marites at humingi ng sorry sa buong barangay!", smartsDelta = 6, happinessDelta = 10, looksDelta = 3),
                    EventChoice("t8b", "Deadmahin — unbothered energy lang", "Tahimik ang isip mo at kusa ring namatay ang chismis after 3 days.", happinessDelta = 6, healthDelta = 3),
                    EventChoice("t8c", "Sugurin sa labas ng gate at makipag-sigawan", "Trending kayo sa TikTok ng mga kapitbahay! Stressful at nakakahiya sa pamilya.", happinessDelta = -9, healthDelta = -6, familyDelta = -7)
                )
            ),
            // 9
            LifeEvent(
                id = "twist_09_driver_phone",
                title = "Naiwang Cellphone ni Kuya Rider!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Pag-alis ng delivery rider sa gate niyo, nahulog ang cellphone niya na gamit sa panghanapbuhay! Nagri-ring ang asawa niya sa screen.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t9a", "Sagutin, isauli agad, at bigyan ng ₱500 pang-merienda", "Halos maiyak sa pasasalamat si Kuya! Good karma at sobrang gaan ng dibdib!", cashDeltaPesos = -500, happinessDelta = 14, familyDelta = 5),
                    EventChoice("t9b", "I-contact ang delivery app para maibalik nang ligtas", "Naibalik sa kanya kinahapunan — proud ka sa sarili mo!", smartsDelta = 3, happinessDelta = 8),
                    EventChoice("t9c", "I-off ang phone at ibenta sa Greenhills", "Nakakuha ka ng ₱4,500 pero nakonsensya ka dahil nawalan ng hanapbuhay si Kuya.", cashDeltaPesos = 4_500, happinessDelta = -12, familyDelta = -8)
                )
            ),
            // 10
            LifeEvent(
                id = "twist_10_flash_flood",
                title = "Biglaang Baha sa España / C5!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Biglang bumuhos ang habagat at hanggang baywang na ang baha! Bitbit mo ang laptop mo at may mahalagang lakad ka pa!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t10a", "Mag-check in muna sa kalapit na hotel/inn (-₱2,800)", "Tuyo ka, ligtas ang laptop, at iwas leptospirosis!", cashDeltaPesos = -2_800, healthDelta = 5, smartsDelta = 4, happinessDelta = 4),
                    EventChoice("t10b", "Lumusong sa baha para makauwi agad", "Naka-uwi ka pero nilagnat ka at kinailangang uminom ng doxycycline (-₱1,500)!", cashDeltaPesos = -1_500, healthDelta = -12, happinessDelta = -8),
                    EventChoice("t10c", "Mag-kape muna sa mall hanggang humupa ang tubig", "Late ka nakauwi pero safe ka at naka-tipid pa!", cashDeltaPesos = -450, healthDelta = 1, happinessDelta = 2)
                )
            ),
            // 11
            LifeEvent(
                id = "twist_11_lola_baul",
                title = "Luma at Nakakandadong Baul ni Lola",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Habang naglilinis ng bodega, nakita mo ang lumang baul ni Lola — may vintage 1960s silver coins at lumang alahas sa loob!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t11a", "Ipa-appraise sa collector at ibahagi sa pamilya", "Rare pala! Naibenta sa ₱45,000 at nag-celebrate ang buong pamilya!", cashDeltaPesos = 25_000, familyDelta = 12, happinessDelta = 12, smartsDelta = 3),
                    EventChoice("t11b", "Itago bilang family heirloom", "Sobrang na-touch sina Nanay! Mas tumibay ang samahan ng pamilya.", familyDelta = 15, happinessDelta = 9),
                    EventChoice("t11c", "Ibenta nang palihim sa pawnshop", "Nakuha mo lahat ng ₱32,000, pero nagtampo sina Mama nung nalaman nila.", cashDeltaPesos = 32_000, familyDelta = -14, happinessDelta = -4)
                )
            ),
            // 12
            LifeEvent(
                id = "twist_12_team_building",
                title = "Unpaid Team Building sa Birthday ni Mama!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Biglang nag-announce ang boss mo ng 'mandatory' unpaid Sunday team building sa Pansol — sakto sa 60th birthday ni Mama!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t12a", "Piliin ang birthday ni Mama at mag-sorry sa boss", "Sobrang saya ni Mama! Medyo sumimangot si Boss pero worth it ang pamilya!", familyDelta = 15, happinessDelta = 12, cashDeltaPesos = -4_000),
                    EventChoice("t12b", "Pumunta sa team building para sa career points", "Bida ka kay Boss (+₱8,000 bonus), pero umiyak si Mama dahil wala ka sa handaan.", cashDeltaPesos = 8_000, familyDelta = -16, happinessDelta = -8),
                    EventChoice("t12c", "Dumaan saglit sa umaga tapos humabol sa Pansol", "Sobrang napagod ka sa biyahe (-8 Health), pero naging masaya naman pareho!", healthDelta = -8, familyDelta = 6, happinessDelta = 2, cashDeltaPesos = -2_000)
                )
            ),
            // 13
            LifeEvent(
                id = "twist_13_street_food",
                title = "₱10 Isaw & Kwek-Kwek Dare!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Niyaya ka ng barkada kumain sa bagong street food cart malapit sa terminal. Medyo kaduda-duda ang sawsawan pero super mura!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t13a", "Kainin lahat — YOLO Pinoy tummy!", "Masarap nung una… kaso 2 araw kang LBM at food poisoning!", cashDeltaPesos = -1_200, healthDelta = -13, happinessDelta = -7),
                    EventChoice("t13b", "Dun na lang sa suki at malinis na tusok-tusok", "Safe, masarap, at enjoy ang kwentuhan with barkada!", cashDeltaPesos = -250, happinessDelta = 7, healthDelta = 1),
                    EventChoice("t13c", "Ililibre ko na lang kayo sa maayos na carinderia", "Busog ang tropa sa sinigang at lumpia! Solid ang bonding!", cashDeltaPesos = -900, happinessDelta = 10, familyDelta = 4)
                )
            ),
            // 14
            LifeEvent(
                id = "twist_14_gcash_wrong_send",
                title = "GCash Wrong Send: +₱25,000!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Ting! May biglang pumasok na ₱25,000 sa GCash mo! Maya-maya, may tumawag na umiiyak na nanay — pang-tuition daw ng anak niya at namali ng isang digit!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t14a", "I-verify ang reference number at ibalik nang buo", "Tunay na wrong send pala! Umiyak siya sa pasasalamat — ang gaan ng pakiramdam!", smartsDelta = 5, happinessDelta = 14, familyDelta = 6),
                    EventChoice("t14b", "I-report muna sa GCash support bago mag-transfer", "Matalinong hakbang para iwas triangulation scam! Naibalik nang maayos.", smartsDelta = 7, happinessDelta = 9),
                    EventChoice("t14c", "I-block ang number at i-withdraw ang ₱25,000", "May pera ka nga, pero nakonsensya ka at na-ban ang GCash account mo!", cashDeltaPesos = 25_000, happinessDelta = -13, smartsDelta = -4, familyDelta = -8)
                )
            ),
            // 15
            LifeEvent(
                id = "twist_15_stray_puppy",
                title = "Basang Tuta sa Labas ng 7-Eleven",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Nanginginig sa lamig ang isang maliit na Aspin puppy sa labas ng 7-Eleven habang malakas ang ulan, nakatingin diretso sa'yo.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t15a", "Bilhan ng pagkain at dalhin sa animal rescue (-₱1,500)", "Ligtas na ang tuta at nakahanap agad ng loving home! Warm heart moments!", cashDeltaPesos = -1_500, happinessDelta = 14, familyDelta = 6),
                    EventChoice("t15b", "Bilhan ng hotdog/tubig at silungan muna", "Kumain nang masaya ang tuta! Simpleng kabaitan na nagpapagaan ng araw.", cashDeltaPesos = -150, happinessDelta = 8),
                    EventChoice("t15c", "Lagpasan lang dahil nagmamadali ka", "Nakauwi ka agad pero buong gabi kang nalungkot kakaisip sa tuta.", happinessDelta = -7)
                )
            ),
            // 16
            LifeEvent(
                id = "twist_16_office_crush",
                title = "Christmas Party Confession Drama!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Sa gitna ng office Christmas party, umamin ang cute na katrabaho mo na matagal ka na raw niyang crush — nakatingin ang buong HR at marites team!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t16a", "Kausapin nang pribado at maging honest & respectful", "Classy! Respetado ka sa opisina at walang toxic office drama.", smartsDelta = 5, looksDelta = 4, happinessDelta = 8, familyDelta = 5),
                    EventChoice("t16b", "Maki-sakay sa tuksuhan at uminom nang todo", "Wild ang party pero matindi ang hangover at tsismis kinabukasan!", healthDelta = -7, happinessDelta = 2, familyDelta = -8),
                    EventChoice("t16c", "Umuwi agad para iwas issue at mag-unwind", "Ligtas sa chismis at kumpleto ang tulog mo!", healthDelta = 4, happinessDelta = 4, familyDelta = 4)
                )
            ),
            // 17
            LifeEvent(
                id = "twist_17_bir_letter",
                title = "Nakakakabang Sobre Mula sa BIR / City Hall!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "May dumating na official letter tungkol sa tax filing at business permit renewal mo! Kailangang asikasuhin agad bago magka-penalty.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t17a", "Mag-hire ng CPA accountant para ayusin nang tama (-₱10,000)", "Clean records! Walang multa at mas natuto ka sa Philippine taxes!", cashDeltaPesos = -10_000, smartsDelta = 8, happinessDelta = 5),
                    EventChoice("t17b", "Pumila nang maaga at ayusin nang sarili (-₱3,500)", "Nakakapagod ang pila maghapon, pero malaking tipid at naayos naman!", cashDeltaPesos = -3_500, healthDelta = -5, smartsDelta = 5),
                    EventChoice("t17c", "Ipagpaliban muna hanggang next quarter", "Lumobo ang surcharge at penalty — napabayad ka ng ₱28,000!", cashDeltaPesos = -28_000, happinessDelta = -12, healthDelta = -5)
                )
            ),
            // 18
            LifeEvent(
                id = "twist_18_teleserye_extra",
                title = "Na-Scout Bilang Teleserye Extra sa Mall!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Habang naglalakad ka sa mall, nilapitan ka ng talent caster! Bagay ka raw maging guest extra sa primetime teleserye bukas!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t18a", "Tanggapin! Artista moment kahit 1 day!", "Puyat sa taping pero nakita ka sa TV ng buong barangay + ₱6,000 talent fee!", cashDeltaPesos = 6_000, looksDelta = 8, happinessDelta = 12, healthDelta = -5),
                    EventChoice("t18b", "I-verify muna ang production company bago mag-commit", "Legit pala! Maayos ang kontrata at kumita ka ng ₱8,500 nang safe!", cashDeltaPesos = 8_500, smartsDelta = 5, looksDelta = 5, happinessDelta = 9),
                    EventChoice("t18c", "Tumanggi — tahimik na buhay lang gusto ko", "No stress, relax lang ang weekend mo!", happinessDelta = 3, healthDelta = 3)
                )
            ),
            // 19
            LifeEvent(
                id = "twist_19_videoke_3am",
                title = "3 AM 'My Way' Karaoke ng Kapitbahay!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Alas-tres na ng madaling araw pero bumibirit pa rin ng 'My Way' ang lasing na kapitbahay — may pasok ka pa ng 7 AM!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t19a", "Tumawag nang kalmado sa Barangay Tanod hotline", "Sinita ng tanod at tumahimik agad! Nakatulog ka nang mahimbing!", healthDelta = 4, smartsDelta = 4, happinessDelta = 6),
                    EventChoice("t19b", "Mag-earplugs at tiisin na lang", "Puyat ka at lutang buong araw — masakit ang ulo sa trabaho!", healthDelta = -8, happinessDelta = -7),
                    EventChoice("t19c", "Maki-jamming na lang ng isang kanta bago matulog", "Natuwa sila at binigyan ka pa ng pulutan, kaso puyat ka kinabukasan!", healthDelta = -6, happinessDelta = 7)
                )
            ),
            // 20
            LifeEvent(
                id = "twist_20_comaker_trap",
                title = "Barkada Gusto Kang Gawing Loan Co-Maker!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Nagmamakaawa ang matalik mong kaibigan na pumirma ka bilang co-maker sa ₱150,000 loan niya. 'Promise bro, magbabayad ako!'",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t20a", "Tumanggi nang maayos pero magbigay ng ₱3,000 tulong", "Medyo na-disappoint siya, pero naligtas mo ang credit score at ipon mo!", cashDeltaPesos = -3_000, smartsDelta = 7, happinessDelta = 4),
                    EventChoice("t20b", "Pumirma dahil sa pakikisama", "Naku! Nag-AWOL siya after 3 buwan — ikaw ang hinabol ng bangko (-₱45,000)!", cashDeltaPesos = -45_000, happinessDelta = -16, healthDelta = -6),
                    EventChoice("t20c", "Diretsong tumanggi — 'Bawal pera sa pagkakaibigan'", "Matapang at praktikal! Ligtas ang wallet mo, medyo nanlamig lang siya.", smartsDelta = 6, happinessDelta = 2, familyDelta = -3)
                )
            ),
            // 21
            LifeEvent(
                id = "twist_21_cod_scam",
                title = "Mystery COD Parcel (₱3,800) sa Gate!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "May nag-deliver ng COD parcel worth ₱3,800 na nakapangalan sa'yo — pero wala ka namang naaalalang order! Nagmamadali ang rider.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t21a", "I-check muna ang app orders at i-reject kung wala", "Brushing/COD scam pala! Naka-save ka ng ₱3,800 dahil maingat ka!", smartsDelta = 6, happinessDelta = 6),
                    EventChoice("t21b", "Bayaran na lang baka order ng kapamilya (-₱3,800)", "Pagbukas mo… dalawang bato at lumang basahan lang ang laman! Na-scam ka!", cashDeltaPesos = -3_800, happinessDelta = -10, smartsDelta = 2),
                    EventChoice("t21c", "Tawagan muna sina Mama/Partner sa phone bago magbayad", "Walang umorder sa bahay — ni-refuse mo nang magalang ang parcel!", smartsDelta = 5, familyDelta = 3, happinessDelta = 5)
                )
            ),
            // 22
            LifeEvent(
                id = "twist_22_midnight_burnout",
                title = "2 AM Burnout: 'Masaya Pa Ba Ako?'",
                category = EventCategory.AI_TWIST,
                storyTaglish = if (isRich) {
                    "Kahit malaki ang pera mo sa bangko, hindi ka makatulog ng 2 AM. Puro stress sa trabaho, negosyo, at expectations — nakalimutan mo nang mag-enjoy!"
                } else {
                    "Alas-dos na ng madaling araw, pagod na pagod ka sa paulit-ulit na kayod at bills. Ramdam mo ang matinding mental burnout."
                },
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t22a", "Mag-mental health break at kausapin ang pamilya/therapist (-₱3,000)", "Malaking ginhawa! Bumalik ang gana mo sa buhay at mas malinaw ang isip mo!", cashDeltaPesos = -3_000, happinessDelta = 15, healthDelta = 8, familyDelta = 7),
                    EventChoice("t22b", "Mag-scroll lang sa phone at ituloy ang hustle kinabukasan", "Lalong lumala ang burnout at puyat mo buong buwan.", healthDelta = -10, happinessDelta = -12, smartsDelta = -4),
                    EventChoice("t22c", "Mag-sunrise jog at kumain ng taho sa park", "Simple pero nakakagaan! Naramdaman mong buhay ka ulit!", cashDeltaPesos = -100, healthDelta = 7, happinessDelta = 10, looksDelta = 3)
                )
            ),
            // 23
            LifeEvent(
                id = "twist_23_liga_sponsor",
                title = "Barangay Basketball Liga Sponsor Request!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Kumatok ang SK Chairman at mga kabataan — humihingi ng solicitation para sa jersey ng Barangay Inter-Color Basketball Liga!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t23a", "Mag-sponsor ng full jerseys (-₱8,000) — may pangalan mo sa likod!", "Sikat ka sa buong barangay! Panalo pa ang team at pinuri ka ni Kapitan!", cashDeltaPesos = -8_000, happinessDelta = 11, looksDelta = 5, familyDelta = 7),
                    EventChoice("t23b", "Mag-ambag ng ₱1,500 pang-tubig at bola", "Masayang-masaya na ang mga bata at sakto lang sa budget mo!", cashDeltaPesos = -1_500, happinessDelta = 6, familyDelta = 3),
                    EventChoice("t23c", "Tumanggi — tight ang budget ngayong buwan", "Ligtas ang cash pero medyo awkward pag dumaan ka sa court.", happinessDelta = -2)
                )
            ),
            // 24
            LifeEvent(
                id = "twist_24_piso_fare",
                title = "12 Midnight Piso Fare Seat Sale!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Nag-crash ang website ng airline dahil sa Piso Fare! Nag-aagawan buong Pilipinas ng murang flight — pero may maaga kang pasok bukas!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t24a", "Magpuyat hanggang 2 AM para makabook ng murang trip (-₱6,000)", "Naka-score ka ng roundtrip ticket sa mura! Puyat lang kinabukasan pero super happy!", cashDeltaPesos = -6_000, happinessDelta = 12, healthDelta = -5),
                    EventChoice("t24b", "Matulog nang maaga — health is wealth", "Kumpleto ang 8 hours sleep mo at fresh ka sa trabaho kinabukasan!", healthDelta = 6, looksDelta = 3, smartsDelta = 3),
                    EventChoice("t24c", "Mag-book na lang ng budget roadtrip sa weekend (-₱3,500)", "Walang stress sa airport at solid ang pahinga!", cashDeltaPesos = -3_500, happinessDelta = 8, healthDelta = 3)
                )
            ),
            // 25
            LifeEvent(
                id = "twist_25_lost_lolo",
                title = "Naliligaw na Lolo sa LRT Station",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Nakita mo ang isang 78-year-old na lolo na naliligaw sa LRT, nawala ang pamasahe niya, at hindi matandaan ang sakayan pauwi ng Cavite.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t25a", "Samahan sa station guard at sagutin ang Grab pauwi (-₱1,200)", "Naka-uwi nang ligtas si Lolo! Binless ka ng pamilya niya — sobrang nakakataba ng puso!", cashDeltaPesos = -1_200, happinessDelta = 16, familyDelta = 8),
                    EventChoice("t25b", "Bilhan ng tubig/tinapay at i-endorse sa LRT staff", "Tinulungan agad si Lolo ng staff na kontakin ang anak niya! Good deed!", cashDeltaPesos = -150, happinessDelta = 9, familyDelta = 4),
                    EventChoice("t25c", "Magmadali sa tren dahil male-late ka na", "Nakaabot ka sa oras pero mabigat ang dibdib mo buong araw.", happinessDelta = -8)
                )
            ),
            // 26
            LifeEvent(
                id = "twist_26_price_war",
                title = "Cutthroat Price War sa Kanto!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "May nagbukas na malaking franchise/kakompetensya sa kanto na bagsak-presyo at may libreng pa-raffle! Lumilipat ang mga suki!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t26a", "Mag-upgrade ng service, promo bundles & loyalty card (-₱10,000)", "Bumalik ang mga suki dahil mas maayos ang serbisyo mo! Kumita ka pa ng +₱22,000!", cashDeltaPesos = 12_000, smartsDelta = 7, happinessDelta = 10),
                    EventChoice("t26b", "Makipag-sabayan sa bagsak-presyo nang lugi", "Napa-pagod ka nang todo at nabawasan ang kita mo ng ₱12,000!", cashDeltaPesos = -12_000, healthDelta = -6, happinessDelta = -8),
                    EventChoice("t26c", "Mag-focus sa loyal regular customers at personal touch", "Matatag pa rin ang kita at walang stress sa price war!", cashDeltaPesos = 3_000, happinessDelta = 5, familyDelta = 3)
                )
            ),
            // 27
            LifeEvent(
                id = "twist_27_away_sa_lupa",
                title = "Classic Pinoy Drama: Away sa Lupa!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Sa family reunion, biglang nag-init ang usapan ng mga Tita at Tito tungkol sa hatian ng lumang lupa ni Lolo sa probinsya! Tinanong ka kung kanino ka kampi.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t27a", "Mag-suggest ng patas na legal survey at hati-hati (-₱8,000)", "Nakinig silang lahat sa'yo! Naayos nang mapayapa ang titulo nang walang siraan!", cashDeltaPesos = -8_000, smartsDelta = 6, familyDelta = 12, happinessDelta = 8),
                    EventChoice("t27b", "Manahimik at kumain na lang ng lumpiang shanghai", "Iwas gulo sa'yo, pero nagka-tampuhan pa rin ang buong angkan.", familyDelta = -5, happinessDelta = 1),
                    EventChoice("t27c", "Ipaglaban nang galit na sa side mo dapat ang lupa", "Nagka-sigawan sa harap ng lechon! Nasira ang reunion at sobrang nakaka-stress!", familyDelta = -16, happinessDelta = -11, healthDelta = -5)
                )
            ),
            // 28
            LifeEvent(
                id = "twist_28_food_review",
                title = "Honest Café Review Nag-Viral!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Nag-post ka ng honest 2-star review sa isang overpriced ₱380 aesthetic café dahil lasang tubig ang kape. Nag-viral — at nagbanta ng legal letter ang owner!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t28a", "Manindigan nang propesyonal at factual — fair comment!", "Pinagtanggol ka ng netizens! Nag-sorry pa ang café at inayos ang recipe nila!", smartsDelta = 6, happinessDelta = 10, looksDelta = 4),
                    EventChoice("t28b", "I-delete na lang ang post para walang sakit ng ulo", "Tahimik ang buhay at iwas stress sa korte!", happinessDelta = 2, healthDelta = 2),
                    EventChoice("t28c", "Makipag-bardagulan sa comment section magdamag", "Puyat at high blood ka sa trolls — negative vibes buong linggo!", healthDelta = -7, happinessDelta = -10)
                )
            ),
            // 29
            LifeEvent(
                id = "twist_29_brownout_deadline",
                title = "Biglaang Brownout sa Gitna ng Deadline!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "15 minutes na lang bago ang pinaka-importanteng presentation/exam mo online, biglang nag-brownout at 12% na lang ang battery ng laptop mo!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t29a", "Tumakbo agad sa 24/7 co-working café + mobile hotspot (-₱650)", "Naipasa mo nang on-time at na-impress sila sa diskarte mo! +₱5,000 incentive!", cashDeltaPesos = 4_350, smartsDelta = 7, happinessDelta = 10),
                    EventChoice("t29b", "Mag-hotspot sa phone at tapusin bago mamatay ang battery", "Clutch finish sa 1% battery! Nakakakaba pero pasok!", smartsDelta = 5, happinessDelta = 7, healthDelta = -3),
                    EventChoice("t29c", "Mag-panic at mag-dahilan na lang kinabukasan", "Na-disappoint ang boss/teacher mo at bumaba ang kumpiyansa mo.", happinessDelta = -10, smartsDelta = -3)
                )
            ),
            // 30
            LifeEvent(
                id = "twist_30_bully_reunion",
                title = "High School Bully Humihingi ng Job Referral!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Sa batch reunion, lumapit sa'yo ang dating bully mo noong high school. Humble na siya ngayon, may dalawang anak, at humihingi ng tulong para makapag-apply sa kumpanya/network mo.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t30a", "Patawarin at bigyan ng patas na referral — growth mindset!", "Naiyak siya at humingi ng tawad sa lahat ng ginawa niya noon. Pure peace of mind!", happinessDelta = 15, familyDelta = 6, smartsDelta = 5),
                    EventChoice("t30b", "Magbigay ng job tips pero hindi personal referral", "Mature at may boundaries — patas sa lahat nang walang sama ng loob.", smartsDelta = 5, happinessDelta = 7),
                    EventChoice("t30c", "I-flex ang yaman mo at ipahiya siya sa harap ng batch", "Sandaling ego boost, pero nagmukha kang petty sa mga ka-batch mo.", happinessDelta = -6, looksDelta = -4, familyDelta = -5)
                )
            ),
            // 31
            LifeEvent(
                id = "twist_31_transport_strike",
                title = "Biglaang Transport Strike sa Buong Lungsod!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Nag-welga ang mga jeep at UV Express ngayong umaga! Stranded ang libu-libong commuters at triple ang presyo ng motor taxi.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t31a", "Mag-request ng WFH / remote day sa boss", "Pumayag ang boss! Productive ka pa rin sa bahay nang walang pagod sa kalsada!", smartsDelta = 4, happinessDelta = 8, healthDelta = 4),
                    EventChoice("t31b", "Mag-carpool kasama ang mga katrabaho (-₱350)", "Hati sa gas at masaya ang kwentuhan sa biyahe!", cashDeltaPesos = -350, happinessDelta = 7, familyDelta = 3),
                    EventChoice("t31c", "Maglakad ng 5 kilometers sa tirik na araw", "Nakarating ka pero hapo at pagod na pagod!", healthDelta = -7, happinessDelta = -6)
                )
            ),
            // 32
            LifeEvent(
                id = "twist_32_fiesta_pageant",
                title = "Imbitado Kang Judge sa Barangay Fiesta Pageant!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Pinili ka ni Kapitan bilang special judge sa Binibining/Ginoong Barangay 2026! May free lechon dinner pero nagpaparinig ang tita ng isang contestant.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t32a", "Mag-judge nang patas base sa talino at talento!", "Pinalakpakan ng buong plaza ang resulta! Tumaas ang respeto ng barangay sa'yo!", smartsDelta = 5, happinessDelta = 11, looksDelta = 4),
                    EventChoice("t32b", "Mag-sponsor ng ₱3,000 Best in Talent award (-₱3,000)", "Lakas ng palakpakan nang banggitin pangalan mo sa mic! Instant barangay VIP!", cashDeltaPesos = -3_000, looksDelta = 7, happinessDelta = 10, familyDelta = 5),
                    EventChoice("t32c", "Paboran ang pamangkin ng kapitbahay", "Nag-boo ang audience at nag-trending ka sa barangay FB group!", happinessDelta = -9, looksDelta = -6)
                )
            ),
            // 33
            LifeEvent(
                id = "twist_33_pasalubong_list",
                title = "Mahabang Pasalubong Request List sa GC!",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Nalaman ng mga pinsan na galing ka sa biyahe — biglang nag-send ng listahan sa family GC: branded sapatos, pabango, at chocolates!",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t33a", "Mag-uwi ng local snacks/chocolates na pasok sa budget (-₱2,800)", "Masaya pa rin silang lahat sa sharing at hindi ka naubusan ng ipon!", cashDeltaPesos = -2_800, familyDelta = 9, happinessDelta = 7),
                    EventChoice("t33b", "Bilhin lahat ng branded request nila (-₱22,000)", "Tuwang-tuwa sila pero sumakit ang credit card bill mo!", cashDeltaPesos = -22_000, familyDelta = 11, happinessDelta = -4),
                    EventChoice("t33c", "Biro na lang: 'Keychain at prayers ang uwi ko!'", "Tawanan sa GC — nakatipid ka at walang samaan ng loob!", happinessDelta = 5, smartsDelta = 3)
                )
            ),
            // 34
            LifeEvent(
                id = "twist_34_street_interview",
                title = "Viral TikTok Street Interview: 'Magkano Sahod Mo?'",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Naglalakad ka sa BGC/Mall nang may lumapit na sikat na content creator na may mic: 'Excuse me po! Ano pong trabaho niyo at anong tip niyo sa kabataan?'",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t34a", "Magbigay ng humble, inspiring Pinoy life advice!", "Nag-1M views ang reel! Maraming na-inspire at nag-alok pa ng collab (+₱8,000)!", cashDeltaPesos = 8_000, looksDelta = 7, happinessDelta = 12, smartsDelta = 4),
                    EventChoice("t34b", "Mag-smile nang magalang at sabihing 'Pass po, camera shy!'", "Safe ang privacy mo — tahimik at walang bashers online!", happinessDelta = 5, smartsDelta = 3),
                    EventChoice("t34c", "Mag-flex ng net worth at magyabang sa camera", "Trending ka nga, pero pinutakti ka ng bashers at humihingi ng utang sa DM!", happinessDelta = -8, familyDelta = -5)
                )
            ),
            // 35
            LifeEvent(
                id = "twist_35_suki_taho",
                title = "Si Manong Taho Nagkasakit — Kailangan ng Tulong",
                category = EventCategory.AI_TWIST,
                storyTaglish = "Isang linggong hindi dumaan si Manong Taho sa street niyo dahil na-ospital ang anak niya. Nag-aambagan ang mga kapitbahay para makatulong.",
                isAiGenerated = true,
                choices = listOf(
                    EventChoice("t35a", "Mag-ambag ng ₱2,500 at mag-organize ng barangay help", "Gumaling ang anak ni Manong! Binless ka ng buong kalye at may libreng taho ka tuwing umaga!", cashDeltaPesos = -2_500, happinessDelta = 15, familyDelta = 8, healthDelta = 3),
                    EventChoice("t35b", "Mag-abot ng ₱500 tulong sa sobre", "Malaking tulong na rin ito kay Manong! Gumaan ang loob mo.", cashDeltaPesos = -500, happinessDelta = 8, familyDelta = 4),
                    EventChoice("t35c", "Huwag muna mag-ambag dahil tight ang budget", "Naintindihan naman ng kapitbahay pero medyo na-guilty ka.", happinessDelta = -4)
                )
            )
        )
    }
}
