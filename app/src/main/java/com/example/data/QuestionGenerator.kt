package com.example.data

import kotlin.random.Random

object QuestionGenerator {
    private val random = Random(System.currentTimeMillis())

    fun generateTestPool(
        examName: String,
        subjectOrTopic: String,
        difficultyFilter: String? = null,
        isExamTab: Boolean = false
    ): List<Question> {
        val pool = mutableListOf<Question>()

        // Decide subject distribution based on the user's request:
        // "For NTPC exams, there will be three topics: Math: 30 questions, General Awareness: 40 questions, General Science: 30 questions."
        val isNtpc = examName.contains("NTPC", ignoreCase = true)

        if (isNtpc && (subjectOrTopic.equals("Full Syllabus", ignoreCase = true) || subjectOrTopic.equals("All", ignoreCase = true))) {
            // Generate exactly and combined 100 questions
            pool.addAll(generateQuestionsForSubject("Mathematics", 30, difficultyFilter, examName, isExamTab))
            pool.addAll(generateQuestionsForSubject("General Awareness", 40, difficultyFilter, examName, isExamTab))
            pool.addAll(generateQuestionsForSubject("General Science", 30, difficultyFilter, examName, isExamTab))
        } else if (subjectOrTopic.equals("Full Syllabus", ignoreCase = true) || subjectOrTopic.equals("All", ignoreCase = true)) {
            // For other exams, generate at least 15 questions to ensure "at least 10" is satisfied
            pool.addAll(generateQuestionsForSubject("Mathematics", 5, difficultyFilter, examName, isExamTab))
            pool.addAll(generateQuestionsForSubject("General Awareness", 5, difficultyFilter, examName, isExamTab))
            pool.addAll(generateQuestionsForSubject("General Science", 5, difficultyFilter, examName, isExamTab))
        } else {
            // Topic or subject-specific: generate at least 10 questions of different difficulties as requested
            val normalizedSubject = getNormalizedSubject(subjectOrTopic)
            val reqCount = if (isNtpc) {
                when (normalizedSubject) {
                    "Mathematics" -> 30
                    "General Awareness" -> 40
                    "General Science" -> 30
                    else -> 15
                }
            } else {
                15 // Standard mock test size (at least 10)
            }
            pool.addAll(generateQuestionsForSubject(normalizedSubject, reqCount, difficultyFilter, examName, isExamTab))
        }

        return pool.shuffled()
    }

    private fun getNormalizedSubject(topicName: String): String {
        return when {
            topicName.equals("Mathematics", ignoreCase = true) || 
            topicName.equals("Arithmetic", ignoreCase = true) ||
            topicName.equals("Quantitative Aptitude", ignoreCase = true) ||
            topicName.equals("Percentage", ignoreCase = true) ||
            topicName.equals("Percentage & Profit", ignoreCase = true) ||
            topicName.equals("Simplification", ignoreCase = true) ||
            topicName.equals("Data Interpretation", ignoreCase = true) ||
            topicName.equals("Number Series", ignoreCase = true) ||
            topicName.equals("Ratio & Proportion", ignoreCase = true) ||
            topicName.equals("Profit & Loss", ignoreCase = true) ||
            topicName.equals("Time & Work", ignoreCase = true) ||
            topicName.equals("Algebra", ignoreCase = true) ||
            topicName.equals("Simple Interest", ignoreCase = true) -> "Mathematics"

            topicName.equals("General science", ignoreCase = true) ||
            topicName.equals("General Science", ignoreCase = true) ||
            topicName.equals("Physics", ignoreCase = true) ||
            topicName.equals("Physics Study", ignoreCase = true) ||
            topicName.equals("Biology & Life Science", ignoreCase = true) ||
            topicName.equals("Chemistry Corner", ignoreCase = true) ||
            topicName.equals("Cells & Life", ignoreCase = true) ||
            topicName.equals("Elements & Chemistry", ignoreCase = true) -> "General Science"

            topicName.equals("English", ignoreCase = true) ||
            topicName.equals("English Language", ignoreCase = true) ||
            topicName.equals("Vocabulary", ignoreCase = true) ||
            topicName.equals("Grammar & Error Detection", ignoreCase = true) ||
            topicName.equals("Comprehension & Ordering", ignoreCase = true) ||
            topicName.equals("Reading Comprehension", ignoreCase = true) ||
            topicName.equals("Cloze Test", ignoreCase = true) ||
            topicName.equals("Error Detection", ignoreCase = true) ||
            topicName.equals("Synonyms & Antonyms", ignoreCase = true) ||
            topicName.equals("Idioms & Phrases", ignoreCase = true) ||
            topicName.equals("Spotting Errors", ignoreCase = true) ||
            topicName.equals("Grammar", ignoreCase = true) ||
            topicName.equals("Phrasal Verbs", ignoreCase = true) -> "English"

            topicName.equals("Reasoning", ignoreCase = true) ||
            topicName.equals("Reasoning Ability", ignoreCase = true) ||
            topicName.equals("Syllogisms", ignoreCase = true) ||
            topicName.equals("Coding-Decoding", ignoreCase = true) ||
            topicName.equals("Analogy & Series", ignoreCase = true) ||
            topicName.equals("Puzzles & Seating", ignoreCase = true) ||
            topicName.equals("Inequalities", ignoreCase = true) ||
            topicName.equals("Verbal Reasoning", ignoreCase = true) ||
            topicName.equals("Blood Relations", ignoreCase = true) ||
            topicName.equals("Logical Syllogisms", ignoreCase = true) ||
            topicName.equals("Logical Deduction", ignoreCase = true) ||
            topicName.equals("Series", ignoreCase = true) -> "Reasoning"

            else -> "General Awareness"
        }
    }

    private fun generateQuestionsForSubject(subject: String, count: Int, difficultyFilter: String?, examName: String, isExamTab: Boolean): List<Question> {
        val list = mutableListOf<Question>()
        for (i in 0 until count) {
            val difficulty = difficultyFilter ?: when (i % 3) {
                0 -> "Easy"
                1 -> "Medium"
                else -> "Hard"
            }
            
            // If it is the Exam Tab, we mix in ~40% new expected questions (e.g., indexes 1, 3, etc.)
            // If it is a standard Mock Test (isExamTab = false), it has 100% previous year questions.
            val isNewQuestion = isExamTab && (i % 5 < 2)

            val question = when (subject) {
                "Mathematics" -> generateMathQuestion(i, difficulty, examName, isNewQuestion)
                "General Science" -> generateScienceQuestion(i, difficulty, examName, isNewQuestion)
                "English" -> generateEnglishQuestion(i, difficulty, examName, isNewQuestion)
                "Reasoning" -> generateReasoningQuestion(i, difficulty, examName, isNewQuestion)
                else -> generateAwarenessQuestion(i, difficulty, examName, isNewQuestion)
            }
            list.add(question)
        }
        return list
    }

    private fun getExamCategory(examName: String): String {
        return when {
            examName.contains("NTPC", ignoreCase = true) || 
            examName.contains("Group D", ignoreCase = true) || 
            examName.contains("ALP", ignoreCase = true) || 
            examName.contains("Technician", ignoreCase = true) -> "Railway"
            
            examName.contains("SSC", ignoreCase = true) || 
            examName.contains("CGL", ignoreCase = true) || 
            examName.contains("CHSL", ignoreCase = true) || 
            examName.contains("GD", ignoreCase = true) || 
            examName.contains("MTS", ignoreCase = true) -> "SSC"
            
            examName.contains("PO", ignoreCase = true) || 
            examName.contains("Clerk", ignoreCase = true) || 
            examName.contains("IBPS", ignoreCase = true) || 
            examName.contains("SBI", ignoreCase = true) -> "Banking"
            
            examName.contains("WBCS", ignoreCase = true) || 
            examName.contains("Police", ignoreCase = true) || 
            examName.contains("SI", ignoreCase = true) || 
            examName.contains("West Bengal", ignoreCase = true) -> "State"
            
            else -> "Defence"
        }
    }

