package pl.ur.wspinaczka.data

internal data class GradeBandEn(
    val tierTitle: String,
    val note: String,
    val benchmark: String,
    val physiology: String,
)

internal object ScaleConverterEn {
    val bandsById: Map<Int, GradeBandEn> = mapOf(
        0 to GradeBandEn(
            tierTitle = "Easy / Alpine Scramble",
            note = "Easy mountain and beginner terrain: learning balance and three-point movement on rock.",
            benchmark = "Approach and descent scrambles in the Tatra Mountains (e.g., easiest variants on Mnich or Kościelec).",
            physiology = "General fitness; minimal finger strength needed — confidence on foot and comfort with exposure matter most.",
        ),
        1 to GradeBandEn(
            tierTitle = "Introduction to Climbing",
            note = "Beginner rock routes with generous holds, clear footholds, and roomy rest ledges.",
            benchmark = "Classic beginner routes across Jura and Tatra crags.",
            physiology = "Learning to weight your legs instead of pulling with your arms, plus center-of-gravity awareness.",
        ),
        2 to GradeBandEn(
            tierTitle = "Foundation Level",
            note = "Conscious foot placement and smooth weight transfer over the stepping leg.",
            benchmark = "First independent outdoor leads and easy indoor warm-up circuits.",
            physiology = "Low forearm demand; learning relaxed breathing and safe quickdraw clipping.",
        ),
        3 to GradeBandEn(
            tierTitle = "Solid Crag Basics",
            note = "Holding balanced positions on vertical rock, first smaller footholds, and reading sequences from the ground.",
            benchmark = "Classic Tatra V routes and popular recreational crag climbs.",
            physiology = "Building local forearm endurance and precise big-toe placement.",
        ),
        4 to GradeBandEn(
            tierTitle = "Upper Recreational Threshold",
            note = "Introduction to hip turns, flagging, and short steeper steps.",
            benchmark = "Harder beginner routes requiring a planned foot sequence.",
            physiology = "Initial tendon adaptation and resting on straight arms.",
        ),
        5 to GradeBandEn(
            tierTitle = "Intermediate Threshold (VI / 6a)",
            note = "Classic intermediate barrier: sustained vertical moves and gentle overhangs.",
            benchmark = "Classic Jura VI routes and well-known European 6a sport pitches.",
            physiology = "Reliable friction footwork and keeping hips close to the wall.",
        ),
        6 to GradeBandEn(
            tierTitle = "Developed Intermediate",
            note = "Growing demand for edging precision, sidepulls, and breath control at rests.",
            benchmark = "Popular crag routes with a clear crux move.",
            physiology = "Strong eye-foot coordination and early core tension work.",
        ),
        7 to GradeBandEn(
            tierTitle = "Technique-Aware Climbing",
            note = "Movement economy and active flagging preserve energy for the upper pitch.",
            benchmark = "First Arabic grade in the Kurtyka scale — a common first full-season milestone.",
            physiology = "Growing aerobic forearm capacity (recovering on medium holds).",
        ),
        8 to GradeBandEn(
            tierTitle = "Solid Crag Climber",
            note = "Requires drop-knees, opposition tension, and trust on small limestone/granite edges.",
            benchmark = "Technical granite faces and longer Jura sport pitches.",
            physiology = "Improved scapular stability and pump resistance on 15–25 m pitches.",
        ),
        9 to GradeBandEn(
            tierTitle = "Gateway to Advanced",
            note = "Defined technical or power crux — planning sequences before entering difficulties pays off.",
            benchmark = "Solid outdoor sport climbs demanding micro-hold reading.",
            physiology = "Rising contact strength in open-hand/half-crimp and composed clipping from tough stances.",
        ),
        10 to GradeBandEn(
            tierTitle = "Transition Zone to 7a",
            note = "Stiff 6c+ often overlaps the lower range of VI.3 depending on rock style.",
            benchmark = "Demanding classics with polished feet and athletic bulge exits.",
            physiology = "Blending overhanging core tension with efficient climbing tempo.",
        ),
        11 to GradeBandEn(
            tierTitle = "Sport Milestone (7a / VI.3)",
            note = "Classic non-1:1 conversion — French 7a spans roughly VI.2+ to VI.3 in Poland.",
            benchmark = "International hallmark of an advanced sport climber; technical pockets and small edges.",
            physiology = "Typically requires consistent climbing (2–3×/week), strong fingers, and automatic footwork.",
        ),
        12 to GradeBandEn(
            tierTitle = "Advanced Sport Climbing",
            note = "Active heel/toe hooking, full body tension, and efficient shaking on steep terrain.",
            benchmark = "Steep crag routes demanding the full overhanging movement toolkit.",
            physiology = "High power endurance and resilient finger pulleys on smaller edges.",
        ),
        13 to GradeBandEn(
            tierTitle = "Expert Threshold (VI.4 / 7b)",
            note = "High demand for scapular stability, deadpoints, and intentional projecting tactics.",
            benchmark = "Serious seasonal outdoor goals and the 7A / V6 bouldering milestone.",
            physiology = "Structured training periodization, high relative finger strength, and posterior chain tension.",
        ),
        14 to GradeBandEn(
            tierTitle = "Expert Level",
            note = "Combines long endurance sequences with high-intensity boulder moves.",
            benchmark = "Classic routes at Pochylec, Okiennik, Kalymnos, or Siurana.",
            physiology = "Ability to generate peak power after a dozen moves without full rest.",
        ),
        15 to GradeBandEn(
            tierTitle = "High Expert (VI.5 / 7c)",
            note = "Tiny margin for error in foot placement, micro-beta, and crux pacing.",
            benchmark = "Historic limestone testpieces defining Polish VI.5.",
            physiology = "Very strong half-crimp/open-hand and well-trained lactate tolerance.",
        ),
        16 to GradeBandEn(
            tierTitle = "Gateway to 8a",
            note = "High contact strength on small edges/pockets and multi-session redpoint linking.",
            benchmark = "Hard limestone routes featuring sustained multi-move cruxes.",
            physiology = "Years of tendon adaptation and disciplined skin recovery.",
        ),
        17 to GradeBandEn(
            tierTitle = "Elite Threshold (8a / VI.6)",
            note = "International benchmark for performance sport climbing.",
            benchmark = "Classic Polish VI.5+/VI.6 testpieces and world-renowned 8a routes.",
            physiology = "High rate of force development (RFD) and exceptional relative finger strength.",
        ),
        18 to GradeBandEn(
            tierTitle = "Advanced Performance",
            note = "Long power-endurance pitches broken by brief conditional rests (e.g., knee-bars).",
            benchmark = "Demanding lines in Frankenjura, Oliana, and Jura caves.",
            physiology = "Sustaining ~7B/7B+ boulder moves mid-pitch on a rope.",
        ),
        19 to GradeBandEn(
            tierTitle = "Mastery Level (8b / VI.7)",
            note = "Demands weeks of micro-beta refinement plus ideal temperature and friction windows.",
            benchmark = "Polish VI.7 classics and the 8A / V11 bouldering mark.",
            physiology = "Extreme finger strength (heavy 20 mm edge hangs) and resilient redpoint mindset.",
        ),
        20 to GradeBandEn(
            tierTitle = "High Mastery",
            note = "7C+/8A boulder sequences woven straight into long endurance resistance.",
            benchmark = "Mid-1980s hardest routes in the world (e.g., Punks in the Gym 8b+).",
            physiology = "World-class anaerobic power paired with rapid micro-recovery between moves.",
        ),
        21 to GradeBandEn(
            tierTitle = "National Elite (8c / VI.7+–VI.8)",
            note = "Top tier of outdoor sport climbing — extreme finger strength and route-specific endurance.",
            benchmark = "Premier limestone testpieces and classic benchmark lines like Hubble / Liquid Ambar.",
            physiology = "Multi-season specialization for exact grip types (monos or micro-crimps).",
        ),
        22 to GradeBandEn(
            tierTitle = "Gateway to 9a",
            note = "Edge of late-1980s world elite and hardest Polish limestone classics.",
            benchmark = "Ben Moon's Hubble (8c+/9a) and hardest Mamutowa Cave pitches.",
            physiology = "Maximal motor-unit recruitment with razor-thin margin for error.",
        ),
        23 to GradeBandEn(
            tierTitle = "World-Class Benchmark (9a)",
            note = "Historic milestone of sport climbing. Paired boulder range reflects crux intensity.",
            benchmark = "Action Directe (Wolfgang Güllich, Frankenjura — 9a) and Polish VI.8 classics.",
            physiology = "World Cup level power and extreme contact strength on pockets and micro-edges.",
        ),
        24 to GradeBandEn(
            tierTitle = "World Elite (9a+ / VI.8+)",
            note = "Extreme endurance resistance or back-to-back 8A+/8B boulder problems.",
            benchmark = "Biographie / Realization (Chris Sharma, Céüse — 9a+) and hardest Polish VI.8+ lines.",
            physiology = "Years of professional training tailored to a single goal project.",
        ),
        25 to GradeBandEn(
            tierTitle = "Extreme World Elite (9b)",
            note = "Achieved by only a few dozen climbers in history.",
            benchmark = "Jumbo Love (Chris Sharma), Fight or Flight (Oliana) — linking several 8B/8B+ problems.",
            physiology = "Limit power endurance and connective-tissue durability across months of projecting.",
        ),
        26 to GradeBandEn(
            tierTitle = "Second-Hardest Confirmed Grade (9b+)",
            note = "Pinnacle of sport climbing completed by only a handful of athletes worldwide.",
            benchmark = "Change (Adam Ondra, Flatanger), La Dura Dura, Bibliographie (Alex Megos).",
            physiology = "All-time peak power, extreme hip flexibility (drop-knees/knee-bars), and endurance.",
        ),
        27 to GradeBandEn(
            tierTitle = "Hardest Confirmed Climbs on Earth (9c / 9A)",
            note = "Current confirmed difficulty record for rope climbing (9c) and bouldering (9A / V17).",
            benchmark = "Rope: Silence (Ondra, 2017), DNA (Bouin, 2022), B.I.G. (Schubert, 2023). Boulder: Burden of Dreams (9A / V17).",
            physiology = "Peak human biomechanical capacity — years dedicated to a single line.",
        ),
        28 to GradeBandEn(
            tierTitle = "Frontier Zone / Future Projects (9c+ – 10a)",
            note = "Speculative comparison for open mega-projects beyond today's confirmed 9c and 9A.",
            benchmark = "Hypothetical 9c+/10a rope and 9A+/V18 boulder open projects (Flatanger, Verdon, Fontainebleau).",
            physiology = "Theoretical horizon of the next generation of climbing.",
        ),
    )
}
