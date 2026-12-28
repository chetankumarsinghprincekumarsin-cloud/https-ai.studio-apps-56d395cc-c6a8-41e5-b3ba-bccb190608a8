package com.example.data.repository

import com.example.data.local.AiJobEntity
import com.example.data.model.Board
import com.example.data.model.ChapterContent
import com.example.data.model.ExamYearHelper
import com.example.data.model.GuessQuestion
import com.example.data.model.StudyTest
import com.example.data.model.StructuredAnswer
import com.example.data.model.SyllabusEdition
import com.example.data.model.TestKind
import com.example.data.model.TestQuestion

object NcertSeedCatalog {

    val allBoards = Board.entries
    val allClasses = (5..12).toList()

    fun subjectsForClass(classLevel: Int): List<String> = when (classLevel) {
        in 5..8 -> listOf("विज्ञान", "गणित", "सामाजिक विज्ञान", "हिन्दी", "संस्कृत")
        9, 10 -> listOf("विज्ञान", "गणित", "सामाजिक विज्ञान", "हिन्दी", "संस्कृत")
        11, 12 -> listOf("भौतिक विज्ञान", "रसायन विज्ञान", "जीव विज्ञान", "गणित", "हिन्दी", "इतिहास")
        else -> listOf("विज्ञान", "गणित", "हिन्दी")
    }

    fun chaptersFor(classLevel: Int, subject: String): List<ChapterContent> {
        val exact = detailedChapters.filter { it.classLevel == classLevel && it.subject == subject }
        if (exact.isNotEmpty()) return exact

        val examYear = ExamYearHelper.currentTargetExamYear()
        val pyqRange = ExamYearHelper.tenYearPyqShortRange(examYear)
        val prefix = "c${classLevel}_${subject.hashCode().toUInt()}"
        val topics = topicNamesFor(classLevel, subject)
        return topics.mapIndexed { idx, topic ->
            ChapterContent(
                id = "${prefix}_ch${idx + 1}",
                classLevel = classLevel,
                subject = subject,
                chapterNumber = idx + 1,
                title = topic.first,
                subtitle = topic.second,
                isFreeDefault = idx == 0,
                examYear = examYear,
                lineByLineText = listOf(
                    "पाठ परिचय: ${topic.first} कक्षा $classLevel के $subject पाठ्यक्रम (NCERT आधिकारिक पुस्तक) का आधारभूत अध्याय है।",
                    "मूल सिद्धांत: इस अध्याय के मुख्य नियम परीक्षा $examYear में परिभाषा, चित्र या उदाहरण के रूप में पूछे जाते हैं।",
                    "व्यावहारिक अनुप्रयोग: ${topic.second} का उपयोग बोर्ड परीक्षा के लघु और दीर्घ उत्तरीय प्रश्नों में होता है।",
                ),
                simpleExplanation = listOf(
                    "आसान भाषा में समझें: ${topic.first} को छोटे-छोटे बिंदुओं में बाँटकर याद रखें। पहले मुख्य परिभाषा लिखें, फिर एक सरल उदाहरण दें।",
                    "बोर्ड कॉपी टिप: नीली स्याही से मुख्य उत्तर बिंदुवार लिखें और अंत में 2–3 कीवर्ड्स अवश्य जोड़ें।",
                ),
                formulaNotes = listOf(
                    StructuredAnswer(
                        question = "${topic.first} — मुख्य फ़ॉर्मूलेशन व शॉर्ट नोट्स",
                        directAnswer = "त्वरित सूत्र/नियम कार्ड (${topic.second})",
                        bulletPoints = listOf(
                            "मूल परिभाषा को केवल 1–2 पंक्तियों में याद रखें।",
                            "सभी मात्रक, संकेत और मुख्य शब्दों को अलग बॉक्स में लिखें।",
                            "परीक्षा से 1 दिन पहले केवल इसी फ़ॉर्मूला शीट का रिविज़न करें।",
                        ),
                        formulaOrExample = "सूत्र/नियम सारांश: ${topic.first} → परिभाषा + कारण + उदाहरण",
                        keywords = listOf("Notes Formulation", "Quick Revision", "$examYear"),
                        marks = 0,
                        sectionType = "अलग फ़ॉर्मूला शीट",
                    ),
                ),
                intextQuestions = listOf(
                    StructuredAnswer(
                        question = "पाठ के बीच प्रश्न: '${topic.first}' का दैनिक जीवन में एक मुख्य महत्व लिखिए।",
                        directAnswer = "${topic.first} हमारे दैनिक अध्ययन और व्यावहारिक समझ को सरल, तर्कसंगत और सटीक बनाता है।",
                        bulletPoints = listOf(
                            "यह विषय की आधारभूत अवधारणा को स्पष्ट करता है।",
                            "आगे के अध्यायों को समझने में इसकी सीधी भूमिका होती है।",
                        ),
                        formulaOrExample = "उदाहरण: ${topic.second} से जुड़ी सामान्य घटनाएँ।",
                        keywords = listOf(topic.first, "अवधारणा", "NCERT $examYear"),
                        marks = 2,
                        sectionType = "पाठ के बीच के प्रश्न",
                    ),
                ),
                exerciseQuestions = listOf(
                    StructuredAnswer(
                        question = "अभ्यास प्रश्न: ${topic.first} की प्रमुख विशेषताएँ बिंदुवार लिखिए।",
                        directAnswer = "${topic.first} को मुख्यतः तीन सरल पहलुओं से समझा जा सकता है:",
                        bulletPoints = listOf(
                            "पहला पहलू: परिभाषा और मूल उद्देश्य स्पष्ट होना चाहिए।",
                            "दूसरा पहलू: सूत्र, नियम या ऐतिहासिक क्रम को सटीक लिखें।",
                            "तीसरा पहलू: वास्तविक जीवन का एक उपयुक्त उदाहरण जोड़ें।",
                        ),
                        formulaOrExample = "मुख्य संदर्भ: एनसीईआरटी कक्षा $classLevel ($subject)",
                        keywords = listOf("परिभाषा", "उदाहरण", "मुख्य नियम"),
                        marks = 3,
                        sectionType = "अभ्यास प्रश्न-उत्तर",
                    ),
                ),
                modelSetQuestions = listOf(
                    StructuredAnswer(
                        question = "मॉडल सेट प्रश्न ($examYear): ${topic.first} पर संक्षिप्त टिप्पणी लिखिए।",
                        directAnswer = "${topic.first} परीक्षा $examYear के लिए अति महत्वपूर्ण विषय है।",
                        bulletPoints = listOf(
                            "संक्षेप में मूल अर्थ बताएँ।",
                            "दो महत्वपूर्ण उपयोग या परिणाम लिखें।",
                            "अंत में निष्कर्ष एक पंक्ति में लिखें।",
                        ),
                        formulaOrExample = "टिप: चित्र/रेखाचित्र होने पर पेंसिल से स्वच्छ बनाएँ।",
                        keywords = listOf("मॉडल सेट $examYear", topic.first),
                        marks = 3,
                        sectionType = "मॉडल सेट",
                    ),
                ),
                importantAndPyq = listOf(
                    GuessQuestion(
                        id = "${prefix}_pyq_${idx + 1}",
                        board = Board.BSEB,
                        classLevel = classLevel,
                        subject = subject,
                        sectionName = "Important एवं 10 साल PYQ ($pyqRange)",
                        questionText = "${topic.first} से संबंधित मुख्य नियम लिखिए तथा एक उदाहरण दीजिए।",
                        askedCountLast10Years = 5 + (idx % 4),
                        expectedMarks = 2 + (idx % 2) * 3,
                        sourceTag = "10 साल PYQ + मॉडल सेट",
                        examYear = examYear,
                        answer = StructuredAnswer(
                            question = "${topic.first} से संबंधित मुख्य नियम लिखिए तथा एक उदाहरण दीजिए।",
                            directAnswer = "${topic.first} का मुख्य नियम विषय के संतुलन व क्रम को स्पष्ट करता है।",
                            bulletPoints = listOf(
                                "नियम को एक सटीक वाक्य में लिखें।",
                                "मुख्य शर्तें या तत्व अलग-अलग बिंदु में लिखें।",
                                "सरल व स्पष्ट उदाहरण अवश्य दें।",
                            ),
                            formulaOrExample = "उदाहरण: पाठ्यपुस्तक का प्रमुख क्रियाकलाप।",
                            keywords = listOf("10 साल PYQ", "नियम", "उदाहरण"),
                            marks = 2 + (idx % 2) * 3,
                        ),
                    ),
                ),
            )
        }
    }

