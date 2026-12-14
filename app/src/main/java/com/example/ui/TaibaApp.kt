package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.UnitType
import com.example.ui.screens.HomeOverviewScreen
import com.example.ui.screens.MonthlyMatrixScreen
import com.example.ui.screens.UnitDetailScreen
import com.example.ui.screens.UnitsDirectoryScreen

object Routes {
    const val OVERVIEW = "overview"
    const val ADMINISTRATIONS = "administrations"
    const val DEPARTMENTS = "departments"
    const val MATRIX = "matrix"
    const val UNIT_DETAIL = "unit/{unitId}?month={month}"

    fun unitDetail(unitId: String, month: Int? = null): String {
        return if (month != null) {
            "unit/$unitId?month=$month"
        } else {
            "unit/$unitId"
        }
    }
}

private data class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    TopDestination(
        route = Routes.OVERVIEW,
        labelRes = R.string.nav_overview,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_overview"
    ),
    TopDestination(
        route = Routes.ADMINISTRATIONS,
        labelRes = R.string.nav_administrations,
        selectedIcon = Icons.Rounded.AccountBalance,
        unselectedIcon = Icons.Outlined.AccountBalance,
        testTag = "nav_tab_administrations"
    ),
    TopDestination(
        route = Routes.DEPARTMENTS,
        labelRes = R.string.nav_departments,
        selectedIcon = Icons.Rounded.MedicalServices,
        unselectedIcon = Icons.Outlined.MedicalServices,
        testTag = "nav_tab_departments"
    ),
    TopDestination(
        route = Routes.MATRIX,
        labelRes = R.string.nav_monthly_matrix,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_matrix"
    )
)

@Composable
fun TaibaApp(viewModel: PlanViewModel) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val isTopLevelRoute = topDestinations.any { dest ->
            currentDestination?.hierarchy?.any { it.route == dest.route } == true
        }

        val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()
        val isReady by viewModel.isReady.collectAsStateWithLifecycle()

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            val onNavigateTop: (String) -> Unit = { route ->
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onNavigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!useRail && isTopLevelRoute) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 3.dp
                            ) {
                                topDestinations.forEach { dest ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                    val label = stringResource(dest.labelRes)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { onNavigateTop(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.OVERVIEW
                        ) {
                            composable(Routes.OVERVIEW) {
                                HomeOverviewScreen(
                                    allTasks = allTasks,
                                    isReady = isReady,
                                    administrations = viewModel.administrations,
                                    departments = viewModel.departments,
                                    onOpenUnit = { unitId, month ->
                                        navController.navigate(Routes.unitDetail(unitId, month))
                                    },
                                    onOpenAdministrations = { onNavigateTop(Routes.ADMINISTRATIONS) },
                                    onOpenDepartments = { onNavigateTop(Routes.DEPARTMENTS) },
                                    onOpenMatrix = { onNavigateTop(Routes.MATRIX) }
                                )
                            }

                            composable(Routes.ADMINISTRATIONS) {
                                val monthFilter by viewModel.directoryMonthFilter.collectAsStateWithLifecycle()
                                UnitsDirectoryScreen(
                                    unitType = UnitType.ADMINISTRATION,
                                    units = viewModel.administrations,
                                    allTasks = allTasks,
                                    selectedMonth = monthFilter,
                                    onMonthSelected = viewModel::setDirectoryMonthFilter,
                                    onOpenUnit = { unitId ->
                                        navController.navigate(Routes.unitDetail(unitId, monthFilter))
                                    }
                                )
                            }

                            composable(Routes.DEPARTMENTS) {
                                val monthFilter by viewModel.directoryMonthFilter.collectAsStateWithLifecycle()
                                UnitsDirectoryScreen(
                                    unitType = UnitType.DEPARTMENT,
                                    units = viewModel.departments,
                                    allTasks = allTasks,
                                    selectedMonth = monthFilter,
                                    onMonthSelected = viewModel::setDirectoryMonthFilter,
                                    onOpenUnit = { unitId ->
                                        navController.navigate(Routes.unitDetail(unitId, monthFilter))
                                    }
                                )
                            }

                            composable(Routes.MATRIX) {
                                val selectedMonth by viewModel.matrixSelectedMonth.collectAsStateWithLifecycle()
                                val groupByDepartments by viewModel.matrixGroupByDepartments.collectAsStateWithLifecycle()
                                MonthlyMatrixScreen(
                                    allTasks = allTasks,
                                    administrations = viewModel.administrations,
                                    departments = viewModel.departments,
                                    selectedMonth = selectedMonth,
                                    groupByDepartments = groupByDepartments,
                                    onSelectMonth = viewModel::setMatrixSelectedMonth,
                                    onToggleGrouping = viewModel::setMatrixGroupByDepartments,
                                    onOpenUnit = { unitId, month ->
                                        navController.navigate(Routes.unitDetail(unitId, month))
                                    }
                                )
                            }

                            composable(
                                route = Routes.UNIT_DETAIL,
                                arguments = listOf(
                                    navArgument("unitId") { type = NavType.StringType },
                                    navArgument("month") {
                                        type = NavType.IntType
                                        defaultValue = -1
                                    }
                                )
                            ) { backStackEntry ->
                                val unitId = backStackEntry.arguments?.getString("unitId").orEmpty()
                                val monthArg = backStackEntry.arguments?.getInt("month") ?: -1
                                val initialMonth = if (monthArg in 1..12) monthArg else null

                                LaunchedEffect(unitId, initialMonth) {
                                    viewModel.initUnitFilter(initialMonth)
                                }

                                val unit = viewModel.findUnit(unitId)
                                if (unit != null) {
                                    val filterState by viewModel.unitFilterState.collectAsStateWithLifecycle()
                                    val unitTasks = viewModel.tasksForUnit(allTasks, unit)
                                    val filteredTasks = viewModel.filterTasks(unitTasks, filterState)
                                    val kpis = viewModel.kpisForUnit(unit)

                                    UnitDetailScreen(
                                        unit = unit,
                                        totalUnitTaskCount = unitTasks.size,
                                        filteredTasks = filteredTasks,
                                        kpis = kpis,
                                        departments = viewModel.departments,
                                        filterState = filterState,
                                        onSelectMonth = viewModel::setUnitMonth,
                                        onSelectQuarter = viewModel::setUnitQuarter,
                                        onSelectPerspective = viewModel::setUnitPerspective,
                                        onSearchQueryChange = viewModel::setUnitSearchQuery,
                                        onClearFilters = viewModel::clearUnitFilters,
                                        onAddItTask = viewModel::addCustomItTask,
                                        onDeleteCustomTask = viewModel::deleteCustomTask,
                                        onNavigateBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
