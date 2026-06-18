package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = viewModel.isDarkTheme) {
                MainAppLayout(viewModel)
            }
        }
    }
}

@Composable
fun MainAppLayout(viewModel: MainViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Splash, Onboarding & Login should not show sidebar or bottom navigable bars
    val isSystemScreen = viewModel.currentScreen == Screen.Splash ||
            viewModel.currentScreen == Screen.Onboarding ||
            viewModel.currentScreen == Screen.Login ||
            viewModel.currentScreen == Screen.Register

    if (isSystemScreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(targetState = viewModel.currentScreen, label = "SystemScreens") { screen ->
                when (screen) {
                    Screen.Splash -> SplashScreenView(viewModel)
                    Screen.Onboarding -> OnboardingScreenView(viewModel)
                    Screen.Login, Screen.Register -> LoginScreenView(viewModel)
                    else -> SplashScreenView(viewModel)
                }
            }
        }
    } else {
        // Main Application Scaffold framed by the Modular Navigation Drawer Sidebar
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    SidebarContent(
                        viewModel = viewModel,
                        onCloseSidebar = {
                            coroutineScope.launch { drawerState.close() }
                        }
                    )
                }
            }
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    val pageTitle = when (viewModel.currentScreen) {
                        Screen.Dashboard -> if (viewModel.isEnglish) "Home Dashboard" else "হোম ড্যাশবোর্ড"
                        Screen.Exams -> if (viewModel.isEnglish) "Exam Hub" else "পরীক্ষা কেন্দ্র"
                        Screen.ExamDetail -> viewModel.selectedExamName
                        Screen.TopicPath -> viewModel.selectedTopic
                        Screen.QuizSolver -> if (viewModel.isEnglish) "AI Instant Solver" else "এআই সমাধানকারী"
                        Screen.PdfUpload -> "PDF Question Extractor"
                        Screen.ImportantQuestions -> if (viewModel.isEnglish) "AI Important Qs" else "এআই সাজেশন্স"
                        Screen.PreviousYearQuestions -> if (viewModel.isEnglish) "Previous Year Papers" else "বিগত বছরের প্রশ্ন"
                        Screen.AiAssistant -> if (viewModel.isEnglish) "AI Study Coach" else "এআই কোচ"
                        Screen.StudyPlanner -> if (viewModel.isEnglish) "Study Goals" else "পড়াশোনা প্ল্যানার"
                        Screen.BookmarkPage -> if (viewModel.isEnglish) "Bookmarks" else "বুকমার্ক সংগ্রহ"
                        Screen.MistakeBookScreen -> if (viewModel.isEnglish) "Mistake Book" else "ভুল সংশোধনী খাতা"
                        Screen.LeaderboardPage -> if (viewModel.isEnglish) "Leaderboard" else "র‍্যাংক তালিকা"
                        Screen.ProfilePage -> if (viewModel.isEnglish) "My Profile" else "আমার প্রোফাইল"
                        Screen.SettingsPage -> if (viewModel.isEnglish) "Platform Settings" else "সেটিংস"
                        Screen.AdminPanel -> "Admin Dashboard"
                        Screen.MockTestSetup -> if (viewModel.isEnglish) "Launch Mock Test" else "মক টেস্ট শুরু"
                        Screen.TestInterface -> if (viewModel.isEnglish) "Live Mock Quiz" else "লাইভ মক টেস্ট"
                        Screen.ResultScreen -> if (viewModel.isEnglish) "Tally & Metrics" else "পরীক্ষার ফলাফল"
                        Screen.AnswerReviewScreen -> if (viewModel.isEnglish) "Breakdown & Solved keys" else "পরীক্ষা পর্যালোচনা"
                        Screen.CurrentAffairsScreen -> if (viewModel.isEnglish) "Current News" else "সাম্প্রতিক তথ্য"
                        else -> "Competitive Prep"
                    }

                    HeaderBar(
                        viewModel = viewModel,
                        title = pageTitle,
                        onMenuClick = {
                            coroutineScope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }
                    )
                },
                bottomBar = {
                    BottomNavBar(viewModel = viewModel)
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Crossfade(targetState = viewModel.currentScreen, label = "AppScreens") { screen ->
                        when (screen) {
                            Screen.Dashboard -> DashboardScreenView(viewModel)
                            Screen.Exams -> ExamsScreenView(viewModel)
                            Screen.ExamDetail -> ExamDetailScreenView(viewModel)
                            Screen.TopicPath -> TopicPathwayScreenView(viewModel)
                            Screen.QuizSolver -> QuizSolverScreenView(viewModel)
                            Screen.PdfUpload -> PdfUploadScreenView(viewModel)
                            Screen.ImportantQuestions -> ImportantQuestionsScreenView(viewModel)
                            Screen.PreviousYearQuestions -> PreviousYearQuestionsScreenView(viewModel)
                            Screen.AiAssistant -> AiAssistantScreenView(viewModel)
                            Screen.StudyPlanner -> StudyPlannerScreenView(viewModel)
                            Screen.BookmarkPage -> BookmarksScreenView(viewModel)
                            Screen.MistakeBookScreen -> MistakeBookScreenView(viewModel)
                            Screen.LeaderboardPage -> LeaderboardScreenView(viewModel)
                            Screen.ProfilePage -> ProfileScreenView(viewModel)
                            Screen.SettingsPage -> SettingsScreenView(viewModel)
                            Screen.AdminPanel -> AdminPanelScreenView(viewModel)
                            Screen.MockTestSetup -> MockTestSetupScreenView(viewModel)
                            Screen.TestInterface -> TestInterfaceScreenView(viewModel)
                            Screen.ResultScreen -> ResultScreenView(viewModel)
                            Screen.AnswerReviewScreen -> AnswerReviewScreenView(viewModel)
                            Screen.CurrentAffairsScreen -> CurrentAffairsScreenView(viewModel)
                            else -> DashboardScreenView(viewModel)
                        }
                    }
                }
            }
        }
    }
}
