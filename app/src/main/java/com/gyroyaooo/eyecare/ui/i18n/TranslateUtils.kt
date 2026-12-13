package com.gyroyaooo.eyecare.ui.i18n

import com.gyroyaooo.eyecare.data.HabitRiskLevel

fun translateRiskLevel(level: HabitRiskLevel, strings: AppStrings): String = when (level) {
    HabitRiskLevel.LOW -> strings.riskLow
    HabitRiskLevel.MEDIUM -> strings.riskMedium
    HabitRiskLevel.HIGH -> strings.riskHigh
}

fun translateCategoryShort(category: String, strings: AppStrings): String = when (category) {
    "Night Use" -> strings.planCatNight
    "Viewing Habits" -> strings.planCatViewing
    "Discomfort" -> strings.planCatDiscomfort
    "Display Setup" -> strings.planCatDisplay
    else -> category
}

fun translateDimension(dimension: String, strings: AppStrings): String = when (dimension) {
    "Night-time Use" -> strings.planDimNight
    "Prolonged & Close Viewing" -> strings.planDimViewing
    "Self-reported Discomfort" -> strings.planDimDiscomfort
    "Display & Lighting Comfort" -> strings.planDimDisplay
    "nightUsage" -> strings.planDimNight
    "prolongedSession" -> strings.planDimViewing
    "discomfort" -> strings.planDimDiscomfort
    "environment" -> strings.planDimDisplay
    else -> dimension
}

private val taskTranslationMap: Map<String, String> = mapOf(
    // Night-time Use - Level 1
    "Enable night mode 1 hour before bed" to "taskNightL1_1",
    "Reduce screen brightness below 30% at night" to "taskNightL1_2",
    "Use warm tone color filter after sunset" to "taskNightL1_3",
    "Avoid using phone in complete darkness" to "taskNightL1_4",
    "Set auto dark mode schedule 8PM-7AM" to "taskNightL1_5",
    // Night-time Use - Level 2
    "No screen for 30 min before sleep" to "taskNightL2_1",
    "Use grayscale mode after 9 PM" to "taskNightL2_2",
    "Switch to audio-only entertainment at night" to "taskNightL2_3",
    "Keep phone outside bedroom overnight" to "taskNightL2_4",
    "Measure and log nighttime screen hours" to "taskNightL2_5",
    // Prolonged & Close Viewing - Level 1
    "Follow 20-20-20 rule every 20 min" to "taskProlongedL1_1",
    "Blink consciously every 5 min while reading" to "taskProlongedL1_2",
    "Take a 2-min micro-break every hour" to "taskProlongedL1_3",
    "Adjust font size for comfortable reading" to "taskProlongedL1_4",
    "Hold screen at least 40cm from eyes" to "taskProlongedL1_5",
    // Prolonged & Close Viewing - Level 2
    "Complete a 5-min eye relaxation exercise" to "taskProlongedL2_1",
    "Try a full 30-min screen-free break" to "taskProlongedL2_2",
    "Read a physical book instead of screen for 30 min" to "taskProlongedL2_3",
    "Use text-to-speech for long articles" to "taskProlongedL2_4",
    "Track and limit continuous reading to 45 min blocks" to "taskProlongedL2_5",
    // Self-reported Discomfort - Level 1
    "Practice conscious blinking for 1 minute" to "taskDiscomfortL1_1",
    "Close eyes and rest for 2 minutes" to "taskDiscomfortL1_2",
    "Use warm compress on eyes for 3 minutes" to "taskDiscomfortL1_3",
    "Adjust screen position to reduce glare" to "taskDiscomfortL1_4",
    "Take a 5-minute screen-free break" to "taskDiscomfortL1_5",
    // Self-reported Discomfort - Level 2
    "Complete a full eye-relaxation routine (5 min)" to "taskDiscomfortL2_1",
    "Monitor discomfort triggers throughout the day" to "taskDiscomfortL2_2",
    "Do near-far focus shift exercise (3 min)" to "taskDiscomfortL2_3",
    "Document any screen-related discomfort today" to "taskDiscomfortL2_4",
    "Try a full 15-minute screen-free rest period" to "taskDiscomfortL2_5",
    // Display & Lighting Comfort - Level 1
    "Match screen brightness to ambient light" to "taskDisplayL1_1",
    "Clean your screen surface for clarity" to "taskDisplayL1_2",
    "Adjust text size for comfortable reading" to "taskDisplayL1_3",
    "Use landscape mode for wider text layout" to "taskDisplayL1_4",
    "Position screen to avoid glare and reflections" to "taskDisplayL1_5",
    // Display & Lighting Comfort - Level 2
    "Calibrate display color temperature to 6500K" to "taskDisplayL2_1",
    "Use a matte screen protector to reduce glare" to "taskDisplayL2_2",
    "Set up ergonomic desk lighting for screen work" to "taskDisplayL2_3",
    "Switch to dark mode for all supported apps" to "taskDisplayL2_4",
    "Take a photo of your setup and check for glare sources" to "taskDisplayL2_5",
    // Fallback
    "Practice the 20-20-20 rule today" to "taskFallback"
)

fun translateTaskDescription(english: String, strings: AppStrings): String {
    val key = taskTranslationMap[english] ?: return english
    return getStringByKey(key, strings)
}

