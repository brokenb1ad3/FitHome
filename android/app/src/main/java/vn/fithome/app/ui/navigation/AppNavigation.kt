package vn.fithome.app.ui.navigation

import vn.fithome.app.ui.common.BrandGradient
import vn.fithome.app.ui.common.AppLogo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import vn.fithome.app.R
import vn.fithome.app.data.User
import vn.fithome.app.ui.auth.LoginScreen
import vn.fithome.app.ui.auth.RegisterScreen
import vn.fithome.app.ui.common.LoadingBox
import vn.fithome.app.ui.common.rememberRepository
import vn.fithome.app.ui.home.HomeScreen
import vn.fithome.app.ui.library.ExerciseDetailScreen
import vn.fithome.app.ui.library.LibraryScreen
import vn.fithome.app.ui.onboarding.OnboardingScreen
import vn.fithome.app.ui.profile.ProfileScreen
import vn.fithome.app.ui.program.ProgramScreen
import vn.fithome.app.ui.progress.ProgressScreen
import vn.fithome.app.ui.workout.SingleConfig
import vn.fithome.app.ui.workout.WorkoutScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val ONBOARDING = "onboarding?edit={edit}"
    const val HOME = "home"
    const val LIBRARY = "library"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val PROGRAM = "program"
    const val EXERCISE = "exercise/{code}"
    const val WORKOUT = "workout/{day}"
    const val WORKOUT_SINGLE = "single/{code}?sets={sets}&reps={reps}&seconds={seconds}"

    fun onboarding(edit: Boolean) = "onboarding?edit=$edit"
    fun exercise(code: String) = "exercise/$code"
    fun workout(day: Int) = "workout/$day"
    fun single(c: SingleConfig) = "single/${c.exerciseCode}?sets=${c.sets}&reps=${c.reps ?: -1}&seconds=${c.seconds ?: -1}"
}

private data class Tab(val route: String, val label: Int, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, R.string.tab_home, Icons.Outlined.Home, Icons.Filled.Home),
    Tab(Routes.LIBRARY, R.string.tab_library, Icons.Outlined.FitnessCenter, Icons.Filled.FitnessCenter),
    Tab(Routes.PROGRESS, R.string.tab_progress, Icons.Outlined.BarChart, Icons.Filled.BarChart),
    Tab(Routes.PROFILE, R.string.tab_profile, Icons.Outlined.Person, Icons.Filled.Person),
)

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = tabs.any { it.route == route }

    Scaffold(
        bottomBar = {
            if (showBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                ) {
                    tabs.forEach { tab ->
                        val selected = route == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.label), fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            AppNavHost(nav)
        }
    }
}

@Composable
private fun AppNavHost(nav: NavHostController) {
    fun goAfterAuth(user: User) {
        nav.navigate(if (user.onboarded) Routes.HOME else Routes.onboarding(false)) {
            popUpTo(0) { inclusive = true }
        }
    }

    // Hiệu ứng chuyển màn hình: mờ dần + trượt nhẹ
    NavHost(
        nav,
        startDestination = Routes.SPLASH,
        enterTransition = { fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 10 } },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(260)) },
        popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(260)) { it / 10 } },
    ) {
        composable(Routes.SPLASH) {
            val repo = rememberRepository()
            SplashContent()
            LaunchedEffect(Unit) {
                if (!repo.hasToken()) {
                    nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                    return@LaunchedEffect
                }
                repo.loadMe()
                    .onSuccess { goAfterAuth(it) }
                    .onFailure {
                        repo.logout()
                        nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                    }
            }
        }
        composable(Routes.LOGIN) {
            LoginScreen(onLoggedIn = ::goAfterAuth, onRegister = { nav.navigate(Routes.REGISTER) })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(onRegistered = ::goAfterAuth, onBack = { nav.popBackStack() })
        }
        composable(
            Routes.ONBOARDING,
            arguments = listOf(navArgument("edit") { type = NavType.BoolType; defaultValue = false }),
        ) { e ->
            val edit = e.arguments?.getBoolean("edit") ?: false
            OnboardingScreen(
                editMode = edit,
                onDone = {
                    if (edit) nav.popBackStack()
                    else nav.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } }
                },
                onBack = { nav.popBackStack() },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onStartWorkout = { nav.navigate(Routes.workout(it)) },
                onOpenProgram = { nav.navigate(Routes.PROGRAM) },
            )
        }
        composable(Routes.LIBRARY) {
            LibraryScreen(onOpenExercise = { nav.navigate(Routes.exercise(it)) })
        }
        composable(Routes.PROGRESS) { ProgressScreen() }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onEditGoals = { nav.navigate(Routes.onboarding(true)) },
                onLoggedOut = { nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } } },
            )
        }
        composable(Routes.PROGRAM) {
            ProgramScreen(
                onBack = { nav.popBackStack() },
                onStartWorkout = { nav.navigate(Routes.workout(it)) },
                onOpenExercise = { nav.navigate(Routes.exercise(it)) },
            )
        }
        composable(Routes.EXERCISE, arguments = listOf(navArgument("code") { type = NavType.StringType })) { e ->
            ExerciseDetailScreen(
                code = e.arguments?.getString("code") ?: "",
                onBack = { nav.popBackStack() },
                onStartSingle = { nav.navigate(Routes.single(it)) },
            )
        }
        composable(
            Routes.WORKOUT_SINGLE,
            arguments = listOf(
                navArgument("code") { type = NavType.StringType },
                navArgument("sets") { type = NavType.IntType; defaultValue = 3 },
                navArgument("reps") { type = NavType.IntType; defaultValue = -1 },
                navArgument("seconds") { type = NavType.IntType; defaultValue = -1 },
            ),
        ) { e ->
            val args = e.arguments
            val config = SingleConfig(
                exerciseCode = args?.getString("code") ?: "",
                sets = args?.getInt("sets") ?: 3,
                reps = args?.getInt("reps")?.takeIf { it > 0 },
                seconds = args?.getInt("seconds")?.takeIf { it > 0 },
            )
            WorkoutScreen(dayOfWeek = 0, onExit = { nav.popBackStack() }, single = config)
        }
        composable(Routes.WORKOUT, arguments = listOf(navArgument("day") { type = NavType.IntType })) { e ->
            WorkoutScreen(dayOfWeek = e.arguments?.getInt("day") ?: 1, onExit = { nav.popBackStack() })
        }
    }
}

/** Màn chờ lúc mở app: nền gradient, logo và vòng quay trắng. */
@Composable
private fun SplashContent() {
    Box(Modifier.fillMaxSize().background(BrandGradient), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppLogo(96.dp)
            Spacer(Modifier.height(18.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(stringResource(R.string.login_subtitle), color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(28.dp))
            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        }
    }
}
