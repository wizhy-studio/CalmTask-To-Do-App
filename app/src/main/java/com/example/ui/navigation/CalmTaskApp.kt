package com.example.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.repository.InMemorySettingsRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.TaskListRepository
import com.example.data.repository.TaskRepository
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import com.example.ui.components.CalmBottomNavBar
import com.example.ui.components.CalmNavigationRail
import com.example.ui.components.CalmSnackbarHost
import com.example.ui.components.CalmTopDestination
import com.example.ui.screens.completed.CompletedScreen
import com.example.ui.screens.completed.CompletedViewModel
import com.example.ui.screens.lists.ListDetailScreen
import com.example.ui.screens.lists.ListDetailViewModel
import com.example.ui.screens.lists.ListsScreen
import com.example.ui.screens.lists.ListsViewModel
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.SettingsViewModel
import com.example.ui.screens.taskdetail.TaskDetailScreen
import com.example.ui.screens.taskdetail.TaskDetailViewModel
import com.example.ui.screens.today.TodayScreen
import com.example.ui.screens.today.TodayViewModel
import com.example.ui.screens.upcoming.UpcomingScreen
import com.example.ui.screens.upcoming.UpcomingViewModel
import com.example.ui.theme.CalmBorder
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmMotion
import com.example.ui.theme.CalmTaskTheme
import kotlinx.coroutines.launch

/**
 * Root CalmTask application shell.
 * Adapts smoothly between mobile Bottom Navigation (< 600.dp) and tablet/foldable
 * Navigation Rail (>= 600.dp) with centered reading width constraints and gentle,
 * reduced-motion-aware navigation transitions.
 */