    private fun topicNamesFor(classLevel: Int, subject: String): List<Pair<String, String>> = when (subject) {
        "विज्ञान" -> if (classLevel <= 8) listOf(
            "भोजन एवं इसके घटक" to "संतुलित आहार, विटामिन और पोषण",
            "पौधों और जंतुओं में विविधता" to "आवास, अनुकूलन और संरक्षण",
            "बल, दाब और गति" to "संपर्क बल, असंपर्क बल और घर्षण",
            "प्रकाश एवं परावर्तन" to "दर्पण, छाया और प्रकाश की चाल",
        ) else listOf(
            "हमारे आस-पास के पदार्थ" to "ठोस, द्रव, गैस और वाष्पीकरण",
            "परमाणु एवं अणु" to "रासायनिक संयोजन के नियम और मोल",
            "गति तथा बल के नियम" to "न्यूटन के तीनों नियम और संवेग",
        )
        "गणित" -> listOf(
            "वास्तविक संख्याएँ और परिमेय संख्याएँ" to "संख्या रेखा, LCM-HCF और गुणनखंड",
            "बहुपद एवं रैखिक समीकरण" to "बीजीय व्यंजक और ग्राफीय हल",
            "त्रिभुज एवं क्षेत्रमिति" to "पाइथागोरस प्रमेय, परिमाप और क्षेत्रफल",
            "सांख्यिकी एवं प्रायिकता" to "माध्य, माध्यिका, बहुलक और संभावना",
        )
        "सामाजिक विज्ञान", "इतिहास" -> listOf(
            "भारत में राष्ट्रवाद" to "असहयोग आंदोलन, दांडी यात्रा और सत्याग्रह",
            "संसाधन और विकास" to "मृदा, जल और वन संसाधनों का संरक्षण",
            "लोकतंत्र और अधिकार" to "संविधान, मौलिक अधिकार और स्थानीय शासन",
        )
        "भौतिक विज्ञान" -> listOf(
            "विद्युत आवेश तथा क्षेत्र" to "कूलॉम का नियम और गॉस प्रमेय",
            "विद्युत धारा एवं ओम का नियम" to "किरचॉफ के नियम और व्हीटस्टोन सेतु",
            "किरण प्रकाशिकी" to "लेंस सूत्र, प्रिज्म और पूर्ण आंतरिक परावर्तन",
        )
        "रसायन विज्ञान" -> listOf(
            "विलयन एवं सांद्रता" to "मोलरता, राउल्ट का नियम और अणुसंख्य गुणधर्म",
            "विद्युत रसायन" to "नर्नस्ट समीकरण और चालकता",
            "रासायनिक बलगतिकी" to "अभिक्रिया की कोटि और दर स्थिरांक",
        )
        "जीव विज्ञान" -> listOf(
            "पुष्पी पादपों में लैंगिक जनन" to "परागण, निषेचन और भ्रूण विकास",
            "वंशागति तथा विविधता के सिद्धांत" to "मेंडल के नियम और गुणसूत्र",
            "जैव प्रौद्योगिकी के सिद्धांत" to "रिकॉम्बिनेंट DNA और PCR तकनीक",
        )
        "संस्कृत" -> listOf(
            "सुभाषितानि एवं नीति श्लोकाः" to "अर्थ, भावार्थ और प्रश्न-उत्तर",
            "संधि और समास परिचय" to "स्वर, व्यंजन संधि व प्रमुख समास",
            "पत्र लेखन एवं अनुच्छेद" to "संस्कृत आवेदन पत्र और सरल अनुवाद",
        )
        else -> listOf(
            "गद्य खंड — महत्वपूर्ण पाठ व व्याख्या" to "संदर्भ सहित व्याख्या और पात्र परिचय",
            "पद्य खंड — भावार्थ एवं अलंकार" to "प्रमुख कवियों की रचनाएँ और छंद",
            "व्याकरण एवं निबंध लेखन" to "संधि, समास, मुहावरे व औपचारिक पत्र",
        )
    }