private fun getStringByKey(key: String, strings: AppStrings): String = when (key) {
    // Task keys
    "taskNightL1_1" -> strings.taskNightL1_1
    "taskNightL1_2" -> strings.taskNightL1_2
    "taskNightL1_3" -> strings.taskNightL1_3
    "taskNightL1_4" -> strings.taskNightL1_4
    "taskNightL1_5" -> strings.taskNightL1_5
    "taskNightL2_1" -> strings.taskNightL2_1
    "taskNightL2_2" -> strings.taskNightL2_2
    "taskNightL2_3" -> strings.taskNightL2_3
    "taskNightL2_4" -> strings.taskNightL2_4
    "taskNightL2_5" -> strings.taskNightL2_5
    "taskProlongedL1_1" -> strings.taskProlongedL1_1
    "taskProlongedL1_2" -> strings.taskProlongedL1_2
    "taskProlongedL1_3" -> strings.taskProlongedL1_3
    "taskProlongedL1_4" -> strings.taskProlongedL1_4
    "taskProlongedL1_5" -> strings.taskProlongedL1_5
    "taskProlongedL2_1" -> strings.taskProlongedL2_1
    "taskProlongedL2_2" -> strings.taskProlongedL2_2
    "taskProlongedL2_3" -> strings.taskProlongedL2_3
    "taskProlongedL2_4" -> strings.taskProlongedL2_4
    "taskProlongedL2_5" -> strings.taskProlongedL2_5
    "taskDiscomfortL1_1" -> strings.taskDiscomfortL1_1
    "taskDiscomfortL1_2" -> strings.taskDiscomfortL1_2
    "taskDiscomfortL1_3" -> strings.taskDiscomfortL1_3
    "taskDiscomfortL1_4" -> strings.taskDiscomfortL1_4
    "taskDiscomfortL1_5" -> strings.taskDiscomfortL1_5
    "taskDiscomfortL2_1" -> strings.taskDiscomfortL2_1
    "taskDiscomfortL2_2" -> strings.taskDiscomfortL2_2
    "taskDiscomfortL2_3" -> strings.taskDiscomfortL2_3
    "taskDiscomfortL2_4" -> strings.taskDiscomfortL2_4
    "taskDiscomfortL2_5" -> strings.taskDiscomfortL2_5
    "taskDisplayL1_1" -> strings.taskDisplayL1_1
    "taskDisplayL1_2" -> strings.taskDisplayL1_2
    "taskDisplayL1_3" -> strings.taskDisplayL1_3
    "taskDisplayL1_4" -> strings.taskDisplayL1_4
    "taskDisplayL1_5" -> strings.taskDisplayL1_5
    "taskDisplayL2_1" -> strings.taskDisplayL2_1
    "taskDisplayL2_2" -> strings.taskDisplayL2_2
    "taskDisplayL2_3" -> strings.taskDisplayL2_3
    "taskDisplayL2_4" -> strings.taskDisplayL2_4
    "taskDisplayL2_5" -> strings.taskDisplayL2_5
    "taskFallback" -> strings.taskFallback
    // Plan rec title & desc
    "planRec1Title" -> strings.planRec1Title
    "planRec1Desc" -> strings.planRec1Desc
    "planRec2Title" -> strings.planRec2Title
    "planRec2Desc" -> strings.planRec2Desc
    "planRec3Title" -> strings.planRec3Title
    "planRec3Desc" -> strings.planRec3Desc
    "planRec4Title" -> strings.planRec4Title
    "planRec4Desc" -> strings.planRec4Desc
    "planRec5Title" -> strings.planRec5Title
    "planRec5Desc" -> strings.planRec5Desc
    "planRec6Title" -> strings.planRec6Title
    "planRec6Desc" -> strings.planRec6Desc
    "planRec7Title" -> strings.planRec7Title
    "planRec7Desc" -> strings.planRec7Desc
    "planRec8Title" -> strings.planRec8Title
    "planRec8Desc" -> strings.planRec8Desc
    // Plan rec full content
    "planRec1Full" -> strings.planRec1Full
    "planRec2Full" -> strings.planRec2Full
    "planRec3Full" -> strings.planRec3Full
    "planRec4Full" -> strings.planRec4Full
    "planRec5Full" -> strings.planRec5Full
    "planRec6Full" -> strings.planRec6Full
    "planRec7Full" -> strings.planRec7Full
    "planRec8Full" -> strings.planRec8Full
    // Plan article title, desc, full
    "planArticle1Title" -> strings.planArticle1Title
    "planArticle1Desc" -> strings.planArticle1Desc
    "planArticle1Full" -> strings.planArticle1Full
    "planArticle2Title" -> strings.planArticle2Title
    "planArticle2Desc" -> strings.planArticle2Desc
    "planArticle2Full" -> strings.planArticle2Full
    "planArticle3Title" -> strings.planArticle3Title
    "planArticle3Desc" -> strings.planArticle3Desc
    "planArticle3Full" -> strings.planArticle3Full
    "planArticle4Title" -> strings.planArticle4Title
    "planArticle4Desc" -> strings.planArticle4Desc
    "planArticle4Full" -> strings.planArticle4Full
    // Assessment recommendations
    "recNightHigh" -> strings.recNightHigh
    "recNightMedium" -> strings.recNightMedium
    "recNightLow" -> strings.recNightLow
    "recProlongedHigh" -> strings.recProlongedHigh
    "recProlongedMedium" -> strings.recProlongedMedium
    "recProlongedLow" -> strings.recProlongedLow
    "recDiscomfortHigh" -> strings.recDiscomfortHigh
    "recDiscomfortMedium" -> strings.recDiscomfortMedium
    "recDiscomfortLow" -> strings.recDiscomfortLow
    "recDisplayHigh" -> strings.recDisplayHigh
    "recDisplayMedium" -> strings.recDisplayMedium
    "recDisplayLow" -> strings.recDisplayLow
    "recGenericLow" -> strings.recGenericLow
    "recGenericMedium" -> strings.recGenericMedium
    "recGenericHigh" -> strings.recGenericHigh
    // Assessment conclusions
    "conclusionLow" -> strings.conclusionLow
    "conclusionMedium" -> strings.conclusionMedium
    "conclusionHigh" -> strings.conclusionHigh
    "planDefaultConclusion" -> strings.planDefaultConclusion
    // Assessment questions
    "assessmentQuestion1" -> strings.assessmentQuestion1
    "assessmentQuestion2" -> strings.assessmentQuestion2
    "assessmentQuestion3" -> strings.assessmentQuestion3
    "assessmentQuestion4" -> strings.assessmentQuestion4
    "assessmentQuestion5" -> strings.assessmentQuestion5
    "assessmentQuestion6" -> strings.assessmentQuestion6
    // Assessment Q1 options
    "assessmentQ1Opt1" -> strings.assessmentQ1Opt1
    "assessmentQ1Opt2" -> strings.assessmentQ1Opt2
    "assessmentQ1Opt3" -> strings.assessmentQ1Opt3
    "assessmentQ1Opt4" -> strings.assessmentQ1Opt4
    // Assessment Q2 options
    "assessmentQ2Opt1" -> strings.assessmentQ2Opt1
    "assessmentQ2Opt2" -> strings.assessmentQ2Opt2
    "assessmentQ2Opt3" -> strings.assessmentQ2Opt3
    "assessmentQ2Opt4" -> strings.assessmentQ2Opt4
    // Assessment Q3 options
    "assessmentQ3Opt1" -> strings.assessmentQ3Opt1
    "assessmentQ3Opt2" -> strings.assessmentQ3Opt2
    "assessmentQ3Opt3" -> strings.assessmentQ3Opt3
    "assessmentQ3Opt4" -> strings.assessmentQ3Opt4
    // Assessment Q4 options
    "assessmentQ4Opt1" -> strings.assessmentQ4Opt1
    "assessmentQ4Opt2" -> strings.assessmentQ4Opt2
    "assessmentQ4Opt3" -> strings.assessmentQ4Opt3
    "assessmentQ4Opt4" -> strings.assessmentQ4Opt4
    // Assessment Q5 options
    "assessmentQ5Opt1" -> strings.assessmentQ5Opt1
    "assessmentQ5Opt2" -> strings.assessmentQ5Opt2
    "assessmentQ5Opt3" -> strings.assessmentQ5Opt3
    "assessmentQ5Opt4" -> strings.assessmentQ5Opt4
    // Assessment Q6 options
    "assessmentQ6Opt1" -> strings.assessmentQ6Opt1
    "assessmentQ6Opt2" -> strings.assessmentQ6Opt2
    "assessmentQ6Opt3" -> strings.assessmentQ6Opt3
    "assessmentQ6Opt4" -> strings.assessmentQ6Opt4
    else -> key
}

private val recTitleTranslationMap: Map<String, String> = mapOf(
    "Night Mode Essential" to "planRec8Title",
    "Adjust Screen Settings" to "planRec3Title",
    "Follow the 20-20-20 Rule" to "planRec1Title",
    "Maintain Proper Distance" to "planRec4Title",
    "Blink More Often" to "planRec2Title",
    "Use Artificial Tears" to "planRec5Title",
    "Optimize Room Lighting" to "planRec6Title",
    "Take Regular Breaks" to "planRec7Title"
)

private val recDescTranslationMap: Map<String, String> = mapOf(
    "Enable night mode or blue light filter on all devices after sunset." to "planRec8Desc",
    "Reduce blue light, lower brightness, and increase text size." to "planRec3Desc",
    "Every 20 minutes, look at something 20 feet away for 20 seconds." to "planRec1Desc",
    "Keep your screen at arm's length, about 40-75 cm from your eyes." to "planRec4Desc",
    "Consciously blink every few seconds to keep your eyes lubricated." to "planRec2Desc",
    "Use preservative-free eye drops if you experience dryness." to "planRec5Desc",
    "Avoid screen glare from windows and overhead lights." to "planRec6Desc",
    "Stand up and walk away from screens for at least 5 minutes every hour." to "planRec7Desc"
)

private val articleTitleTranslationMap: Map<String, String> = mapOf(
    "Understanding Digital Eye Strain" to "planArticle1Title",
    "The Science of Blue Light" to "planArticle2Title",
    "Building Healthy Screen Habits" to "planArticle3Title",
    "Nutrition for Eye Health" to "planArticle4Title"
)

private val articleDescTranslationMap: Map<String, String> = mapOf(
    "Learn what causes eye strain and how to prevent it." to "planArticle1Desc",
    "How blue light affects your sleep and eye health." to "planArticle2Desc",
    "Practical tips for reducing screen-related eye strain." to "planArticle3Desc",
    "Foods that support healthy vision." to "planArticle4Desc"
)

