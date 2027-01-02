package pl.ur.wspinaczka.data

/**
 * Complete English translations for all 16 technical skills, both PZA/UIAA safety courses
 * (4 knots guides + 4 belaying guides), and optional demo entries/projects.
 * Kept in a dedicated file so Polish source strings remain untouched and easy to maintain.
 */
object SampleDataEn {

    private data class SkillEn(
        val categoryLabel: String,
        val title: String,
        val shortSummary: String,
        val biomechanicsDetail: String,
        val stepByStepExecution: List<String>,
        val whenToUse: String,
        val commonMistakes: List<String>,
        val trainingDrills: List<String>,
        val masteryBenchmark: String,
    )

    private data class SafetyGuideEn(
        val title: String,
        val subtitle: String,
        val equipmentNeeded: String,
        val steps: List<String>,
        val verificationChecklist: List<String>,
        val criticalWarnings: List<String>,
    )

    private data class SafetyTopicEn(
        val title: String,
        val group: String,
        val summary: String,
        val referenceStandard: String,
        val guides: Map<String, SafetyGuideEn>,
    )

    private data class DemoEntryEn(
        val dateLabel: String,
        val formation: String,
        val lengthOrMoves: String,
        val conditions: String,
        val perceivedFeel: String,
        val betaNotes: String,
        val coordinatesLabel: String? = null,
    )

    private data class DemoProjectEn(
        val highPointLabel: String,
        val cruxNote: String,
        val betaNotes: String,
        val gearAndConditionsNote: String,
        val historyNotes: Map<String, String>,
    )