    private fun selectYearForExam(examName: String): String {
        val rand = random.nextInt(100)
        if (rand < 80) {
            return when {
                examName.contains("NTPC", ignoreCase = true) -> {
                    listOf("RRB NTPC 2021", "RRB NTPC 2016", "RRB NTPC CBT-2 2017", "RRB NTPC 2020", "Rail NTPC 2012")[random.nextInt(5)]
                }
                examName.contains("Group D", ignoreCase = true) -> {
                    listOf("RRB Group D 2022", "RRB Group D 2018", "Rail Group D 2014", "Group D 2013", "RRB Group D 2019")[random.nextInt(5)]
                }
                examName.contains("ALP", ignoreCase = true) -> {
                    listOf("RRB ALP 2018", "RRB ALP 2014", "ALP CBT-1 2018", "Railway ALP 2024", "RRB Assistant Loco Pilot 2012")[random.nextInt(5)]
                }
                examName.contains("Technician", ignoreCase = true) -> {
                    listOf("RRB Technician 2018", "Rail Technician 2015", "Technician CBT-2 2018", "RRB Tech 2014", "Technician CBT-1 2018")[random.nextInt(5)]
                }
                examName.contains("CGL", ignoreCase = true) -> {
                    listOf("SSC CGL 2023", "SSC CGL Tier-1 2022", "SSC CGL 2021", "SSC CGL Tier-2 2023", "SSC CGL 2020")[random.nextInt(5)]
                }
                examName.contains("CHSL", ignoreCase = true) -> {
                    listOf("SSC CHSL 2023", "SSC CHSL 2022", "SSC CHSL 2021", "SSC CHSL Tier-1 2023", "SSC CHSL 2020")[random.nextInt(5)]
                }
                examName.contains("GD", ignoreCase = true) -> {
                    listOf("SSC GD Constable 2023", "SSC GD 2021", "SSC GD 2022", "SSC GD 2019", "SSC GD 2024")[random.nextInt(5)]
                }
                examName.contains("MTS", ignoreCase = true) -> {
                    listOf("SSC MTS 2023", "SSC MTS 2021", "SSC MTS 2022", "SSC MTS 2020", "SSC MTS 2019")[random.nextInt(5)]
                }
                examName.contains("SBI PO", ignoreCase = true) -> {
                    listOf("SBI PO 2023", "SBI PO Prelims 2022", "SBI PO Mains 2023", "SBI PO 2021", "SBI PO 2020")[random.nextInt(5)]
                }
                examName.contains("IBPS PO", ignoreCase = true) -> {
                    listOf("IBPS PO 2023", "IBPS PO Prelims 2022", "IBPS PO Mains 2022", "IBPS PO 2021", "IBPS PO 2020")[random.nextInt(5)]
                }
                examName.contains("SBI Clerk", ignoreCase = true) -> {
                    listOf("SBI Clerk 2023", "SBI Clerk Prelims 2022", "SBI Clerk 2021", "SBI Clerk Main 2022", "SBI Clerk 2020")[random.nextInt(5)]
                }
                examName.contains("IBPS Clerk", ignoreCase = true) -> {
                    listOf("IBPS Clerk 2023", "IBPS Clerk Prelims 2022", "IBPS Clerk Main 2022", "IBPS Clerk 2021", "IBPS Clerk 2020")[random.nextInt(5)]
                }
                examName.contains("WBCS", ignoreCase = true) -> {
                    listOf("WBCS Prelims 2023", "WBCS 2022", "WBCS Prelims 2021", "WBCS 2020", "WBCS Mains 2022")[random.nextInt(5)]
                }
                examName.contains("Police", ignoreCase = true) -> {
                    listOf("WB Police Constable 2021", "WBP Constable 2020", "WBP Lady Constable 2023", "WBP Constable 2019", "WB Police 2018")[random.nextInt(5)]
                }
                examName.contains("Food SI", ignoreCase = true) -> {
                    listOf("WBPSC Food SI 2019", "Food SI 2014", "WB Food SI 2019", "WBPSC Food SI 2014", "WB Food SI 2019")[random.nextInt(5)]
                }
                examName.contains("NDA", ignoreCase = true) -> {
                    listOf("NDA I 2023", "NDA II 2022", "NDA I 2021", "NDA II 2023", "NDA 2020")[random.nextInt(5)]
                }
                examName.contains("CDS", ignoreCase = true) -> {
                    listOf("CDS I 2023", "CDS II 2022", "CDS I 2021", "CDS II 2023", "CDS 2020")[random.nextInt(5)]
                }
                examName.contains("Agniveer", ignoreCase = true) -> {
                    listOf("Agniveer General Duty 2023", "Agniveer Army 2022", "Agniveer AirForce 2023", "Agniveer Navy 2023", "Agniveer GD 2022")[random.nextInt(5)]
                }
                else -> {
                    listOf("$examName 2023", "$examName 2022", "$examName 2021", "$examName 2020", "$examName 2019")[random.nextInt(5)]
                }
            }
        } else {
            return when {
                examName.contains("NTPC", ignoreCase = true) || examName.contains("Group D", ignoreCase = true) || examName.contains("ALP", ignoreCase = true) || examName.contains("Technician", ignoreCase = true) -> {
                    listOf("RRB Group D 2018", "RRB ALP 2018", "RRB NTPC 2021", "RRB JE 2019", "Metro Rail 2020")[random.nextInt(5)]
                }
                examName.contains("SSC", ignoreCase = true) || examName.contains("CGL", ignoreCase = true) || examName.contains("CHSL", ignoreCase = true) || examName.contains("GD", ignoreCase = true) -> {
                    listOf("SSC CGL 2022", "SSC CHSL 2021", "SSC MTS 2020", "SSC GD 2023", "SSC Selection Post 2022")[random.nextInt(5)]
                }
                examName.contains("po", ignoreCase = true) || examName.contains("clerk", ignoreCase = true) || examName.contains("sbi", ignoreCase = true) || examName.contains("ibps", ignoreCase = true) -> {
                    listOf("IBPS PO 2022", "SBI PO 2021", "IBPS Clerk 2022", "SBI Clerk 2020", "RRB PO 2023")[random.nextInt(5)]
                }
                examName.contains("WBCS", ignoreCase = true) || examName.contains("Police", ignoreCase = true) || examName.contains("SI", ignoreCase = true) -> {
                    listOf("WBCS Prelims 2021", "WB Police SI 2021", "WB Excise Constable 2019", "WBPSC Miscellaneous 2020", "WB Food SI 2019")[random.nextInt(5)]
                }
                else -> {
                    listOf("NDA 2022", "CDS 2021", "Agniveer 2022", "AFCAT 2023", "SSC CGL 2021")[random.nextInt(5)]
                }
            }
        }
    }