private val articleFullTranslationMap: Map<String, String> = mapOf(
    // Recommendation full content (8 items)
    "Blue light from screens suppresses melatonin, the hormone that regulates sleep. Exposure within 1–2 hours of bedtime can delay sleep onset and reduce sleep quality.\n\nSet your devices to automatically enable night mode (Night Shift on iOS, Night Light on Android) at sunset. For stronger protection, install a blue-light filter app and keep screen brightness below 30% in the evening.\n\nStudies show that consistent use of night mode before bed can significantly improve sleep quality and reduce next-day eye fatigue." to "planRec1Full",
    "Fine-tuning your screen settings is one of the easiest ways to reduce daily eye strain. Three adjustments make the biggest difference:\n\n• Brightness: Match screen brightness to ambient light — never brighter than your surroundings.\n• Text size: Increase font size so you can read comfortably without squinting or leaning in.\n• Color temperature: Use warmer tones (lower color temperature) in the evening to reduce blue light exposure.\n\nThese small changes, applied consistently across all your devices, can reduce eye fatigue by up to 40% during prolonged screen sessions." to "planRec2Full",
    "The 20-20-20 rule is one of the most effective and widely recommended practices for preventing digital eye strain. When you stare at a screen, your eyes' focusing muscles remain locked in one position, leading to fatigue and discomfort.\n\nEvery 20 minutes, pause and look at an object at least 20 feet (6 meters) away for 20 seconds. This allows your ciliary muscles to relax and your blink rate to recover.\n\nSet a repeating timer or use the built-in EyeCare break reminders. After a full day of following this rule, most people report noticeably less eye fatigue and fewer headaches." to "planRec3Full",
    "Viewing distance directly affects how hard your eyes must work. Holding a phone too close forces your eyes to converge and accommodate more strongly, which can lead to eye strain, headaches, and in children, may contribute to myopia progression.\n\nThe ideal distance for phones is 40–75 cm (16–30 inches) — roughly arm's length. For desktop monitors, aim for 50–100 cm (20–40 inches).\n\nIf you find yourself leaning in, increase your font size. Position screens slightly below eye level (about 15–20 degrees) to reduce strain on both your eyes and neck." to "planRec4Full",
    "People blink about 15–20 times per minute under normal conditions, but during screen use, the blink rate drops to as low as 5–7 times per minute. This leads to tear film instability, dry spots on the cornea, and that gritty, tired feeling in your eyes.\n\nPractice the 'blink break': every 5 minutes, blink slowly and deliberately 10 times. Each blink should be a full closure — upper lid meeting lower lid — to spread tears evenly across the eye surface.\n\nConscious blinking is a free, instant, and surprisingly effective way to combat screen-related dry eye symptoms." to "planRec5Full",
    "Artificial tears supplement your natural tear film and provide immediate relief from dry, irritated eyes caused by prolonged screen use. However, choosing the right type is important.\n\n• Preservative-free: Best for frequent use (more than 4 times daily). Preservatives in multi-dose bottles can irritate the eye with repeated use.\n• Lipid-based drops: Helpful if your tears evaporate too quickly.\n• Avoid redness-relief drops: These constrict blood vessels but do not treat dryness and can cause rebound redness.\n\nApply drops before your eyes feel uncomfortable — prevention is more effective than treating established dryness." to "planRec6Full",
    "Poor room lighting is a major but often overlooked contributor to eye strain. Glare from windows or bright overhead lights forces your eyes to constantly adapt between bright and dark areas, causing fatigue.\n\n• Position screens perpendicular to windows, never directly in front of or behind them.\n• Use indirect or diffused lighting rather than direct overhead lights.\n• Maintain moderate ambient brightness — the room should be about half as bright as your screen.\n• Consider bias lighting behind monitors to reduce contrast strain.\n\nProper lighting setup can reduce eye strain as much as taking regular breaks." to "planRec7Full",
    "The human eye is not designed for hours of near-focus work. Taking regular breaks gives your focusing muscles a chance to relax and recharges your attention.\n\n• Micro-breaks (every 20 min): 20 seconds — look away, blink, stretch your neck.\n• Short breaks (every hour): 5 minutes — stand up, walk around, look out a window.\n• Long breaks (every 2–3 hours): 15–30 minutes — step outside, get natural light.\n\nResearch shows that workers who take regular short breaks report less eye strain, higher productivity, and fewer musculoskeletal complaints than those who power through long sessions." to "planRec8Full",
    // Knowledge article full content (4 items)
    "Digital eye strain (DES), also known as computer vision syndrome, affects an estimated 50–90% of people who use digital devices regularly. It is not a single condition but a collection of symptoms caused by prolonged screen use.\n\nCommon symptoms include dry or watery eyes, blurred vision, difficulty focusing, headaches, and neck or shoulder pain. These arise from a combination of factors: reduced blinking, sustained near-focus muscle effort, glare and reflections, poor posture, and exposure to blue light.\n\nPrevention strategies work best when combined: follow the 20-20-20 rule, maintain proper screen distance, ensure adequate ambient lighting, blink consciously, and take regular breaks. Eye exams are recommended at least annually for regular screen users. DES is preventable — consistent habits are the key." to "planArticle1Full",
    "Blue light is part of the visible light spectrum with short wavelengths (380–500 nm) and high energy. It is emitted naturally by the sun but also by digital screens, LED lighting, and fluorescent bulbs.\n\nDuring daylight hours, blue light is beneficial — it boosts alertness, improves mood, and helps regulate your circadian rhythm. However, excessive evening exposure from screens can suppress melatonin production, making it harder to fall asleep and reducing sleep quality.\n\nWhile blue light from screens does not cause permanent retinal damage at normal exposure levels, it does contribute to digital eye strain and sleep disruption. Practical steps include enabling night mode after sunset, using warm-toned screen settings, and ideally avoiding screens for 30–60 minutes before bed. Blue-light filtering glasses may provide additional comfort but are not a substitute for good screen habits." to "planArticle2Full",
    "Building healthy screen habits does not require drastic lifestyle changes. Small, consistent adjustments are more effective than occasional large efforts.\n\nStart with one or two changes: set a break reminder every 20 minutes, increase your font size by one level, or move your charger away from your bed to discourage late-night scrolling. Once those become automatic, add another habit.\n\nTrack your progress: note how your eyes feel at the end of each day. After a week of consistent breaks, most people notice less evening eye fatigue. After a month, many report fewer headaches and better sleep.\n\nConsistency matters more than perfection. A habit done 80% of the time is far better than one done 100% for a week and then abandoned." to "planArticle3Full",
    "While no food can magically cure eye problems, a well-balanced diet rich in specific nutrients supports long-term eye health and may reduce the risk of age-related vision conditions.\n\n• Lutein and Zeaxanthin: Found in leafy greens (spinach, kale), eggs, and corn. These antioxidants accumulate in the retina and help filter harmful blue light.\n• Omega-3 fatty acids: Found in salmon, sardines, flaxseeds, and walnuts. Omega-3s support the tear film and may reduce dry eye symptoms.\n• Vitamin C: Found in citrus fruits, bell peppers, and strawberries. An antioxidant that supports blood vessels in the eye.\n• Vitamin E: Found in almonds, sunflower seeds, and avocados. Protects eye cells from oxidative damage.\n• Zinc: Found in beans, nuts, and whole grains. Helps vitamin A travel from the liver to the retina to produce melanin, a protective pigment.\n\nStaying well-hydrated is equally important — dehydration can worsen dry eye symptoms. Aim for a colorful plate and adequate water intake daily." to "planArticle4Full"
)

fun translateRecTitle(english: String, strings: AppStrings): String {
    val key = recTitleTranslationMap[english] ?: return english
    return getStringByKey(key, strings)
}

fun translateRecDesc(english: String, strings: AppStrings): String {
    val key = recDescTranslationMap[english] ?: return english
    return getStringByKey(key, strings)
}

fun translateArticleTitle(english: String, strings: AppStrings): String {
    val key = articleTitleTranslationMap[english] ?: return english
    return getStringByKey(key, strings)
}

fun translateArticleDesc(english: String, strings: AppStrings): String {
    val key = articleDescTranslationMap[english] ?: return english
    return getStringByKey(key, strings)
}

fun translateArticleFull(english: String, strings: AppStrings): String {
    val key = articleFullTranslationMap[english] ?: return english
    return getStringByKey(key, strings)
}