    private val skillsById: Map<String, SkillEn> = mapOf(
        "s1" to SkillEn(
            categoryLabel = "Footwork",
            title = "Toe Placement Precision (Quiet Feet)",
            shortSummary = "Loading the inside and outside edge of the toe box cleanly without scraping or readjusting.",
            biomechanicsDetail = "Placing the big toe (hallux) directly on the target point allows your heel to pivot smoothly around the toe axis. Placing the midfoot locks the ankle and prevents rotating your hips into the wall.",
            stepByStepExecution = listOf(
                "Before lifting your foot, visually pick a single exact spot (crystal or dimple) on the target foothold.",
                "Keep your eyes locked on your toe until the rubber makes full contact — do not look up early.",
                "Weight the foothold smoothly, dropping your heel slightly while keeping your ankle steady (no bouncing or blind adjusting).",
            ),
            whenToUse = "Every climbing terrain: especially limestone slabs, small granite edges, and gym warm-ups.",
            commonMistakes = listOf(
                "Looking up at the next handhold a split second before the shoe lands.",
                "Standing on the middle of the sole (arch), which blocks hip rotation.",
                "Repeatedly tapping and adjusting the foot, burning rubber and arm energy.",
            ),
            trainingDrills = listOf(
                "Quiet Feet: climb 4 warm-up routes without making a single shoe-scrape sound (every noise = 3s pause).",
                "Glue Foot: once a toe touches a foothold, you cannot shift or adjust it until the next step.",
            ),
            masteryBenchmark = "You climb 3 warm-up routes in a row without a single foot adjustment and with visual tracking on every step.",
        ),
        "s2" to SkillEn(
            categoryLabel = "Body Position & Hips",
            title = "Straight Arms & Leg Drive (Skeletal Frame)",
            shortSummary = "Hanging weight on straight arms and pushing upward with your quads instead of pulling with your biceps.",
            biomechanicsDetail = "Hanging with straight elbows shifts load from small finger flexors and biceps to bones, ligaments, and the shoulder girdle (with an active, slightly retracted scapula). Bending the elbow happens only at the end of a leg push.",
            stepByStepExecution = listOf(
                "After grabbing a hold, straighten your arm and lower your center of gravity by slightly bending your knees (frog or side-on stance).",
                "Place your feet high enough to drive your hips cleanly upward.",
                "Initiate movement by extending your legs and driving your hip into the wall — the leading arm only guides your trajectory.",
            ),
            whenToUse = "All sustained rope routes and slab/vertical boulder problems, especially between harder sections.",
            commonMistakes = listOf(
                "Pausing with elbows bent at 90° while searching for footholds.",
                "Hanging passively with shoulders shrugged into your ears (no scapular engagement).",
                "Reaching for the next handhold before raising your feet.",
            ),
            trainingDrills = listOf(
                "Sloth Climbing (straight arms): climb an easy route keeping both elbows locked straight 100% of the time, generating reach solely with hip and shoulder turns.",
                "Two steps per hand: consciously make two deliberate foot moves for every hand move.",
            ),
            masteryBenchmark = "After easy foundation routes, your forearms stay loose and unpumped and your breathing stays calm.",
        ),
        "s3" to SkillEn(
            categoryLabel = "Footwork",
            title = "Smearing on Smooth Rock",
            shortSummary = "Maximizing rubber contact area on the rock where no positive edge exists.",
            biomechanicsDetail = "Friction depends on normal force and rubber contact surface. Dropping your heel below your toes increases front-sole contact with the slab and directs force perpendicular to the rock angle.",
            stepByStepExecution = listOf(
                "Look for a subtle bump, textured patch, or slight change in wall angle.",
                "Place the front third of the sole flat against the rock and drop your heel deliberately.",
                "Keep your hips slightly away from slabs (to push vertically onto the sole) and avoid sudden jerky movements.",
            ),
            whenToUse = "Limestone and granite slabs, large indoor volumes, and boulder top-outs.",
            commonMistakes = listOf(
                "Standing high on tiptoes — the shoe peels straight off the slab.",
                "Pressing your chest into a slab, reducing downward pressure on the rubber.",
                "Lack of trust in the foothold causing you to snatch at handholds.",
            ),
            trainingDrills = listOf(
                "Foothold elimination: climb an easy gym circuit using only the bare wall or large volumes instead of screwed-on feet.",
                "2-second smear pause: freeze halfway through pushing off a smear while checking heel height.",
            ),
            masteryBenchmark = "You stand and push confidently off smooth volumes and slabs with zero foot slips.",
        ),
        "s4" to SkillEn(
            categoryLabel = "Body Position & Hips",
            title = "Outside & Inside Flagging",
            shortSummary = "Counterbalancing rotational torque with your free leg without needing a second foothold.",
            biomechanicsDetail = "When your working hand and supporting foot are on the same side of your body axis, torque creates a barn-door swing. Extending the free leg sideways or behind shifts your center of mass back over your support foot.",
            stepByStepExecution = listOf(
                "Notice which way your body wants to swing when reaching (barn-door direction).",
                "Shift 100% of your weight onto the single foot placed solidly on a hold.",
                "Extend the free leg and lightly press the inside or outside edge against the wall for counterbalance (inside flag or back-flag).",
            ),
            whenToUse = "One-sided foothold sequences, long diagonal reaches, and overhanging gym boulders.",
            commonMistakes = listOf(
                "Forcing your free foot onto a high awkward hold that pushes your hips away from the wall.",
                "Letting the flagging leg dangle bent in mid-air instead of pressing it gently into the wall.",
                "Starting the flag too late — only after your body begins swinging.",
            ),
            trainingDrills = listOf(
                "One-foot flag circuit: climb a 5c/6a circuit using only one foothold per move while flagging the free leg.",
                "Three flag sequence: intentionally use a side flag, back-flag, and inside flag on three consecutive moves.",
            ),
            masteryBenchmark = "You automatically cancel barn-door swings with your free leg on the first try without wasting energy.",
        ),
        "s5" to SkillEn(
            categoryLabel = "Body Position & Hips",
            title = "Twisting & Drop-Knee (Lolotte)",
            shortSummary = "Rotating one knee inward and down to glue your hip to the wall and gain 15–20 cm of reach.",
            biomechanicsDetail = "With wide footholds, internal hip rotation drops the knee and turns your pelvis sideways into the rock. This forms a stable mechanical wedge between both feet that unloads your arms on vertical and overhanging terrain.",
            stepByStepExecution = listOf(
                "Place both feet roughly at hip height or slightly lower, wider than shoulder width.",
                "Use only the tip of the dropping shoe so the heel can pivot freely outward.",
                "Drive the knee decisively downward and inward while pressing the matching hip into the wall and reaching upward.",
            ),
            whenToUse = "Gentle to moderate overhangs, corners, sidepulls, gastons, and long clipping positions.",
            commonMistakes = listOf(
                "Doing a drop-knee on the midfoot (high risk of medial knee ligament strain!).",
                "Forcing a drop-knee on feet that are too low, where a simple twist-lock is more efficient.",
                "Letting your glutes relax so your hip drifts away from the wall despite the dropped knee.",
            ),
            trainingDrills = listOf(
                "3×4 twist moves on a 15–25° wall with a controlled 2-second pause before grabbing each hold.",
                "Front-on vs. Lolotte test: climb the same sequence square-on, then with drop-knees, comparing arm fatigue.",
            ),
            masteryBenchmark = "You execute smooth drop-knees on sidepulls and overhangs with full pivot control on the toe tip.",
        ),
        "s6" to SkillEn(
            categoryLabel = "Tactics & Mental Game",
            title = "Efficient Clipping & Rest Management",
            shortSummary = "Choosing optimal hip-to-chest clipping stances and actively lowering your heart rate on rest holds.",
            biomechanicsDetail = "Pulling rope far overhead creates more slack (bigger potential fall) and forces a long isometric lock-off on the holding arm, rapidly spiking forearm lactate.",
            stepByStepExecution = listOf(
                "Climb until the bolt or quickdraw sits between your chest and hip with both feet solidly supported.",
                "Lock your position with a hip twist or drop-knee and clip in one fluid pull without multiple grabs.",
                "On rests, alternate shaking each arm for 4–6 seconds, extend your exhale, and visualize the next 4 moves.",
            ),
            whenToUse = "Every lead ascent (OS, FL, RP) outdoors and in the gym.",
            commonMistakes = listOf(
                "Panic-clipping at full stretch overhead from a weak intermediate hold.",
                "Rushing through a great jug rest without calming your breathing before the crux.",
                "Stepping behind the rope while traversing above a quickdraw.",
            ),
            trainingDrills = listOf(
                "Ground clipping drill: 30 fast one-handed clips (left and right hands) in both gate orientations.",
                "4-breath protocol: pause for at least 4 deep breaths at every designated rest hold.",
            ),
            masteryBenchmark = "You clip below shoulder height in under 3 seconds without losing balance or getting needlessly pumped.",
        ),
        "s7" to SkillEn(
            categoryLabel = "Grips & Contact Strength",
            title = "Sidepulls, Underclings & Pinches (Opposition)",
            shortSummary = "Creating holding power on non-downward holds through leg opposition and core tension.",
            biomechanicsDetail = "Sidepulls, gastons, and underclings only work when your leg force opposes your hand pull or push vector. Without high feet, an undercling becomes nearly useless.",
            stepByStepExecution = listOf(
                "On a sidepull, lean your hips away from the hold and drive hard through the foot on the gripping side.",
                "On an undercling, step your feet high underneath, brace your abs, and drive downward through your legs while lifting upward with your hands.",
                "On a gaston, point your thumb down, elbow slightly out, and press outward using your shoulder girdle rather than your wrist.",
            ),
            whenToUse = "Vertical and overhanging terrain with vertical cracks, roofs, tufas, and volume problems.",
            commonMistakes = listOf(
                "Grabbing an undercling with feet left way too low (barndooring off the wall).",
                "Moving your hips directly under a sidepull instead of staying offset for tension.",
                "Flaring the elbow too high on a gaston, stressing the rotator cuff.",
            ),
            trainingDrills = listOf(
                "No-jug circuit: build an 8-move boulder made solely of sidepulls, gastons, and underclings.",
                "2-second hover above the next hold while holding opposition off a sidepull.",
            ),
            masteryBenchmark = "You rest comfortably and make long reaches off sidepulls and high underclings.",
        ),
        "s8" to SkillEn(
            categoryLabel = "Overhangs & Hooking",
            title = "Active Heel Hook",
            shortSummary = "Turning your leg into a third arm using active knee flexion and hamstring engagement.",
            biomechanicsDetail = "An effective heel hook is never passively resting on a hold — it uses external foot rotation, hamstring tension, and pulling your pelvis directly over the hooked heel.",
            stepByStepExecution = listOf(
                "Pick a rounded feature, arête, or jug above hip level and brush off chalk/dust.",
                "Place the rear-outer rubber of the heel with your toes rotated slightly outward to create a mechanical lock.",
                "Actively pull your heel toward your glutes, shifting hip weight onto the leg before releasing your hand.",
            ),
            whenToUse = "Roofs, overhangs, boulder top-outs (mantles), steep arêtes, and steep rests.",
            commonMistakes = listOf(
                "Placing a limp heel without pulling hips in — the heel pops the moment you let go.",
                "Pointing toes back too far without rotating out, relying on a tiny strip of heel rubber.",
                "Skipping hamstring warm-up before aggressive high heel hooks.",
            ),
            trainingDrills = listOf(
                "3 overhanging boulder problems with the rule: every heel hook must hold one-hand release for 2 full seconds.",
                "Heel-to-mantle transition: shift smoothly from pulling a heel to rocking your toe onto the same spot.",
            ),
            masteryBenchmark = "You can release one hand to chalk up calmly on a 30–45° overhang supported by an active heel.",
        ),
        "s9" to SkillEn(
            categoryLabel = "Overhangs & Hooking",
            title = "Toe Hook & Bicycle",
            shortSummary = "Stopping foot swings in roofs using top-of-toe rubber and pinching a hold between both feet.",
            biomechanicsDetail = "Toe hooking recruits ankle dorsiflexors (tibialis anterior) and lower abs/obliques. In a bicycle, one foot pushes down on top of a hold while the other pulls up underneath, locking your body into the roof.",
            stepByStepExecution = listOf(
                "Keep the hooking leg straight (a bent knee breaks the rubber catch angle).",
                "Flex your toes up (dorsiflexion), engaging the upper rubber patch against the lip or edge.",
                "Brace your lower abs and glutes tightly to form a rigid bridge between hands and foot.",
            ),
            whenToUse = "Horizontal roofs, lip exits, large volumes, and wide crosses on steep walls.",
            commonMistakes = listOf(
                "Bending the toe-hooking knee so the rubber loses angle and slips off.",
                "Dropping core tension right as your hand reaches out.",
                "Releasing a toe hook abruptly, causing an uncontrolled swing.",
            ),
            trainingDrills = listOf(
                "Hanging toe-to-target raises with a 2-second hold at the top (3×6 reps).",
                "Roof traverse using at least two toe hooks and one bicycle.",
            ),
            masteryBenchmark = "You smoothly set and release toe hooks in roofs without cutting your opposite foot.",
        ),
        "s10" to SkillEn(
            categoryLabel = "Power & Injury Prevention",
            title = "Scapular Stability & Body Tension",
            shortSummary = "Transferring force diagonally between feet and hands while protecting the shoulder joint.",
            biomechanicsDetail = "Retracting and slightly depressing the scapula centers the shoulder joint safely. A braced posterior chain and obliques keep 30–40% of your weight on distant footholds in steep terrain.",
            stepByStepExecution = listOf(
                "Before a long steep move, engage the holding arm's scapula (pull shoulder away from your ear).",
                "Build diagonal tension: drive your toe hard into the foothold as the opposite hand reaches.",
                "On catching the target hold, kill any swing immediately with glute brace and foot pressure.",
            ),
            whenToUse = "Steep walls (25–50°), system boards (MoonBoard, Kilter, spray wall), and athletic outdoor routes.",
            commonMistakes = listOf(
                "Letting the shoulder go completely slack when dynamically catching a hold one-handed.",
                "Holding your breath through the whole sequence instead of brief bracing on the move.",
                "Obsessing over squeezing harder while leaving dead, unweighted feet behind.",
            ),
            trainingDrills = listOf(
                "Scapular pull-ups (straight elbows): 3×10 reps during warm-up.",
                "Rooting drill on a 30° wall: before every hand move, press into the foothold as if trying to spin it.",
            ),
            masteryBenchmark = "You keep feet glued on small holds across 35° overhangs during big moves without cutting loose.",
        ),
        "s11" to SkillEn(
            categoryLabel = "Grips & Contact Strength",
            title = "Dynamic Movement & Deadpoint",
            shortSummary = "Using hip and leg momentum to latch holds precisely at zero vertical velocity.",
            biomechanicsDetail = "At the apex of your upward arc (the deadpoint), vertical velocity briefly hits zero. Catching a sloper or edge at that instant slashes shock load on finger pulleys and avoids exhausting static lock-offs.",
            stepByStepExecution = listOf(
                "Drop your hips slightly down and back from the wall (load the spring) while watching the target hold.",
                "Fire simultaneously through leg extension and hip drive up and into the wall.",
                "Catch the hold at peak apex, absorbing momentum with a slight elbow bend and active scapula.",
            ),
            whenToUse = "Out-of-reach holds, shallow slopers, and saving energy through short boulder cruxes.",
            commonMistakes = listOf(
                "Throwing hips away from the wall (arc carries you away from the hold).",
                "Starting the jump with biceps while legs stay passive.",
                "Grabbing late on the way down, doubling pulley load.",
            ),
            trainingDrills = listOf(
                "Hover deadpoint: generate just enough momentum to pause your palm 1 cm in front of the hold before gripping.",
                "Controlled jumps from two good feet to progressively smaller holds on a 20° wall (5–6 quality tries).",
            ),
            masteryBenchmark = "You consistently and softly hit the deadpoint beyond your static reach without shock-loading fingers.",
        ),
        "s12" to SkillEn(
            categoryLabel = "Grips & Contact Strength",
            title = "Grip Management: Open-Hand vs. Half-Crimp",
            shortSummary = "Matching finger joint angles to edge shape and protecting A2/A4 pulleys from overload.",
            biomechanicsDetail = "Full crimping (thumb wrapped over index finger) creates the highest shear force on the A2 pulley. Half-crimp (90° PIP without thumb) and open-hand allow safe strength development and conserve forearm endurance.",
            stepByStepExecution = listOf(
                "Default to open-hand on pockets, slopers, and rounded edges.",
                "On sharp small edges, set PIP joints at 90° (half-crimp) with a neutral, rigid wrist.",
                "Save the full crimp with thumb wrap exclusively for limit redpoint cruxes after full warm-up.",
            ),
            whenToUse = "Small limestone/granite edges, pockets (1–3 fingers), and hangboard training.",
            commonMistakes = listOf(
                "Habitually full-crimping medium holds and warm-up routes.",
                "Letting your wrist drop down while holding a half-crimp.",
                "Adding high crimp volume at the end of a session on fatigued flexors.",
            ),
            trainingDrills = listOf(
                "Submaximal hangboard warm-up: 3 sets of 7s hang / 53s rest separately in open-hand and half-crimp.",
                "Open-hand session: climb 3 moderate problems with zero full crimps allowed.",
            ),
            masteryBenchmark = "You switch effortlessly between open-hand and half-crimp based on hold shape without overusing full crimp.",
        ),
        "s13" to SkillEn(
            categoryLabel = "Overhangs & Hooking",
            title = "Knee-Bar & No-Hands Rests",
            shortSummary = "Wedging your thigh/knee between a foothold and an opposing feature to drop both hands on steep walls.",
            biomechanicsDetail = "Pressure between your toe tip and lower quad just above the kneecap creates a rigid lever. Active calf tension locks the wedge so metabolic waste drains completely from your forearms.",
            stepByStepExecution = listOf(
                "Spot a solid foothold and an opposing roof, tufa, or sloped edge roughly one shin-length apart.",
                "Place your toe on the foothold with heel slightly dropped, sliding the lower thigh just above the kneecap against the upper surface.",
                "Drive your heel firmly upward (calf raise) to lock the bar, then gradually unload your hands.",
            ),
            whenToUse = "Steep walls with tufas, small roofs, corners, and large gym volumes on endurance routes.",
            commonMistakes = listOf(
                "Jamming the bare kneecap into sharp crystal instead of the lower quad above it.",
                "Weak calf extension (a dropping heel immediately releases the bar).",
                "Letting go with both hands before testing wedge stability.",
            ),
            trainingDrills = listOf(
                "Knee-bar hunting: find at least one spot on every volume circuit to unload weight with a knee.",
                "Exit practice: practice smoothly returning hands to holds without jerking as you release your calf.",
            ),
            masteryBenchmark = "You spot potential knee-bars from the ground and reliably drop your heart rate on them during redpoint burns.",
        ),
        "s14" to SkillEn(
            categoryLabel = "Rock Formations & Cracks",
            title = "Crack Jamming & Corner Stemming",
            shortSummary = "Secure finger, hand, and foot jams inside fissures plus low-effort stemming up smooth corners.",
            biomechanicsDetail = "A hand jam widens your palm by tucking the thumb inward against the rock. In a corner, opposing pressure from both feet creates friction high enough to stand almost hands-free.",
            stepByStepExecution = listOf(
                "In a hand crack, slide your open hand into a constriction, tuck the thumb across your palm, and expand both sides.",
                "Insert feet sideways (pinky toe down) and straighten the knee vertical to cam the shoe inside the crack.",
                "In a dihedral corner, keep feet wide on both opposing walls for friction balance.",
            ),
            whenToUse = "Granite crags and alpine routes, sandstone cracks, and limestone chimneys.",
            commonMistakes = listOf(
                "Placing hands too shallow (only knuckles) in a full hand-width crack.",
                "Pulling a jammed hand outward instead of weighting it downward.",
                "Keeping feet tucked narrowly in the corner seam instead of wide stemming.",
            ),
            trainingDrills = listOf(
                "Easy crack or crack-trainer lap: 3 climbs holding every jam for 3 seconds before moving.",
                "No-hands stemming rest: find a hands-free balance stance on every meter of an easy dihedral.",
            ),
            masteryBenchmark = "You jam hands and feet securely and rest effortlessly stemming on crack and alpine pitches.",
        ),
        "s15" to SkillEn(
            categoryLabel = "Tactics & Mental Game",
            title = "Redpoint Tactics: Sectioning & Low-Point Linking",
            shortSummary = "Breaking projects into overlapping links instead of burning out on chaotic ground-up tries.",
            biomechanicsDetail = "Constant ground-up attempts mostly train the easy lower half and groove mistakes at the same fatigued spot. High-to-low linking builds automatic execution through the finish.",
            stepByStepExecution = listOf(
                "Session 1 (Isolation): dial micro-beta for every hard move, clipping stance, and breathing cue.",
                "Session 2 (High-to-low links): climb from mid-crux to the anchor; after 2 clean repeats, drop your start 3–4 moves lower.",
                "Session 3 (Redpoint burns): take 2–3 high-quality full attempts with 35–45 min full rest and pre-burn visualization.",
            ),
            whenToUse = "All limit rope projects and long multi-move boulder projects.",
            commonMistakes = listOf(
                "Taking 5–6 ground-up burns in one day without dialing the upper finish past the crux.",
                "Resting too little between redpoint attempts (under 20 min).",
                "Improvising new beta mid-burn under stress.",
            ),
            trainingDrills = listOf(
                "Low-point gym drill: lower your starting move by 2 holds only after 2 consecutive clean finishes.",
                "Eyes-closed route visualization: rehearse every hold, foot, and clip in real climbing tempo.",
            ),
            masteryBenchmark = "You keep written micro-beta for your project and never punt the finish after clearing the crux.",
        ),
        "s16" to SkillEn(
            categoryLabel = "Power & Injury Prevention",
            title = "Micro-Optimization: Friction, Pacing & Contact RFD",
            shortSummary = "Generating instant force within 150 ms of touching a micro-hold and timing optimal rock conditions.",
            biomechanicsDetail = "At elite grades (8a–9c / 7C–9A), hold stabilization time drops below 0.2 s. Rate of force development (RFD), kinetic chain stiffness, and skin temperature (4–12°C) become decisive.",
            stepByStepExecution = listOf(
                "Tune section pacing: accelerate through pump-free sequences and slow down only on real rests.",
                "Train accurate first-touch latching with zero regripping on small edges.",
                "Schedule send burns around ambient conditions (shade, dew point, skin thickness).",
            ),
            whenToUse = "Elite sport climbs (8a–9c+) and high-end boulder problems (7C–9A+).",
            commonMistakes = listOf(
                "Micro-adjusting fingers on razor edges, shredding skin and doubling time under tension.",
                "Climbing too slowly and cautiously through pure power sequences.",
                "Stacking heavy campus-board workouts onto limit rock burns without recovery days.",
            ),
            trainingDrills = listOf(
                "Limit bouldering on a 40–45° system board: 4–5 problems of 3–5 moves with 3–4 min rest.",
                "Pacing intervals: climb the same 15-move circuit in 45 s and then in 25 s.",
            ),
            masteryBenchmark = "You hit limit holds in the exact target grip on first contact and deliberately control climbing pace.",
        ),
    )