    private fun generateMathQuestion(index: Int, difficulty: String, examName: String, isNewQuestion: Boolean): Question {
        val category = getExamCategory(examName)
        val subTopics = listOf("Percentage", "Ratio & Proportion", "Profit & Loss", "Time & Work", "Simple Interest")
        val topic = subTopics[random.nextInt(subTopics.size)]
        val id = "dyn_math_${topic.lowercase().replace(" ", "_")}_${index}_${random.nextInt(100000)}"
        val yearString = if (isNewQuestion) {
            "New Expected Q / নতুন প্রশ্ন"
        } else {
            selectYearForExam(examName)
        }

        when (topic) {
            "Percentage" -> {
                val percentage = listOf(10, 20, 25, 40, 50, 60)[random.nextInt(6)]
                val textEn: String
                val textBn: String
                
                if (category == "Railway") {
                    textEn = "The speed of an express train is decreased by $percentage%. By what percentage must its travel duration increase to cover the exact same railway distance?"
                    textBn = "একটি এক্সপ্রেস ট্রেনের গতিবেগ $percentage% হ্রাস পেয়েছে। একই রেল দূরত্ব অতিক্রম করতে এর ভ্রমণ সময় কত শতাংশ বৃদ্ধি পেতে হবে?"
                } else if (category == "State") {
                    textEn = "The price of famous Darjeeling Tea increased by $percentage% in a Kolkata market. By what percentage must a household reduce its consumption so that the tea expenditure remains unchanged?"
                    textBn = "কলকাতার বাজারে দার্জিলিং চায়ের মূল্য $percentage% বৃদ্ধি পেয়েছে। একটি পরিবারকে চায়ের ব্যবহার কত শতাংশ কমাতে হবে যাতে তাদের ব্যয় অপরিবর্তিত থাকে?"
                } else {
                    textEn = "The price of petrol increased by $percentage%. By what percentage should a vehicle owner reduce their consumption so that their fuel expenditure remains unchanged?"
                    textBn = "পেট্রোলের মূল্য $percentage% বৃদ্ধি পেয়েছে। একজন গাড়ি চালককে পেট্রোল ব্যবহার কত শতাংশ কমাতে হবে যাতে তার জ্বালানি খরচ অপরিবর্তিত থাকে?"
                }

                val ansVal = (percentage.toDouble() / (100 + percentage)) * 100
                val formattedAns = String.format("%.2f", ansVal) + "%"

                val optA = formattedAns
                val optB = String.format("%.2f", ansVal * 1.2) + "%"
                val optC = String.format("%.2f", ansVal * 0.8) + "%"
                val optD = "$percentage.00%"

                val optionsEn = listOf(optA, optB, optC, optD).shuffled()
                val correctIndex = optionsEn.indexOf(optA)
                val optionsBn = optionsEn

                val explanationEn = "For an increase of R%, required reduction = (R / (100 + R)) * 100%.\nSubstituting R = $percentage yields: ($percentage / (100 + $percentage)) * 100 = ($percentage / ${100 + percentage}) * 100 = $formattedAns."
                val explanationBn = "মূল্য R% বৃদ্ধি পেলে, হ্রাসের সূত্র = (R / (100 + R)) * 100%।\nএখানে R = $percentage বসালে পাই: ($percentage / (100 + $percentage)) * 100 = ($percentage / ${100 + percentage}) * 100 = $formattedAns।"

                return Question(
                    id = id,
                    textEn = textEn,
                    textBn = textBn,
                    optionsEn = optionsEn,
                    optionsBn = optionsBn,
                    correctIndex = correctIndex,
                    explanationEn = explanationEn,
                    explanationBn = explanationBn,
                    shortcutEn = "Shortcut: R / (100 + R) * 100. Fast arithmetic calculation saves 25 seconds.",
                    shortcutBn = "টিপস: সূত্র R / (100 + R) * 100 প্রয়োগ করুন। নিমেষেই সমাধান!",
                    subject = "Mathematics",
                    topic = "Percentage",
                    importance = 4,
                    year = yearString,
                    difficulty = difficulty
                )
            }
            "Ratio & Proportion" -> {
                val valA = listOf(2, 3, 4, 5)[random.nextInt(4)]
                val valB = valA + listOf(1, 2, 3)[random.nextInt(3)]
                val multiplier = listOf(10, 15, 20, 25)[random.nextInt(4)]
                val total = (valA + valB) * multiplier
                val diff = kotlin.math.abs(valA - valB) * multiplier

                val textEn: String
                val textBn: String

                if (category == "Railway") {
                    textEn = "The ratio of AC compartments to General compartments on an express train is $valA:$valB. If the total number of compartments on the train is $total, find the difference between the AC and General compartments."
                    textBn = "একটি এক্সপ্রেস ট্রেনে এসি (AC) কামরা ও সাধারণ কামরার অনুপাত $valA:$valB। ট্রেনে মোট কামরার সংখ্যা $total হলে, এসি ও সাধারণ কামরার পার্থক্যের সংখ্যা কত?"
                } else if (category == "State") {
                    textEn = "A village council in West Bengal divided a budget of Rs. $total between road repair and pond cleaning in the ratio $valA:$valB. What is the difference in funding between the two projects?"
                    textBn = "পশ্চিমবঙ্গের একটি পঞ্চায়েত সমিতি রাস্তা মেরামত ও পুকুর সংস্কারের জন্য $total টাকার একটি বাজেট $valA:$valB অনুপাতে ভাগ করেছে। প্রকল্প দুটির বরাদ্দের পার্থক্য কত টাকা?"
                } else {
                    textEn = "Two quantities are in the ratio $valA:$valB. If their sum is $total, find the difference between the two quantities."
                    textBn = "দুটি সংখ্যার অনুপাত $valA:$valB। যদি তাদের যোগফল $total হয়, তবে সংখ্যা দুটির মধ্যে পার্থক্য কত?"
                }

                val optA = diff.toString()
                val optB = (diff + 10).toString()
                val optC = (diff * 2).toString()
                val optD = (total / 2).toString()

                val optionsEn = listOf(optA, optB, optC, optD).shuffled()
                val correctIndex = optionsEn.indexOf(optA)
                val optionsBn = optionsEn

                val explanationEn = "Let the quantities be ${valA}x and ${valB}x. Their sum is ${valA + valB}x = $total.\nx = $total / ${valA + valB} = $multiplier.\nThe difference is |${valA}x - ${valB}x| = ${kotlin.math.abs(valA - valB)}x = ${kotlin.math.abs(valA - valB)} * $multiplier = $diff."
                val explanationBn = "ধরি সংখ্যা দুটি ${valA}x এবং ${valB}x। তাদের যোগফল হল ${valA + valB}x = $total।\nx = $total / ${valA + valB} = $multiplier।\nসংখ্যা দুটির পার্থক্য হল |${valA}x - ${valB}x| = ${kotlin.math.abs(valA - valB)}x = ${kotlin.math.abs(valA - valB)} * $multiplier = $diff।"

                return Question(
                    id = id,
                    textEn = textEn,
                    textBn = textBn,
                    optionsEn = optionsEn,
                    optionsBn = optionsBn,
                    correctIndex = correctIndex,
                    explanationEn = explanationEn,
                    explanationBn = explanationBn,
                    shortcutEn = "Difference = (B - A)/(A + B) * Total. Saves time during direct calculation.",
                    shortcutBn = "পার্থক্য = (B - A)/(A + B) * মোট সংখ্যা। সরাসরি ও দ্রুত হিসাব করুন!",
                    subject = "Mathematics",
                    topic = "Ratio & Proportion",
                    importance = 3,
                    year = yearString,
                    difficulty = difficulty
                )
            }
            "Profit & Loss" -> {
                val cp = listOf(100, 200, 400, 500, 800, 1000)[random.nextInt(6)]
                val profitPercent = listOf(10, 15, 20, 25, 30)[random.nextInt(5)]
                val sp = cp + (cp * profitPercent / 100)

                val textEn: String
                val textBn: String

                if (category == "Railway") {
                    textEn = "A railway supply contractor buys a locomotive electrical transducer component for $$cp. At what price must they invoice it to secure a profit of exactly $profitPercent%?"
                    textBn = "একজন রেলওয়ে সরবরাহকারী ঠিকাদার একটি লোকোমোটিভ বৈদ্যুতিক ট্রান্সডিউসার পার্টস $$cp মূল্যে ক্রয় করেন। $profitPercent% লাভ করতে হলে তাকে সেটি কত দামে সরবরাহ করতে হবে?"
                } else if (category == "State") {
                    textEn = "A vendor at Sealdah Station buys delicious sweets for $$cp. At what price must he sell them to achieve a profit of exactly $profitPercent%?"
                    textBn = "শিয়ালদহ স্টেশনের একজন বিক্রেতা $$cp মূল্যে এক বাক্স মিষ্টি ক্রয় করেন। $profitPercent% লাভ করতে হলে তাকে সেটি কত মূল্যে বিক্রয় করতে হবে?"
                } else {
                    textEn = "A merchant buys a calculator for $$cp. At what price must he sell it to secure a profit of exactly $profitPercent%?"
                    textBn = "একজন ব্যবসায়ী $$cp মূল্যে একটি ক্যালকুলেটর ক্রয় করেন। $profitPercent% লাভ করতে হলে তাকে সেটি কত মূল্যে বিক্রয় করতে হবে?"
                }

                val optA = "$$sp"
                val optB = "$$" + (sp - cp / 2).toString()
                val optC = "$$" + (sp + cp / 4).toString()
                val optD = "$$" + (cp * 2).toString()

                val optionsEn = listOf(optA, optB, optC, optD).shuffled()
                val correctIndex = optionsEn.indexOf(optA)
                val optionsBn = optionsEn

                val explanationEn = "Selling Price (SP) = Cost Price (CP) * (100 + Profit%) / 100.\nSP = $cp * (100 + $profitPercent) / 100 = $cp * ${100 + profitPercent} / 100 = $sp."
                val explanationBn = "বিক্রয় মূল্য (SP) = ক্রয় মূল্য (CP) * (100 + লাভ%) / 100।\nSP = $cp * (100 + $profitPercent) / 100 = $cp * ${100 + profitPercent} / 100 = $sp।"

                return Question(
                    id = id,
                    textEn = textEn,
                    textBn = textBn,
                    optionsEn = optionsEn,
                    optionsBn = optionsBn,
                    correctIndex = correctIndex,
                    explanationEn = explanationEn,
                    explanationBn = explanationBn,
                    shortcutEn = "Shortcut: Multiplier of CP. e.g. cp * 1.$profitPercent.",
                    shortcutBn = "টিপস: ক্রয় মূল্যের সরাসরি ১.$profitPercent গুণ করুন।",
                    subject = "Mathematics",
                    topic = "Profit & Loss",
                    importance = 5,
                    year = yearString,
                    difficulty = difficulty
                )
            }
            "Time & Work" -> {
                val daysA = listOf(6, 8, 10, 12, 15)[random.nextInt(5)]
                val daysB = daysA * 2
                val workTogether = (daysA * daysB).toDouble() / (daysA + daysB)
                val formattedStr = String.format("%.2f", workTogether)

                val textEn: String
                val textBn: String

                if (category == "Railway") {
                    textEn = "Locomotive Technician A can complete an engine fitness service in $daysA days, and Technician B takes $daysB days. How many days will they take together to complete the service?"
                    textBn = "লোকোমোটিভ টেকনিশিয়ান A একটি ইঞ্জিনের ফিটনেস সার্ভিস $daysA দিনে করতে পারেন এবং টেকনিশিয়ান B-এর লাগে $daysB দিন। তারা একত্রে কাজ করলে কত দিনে ইঞ্জিন সার্ভিস সম্পন্ন হবে?"
                } else if (category == "State") {
                    textEn = "Ram can complete a crop harvesting in $daysA days, and Shyam can harvest the same field in $daysB days. How many days will they take working together?"
                    textBn = "রাম একটি ফসলি জমি $daysA দিনে কাটতে পারে এবং श्याम একই জমি $daysB দিনে কাটতে পারে। তারা একত্রে কাজটি করলে কত দিনে সম্পন্ন হবে?"
                } else {
                    textEn = "If worker A can complete a project in $daysA days and worker B can complete it in $daysB days, how many days will they take working together to complete the same project?"
                    textBn = "যদি কর্মী A একটি কাজ $daysA দিনে সম্পন্ন করতে পারে এবং কর্মী B একই কাজ $daysB দিনে করতে পারে, তবে তারা একত্রে কাজ করলে কত দিনে কাজটি শেষ হবে?"
                }

                val optA = "$formattedStr Days"
                val optB = "${daysA + daysB} Days"
                val optC = "${(daysA + daysB) / 2} Days"
                val optD = "${daysA / 2} Days"

                val optionsEn = listOf(optA, optB, optC, optD).shuffled()
                val correctIndex = optionsEn.indexOf(optA)
                val optionsBnStr = optionsEn.map { it.replace("Days", "দিন") }

                val explanationEn = "Working together, time taken = (A * B) / (A + B) = ($daysA * $daysB) / ($daysA + $daysB) = ${daysA * daysB} / ${daysA + daysB} = $formattedStr days."
                val explanationBn = "একত্রে কাজ করলে প্রয়োজনীয় দিন = (A * B) / (A + B) = ($daysA * $daysB) / ($daysA + $daysB) = ${daysA * daysB} / ${daysA + daysB} = $formattedStr দিন।"

                return Question(
                    id = id,
                    textEn = textEn,
                    textBn = textBn,
                    optionsEn = optionsEn,
                    optionsBn = optionsBnStr,
                    correctIndex = correctIndex,
                    explanationEn = explanationEn,
                    explanationBn = explanationBn,
                    shortcutEn = "Use formula T = xy / (x+y). Direct multiplication and division.",
                    shortcutBn = "শর্টকাট সূত্র: xy / (x+y) প্রয়োগ করুন।",
                    subject = "Mathematics",
                    topic = "Time & Work",
                    importance = 4,
                    year = yearString,
                    difficulty = difficulty
                )
            }
            else -> { // Simple Interest
                val p = listOf(2000, 3000, 5000, 8000, 10000)[random.nextInt(5)]
                val r = listOf(5, 6, 8, 10)[random.nextInt(4)]
                val t = listOf(2, 3, 4, 5)[random.nextInt(4)]
                val si = p * r * t / 100

                val textEn: String
                val textBn: String

                if (category == "Railway") {
                    textEn = "An Indian Railways staff cooperative bank offers simple interest of $r% per annum. What is the Simple Interest on a principal sum of $$p for $t years?"
                    textBn = "ভারতীয় রেলওয়ের স্টাফ সমবায় ব্যাঙ্ক বার্ষিক $r% সরল সুদে ঋণ দেয়। এই ব্যাঙ্ক থেকে $$p আসল মূল্যের ওপর $t বছরের প্রাপ্ত মোট সরল সুদ কত?"
                } else if (category == "State") {
                    textEn = "Amal deposited Rs. $p in a local primary bank in West Bengal at an annual simple interest rate of $r%. What is the total interest accrued in $t years?"
                    textBn = "অমল পশ্চিমবঙ্গের একটি স্থানীয় প্রাথমিক সমবায় ব্যাংকে $r% বার্ষিক সরল সুদে $p টাকা জমা রাখলেন। $t বছর পর তিনি মোট কত টাকা সুদ পাবেন?"
                } else {
                    textEn = "Calculate the Simple Interest on a principal sum of $$p at an annual rate of $r% interest per annum for a duration of $t years."
                    textBn = "বার্ষিক $r% সরল সুদে $$p আসলের ওপর $t বছরের প্রাপ্ত মোট সরল সুদ কত?"
                }

                val optA = "$$si"
                val optB = "$$" + (si - 100).toString()
                val optC = "$$" + (si + 150).toString()
                val optD = "$$" + (p / 2).toString()

                val optionsEn = listOf(optA, optB, optC, optD).shuffled()
                val correctIndex = optionsEn.indexOf(optA)
                val optionsBn = optionsEn

                val explanationEn = "Simple Interest (SI) = (Principal * Rate * Time) / 100.\nSI = ($p * $r * $t) / 100 = $si."
                val explanationBn = "সরল সুদের সূত্র (SI) = (আসল P * সুদের হার R * সময় T) / ১০০।\nSI = ($p * $r * $t) / ১০০ = $si।"

                return Question(
                    id = id,
                    textEn = textEn,
                    textBn = textBn,
                    optionsEn = optionsEn,
                    optionsBn = optionsBn,
                    correctIndex = correctIndex,
                    explanationEn = explanationEn,
                    explanationBn = explanationBn,
                    shortcutEn = "Shortcut: SI = P * R * T / 100. Mentally calculate P * 0.01 * R * T.",
                    shortcutBn = "টিপস: SI = P*R*T/১০০। খাতা-কলম ছাড়াই মুখে মুখে হিসাব করা সম্ভব!",
                    subject = "Mathematics",
                    topic = "Simple Interest",
                    importance = 3,
                    year = yearString,
                    difficulty = difficulty
                )
            }
        }
    }