private val assessmentRecMap: Map<String, String> = mapOf(
    "Your evening screen use is the top concern. Try reducing screen time 1-2 hours before bed and enable night mode at sunset." to "recNightHigh",
    "Evening screen habits could improve. Consider enabling night mode and reducing brightness before sleep." to "recNightMedium",
    "Your nighttime screen habits look good. Keep using night mode for comfortable evening viewing." to "recNightLow",
    "Long continuous screen sessions are your main concern. Take a viewing break every 20 minutes — look away from the screen for at least 20 seconds." to "recProlongedHigh",
    "Try to break up long screen sessions. Every 20 minutes, look away for at least 20 seconds." to "recProlongedMedium",
    "Your screen-break habits are solid. Keep maintaining regular viewing breaks." to "recProlongedLow",
    "You've reported noticeable discomfort during screen use. Take frequent breaks, blink consciously, and consider consulting a professional if discomfort persists." to "recDiscomfortHigh",
    "Some discomfort reported. Practice conscious blinking and take regular breaks." to "recDiscomfortMedium",
    "Minimal discomfort reported — your current habits are working well." to "recDiscomfortLow",
    "Your display environment may be contributing to viewing fatigue. Match screen brightness to ambient light and reduce glare." to "recDisplayHigh",
    "Optimise your display settings: adjust brightness to match your environment and check for screen glare." to "recDisplayMedium",
    "Your display and lighting setup appears comfortable. Maintain current brightness and ambient-light habits." to "recDisplayLow",
    "Your screen habits look good. Maintain regular breaks and the 20-20-20 rule." to "recGenericLow",
    "Some screen-habit concerns detected. Reduce continuous screen time and take regular breaks." to "recGenericMedium",
    "High screen-use concern. Limit continuous use to 20 minutes and take regular breaks." to "recGenericHigh"
)

private val assessmentConclusionMap: Map<String, String> = mapOf(
    "Your screen-use habits show low strain risk. Maintain your current habits and reassess quarterly to track changes." to "conclusionLow",
    "Your habits show room for improvement. Focus on one change at a time and monitor your progress weekly." to "conclusionMedium",
    "Your screen habits need attention. Prioritize regular breaks and consider reviewing your screen environment." to "conclusionHigh",
    "Keep up your healthy eye habits!" to "planDefaultConclusion"
)

fun translateAssessmentRec(english: String, strings: AppStrings): String {
    val key = assessmentRecMap[english] ?: return english
    return getStringByKey(key, strings)
}

fun translateAssessmentConclusion(english: String, strings: AppStrings): String {
    val key = assessmentConclusionMap[english] ?: return english
    return getStringByKey(key, strings)
}

private val pointReasonMap: Map<String, String> = mapOf(
    "Daily Eye Exercise" to "mockDailyExercise",
    "Weekly Break Report" to "mockWeeklyBreak",
    "Nature Sound Pack" to "mockRedeemedSound"
)

fun translatePointReason(english: String, strings: AppStrings): String = when (english) {
    "Daily Eye Exercise" -> strings.mockDailyExercise
    "Weekly Break Report" -> strings.mockWeeklyBreak
    "Nature Sound Pack" -> strings.mockRedeemedSound
    else -> english
}

fun translateOrderName(english: String, strings: AppStrings): String = when (english) {
    "Premium Monthly" -> strings.mockPremiumMonthly
    "Smart Desk Lamp" -> strings.mockDeskLamp
    "Relaxation Sound Pack" -> strings.mockSoundPack
    "Premium Yearly" -> strings.mockPremiumYearly
    else -> english
}

fun translateOrderItem(english: String, strings: AppStrings): String = when (english) {
    "Premium Monthly Plan" -> strings.mockPremiumMonthlyPlan
    "Smart Desk Lamp" -> strings.mockDeskLamp
    "Custom Sound Pack" -> strings.mockCustomSoundPack
    "Premium Yearly Plan" -> strings.mockPremiumYearlyPlan
    else -> english
}

fun translateOrderStatus(english: String, strings: AppStrings): String = when (english) {
    "Completed" -> strings.orderHistoryDone
    "Pending" -> strings.orderStatusPending
    "Refunded" -> strings.orderStatusRefunded
    "Cancelled" -> strings.orderStatusCancelled
    else -> english
}

fun translatePaymentStatus(english: String, strings: AppStrings): String = when (english) {
    "Paid" -> strings.orderStatusPaid
    "Awaiting payment" -> strings.orderStatusAwaitingPayment
    "Refunded" -> strings.orderStatusRefunded
    "Cancelled" -> strings.orderStatusCancelled
    else -> english
}

// ==================== Report data translations ====================

private val statLabelMap: Map<String, String> = mapOf(
    "Total Screen Time" to "reportStatTotalScreenTime",
    "Timer Breaks" to "reportStatTimerBreaks",
    "Gaze Exercises" to "reportStatGazeExercises",
    "Current Balance" to "reportStatCurrentBalance",
    "Screen Time" to "reportStatScreenTime",
    "Points Earned" to "reportStatPointsEarned",
    "Weekly Screen Time" to "reportStatWeeklyScreenTime",
    "Daily Average" to "reportStatDailyAverage",
    "Active Days" to "reportStatActiveDays",
    "Screen-Time Days" to "reportStatScreenTimeDays"
)

fun translateStatLabel(english: String, strings: AppStrings): String = when (english) {
    "Total Screen Time" -> strings.reportStatTotalScreenTime
    "Timer Breaks" -> strings.reportStatTimerBreaks
    "Gaze Exercises" -> strings.reportStatGazeExercises
    "Current Balance" -> strings.reportStatCurrentBalance
    "Screen Time" -> strings.reportStatScreenTime
    "Points Earned" -> strings.reportStatPointsEarned
    "Weekly Screen Time" -> strings.reportStatWeeklyScreenTime
    "Daily Average" -> strings.reportStatDailyAverage
    "Active Days" -> strings.reportStatActiveDays
    "Screen-Time Days" -> strings.reportStatScreenTimeDays
    else -> english
}

fun translateUnit(english: String, strings: AppStrings): String = when (english) {
    "times" -> strings.reportUnitTimes
    "pts" -> strings.reportUnitPts
    "days" -> strings.reportUnitDays
    "breaks" -> strings.reportUnitBreaks
    else -> english
}

fun translatePeriodTitle(english: String, strings: AppStrings): String = when (english) {
    "Daily Report" -> strings.reportDailyReport
    "Weekly Report" -> strings.reportWeeklyReport
    "Monthly Report" -> strings.reportMonthlyReport
    "Annual Report" -> strings.reportAnnualReport
    else -> english
}

fun translateWeekLabel(english: String, strings: AppStrings): String {
    val regex = Regex("^W(\\d+)$")
    val match = regex.find(english) ?: return english
    return strings.weekLabelFormat.replace("%d", match.groupValues[1])
}

fun translateAchievementProgress(english: String, strings: AppStrings): String {
    val regex = Regex("^(\\d+) / (\\d+) (.+)$")
    val match = regex.find(english) ?: return english
    val suffix = when (match.groupValues[3]) {
        "screen-time days" -> strings.achievementScreenTimeDays
        "break days" -> strings.achievementBreakDays
        "active days" -> strings.achievementActiveDays
        else -> match.groupValues[3]
    }
    return "${match.groupValues[1]} / ${match.groupValues[2]} $suffix"
}

fun translateNoDataLabel(english: String, strings: AppStrings): String = when (english) {
    "No data yet" -> strings.reportNoDataYet
    "Not tracked" -> strings.reportNotTracked
    "Yes" -> strings.reportYes
    "No" -> strings.reportNo
    "--" -> strings.reportNoData
    else -> english
}

fun translateTimelineType(english: String, strings: AppStrings): String = when (english) {
    "Session" -> strings.reportTimelineSession
    "Break" -> strings.reportTimelineBreak
    "Exercise" -> strings.reportTimelineExercise
    "Check-in" -> strings.reportTimelineCheckin
    else -> english
}

