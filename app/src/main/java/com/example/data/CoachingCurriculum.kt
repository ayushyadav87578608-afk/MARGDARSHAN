package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class FacultyMember(
    val id: String,
    val name: String,
    val role: String,
    val subjects: String,
    val classesHandled: String,
    val bioHindi: String,
    @DrawableRes val avatarRes: Int
)

data class ClassBandInfo(
    val id: String,
    val label: String,
    val rangeHindi: String,
    val classes: List<String>,
    val monthlyFeeInr: Int,
    val focusSubjects: String
)

data class LiveClassSession(
    val id: String,
    val title: String,
    val titleHindi: String,
    val subject: String,
    val classBand: String,
    val teacherName: String,
    val scheduleText: String,
    val durationMinutes: Int,
    val isLiveNow: Boolean
)

data class VideoLecture(
    val id: String,
    val title: String,
    val chapter: String,
    val subject: String,
    val classBand: String,
    val teacherName: String,
    val durationLabel: String,
    val keyPoints: List<String>
)

data class StudyMaterialItem(
    val id: String,
    val title: String,
    val subject: String,
    val classBand: String,
    val pagesCount: Int,
    val formatLabel: String,
    val summaryHindi: String,
    val keyHighlights: List<String>,
    val pdfUrl: String? = null
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class QuizSet(
    val id: String,
    val title: String,
    val subject: String,
    val classBand: String,
    val testType: String,
    val durationMinutes: Int,
    val difficulty: String,
    val questions: List<QuizQuestion>
)

data class CoachingNotice(
    val id: String,
    val title: String,
    val body: String,
    val dateLabel: String,
    val category: String,
    val urgent: Boolean
)

object CoachingCurriculum {
    const val COACHING_UPI_ID = "BHARATPE2Y0M0Z7I6M68845@unitype"
    const val COACHING_UPI_PAYEE = "NITU KUMARI"
    const val ADMISSION_FEE_INR = 99

    val allClasses: List<String> = (1..12).map { "Class $it" }

    val allSubjects: List<String> = listOf(
        "Hindi",
        "Mathematics",
        "Science",
        "English",
        "Social Science",
        "Sanskrit"
    )

    val facultyMembers = listOf(
        FacultyMember(
            id = "nitu",
            name = "Miss Nitu Yadav",
            role = "Senior Faculty & Academic Mentor",
            subjects = "Hindi • Math • Foundation",
            classesHandled = "Classes 1 – 12",
            bioHindi = "सरल भाषा में हिंदी, गणित एवं फाउंडेशन विषयों की मजबूत नींव।",
            avatarRes = R.drawable.teacher_nitu_avatar_1797863452160
        ),
        FacultyMember(
            id = "shivani",
            name = "Miss Shivani Yadav",
            role = "Senior Faculty & Board Specialist",
            subjects = "Science • SST",
            classesHandled = "Classes 1 – 12",
            bioHindi = "विज्ञान एवं सामाजिक विज्ञान (SST) की आसान व सटीक तैयारी।",
            avatarRes = R.drawable.teacher_shivani_avatar_1797863450023
        )
    )

    val classBands = listOf(
        ClassBandInfo(
            id = "1-5",
            label = "Classes 1–5",
            rangeHindi = "प्राथमिक आधार (कक्षा 1 से 5)",
            classes = listOf("Class 1", "Class 2", "Class 3", "Class 4", "Class 5"),
            monthlyFeeInr = 300,
            focusSubjects = "Hindi Reading, Basic Maths, English & EVS"
        ),
        ClassBandInfo(
            id = "6-8",
            label = "Classes 6–8",
            rangeHindi = "मिडिल स्कूल बैच (कक्षा 6 से 8)",
            classes = listOf("Class 6", "Class 7", "Class 8"),
            monthlyFeeInr = 450,
            focusSubjects = "Hindi Vyakaran, Maths, Science & Social Studies"
        ),
        ClassBandInfo(
            id = "9-10",
            label = "Classes 9–10",
            rangeHindi = "मैट्रिक बोर्ड विशेष (कक्षा 9 से 10)",
            classes = listOf("Class 9", "Class 10"),
            monthlyFeeInr = 600,
            focusSubjects = "Board Maths, Hindi, Science, SST & English"
        ),
        ClassBandInfo(
            id = "11-12",
            label = "Classes 11–12",
            rangeHindi = "इंटरमीडिएट बैच (कक्षा 11 से 12)",
            classes = listOf("Class 11", "Class 12"),
            monthlyFeeInr = 850,
            focusSubjects = "Special Preparation: Hindi, Maths & Core Streams"
        )
    )

    val liveClasses = listOf(
        LiveClassSession(
            id = "live_maths_10",
            title = "Quadratic Equations & Word Problems",
            titleHindi = "द्विघात समीकरण – महत्वपूर्ण प्रश्न",
            subject = "Mathematics",
            classBand = "9-10",
            teacherName = "Miss Nitu Yadav",
            scheduleText = "Today • 4:00 PM",
            durationMinutes = 60,
            isLiveNow = true
        ),
        LiveClassSession(
            id = "live_hindi_all",
            title = "Hindi Vyakaran: Sandhi & Samas Masterclass",
            titleHindi = "हिंदी व्याकरण – संधि और समास",
            subject = "Hindi",
            classBand = "9-10",
            teacherName = "Miss Nitu Yadav",
            scheduleText = "Today • 6:00 PM",
            durationMinutes = 50,
            isLiveNow = false
        ),
        LiveClassSession(
            id = "live_sci_68",
            title = "Light, Shadows & Reflection",
            titleHindi = "प्रकाश, छाया एवं परावर्तन",
            subject = "Science",
            classBand = "6-8",
            teacherName = "Miss Shivani Yadav",
            scheduleText = "Tomorrow • 9:00 AM",
            durationMinutes = 45,
            isLiveNow = false
        ),
        LiveClassSession(
            id = "live_found_15",
            title = "English Phonics & Hindi Varnamala Practice",
            titleHindi = "हिंदी वर्णमाला एवं अंग्रेजी अभ्यास",
            subject = "English",
            classBand = "1-5",
            teacherName = "Miss Nitu Yadav",
            scheduleText = "Tomorrow • 10:30 AM",
            durationMinutes = 40,
            isLiveNow = false
        ),
        LiveClassSession(
            id = "live_maths_12",
            title = "Calculus: Integration Tricks for Boards",
            titleHindi = "समाकलन – बोर्ड विशेष तैयारी",
            subject = "Mathematics",
            classBand = "11-12",
            teacherName = "Miss Nitu Yadav",
            scheduleText = "Sat • 5:00 PM",
            durationMinutes = 75,
            isLiveNow = false
        )
    )

    val videoLectures = listOf(
        VideoLecture(
            id = "vid_hindi_sandhi",
            title = "संधि के प्रकार और आसान ट्रिक",
            chapter = "Hindi Vyakaran • Ch 4",
            subject = "Hindi",
            classBand = "9-10",
            teacherName = "Miss Nitu Yadav",
            durationLabel = "34 min",
            keyPoints = listOf(
                "स्वर संधि के 5 भेद: दीर्घ, गुण, वृद्धि, यण, अयादि।",
                "व्यंजन संधि और विसर्ग संधि के मुख्य बोर्ड प्रश्न।",
                "पहचानने की त्वरित ट्रिक एवं अभ्यास उदाहरण।"
            )
        ),
        VideoLecture(
            id = "vid_math_trig",
            title = "Trigonometry Table & Ratios Made Easy",
            chapter = "Mathematics • Ch 8",
            subject = "Mathematics",
            classBand = "9-10",
            teacherName = "Miss Nitu Yadav",
            durationLabel = "42 min",
            keyPoints = listOf(
                "sin, cos, tan values for 0°, 30°, 45°, 60°, 90°.",
                "Remember identities: sin²θ + cos²θ = 1.",
                "5 step-by-step solved height & distance questions."
            )
        ),
        VideoLecture(
            id = "vid_sci_elec",
            title = "Ohm's Law & Circuit Numericals",
            chapter = "Science • Physics Ch 12",
            subject = "Science",
            classBand = "9-10",
            teacherName = "Miss Shivani Yadav",
            durationLabel = "38 min",
            keyPoints = listOf(
                "V = I × R formula and SI units of potential difference & current.",
                "Series vs Parallel resistance calculations.",
                "Power formulas: P = VI = I²R = V²/R."
            )
        ),
        VideoLecture(
            id = "vid_math_frac",
            title = "Fractions & Decimals Foundation",
            chapter = "Mathematics • Ch 2",
            subject = "Mathematics",
            classBand = "6-8",
            teacherName = "Miss Nitu Yadav",
            durationLabel = "28 min",
            keyPoints = listOf(
                "LCM method for adding and subtracting unlike fractions.",
                "Converting fractions to decimals cleanly.",
                "Daily-life word problems practice."
            )
        ),
        VideoLecture(
            id = "vid_hindi_varn",
            title = "वर्णमाला, मात्राएँ एवं शुद्ध लेखन",
            chapter = "Hindi • Foundation Unit 1",
            subject = "Hindi",
            classBand = "1-5",
            teacherName = "Miss Nitu Yadav",
            durationLabel = "24 min",
            keyPoints = listOf(
                "स्वर एवं व्यंजन की सही पहचान व उच्चारण।",
                "मात्राओं का सरल अभ्यास शब्दों सहित।",
                "सुंदर हस्तलेखन के 5 आसान नियम।"
            )
        ),
        VideoLecture(
            id = "vid_sst_history",
            title = "भारत में राष्ट्रवाद – प्रमुख घटनाएँ",
            chapter = "Social Science • History Ch 3",
            subject = "Social Science",
            classBand = "9-10",
            teacherName = "Miss Shivani Yadav",
            durationLabel = "36 min",
            keyPoints = listOf(
                "चंपारण, खेड़ा एवं असहयोग आंदोलन का समय-क्रम।",
                "सविनय अवज्ञा आंदोलन एवं दांडी मार्च।",
                "बोर्ड परीक्षा में बार-बार पूछे जाने वाले लघु उत्तरीय प्रश्न।"
            )
        )
    )

    val studyMaterials = listOf(
        StudyMaterialItem(
            id = "pdf_bseb_10_ganit_ch3",
            title = "बिहार बोर्ड कक्षा 10 गणित – अध्याय 3 (Hindi Medium)",
            subject = "Mathematics",
            classBand = "9-10",
            pagesCount = 28,
            formatLabel = "PDF • Bihar Board Ch 3",
            summaryHindi = "दो चर वाले रैखिक समीकरण युग्म — बिहार बोर्ड कक्षा 10 गणित अध्याय 3 का संपूर्ण हिंदी माध्यम PDF नोट्स।",
            keyHighlights = listOf(
                "ग्राफीय विधि से रैखिक समीकरण युग्म का हल।",
                "प्रतिस्थापन, विलोपन एवं वज्र-गुणन विधियाँ।",
                "प्रश्नावली 3.1 से 3.6 तक के संपूर्ण हल उदाहरण सहित।"
            ),
            pdfUrl = "https://cdn1.byjus.com/wp-content/uploads/2019/07/Bihar-board-class-10-Ganit-Chapter-3-Hindi-Medium.pdf"
        ),
        StudyMaterialItem(
            id = "note_hindi_grammar",
            title = "संपूर्ण हिंदी व्याकरण नोट्स (PDF)",
            subject = "Hindi",
            classBand = "9-10",
            pagesCount = 24,
            formatLabel = "PDF • Hindi",
            summaryHindi = "संज्ञा, सर्वनाम, विशेषण, कारक, संधि, समास, उपसर्ग-प्रत्यय और निबंध लेखन के परीक्षा उपयोगी नोट्स।",
            keyHighlights = listOf(
                "समास के 6 भेद उदाहरण सहित।",
                "प्रमुख पर्यायवाची एवं विलोम शब्दों की सूची।",
                "बोर्ड मॉडल पत्र एवं निबंध प्रारूप।"
            )
        ),
        StudyMaterialItem(
            id = "note_math_formulas",
            title = "Mathematics Formula Handbook (Class 6–12)",
            subject = "Mathematics",
            classBand = "9-10",
            pagesCount = 18,
            formatLabel = "PDF • Bilingual",
            summaryHindi = "बीजगणित, त्रिकोणमिति, क्षेत्रमिति और ज्यामिति के सभी सूत्र एक ही स्थान पर।",
            keyHighlights = listOf(
                "(a+b)², (a-b)², a³-b³ algebraic identities.",
                "Surface area & volume of cylinder, cone, sphere.",
                "Quadratic formula: x = (-b ± √(b²-4ac)) / 2a."
            )
        ),
        StudyMaterialItem(
            id = "note_science_revision",
            title = "Science Quick Revision Sheet",
            subject = "Science",
            classBand = "9-10",
            pagesCount = 16,
            formatLabel = "PDF • Notes",
            summaryHindi = "रासायनिक अभिक्रियाएँ, अम्ल-क्षार-लवण, प्रकाश और विद्युत का संक्षिप्त सारांश।",
            keyHighlights = listOf(
                "Balanced chemical equations checklist.",
                "Mirror & Lens formula sign conventions.",
                "Human digestive & respiratory system diagrams summary."
            )
        ),
        StudyMaterialItem(
            id = "note_primary_kit",
            title = "कक्षा 1–5 अभ्यास कार्यपुस्तिका (Hindi & Maths)",
            subject = "Hindi",
            classBand = "1-5",
            pagesCount = 20,
            formatLabel = "PDF • Practice",
            summaryHindi = "पहाड़े 2 से 20, जोड़-घटाव अभ्यास, कविताएँ और सरल शब्द निर्माण।",
            keyHighlights = listOf(
                "Tables 2 to 20 printable chart.",
                "20 daily reading sentences in Hindi & English.",
                "Simple mental maths puzzles."
            )
        ),
        StudyMaterialItem(
            id = "note_english_tenses",
            title = "English Grammar & Tenses Complete Guide",
            subject = "English",
            classBand = "6-8",
            pagesCount = 14,
            formatLabel = "PDF • Guide",
            summaryHindi = "All 12 Tenses, Active-Passive Voice, Narration और Application लेखन सरल उदाहरणों के साथ।",
            keyHighlights = listOf(
                "Present, Past & Future tense structure tables.",
                "Common subject-verb agreement rules.",
                "Ready leave application & formal letter format."
            )
        ),
        StudyMaterialItem(
            id = "note_12_hindi_gadhya",
            title = "कक्षा 12 हिंदी गद्य एवं काव्य संग्रह सार",
            subject = "Hindi",
            classBand = "11-12",
            pagesCount = 22,
            formatLabel = "PDF • Inter",
            summaryHindi = "इंटरमीडिएट हिंदी के महत्वपूर्ण अध्याय सारांश, लेखक परिचय एवं वस्तुनिष्ठ प्रश्न।",
            keyHighlights = listOf(
                "प्रमुख कवि एवं लेखकों की जन्मतिथि व रचनाएँ।",
                "100 अति महत्वपूर्ण वस्तुनिष्ठ प्रश्न।",
                "संदर्भ सहित व्याख्या लिखने की विधि।"
            )
        )
    )

    val quizSets = listOf(
        QuizSet(
            id = "daily_hindi_maths",
            title = "Daily Practice Set: Hindi & Maths",
            subject = "Hindi & Maths",
            classBand = "All Classes",
            testType = "DAILY_PRACTICE",
            durationMinutes = 8,
            difficulty = "Daily Mix",
            questions = listOf(
                QuizQuestion(
                    id = "q1",
                    prompt = "‘विद्यालय’ शब्द का सही संधि-विच्छेद क्या है?",
                    options = listOf("विद्या + आलय", "विद्य + आलय", "विद्या + लय", "विध + आलय"),
                    correctIndex = 0,
                    explanation = "आ + आ = आ (दीर्घ स्वर संधि): विद्या + आलय = विद्यालय।"
                ),
                QuizQuestion(
                    id = "q2",
                    prompt = "If 3x + 5 = 20, what is the value of x?",
                    options = listOf("3", "5", "7", "15"),
                    correctIndex = 1,
                    explanation = "3x = 20 − 5 = 15, therefore x = 15 / 3 = 5."
                ),
                QuizQuestion(
                    id = "q3",
                    prompt = "‘आकाश’ का सही विलोम शब्द क्या है?",
                    options = listOf("धरती", "पाताल", "समुद्र", "बादल"),
                    correctIndex = 1,
                    explanation = "‘आकाश’ का मानक विलोम शब्द ‘पाताल’ होता है।"
                ),
                QuizQuestion(
                    id = "q4",
                    prompt = "What is the value of sin 30° + cos 60°?",
                    options = listOf("0", "1/2", "1", "2"),
                    correctIndex = 2,
                    explanation = "sin 30° = 1/2 and cos 60° = 1/2, so 1/2 + 1/2 = 1."
                ),
                QuizQuestion(
                    id = "q5",
                    prompt = "कौन-सा शब्द ‘संज्ञा’ का उदाहरण है?",
                    options = listOf("सुंदर", "दौड़ना", "पुस्तक", "धीरे"),
                    correctIndex = 2,
                    explanation = "‘पुस्तक’ किसी वस्तु का नाम है, अतः यह जातिवाचक संज्ञा है।"
                )
            )
        ),
        QuizSet(
            id = "mock_maths_10",
            title = "Class 9–10 Mathematics Mock Test",
            subject = "Mathematics",
            classBand = "9-10",
            testType = "MOCK_TEST",
            durationMinutes = 15,
            difficulty = "Board Level",
            questions = listOf(
                QuizQuestion(
                    id = "m1",
                    prompt = "What is the sum of the angles of a triangle?",
                    options = listOf("90°", "180°", "270°", "360°"),
                    correctIndex = 1,
                    explanation = "The interior angles of any Euclidean triangle always sum to 180°."
                ),
                QuizQuestion(
                    id = "m2",
                    prompt = "The discriminant (D) of ax² + bx + c = 0 is:",
                    options = listOf("b² + 4ac", "b² − 4ac", "4ac − b²", "2a − b"),
                    correctIndex = 1,
                    explanation = "Discriminant D = b² − 4ac determines the nature of quadratic roots."
                ),
                QuizQuestion(
                    id = "m3",
                    prompt = "Area of a circle of radius r is:",
                    options = listOf("2πr", "πr²", "4πr²", "πd"),
                    correctIndex = 1,
                    explanation = "Area of a circle = π × r × r = πr²."
                ),
                QuizQuestion(
                    id = "m4",
                    prompt = "What is the HCF of 12 and 18?",
                    options = listOf("2", "3", "6", "36"),
                    correctIndex = 2,
                    explanation = "12 = 2² × 3 and 18 = 2 × 3², so HCF = 2 × 3 = 6."
                ),
                QuizQuestion(
                    id = "m5",
                    prompt = "If tan θ = 1 (0° < θ < 90°), then θ equals:",
                    options = listOf("30°", "45°", "60°", "90°"),
                    correctIndex = 1,
                    explanation = "tan 45° = sin 45° / cos 45° = 1."
                )
            )
        ),
        QuizSet(
            id = "series_hindi_vyakaran",
            title = "Hindi Vyakaran Test Series – Set 1",
            subject = "Hindi",
            classBand = "9-10",
            testType = "TEST_SERIES",
            durationMinutes = 12,
            difficulty = "Standard",
            questions = listOf(
                QuizQuestion(
                    id = "h1",
                    prompt = "‘यथाशक्ति’ में कौन-सा समास है?",
                    options = listOf("तत्पुरुष", "कर्मधारय", "अव्ययीभाव", "द्वंद्व"),
                    correctIndex = 2,
                    explanation = "जिस समास का पहला पद अव्यय हो (यथा), वहाँ अव्ययीभाव समास होता है।"
                ),
                QuizQuestion(
                    id = "h2",
                    prompt = "‘कमल’ का पर्यायवाची शब्द कौन-सा है?",
                    options = listOf("पंकज", "पवन", "रवि", "सिंधु"),
                    correctIndex = 0,
                    explanation = "पंकज, जलज, सरोज और नीरज सभी कमल के पर्यायवाची हैं।"
                ),
                QuizQuestion(
                    id = "h3",
                    prompt = "हिंदी भाषा की लिपि कौन-सी है?",
                    options = listOf("गुरुमुखी", "देवनागरी", "रोमन", "ब्राह्मी"),
                    correctIndex = 1,
                    explanation = "हिंदी एवं संस्कृत भाषाएँ देवनागरी लिपि में लिखी जाती हैं।"
                ),
                QuizQuestion(
                    id = "h4",
                    prompt = "‘अधि’ उपसर्ग से बना सही शब्द कौन-सा है?",
                    options = listOf("अधिकार", "अनाथ", "अमर", "अपमान"),
                    correctIndex = 0,
                    explanation = "अधि + कार = अधिकार। यहाँ ‘अधि’ उपसर्ग है।"
                )
            )
        ),
        QuizSet(
            id = "series_science_board",
            title = "Science Objective Test Series – Set 2",
            subject = "Science",
            classBand = "9-10",
            testType = "TEST_SERIES",
            durationMinutes = 10,
            difficulty = "Important",
            questions = listOf(
                QuizQuestion(
                    id = "s1",
                    prompt = "What is the SI unit of electric current?",
                    options = listOf("Volt", "Ohm", "Ampere", "Watt"),
                    correctIndex = 2,
                    explanation = "Electric current is measured in Amperes (A)."
                ),
                QuizQuestion(
                    id = "s2",
                    prompt = "What is the pH value of pure neutral water?",
                    options = listOf("0", "5", "7", "14"),
                    correctIndex = 2,
                    explanation = "Neutral solutions have pH = 7 at 25°C."
                ),
                QuizQuestion(
                    id = "s3",
                    prompt = "Which gas is released during photosynthesis?",
                    options = listOf("Carbon dioxide", "Oxygen", "Nitrogen", "Hydrogen"),
                    correctIndex = 1,
                    explanation = "Green plants release oxygen (O₂) during photosynthesis."
                ),
                QuizQuestion(
                    id = "s4",
                    prompt = "Which mirror is commonly used as a rear-view mirror in vehicles?",
                    options = listOf("Plane mirror", "Concave mirror", "Convex mirror", "None"),
                    correctIndex = 2,
                    explanation = "Convex mirrors give an erect, diminished image with a wider field of view."
                )
            )
        ),
        QuizSet(
            id = "mock_foundation_15",
            title = "Classes 1–8 Foundation Mock Quiz",
            subject = "English & Maths",
            classBand = "1-5",
            testType = "MOCK_TEST",
            durationMinutes = 10,
            difficulty = "Easy",
            questions = listOf(
                QuizQuestion(
                    id = "f1",
                    prompt = "What is 15 × 6?",
                    options = listOf("75", "80", "90", "96"),
                    correctIndex = 2,
                    explanation = "15 × 6 = (10 × 6) + (5 × 6) = 60 + 30 = 90."
                ),
                QuizQuestion(
                    id = "f2",
                    prompt = "Choose the plural form of 'Child':",
                    options = listOf("Childs", "Childes", "Children", "Childrens"),
                    correctIndex = 2,
                    explanation = "'Children' is the correct irregular plural of 'Child'."
                ),
                QuizQuestion(
                    id = "f3",
                    prompt = "How many days are there in a leap year?",
                    options = listOf("364", "365", "366", "367"),
                    correctIndex = 2,
                    explanation = "A leap year has 29 days in February, totaling 366 days."
                ),
                QuizQuestion(
                    id = "f4",
                    prompt = "एक सप्ताह में कितने दिन होते हैं?",
                    options = listOf("5 दिन", "6 दिन", "7 दिन", "8 दिन"),
                    correctIndex = 2,
                    explanation = "एक सप्ताह में 7 दिन होते हैं।"
                )
            )
        )
    )

    val notices = listOf(
        CoachingNotice(
            id = "notice_admission_99",
            title = "Online Admission Open – मात्र ₹99!",
            body = "New session admissions for Classes 1 to 12 are now open at Margdarshan Coaching, Bhagwatpur, Supaul. Pay ₹99 via BharatPe QR, PhonePe, GPay, or Paytm to confirm admission.",
            dateLabel = "Today",
            category = "Admission",
            urgent = true
        ),
        CoachingNotice(
            id = "notice_live_maths",
            title = "Special Maths Live Batch by Miss Nitu Yadav",
            body = "Daily live problem-solving session for Classes 9–10 starts at 4:00 PM. Bring your quadratic equations worksheet.",
            dateLabel = "Today",
            category = "Live Class",
            urgent = false
        ),
        CoachingNotice(
            id = "notice_hindi_batch",
            title = "विज्ञान एवं SST विशेष कक्षा – Miss Shivani Yadav",
            body = "कक्षा 6 से 10 के लिए विज्ञान एवं सामाजिक विज्ञान (SST) की विशेष रिवीजन कक्षा आज शाम 6:00 बजे।",
            dateLabel = "Today",
            category = "Batch Update",
            urgent = false
        ),
        CoachingNotice(
            id = "notice_sunday_mock",
            title = "Sunday Full-Syllabus Mock Test",
            body = "Attempt the weekly Mock Test & Test Series directly from the Tests tab. Results are saved automatically to your Student Dashboard.",
            dateLabel = "This Week",
            category = "Exam Alert",
            urgent = true
        ),
        CoachingNotice(
            id = "notice_fees_dec",
            title = "Monthly Tuition Fee Reminder",
            body = "Students can record their monthly tuition fee payment references in Account → Fee Payment for quick center verification.",
            dateLabel = "This Month",
            category = "Fees",
            urgent = false
        )
    )
}