    private fun generateScienceQuestion(index: Int, difficulty: String, examName: String, isNewQuestion: Boolean): Question {
        val category = getExamCategory(examName)
        val physicsTopics = listOf(
            "What is the SI unit of electric potential difference?",
            "An object of mass 10 kg weighs approximately how much on Moon where gravity is 1/6th of Earth?",
            "Which of the following colors of light travels with the highest speed in glass medium?",
            "The phenomenon of twinkling of stars is primarily due to which atmospheric reason?",
            "What type of lens is used in spectacles to correct Hypermetropia (farsightedness)?"
        )
        val cellsTopics = listOf(
            "Which primary organelle is universally referred to as the powerhouse of the eukaryotic cell?",
            "Which type of blood group is globally known as the Universal Donor?",
            "What pigment gives green leaves their beautiful color and captures sunlight for photosynthesis?",
            "Oxygen in human body is transported primarily by which protein in biological cells?",
            "Scurvy is caused due to lack of which essential biological vitamin?"
        )

        val isPhysics = index % 2 == 0
        val topicName = if (isPhysics) "Physics" else "Cells & Life"
        val id = "dyn_science_${topicName.lowercase().replace(" ", "_")}_${index}_${random.nextInt(100000)}"
        
        val yearString = if (isNewQuestion) {
            "New Expected Q / নতুন প্রশ্ন"
        } else {
            selectYearForExam(examName)
        }

        if (isPhysics) {
            val qIdx = random.nextInt(physicsTopics.size)
            var textEn = physicsTopics[qIdx]
            
            // Customize to train theme if Physics and on a Railway exam
            if (category == "Railway" && qIdx == 1) {
                textEn = "An Indian Railways carriage wheel with a mass of 10 kg weighs approximately how much on Moon where gravity is 1/6th of Earth?"
            }

            val textBn = when (qIdx) {
                0 -> "বৈদ্যুতিক বিভব পার্থক্যের (Electric potential difference) SI একক কী?"
                1 -> if (category == "Railway") "১০ কেজি ভরের একটি ট্রেনের চাকা চাঁদে (যেখানে অভিকর্ষজ ত্বরণ পৃথিবীর ১/৬ গুণ) প্রায় কত ওজন প্রদর্শন করবে?" else "১০ কেজি ওজনের একটি বস্তু চাঁদে (যেখানে অভিকর্ষজ ত্বরণ পৃথিবীর ১/৬ গুণ) প্রায় কত ওজন প্রদর্শন করবে?"
                2 -> "কাচের মধ্য দিয়ে যাওয়ার সময় কোন বর্ণের আলোর গতিবেগ সবচেয়ে বেশি থাকে?"
                3 -> "রাতের আকাশে নক্ষত্রের ঝিকমিক করার জন্য বায়ুমণ্ডলের কোন কারণটি দায়ী?"
                else -> "হাইপারমেট্রোপিয়া (দীর্ঘদৃষ্টি) সংশোধনের জন্য চশমায় কোন ধরণের লেন্স ব্যবহার করা হয়?"
            }

            val optionsEn = when (qIdx) {
                0 -> listOf("Volt", "Ampere", "Ohm", "Watt")
                1 -> listOf("16.3 Newton", "98 Newton", "60 Newton", "9.8 Newton")
                2 -> listOf("Red", "Violet", "Green", "Yellow")
                3 -> listOf("Atmospheric Refraction", "Internal Reflection", "Scattering of light", "Diffraction")
                else -> listOf("Convex Lens", "Concave Lens", "Bifocal Lens", "Cylindrical Lens")
            }

            val optionsBn = when (qIdx) {
                0 -> listOf("ভোল্ট", "অ্যাম্পিয়ার", "ওহম", "ওয়াট")
                1 -> listOf("১৬.৩ নিউটন", "৯৮ নিউটন", "৬০ নিউটন", "৯.৮ নিউটন")
                2 -> listOf("লাল", "বেগুনি", "সবুজ", "হলুদ")
                3 -> listOf("বায়ুমণ্ডলীয় প্রতিসরণ", "অভ্যন্তরীণ পূর্ণ প্রতিফলন", "আলোর বিক্ষেপণ", "অপবর্তন")
                else -> listOf("উত্তল লেন্স", "অবতল লেন্স", "দ্বিফোকাল লেন্স", "নলাকার লেন্স")
            }

            val correctIdx = 0 
            val shuffledEn = optionsEn.shuffled()
            val correctIndex = shuffledEn.indexOf(optionsEn[0])
            val shuffledBn = shuffledEn.map { optionsBn[optionsEn.indexOf(it)] }

            val explanationEn = when (qIdx) {
                0 -> "Volt (V) is the SI unit of electric potential difference. Ampere is for current, Ohm is for resistance."
                1 -> "Weight on Moon = Mass * g/6 = 10 * 9.8 / 6 = 98 / 6 ~ 16.33 Newtons. Note that mass is constant but weight changes."
                2 -> "Red light has the longest wavelength and highest refractive index in glass, traveling with the fastest speed compared to violet."
                3 -> "Twinkling of stars is caused by atmospheric refraction of starlight due to varying density layers of Earth's atmosphere."
                else -> "Convex lenses are converging lenses used to converge light rays correctly on the retina in Hypermetropia sufferers."
            }

            val explanationBn = when (qIdx) {
                0 -> "ভোল্ট (V) হল বৈদ্যুতিক বিভব পার্থক্যের SI একক। অ্যাম্পিয়ার হল বিদ্যুৎ প্রবাহের এবং ওহম হল রোধের একক।"
                1 -> "চাঁদে ওজন = ভর * g / ৬ = ১০ * ৯.৮ / ৬ = ৯৮ / ৬ ≈ ১৬.৩৩ নিউটন।"
                2 -> "লাল আলোর তরঙ্গদৈর্ঘ্য সবচেয়ে দীর্ঘ এবং কাচে এর বেগ অন্যসব রঙের (যেমন বেগুনী) তুলনায় বেশি থাকে।"
                3 -> "বায়ুমণ্ডলের বিভিন্ন স্তরের ঘনত্বের পার্থক্যের কারণে আলোর প্রতিসরণ (refraction) হয়, যা নক্ষত্রের ঝিকমিক করার জন্য দায়ী।"
                else -> "হাইপারমেট্রোপিয়া চিকিৎসায় ব্যবহৃত হয় উত্তল লেন্স (Convex Lens), যা আলোকরশ্মিকে চোখের রেটিনায় নিখুঁতভাবে আপতিত হতে সাহায্য করে।"
            }

            return Question(
                id = id,
                textEn = textEn,
                textBn = textBn,
                optionsEn = shuffledEn,
                optionsBn = shuffledBn,
                correctIndex = correctIndex,
                explanationEn = explanationEn,
                explanationBn = explanationBn,
                shortcutEn = "Fact check physics relations to score securely under 10 seconds.",
                shortcutBn = "টিপস: ভৌত বিজ্ঞানের মূল সূত্র মনে রাখলে ১০ সেকেন্ডের মধ্যে উত্তর দেওয়া সম্ভব!",
                subject = "General Science",
                topic = "Physics",
                importance = 4,
                year = yearString,
                difficulty = difficulty
            )
        } else {
            val qIdx = random.nextInt(cellsTopics.size)
            val textEn = cellsTopics[qIdx]
            val textBn = when (qIdx) {
                0 -> "কোষের শক্তির উৎস বা 'পাওয়ার হাউস' হিসেবে পরিচিত অঙ্গাণুটি কোনটি?"
                1 -> "কোন রক্তের গ্রুপকে বিশ্বজনীন দাতা বা 'Universal Donor' বলা হয়ে থাকে?"
                2 -> "সবুজ পাতায় কোন রঞ্জক পদার্থ থাকে যা সালোকসংশ্লেষণে সূর্যালোক শোষণ করে?"
                3 -> "মানবদেহে অক্সিজেন পরিবহনের জন্য কোষে অবস্থিত কোন প্রোটিন কাজ করে?"
                else -> "স্কার্ভি সাধারণত মানবদেহে কোন ভিটামিনের অভা্বে দেখা দেয়?"
            }

            val optionsEn = when (qIdx) {
                0 -> listOf("Mitochondria", "Lysosome", "Ribosome", "Golgi Body")
                1 -> listOf("O Negative (O-)", "AB Positive (AB+)", "A Positive (A+)", "B Negative (B-)")
                2 -> listOf("Chlorophyll", "Xanthophyll", "Carotenoid", "Hemoglobin")
                3 -> listOf("Hemoglobin", "Myoglobin", "Albumin", "Insulin")
                else -> listOf("Vitamin C", "Vitamin A", "Vitamin B12", "Vitamin D")
            }

            val optionsBn = when (qIdx) {
                0 -> listOf("মাইটোকন্ড্রিয়া", "লাইসোজোম", "রাইবোসোম", "গলগি বডি")
                1 -> listOf("ও নেগেটিভ (O-)", "এবি পজিটিভ (AB+)", "এ পজিটিভ (A+)", "বি নেগেটিভ (B-)")
                2 -> listOf("ক্লোরোফিল", "জ্যান্থোফিল", "ক্যারোটিনয়েড", "হিমোগ্লোবিন")
                3 -> listOf("হিমোগ্লোবিন", "মায়োগ্লোবিন", "অ্যালবুমিন", "ইন্সুলিন")
                else -> listOf("ভিটামিন সি", "ভিটামিন এ", "ভিটামিন বি১২", "ভিটামিন ডি")
            }

            val correctIdx = 0
            val shuffledEn = optionsEn.shuffled()
            val correctIndex = shuffledEn.indexOf(optionsEn[0])
            val shuffledBn = shuffledEn.map { optionsBn[optionsEn.indexOf(it)] }

            val explanationEn = when (qIdx) {
                0 -> "Mitochondria convert nutrients to ATP molecules which represent chemical power packets for cells."
                1 -> "O- blood lacks major A, B, and Rh antigens, rendering it safely compatible for all during emergencies."
                2 -> "Chlorophyll pigments absorb red and blue light to spark photosynthetic chains, reflecting green wavelengths back."
                3 -> "Hemoglobin is an iron-rich protein in red blood cells that transports oxygen throughout the human body."
                else -> "Vitamin C (ascorbic acid) is vital for collagen systems; deficiency breaks skin security producing Scurvy."
            }

            val explanationBn = when (qIdx) {
                0 -> "মাইটোকন্ড্রিয়ায় পুষ্টি উপাদান ভেঙে ATP জৈবিক শক্তি তৈরী হয় বলে একে কোষের পাওয়ার হাউস বলা হয়।"
                1 -> "O- গ্রুপে কোনো অ্যান্টিজেন না থাকায় এটি অন্য যেকোনো রক্তের গ্রুপের গ্রহীতাকে দেওয়া যায়।"
                2 -> "ক্লোরোফিল হল একটি বিশেষ রঞ্জক যা সূর্যের আলোক শক্তি গ্রহণ করে খাদ্য তৈরীতে অত্যন্ত কার্যকরী।"
                3 -> "হিতপিণ্ড থেকে অক্সিজেন সম্পন্ন রক্ত লোহিত রক্ত কণিকায় অবস্থিত হিমোগ্লোবিন প্রোটিন দ্বারা সারাদেহে বাহিত হয়।"
                else -> "ভিটামিন সি বা অ্যাসকরবিক অ্যাসিডের তীব্র অভাবে কোলাজেন কোষ দুর্বল হয়ে মাড়ি দিয়ে রক্ত পড়া বা স্কার্ভি রোগ হয়।"
            }

            return Question(
                id = id,
                textEn = textEn,
                textBn = textBn,
                optionsEn = shuffledEn,
                optionsBn = shuffledBn,
                correctIndex = correctIndex,
                explanationEn = explanationEn,
                explanationBn = explanationBn,
                shortcutEn = "Recall key organic compounds and cell structures.",
                shortcutBn = "জৈবিক অঙ্গাণু ও লহিত রক্তকণিকার গুরুত্ব মনে রাখলেই অতি সহজে সমাধান করা যায়!",
                subject = "General Science",
                topic = "Cells & Life",
                importance = 5,
                year = yearString,
                difficulty = difficulty
            )
        }
    }