fun translateBehaviorAnalysis(english: String, strings: AppStrings): String = when (english) {
    "Start using EyeCare to build screen-habit insights." -> strings.reportBehaviorStartUsing
    "Need more tracked days for meaningful analysis." -> strings.reportBehaviorNeedMoreDays
    "Daily screen time is tracked from your usage data." -> strings.reportBehaviorDailyTracked
    else -> english
}

fun translateReportTip(english: String, strings: AppStrings): String = when (english) {
    "Insufficient data for suggestions." -> strings.reportTipInsufficient
    "Complete your first focus session to start tracking." -> strings.reportTipFirstSession
    "Grant usage access permission to see screen time." -> strings.reportTipGrantAccess
    "This period averages over 5 hours of screen time on tracked days." -> strings.reportTipAvgOver5h
    "Take regular viewing breaks — look away from the screen every 20 minutes." -> strings.reportTipRegularBreaks20
    "Consider reducing screen brightness in the evening for viewing comfort." -> strings.reportTipReduceBrightness
    "Complete at least one timer break each day for better habit tracking." -> strings.reportTipOneBreakDaily
    else -> english
}

fun translateHabitStatus(english: String, strings: AppStrings): String = when (english) {
    "Routine Consistency" -> strings.reportRoutineConsistency
    "No Data" -> strings.reportStatusNoData
    "Consistent" -> strings.reportStatusConsistent
    "Building" -> strings.reportStatusBuilding
    "Getting Started" -> strings.reportStatusGettingStarted
    else -> english
}

fun translateDayName(english: String, strings: AppStrings): String = when (english) {
    "Mon" -> strings.calMon
    "Tue" -> strings.calTue
    "Wed" -> strings.calWed
    "Thu" -> strings.calThu
    "Fri" -> strings.calFri
    "Sat" -> strings.calSat
    "Sun" -> strings.calSun
    else -> english
}

fun translateMonthName(english: String, strings: AppStrings): String = when (english) {
    "Jan" -> strings.yearMonthJan
    "Feb" -> strings.yearMonthFeb
    "Mar" -> strings.yearMonthMar
    "Apr" -> strings.yearMonthApr
    "May" -> strings.yearMonthMay
    "Jun" -> strings.yearMonthJun
    "Jul" -> strings.yearMonthJul
    "Aug" -> strings.yearMonthAug
    "Sep" -> strings.yearMonthSep
    "Oct" -> strings.yearMonthOct
    "Nov" -> strings.yearMonthNov
    "Dec" -> strings.yearMonthDec
    else -> english
}

fun translateAchievementTitle(english: String, strings: AppStrings): String = when (english) {
    "Screen Tracker" -> strings.achScreenTracker
    "Consistent Breaker" -> strings.achConsistentBreak
    "Active Routine" -> strings.achActiveRoutine
    else -> english
}

fun translateAchievementDesc(english: String, strings: AppStrings): String = when (english) {
    "Tracked screen time for 7 consecutive days" -> strings.achScreenTrackerDesc
    "Completed timer breaks for 5 days in a row" -> strings.achConsistentBreakDesc
    "Completed a full 7-day eye care plan" -> strings.achActiveRoutineDesc
    else -> english
}

fun translatePeriodDescription(english: String, strings: AppStrings): String {
    // Day empty: "No eye care data recorded for 2026-07-15."
    val dayEmpty = Regex("^No eye care data recorded for (.+)\\.$")
    dayEmpty.find(english)?.let { match ->
        return strings.reportPeriodDescDayEmpty.replace("{0}", match.groupValues[1])
    }
    // Day normal: "Daily habit activity on 2026-07-15"
    val dayNormal = Regex("^Daily habit activity on (.+)$")
    dayNormal.find(english)?.let { match ->
        return strings.reportPeriodDescDayNormal.replace("{0}", match.groupValues[1])
    }
    // Week empty: "No data recorded for 2026-W29."
    val weekEmpty = Regex("^No data recorded for (.+)\\.$")
    weekEmpty.find(english)?.let { match ->
        return strings.reportPeriodDescWeekEmpty.replace("{0}", match.groupValues[1])
    }
    // Week normal: "Screen time data for 2026-W29."
    val weekNormal = Regex("^Screen time data for (.+)\\.$")
    weekNormal.find(english)?.let { match ->
        return strings.reportPeriodDescWeekNormal.replace("{0}", match.groupValues[1])
    }
    // Month empty: "No data recorded for 2026-07."
    val monthEmpty = Regex("^No data recorded for (.+)\\.$")
    monthEmpty.find(english)?.let { match ->
        return strings.reportPeriodDescMonthEmpty.replace("{0}", match.groupValues[1])
    }
    // Month normal: "15 active days, 10 with screen-time data."
    val monthNormal = Regex("^(\\d+) active days, (\\d+) with screen-time data\\.$")
    monthNormal.find(english)?.let { match ->
        return strings.reportPeriodDescMonthNormal.replace("{0}", match.groupValues[1]).replace("{1}", match.groupValues[2])
    }
    // Year empty: "No data recorded for 2026."
    val yearEmpty = Regex("^No data recorded for (.+)\\.$")
    yearEmpty.find(english)?.let { match ->
        return strings.reportPeriodDescYearEmpty.replace("{0}", match.groupValues[1])
    }
    // Year normal: "2026: 150 active days, 120 with screen-time data."
    val yearNormal = Regex("^(.+): (\\d+) active days, (\\d+) with screen-time data\\.$")
    yearNormal.find(english)?.let { match ->
        return strings.reportPeriodDescYearNormal.replace("{0}", match.groupValues[1]).replace("{1}", match.groupValues[2]).replace("{2}", match.groupValues[3])
    }
    // Year no selection: "No data recorded yet."
    if (english == "No data recorded yet.") return strings.reportPeriodDescYearNoSelection
    return english
}

// ==================== Premium demo data translations ====================

fun translateProductName(english: String, strings: AppStrings): String = when (english) {
    "Premium Blue Light Glasses" -> strings.premiumShopProduct1Name
    "Portable Eye Care Lamp" -> strings.premiumShopProduct2Name
    "Cooling Eye Mask" -> strings.premiumShopProduct3Name
    "Exclusive Eye Care Wallpapers" -> strings.premiumRedeemProduct1Name
    "Custom Reminder Sound Pack" -> strings.premiumRedeemProduct2Name
    "7-Day White Noise Collection" -> strings.premiumRedeemProduct3Name
    "Eye Care E-Handbook" -> strings.premiumRedeemProduct4Name
    else -> english
}

fun translatePlanName(english: String, strings: AppStrings): String = when (english) {
    "Monthly Plan" -> strings.premiumPlanMonthlyName
    "Annual Plan" -> strings.premiumPlanAnnualName
    "Illustrative pricing" -> strings.premiumPlanMonthlyBadge
    "Best Value · Preview" -> strings.premiumPlanAnnualBadge
    else -> english
}

fun translateBenefitLabel(english: String, strings: AppStrings): String = when (english) {
    "Monthly Deep Report" -> strings.premiumBenefitReportLabel
    "Custom Reminders" -> strings.premiumBenefitReminderLabel
    "Advanced Plan" -> strings.premiumBenefitPlanLabel
    "Exclusive Themes" -> strings.premiumBenefitThemeLabel
    else -> english
}

fun translateFaqQuestion(english: String, strings: AppStrings): String = when (english) {
    "What is Premium?" -> strings.premiumFaq1Question
    "Is Premium available now?" -> strings.premiumFaq2Question
    "What would Premium include?" -> strings.premiumFaq3Question
    "How would billing work?" -> strings.premiumFaq4Question
    else -> english
}

fun translateFaqAnswer(english: String, strings: AppStrings): String = when (english) {
    "Premium is a proposed plan that would unlock advanced features including custom plans, deep reports, and exclusive themes." -> strings.premiumFaq1Answer
    "No. Subscription purchase is not available in this prototype. All prices shown are illustrative only." -> strings.premiumFaq2Answer
    "A proposed 14-day custom plan, monthly deep reports, advanced reminders, report export, and custom themes." -> strings.premiumFaq3Answer
    "To be finalised before launch. Purchase functionality is not available in this prototype version." -> strings.premiumFaq4Answer
    else -> english
}