    private val safetyTopicsById: Map<String, SafetyTopicEn> = mapOf(
        "sec_knots" to SafetyTopicEn(
            title = "Climbing Knots Guide",
            group = "Knots",
            summary = "Step-by-step tying, inspection, and use instructions for 4 essential climbing knots (PZA / UIAA guidelines).",
            referenceStandard = "Reference material based on PZA / UIAA standards",
            guides = mapOf(
                "knot_figure8" to SafetyGuideEn(
                    title = "1. Figure-Eight Follow-Through (Tie-In)",
                    subtitle = "The standard knot for tying the rope into your harness for lead and top-rope climbing.",
                    equipmentNeeded = "Single dynamic rope + climbing harness (threaded through BOTH tie-in points: waist and leg-loop bridge).",
                    steps = listOf(
                        "Measure an arm's span from the rope end (~1.4–1.6 m) and tie a single figure-eight knot.",
                        "Pass the tail through both lower and upper harness tie-in points (parallel to the belay loop — NEVER through the belay loop alone!).",
                        "Retrace the original figure-eight precisely with the tail, keeping strands neatly parallel without crossing.",
                        "Dress and tighten all 4 exiting strands firmly to form a compact, symmetrical knot snug against the harness.",
                    ),
                    verificationChecklist = listOf(
                        "5×2 rule: you clearly count 5 pairs of parallel rope strands.",
                        "Rope passes through both waist belt and leg-loop tie-in points.",
                        "Tail exiting the knot is at least 15–20 cm long (about two fist widths).",
                    ),
                    criticalWarnings = listOf(
                        "Never tie directly into the belay loop — it is designed for the belay carabiner, not the rope.",
                        "Do not leave an oversized tie-in loop (> 10 cm), as it hinders clipping and can snag quickdraws.",
                    ),
                ),
                "knot_hms" to SafetyGuideEn(
                    title = "2. Munter Hitch (UIAA / HMS Knot)",
                    subtitle = "Versatile friction hitch for emergency belaying, lowering, or belaying a second from an anchor.",
                    equipmentNeeded = "Large pear-shaped HMS locking carabiner (screwgate / auto-lock).",
                    steps = listOf(
                        "Clip the HMS carabiner into the belay loop (or anchor master point) with the wide basket facing upward.",
                        "Form two adjacent loops in the rope (like opening a book — one strand to the climber, one brake strand).",
                        "Fold both loops together onto the HMS carabiner and lock the gate immediately.",
                        "Test function: pulling the rope flips the hitch cleanly across the carabiner basket with smooth braking.",
                    ),
                    verificationChecklist = listOf(
                        "Brake strand runs along the spine side OPPOSITE the gate (so rope friction never unscrews the sleeve).",
                        "Carabiner has a wide HMS pear profile allowing the hitch to flip freely.",
                        "Carabiner gate is fully closed and locked.",
                    ),
                    criticalWarnings = listOf(
                        "The Munter hitch twists rope during lowering — keep the brake hand parallel to the incoming strand.",
                        "Never let go of the brake strand!",
                    ),
                ),
                "knot_clove" to SafetyGuideEn(
                    title = "3. Clove Hitch (Anchor Self-Belay)",
                    subtitle = "Fast adjustable hitch to secure yourself directly to an anchor without unclipping.",
                    equipmentNeeded = "Locking HMS or oval carabiner clipped into a solid anchor point.",
                    steps = listOf(
                        "Make a first loop on the rope (working strand on top) and clip it into the carabiner.",
                        "Make a second identically twisted loop right beside it and clip over the carabiner so the cross-strand is pinched.",
                        "Weight the climber-side strand firmly and lock the carabiner gate.",
                        "To adjust length: loosen the spine without opening the gate, feed rope through, and re-tighten.",
                    ),
                    verificationChecklist = listOf(
                        "Both loops clamp the crossing strand tightly with zero slipping under load.",
                        "Carabiner is locked and loaded along its major axis.",
                    ),
                    criticalWarnings = listOf(
                        "An unloaded clove hitch can loosen — always cinch it tight and lock the gate.",
                    ),
                ),
                "knot_prusik" to SafetyGuideEn(
                    title = "4. Friction Hitch (Prusik / Machard) for Rappelling",
                    subtitle = "Your third-hand backup during rappels — locks automatically if you lose control.",
                    equipmentNeeded = "5–6 mm polyamide/aramid accessory cord loop + locking carabiner clipped to belay loop.",
                    steps = listOf(
                        "Extend your rappel device (tube/ATC) on a sling with a locking carabiner above your belay loop.",
                        "Below the device, wrap the cord loop tightly 4–5 times around both rappel strands (French Prusik / Machard).",
                        "Clip both ends of the cord loop with a locking carabiner to your harness belay loop.",
                        "Before unclipping your anchor tether, weight the system and verify the released hitch grabs immediately!",
                    ),
                    verificationChecklist = listOf(
                        "Extended friction hitch cannot reach or jam into the rappel device.",
                        "Stopper knots are tied in both ends of the rappel rope.",
                    ),
                    criticalWarnings = listOf(
                        "Slide the hitch gently by hand while descending — NEVER squeeze it tightly in panic; simply let go to lock it.",
                    ),
                ),
            ),
        ),
        "sec_belay" to SafetyTopicEn(
            title = "Belaying & Rope Management Guide",
            group = "Belaying",
            summary = "Complete reference covering partner checks, top-rope and lead belaying, and cleaning anchors safely.",
            referenceStandard = "Reference material based on PZA / UIAA standards",
            guides = mapOf(
                "belay_partner_check" to SafetyGuideEn(
                    title = "1. Partner Check Before Every Climb",
                    subtitle = "Hands-on visual and tactile inspection eliminating 90% of human-error accidents.",
                    equipmentNeeded = "Complete climber and belayer setup ready at the base of the route.",
                    steps = listOf(
                        "Both harnesses: verify buckles are properly doubled back (if non-auto) and waist belt sits snug above hip bones.",
                        "Climber's knot: physically trace the figure-eight — check both tie-in points, 5×2 strands, and 15+ cm tail.",
                        "Belay device: verify the rope runs through device and HMS carabiner per manufacturer diagram, with gate locked.",
                        "Rope end: confirm a stopper knot is tied in the free end inside the rope tarp to prevent dropping the climber.",
                    ),
                    verificationChecklist = listOf(
                        "Both partners confirm aloud: “On belay?” → “Belay on!” → “Climbing” → “Climb on.”",
                        "Climber carries enough quickdraws for the full route plus anchor-cleaning gear.",
                    ),
                    criticalWarnings = listOf(
                        "Complacency kills experienced climbers too — run a full Partner Check even on familiar indoor walls!",
                    ),
                ),
                "belay_lead" to SafetyGuideEn(
                    title = "2. Lead Belaying & Brake Hand Control",
                    subtitle = "Feeding and taking slack smoothly (PBUS method) without ever letting go of the brake strand.",
                    equipmentNeeded = "Tube or assisted-braking device + locking HMS carabiner + helmet (and belay glasses/gloves outdoors).",
                    steps = listOf(
                        "Spot the climber until the first quickdraw is clipped, guiding them toward safe flat ground if they fall.",
                        "After bolts 1–2, stand 1–2 m from the wall with a gentle smile of slack (avoid excessive loose loops).",
                        "Feed slack smoothly during clips without ever releasing the brake strand (keep fingers wrapped in a closed grip).",
                        "On falls above bolt 3, take a controlled soft step/hop toward the wall for a dynamic catch — only if no ledge lies below!",
                    ),
                    verificationChecklist = listOf(
                        "Thumb and fingers of the brake hand stay closed around the brake strand 100% of the time.",
                        "Belayer stands clear of rockfall lines and directly beneath the climber.",
                    ),
                    criticalWarnings = listOf(
                        "For large weight differences (> 15–20 kg lighter belayer), use grounding or a friction resistor (e.g., Edelrid Ohm).",
                        "Never feed ground-touching slack while the leader clips bolts 1 or 2!",
                    ),
                ),
                "belay_toprope" to SafetyGuideEn(
                    title = "3. Top-Rope Belaying & Standard Commands",
                    subtitle = "Taking slack with Pull–Brake–Under–Slide (PBUS) and lowering smoothly after the climb.",
                    equipmentNeeded = "Rope running through two independent anchor points / locking top-rope carabiners.",
                    steps = listOf(
                        "Take up all slack before starting (“Take!”) and keep light tension over the first 3–4 m (dynamic rope stretch!).",
                        "Use the 4-step PBUS cycle: 1) Pull climber strand and raise brake hand → 2) Brake down → 3) Slide lower hand under brake hand → 4) Slide brake hand back up without opening fingers.",
                        "When the climber reaches the anchor and calls “Take!”, take all slack, lock the device, and confirm “Got you / Sit!”.",
                        "Lower using both hands on the brake strand below the device at a steady pace, watching for the stopper knot.",
                    ),
                    verificationChecklist = listOf(
                        "Use clear, unmistakable climbing commands (avoid vague words like “OK” or “Good” in wind).",
                        "Top-rope never runs directly through nylon slings or cord (friction melts polyamide in seconds!).",
                    ),
                    criticalWarnings = listOf(
                        "Never build a top-rope solely on a single unredundant bolt or bare soft textile sling!",
                    ),
                ),
                "belay_lower_clean" to SafetyGuideEn(
                    title = "4. Cleaning & Threading an Anchor (Lowering Ring)",
                    subtitle = "Transitioning from lead to lowering through a permanent steel ring without ever going off belay.",
                    equipmentNeeded = "Certified dynamic lanyard / personal anchor system (PAS) with locking carabiner + spare locking carabiner.",
                    steps = listOf(
                        "Clip your personal tether into an anchor bolt, lock the gate, call “Direct / Off belay?”, and weight it to confirm.",
                        "Ask for ~2 m of slack, pull a doubled loop (bight) of rope through the smooth steel lowering ring.",
                        "Tie a figure-eight on a bight, clip it with a locking carabiner to your harness belay loop, and lock the gate.",
                        "Untie your original tie-in knot and pull the free end out of the ring — you are now closed through the anchor! Call “Take!”, test the rope weight, then remove your tether and lower.",
                    ),
                    verificationChecklist = listOf(
                        "At no moment are you disconnected from both your tether and the closed rope system!",
                        "Rope runs through a wide smooth steel ring/chain, never through thin sharp bolt hangers.",
                    ),
                    criticalWarnings = listOf(
                        "Before unclipping your tether, ALWAYS have the belayer take all slack (“Take!”) and physically sit back into the harness to verify the system holds your weight!",
                    ),
                ),
            ),
        ),
    )