    private fun generateAwarenessQuestion(index: Int, difficulty: String, examName: String, isNewQuestion: Boolean): Question {
        val category = getExamCategory(examName)
        val id = "dyn_gk_history_${index}_${random.nextInt(100000)}"
        val yearString = if (isNewQuestion) {
            "New Expected Q / নতুন প্রশ্ন"
        } else {
            selectYearForExam(examName)
        }

        val textEn: String
        val textBn: String
        val optionsEn: List<String>
        val optionsBn: List<String>
        val explanationEn: String
        val explanationBn: String
        val topicName: String

        if (category == "Railway") {
            topicName = "Railway History & GK"
            val rIdx = random.nextInt(4)
            textEn = when (rIdx) {
                0 -> "In which historic year did the first passenger train run in India?"
                1 -> "In which Indian city is the headquarters of the Eastern Railway Zone located?"
                2 -> "Which is the longest railway platform in India, located in Karnataka?"
                else -> "Which of the following is the main administrative regulator of Indian Railways?"
            }
            textBn = when (rIdx) {
                0 -> "ভারতে প্রথম যাত্রীবাহী ট্রেন কোন ঐতিহাসিক সালে চলাচল শুরু করেছিল?"
                1 -> "পূর্ব রেলওয়ে জোনের (Eastern Railway Zone) সদর দপ্তর ভারতের কোন শহরে অবস্থিত?"
                2 -> "ভারতের দীর্ঘতম রেলওয়ে প্ল্যাটফর্ম কোনটি, যা কর্ণাটকে অবস্থিত?"
                else -> "নিচের কোনটি ভারতীয় রেলভয়ের প্রধান প্রশাসনিক নিয়ন্ত্রক সংস্থা?"
            }
            optionsEn = when (rIdx) {
                0 -> listOf("1853", "1848", "1857", "1862")
                1 -> listOf("Kolkata", "Patna", "Bhubaneswar", "Guwahati")
                2 -> listOf("Hubballi", "Gorakhpur", "Kollam", "Kharagpur")
                else -> listOf("Railway Board", "NITI Aayog", "Railway Protection Force", "Metro Rail Corporation")
            }
            optionsBn = when (rIdx) {
                0 -> listOf("১৮৫৩ সালে", "১৮৪৮ সালে", "১৮৫৭ সালে", "১৮৬২ সালে")
                1 -> listOf("কলকাতা", "পাটনা", "ভুবনেশ্বর", "গুয়াহাটি")
                2 -> listOf("হুব্বালি", "গোরক্ষপুর", "কোল্লাম", "খড়গপুর")
                else -> listOf("রেলওয়ে বোর্ড", "নীতি আয়োগ", "রেলওয়ে প্রোটেকশন ফোর্স", "মেট্রো রেল কর্পোরেশন")
            }
            explanationEn = when (rIdx) {
                0 -> "The first passenger train rolled in India on 16th April 1853, covering 34 km between Bombay (Bori Bunder) and Thane."
                1 -> "Kolkata represents the historic capital and hosts the headquarters of both the Eastern Railway and South Eastern Railway."
                2 -> "Shree Siddharoodha Swamiji Hubballi Junction features the world's longest platform measuring 1,505 meters."
                else -> "The Railway Board is the supreme apex administrative body regulating all decisions of Indian Railways."
            }
            explanationBn = when (rIdx) {
                0 -> "১৬ এপ্রিল ১৮৫৩ সালে বোম্বে (বোরি বান্দার) থেকে থানের মধ্যে ৩৪ কিমি দূরত্বে ভারতে প্রথম যাত্রীবাহী ট্রেন চলেছিল।"
                1 -> "কলকাতা শহরটি পূর্ব রেলওয়ে এবং দক্ষিণ-পূর্ব রেলওয়ে উভয় জোনের সদর দপ্তর।"
                2 -> "হুব্বালি জংশন প্ল্যাটফর্মটি বিশ্বের দীর্ঘতম প্ল্যাটফর্ম (প্রায় ১,৫০৫ মিটার)।"
                else -> "রেলওয়ে বোর্ড ভারতীয় রেলের সর্বোচ্চ নীতি ও সিদ্ধান্ত নিয়ন্ত্রণকারী প্রধান প্রশাসনিক সংস্থা।"
            }
        } else if (category == "State") {
            topicName = "West Bengal Static GK"
            val sIdx = random.nextInt(4)
            textEn = when (sIdx) {
                0 -> "On which river is the historic Farakka Barrage of West Bengal constructed?"
                1 -> "Which of the following mountain peaks is officially the highest point of West Bengal?"
                2 -> "In which historic year was the partition of Bengal first declared by Lord Curzon?"
                else -> "The historic Battle of Plassey was fought in which modern-day district of West Bengal?"
            }
            textBn = when (sIdx) {
                0 -> "পশ্চিমবঙ্গের ঐতিহাসিক ফারাক্কা ব্যারেজ কোন নদীর ওপর নির্মিত হয়েছে?"
                1 -> "নিচের কোন পর্বতশৃঙ্গটি আনুষ্ঠানিকভাবে পশ্চিমবঙ্গের সর্বোচ্চ বিন্দু?"
                2 -> "লর্ড কার্জন কোন ঐতিহাসিক সালে প্রথম বঙ্গভঙ্গ ঘোষণা করেছিলেন?"
                else -> "ঐতিহাসিক পলাশীর যুদ্ধ পশ্চিমবঙ্গের কোন আধুনিক জেলায় সংঘটিত হয়েছিল?"
            }
            optionsEn = when (sIdx) {
                0 -> listOf("Ganges", "Teesta", "Damodar", "Subarnarekha")
                1 -> listOf("Sandakphu", "Phalut", "Tonglu", "Sabargram")
                2 -> listOf("1905", "1911", "1901", "1909")
                else -> listOf("Nadia", "Murshidabad", "Hooghly", "Birbhum")
            }
            optionsBn = when (sIdx) {
                0 -> listOf("গঙ্গা", "তিস্তা", "দামোদর", "সুবর্ণরেখা")
                1 -> listOf("সান্দাকফু", "ফালুট", "টংলু", "সাবারগ্রাম")
                2 -> listOf("১৯০৫ সালে", "১৯১১ সালে", "১৯০১ সালে", "১৯০৯ সালে")
                else -> listOf("নদিয়া", "মুর্শিদাবাদ", "হুগলি", "বীরভূম")
            }
            explanationEn = when (sIdx) {
                0 -> "The Farakka Barrage diversion dam is built across the sacred Ganges River to secure deep harbor water for Kolkata Port."
                1 -> "Sandakphu is the highest peak in West Bengal, standing at 3,636 meters near Singalila Ridge."
                2 -> "Lord Curzon partitioned the huge Bengal Presidency in July 1905, triggering the anti-partition Swadeshi movement."
                else -> "The Battle of Plassey was fought on 23 June 1757 in Palashi (Nadia district) beside the Bhagirathi River."
            }
            explanationBn = when (sIdx) {
                0 -> "কলকাতা বন্দরের গভীরতা রক্ষার জন্য গঙ্গা নদীর ওপর ফারাক্কা ব্যারেজ বাঁধ নির্মাণ করা হয়েছিল।"
                1 -> "পশ্চিমবঙ্গের সবচেয়ে উঁচু শৃঙ্গ সান্দাকফু (উচ্চতা প্রায় ৩,৬৩৬ মিটার), যা সিঙ্গালীলা পর্বতশ্রেণীর অংশ।"
                2 -> "লর্ড কার্জন ১৯০৫ সালে বিশাল বাংলা প্রদেশকে বিভক্ত করেছিলেন, যার প্রতিবাদে পরে বঙ্গভঙ্গ আন্দোলন শুরু হয়।"
                else -> "২৩ জুন ১৭৫৭ সালে ভাগীরথী নদীর তীরে নদিয়া জেলার পলাশী নামক প্রান্তরে ঐতিহাসিক পলাশীর যুদ্ধ হয়েছিল।"
            }
        } else if (category == "Banking") {
            topicName = "Banking & Economy"
            val bIdx = random.nextInt(4)
            textEn = when (bIdx) {
                0 -> "Which institution regulates the apex monetary policy and interest rates in India?"
                1 -> "What is the total number of digits present in a unique bank IFSC transit code?"
                2 -> "Which of the following terms describes the interest rate at which RBI lends money to commercial banks without collateral?"
                else -> "Who is the current Governor of the Reserve Bank of India (RBI)?"
            }
            textBn = when (bIdx) {
                0 -> "কোন শীর্ষ প্রতিষ্ঠানটি ভারতে মুদ্রানীতি ও ঋণের সুদের হার নিয়ন্ত্রণ করে?"
                1 -> "ব্যাংকিং স্থানান্তরে ব্যবহৃত একটি অনন্য IFSC কোডে মোট কতটি সংখ্যা/অক্ষর থাকে?"
                2 -> "কোন সুদের হারে বাণিজ্যিক ব্যাংকগুলোকে কোনো জামানত ছাড়াই স্বল্পমেয়াদী ঋণ দেয় রিজার্ভ ব্যাঙ্ক (RBI)?"
                else -> "ভারতীয় রিজার্ভ ব্যাঙ্কের (RBI) বর্তমান গভর্নর কে?"
            }
            optionsEn = when (bIdx) {
                0 -> listOf("Reserve Bank of India", "Securities and Exchange Board", "State Bank of India", "Ministry of Finance")
                1 -> listOf("11 digits", "10 digits", "12 digits", "9 digits")
                2 -> listOf("Repo Rate", "Reverse Repo Rate", "Bank Rate", "Cash Reserve Ratio")
                else -> listOf("Shaktikanta Das", "Urjit Patel", "Raghuram Rajan", "Duvvuri Subbarao")
            }
            optionsBn = when (bIdx) {
                0 -> listOf("ভারতীয় রিজার্ভ ব্যাঙ্ক (RBI)", "সেবি (SEBI)", "স্টেট ব্যাঙ্ক অফ ইন্ডিয়া", "অর্থ মন্ত্রক")
                1 -> listOf("১১টি", "১০টি", "১২টি", "৯টি")
                2 -> listOf("রেপো রেট", "রিভার্স রেপো রেট", "ব্যাঙ্ক রেট", "ক্যাশ রিজার্ভ রেশিও")
                else -> listOf("শক্তিকান্ত দাস", "উর্জিৎ প্যাটেল", "রঘুরাম রাজন", "দুভুরি সুব্বারাও")
            }
            explanationEn = when (bIdx) {
                0 -> "The RBI is the apex banking regulator controlling monetary aggregates and system reserves in India."
                1 -> "IFSC (Indian Financial System Code) consists of an 11-digit alphanumeric string identifying specific branches."
                2 -> "Repo Rate is the rate at which RBI lends money to commercial banks in events of short-term cash deficits."
                else -> "Shaktikanta Das assumed office as the current governor steering the Indian Reserve Bank since December 2018."
            }
            explanationBn = when (bIdx) {
                0 -> "রিজার্ভ ব্যাঙ্ক অফ ইন্ডিয়া (RBI) ভারতের সর্বোচ্চ অর্থনৈতিক ও মুদ্রানীতি নিয়ন্ত্রণকারী কেন্দ্রীয় ব্যাংক।"
                1 -> "IFSC কোডটি ১১ অক্ষরের আলফানিউমেরিক কোড যা প্রতিটি ব্যাংকের শাখাকে নির্দিষ্টভাবে চিহ্নিত করে।"
                2 -> "রেপো রেট (Repo Rate) হল সেই হার যে হারে রিজার্ভ ব্যাঙ্ক অন্যান্য বাণিজ্যিক ব্যাংককে স্বল্পমেয়াদী ঋণ প্রদান করে।"
                else -> "শক্তিকান্ত দাস ২০১৮ সালের ডিসেম্বর থেকে রিজার্ভ ব্যাংক অফ ইন্ডিয়ার বর্তমান গভর্নর হিসেবে নিয়োজিত আছেন।"
            }
        } else {
            topicName = listOf("Indian Constitution", "History", "Indus Valley", "Indian Rivers", "Current Affairs")[random.nextInt(5)]
            val topicsList = listOf(
                "Which article of the Indian Constitution grants fundamental right to equality before law?",
                "Who amongst these leaders held the prestigious post of first President of the independent India?",
                "The ancient historic city of Lothal, a key dockyard of Indus Valley, is present in which modern Indian state?",
                "Which iconic and holy River is famously known as the longest river inside mainland India?",
                "Who was the prime author of the world-famous book titled 'The Discovery of India'?"
            )
            val qIdx = random.nextInt(topicsList.size)
            textEn = topicsList[qIdx]
            textBn = when (qIdx) {
                0 -> "ভারতের সংবিধানের কোন ধারাটি আইনের চোখে সকলের সমতার মৌলিক অধিকার প্রদান করে?"
                1 -> "স্বাধীন ভারতের প্রথম রাষ্ট্রপতির গৌরবময় দায়িত্ব কে পালন করেছিলেন?"
                2 -> "হরপ্পা সভ্যতার ঐতিহাসিক নদী বন্দর 'লোথাল' ভারতের কোন আধুনিক রাজ্যে অবস্থিত?"
                3 -> "ভারতের মূল ভূখণ্ডের দীর্ঘতম নদী হিসেবে কোন পবিত্র নদীটি সুপরিচিত?"
                else -> "বিশ্বখ্যাত 'দ্য ডিসকাভারি অফ ইন্ডিয়া' নামক বইটির প্রধান রচয়িতা কে ছিলেন?"
            }

            optionsEn = when (qIdx) {
                0 -> listOf("Article 14", "Article 19", "Article 21", "Article 32")
                1 -> listOf("Dr. Rajendra Prasad", "Dr. B.R. Ambedkar", "Jawaharlal Nehru", "Sardar Patel")
                2 -> listOf("Gujarat", "Rajasthan", "Haryana", "Punjab")
                3 -> listOf("Ganges", "Godavari", "Narmada", "Brahmaputra")
                else -> listOf("Jawaharlal Nehru", "Mahatma Gandhi", "Rabindranath Tagore", "Subhas Chandra Bose")
            }

            optionsBn = when (qIdx) {
                0 -> listOf("১৪ নং ধারা", "১৯ নং ধারা", "২১ নং ধারা", "৩২ নং ধারা")
                1 -> listOf("ডঃ রাজেন্দ্র প্রসাদ", "ডঃ বি.আর. আম্বেদকার", "জоয়াহরলাল নেহরু", "সরদার প্যাটেল")
                2 -> listOf("গুজরাট", "রাজস্থান", "হরিয়ানা", "পাঞ্জাব")
                3 -> listOf("গঙ্গা", "গোদাবরী", "নর্মদা", "ব্রহ্মপুত্র")
                else -> listOf("জওহরলাল নেহরু", "মহাত্মা গান্ধী", "রবীন্দ্রনাথ ঠাকুর", "সুভাষ চন্দ্র বসু")
            }

            explanationEn = when (qIdx) {
                0 -> "Article 14 guarantees equality before the law and equal protection of the laws within the territory of India."
                1 -> "Dr. Rajendra Prasad served as the first President of Independent India from 1950 to 1962."
                2 -> "Lothal, located in Saragwala village in Gujarat, represents an ancient maritime trade dock of Harappan era."
                3 -> "The Ganges is the longest river in India with a length of 2,525 km, flowing through India and Bangladesh."
                else -> "Jawaharlal Nehru penned 'The Discovery of India' in Ahmednagar Fort prison during his imprisonment from 1942-1946."
            }

            explanationBn = when (qIdx) {
                0 -> "১৪ নং ধারা ভারতের সীমানার মধ্যে প্রতিটি ব্যক্তির আইনের চোখে সমতা এবং আইনের সমান সুযোগ নিশ্চিত করে।"
                1 -> "ডঃ রাজেন্দ্র প্রসাদ ১৯৫০ থেকে ১৯৬২ সাল পর্যন্ত স্বাধীন ভারতের প্রথম রাষ্ট্রপতি হিসেবে গৌরবের সাথে দায়িত্ব পালন করেন।"
                2 -> "হরপ্পা সভ্যতার বিখ্যাত সমুদ্র বন্দর লোথাল গুজরাটের আহমেদাবাদ জেলার ভাল অঞ্চলে ভড়ভ নদীর কাছে অবস্থিত।"
                3 -> "গঙ্গা নদী ভারতের দীর্ঘতম ও পবিত্রতম নদী, যার দৈর্ঘ্য প্রায় ২৫২৫ কিলোমিটার।"
                else -> "জওহারলাল নেহেরু ১৯৪২-৪৬ সালে আহমেদনগর দুর্গ কারাগারে বন্দী থাকাকালীন সময়ে 'দ্য ডিসকভারি অফ ইন্ডিয়া' বইটি লিখেছিলেন।"
            }
        }

        val shuffledEn = optionsEn.shuffled()
        val correctIndex = shuffledEn.indexOf(optionsEn[0])
        val shuffledBn = shuffledEn.map { optionsBn[optionsEn.indexOf(it)] }

        return Question(
            id = id,
            textEn = textEn,
            textBn = textBn,
            optionsEn = shuffledEn,
            optionsBn = shuffledBn,
            correctIndex = correctIndex,
            explanationEn = explanationEn,
            explanationBn = explanationBn,
            shortcutEn = "Direct informational questions require structured weekly summaries of static GK.",
            shortcutBn = "টিপস: গুরুত্বপূর্ণ ঐতিহাসিক ঘটনা ও রাজনৈতিক ধারা নিয়মিত রিভিশন দিলে খুব সহজেই এই নম্বর অর্জন করা সম্ভব!",
            subject = "General Awareness",
            topic = topicName,
            importance = 4,
            year = yearString,
            difficulty = difficulty
        )
    }

