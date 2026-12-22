package com.example.data

object Class10CoreQuestionBank {
    val mathsAndScienceSets: List<QuizSet> = listOf(
        QuizSet(
            id = "bseb_10_maths_bank",
            title = "Class 10th Mathematics Question Bank (25 Qs)",
            subject = "Mathematics",
            classBand = "Class 10",
            testType = "MOCK_TEST",
            durationMinutes = 25,
            difficulty = "Bihar Board Matric",
            questions = listOf(
                QuizQuestion(
                    id = "m10_1",
                    prompt = "दो लगातार सम संख्याओं का म.स. (HCF) क्या होता है?",
                    options = listOf("0", "1", "2", "4"),
                    correctIndex = 2,
                    explanation = "दो क्रमागत सम संख्याएँ जैसे 2 और 4 या 6 और 8 का महत्तम समापवर्तक हमेशा 2 होता है।"
                ),
                QuizQuestion(
                    id = "m10_2",
                    prompt = "निम्नलिखित में से कौन-सी एक अपरिमेय संख्या (Irrational number) है?",
                    options = listOf("√4", "√9", "√7", "√16"),
                    correctIndex = 2,
                    explanation = "7 एक पूर्ण वर्ग नहीं है, इसलिए √7 एक अपरिमेय संख्या है।"
                ),
                QuizQuestion(
                    id = "m10_3",
                    prompt = "यूक्लिड विभाजन एल्गोरिथ्म दो धनात्मक पूर्णांकों का क्या निकालने की तकनीक है?",
                    options = listOf("ल.स. (LCM)", "म.स. (HCF)", "भागफल", "शेषफल"),
                    correctIndex = 1,
                    explanation = "यूक्लिड विभाजन प्रमेयिका (a = bq + r) का उपयोग दो संख्याओं का HCF निकालने में किया जाता है।"
                ),
                QuizQuestion(
                    id = "m10_4",
                    prompt = "द्विघात बहुपद x² − 5x + 6 के शून्यकों का योगफल क्या होगा?",
                    options = listOf("−5", "5", "6", "−6"),
                    correctIndex = 1,
                    explanation = "शून्यकों का योग = −b/a = −(−5)/1 = 5।"
                ),
                QuizQuestion(
                    id = "m10_5",
                    prompt = "द्विघात बहुपद x² − 9 के शून्यक कौन-कौन से हैं?",
                    options = listOf("3, 3", "−3, −3", "3, −3", "9, −9"),
                    correctIndex = 2,
                    explanation = "x² − 9 = 0 ⇒ x² = 9 ⇒ x = ±3।"
                ),
                QuizQuestion(
                    id = "m10_6",
                    prompt = "यदि रैखिक समीकरण युग्म a₁/a₂ ≠ b₁/b₂ हो, तो उनके कितने हल होंगे?",
                    options = listOf("कोई हल नहीं", "अद्वितीय (एक) हल", "अनंत हल", "दो हल"),
                    correctIndex = 1,
                    explanation = "जब a₁/a₂ ≠ b₁/b₂ होता है, तो दोनों रेखाएँ प्रतिच्छेदी होती हैं और केवल एक अद्वितीय हल मिलता है।"
                ),
                QuizQuestion(
                    id = "m10_7",
                    prompt = "समीकरण x + y = 14 तथा x − y = 4 का हल (x, y) क्या है?",
                    options = listOf("(9, 5)", "(5, 9)", "(10, 4)", "(8, 6)"),
                    correctIndex = 0,
                    explanation = "दोनों समीकरण जोड़ने पर 2x = 18 ⇒ x = 9, तथा y = 14 − 9 = 5।"
                ),
                QuizQuestion(
                    id = "m10_8",
                    prompt = "द्विघात समीकरण 2x² − 4x + 3 = 0 का विवेचक (Discriminant) क्या होगा?",
                    options = listOf("−8", "8", "40", "−4"),
                    correctIndex = 0,
                    explanation = "D = b² − 4ac = (−4)² − 4(2)(3) = 16 − 24 = −8।"
                ),
                QuizQuestion(
                    id = "m10_9",
                    prompt = "यदि द्विघात समीकरण ax² + bx + c = 0 के मूल समान हों, तो:",
                    options = listOf("b² − 4ac > 0", "b² − 4ac < 0", "b² − 4ac = 0", "b² + 4ac = 0"),
                    correctIndex = 2,
                    explanation = "जब विवेचक D = b² − 4ac = 0 होता है, तब दोनों मूल वास्तविक और बराबर होते हैं।"
                ),
                QuizQuestion(
                    id = "m10_10",
                    prompt = "समांतर श्रेणी (AP) 2, 7, 12, ... का 10वाँ पद क्या होगा?",
                    options = listOf("42", "45", "47", "52"),
                    correctIndex = 2,
                    explanation = "a = 2, d = 5; a₁₀ = a + 9d = 2 + 9×5 = 47।"
                ),
                QuizQuestion(
                    id = "m10_11",
                    prompt = "प्रथम 10 प्राकृत संख्याओं का योगफल क्या है?",
                    options = listOf("45", "50", "55", "60"),
                    correctIndex = 2,
                    explanation = "Sₙ = n(n+1)/2 = 10×11/2 = 55।"
                ),
                QuizQuestion(
                    id = "m10_12",
                    prompt = "सभी वृत्त आपस में कैसे होते हैं?",
                    options = listOf("सर्वांगसम", "समरूप (Similar)", "असमरूप", "इनमें से कोई नहीं"),
                    correctIndex = 1,
                    explanation = "सभी वृत्तों का आकार एक जैसा होता है, अतः वे हमेशा समरूप (Similar) होते हैं।"
                ),
                QuizQuestion(
                    id = "m10_13",
                    prompt = "दो समरूप त्रिभुजों की भुजाओं का अनुपात 4 : 9 है, तो उनके क्षेत्रफलों का अनुपात क्या होगा?",
                    options = listOf("2 : 3", "4 : 9", "16 : 81", "81 : 16"),
                    correctIndex = 2,
                    explanation = "समरूप त्रिभुजों के क्षेत्रफलों का अनुपात संगत भुजाओं के वर्ग के अनुपात (4² : 9² = 16 : 81) के बराबर होता है।"
                ),
                QuizQuestion(
                    id = "m10_14",
                    prompt = "बिंदु (−3, 5) किस चतुर्थांश (Quadrant) में स्थित है?",
                    options = listOf("प्रथम", "द्वितीय", "तृतीय", "चतुर्थ"),
                    correctIndex = 1,
                    explanation = "x ऋणात्मक (−) और y धनात्मक (+) होने पर बिंदु द्वितीय चतुर्थांश में होता है।"
                ),
                QuizQuestion(
                    id = "m10_15",
                    prompt = "बिंदु (4, 3) की मूल बिंदु (0, 0) से दूरी कितनी है?",
                    options = listOf("5 इकाई", "7 इकाई", "1 इकाई", "25 इकाई"),
                    correctIndex = 0,
                    explanation = "दूरी = √(4² + 3²) = √(16 + 9) = √25 = 5 इकाई।"
                ),
                QuizQuestion(
                    id = "m10_16",
                    prompt = "बिंदुओं (2, 4) और (6, 8) को मिलाने वाले रेखाखंड का मध्य-बिंदु क्या होगा?",
                    options = listOf("(4, 6)", "(8, 12)", "(3, 5)", "(2, 2)"),
                    correctIndex = 0,
                    explanation = "मध्य-बिंदु = ((2+6)/2, (4+8)/2) = (4, 6)।"
                ),
                QuizQuestion(
                    id = "m10_17",
                    prompt = "sec²θ − tan²θ का मान किसके बराबर होता है?",
                    options = listOf("0", "1", "−1", "2"),
                    correctIndex = 1,
                    explanation = "त्रिकोणमितीय सर्वसमिका के अनुसार 1 + tan²θ = sec²θ ⇒ sec²θ − tan²θ = 1।"
                ),
                QuizQuestion(
                    id = "m10_18",
                    prompt = "sin 60° का सही मान क्या होता है?",
                    options = listOf("1/2", "1/√2", "√3/2", "1"),
                    correctIndex = 2,
                    explanation = "मानक त्रिकोणमितीय सारणी के अनुसार sin 60° = √3/2 होता है।"
                ),
                QuizQuestion(
                    id = "m10_19",
                    prompt = "यदि tan A = 3/4 हो, तो sin A का मान क्या होगा (जहाँ A न्यून कोण है)?",
                    options = listOf("4/5", "3/5", "5/3", "4/3"),
                    correctIndex = 1,
                    explanation = "लंब = 3, आधार = 4 ⇒ कर्ण = √(3² + 4²) = 5, अतः sin A = 3/5।"
                ),
                QuizQuestion(
                    id = "m10_20",
                    prompt = "बाह्य बिंदु से किसी वृत्त पर अधिक से अधिक कितनी स्पर्श रेखाएँ खींची जा सकती हैं?",
                    options = listOf("1", "2", "3", "अनंत"),
                    correctIndex = 1,
                    explanation = "किसी बाहरी बिंदु से एक वृत्त पर ठीक दो बराबर लंबाई की स्पर्श रेखाएँ खींची जा सकती हैं।"
                ),
                QuizQuestion(
                    id = "m10_21",
                    prompt = "अर्धवृत्त का कोण कितने डिग्री का होता है?",
                    options = listOf("45°", "60°", "90°", "180°"),
                    correctIndex = 2,
                    explanation = "अर्धवृत्त में बना कोई भी कोण समकोण (90°) होता है।"
                ),
                QuizQuestion(
                    id = "m10_22",
                    prompt = "r त्रिज्या और h ऊँचाई वाले शंकु का आयतन क्या होता है?",
                    options = listOf("πr²h", "(1/3)πr²h", "(2/3)πr³", "2πrh"),
                    correctIndex = 1,
                    explanation = "शंकु का आयतन बेलन के आयतन का एक-तिहाई अर्थात (1/3)πr²h होता है।"
                ),
                QuizQuestion(
                    id = "m10_23",
                    prompt = "आँकड़ों 2, 5, 7, 5, 3, 5, 9 का बहुलक (Mode) क्या होगा?",
                    options = listOf("2", "5", "7", "9"),
                    correctIndex = 1,
                    explanation = "सबसे अधिक बार (3 बार) आने वाला मान 5 है, इसलिए बहुलक = 5।"
                ),
                QuizQuestion(
                    id = "m10_24",
                    prompt = "किसी निश्चित घटना की प्रायिकता (Probability) कितनी होती है?",
                    options = listOf("0", "0.5", "1", "−1"),
                    correctIndex = 2,
                    explanation = "निश्चित घटना की प्रायिकता 1 और असंभव घटना की प्रायिकता 0 होती है।"
                ),
                QuizQuestion(
                    id = "m10_25",
                    prompt = "एक पासा फेंकने पर सम संख्या आने की प्रायिकता क्या होगी?",
                    options = listOf("1/6", "1/3", "1/2", "2/3"),
                    correctIndex = 2,
                    explanation = "पासे पर सम संख्याएँ (2, 4, 6) कुल 3 हैं; प्रायिकता = 3/6 = 1/2।"
                )
            )
        ),
        QuizSet(
            id = "bseb_10_science_bank",
            title = "Class 10th Science Question Bank (25 Qs)",
            subject = "Science",
            classBand = "Class 10",
            testType = "TEST_SERIES",
            durationMinutes = 25,
            difficulty = "Bihar Board Matric",
            questions = listOf(
                QuizQuestion(
                    id = "s10_1",
                    prompt = "प्रकाश के परावर्तन के कितने नियम होते हैं?",
                    options = listOf("1", "2", "3", "4"),
                    correctIndex = 1,
                    explanation = "परावर्तन के दो नियम हैं: (i) ∠i = ∠r, (ii) आपतित किरण, परावर्तित किरण और अभिलंब एक ही तल में होते हैं।"
                ),
                QuizQuestion(
                    id = "s10_2",
                    prompt = "दाढ़ी बनाने (Shaving) में किस प्रकार के दर्पण का उपयोग होता है?",
                    options = listOf("समतल दर्पण", "उत्तल दर्पण", "अवतल दर्पण", "इनमें से कोई नहीं"),
                    correctIndex = 2,
                    explanation = "अवतल दर्पण फोकस के अंदर रखी वस्तु का सीधा और बड़ा प्रतिबिंब बनाता है।"
                ),
                QuizQuestion(
                    id = "s10_3",
                    prompt = "लेंस की क्षमता (Power of lens) का SI मात्रक क्या होता है?",
                    options = listOf("मीटर", "डायोप्टर (Dioptre)", "वाट", "सेंटीमीटर"),
                    correctIndex = 1,
                    explanation = "लेंस की क्षमता P = 1/f (मीटर में) का SI मात्रक डायोप्टर (D) है।"
                ),
                QuizQuestion(
                    id = "s10_4",
                    prompt = "स्वस्थ मानव नेत्र के लिए स्पष्ट दर्शन की न्यूनतम दूरी कितनी होती है?",
                    options = listOf("25 मीटर", "2.5 सेमी", "25 सेमी", "अनंत"),
                    correctIndex = 2,
                    explanation = "सामान्य मानव आँख के लिए निकट बिंदु की दूरी 25 सेमी होती है।"
                ),
                QuizQuestion(
                    id = "s10_5",
                    prompt = "निकट दृष्टि दोष (Myopia) के निवारण के लिए किस लेंस का उपयोग किया जाता है?",
                    options = listOf("उत्तल लेंस", "अवतल लेंस", "बेलनाकार लेंस", "समतल काँच"),
                    correctIndex = 1,
                    explanation = "निकट दृष्टि दोष को ठीक करने के लिए अपसारी अर्थात अवतल लेंस का प्रयोग किया जाता है।"
                ),
                QuizQuestion(
                    id = "s10_6",
                    prompt = "विद्युत प्रतिरोध (Resistance) का SI मात्रक क्या है?",
                    options = listOf("एम्पियर", "वोल्ट", "ओम (Ω)", "कूलॉम"),
                    correctIndex = 2,
                    explanation = "ओम के नियम (R = V/I) के अनुसार प्रतिरोध का मात्रक ओम (Ω) है।"
                ),
                QuizQuestion(
                    id = "s10_7",
                    prompt = "विद्युत फ्यूज विद्युत धारा के किस सिद्धांत पर कार्य करता है?",
                    options = listOf("ऊष्मीय प्रभाव", "चुंबकीय प्रभाव", "रासायनिक प्रभाव", "प्रकाशीय प्रभाव"),
                    correctIndex = 0,
                    explanation = "अधिक धारा प्रवाहित होने पर जूल के ऊष्मीय प्रभाव से फ्यूज तार पिघलकर परिपथ सुरक्षित रखता है।"
                ),
                QuizQuestion(
                    id = "s10_8",
                    prompt = "विद्युत जनित्र (Generator) किस सिद्धांत पर कार्य करता है?",
                    options = listOf("ओम का नियम", "विद्युत-चुंबकीय प्रेरण", "फैराडे का अपघटन नियम", "आर्किमिडीज सिद्धांत"),
                    correctIndex = 1,
                    explanation = "जनित्र माइकल फैराडे के विद्युत-चुंबकीय प्रेरण के सिद्धांत पर यांत्रिक ऊर्जा को विद्युत ऊर्जा में बदलता है।"
                ),
                QuizQuestion(
                    id = "s10_9",
                    prompt = "भारत में घरेलू प्रत्यावर्ती धारा (AC) की आवृत्ति कितनी होती है?",
                    options = listOf("50 Hz", "60 Hz", "100 Hz", "220 Hz"),
                    correctIndex = 0,
                    explanation = "भारत में घरेलू AC विद्युत आपूर्ति 220 V और 50 Hz आवृत्ति पर होती है।"
                ),
                QuizQuestion(
                    id = "s10_10",
                    prompt = "CaCO₃ → CaO + CO₂ किस प्रकार की रासायनिक अभिक्रिया है?",
                    options = listOf("संयोजन", "वियोजन (Decomposition)", "विस्थापन", "द्विविस्थापन"),
                    correctIndex = 1,
                    explanation = "यहाँ एकल अभिकारक CaCO₃ टूटकर दो उत्पाद बना रहा है, अतः यह वियोजन अभिक्रिया है।"
                ),
                QuizQuestion(
                    id = "s10_11",
                    prompt = "अम्ल नीले लिटमस पत्र को किस रंग में बदल देता है?",
                    options = listOf("हरा", "पीला", "लाल", "काला"),
                    correctIndex = 2,
                    explanation = "अम्ल (Acid) नीले लिटमस को लाल कर देता है, जबकि क्षार लाल लिटमस को नीला करता है।"
                ),
                QuizQuestion(
                    id = "s10_12",
                    prompt = "बेकिंग सोडा (खाने वाला सोडा) का रासायनिक सूत्र क्या है?",
                    options = listOf("Na₂CO₃", "NaHCO₃", "CaOCl₂", "NaOH"),
                    correctIndex = 1,
                    explanation = "सोडियम हाइड्रोजन कार्बोनेट (NaHCO₃) को बेकिंग सोडा कहा जाता है।"
                ),
                QuizQuestion(
                    id = "s10_13",
                    prompt = "कमरे के ताप पर द्रव अवस्था में पाई जाने वाली धातु कौन-सी है?",
                    options = listOf("सोडियम", "पारा (Mercury)", "ब्रोमीन", "ताँबा"),
                    correctIndex = 1,
                    explanation = "पारा (Hg) एकमात्र धातु है जो कमरे के ताप पर द्रव अवस्था में रहती है (ब्रोमीन अधातु है)।"
                ),
                QuizQuestion(
                    id = "s10_14",
                    prompt = "बॉक्साइट किस धातु का प्रमुख अयस्क (Ore) है?",
                    options = listOf("लोहा", "ताँबा", "एल्युमिनियम", "जस्ता"),
                    correctIndex = 2,
                    explanation = "बॉक्साइट (Al₂O₃·2H₂O) एल्युमिनियम का मुख्य अयस्क है।"
                ),
                QuizQuestion(
                    id = "s10_15",
                    prompt = "एल्केन (Alkane) का सामान्य सूत्र क्या होता है?",
                    options = listOf("CₙH₂ₙ", "CₙH₂ₙ₊₂", "CₙH₂ₙ₋₂", "CₙH₂ₙ₊₁"),
                    correctIndex = 1,
                    explanation = "संतृप्त हाइड्रोकार्बन एल्केन का सामान्य सूत्र CₙH₂ₙ₊₂ होता है (जैसे CH₄, C₂H₆)।"
                ),
                QuizQuestion(
                    id = "s10_16",
                    prompt = "कार्बन की परमाणु संख्या कितनी होती है?",
                    options = listOf("4", "6", "8", "12"),
                    correctIndex = 1,
                    explanation = "कार्बन (C) का परमाणु क्रमांक 6 और संयोजकता 4 होती है।"
                ),
                QuizQuestion(
                    id = "s10_17",
                    prompt = "स्वपोषी पोषण (Autotrophic nutrition) के लिए क्या आवश्यक है?",
                    options = listOf("CO₂ तथा जल", "क्लोरोफिल", "सूर्य का प्रकाश", "उपरोक्त सभी"),
                    correctIndex = 3,
                    explanation = "हरे पौधों में प्रकाश संश्लेषण के लिए CO₂, जल, क्लोरोफिल और सूर्य का प्रकाश सभी आवश्यक हैं।"
                ),
                QuizQuestion(
                    id = "s10_18",
                    prompt = "मनुष्य के हृदय में कितने कोष्ठ (Chambers) होते हैं?",
                    options = listOf("2", "3", "4", "6"),
                    correctIndex = 2,
                    explanation = "मानव हृदय में 4 कोष्ठ होते हैं: दो आलिंद और दो निलय।"
                ),
                QuizQuestion(
                    id = "s10_19",
                    prompt = "पौधों में जल एवं खनिज लवण का परिवहन किस ऊतक द्वारा होता है?",
                    options = listOf("फ्लोएम", "जाइलम (Xylem)", "कॉर्टेक्स", "रंध्र"),
                    correctIndex = 1,
                    explanation = "जाइलम जड़ों से पत्तियों तक जल पहुँचाता है, जबकि फ्लोएम भोजन का संवहन करता है।"
                ),
                QuizQuestion(
                    id = "s10_20",
                    prompt = "वृक्क (Kidney) की संरचनात्मक एवं क्रियात्मक इकाई को क्या कहते हैं?",
                    options = listOf("न्यूरॉन", "नेफ्रॉन (Nephron)", "बोमेन संपुट", "ग्लोमेरुलस"),
                    correctIndex = 1,
                    explanation = "प्रत्येक वृक्क में लाखों नेफ्रॉन होते हैं जो रक्त छानकर मूत्र निर्माण करते हैं।"
                ),
                QuizQuestion(
                    id = "s10_21",
                    prompt = "इंसुलिन की कमी से कौन-सा रोग होता है?",
                    options = listOf("घेंघा", "मधुमेह (Diabetes)", "बौनापन", "रतौंधी"),
                    correctIndex = 1,
                    explanation = "अग्नाशय से स्रावित इंसुलिन हार्मोन की कमी से रक्त में शर्करा बढ़कर मधुमेह रोग होता है।"
                ),
                QuizQuestion(
                    id = "s10_22",
                    prompt = "दो तंत्रिका कोशिकाओं के मध्य खाली स्थान को क्या कहते हैं?",
                    options = listOf("द्रुमिका", "सिनेप्स (Synapse)", "एक्सॉन", "आवेग"),
                    correctIndex = 1,
                    explanation = "दो न्यूरॉनों के बीच के सूक्ष्म संपर्क स्थल को सिनेप्स कहते हैं।"
                ),
                QuizQuestion(
                    id = "s10_23",
                    prompt = "आनुवंशिकता का जनक (Father of Genetics) किसे कहा जाता है?",
                    options = listOf("चार्ल्स डार्विन", "ग्रेगर जॉन मेंडल", "लैमार्क", "अरस्तू"),
                    correctIndex = 1,
                    explanation = "ग्रेगर मेंडल ने मटर के पौधे पर प्रयोग करके आनुवंशिकता के नियम दिए।"
                ),
                QuizQuestion(
                    id = "s10_24",
                    prompt = "पुष्प का नर जनन अंग क्या कहलाता है?",
                    options = listOf("स्त्रीकेसर", "पुंकेसर (Stamen)", "पंखुड़ी", "बाह्यदल"),
                    correctIndex = 1,
                    explanation = "पुंकेसर में परागकोष होता है जहाँ परागकण बनते हैं।"
                ),
                QuizQuestion(
                    id = "s10_25",
                    prompt = "ओजोन परत (O₃) किस हानिकारक विकिरण से पृथ्वी की रक्षा करती है?",
                    options = listOf("अवरक्त किरणें", "पराबैंगनी (UV) किरणें", "एक्स-रे", "रेडियो तरंगें"),
                    correctIndex = 1,
                    explanation = "समताप मंडल में स्थित ओजोन परत सूर्य की हानिकारक पराबैंगनी (UV) किरणों को अवशोषित करती है।"
                )
            )
        )
    )
}