    private val demoEntriesById: Map<String, DemoEntryEn> = mapOf(
        "e1" to DemoEntryEn(
            dateLabel = "2 days ago",
            formation = "Slight overhang & pocketed slab · Limestone",
            lengthOrMoves = "19 m · 8 bolts + anchor",
            conditions = "9°C · Great autumn friction, dry rock",
            perceivedFeel = "Spot-on for VI.3 (technical footwork)",
            betaNotes = "Deep left-leg drop-knee before bolt 5 on a polished foothold and quick pop to a two-finger pocket. Good jug rest after bolt 6.",
        ),
        "e2" to DemoEntryEn(
            dateLabel = "5 days ago",
            formation = "Overhanging arête with dynamic finish · Sandstone",
            lengthOrMoves = "7 moves · 4.2 m high (2 crash pads)",
            conditions = "7°C · Crisp air, ideal sloper friction",
            perceivedFeel = "Comfortable once heel is dialed",
            betaNotes = "Sit start (SDS) off an undercling; high right heel lets you reach the lip edge statically before throwing to the top sloper.",
        ),
        "e3" to DemoEntryEn(
            dateLabel = "1 week ago",
            formation = "Corner arête & vertical slab · Limestone",
            lengthOrMoves = "22 m · 9 bolts",
            conditions = "13°C · Light breeze, route in shade",
            perceivedFeel = "Soft with good footwork",
            betaNotes = "Clean on-sight line — key was staying calm at bolt 4 and trusting smeared feet on the left face.",
        ),
        "e4" to DemoEntryEn(
            dateLabel = "2 weeks ago",
            formation = "Corner dihedral with finger crack · Granite",
            lengthOrMoves = "20 m · 7 rings",
            conditions = "10°C · Coarse granite, slight dampness at base",
            perceivedFeel = "Stiff and sustained for VI.1+",
            betaNotes = "Hand jams in the middle section and wide stemming save forearms for the headwall slab.",
        ),
        "e5" to DemoEntryEn(
            dateLabel = "2 weeks ago",
            formation = "Coordination slab + volumes · Indoor panel",
            lengthOrMoves = "9 moves · slab angle",
            conditions = "Air-conditioned gym · Fresh hold set",
            perceivedFeel = "Pure technical balance, zero power",
            betaNotes = "Step onto the big volume and transfer weight slowly onto the left toe before rocking up to the top.",
            coordinatesLabel = "Indoor gym · Rzeszów",
        ),
        "e6" to DemoEntryEn(
            dateLabel = "3 weeks ago",
            formation = "Exposed pillar · Limestone",
            lengthOrMoves = "26 m · 10 bolts",
            conditions = "15°C · Sunny, slightly slick lower footholds",
            perceivedFeel = "True to grade, awesome top exposure",
            betaNotes = "Missed the hidden sidepull right of bolt 7 on try one; cruised it cleanly with reserve on try three.",
        ),
    )

