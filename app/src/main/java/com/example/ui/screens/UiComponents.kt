package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookmarkEntity
import com.example.data.MistakeEntity
import com.example.data.Question
import com.example.data.StudyPlanEntity
import com.example.ui.theme.ColorSuccess
import com.example.ui.theme.ColorWarning
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import kotlinx.coroutines.launch

// Standard-setting premium AppLogo with overlapping School Base and glowing golden AutoAwesome spark
@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp
) {
    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)
                    )
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                BorderStroke(
                    1.5.dp,
                    Brush.sweepGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.primary
                        )
                    )
                ),
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.School,
            contentDescription = "Logo Base",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(iconSize)
        )
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = "AI Spark",
            tint = Color(0xFFFDE047), // Vibrant electric gold/yellow spark
            modifier = Modifier
                .size(iconSize / 1.8f)
                .align(Alignment.TopEnd)
                .offset(x = 1.dp, y = (-2).dp)
        )
    }
}

// Glassmorphism Card Element helper
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
    borderStroke: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = colors,
        border = borderStroke,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        content = content
    )
}

// Drawer item data structure
data class DrawerItem(
    val titleEn: String,
    val titleBn: String,
    val icon: ImageVector,
    val screen: Screen
)

// Navigation Drawer sidebar helper - Sidebar categories
@Composable
fun SidebarContent(
    viewModel: MainViewModel,
    onCloseSidebar: () -> Unit
) {
    val items = listOf(
        DrawerItem("Dashboard", "ড্যাশবোর্ড", Icons.Default.Dashboard, Screen.Dashboard),
        DrawerItem("Exams", "পরীক্ষাসমূহ", Icons.Default.Book, Screen.Exams),
        DrawerItem("Question Solver", "প্রশ্ন সমাধানকারী", Icons.Default.Calculate, Screen.QuizSolver),
        DrawerItem("PDF Upload", "পিডিএফ আপলোড", Icons.Default.UploadFile, Screen.PdfUpload),
        DrawerItem("Important Questions", "গুরুত্বপূর্ণ প্রশ্নাবলী", Icons.Default.Star, Screen.ImportantQuestions),
        DrawerItem("Previous Year Questions", "বিগত বছরের প্রশ্ন", Icons.Default.History, Screen.PreviousYearQuestions),
        DrawerItem("AI Assistant", "এআই অ্যাসিস্ট্যান্ট", Icons.Default.Assistant, Screen.AiAssistant),
        DrawerItem("Current Affairs", "সাম্প্রতিক তথ্য", Icons.Default.Newspaper, Screen.CurrentAffairsScreen),
        DrawerItem("Mistake Book", "ভুল খাতা (মিস্টেক বুক)", Icons.Default.MenuBook, Screen.MistakeBookScreen),
        DrawerItem("Bookmarks", "বুকমার্ক", Icons.Default.Bookmark, Screen.BookmarkPage),
        DrawerItem("Study Planner", "স্টাডি প্ল্যানার", Icons.Default.CalendarToday, Screen.StudyPlanner),
        DrawerItem("Leaderboard", "লিডারবোর্ড", Icons.Default.EmojiEvents, Screen.LeaderboardPage),
        DrawerItem("Profile", "প্রোফাইল", Icons.Default.Person, Screen.ProfilePage),
        DrawerItem("Settings", "সেটিংস", Icons.Default.Settings, Screen.SettingsPage),
        DrawerItem("Admin Panel", "অ্যাডমিন প্যানেল", Icons.Default.AdminPanelSettings, Screen.AdminPanel)
    )

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(bottom = 24.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLogo(modifier = Modifier.size(42.dp), iconSize = 22.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (viewModel.isEnglish) "AI Exam Ecosystem" else "এআই এক্সাম ইকোসিস্টেম",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (viewModel.isEnglish) "Master Competitive Exams" else "চাকরির পরীক্ষার সেরা প্রস্তুতি",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(bottom = 16.dp))

        items.forEach { item ->
            val isSelected = viewModel.currentScreen == item.screen
            val title = if (viewModel.isEnglish) item.titleEn else item.titleBn
            NavigationDrawerItem(
                label = { Text(text = title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                selected = isSelected,
                onClick = {
                    viewModel.currentScreen = item.screen
                    onCloseSidebar()
                },
                icon = { Icon(item.icon, contentDescription = title) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("sidebar_${item.titleEn.lowercase().replace(" ", "_")}")
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
        
        NavigationDrawerItem(
            label = { Text(if (viewModel.isEnglish) "Logout" else "লগ আউট") },
            selected = false,
            onClick = {
                viewModel.setLoggedInState(false)
                viewModel.userName = "Sumit Sen"
                viewModel.userEmail = "sumit.sen@aistudio.com"
                viewModel.currentScreen = Screen.Login
                onCloseSidebar()
            },
            icon = { Icon(Icons.Default.ExitToApp, contentDescription = "Logout") },
            modifier = Modifier.testTag("sidebar_logout")
        )
    }
}

// Global Custom Header Bar with dynamic language switcher
@Composable
fun HeaderBar(
    viewModel: MainViewModel,
    title: String,
    onMenuClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMenuClick, modifier = Modifier.testTag("menu_button")) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 160.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Language Switcher Toggle Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .clickable { viewModel.isEnglish = !viewModel.isEnglish }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (viewModel.isEnglish) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Text(
                        text = "বাংলা",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!viewModel.isEnglish) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { viewModel.isDarkTheme = !viewModel.isDarkTheme },
                    modifier = Modifier.testTag("theme_toggle")
                ) {
                    Icon(
                        imageVector = if (viewModel.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Theme Toggle"
                    )
                }
            }
        }
    }
}

// Bottom Navigation data structure
data class BottomNavItem(
    val titleEn: String,
    val titleBn: String,
    val icon: ImageVector,
    val screen: Screen
)

// Bottom Navigation pill items bar
@Composable
fun BottomNavBar(viewModel: MainViewModel) {
    val items = listOf(
        BottomNavItem("Home", "হোম", Icons.Default.Home, Screen.Dashboard),
        BottomNavItem("Exams", "পরীক্ষা", Icons.Default.Search, Screen.Exams),
        BottomNavItem("Mock Test", "মক টেস্ট", Icons.Default.Assignment, Screen.MockTestSetup),
        BottomNavItem("AI Solver", "এআই সমাধানকারী", Icons.Default.AutoAwesome, Screen.QuizSolver),
        BottomNavItem("Profile", "প্রোফাইল", Icons.Default.Person, Screen.ProfilePage)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            // Fix highlight bug: screen should highlight on its nested pages too
            val isSelected = when (item.screen) {
                Screen.Dashboard -> viewModel.currentScreen == Screen.Dashboard
                Screen.Exams -> {
                    viewModel.currentScreen == Screen.Exams ||
                    viewModel.currentScreen == Screen.ExamDetail ||
                    viewModel.currentScreen == Screen.TopicPath
                }
                Screen.MockTestSetup -> {
                    viewModel.currentScreen == Screen.MockTestSetup ||
                    viewModel.currentScreen == Screen.TestInterface ||
                    viewModel.currentScreen == Screen.ResultScreen ||
                    viewModel.currentScreen == Screen.AnswerReviewScreen
                }
                Screen.QuizSolver -> viewModel.currentScreen == Screen.QuizSolver
                Screen.ProfilePage -> viewModel.currentScreen == Screen.ProfilePage
                else -> viewModel.currentScreen == item.screen
            }

            val label = if (viewModel.isEnglish) item.titleEn else item.titleBn
            NavigationBarItem(
                selected = isSelected,
                onClick = { viewModel.currentScreen = item.screen },
                icon = { Icon(item.icon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp) },
                modifier = Modifier.testTag("bottom_nav_${item.titleEn.lowercase().replace(" ", "_")}")
            )
        }
    }
}
