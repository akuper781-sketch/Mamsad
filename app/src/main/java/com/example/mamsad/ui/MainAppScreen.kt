package com.example.mamsad.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mamsad.data.model.Kindergarten
import com.example.mamsad.ui.screens.CatalogScreen
import com.example.mamsad.ui.screens.FavoritesScreen
import com.example.mamsad.ui.screens.FilterBottomSheet
import com.example.mamsad.ui.screens.KindergartenDetailScreen
import com.example.mamsad.ui.screens.UserAccountScreen
import com.example.mamsad.ui.viewmodel.MamsadViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: MamsadViewModel = viewModel()
) {
    var currentTab by remember { mutableIntStateOf(0) }
    var selectedKindergarten by remember { mutableStateOf<Kindergarten?>(null) }

    val isFilterSheetOpen by viewModel.isFilterSheetOpen.collectAsState()
    val favorites by viewModel.favoriteKindergartens.collectAsState()
    val applications by viewModel.userApplications.collectAsState()

    val filterSheetState = rememberModalBottomSheetState()

    // If detail screen is open, display detail view directly
    val activeDetail = selectedKindergarten
    if (activeDetail != null) {
        KindergartenDetailScreen(
            kindergarten = activeDetail,
            viewModel = viewModel,
            onBackClick = { selectedKindergarten = null }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    // Tab 0: Catalog Search
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        label = { Text("Поиск", fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.Normal) },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == 0) Icons.Filled.Search else Icons.Outlined.Search,
                                contentDescription = "Поиск садов",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )

                    // Tab 1: Favorites
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        label = { Text("Избранное", fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.Normal) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (favorites.isNotEmpty()) {
                                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                            Text("${favorites.size}")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (currentTab == 1) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Избранное",
                                    tint = if (currentTab == 1) Color.Red else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )

                    // Tab 2: User Account
                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { currentTab = 2 },
                        label = { Text("Кабинет", fontWeight = if (currentTab == 2) FontWeight.Bold else FontWeight.Normal) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (applications.isNotEmpty()) {
                                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                            Text("${applications.size}")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (currentTab == 2) Icons.Filled.Person else Icons.Outlined.PersonOutline,
                                    contentDescription = "Личный кабинет",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "TabTransition"
                ) { target ->
                    when (target) {
                        0 -> CatalogScreen(
                            viewModel = viewModel,
                            onKindergartenClick = { k -> selectedKindergarten = k }
                        )
                        1 -> FavoritesScreen(
                            viewModel = viewModel,
                            onKindergartenClick = { k -> selectedKindergarten = k }
                        )
                        2 -> UserAccountScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }

    // Modal Filter Sheet
    if (isFilterSheetOpen) {
        FilterBottomSheet(
            viewModel = viewModel,
            sheetState = filterSheetState,
            onDismiss = { viewModel.setFilterSheetOpen(false) }
        )
    }
}