fun translateShopProductDesc(english: String, strings: AppStrings): String = when (english) {
    "High-quality blue light filtering glasses. Titanium alloy frame, only 23g." -> strings.premiumShopProduct1Desc
    "Adjustable LED desk lamp with eye-care mode." -> strings.premiumShopProduct2Desc
    "Medical-grade gel cooling eye mask, reusable." -> strings.premiumShopProduct3Desc
    else -> english
}

fun translateBenefitDesc(english: String, strings: AppStrings): String = when (english) {
    "Detailed charts and trend analysis in your monthly report" -> strings.premiumBenefitReportDesc
    "Personalized reminder schedule based on your routine" -> strings.premiumBenefitReminderDesc
    "Adaptive 14-day habit plan based on assessment" -> strings.premiumBenefitPlanDesc
    "Unlock premium color schemes and visual themes" -> strings.premiumBenefitThemeDesc
    else -> english
}

fun translateRedemptionDesc(english: String, strings: AppStrings): String = when (english) {
    "A curated collection of eye-care-themed wallpapers designed to reduce visual strain." -> strings.productWallpapersDesc
    "Custom reminder sound pack with gentle chimes and nature sounds." -> strings.productSoundPackDesc
    "A collection of white noise tracks to help you focus and relax." -> strings.productWhiteNoiseDesc
    "A comprehensive e-handbook covering eye care tips, exercises, and best practices." -> strings.productHandbookDesc
    else -> english
}

fun translateRedemptionHowToUse(english: String, strings: AppStrings): String = when (english) {
    "Download and apply from the settings menu." -> strings.productWallpapersUse
    "Select your preferred sound from Settings > Sound Picker after redemption." -> strings.productSoundPackUse
    "Access via the Plan screen after redemption. Plays in the background during break sessions." -> strings.productWhiteNoiseUse
    "Read directly in the app. Available offline after first download." -> strings.productHandbookUse
    else -> english
}

// ==================== Report dynamic message translations ====================