    private val detailedChapters: List<ChapterContent> = listOf(
        ChapterContent(
            id = "c10_sci_ch1",
            classLevel = 10,
            subject = "विज्ञान",
            chapterNumber = 1,
            title = "रासायनिक अभिक्रियाएँ एवं समीकरण",
            subtitle = "संयोजन, वियोजन, विस्थापन, द्विविस्थापन और रेडॉक्स अभिक्रिया",
            isFreeDefault = true,
            lineByLineText = listOf(
                "जब दो या दो से अधिक पदार्थ मिलकर नए गुणधर्म वाले नए पदार्थ का निर्माण करते हैं, तो इसे रासायनिक अभिक्रिया कहते हैं। जैसे — मैग्नीशियम रिबन का वायु में जलकर श्वेत चूर्ण (MgO) बनाना।",
                "रासायनिक अभिक्रिया में भाग लेने वाले पदार्थ 'अभिकारक' और परिणामस्वरूप बनने वाले नए पदार्थ 'उत्पाद' कहलाते हैं।",
                "द्रव्यमान संरक्षण नियम के अनुसार द्रव्यमान का न तो निर्माण होता है और न विनाश। इसलिए समीकरण संतुलित करना अनिवार्य है।",
                "संयोजन अभिक्रिया में दो या अधिक अभिकारक मिलकर एकल उत्पाद बनाते हैं: CaO + H₂O → Ca(OH)₂ + ऊष्मा।",
                "वियोजन अभिक्रिया में एकल अभिकारक ऊष्मा, प्रकाश या विद्युत ऊर्जा से टूटकर छोटे उत्पाद बनाता है।",
                "ऑक्सीकरण (उपचयन) और अपचयन जब एक साथ हों तो उसे रेडॉक्स अभिक्रिया कहते हैं।",
            ),
            simpleExplanation = listOf(
                "दैनिक उदाहरण: दूध से दही बनना, लोहे पर जंग लगना, भोजन का पचना और श्वसन — सभी रासायनिक अभिक्रियाएँ हैं।",
                "शॉर्ट ट्रिक: संयोजन = जुड़ना (A+B→AB), वियोजन = टूटना (AB→A+B), विस्थापन = अधिक क्रियाशील तत्व की जगह बदली।",
                "बचाव: लोहे पर पेंट/जस्तीकरण से संक्षारण और चिप्स की थैली में नाइट्रोजन गैस से विकृतगंधिता रुकती है।",
            ),
            formulaNotes = listOf(
                StructuredAnswer(
                    question = "अध्याय 1 — मुख्य समीकरण व सूत्र फ़ॉर्मूलेशन शीट",
                    directAnswer = "सभी मुख्य संतुलित रासायनिक समीकरण एक जगह:",
                    bulletPoints = listOf(
                        "संयोजन: CaO + H₂O → Ca(OH)₂ + ऊष्मा",
                        "ऊष्मीय वियोजन: CaCO₃ —(ऊष्मा)→ CaO + CO₂",
                        "विस्थापन: Fe + CuSO₄ → FeSO₄ + Cu",
                        "रेडॉक्स: CuO + H₂ —(ऊष्मा)→ Cu + H₂O",
                        "श्वसन (ऊष्माक्षेपी): C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + ऊर्जा",
                    ),
                    formulaOrExample = "नियम: कुल अभिकारक द्रव्यमान = कुल उत्पाद द्रव्यमान",
                    keywords = listOf("Formula Sheet", "संतुलित समीकरण", "रेडॉक्स"),
                    marks = 0,
                    sectionType = "अलग फ़ॉर्मूला शीट",
                ),
            ),
            intextQuestions = listOf(
                StructuredAnswer(
                    question = "वायु में जलाने से पहले मैग्नीशियम रिबन को साफ़ क्यों किया जाता है?",
                    directAnswer = "मैग्नीशियम रिबन की सतह से मैग्नीशियम ऑक्साइड की परत हटाने के लिए इसे रेगमाल से साफ़ किया जाता है।",
                    bulletPoints = listOf(
                        "वायु में रखने पर ऑक्साइड की परत बन जाती है।",
                        "यह परत मैग्नीशियम को जलने से रोकती है।",
                    ),
                    formulaOrExample = "2Mg(s) + O₂(g) → 2MgO(s)",
                    keywords = listOf("मैग्नीशियम ऑक्साइड", "रेगमाल"),
                    marks = 2,
                    sectionType = "पाठ के बीच के प्रश्न",
                ),
            ),
            exerciseQuestions = listOf(
                StructuredAnswer(
                    question = "श्वसन को ऊष्माक्षेपी अभिक्रिया क्यों कहते हैं?",
                    directAnswer = "श्वसन में ग्लूकोज ऑक्सीजन से क्रिया कर ऊर्जा (ऊष्मा) मुक्त करता है, इसलिए यह ऊष्माक्षेपी अभिक्रिया है।",
                    bulletPoints = listOf(
                        "कार्बोहाइड्रेट पाचन के बाद ग्लूकोज में बदलते हैं।",
                        "ग्लूकोज + ऑक्सीजन → CO₂ + जल + ऊर्जा।",
                    ),
                    formulaOrExample = "C₆H₁₂O₆ + 6O₂ → 6CO₂ + 6H₂O + ऊर्जा",
                    keywords = listOf("ग्लूकोज", "ऊष्माक्षेपी"),
                    marks = 3,
                    sectionType = "अभ्यास प्रश्न-उत्तर",
                ),
                StructuredAnswer(
                    question = "वियोजन अभिक्रिया को संयोजन अभिक्रिया के विपरीत क्यों कहा जाता है?",
                    directAnswer = "संयोजन में पदार्थ जुड़कर एक उत्पाद बनाते हैं, जबकि वियोजन में एक अभिकारक टूटकर अनेक उत्पाद बनाता है।",
                    bulletPoints = listOf("संयोजन: A + B → AB", "वियोजन: AB → A + B"),
                    formulaOrExample = "CaCO₃ —(ऊष्मा)→ CaO + CO₂",
                    keywords = listOf("वियोजन", "संयोजन"),
                    marks = 3,
                    sectionType = "अभ्यास प्रश्न-उत्तर",
                ),
            ),
            modelSetQuestions = listOf(
                StructuredAnswer(
                    question = "संतुलित रासायनिक समीकरण किसे कहते हैं और यह क्यों आवश्यक है?",
                    directAnswer = "दोनों ओर प्रत्येक तत्व के परमाणुओं की संख्या बराबर होने पर समीकरण संतुलित कहलाता है।",
                    bulletPoints = listOf("द्रव्यमान संरक्षण नियम का पालन करने हेतु संतुलन ज़रूरी है।"),
                    formulaOrExample = "2H₂ + O₂ → 2H₂O",
                    keywords = listOf("द्रव्यमान संरक्षण", "संतुलित समीकरण"),
                    marks = 2,
                    sectionType = "मॉडल सेट",
                ),
            ),
            importantAndPyq = listOf(
                GuessQuestion(
                    id = "c10_sci_pyq1",
                    board = Board.BSEB,
                    classLevel = 10,
                    subject = "विज्ञान",
                    sectionName = "लघु उत्तरीय (10 साल PYQ)",
                    questionText = "रेडॉक्स अभिक्रिया से आप क्या समझते हैं? एक उदाहरण सहित समझाएँ।",
                    askedCountLast10Years = 8,
                    expectedMarks = 2,
                    sourceTag = "10 साल PYQ + मॉडल सेट",
                    answer = StructuredAnswer(
                        question = "रेडॉक्स अभिक्रिया से आप क्या समझते हैं?",
                        directAnswer = "जिस अभिक्रिया में उपचयन व अपचयन एक साथ हों, उसे रेडॉक्स अभिक्रिया कहते हैं।",
                        bulletPoints = listOf("CuO → Cu (अपचयन)", "H₂ → H₂O (उपचयन)"),
                        formulaOrExample = "CuO + H₂ —(ऊष्मा)→ Cu + H₂O",
                        keywords = listOf("उपचयन", "अपचयन", "रेडॉक्स"),
                        marks = 2,
                    ),
                ),
                GuessQuestion(
                    id = "c10_sci_pyq2",
                    board = Board.BSEB,
                    classLevel = 10,
                    subject = "विज्ञान",
                    sectionName = "वस्तुनिष्ठ (10 साल PYQ MCQ)",
                    questionText = "चिप्स की थैली में कौन-सी गैस भरी जाती है?",
                    askedCountLast10Years = 7,
                    expectedMarks = 1,
                    options = listOf("ऑक्सीजन", "नाइट्रोजन", "हाइड्रोजन", "क्लोरीन"),
                    correctOptionIndex = 1,
                    sourceTag = "10 साल PYQ (2017–2026)",
                    answer = StructuredAnswer(
                        question = "चिप्स की थैली में कौन-सी गैस भरी जाती है?",
                        directAnswer = "सही उत्तर: (B) नाइट्रोजन",
                        bulletPoints = listOf("यह वसा/तेल के उपचयन (विकृतगंधिता) को रोकती है।"),
                        keywords = listOf("नाइट्रोजन", "विकृतगंधिता"),
                        marks = 1,
                    ),
                ),
            ),
        ),
        ChapterContent(
            id = "c10_sci_ch2",
            classLevel = 10,
            subject = "विज्ञान",
            chapterNumber = 2,
            title = "अम्ल, क्षारक एवं लवण",
            subtitle = "pH स्केल, उदासीनीकरण, बेकिंग सोडा, धोने का सोडा और POP",
            isFreeDefault = false,
            lineByLineText = listOf(
                "अम्ल स्वाद में खट्टे होते हैं, नीला लिटमस लाल करते हैं और जलीय विलयन में H⁺ आयन देते हैं।",
                "क्षारक स्वाद में कड़वे होते हैं, लाल लिटमस नीला करते हैं और OH⁻ आयन देते हैं।",
                "pH स्केल 0–14 तक होता है। 7 उदासीन, <7 अम्लीय, >7 क्षारीय।",
            ),
            simpleExplanation = listOf(
                "ट्रिक 'अनिल': अ = अम्ल, नी = नीला को, ल = लाल करे।",
                "POP में पानी मिलाने पर कठोर जिप्सम बनता है।",
            ),
            formulaNotes = listOf(
                StructuredAnswer(
                    question = "अध्याय 2 — प्रमुख रासायनिक सूत्र शीट",
                    directAnswer = "बोर्ड परीक्षा में हर साल पूछे जाने वाले 5 सूत्र:",
                    bulletPoints = listOf(
                        "विरंजक चूर्ण (Bleaching Powder): CaOCl₂",
                        "बेकिंग सोडा: NaHCO₃",
                        "धोने का सोडा: Na₂CO₃·10H₂O",
                        "प्लास्टर ऑफ पेरिस (POP): CaSO₄·½H₂O",
                        "जिप्सम: CaSO₄·2H₂O",
                    ),
                    formulaOrExample = "उदासीनीकरण: अम्ल + क्षारक → लवण + जल",
                    keywords = listOf("POP", "CaOCl₂", "pH स्केल"),
                    marks = 0,
                    sectionType = "अलग फ़ॉर्मूला शीट",
                ),
            ),
            intextQuestions = listOf(
                StructuredAnswer(
                    question = "अम्ल का जलीय विलयन क्यों विद्युत का चालन करता है?",
                    directAnswer = "जल में घुलकर अम्ल मुक्त H⁺ आयन बनाते हैं जो विद्युत चालन करते हैं।",
                    bulletPoints = listOf("मुक्त आयन आवेश वाहक होते हैं।"),
                    formulaOrExample = "HCl + H₂O → H₃O⁺ + Cl⁻",
                    keywords = listOf("H⁺ आयन", "विद्युत चालन"),
                    marks = 2,
                    sectionType = "पाठ के बीच के प्रश्न",
                ),
            ),
            exerciseQuestions = listOf(
                StructuredAnswer(
                    question = "प्लास्टर ऑफ पेरिस को आर्द्र-रोधी बर्तन में क्यों रखा जाना चाहिए?",
                    directAnswer = "नमी पाकर POP कठोर जिप्सम में बदल जाता है।",
                    bulletPoints = listOf("कठोर बनने पर यह साँचे में ढलने लायक नहीं रहता।"),
                    formulaOrExample = "CaSO₄·½H₂O + 1½H₂O → CaSO₄·2H₂O",
                    keywords = listOf("POP", "जिप्सम"),
                    marks = 2,
                    sectionType = "अभ्यास प्रश्न-उत्तर",
                ),
            ),
            modelSetQuestions = listOf(
                StructuredAnswer(
                    question = "विरंजक चूर्ण के दो उपयोग लिखिए।",
                    directAnswer = "सूती वस्त्र विरंजन एवं पेयजल को रोगाणुमुक्त करने में।",
                    bulletPoints = listOf("कागज़ की लुगदी के विरंजन में।"),
                    formulaOrExample = "सूत्र: CaOCl₂",
                    keywords = listOf("CaOCl₂", "विरंजन"),
                    marks = 2,
                    sectionType = "मॉडल सेट",
                ),
            ),
            importantAndPyq = listOf(
                GuessQuestion(
                    id = "c10_sci_ch2_pyq1",
                    board = Board.BSEB,
                    classLevel = 10,
                    subject = "विज्ञान",
                    sectionName = "लघु उत्तरीय (10 साल PYQ)",
                    questionText = "उदासीनीकरण अभिक्रिया क्या है? एक उदाहरण दीजिए।",
                    askedCountLast10Years = 7,
                    expectedMarks = 2,
                    sourceTag = "10 साल PYQ + मॉडल सेट",
                    answer = StructuredAnswer(
                        question = "उदासीनीकरण अभिक्रिया क्या है?",
                        directAnswer = "अम्ल एवं क्षारक की क्रिया से लवण तथा जल बनने को उदासीनीकरण कहते हैं।",
                        bulletPoints = listOf("NaOH + HCl → NaCl + H₂O"),
                        formulaOrExample = "अम्ल + क्षारक → लवण + जल",
                        keywords = listOf("उदासीनीकरण", "लवण"),
                        marks = 2,
                    ),
                ),
            ),
        ),
        ChapterContent(
            id = "c10_sci_ch3",
            classLevel = 10,
            subject = "विज्ञान",
            chapterNumber = 3,
            title = "प्रकाश — परावर्तन तथा अपवर्तन",
            subtitle = "गोलीय दर्पण, लेंस सूत्र, आवर्धन और स्नेल का नियम",
            isFreeDefault = false,
            lineByLineText = listOf(
                "परावर्तन के नियम: आपतन कोण = परावर्तन कोण (∠i = ∠r)।",
                "दर्पण सूत्र: 1/f = 1/v + 1/u और लेंस सूत्र: 1/f = 1/v − 1/u।",
                "लेंस की क्षमता का मात्रक डाइऑप्टर (D) है, P = 1/f(m)।",
            ),
            simpleExplanation = listOf(
                "उत्तल दर्पण का दृष्टि क्षेत्र बड़ा होने से वाहनों के साइड मिरर में इसका उपयोग होता है।",
            ),
            formulaNotes = listOf(
                StructuredAnswer(
                    question = "अध्याय 3 — प्रकाशिकी फ़ॉर्मूला शीट",
                    directAnswer = "आंकिक प्रश्नों के सभी आवश्यक सूत्र:",
                    bulletPoints = listOf(
                        "फोकस दूरी: f = R / 2",
                        "दर्पण सूत्र: 1/f = 1/v + 1/u",
                        "लेंस सूत्र: 1/f = 1/v − 1/u",
                        "आवर्धन (दर्पण): m = −v / u | (लेंस): m = v / u",
                        "क्षमता: P = 1 / f (मीटर में), मात्रक = डाइऑप्टर (D)",
                    ),
                    formulaOrExample = "स्नेल का नियम: n = sin i / sin r",
                    keywords = listOf("दर्पण सूत्र", "लेंस सूत्र", "डाइऑप्टर"),
                    marks = 0,
                    sectionType = "अलग फ़ॉर्मूला शीट",
                ),
            ),
            intextQuestions = listOf(
                StructuredAnswer(
                    question = "अवतल दर्पण के मुख्य फोकस की परिभाषा लिखिए।",
                    directAnswer = "मुख्य अक्ष के समांतर किरणें परावर्तन के बाद जिस बिंदु पर मिलती हैं, उसे मुख्य फोकस (F) कहते हैं।",
                    bulletPoints = listOf("f = R/2"),
                    formulaOrExample = "f = R / 2",
                    keywords = listOf("मुख्य फोकस", "अवतल दर्पण"),
                    marks = 2,
                    sectionType = "पाठ के बीच के प्रश्न",
                ),
            ),
            exerciseQuestions = listOf(
                StructuredAnswer(
                    question = "वाहनों में उत्तल दर्पण को पश्च-दृश्य दर्पण के रूप में क्यों चुनते हैं?",
                    directAnswer = "उत्तल दर्पण सदैव सीधा, छोटा प्रतिबिंब बनाता है और दृष्टि क्षेत्र व्यापक देता है।",
                    bulletPoints = listOf("पीछे का बड़ा क्षेत्र स्पष्ट दिखता है।"),
                    keywords = listOf("उत्तल दर्पण", "दृष्टि क्षेत्र"),
                    marks = 2,
                    sectionType = "अभ्यास प्रश्न-उत्तर",
                ),
            ),
            modelSetQuestions = listOf(
                StructuredAnswer(
                    question = "स्नेल का नियम क्या है?",
                    directAnswer = "sin i / sin r का अनुपात दो माध्यमों के लिए स्थिरांक (अपवर्तनांक) होता है।",
                    bulletPoints = listOf("इसे अपवर्तन का दूसरा नियम कहते हैं।"),
                    formulaOrExample = "sin i / sin r = n",
                    keywords = listOf("स्नेल का नियम", "अपवर्तनांक"),
                    marks = 2,
                    sectionType = "मॉडल सेट",
                ),
            ),
            importantAndPyq = listOf(
                GuessQuestion(
                    id = "c10_sci_ch3_pyq1",
                    board = Board.BSEB,
                    classLevel = 10,
                    subject = "विज्ञान",
                    sectionName = "दीर्घ उत्तरीय (10 साल PYQ)",
                    questionText = "लेंस सूत्र लिखिए तथा अवतल और उत्तल लेंस में तीन अंतर बताइए।",
                    askedCountLast10Years = 8,
                    expectedMarks = 5,
                    sourceTag = "10 साल PYQ + मॉडल सेट",
                    answer = StructuredAnswer(
                        question = "लेंस सूत्र एवं अवतल-उत्तल लेंस में अंतर",
                        directAnswer = "लेंस सूत्र 1/f = 1/v − 1/u है। उत्तल बीच में मोटा और अवतल पतला होता है।",
                        bulletPoints = listOf(
                            "उत्तल अभिसारी, अवतल अपसारी होता है।",
                            "उत्तल की फोकस दूरी धनात्मक, अवतल की ऋणात्मक होती है।",
                        ),
                        formulaOrExample = "1/f = 1/v − 1/u, P = 1/f(m)",
                        keywords = listOf("लेंस सूत्र", "अभिसारी", "अपसारी"),
                        marks = 5,
                    ),
                ),
            ),
        ),
    )

