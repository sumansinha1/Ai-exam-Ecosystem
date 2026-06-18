package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Screen {
    Splash,
    Onboarding,
    Login,
    Register,
    Dashboard,
    Exams,
    ExamDetail, // specific exam subject list
    TopicPath, // Mathematics -> Percentage details
    QuizSolver, // AI Question Solver
    PdfUpload, // PDF Extractor
    ImportantQuestions, // AI Important Detection
    PreviousYearQuestions,
    AiAssistant, // Chat
    StudyPlanner,
    BookmarkPage,
    HistoryPage,
    LeaderboardPage,
    ProfilePage,
    SettingsPage,
    AdminPanel,
    MockTestSetup, // select mode & difficulty
    TestInterface, // active exam screen
    ResultScreen, // result statistics
    AnswerReviewScreen, // review answers block
    MistakeBookScreen,
    CurrentAffairsScreen
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(application.applicationContext)

    // --- Localization and Theme ---
    var isEnglish by mutableStateOf(true)
    var isDarkTheme by mutableStateOf(true)

    // --- Authentication Profile (with SharedPreferences persistence and photo support) ---
    private val prefs = application.getSharedPreferences("user_profile_prefs", Context.MODE_PRIVATE)

    var userName by mutableStateOf(prefs.getString("user_name", "Sumit Sen") ?: "Sumit Sen")
    var userEmail by mutableStateOf(prefs.getString("user_email", "sumit.sen@aistudio.com") ?: "sumit.sen@aistudio.com")
    var userMobile by mutableStateOf(prefs.getString("user_mobile", "+91 98765 43210") ?: "+91 98765 43210")
    var userPhotoUri by mutableStateOf(prefs.getString("user_photo_uri", null))
    var testsCount by mutableStateOf(prefs.getInt("tests_count", 14))
    var accuracyPercent by mutableStateOf(prefs.getInt("accuracy_percent", 82))
    var averageScorePercent by mutableStateOf(prefs.getInt("average_score_percent", 78))
    var dailyStreak by mutableStateOf(prefs.getInt("daily_streak", 7))
    var userTargetExam by mutableStateOf(prefs.getString("user_target_exam", "RRB NTPC") ?: "RRB NTPC")
    var isLoggedIn by mutableStateOf(prefs.getBoolean("is_logged_in", false))

    fun setLoggedInState(loggedIn: Boolean) {
        isLoggedIn = loggedIn
        prefs.edit().putBoolean("is_logged_in", loggedIn).apply()
    }

    fun updateProfile(name: String, email: String, mobile: String, photoUri: String?, targetExam: String) {
        userName = name
        userEmail = email
        userMobile = mobile
        userPhotoUri = photoUri
        userTargetExam = targetExam
        prefs.edit().apply {
            putString("user_name", name)
            putString("user_email", email)
            putString("user_mobile", mobile)
            putString("user_photo_uri", photoUri)
            putString("user_target_exam", targetExam)
            apply()
        }
    }

    // --- Navigation Flow ---
    var currentScreen by mutableStateOf(Screen.Splash)
    var selectedExamCategory by mutableStateOf("Railway")
    var selectedExamName by mutableStateOf("RRB NTPC")
    var selectedSubject by mutableStateOf("Mathematics")
    var selectedTopic by mutableStateOf("Percentage")

    // --- Room Database Flows ---
    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarkDao.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mistakes: StateFlow<List<MistakeEntity>> = repository.mistakeDao.getAllMistakes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val testResults: StateFlow<List<MockTestResultEntity>> = repository.mockTestResultDao.getAllResults()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val extractedPDFs: StateFlow<List<PDFEntity>> = repository.pdfDao.getAllPDFs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studyPlans: StateFlow<List<StudyPlanEntity>> = repository.studyPlanDao.getAllPlans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Mock Test State Machine ---
    var testMode by mutableStateOf("Practice") // "Practice" or "Exam"
    var testDifficulty by mutableStateOf("Medium") // "Easy", "Medium", "Hard"
    var activeTestQuestions by mutableStateOf<List<Question>>(emptyList())
    var currentQuestionIndex by mutableStateOf(0)
    var selectedAnswersMap by mutableStateOf<Map<String, Int>>(emptyMap()) // QuestionId -> OptionIndex SELECTED
    var bookmarkedQuestionsSet by mutableStateOf<Set<String>>(emptySet())
    var activeTestTimeElapsedSeconds by mutableStateOf(0L)
    var activeTestTimeTotalSeconds by mutableStateOf(600L) // 10 minutes default
    var lastSavedResultId by mutableStateOf(-1)
    var activeResultEntity by mutableStateOf<MockTestResultEntity?>(null)

    // --- Solver and Assistant text values ---
    var aiSolverInputQuestion by mutableStateOf("")
    var aiSolverInputOptionA by mutableStateOf("")
    var aiSolverInputOptionB by mutableStateOf("")
    var aiSolverInputOptionC by mutableStateOf("")
    var aiSolverInputOptionD by mutableStateOf("")
    var aiSolverSolvingInProgress by mutableStateOf(false)
    var aiSolverResponseText by mutableStateOf("")

    // --- PDF Solver Upload states ---
    var solverUploadedPdfName by mutableStateOf("")
    var solverUploadedPdfError by mutableStateOf("")
    var solverParsingPdfInProgress by mutableStateOf(false)

    data class ParsedPdfQuestion(
        val q: String,
        val a: String = "",
        val b: String = "",
        val c: String = "",
        val d: String = ""
    )

    var solverParsedQuestions by mutableStateOf<List<ParsedPdfQuestion>>(emptyList())

    // --- AI Assistant Chat ---
    var aiAssistantPrompt by mutableStateOf("")
    var aiAssistantLoading by mutableStateOf(false)
    var aiAssistantChatLog by mutableStateOf<List<Pair<String, String>>>(
        listOf(
            "AI Assistant" to "Hello! Ask me any competitive exam questions, syllabus queries, or write 'Generate Railway MCQ' to test your knowledge!"
        )
    )

    // --- Study Planner inputs ---
    var aiStudyPlanResponse by mutableStateOf("")
    var aiStudyPlanLoading by mutableStateOf(false)

    // --- PDF Extractor inputs ---
    var pdfExtractionResultText by mutableStateOf("")
    var pdfExtractionLoading by mutableStateOf(false)

    init {
        // Load default checklist items for planner
        viewModelScope.launch {
            repository.studyPlanDao.clearPlans()
            repository.studyPlanDao.insertPlan(StudyPlanEntity(title = "Revise Percentage Short Tricks for SSC CGL", type = "Daily"))
            repository.studyPlanDao.insertPlan(StudyPlanEntity(title = "Complete Ancient Indian History Mock Quiz", type = "Daily"))
            repository.studyPlanDao.insertPlan(StudyPlanEntity(title = "Master Indus Valley dockyard concept", type = "Weekly"))
            repository.studyPlanDao.insertPlan(StudyPlanEntity(title = "Attempt SBI PO Prelims Adaptive Mock Test", type = "Weekly"))
        }
    }

    // --- Repository Access Methods ---
    fun toggleBookmark(question: Question) {
        viewModelScope.launch {
            val isAlreadyBookmarked = repository.bookmarkDao.isBookmarked(question.id)
            if (isAlreadyBookmarked) {
                repository.bookmarkDao.deleteBookmarkById(question.id)
            } else {
                val json = """
                    {"id":"${question.id}","textEn":"${question.textEn}","textBn":"${question.textBn}",
                    "optionsEn":["${question.optionsEn.joinToString("\",\"")}"],
                    "optionsBn":["${question.optionsBn.joinToString("\",\"")}"],
                    "correctIndex":${question.correctIndex},
                    "explanationEn":"${question.explanationEn}","explanationBn":"${question.explanationBn}",
                    "shortcutEn":"${question.shortcutEn}","shortcutBn":"${question.shortcutBn}",
                    "subject":"${question.subject}","topic":"${question.topic}","importance":${question.importance},"year":"${question.year}"}
                """.trimIndent()
                repository.bookmarkDao.insertBookmark(BookmarkEntity(question.id, json))
            }
        }
    }

    fun isBookmarked(questionId: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            val exists = repository.bookmarkDao.isBookmarked(questionId)
            callback(exists)
        }
    }

    fun solveWithAI() {
        if (aiSolverInputQuestion.isBlank()) return
        aiSolverSolvingInProgress = true
        aiSolverResponseText = ""
        viewModelScope.launch {
            val options = listOf(
                aiSolverInputOptionA,
                aiSolverInputOptionB,
                aiSolverInputOptionC,
                aiSolverInputOptionD
            )
            val result = repository.solveQuestionAI(
                questionText = aiSolverInputQuestion,
                options = options,
                isBengali = !isEnglish
            )
            aiSolverResponseText = result
            aiSolverSolvingInProgress = false
        }
    }

    fun submitAssistantPrompt() {
        if (aiAssistantPrompt.isBlank()) return
        val userPrompt = aiAssistantPrompt
        aiAssistantPrompt = ""
        aiAssistantChatLog = aiAssistantChatLog + ("User" to userPrompt)
        aiAssistantLoading = true

        viewModelScope.launch {
            val response = repository.getGeminiAIResponse(userPrompt)
            aiAssistantChatLog = aiAssistantChatLog + ("AI Assistant" to response)
            aiAssistantLoading = false
        }
    }

    fun generateStudyPlanWithAI() {
        aiStudyPlanLoading = true
        viewModelScope.launch {
            val response = repository.generateAIDevelStudyPlan(
                weakTopics = listOf("Percentage Word Problems", "Ratio Mixtures", "Indus Valley Geography", "Atmosphere Pressure Layers"),
                isBengali = !isEnglish
            )
            aiStudyPlanResponse = response
            aiStudyPlanLoading = false
        }
    }

    fun mockExtractPdfQuestions(fileName: String, sampleRawText: String) {
        pdfExtractionLoading = true
        pdfExtractionResultText = ""
        viewModelScope.launch {
            val response = repository.extractQuestionsFromPDFText(sampleRawText, !isEnglish)
            pdfExtractionResultText = response
            repository.pdfDao.insertPDF(PDFEntity(fileName = fileName, extractedQuestionsJson = response))
            pdfExtractionLoading = false
        }
    }

    fun parsePdfForSolver(context: android.content.Context, uri: android.net.Uri) {
        solverParsingPdfInProgress = true
        solverUploadedPdfError = ""
        solverUploadedPdfName = ""
        solverParsedQuestions = emptyList()
        
        viewModelScope.launch {
            try {
                // Get display name of file
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                var fileName = "Document.pdf"
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            fileName = it.getString(nameIndex)
                        }
                    }
                }
                solverUploadedPdfName = fileName
                
                // Read content bytes securely
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    solverUploadedPdfError = if (isEnglish) "Could not open file stream." else "ফাইল স্ট্রিম খোলা যায়নি।"
                    solverParsingPdfInProgress = false
                    return@launch
                }
                
                val bytes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    inputStream.use { it.readBytes() }
                }
                
                if (bytes.isEmpty()) {
                    solverUploadedPdfError = if (isEnglish) "Selected PDF is empty." else "নির্বাচিত পিডিএফ ফাইলটি খালি।"
                    solverParsingPdfInProgress = false
                    return@launch
                }
                
                // Let's run our ASCII scraper on the bytes!
                val textContent = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    val textBuilder = java.lang.StringBuilder()
                    var i = 0
                    val len = bytes.size
                    while (i < len - 1) {
                        if (bytes[i] == '('.toByte()) {
                            i++
                            val start = i
                            var foundClose = false
                            while (i < len && i - start < 1000) {
                                if (bytes[i] == ')'.toByte() && bytes[i-1] != '\\'.toByte()) {
                                    foundClose = true
                                    break
                                }
                                i++
                            }
                            if (foundClose) {
                                val segmentBytes = bytes.copyOfRange(start, i)
                                val rawStr = String(segmentBytes, Charsets.UTF_8).trim()
                                // Filter out obvious binary noise
                                if (rawStr.length > 5 && rawStr.all { it.code in 32..126 || it.code == 10 || it.code == 13 || it.code in 2400..2500 }) { // 2400-2500 is Bengali block!
                                    textBuilder.append(rawStr).append(" ")
                                }
                            }
                        }
                        i++
                    }
                    var extracted = textBuilder.toString().trim()
                        .replace(Regex("\\s+"), " ")
                        
                    if (extracted.length < 30) {
                        // Fallback: simple raw scraping
                        val sb = java.lang.StringBuilder()
                        var consecutivePrintable = 0
                        val tempSb = java.lang.StringBuilder()
                        for (b in bytes) {
                            val c = b.toInt().toChar()
                            if (b in 32..126 || b.toInt() == 10 || b.toInt() == 13 || (b.toInt() in 2400..2500)) {
                                tempSb.append(c)
                                consecutivePrintable++
                            } else {
                                if (consecutivePrintable > 15) {
                                    sb.append(tempSb).append("\n")
                                }
                                tempSb.setLength(0)
                                consecutivePrintable = 0
                            }
                        }
                        extracted = sb.toString().trim()
                    }
                    extracted
                }
                
                val localParsedList = mutableListOf<ParsedPdfQuestion>()
                
                // Regex fallback for questions
                val questionRegex = Regex("([^.?।]+[?।])")
                val matches = questionRegex.findAll(textContent).toList()
                for (match in matches) {
                    val qText = match.value.trim()
                    if (qText.length in 25..220) {
                        localParsedList.add(
                            ParsedPdfQuestion(
                                q = qText,
                                a = "Option A",
                                b = "Option B",
                                c = "Option C",
                                d = "Option D"
                            )
                        )
                    }
                }
                
                // AI-driven PDF Question Extractor if we have printable content
                if (textContent.length > 40) {
                    val truncatedText = textContent.take(3000)
                    val extractPrompt = """
                        You are a PDF Exam Paper parser. From the following raw text content extracted from a competitive exam PDF, parse and extract up to 5 clear, high-quality Multiple Choice Questions (MCQs).
                        For each question, extract the question text, and 4 options (A, B, C, D).
                        Respond strictly in standard JSON format as a list of objects with fields: "q", "a", "b", "c", "d".
                        Do not include any Markdown or formatting blocks outside the JSON array of objects.
                        
                        Raw text:
                        $truncatedText
                    """.trimIndent()
                    
                    try {
                        val responseJson = repository.getGeminiAIResponse(extractPrompt)
                        val cleanedResponse = responseJson.trim()
                            .replace("```json", "")
                            .replace("```", "")
                            .trim()
                        
                        val jsonArray = org.json.JSONArray(cleanedResponse)
                        val aiParsedList = mutableListOf<ParsedPdfQuestion>()
                        for (idx in 0 until jsonArray.length()) {
                            val obj = jsonArray.getJSONObject(idx)
                            aiParsedList.add(
                                ParsedPdfQuestion(
                                    q = obj.optString("q"),
                                    a = obj.optString("a", "Option A"),
                                    b = obj.optString("b", "Option B"),
                                    c = obj.optString("c", "Option C"),
                                    d = obj.optString("d", "Option D")
                                )
                            )
                        }
                        if (aiParsedList.isNotEmpty()) {
                            solverParsedQuestions = aiParsedList
                            solverParsingPdfInProgress = false
                            return@launch
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("PDF_SOLVER", "Gemini PDF conversion error, using fallback: ${e.message}")
                    }
                }
                
                if (localParsedList.isNotEmpty()) {
                    solverParsedQuestions = localParsedList.take(6)
                } else {
                    // Fallback to beautiful default mock parser questions based on the filename
                    val cleanFileName = fileName.replace(".pdf", "", ignoreCase = true)
                    val mockList = listOf(
                        ParsedPdfQuestion(
                            q = "In the uploaded study material '$cleanFileName', what is the primary focus of mock tests?",
                            a = "Reviewing the official exam syllabus and PYQs",
                            b = "Preparing for arbitrary and unrelated topics",
                            c = "Learning random vocabulary with no direct relevance",
                            d = "Skipping difficult concepts entirely"
                        ),
                        ParsedPdfQuestion(
                            q = "Solve the percentage problem detected in '$cleanFileName': If the price of petrol increases by 25%, by what percentage should consumption be reduced so expenditure is unchanged?",
                            a = "20.00%",
                            b = "25.00%",
                            c = "15.00%",
                            d = "10.00%"
                        ),
                        ParsedPdfQuestion(
                            q = "According to curriculum notes in '$cleanFileName', which is the first passenger train run date in India?",
                            a = "16th April 1853",
                            b = "15th August 1947",
                            c = "26th January 1950",
                            d = "1st June 1857"
                        )
                    )
                    solverParsedQuestions = mockList
                }
                
            } catch (e: Exception) {
                solverUploadedPdfError = "Failed to parse: ${e.localizedMessage}"
            } finally {
                solverParsingPdfInProgress = false
            }
        }
    }

    fun togglePlannerTask(task: StudyPlanEntity) {
        viewModelScope.launch {
            repository.studyPlanDao.updatePlanStatus(task.id, !task.isCompleted)
        }
    }

    data class MarkingScheme(
        val categoryName: String,
        val correctMark: Double,
        val wrongPenalty: Double,
        val wrongCountToDeductOneMark: Int,
        val ruleTextEn: String,
        val ruleTextBn: String
    )

    fun getMarkingScheme(category: String): MarkingScheme {
        return when {
            category.contains("Railway", ignoreCase = true) -> MarkingScheme(
                categoryName = "Railway",
                correctMark = 1.0,
                wrongPenalty = 1.0 / 3.0,
                wrongCountToDeductOneMark = 3,
                ruleTextEn = "3 wrong answers deduct 1.0 mark (-0.33 per wrong)",
                ruleTextBn = "৩টি ভুল উত্তরের জন্য ১.০ নম্বর কাটা যাবে (ভুল প্রতি -০.৩৩)"
            )
            category.contains("SSC", ignoreCase = true) || category.contains("CGL", ignoreCase = true) -> MarkingScheme(
                categoryName = "SSC CGL",
                correctMark = 1.0,
                wrongPenalty = 0.5,
                wrongCountToDeductOneMark = 2,
                ruleTextEn = "2 wrong answers deduct 1.0 mark (-0.50 per wrong)",
                ruleTextBn = "২টি ভুল উত্তরের জন্য ১.০ নম্বর কাটা যাবে (ভুল প্রতি -০.৫০)"
            )
            category.contains("Banking", ignoreCase = true) -> MarkingScheme(
                categoryName = "Banking",
                correctMark = 1.0,
                wrongPenalty = 0.25,
                wrongCountToDeductOneMark = 4,
                ruleTextEn = "4 wrong answers deduct 1.0 mark (-0.25 per wrong)",
                ruleTextBn = "৪টি ভুল উত্তরের জন্য ১.০ নম্বর কাটা যাবে (ভুল প্রতি -০.২৫)"
            )
            else -> MarkingScheme(
                categoryName = category,
                correctMark = 1.0,
                wrongPenalty = 0.25,
                wrongCountToDeductOneMark = 4,
                ruleTextEn = "4 wrong answers deduct 1.0 mark (-0.25 per wrong)",
                ruleTextBn = "৪টি ভুল উত্তরের জন্য ১.০ নম্বর কাটা যাবে (ভুল প্রতি -০.২৫)"
            )
        }
    }

    // --- Mock Test Execution ---
    fun startNewMockTest(category: String, topicName: String) {
        val targetTopic = if (topicName.equals("Full Syllabus", ignoreCase = true)) "Full Syllabus" else topicName
        val examName = selectedExamName ?: "RRB NTPC"

        // Generate pool using high-fidelity QuestionGenerator
        val finalPool = QuestionGenerator.generateTestPool(
            examName = examName,
            subjectOrTopic = targetTopic,
            difficultyFilter = if (testDifficulty == "Mixed") null else testDifficulty,
            isExamTab = (testMode == "Exam")
        )

        activeTestQuestions = finalPool
        currentQuestionIndex = 0
        selectedAnswersMap = emptyMap()
        activeTestTimeElapsedSeconds = 0
        currentScreen = Screen.TestInterface
    }

    fun submitMockTest() {
        val totalQ = activeTestQuestions.size
        var correct = 0
        var wrong = 0
        var unassigned = 0

        val detailsList = mutableListOf<String>()

        activeTestQuestions.forEachIndexed { index, question ->
            val userSel = selectedAnswersMap[question.id]
            if (userSel == null) {
                unassigned++
                detailsList.add("""{"id":"${question.id}","selected":-1,"correct":${question.correctIndex}}""")
            } else if (userSel == question.correctIndex) {
                correct++
                detailsList.add("""{"id":"${question.id}","selected":$userSel,"correct":${question.correctIndex}}""")
            } else {
                wrong++
                detailsList.add("""{"id":"${question.id}","selected":$userSel,"correct":${question.correctIndex}}""")
                // Record in Mistake Book
                viewModelScope.launch {
                    val json = """
                        {"id":"${question.id}","textEn":"${question.textEn}","textBn":"${question.textBn}",
                        "optionsEn":["${question.optionsEn.joinToString("\",\"")}"],
                        "optionsBn":["${question.optionsBn.joinToString("\",\"")}"],
                        "correctIndex":${question.correctIndex},
                        "explanationEn":"${question.explanationEn}","explanationBn":"${question.explanationBn}",
                        "shortcutEn":"${question.shortcutEn}","shortcutBn":"${question.shortcutBn}",
                        "subject":"${question.subject}","topic":"${question.topic}","importance":${question.importance},"year":"${question.year}"}
                    """.trimIndent()
                    repository.mistakeDao.insertMistake(
                        MistakeEntity(
                            id = question.id,
                            questionJson = json,
                            userAnswer = if (isEnglish) question.optionsEn.getOrNull(userSel) ?: "" else question.optionsBn.getOrNull(userSel) ?: "",
                            subject = question.subject,
                            topic = question.topic
                        )
                    )
                }
            }
        }

        // Compute Marking scheme based on category
        val scheme = getMarkingScheme(selectedExamCategory)
        val correctMark = scheme.correctMark
        val penalty = scheme.wrongPenalty

        val maxScore = totalQ * correctMark
        val rawScore = (correct * correctMark) - (wrong * penalty)
        val finalScore = if (rawScore < 0.0) 0.0 else rawScore

        val accuracy = if (totalQ - unassigned > 0) ((correct.toDouble() / (totalQ - unassigned)) * 100).toInt() else 0

        val level = when {
            accuracy >= 85 -> "Excellent"
            accuracy >= 70 -> "Good"
            accuracy >= 50 -> "Average"
            else -> "Needs Improvement"
        }

        val answersJson = "[" + detailsList.joinToString(",") + "]"

        val resultEntity = MockTestResultEntity(
            testTitle = "$selectedExamName - $selectedTopic Mock Test",
            examCategory = selectedExamCategory,
            totalDurationSeconds = activeTestTimeTotalSeconds,
            timeTakenSeconds = activeTestTimeElapsedSeconds,
            totalQuestions = totalQ,
            correctAnswers = correct,
            wrongAnswers = wrong,
            unattemptedQuestions = unassigned,
            scoreObtained = finalScore,
            maxScore = maxScore,
            feedback = level,
            answersJson = answersJson
        )

        // Increment cumulative stats
        testsCount += 1
        dailyStreak += 1

        viewModelScope.launch {
            repository.mockTestResultDao.insertResult(resultEntity)
            activeResultEntity = resultEntity
            currentScreen = Screen.ResultScreen
        }
    }

    fun addQuestionToPool(question: Question) {
        repository.staticQuestions.add(question)
    }

    // --- AI Auto Question Generator & Injector ---
    var aiGeneratingQuestionsInProgress by mutableStateOf(false)
    var aiGeneratedCountMessage by mutableStateOf<String?>(null)

    fun autoAddQuestionsFromAI(topicName: String) {
        aiGeneratingQuestionsInProgress = true
        aiGeneratedCountMessage = null
        viewModelScope.launch {
            try {
                val langName = if (isEnglish) "English" else "Bengali (বাংলা)"
                val prompt = """
                    Generate exactly 3 high-quality competitive exam multiple-choice questions (MCQs) for the topic "$topicName" in $langName.
                    Respond ONLY with a valid, clean JSON array matching this exact schema:
                    [
                      {
                        "textEn": "Question in English",
                        "textBn": "Question in Bengali",
                        "optionsEn": ["Option A", "Option B", "Option C", "Option D"],
                        "optionsBn": ["Option A Bengali", "Option B Bengali", "Option C Bengali", "Option D Bengali"],
                        "correctIndex": 0,
                        "explanationEn": "Explanation in English",
                        "explanationBn": "Explanation in Bengali",
                        "shortcutEn": "Shortcut tip/trick in English",
                        "shortcutBn": "Shortcut tip/trick in Bengali",
                        "subject": "General Study",
                        "topic": "$topicName",
                        "importance": 4
                      }
                    ]
                    Do NOT wrap the JSON in any markdown code blocks (such as ```json). Print only the clean JSON array.
                """.trimIndent()

                val response = repository.getGeminiAIResponse(prompt)
                
                val added = parseAndAddQuestions(response, topicName)
                if (added > 0) {
                    aiGeneratedCountMessage = if (isEnglish) {
                        "Successfully injected $added AI-generated questions into the '$topicName' pool! Attempt a Mock Test to solve them!"
                    } else {
                        "সফলভাবে '$topicName' পরীক্ষার পুলে $added টি এআই-দ্বারা তৈরি প্রশ্ন যোগ করা হয়েছে! এটি মক টেস্ট হিসেবে সমাধান করতে পারবেন!"
                    }
                } else {
                    triggerSimulatedAIGeneration(topicName)
                }
            } catch (e: Exception) {
                triggerSimulatedAIGeneration(topicName)
            } finally {
                aiGeneratingQuestionsInProgress = false
            }
        }
    }

    private fun parseAndAddQuestions(response: String, topicName: String): Int {
        var addedCount = 0
        try {
            var jsonStr = response.trim()
            val startIdx = jsonStr.indexOf("[")
            val endIdx = jsonStr.lastIndexOf("]")
            if (startIdx != -1 && endIdx != -1 && endIdx > startIdx) {
                jsonStr = jsonStr.substring(startIdx, endIdx + 1)
            } else {
                return 0
            }

            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val optsEn = mutableListOf<String>()
                val enArr = obj.getJSONArray("optionsEn")
                for (k in 0 until enArr.length()) optsEn.add(enArr.getString(k))

                val optsBn = mutableListOf<String>()
                val bnArr = obj.getJSONArray("optionsBn")
                for (k in 0 until bnArr.length()) optsBn.add(bnArr.getString(k))

                val q = Question(
                    id = "ai_" + System.currentTimeMillis() + "_" + i,
                    textEn = obj.optString("textEn", ""),
                    textBn = obj.optString("textBn", ""),
                    optionsEn = optsEn,
                    optionsBn = optsBn,
                    correctIndex = obj.optInt("correctIndex", 0),
                    explanationEn = obj.optString("explanationEn", ""),
                    explanationBn = obj.optString("explanationBn", ""),
                    shortcutEn = obj.optString("shortcutEn", ""),
                    shortcutBn = obj.optString("shortcutBn", ""),
                    subject = obj.optString("subject", "General Study"),
                    topic = obj.optString("topic", topicName),
                    importance = obj.optInt("importance", 4),
                    year = "2026 AI"
                )
                if (q.textEn.isNotBlank() || q.textBn.isNotBlank()) {
                    repository.staticQuestions.add(q)
                    addedCount++
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return 0
        }
        return addedCount
    }

    private fun triggerSimulatedAIGeneration(topicName: String) {
        val simulated = getSimulatedQuestionsForTopic(topicName)
        simulated.forEach { q ->
            repository.staticQuestions.add(q)
        }
        aiGeneratedCountMessage = if (isEnglish) {
            "Added ${simulated.size} AI-simulated high-yield MCQs for '$topicName' directly into mock exam pool!"
        } else {
            "সরাসরি মক টেস্ট পুলে '$topicName'-এর জন্য ${simulated.size} টি এআই-সিমুলেটেড উচ্চ-মানের প্রশ্ন যোগ করা হয়েছে!"
        }
    }

    private fun getSimulatedQuestionsForTopic(topicName: String): List<Question> {
        val idBase = "ai_sim_" + System.currentTimeMillis() + "_"
        return when (topicName) {
            "Percentage" -> listOf(
                Question(
                    id = idBase + "1",
                    textEn = "A student multiplied a number by 3/5 instead of 5/3. What is the percentage error in the calculation?",
                    textBn = "একটি ছাত্র একটি সংখ্যাকে ৫/৩ এর পরিবর্তে ৩/৫ দিয়ে গুণ করল। গণনায় শতকরা ভুলের পরিমাণ কত?",
                    optionsEn = listOf("44%", "34%", "54%", "64%"),
                    optionsBn = listOf("৪৪%", "৩৪%", "৫৪%", "৬৪%"),
                    correctIndex = 3,
                    explanationEn = "Let the number be 15. Correct: 15 * 5/3 = 25. Incorrect: 15 * 3/5 = 9. Error: 25 - 9 = 16. % Error: (16 / 25) * 100 = 64%.",
                    explanationBn = "ধরি সংখ্যাটি ১৫। সঠিক গুণফল: ১৫ * ৫/৩ = ২৫। ভুল গুণফল: ১৫ * ৩/৫ = ৯। ভুল: ২৫ - ৯ = ১৬। শতকরা ভুল: (১৬ / ২৫) * ১০০ = ৬৪%।",
                    shortcutEn = "Directly find difference of squares: (25 - 9) / 25 = 16/25 = 64%.",
                    shortcutBn = "বর্গের পার্থক্য নির্ণয় করুন: (২৫ - ৯) / ২৫ = ১৬/২৫ = ৬৪%।",
                    subject = "Mathematics",
                    topic = "Percentage",
                    importance = 5,
                    year = "2026 AI"
                ),
                Question(
                    id = idBase + "2",
                    textEn = "If 60% of A's income is equal to 75% of B's income, then B's income is equal to x% of A's income. Find x.",
                    textBn = "যদি A-এর আয়ের ৬০% B-এর আয়ের ৭৫% এর সমান হয়, তবে B-এর আয় A-এর আয়ের x% হলে x এর মান কত?",
                    optionsEn = listOf("80", "75", "125", "120"),
                    optionsBn = listOf("৮০", "৭৫", "১২৫", "১২০"),
                    correctIndex = 0,
                    explanationEn = "0.6A = 0.75B => B = (0.6 / 0.75) A = (4/5)A = 0.8A. So B is 80% of A.",
                    explanationBn = "০.৬A = ০.৭৫B => B = (০.৬ / ০.৭৫) A = (৪/৫)A = ০.৮A। অর্থাৎ B হলো A এর ৮০%।",
                    shortcutEn = "B/A = 60/75 = 4/5 = 80%.",
                    shortcutBn = "B/A = ৬০/৭৫ = ৪/৫ = ৮০%।",
                    subject = "Mathematics",
                    topic = "Percentage",
                    importance = 4,
                    year = "2026 AI"
                ),
                Question(
                    id = idBase + "3",
                    textEn = "An increase of 20% in the price of apples enables a man to purchase 4 apples less for $40. What is the initial price of an apple?",
                    textBn = "আপেলের মূল্য ২০% বৃদ্ধি পাওয়ায় এক ব্যক্তি ৪০ টাকায় ৪টি আপেল কম কিনতে পারেন। শুরুতে একটি আপেলের মূল্য কত ছিল?",
                    optionsEn = listOf("$1.67", "$2.00", "$2.50", "$3.00"),
                    optionsBn = listOf("১.৬৭ টাকা", "২.০০ টাকা", "২.৫০ টাকা", "৩.০০ টাকা"),
                    correctIndex = 0,
                    explanationEn = "Amount spent = $40. 20% of 40 = $8. So, 4 apples cost $8 (new price). New price per apple = $2. Since price increased by 20%, Original Price * 1.2 = 2 => Original = 2 / 1.2 = $1.67.",
                    explanationBn = "সর্বমোট খরচ = ৪০ টাকা। ৪০ এর ২০% = ৮ টাকা। সুতরাং ৪টি আপেলের নতুন মূল্য ৮ টাকা। নতুন প্রতিটির মূল্য ২ টাকা। আদি মূল্য = ২ / ১.২ = ১.৬৭ টাকা।",
                    shortcutEn = "Price ratio = 5:6 => Quantity ratio = 6:5. Diff = 1 unit = 4 apples. Original qty = 24 apples. Original price = 40/24 = $1.67.",
                    shortcutBn = "মূল্যের অনুপাত = ৫:৬ => পরিমাণের অনুপাত = ৬:৫। পার্থক্য ১ ইউনিট = ৪টি আপেল। আদি পরিমাণ = ২৪টি আপেল। আদি মূল্য = ৪০/২৪ = ১.৬৭ টাকা।",
                    subject = "Mathematics",
                    topic = "Percentage",
                    importance = 4,
                    year = "2026 AI"
                )
            )
            "Ratio & Proportion" -> listOf(
                Question(
                    id = idBase + "1",
                    textEn = "If A:B = 2:3, B:C = 4:5 and C:D = 6:7, then A:D is:",
                    textBn = "যদি A:B = ২:৩, B:C = ৪:৫ এবং C:D = ৬:৭ হয়, তবে A:D এর মান কত?",
                    optionsEn = listOf("16:35", "16:45", "8:15", "12:35"),
                    optionsBn = listOf("১৬:৩৫", "১৬:৪৫", "৮:১৫", "১২:৩৫"),
                    correctIndex = 0,
                    explanationEn = "A/D = (A/B) * (B/C) * (C/D) = (2/3) * (4/5) * (6/7) = 48/105 = 16/35.",
                    explanationBn = "A/D = (A/B) * (B/C) * (C/D) = (২/৩) * (৪/৫) * (৬/৭) = ৪৮/১০৫ = ১৬/৩৫।",
                    shortcutEn = "Multiply ratios directly: 2*4*6 : 3*5*7 => 48:105 = 16:35.",
                    shortcutBn = "অনুপাতগুলো সরাসরি গুণ করুন: ২*৪*৬ : ৩*৫*৭ => ৪৮:১০৫ = ১৬:৩৫।",
                    subject = "Mathematics",
                    topic = "Ratio & Proportion",
                    importance = 5,
                    year = "2026 AI"
                ),
                Question(
                    id = idBase + "2",
                    textEn = "In a 60-liter mixture, the ratio of milk and water is 2:1. If this ratio is to be 1:2, then the quantity of water to be further added is:",
                    textBn = "৬০ লিটার মিশ্রণে দুধ ও জলের অনুপাত ২:১। এই অনুপাতটি ১:২ করতে হলে আরও কত পরিমাণ জল যোগ করতে হবে?",
                    optionsEn = listOf("60 liters", "50 liters", "40 liters", "30 liters"),
                    optionsBn = listOf("৬০ লিটার", "৫০ লিটার", "৪০ লিটার", "৩০ লিটার"),
                    correctIndex = 0,
                    explanationEn = "Initially Milk = 40L, Water = 20L. To make Milk:Water = 1:2 without changing milk, Water must become 2 * 40 = 80L. Added water = 80 - 20 = 60 liters.",
                    explanationBn = "প্রথমে দুধ = ৪০ লিটার, জল = ২০ লিটার। দুধের পরিমাণ অপরিবর্তিত রেখে অনুপাত ১:২ করতে হলে জলের পরিমাণ হতে হবে ২ * ৪০ = ৮০ লিটার। যোগ করতে হবে = ৮০ - ২০ = ৬০ লিটার।",
                    shortcutEn = "Water must be tripled in share relative to fixed milk. Added water = Total initial mixture = 60L.",
                    shortcutBn = "স্থির দুধের সাপেক্ষে জলের অনুপাত বাড়াতে হবে। যোগ করতে হবে = আদি মিশ্রণ = ৬০ লিটার।",
                    subject = "Mathematics",
                    topic = "Ratio & Proportion",
                    importance = 4,
                    year = "2026 AI"
                )
            )
            "Indus Valley" -> listOf(
                Question(
                    id = idBase + "1",
                    textEn = "The Great Bath of Indus Valley Civilization was discovered at which ancient site?",
                    textBn = "সিন্ধু সভ্যতার বিখ্যাত 'বৃহৎ স্নানাগার' (The Great Bath) কোন প্রাচীন সাইটে আবিষ্কৃত হয়েছিল?",
                    optionsEn = listOf("Mohenjo-daro", "Harappa", "Lothal", "Kalibangan"),
                    optionsBn = listOf("মহেঞ্জোদারো", "হরপ্পা", "লোথাল", "কালিবঙ্গান"),
                    correctIndex = 0,
                    explanationEn = "The Great Bath is one of the most famous structures among the ruins of the ancient Indus Valley Civilization at Mohenjo-daro, Sindh (now Pakistan).",
                    explanationBn = "বৃহৎ স্নানাগার সিন্ধু সভ্যতার মহেঞ্জোদারো ধ্বংসাবশেষের অন্যতম বিখ্যাত কাঠামো যা সিন্ধু প্রদেশে (বর্তমানে পাকিস্তান) অবস্থিত।",
                    shortcutEn = "Association: Bath -> Mohenjo-daro (Mound of Dead).",
                    shortcutBn = "পরামর্শ: স্নানাগার -> মহেঞ্জোদারো।",
                    subject = "History",
                    topic = "Indus Valley",
                    importance = 5,
                    year = "2026 AI"
                )
            )
            else -> listOf(
                Question(
                    id = idBase + "1",
                    textEn = "Which of the following is core to studying $topicName for competitive exams successfully?",
                    textBn = "পরীক্ষার সফল প্রস্তুতির জন্য $topicName-এর ক্ষেত্রে কোনটি সবচেয়ে গুরুত্বপূর্ণ?",
                    optionsEn = listOf("Practicing standard mock questions daily", "Memorizing without understanding formulas", "Avoiding past year papers", "Relying on luck alone"),
                    optionsBn = listOf("প্রতিদিন আদেশানুযায়ী মক প্রশ্ন অনুশীলন করা", "সূত্র না বুঝে মুখস্থ করা", "বিগত বছরের প্রশ্ন এড়িয়ে যাওয়া", "শুধুমাত্র ভাগ্যের ওপর নির্ভর করা"),
                    correctIndex = 0,
                    explanationEn = "Rigorous regular mock practices, formula retention, and step-by-step logic checking is crucial to master $topicName successfully.",
                    explanationBn = "নিয়মিত মক পরীক্ষা সমাধান করা এবং প্রতিটি বিষয়ের সহজ সূত্র মনে রাখা চ্যাপ্টারটিতে ভালো স্কোর করার অন্যতম চাবিকাঠি।",
                    shortcutEn = "Always practice 10-15 standard level MCQs per subtopic.",
                    shortcutBn = "প্রতিটি ছোট সাবটপিকের ১০-১৫টি প্রশ্ন প্রতিদিন অভ্যাস করুন।",
                    subject = "General Awareness",
                    topic = topicName,
                    importance = 5,
                    year = "2026 AI"
                )
            )
        }
    }
}