fun translateReportMessage(english: String, strings: AppStrings): String {
    // Overall summary messages
    if (english == "Start using EyeCare to build your screen-habit report.") return strings.summaryStartUsing
    if (english == "Start using EyeCare to build screen-habit insights.") return strings.reportBehaviorStartUsing
    if (english == "Need more tracked days for meaningful analysis.") return strings.reportBehaviorNeedMoreDays
    if (english == "Daily screen time is tracked from your usage data.") return strings.reportBehaviorDailyTracked
    if (english == "Keep maintaining your routine.") return strings.reportKeepMaintaining
    if (english == "Some high habit-concern days detected.") return strings.reportSomeHighConcern

    // Habit overview
    if (english == "Complete your first focus session.") return strings.summaryCompleteFirst
    if (english == "Regular breaks tracked") return strings.summaryRegularBreaks
    if (english == "Try to complete daily breaks") return strings.summaryTryComplete
    if (english == "Start tracking to see your score") return strings.summaryStartTracking
    if (english == "Routine Consistency") return strings.reportRoutineConsistency

    // Week summary
    if (english == "No data for this week.") return strings.reportNoDataWeekShort
    if (english == "No night-use data") return strings.reportNoNightData

    // Month summary
    if (english == "No data for this month.") return strings.reportNoDataMonthShort

    // Year summary
    if (english == "No yearly data yet.") return strings.yearNoYearlyData
    if (english == "No data for this day.") return strings.reportNoDataDayShort

    // Insight messages
    if (english == "No data yet. Complete a focus session to start generating insights.") return strings.reportNoDataInsightMsg
    if (english == "Keep completing daily focus sessions to build your report.") return strings.reportKeepCompleting
    if (english == "Take regular breaks using the 20-20-20 rule.") return strings.reportTakeRegularBreaks
    if (english == "No data recorded for this week.") return strings.reportNoDataWeekShort
    if (english == "Complete a focus session each day to build your weekly report.") return strings.reportCompleteSessionDaily
    if (english == "No data recorded for this month.") return strings.reportNoDataMonthShort
    if (english == "Use EyeCare daily to build monthly insights.") return strings.reportUseDailyMonthly
    if (english == "Consistent daily use yields the best monthly insights.") return strings.reportConsistentDaily
    if (english == "Keep tracking daily to build yearly insights.") return strings.reportKeepTrackingYearly
    if (english == "Keep tracking daily for richer yearly insights.") return strings.reportKeepTrackingYearly
    if (english == "Aim for at least one break each day.") return strings.reportAimOneBreak

    // Timeline event types
    if (english == "Session") return strings.reportTimelineSession
    if (english == "Break") return strings.reportTimelineBreak
    if (english == "Exercise") return strings.reportTimelineExercise
    if (english == "Check-in") return strings.reportTimelineCheckin

    // Timeline event descriptions
    if (english == "Daily screen usage recorded.") return strings.reportTimelineScreenUsage
    if (english == "Timer-based breaks completed.") return strings.reportTimelineBreaksCompleted
    if (english == "Gaze exercises completed.") return strings.reportTimelineExercisesCompleted
    if (english == "Daily Check-in") return strings.reportTimelineDailyCheckin
    if (english == "Earned points for daily check-in.") return strings.reportTimelineEarnedCheckin
    if (english == "Start tracking to see your score") return strings.reportStartTrackingScore
    if (english == "Complete your first focus session.") return strings.reportCompleteFirstFocus
    if (english == "Regular breaks tracked") return strings.reportRegularBreaksTracked
    if (english == "Try to complete daily breaks") return strings.reportTryCompleteDaily
    if (english == "Some high habit-concern days detected.") return strings.reportHighConcernDays
    if (english == "Keep maintaining your routine.") return strings.reportKeepMaintainingRoutine

    // Timeline event titles (with dynamic values)
    val screenTimeTitle = Regex("^Screen time: (.+)$")
    screenTimeTitle.find(english)?.let { match ->
        return strings.reportScreenTimeColon + match.groupValues[1]
    }
    val breaksTitle = Regex("^(\\d+) timer break\\(s\\)$")
    breaksTitle.find(english)?.let { match ->
        return match.groupValues[1] + strings.reportBreakCountLabel
    }
    val gazeTitle = Regex("^(\\d+) gaze exercise\\(s\\)$")
    gazeTitle.find(english)?.let { match ->
        return match.groupValues[1] + " " + strings.reportStatGazeExercises
    }

    // Screen time recorded/not tracked
    val screenRecorded = Regex("^(.+) recorded\\.$")
    screenRecorded.find(english)?.let { match ->
        return match.groupValues[1] + " " + strings.reportScreenTimeTracked
    }
    if (english == "Screen time was not tracked for this day.") return strings.reportScreenTimeNotTracked

    // Summary templates: "X active days, Y timer breaks completed."
    val activeDaysBreaks = Regex("^(\\d+) active days, (\\d+) timer breaks completed\\.$")
    activeDaysBreaks.find(english)?.let { match ->
        return strings.reportActiveDaysFormat.replace("%d", match.groupValues[1]) + ", " +
            match.groupValues[2] + " " + strings.reportTimerBreaksCompleted
    }

    // Summary templates: "X timer breaks and Y gaze exercises completed."
    val timerGaze = Regex("^(\\d+) timer breaks and (\\d+) gaze exercises completed\\.$")
    timerGaze.find(english)?.let { match ->
        return match.groupValues[1] + " " + strings.reportTimerBreaksCompleted + ", " +
            match.groupValues[2] + " " + strings.reportGazeExercisesColon.dropLast(2).trim()
    }

    // Summary templates: "X timer breaks, Y gaze exercises."
    val timerGaze2 = Regex("^(\\d+) timer breaks, (\\d+) gaze exercises\\.$")
    timerGaze2.find(english)?.let { match ->
        return match.groupValues[1] + strings.reportBreakCountLabel + ", " +
            match.groupValues[2] + " " + strings.reportStatGazeExercises
    }

    // "X active days of screen-habit data recorded."
    val activeDaysRecorded = Regex("^(\\d+) active days of screen-habit data recorded\\.$")
    activeDaysRecorded.find(english)?.let { match ->
        return strings.reportActiveDaysFormat.replace("%d", match.groupValues[1])
    }

    // "Based on X active days of screen-habit recording."
    val basedOnDays = Regex("^Based on (\\d+) active days of screen-habit recording\\.$")
    basedOnDays.find(english)?.let { match ->
        return strings.summaryBasedOn.replace("%d", match.groupValues[1])
    }

    // Overall summary templates
    val consistentRoutine = Regex("^Your screen-habit routine is very consistent — (\\d+) breaks over (\\d+) active days\\.$")
    consistentRoutine.find(english)?.let { match ->
        return strings.summaryConsistent
    }
    if (english == "Your screen-habit routine is steady. Keep building the streak!") return strings.summarySteady
    val gettingStarted = Regex("^You're getting started — (\\d+) active days of recording so far\\.$")
    gettingStarted.find(english)?.let { _ ->
        return strings.summaryGettingStarted
    }

    // Week summary templates
    val dayBreakFmt = Regex("^Days with breaks: (\\d+)/(\\d+)$")
    dayBreakFmt.find(english)?.let { match ->
        return strings.reportDaysWithBreaks + ": " + match.groupValues[1] + "/" + match.groupValues[2]
    }
    val avgPerDay = Regex("^(\\d+\\.\\d) /day$")
    avgPerDay.find(english)?.let { match ->
        return match.groupValues[1] + " " + strings.reportPerDay
    }

    // Month summary templates
    val monthActiveDays = Regex("^(\\d+) active days, (.+) total screen time\\.$")
    monthActiveDays.find(english)?.let { match ->
        return strings.reportActiveDaysFormat.replace("%d", match.groupValues[1]) + ", " +
            strings.reportMonthScreenTimeTotal + ": " + match.groupValues[2]
    }
    val activityOnDays = Regex("^Activity on (\\d+) of (\\d+) days\\.$")
    activityOnDays.find(english)?.let { match ->
        return match.groupValues[1] + strings.reportDayActive + " / " + match.groupValues[2] + " " + strings.reportUnitDays
    }
    val timerBreaksMonth = Regex("^Timer breaks this month: (\\d+)\\.$")
    timerBreaksMonth.find(english)?.let { match ->
        return strings.reportMonthTimerBreaks + ": " + match.groupValues[1]
    }

    // Year summary templates
    val yearActiveDays = Regex("^(.+): (\\d+) active days with screen-habit data\\.$")
    yearActiveDays.find(english)?.let { match ->
        return match.groupValues[1] + ": " + strings.reportActiveDaysFormat.replace("%d", match.groupValues[2])
    }
    val yearTimerBreaks = Regex("^(\\d+) timer breaks completed\\.$")
    yearTimerBreaks.find(english)?.let { match ->
        return strings.reportYearTimerBreaks + ": " + match.groupValues[1]
    }
    val noDataForYear = Regex("^No data for (\\d+)\\.$")
    noDataForYear.find(english)?.let { match ->
        return strings.reportNoDataYearShort + " (" + match.groupValues[1] + ")"
    }

    // Insight message templates
    val insightScreenRecorded = Regex("^(.+) recorded\\.$")
    insightScreenRecorded.find(english)?.let { match ->
        return match.groupValues[1] + " " + strings.reportScreenTimeTracked
    }
    val insightWeekData = Regex("^(\\d+) active days this week\\.$")
    insightWeekData.find(english)?.let { match ->
        return strings.reportActiveDaysFormat.replace("%d", match.groupValues[1])
    }
    val insightWeekBreaks = Regex("^(\\d+) timer breaks across (\\d+) active days\\.$")
    insightWeekBreaks.find(english)?.let { match ->
        return match.groupValues[1] + " " + strings.reportTimerBreaksCompleted + ", " +
            match.groupValues[2] + " " + strings.reportActiveDays
    }
    val insightMonthData = Regex("^(\\d+) active days this month\\.$")
    insightMonthData.find(english)?.let { match ->
        return strings.reportActiveDaysFormat.replace("%d", match.groupValues[1])
    }
    val insightMonthBreaks = Regex("^(\\d+) timer breaks, (.+) total screen time\\.$")
    insightMonthBreaks.find(english)?.let { match ->
        return match.groupValues[1] + " " + strings.reportMonthTimerBreaks + ", " +
            strings.reportMonthScreenTimeTotal + ": " + match.groupValues[2]
    }
    val insightYearData = Regex("^(\\d+) active days in (.+)\\.$")
    insightYearData.find(english)?.let { match ->
        return match.groupValues[2] + ": " + strings.reportActiveDaysFormat.replace("%d", match.groupValues[1])
    }
    val insightYearBreaks = Regex("^(\\d+) timer breaks across the year\\.$")
    insightYearBreaks.find(english)?.let { match ->
        return match.groupValues[1] + " " + strings.reportYearTimerBreaks
    }
    val noDataForYearInsight = Regex("^No data recorded for (\\d+)\\.$")
    noDataForYearInsight.find(english)?.let { match ->
        return strings.reportNoDataYearShort + " (" + match.groupValues[1] + ")"
    }

    // Day detail descriptions
    if (english == "No data for this day yet.") return strings.reportNoDataDayShort
    val noDayData = Regex("^No eye care data recorded for (.+)\\.$")
    noDayData.find(english)?.let { match ->
        return strings.reportNoDataForDate.replace("{0}", match.groupValues[1])
    }
    val dailyActivity = Regex("^Daily habit activity on (.+)$")
    dailyActivity.find(english)?.let { match ->
        return strings.reportDailyActivityOn.replace("{0}", match.groupValues[1])
    }

    // Year detail descriptions (must come before generic "No data recorded for" pattern)
    if (english == "No data recorded yet.") return strings.reportNoDataYearShort
    val noYearDataRecorded = Regex("^No data recorded for (\\d+)\\.$")
    noYearDataRecorded.find(english)?.let { match ->
        return strings.reportNoDataYearShort + " (" + match.groupValues[1] + ")"
    }
    val yearDataDesc = Regex("^(.+): (\\d+) active days, (\\d+) with screen-time data\\.$")
    yearDataDesc.find(english)?.let { match ->
        return match.groupValues[1] + ": " + strings.reportActiveDaysFormat.replace("%d", match.groupValues[2]) + ", " +
            strings.reportScreenDaysFormat.replace("%d", match.groupValues[3])
    }

    // Week/Month detail descriptions (generic "No data recorded for X.")
    val noWeekData = Regex("^No data recorded for (.+)\\.$")
    noWeekData.find(english)?.let { match ->
        return strings.reportNoDataForWeek.replace("{0}", match.groupValues[1])
    }
    val screenTimeForWeek = Regex("^Screen time data for (.+)\\.$")
    screenTimeForWeek.find(english)?.let { match ->
        return strings.reportScreenTimeDataFor.replace("{0}", match.groupValues[1])
    }

    // Month detail descriptions
    val monthDataDesc = Regex("^(\\d+) active days, (\\d+) with screen-time data\\.$")
    monthDataDesc.find(english)?.let { match ->
        return strings.reportActiveDaysFormat.replace("%d", match.groupValues[1]) + ", " +
            strings.reportScreenDaysFormat.replace("%d", match.groupValues[2])
    }
    // Behavior analysis
    if (english == "Start using EyeCare to build screen-habit insights.") return strings.reportBehaviorStartUsing
    if (english == "Need more tracked days for meaningful analysis.") return strings.reportBehaviorNeedMoreDays
    if (english == "Daily screen time is tracked from your usage data.") return strings.reportBehaviorDailyTracked

    return english
}