@Composable
fun CalmTaskApp(
    themeMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
    taskRepository: TaskRepository,
    taskListRepository: TaskListRepository,
    modifier: Modifier = Modifier,
    settingsRepository: SettingsRepository = remember {
        InMemorySettingsRepository(UserPreferences(themeMode = themeMode))
    },
    navController: NavHostController = rememberNavController()
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val userPreferences by settingsRepository.preferencesFlow
        .collectAsStateWithLifecycle(initialValue = UserPreferences(themeMode = themeMode))

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute == null || currentRoute in CalmTaskRoutes.topLevelRoutes

    val navigateToTopDestination: (CalmTopDestination) -> Unit = { destination ->
        val activeSnackbar = snackbarHostState.currentSnackbarData
        if (activeSnackbar != null && activeSnackbar.visuals.actionLabel == null) {
            activeSnackbar.dismiss()
        }
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openTaskDetail: (String) -> Unit = { taskId ->
        navController.navigate(CalmTaskRoutes.taskDetailRoute(taskId)) {
            launchSingleTop = true
        }
    }

    val showMessage: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    val showUndoMessage: (String, String, () -> Unit) -> Unit = { message, actionLabel, onUndo ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                onUndo()
            }
        }
    }

    val detailEnterTransition: EnterTransition = if (reducedMotion) {
        EnterTransition.None
    } else {
        slideInHorizontally(
            initialOffsetX = { it / 5 },
            animationSpec = tween(CalmMotion.StandardMs)
        ) + fadeIn(animationSpec = tween(CalmMotion.StandardMs))
    }

    val detailExitTransition: ExitTransition = if (reducedMotion) {
        ExitTransition.None
    } else {
        fadeOut(animationSpec = tween(CalmMotion.FastMs))
    }

    val detailPopEnterTransition: EnterTransition = if (reducedMotion) {
        EnterTransition.None
    } else {
        fadeIn(animationSpec = tween(CalmMotion.FastMs))
    }

    val detailPopExitTransition: ExitTransition = if (reducedMotion) {
        ExitTransition.None
    } else {
        slideOutHorizontally(
            targetOffsetX = { it / 5 },
            animationSpec = tween(CalmMotion.StandardMs)
        ) + fadeOut(animationSpec = tween(CalmMotion.StandardMs))
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val useNavigationRail = maxWidth >= CalmDimensions.compactBreakpoint

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail && showTopLevelNav) {
                CalmNavigationRail(
                    currentRoute = currentRoute,
                    onSelectDestination = navigateToTopDestination
                )
                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    thickness = CalmBorder.thin,
                    color = colors.divider
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = colors.background,
                contentColor = colors.textPrimary,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { CalmSnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail && showTopLevelNav) {
                        CalmBottomNavBar(
                            currentRoute = currentRoute,
                            onSelectDestination = navigateToTopDestination
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = if (useNavigationRail) {
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = CalmDimensions.maxReadingWidth)
                    } else {
                        Modifier.fillMaxSize()
                    }

                    NavHost(
                        navController = navController,
                        startDestination = CalmTaskRoutes.TODAY,
                        modifier = contentModifier,
                        enterTransition = {
                            if (reducedMotion) EnterTransition.None else fadeIn(tween(CalmMotion.FastMs))
                        },
                        exitTransition = {
                            if (reducedMotion) ExitTransition.None else fadeOut(tween(CalmMotion.FastMs))
                        }
                    ) {
                        composable(CalmTaskRoutes.TODAY) {
                            val todayViewModel: TodayViewModel = viewModel(
                                factory = TodayViewModel.factory(
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            TodayScreen(
                                viewModel = todayViewModel,
                                onOpenTaskDetail = openTaskDetail,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage,
                                defaultListId = userPreferences.defaultListId,
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete
                            )
                        }
                        composable(CalmTaskRoutes.UPCOMING) {
                            val upcomingViewModel: UpcomingViewModel = viewModel(
                                factory = UpcomingViewModel.factory(
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            UpcomingScreen(
                                viewModel = upcomingViewModel,
                                onOpenTaskDetail = openTaskDetail,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage,
                                defaultListId = userPreferences.defaultListId,
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete
                            )
                        }
                        composable(CalmTaskRoutes.LISTS) {
                            val listsViewModel: ListsViewModel = viewModel(
                                factory = ListsViewModel.factory(
                                    taskListRepository = taskListRepository,
                                    taskRepository = taskRepository
                                )
                            )
                            ListsScreen(
                                viewModel = listsViewModel,
                                onOpenList = { listId ->
                                    navController.navigate(CalmTaskRoutes.listDetailRoute(listId))
                                },
                                onShowMessage = showMessage
                            )
                        }
                        composable(
                            route = CalmTaskRoutes.LIST_DETAIL,
                            arguments = listOf(
                                navArgument(CalmTaskRoutes.ARG_LIST_ID) {
                                    type = NavType.StringType
                                }
                            ),
                            enterTransition = { detailEnterTransition },
                            exitTransition = { detailExitTransition },
                            popEnterTransition = { detailPopEnterTransition },
                            popExitTransition = { detailPopExitTransition }
                        ) { entry ->
                            val listId = entry.arguments?.getString(CalmTaskRoutes.ARG_LIST_ID)
                                ?: CalmTaskRoutes.UNASSIGNED_LIST_ID
                            val detailViewModel: ListDetailViewModel = viewModel(
                                key = "list_detail_$listId",
                                factory = ListDetailViewModel.factory(
                                    listId = listId,
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            ListDetailScreen(
                                viewModel = detailViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onOpenTaskDetail = openTaskDetail,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage,
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete
                            )
                        }
                        composable(
                            route = CalmTaskRoutes.TASK_DETAIL,
                            arguments = listOf(
                                navArgument(CalmTaskRoutes.ARG_TASK_ID) {
                                    type = NavType.StringType
                                }
                            ),
                            enterTransition = { detailEnterTransition },
                            exitTransition = { detailExitTransition },
                            popEnterTransition = { detailPopEnterTransition },
                            popExitTransition = { detailPopExitTransition }
                        ) { entry ->
                            val taskId = entry.arguments?.getString(CalmTaskRoutes.ARG_TASK_ID).orEmpty()
                            val taskDetailViewModel: TaskDetailViewModel = viewModel(
                                key = "task_detail_$taskId",
                                factory = TaskDetailViewModel.factory(
                                    taskId = taskId,
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            TaskDetailScreen(
                                viewModel = taskDetailViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onShowMessage = showMessage,
                                onTaskDeleted = { deletedTask ->
                                    showUndoMessage(
                                        context.getString(R.string.feedback_task_deleted),
                                        context.getString(R.string.action_undo)
                                    ) {
                                        coroutineScope.launch {
                                            runCatching {
                                                taskRepository.upsertTask(deletedTask)
                                                showMessage(context.getString(R.string.feedback_task_restored))
                                            }
                                        }
                                    }
                                },
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete
                            )
                        }
                        composable(CalmTaskRoutes.COMPLETED) {
                            val completedViewModel: CompletedViewModel = viewModel(
                                factory = CompletedViewModel.factory(
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            CompletedScreen(
                                viewModel = completedViewModel,
                                onOpenTaskDetail = openTaskDetail,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage,
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete
                            )
                        }
                        composable(CalmTaskRoutes.SETTINGS) {
                            val settingsViewModel: SettingsViewModel = viewModel(
                                factory = SettingsViewModel.factory(
                                    settingsRepository = settingsRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                activeThemeMode = themeMode,
                                onSelectThemeMode = onSelectThemeMode,
                                onShowMessage = showMessage
                            )
                        }
                    }
                }
            }
        }
    }
}