    private val demoProjectsById: Map<String, DemoProjectEn> = mapOf(
        "p1" to DemoProjectEn(
            highPointLabel = "Fell throwing past bolt 8 to final jug",
            cruxNote = "High heel hook above bolt 6 and long left-hand cross into a pocket.",
            betaNotes = "Cruise smoothly to bolt 5. Shake both arms for 30 s on the lip ledge. Set left heel high on the smooth blob — do not adjust in the pocket!",
            gearAndConditionsNote = "11 quickdraws (2 alpine draws under the roof) · 60 m rope min. · shade after 15:30 below 14°C.",
            historyNotes = mapOf(
                "p1_h3" to "Linked bottom through the crux to bolt 8! Ran out of skin on the exit throw.",
                "p1_h2" to "Found higher left-heel beta above bolt 6 — crux feels repeatable.",
                "p1_h1" to "First bolt-hanging recon and clean climbing up to bolt 5 under the roof.",
            ),
        ),
        "p2" to DemoProjectEn(
            highPointLabel = "Held roof pinch (move 5), missed exit to lip",
            cruxNote = "Controlling the small crimp exiting the roof without cutting feet.",
            betaNotes = "Keep the right toe hook under the roof one move longer than feels natural — stops feet from cutting on the crimp.",
            gearAndConditionsNote = "Min. 2 large crash pads + spotter on lip exit · stick brush for top sloper · low humidity only.",
            historyNotes = mapOf(
                "p2_h2" to "Linked sit start to middle pinch (5 of 8 moves). Next session: link move 4 to top.",
                "p2_h1" to "Unlocked first 3 sit-start moves and isolated top holds.",
            ),
        ),
        "p3" to DemoProjectEn(
            highPointLabel = "5 of 12 protection points (pitch 1 clean + slab entry)",
            cruxNote = "Delicate balance smearing on smooth alpine granite.",
            betaNotes = "Treat pitch 1 (V+) as warm-up. Keep heels low on the crux slab for maximum rubber surface.",
            gearAndConditionsNote = "Cams 0.3–2 + nuts, 12 alpine draws, twin 60 m ropes, helmet mandatory · dawn start before afternoon storms.",
            historyNotes = mapOf(
                "p3_h1" to "Late-season alpine recon — bailed from point 5 due to sudden rain.",
            ),
        ),
        "p4" to DemoProjectEn(
            highPointLabel = "Touched finishing hold (9 of 10 moves linked)",
            cruxNote = "Shifting weight onto left hip before crossing to final sloper.",
            betaNotes = "Avoid lifting the right foot early on move 8 — inside flag stabilizes torso rotation.",
            gearAndConditionsNote = "Stiff shoes with solid heel cup · liquid chalk + fresh skin early in session.",
            historyNotes = mapOf(
                "p4_h2" to "Half a second shy of holding move 10 with both hands — ready to send.",
                "p4_h1" to "Set circuit on spray wall and linked the opening 7 moves.",
            ),
        ),
    )