fun translateTaskContent(english: String, strings: AppStrings): String {
    return when (english) {
        "1-Min Blink Exercise" -> strings.taskBlinkTitle
        "Deep blinking 60s to refresh your eyes" -> strings.taskBlinkSubtitle
        "Follow the breathing ring on screen. Close eyes fully, squeeze, then open wide — once every 3-4 seconds. Complete the full 60-second session." -> strings.taskBlinkInstructions
        "Nighttime Digital Detox" -> strings.taskNightDetoxTitle
        "No screen 30 min before sleep" -> strings.taskNightDetoxSubtitle
        "Put away all screens 30 minutes before bed. Read a book, listen to music, or do light stretching instead." -> strings.taskNightDetoxInstructions
        "30s Palm Warm Compress" -> strings.taskPalmHeatTitle
        "Warm palms over closed eyes" -> strings.taskPalmHeatSubtitle
        "Rub hands together until warm. Gently cup palms over closed eyes — do NOT press. Hold for 30 seconds." -> strings.taskPalmHeatInstructions
        "Eye Muscle Stretch" -> strings.taskEyeStretchTitle
        "Follow moving light with your eyes" -> strings.taskEyeStretchSubtitle
        "Keep head still — move only eyes. Look up, down, left, right, then trace two slow circles." -> strings.taskEyeStretchInstructions
        "Catch Natural Light" -> strings.taskNaturalLightTitle
        "10 min outdoor light exposure" -> strings.taskNaturalLightSubtitle
        "Go to a window or step outside. Let eyes see natural daylight for at least 10 minutes." -> strings.taskNaturalLightInstructions
        "Optimize Screen Lighting" -> strings.taskLightingTitle
        "Match brightness to ambient light" -> strings.taskLightingSubtitle
        "Adjust screen brightness to match ambient lighting. Enable dark mode if available." -> strings.taskLightingInstructions
        "Screen Distance Check" -> strings.taskDistanceTitle
        "Maintain proper viewing distance" -> strings.taskDistanceSubtitle
        "Hold phone at least 40 cm from eyes. Adjust posture to sit upright." -> strings.taskDistanceInstructions
        "Complete 3 gaze exercises" -> strings.taskCompleteGaze3
        "Look 20 ft away for 20 seconds" -> strings.todayTaskLookAway
        else -> english
    }
}

fun translateBadgeLabel(english: String, strings: AppStrings): String = when (english) {
    "Day 1" -> strings.badgeDay1
    "Day 3" -> strings.badgeDay3
    "Week" -> strings.badgeWeek
    "Day 15" -> strings.badgeDay15
    "Month" -> strings.badgeMonth
    else -> english
}

private val assessmentQuestionMap: Map<String, String> = mapOf(
    "In the past week, how often have you experienced dry eyes, soreness, or blurred vision after using screens?" to "assessmentQuestion1",
    "How long do you typically stare at a screen before looking away or taking a break?" to "assessmentQuestion2",
    "How often do you use your phone in the dark (e.g., lying in bed before sleep)?" to "assessmentQuestion3",
    "At low screen brightness, do you easily experience eye fatigue, tearing, or headaches?" to "assessmentQuestion4",
    "How close is the screen to your eyes during typical phone use?" to "assessmentQuestion5",
    "Which best describes your primary phone screen?" to "assessmentQuestion6"
)

private val assessmentOptionMap: Map<String, String> = mapOf(
    "Rarely" to "assessmentQ1Opt1",
    "Occasionally (1-2 times/week)" to "assessmentQ1Opt2",
    "Often (3-5 times/week)" to "assessmentQ1Opt3",
    "Almost daily, affecting daily life" to "assessmentQ1Opt4",
    "Under 30 minutes" to "assessmentQ2Opt1",
    "30 to 60 minutes" to "assessmentQ2Opt2",
    "1 to 2 hours" to "assessmentQ2Opt3",
    "Over 2 hours" to "assessmentQ2Opt4",
    "Almost never" to "assessmentQ3Opt1",
    "Occasionally (1-2 days/week)" to "assessmentQ3Opt2",
    "Often (3-5 days/week)" to "assessmentQ3Opt3",
    "Every night before sleep" to "assessmentQ3Opt4",
    "Not at all" to "assessmentQ4Opt1",
    "Not sure" to "assessmentQ4Opt2",
    "Sometimes uncomfortable" to "assessmentQ4Opt3",
    "Very noticeable, quickly painful" to "assessmentQ4Opt4",
    "Over 40 cm (arm's length)" to "assessmentQ5Opt1",
    "30-40 cm (normal reading)" to "assessmentQ5Opt2",
    "Under 30 cm (very close)" to "assessmentQ5Opt3",
    "Often lying down, extremely close" to "assessmentQ5Opt4",
    "LCD / E-ink / Anti-flicker enabled" to "assessmentQ6Opt1",
    "High PWM dimming OLED (flagship)" to "assessmentQ6Opt2",
    "Not sure / Don't know" to "assessmentQ6Opt3",
    "Standard OLED with visible flicker" to "assessmentQ6Opt4"
)

fun translateAssessmentQuestion(english: String, strings: AppStrings): String {
    val key = assessmentQuestionMap[english] ?: return english
    return getStringByKey(key, strings)
}

fun translateAssessmentOption(english: String, strings: AppStrings): String {
    val key = assessmentOptionMap[english] ?: return english
    return getStringByKey(key, strings)
}

private val planTaskMap: Map<String, String> = mapOf(
    "Enable night mode 1 hour before bed" to "taskNightL1_1",
    "Reduce screen brightness below 30% at night" to "taskNightL1_2",
    "Use warm tone color filter after sunset" to "taskNightL1_3",
    "Avoid using phone in complete darkness" to "taskNightL1_4",
    "Set auto dark mode schedule 8PM-7AM" to "taskNightL1_5",
    "No screen for 30 min before sleep" to "taskNightL2_1",
    "Use grayscale mode after 9 PM" to "taskNightL2_2",
    "Switch to audio-only entertainment at night" to "taskNightL2_3",
    "Keep phone outside bedroom overnight" to "taskNightL2_4",
    "Measure and log nighttime screen hours" to "taskNightL2_5",
    "Follow 20-20-20 rule every 20 min" to "taskProlongedL1_1",
    "Blink consciously every 5 min while reading" to "taskProlongedL1_2",
    "Take a 2-min micro-break every hour" to "taskProlongedL1_3",
    "Adjust font size for comfortable reading" to "taskProlongedL1_4",
    "Hold screen at least 40cm from eyes" to "taskProlongedL1_5",
    "Complete a 5-min eye relaxation exercise" to "taskProlongedL2_1",
    "Try a full 30-min screen-free break" to "taskProlongedL2_2",
    "Read a physical book instead of screen for 30 min" to "taskProlongedL2_3",
    "Use text-to-speech for long articles" to "taskProlongedL2_4",
    "Track and limit continuous reading to 45 min blocks" to "taskProlongedL2_5",
    "Practice conscious blinking for 1 minute" to "taskDiscomfortL1_1",
    "Close eyes and rest for 2 minutes" to "taskDiscomfortL1_2",
    "Use warm compress on eyes for 3 minutes" to "taskDiscomfortL1_3",
    "Adjust screen position to reduce glare" to "taskDiscomfortL1_4",
    "Take a 5-minute screen-free break" to "taskDiscomfortL1_5",
    "Complete a full eye-relaxation routine (5 min)" to "taskDiscomfortL2_1",
    "Monitor discomfort triggers throughout the day" to "taskDiscomfortL2_2",
    "Do near-far focus shift exercise (3 min)" to "taskDiscomfortL2_3",
    "Document any screen-related discomfort today" to "taskDiscomfortL2_4",
    "Try a full 15-minute screen-free rest period" to "taskDiscomfortL2_5",
    "Match screen brightness to ambient light" to "taskDisplayL1_1",
    "Clean your screen surface for clarity" to "taskDisplayL1_2",
    "Adjust text size for comfortable reading" to "taskDisplayL1_3",
    "Use landscape mode for wider text layout" to "taskDisplayL1_4",
    "Position screen to avoid glare and reflections" to "taskDisplayL1_5",
    "Calibrate display color temperature to 6500K" to "taskDisplayL2_1",
    "Use a matte screen protector to reduce glare" to "taskDisplayL2_2",
    "Set up ergonomic desk lighting for screen work" to "taskDisplayL2_3",
    "Switch to dark mode for all supported apps" to "taskDisplayL2_4",
    "Take a photo of your setup and check for glare sources" to "taskDisplayL2_5",
    "Practice the 20-20-20 rule today" to "taskFallback"
)

fun translatePlanTask(english: String, strings: AppStrings): String {
    val key = planTaskMap[english] ?: return english
    return getStringByKey(key, strings)
}