    fun guessSheetFor(
        board: Board,
        classLevel: Int,
        subject: String,
        examYear: Int = ExamYearHelper.currentTargetExamYear(),
    ): List<GuessQuestion> {
        val pyqRange = ExamYearHelper.tenYearPyqShortRange(examYear)
        return when (board) {
            Board.BSEB -> listOf(
                GuessQuestion(
                    id = "gs_bseb_${classLevel}_1",
                    board = Board.BSEB,
                    classLevel = classLevel,
                    subject = subject,
                    sectionName = "खंड A — Objective (50% MCQ)",
                    questionText = if (classLevel == 12) "ओम के नियम के अनुसार प्रतिरोध (R) का SI मात्रक क्या है?" else "समतल दर्पण की फोकस दूरी कितनी होती है?",
                    askedCountLast10Years = 9,
                    expectedMarks = 1,
                    options = if (classLevel == 12) listOf("ओम (Ω)", "वोल्ट", "एम्पियर", "वाट") else listOf("अनंत", "शून्य", "10 cm", "20 cm"),
                    correctOptionIndex = 0,
                    sourceTag = "10 साल PYQ ($pyqRange) + मॉडल सेट",
                    examYear = examYear,
                    answer = StructuredAnswer(
                        question = if (classLevel == 12) "ओम के नियम के अनुसार प्रतिरोध (R) का SI मात्रक क्या है?" else "समतल दर्पण की फोकस दूरी कितनी होती है?",
                        directAnswer = if (classLevel == 12) "सही उत्तर: (A) ओम (Ω)" else "सही उत्तर: (A) अनंत",
                        bulletPoints = listOf(
                            if (classLevel == 12) "R = V / I होता है (वोल्ट / एम्पियर = ओम)।" else "समतल दर्पण की वक्रता त्रिज्या अनंत होती है, इसलिए f = R/2 = ∞।",
                            "BSEB पिछले 10 वर्षों ($pyqRange) के प्रश्नपत्रों में बार-बार दोहराया गया।",
                        ),
                        formulaOrExample = if (classLevel == 12) "V = I·R ⇒ R = V/I" else "f = R / 2 = ∞",
                        keywords = listOf("BSEB $examYear", "50% Objective"),
                        marks = 1,
                        sectionType = "Objective MCQ",
                    ),
                ),
                GuessQuestion(
                    id = "gs_bseb_${classLevel}_2",
                    board = Board.BSEB,
                    classLevel = classLevel,
                    subject = subject,
                    sectionName = "खंड B — Subjective (50% लघु/दीर्घ)",
                    questionText = if (classLevel == 12) "किरचॉफ के दोनों नियमों का कथन व गणितीय रूप लिखिए।" else "रेडॉक्स अभिक्रिया एवं ऊष्माक्षेपी अभिक्रिया में मुख्य अंतर स्पष्ट करें।",
                    askedCountLast10Years = 8,
                    expectedMarks = 5,
                    sourceTag = "मॉडल सेट + Important + 10 साल PYQ",
                    examYear = examYear,
                    answer = StructuredAnswer(
                        question = if (classLevel == 12) "किरचॉफ के दोनों नियमों का कथन व गणितीय रूप लिखिए।" else "रेडॉक्स अभिक्रिया एवं ऊष्माक्षेपी अभिक्रिया में मुख्य अंतर स्पष्ट करें।",
                        directAnswer = if (classLevel == 12) "प्रथम नियम: ΣI = 0। द्वितीय नियम: ΣV = 0।" else "रेडॉक्स में ऑक्सीकरण-अपचयन साथ होते हैं; ऊष्माक्षेपी में ऊष्मा मुक्त होती है।",
                        bulletPoints = listOf(
                            "प्रथम बिंदु: मुख्य परिभाषा स्वच्छ रूप से लिखें।",
                            "दूसरा बिंदु: एक संतुलित उदाहरण या सूत्र लिखें।",
                        ),
                        formulaOrExample = if (classLevel == 12) "ΣI = 0, ΣIR = ΣE" else "CuO + H₂ → Cu + H₂O",
                        keywords = listOf("दीर्घ उत्तरीय", "BSEB $examYear"),
                        marks = 5,
                        sectionType = "दीर्घ उत्तरीय",
                    ),
                ),
            )

            Board.UPMSP -> listOf(
                GuessQuestion(
                    id = "gs_up_${classLevel}_1",
                    board = Board.UPMSP,
                    classLevel = classLevel,
                    subject = subject,
                    sectionName = "खंड अ — Objective (OMR MCQ)",
                    questionText = "UP Board $examYear प्रारूप अनुसार प्रतिरोधकता (ρ) का मात्रक क्या है?",
                    askedCountLast10Years = 8,
                    expectedMarks = 1,
                    options = listOf("ओम-मीटर (Ω·m)", "ओम", "वाट", "वोल्ट"),
                    correctOptionIndex = 0,
                    sourceTag = "10 साल PYQ ($pyqRange) + मॉडल सेट",
                    examYear = examYear,
                    answer = StructuredAnswer(
                        question = "प्रतिरोधकता (ρ) का मात्रक क्या है?",
                        directAnswer = "सही उत्तर: (A) ओम-मीटर (Ω·m)",
                        bulletPoints = listOf("ρ = R·A / L ⇒ Ω·m² / m = Ω·m।"),
                        formulaOrExample = "ρ = R·A / L",
                        keywords = listOf("OMR MCQ", "UPMSP $examYear"),
                        marks = 1,
                        sectionType = "OMR MCQ",
                    ),
                ),
                GuessQuestion(
                    id = "gs_up_${classLevel}_2",
                    board = Board.UPMSP,
                    classLevel = classLevel,
                    subject = subject,
                    sectionName = "खंड ब — वर्णनात्मक प्रश्न",
                    questionText = "ओम के नियम का सत्यापन परिपथ चित्र तथा V–I ग्राफ़ की सहायता से समझाइए।",
                    askedCountLast10Years = 9,
                    expectedMarks = 4,
                    sourceTag = "मॉडल सेट + Important + 10 साल PYQ",
                    examYear = examYear,
                    answer = StructuredAnswer(
                        question = "ओम के नियम का सत्यापन परिपथ चित्र तथा V–I ग्राफ़ सहित",
                        directAnswer = "स्थिर ताप पर V ∝ I अर्थात् V = IR।",
                        bulletPoints = listOf("अमीटर श्रेणीक्रम और वोल्टमीटर समांतरक्रम में जोड़ते हैं।", "V–I ग्राफ़ सरल रेखा होता है।"),
                        formulaOrExample = "V = I × R",
                        keywords = listOf("ओम का नियम", "वर्णनात्मक"),
                        marks = 4,
                        sectionType = "वर्णनात्मक",
                    ),
                ),
            )

            Board.MPBSE -> listOf(
                GuessQuestion(
                    id = "gs_mp_${classLevel}_1",
                    board = Board.MPBSE,
                    classLevel = classLevel,
                    subject = subject,
                    sectionName = "रिक्त स्थान / सत्य-असत्य / सही जोड़ी / एक वाक्य",
                    questionText = "1. शुद्ध जल का pH मान ______ होता है।  2. लेंस की क्षमता का मात्रक लिखिए।",
                    askedCountLast10Years = 9,
                    expectedMarks = 2,
                    sourceTag = "10 साल PYQ ($pyqRange) + ब्लूप्रिंट",
                    examYear = examYear,
                    answer = StructuredAnswer(
                        question = "रिक्त स्थान व एक वाक्य उत्तर",
                        directAnswer = "1) 7 (उदासीन)   |   2) डाइऑप्टर (D)",
                        bulletPoints = listOf("MPBSE ब्लूप्रिंट के अनुसार वस्तुनिष्ठ खंड में 1-1 अंक के सभी प्रकार के प्रश्न आते हैं।"),
                        keywords = listOf("रिक्त स्थान", "MPBSE $examYear"),
                        marks = 2,
                        sectionType = "वस्तुनिष्ठ",
                    ),
                ),
                GuessQuestion(
                    id = "gs_mp_${classLevel}_2",
                    board = Board.MPBSE,
                    classLevel = classLevel,
                    subject = subject,
                    sectionName = "लघु एवं दीर्घ उत्तरीय",
                    questionText = "धमनी और शिरा में चार प्रमुख अंतर स्पष्ट कीजिए।",
                    askedCountLast10Years = 8,
                    expectedMarks = 4,
                    sourceTag = "मॉडल सेट + Important + 10 साल PYQ",
                    examYear = examYear,
                    answer = StructuredAnswer(
                        question = "धमनी और शिरा में चार प्रमुख अंतर स्पष्ट कीजिए।",
                        directAnswer = "धमनियाँ हृदय से रक्त शरीर की ओर ले जाती हैं, शिराएँ शरीर से हृदय की ओर।",
                        bulletPoints = listOf(
                            "धमनी की भित्ति मोटी होती है; शिरा की पतली।",
                            "शिराओं में कपाट होते हैं; धमनी में नहीं।",
                        ),
                        keywords = listOf("धमनी", "शिरा", "दीर्घ उत्तरीय"),
                        marks = 4,
                        sectionType = "दीर्घ उत्तरीय",
                    ),
                ),
            )
        }
    }