    fun localizeSkill(skill: SkillItem, isEn: Boolean): SkillItem {
        if (!isEn) return skill
        val tr = skillsById[skill.id] ?: return skill
        return skill.copy(
            categoryLabel = tr.categoryLabel,
            title = tr.title,
            shortSummary = tr.shortSummary,
            biomechanicsDetail = tr.biomechanicsDetail,
            stepByStepExecution = tr.stepByStepExecution,
            whenToUse = tr.whenToUse,
            commonMistakes = tr.commonMistakes,
            trainingDrills = tr.trainingDrills,
            masteryBenchmark = tr.masteryBenchmark,
        )
    }

    fun localizeSafetyTopic(topic: SafetyTopic, isEn: Boolean): SafetyTopic {
        if (!isEn) return topic
        val tr = safetyTopicsById[topic.id] ?: return topic
        return topic.copy(
            title = tr.title,
            group = tr.group,
            summary = tr.summary,
            referenceStandard = tr.referenceStandard,
            guides = topic.guides.map { guide ->
                val gTr = tr.guides[guide.id] ?: return@map guide
                guide.copy(
                    title = gTr.title,
                    subtitle = gTr.subtitle,
                    equipmentNeeded = gTr.equipmentNeeded,
                    steps = gTr.steps,
                    verificationChecklist = gTr.verificationChecklist,
                    criticalWarnings = gTr.criticalWarnings,
                )
            },
        )
    }