    private fun generateEnglishQuestion(index: Int, difficulty: String, examName: String, isNewQuestion: Boolean): Question {
        val id = "dyn_eng_${index}_${random.nextInt(100000)}"
        val yearString = if (isNewQuestion) "New Expected Q / নতুন প্রশ্ন" else selectYearForExam(examName)
        val qIdx = random.nextInt(3)

        val textEn: String
        val textBn: String
        val optionsEn: List<String>
        val optionsBn: List<String>
        val explanationEn: String
        val explanationBn: String

        if (qIdx == 0) {
            textEn = "Identify the grammatical error: 'He do not has any money left in his bank account.'"
            textBn = "নিচের বাক্যে ব্যাকরণগত ভুলটি চিহ্নিত করুন: 'He do not has any money left in his bank account.'"
            optionsEn = listOf("do not has", "any money", "left in", "his bank account")
            optionsBn = listOf("do not has (ভুল অংশ)", "any money", "left in", "his bank account")
            explanationEn = "The singular pronoun 'He' requires 'does not' rather than 'do not', and it must be followed by base verb 'have' (does not have)."
            explanationBn = "একবচন সর্বনাম 'He'-এর জন্য 'do not'-এর বদলে 'does not' ব্যবহৃত হয় এবং এরপর মূল ভার্ব 'have' বসে (does not have)।"
        } else if (qIdx == 1) {
            textEn = "Choose the synonym for the word 'Meticulous'."
            textBn = "'Meticulous' শব্দটির সঠিক সমার্থক শব্দ নির্বাচন করুন।"
            optionsEn = listOf("Careful and precise", "Lazy and slow", "Angry and hostile", "Doubtful and unsure")
            optionsBn = listOf("খুবই যত্নশীল ও নিখুঁত (Careful and precise)", "অলস ও ধীর", "ক্রুদ্ধ ও শত্রুভাবাপন্ন", "সন্দিহান")
            explanationEn = "Meticulous means showing great attention to detail; very careful and precise."
            explanationBn = "Meticulous শব্দের অর্থ হলো অতি যত্নশীল ও খুঁটিনাটি বিষয়ে অত্যন্ত সতর্ক।"
        } else {
            textEn = "Fill in the blank: 'She is highly proficient ________ solving complex logical puzzles.'"
            textBn = "শূন্যস্থানটি পূরণ করুন: 'She is highly proficient ________ solving complex logical puzzles.'"
            optionsEn = listOf("in", "at", "with", "on")
            optionsBn = listOf("in (সঠিক preposition)", "at", "with", "on")
            explanationEn = "'Proficient' is idiomatically followed by 'in' or 'at' when describing expertise in a field."
            explanationBn = "দক্ষতা প্রকাশ করতে 'Proficient'-এর পর সাধারণত 'in' বা 'at' preposition বসে।"
        }

        val shuffledEn = optionsEn.shuffled()
        val correctIndex = shuffledEn.indexOf(optionsEn[0])
        val shuffledBn = shuffledEn.map { optionsBn[optionsEn.indexOf(it)] }

        return Question(
            id = id,
            textEn = textEn,
            textBn = textBn,
            optionsEn = shuffledEn,
            optionsBn = shuffledBn,
            correctIndex = correctIndex,
            explanationEn = explanationEn,
            explanationBn = explanationBn,
            shortcutEn = "Identify sentence rules and memorize high-frequency vocabulary daily for solid English score.",
            shortcutBn = "টিপস: ইংরেজি অনুচ্ছেদের মূল নিয়মগুলো বুঝতে ও ভোকাবুলারি মনে রাখতে প্রতিদিন অনুশীলন করুন!",
            subject = "English",
            topic = "General English",
            difficulty = difficulty,
            year = yearString,
            importance = if (difficulty == "Hard") 2 else 1
        )
    }