    fun testsFor(board: Board, classLevel: Int): List<StudyTest> {
        val examYear = ExamYearHelper.currentTargetExamYear()
        return listOf(
            StudyTest(
                id = "test_${board.code}_${classLevel}_01",
                testNumber = "Test #01",
                title = "अध्याय अभ्यास टेस्ट — मूल अवधारणाएँ",
                subject = subjectsForClass(classLevel).first(),
                classLevel = classLevel,
                board = board,
                kind = TestKind.CHAPTER,
                monthLabel = "अध्याय 1",
                isFreeDefault = true,
                examYear = examYear,
                questions = listOf(
                    TestQuestion(
                        id = "q1",
                        prompt = "द्रव्यमान संरक्षण के नियम के अनुसार रासायनिक अभिक्रिया में कुल द्रव्यमान —",
                        options = listOf("बढ़ जाता है", "घट जाता है", "समान रहता है", "शून्य हो जाता है"),
                        correctIndex = 2,
                        marks = 1,
                        explanationHindi = "द्रव्यमान का न निर्माण होता है न विनाश, इसलिए कुल द्रव्यमान समान रहता है।",
                    ),
                    TestQuestion(
                        id = "q2",
                        prompt = "चिप्स की थैली में विकृतगंधिता रोकने हेतु कौन-सी गैस भरी जाती है?",
                        options = listOf("ऑक्सीजन", "नाइट्रोजन", "मीथेन", "क्लोरीन"),
                        correctIndex = 1,
                        marks = 1,
                        explanationHindi = "नाइट्रोजन कम सक्रिय गैस होने से वसा/तेल के उपचयन को रोकती है।",
                    ),
                    TestQuestion(
                        id = "q3",
                        prompt = "लेंस की क्षमता का SI मात्रक क्या है?",
                        options = listOf("मीटर", "वाट", "डाइऑप्टर (D)", "जूल"),
                        correctIndex = 2,
                        marks = 1,
                        explanationHindi = "P = 1/f (मीटर में) और मात्रक डाइऑप्टर (D) है।",
                    ),
                    TestQuestion(
                        id = "q4",
                        prompt = "उदासीन विलयन का pH मान कितना होता है?",
                        options = listOf("0", "5", "7", "14"),
                        correctIndex = 2,
                        marks = 1,
                        explanationHindi = "pH = 7 उदासीन होता है।",
                    ),
                    TestQuestion(
                        id = "q5",
                        prompt = "लघु लेखन: संतुलित रासायनिक समीकरण क्यों आवश्यक है? (2 अंक)",
                        isWritten = true,
                        referenceAnswer = "द्रव्यमान संरक्षण नियम का पालन करने के लिए दोनों ओर प्रत्येक तत्व के परमाणुओं की संख्या बराबर होनी चाहिए।",
                        marks = 2,
                        explanationHindi = "'द्रव्यमान संरक्षण नियम' और 'समान परमाणु संख्या' लिखने पर पूरा अंक मिलता है।",
                    ),
                ),
            ),
            StudyTest(
                id = "test_${board.code}_${classLevel}_m02",
                testNumber = "Monthly Test #02",
                title = "मासिक सिलेबस मूल्यांकन — बोर्ड पैटर्न $examYear",
                subject = subjectsForClass(classLevel).getOrElse(1) { "गणित" },
                classLevel = classLevel,
                board = board,
                kind = TestKind.MONTHLY,
                monthLabel = "मासिक मूल्यांकन",
                isFreeDefault = true,
                examYear = examYear,
                questions = listOf(
                    TestQuestion(
                        id = "m1",
                        prompt = "यदि किसी संख्या का वर्ग 144 है तो उसका धनात्मक वर्गमूल क्या होगा?",
                        options = listOf("10", "11", "12", "14"),
                        correctIndex = 2,
                        marks = 1,
                        explanationHindi = "12 × 12 = 144, अतः √144 = 12।",
                    ),
                    TestQuestion(
                        id = "m2",
                        prompt = "समकोण त्रिभुज में 90° के सामने वाली भुजा को क्या कहते हैं?",
                        options = listOf("आधार", "लंब", "कर्ण", "त्रिज्या"),
                        correctIndex = 2,
                        marks = 1,
                        explanationHindi = "90° के सामने की सबसे बड़ी भुजा कर्ण होती है।",
                    ),
                    TestQuestion(
                        id = "m3",
                        prompt = "आँकड़ों 2, 4, 6, 8 का माध्य (Mean) कितना होगा?",
                        options = listOf("4", "5", "6", "8"),
                        correctIndex = 1,
                        marks = 1,
                        explanationHindi = "(2+4+6+8)/4 = 20/4 = 5।",
                    ),
                ),
            ),
            StudyTest(
                id = "test_${board.code}_${classLevel}_ann",
                testNumber = "Annual Test #01",
                title = "वार्षिक पूर्ण सिलेबस मॉडल परीक्षा $examYear",
                subject = "सभी मुख्य विषय",
                classLevel = classLevel,
                board = board,
                kind = TestKind.ANNUAL,
                monthLabel = "परीक्षा से 60 दिन पहले",
                isFreeDefault = false,
                examYear = examYear,
                questions = listOf(
                    TestQuestion(
                        id = "a1",
                        prompt = "ओम का नियम किस भौतिक राशि के बीच संबंध दर्शाता है?",
                        options = listOf("विभवांतर और धारा", "द्रव्यमान और वेग", "बल और क्षेत्रफल", "कार्य और समय"),
                        correctIndex = 0,
                        marks = 2,
                        explanationHindi = "स्थिर ताप पर V ∝ I अर्थात् V = IR।",
                    ),
                    TestQuestion(
                        id = "a2",
                        prompt = "असहयोग आंदोलन किस वर्ष शुरू हुआ?",
                        options = listOf("1915", "1920", "1930", "1942"),
                        correctIndex = 1,
                        marks = 2,
                        explanationHindi = "गांधीजी ने 1920 में असहयोग आंदोलन प्रारंभ किया था।",
                    ),
                ),
            ),
        )
    }