    fun localizeEntry(entry: ClimbEntry, isEn: Boolean): ClimbEntry {
        if (!isEn) return entry
        val tr = demoEntriesById[entry.id] ?: return entry
        return entry.copy(
            dateLabel = tr.dateLabel,
            formation = tr.formation,
            lengthOrMoves = tr.lengthOrMoves,
            conditions = tr.conditions,
            perceivedFeel = tr.perceivedFeel,
            betaNotes = tr.betaNotes,
            coordinatesLabel = tr.coordinatesLabel ?: entry.coordinatesLabel,
        )
    }

    fun localizeProject(project: ProjectRoute, isEn: Boolean): ProjectRoute {
        if (!isEn) return project
        val tr = demoProjectsById[project.id] ?: return project
        return project.copy(
            highPointLabel = tr.highPointLabel,
            cruxNote = tr.cruxNote,
            betaNotes = tr.betaNotes,
            gearAndConditionsNote = tr.gearAndConditionsNote,
            history = project.history.map { log ->
                val note = tr.historyNotes[log.id] ?: log.note
                log.copy(note = note)
            },
        )
    }

    fun localizeRockType(rockType: String, isEn: Boolean): String {
        if (!isEn) return rockType
        return when (rockType.trim().lowercase()) {
            "wapień" -> "Limestone"
            "granit" -> "Granite"
            "piaskowiec" -> "Sandstone"
            "panel" -> "Indoor wall"
            "zlepieńce", "zlepieniec" -> "Conglomerate"
            "bazalt" -> "Basalt"
            "gnejs" -> "Gneiss"
            else -> rockType
        }
    }
}