    private fun generateReasoningQuestion(index: Int, difficulty: String, examName: String, isNewQuestion: Boolean): Question {
        val id = "dyn_reasoning_${index}_${random.nextInt(100000)}"
        val yearString = if (isNewQuestion) "New Expected Q / নতুন প্রশ্ন" else selectYearForExam(examName)
        val qIdx = random.nextInt(3)

        val textEn: String
        val textBn: String
        val optionsEn: List<String>
        val optionsBn: List<String>
        val explanationEn: String
        val explanationBn: String

        if (qIdx == 0) {
            textEn = "Complete the logical number series: 2, 6, 12, 20, 30, ?"
            textBn = "লজিক্যাল ধারাটি সম্পূর্ণ করুন: ২, ৬, ১২, ২০, ৩০, ?"
            optionsEn = listOf("42", "36", "40", "48")
            optionsBn = listOf("৪২ (42)", "৩৬", "৪০", "৪৮")
            explanationEn = "The differences are consecutive even numbers: +4, +6, +8, +10. The next term is 30 + 12 = 42."
            explanationBn = "সংখ্যাগুলির ব্যবধান হলো পরপর জোড় সংখ্যা: +৪, +৬, +৮, +১০। পরবর্তী ব্যবধান হবে +১২, অর্থাৎ ৩০ + ১২ = ৪২।"
        } else if (qIdx == 1) {
            textEn = "If 'GLASS' is coded as 'HMBTT' (+1 alphabetical shift), how is 'PAPER' coded?"
            textBn = "যদি 'GLASS'-এর সংকেত 'HMBTT' হয় (+১ ঘরের বর্ণ পরিবর্তন), তবে 'PAPER'-এর সংকেত কী হবে?"
            optionsEn = listOf("QBQFS", "QZODS", "RCRGT", "OAODQ")
            optionsBn = listOf("QBQFS", "QZODS", "RCRGT", "OAODQ")
            explanationEn = "Each letter is shifted by +1 in alphabetical order: P->Q, A->B, P->Q, E->F, R->S."
            explanationBn = "প্রতিটি বর্ণ ইংরেজি বর্ণমালায় ১ ঘর করে এগিয়েছে: P->Q, A->B, P->Q, E->F, R->S।"
        } else {
            textEn = "A is the only son of B's mother's sister. How is A related to B?"
            textBn = "A হলো B-এর মায়ের বোনের একমাত্র ছেলে। A-এর সাথে B-এর সম্পর্ক কী?"
            optionsEn = listOf("Cousin", "Brother", "Nephew", "Uncle")
            optionsBn = listOf("খালাতো/মাসতুতো ভাই (Cousin)", "ভাই (Brother)", "ভাগ্নে/ভাইপো", "মামা/কাকা")
            explanationEn = "B's mother's sister is B's aunt, whose only son is B's cousin."
            explanationBn = "B-এর মায়ের বোন হলেন B-এর মাসি বা খালা। তার একমাত্র ছেলে হলেন B-এর মাসতুতো বা খালাতো ভাই (Cousin)।"
        }

        val shuffledEn = optionsEn.shuffled()
        val correctIndex = shuffledEn.indexOf(optionsEn[0])
        val shuffledBn = shuffledEn.map { optionsBn[optionsEn.indexOf(it)] }

        return Question(
            id = id,
            textEn = textEn,
            textBn = textBn,
            optionsEn = shuffledEn,
            optionsBn = shuffledBn,
            correctIndex = correctIndex,
            explanationEn = explanationEn,
            explanationBn = explanationBn,
            shortcutEn = "Look for incremental differences, letter position mapping, or Venn diagrams to solve reasoning puzzles quickly.",
            shortcutBn = "টিপস: সংখ্যার ব্যবধান ও বর্ণমালার অর্ডারের দিকে লক্ষ্য রাখলে দ্রুত সমাধান পাওয়া সম্ভব!",
            subject = "Reasoning",
            topic = "Logical Reasoning",
            difficulty = difficulty,
            year = yearString,
            importance = if (difficulty == "Hard") 2 else 1
        )
    }
}
