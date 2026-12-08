package com.example.metgpa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.room.Room
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val database by lazy {
        Room.databaseBuilder(applicationContext, AppDatabase::class.java, "metgpa.db")
            .fallbackToDestructiveMigration(true)
            .build()
    }
    private val authRepository by lazy { AuthRepository(database.userDao()) }
    private val courseRepository by lazy { CourseRepository(database.courseDao()) }
    private val termRepository by lazy { TermRepository(database.completedTermDao()) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        val scope = rememberCoroutineScope()
                        var isLoading by remember { mutableStateOf(false) }
                        var authError by remember { mutableStateOf<String?>(null) }
                        // الجلسة والصفحة بتتحفظ عشان ما تضيعش لما الموبايل يتلف
                        var loggedInUser by rememberSaveable(stateSaver = UserSaver) { mutableStateOf<UserEntity?>(null) }
                        var showSignUp by rememberSaveable { mutableStateOf(false) }
                        var showAddCourse by rememberSaveable { mutableStateOf(false) }
                        var editingCourse by remember { mutableStateOf<Course?>(null) }
                        var currentPage by rememberSaveable { mutableStateOf(AppPage.HOME) }

                        val user = loggedInUser
                        if (user != null) {
                            val coursesFlow = remember(user.email) { courseRepository.coursesFor(user.email) }
                            val courses by coursesFlow.collectAsState(initial = emptyList())
                            val completedFlow = remember(user.email) { termRepository.completedTermsFor(user.email) }
                            val completed by completedFlow.collectAsState(initial = emptySet())
                            val statuses = remember(courses, completed) { termStatuses(courses, completed) }
                            val activeTerm = remember(courses, statuses) { currentTerm(courses, statuses) }
                            val editing = editingCourse

                            if (editing != null) {
                                AddCourseScreen(
                                    defaultTerm = editing.termId,
                                    allowedTerms = ALL_TERMS,
                                    existing = editing,
                                    warnOnSave = editing.termId != activeTerm ||
                                            COURSE_PREREQUISITES.containsKey(editing.code) ||
                                            ELECTIVE_PREREQUISITES.containsKey(editing.code),
                                    onBack = { editingCourse = null },
                                    onSave = { updated ->
                                        scope.launch {
                                            courseRepository.updateCourse(user.email, updated)
                                            editingCourse = null
                                        }
                                    },
                                    onDelete = {
                                        scope.launch {
                                            courseRepository.deleteCourse(user.email, editing)
                                            editingCourse = null
                                        }
                                    }
                                )
                            } else if (showAddCourse) {
                                AddCourseScreen(
                                    defaultTerm = activeTerm ?: "",
                                    allowedTerms = historyTerms(activeTerm),
                                    onBack = { showAddCourse = false },
                                    onSave = { course ->
                                        scope.launch {
                                            courseRepository.addCourse(user.email, course)
                                            showAddCourse = false
                                        }
                                    }
                                )
                            } else {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    TopMenuBar(
                                        currentPage = currentPage,
                                        onPageSelected = { currentPage = it },
                                        onLogout = {
                                            loggedInUser = null
                                            currentPage = AppPage.HOME
                                            authError = null
                                        }
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        when (currentPage) {
                                            AppPage.HOME -> HomeScreen(
                                                userName = user.name,
                                                allCourses = courses,
                                                currentTerm = activeTerm,
                                                completedTerms = completed,
                                                onAddCourseClick = { showAddCourse = true },
                                                onCourseClick = { editingCourse = it },
                                                onCompleteTermClick = {
                                                    val term = activeTerm
                                                    if (term != null && canCompleteTerm(term, courses)) {
                                                        scope.launch {
                                                            termRepository.completeTerm(user.email, term)
                                                        }
                                                    }
                                                },
                                                onSkipSummerClick = {
                                                    val term = activeTerm
                                                    if (term != null && term.endsWith("-S")) {
                                                        scope.launch {
                                                            termRepository.completeTerm(user.email, term)
                                                        }
                                                    }
                                                },
                                                onGoToRegister = { currentPage = AppPage.REGISTER }
                                            )

                                            AppPage.REGISTER -> RegisterScreen(
                                                currentTerm = activeTerm,
                                                items = registrationItems(activeTerm ?: "", courses, CourseCatalog.all()),
                                                maxHours = when {
                                                    activeTerm == null -> null
                                                    activeTerm.endsWith("-S") -> summerMaxHours(courses)
                                                    else -> regularMaxHours(courses, activeTerm)
                                                },
                                                registeredHours = activeTerm?.let { termHours(courses, it) } ?: 0,
                                                searchCourses = { q -> registrationSearch(activeTerm ?: "", courses, q) },
                                                onConfirm = { chosen ->
                                                    val term = activeTerm
                                                    if (term != null) {
                                                        scope.launch {
                                                            chosen.forEach { item ->
                                                                courseRepository.addCourse(
                                                                    user.email,
                                                                    Course(
                                                                        code = item.code,
                                                                        name = item.name,
                                                                        creditHours = item.creditHours,
                                                                        termId = term,
                                                                        score = null
                                                                    )
                                                                )
                                                            }
                                                            currentPage = AppPage.HOME
                                                        }
                                                    }
                                                }
                                            )

                                            AppPage.MAP -> MapScreen()

                                            AppPage.RECOMMEND -> RecommendScreen(
                                                allCourses = courses,
                                                currentTerm = activeTerm,
                                                catalog = CourseCatalog.all()
                                            )

                                            AppPage.CALCULATOR -> CalculatorScreen(
                                                courses = courses,
                                                activeTerm = activeTerm,
                                                catalog = CourseCatalog.all()
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (showSignUp) {
                            SignUpScreen(
                                isLoading = isLoading,
                                authError = authError,
                                onBackToLogin = {
                                    showSignUp = false
                                    authError = null
                                },
                                onSignUpClick = { name, email, password ->
                                    scope.launch {
                                        isLoading = true
                                        authError = null
                                        when (val result = authRepository.signUp(name, email, password)) {
                                            is AuthResult.Success -> loggedInUser = result.user
                                            is AuthResult.Failure -> authError = result.message
                                        }
                                        isLoading = false
                                    }
                                }
                            )
                        } else {
                            LoginScreen(
                                isLoading = isLoading,
                                authError = authError,
                                onLoginClick = { email, password ->
                                    scope.launch {
                                        isLoading = true
                                        authError = null
                                        when (val result = authRepository.signIn(email, password)) {
                                            is AuthResult.Success -> loggedInUser = result.user
                                            is AuthResult.Failure -> authError = result.message
                                        }
                                        isLoading = false
                                    }
                                },
                                onSignUpClick = {
                                    showSignUp = true
                                    authError = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// بيحفظ المستخدم الحالي (الإيميل والاسم بس) عشان الجلسة تفضل بعد تدوير الشاشة
private val UserSaver = listSaver<UserEntity?, String>(
    save = { user -> if (user == null) emptyList() else listOf(user.email, user.name) },
    restore = { saved ->
        if (saved.size == 2) UserEntity(email = saved[0], name = saved[1], passwordHash = "") else null
    }
)