    fun initialAiJobs(board: Board, classLevel: Int): List<AiJobEntity> {
        val examYear = ExamYearHelper.currentTargetExamYear()
        val pyqRange = ExamYearHelper.tenYearPyqShortRange(examYear)
        val edition = SyllabusEdition.defaultForClass(classLevel).code
        return listOf(
            AiJobEntity(
                jobId = "job_monthly_01",
                jobType = "monthly_test",
                boardCode = board.code,
                classLevel = classLevel,
                subject = subjectsForClass(classLevel).first(),
                syllabusEdition = edition,
                status = "pending",
                verificationNote = "pg_cron: हर महीने की 1 तारीख को ऑटो-कतार ($examYear)",
            ),
            AiJobEntity(
                jobId = "job_guess_auto",
                jobType = "guess_sheet_$examYear",
                boardCode = board.code,
                classLevel = classLevel,
                subject = subjectsForClass(classLevel).first(),
                syllabusEdition = edition,
                status = "pending",
                verificationNote = "वार्षिक ऑटो-गेस: 10 साल PYQ ($pyqRange) + मॉडल सेट + Important",
            ),
            AiJobEntity(
                jobId = "job_notes_ch",
                jobType = "chapter_notes",
                boardCode = board.code,
                classLevel = classLevel,
                subject = "हिन्दी",
                syllabusEdition = edition,
                status = "pending",
                verificationNote = "Line-by-Line पाठ + अलग Formula नोट्स शीट तैयार",
            ),
        )
    }
}
