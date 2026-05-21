package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberBadge
import com.example.ui.components.GlowText
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SmartMeasureViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: SmartMeasureViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel)
            }
        }
    }
}

@Composable
fun MainAppContainer(viewModel: SmartMeasureViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val haptic = LocalHapticFeedback.current

    if (currentScreen == AppScreen.Splash) {
        SplashView(viewModel)
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = CyberBackground,
                    modifier = Modifier.width(300.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Drawer Header Icon & Name
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CyberSecondary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = CyberSecondary
                                )
                            }
                            Column {
                                GlowText(text = "MEASURE PRO", fontSize = 16.sp, color = CyberPrimary)
                                Text(
                                    text = "OFFLINE COGNITIVE SUITE",
                                    color = CyberTextDim,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        HorizontalDivider(color = CyberGlassBorder.copy(alpha = 0.2f), thickness = 1.dp)

                        // Navigation drawer items list
                        DrawerItemRow(
                            title = "DASHBOARD CORE",
                            icon = Icons.Default.Home,
                            active = currentScreen == AppScreen.Home,
                            color = CyberPrimary,
                            onClick = {
                                viewModel.navigateTo(AppScreen.Home)
                                scope.launch { drawerState.close() }
                            }
                        )

                        DrawerItemRow(
                            title = "CALCULATOR COMPIL",
                            icon = Icons.Default.Calculate,
                            active = currentScreen == AppScreen.Calculator,
                            color = CyberSecondary,
                            onClick = {
                                viewModel.navigateTo(AppScreen.Calculator)
                                scope.launch { drawerState.close() }
                            }
                        )

                        DrawerItemRow(
                            title = "UNIT TRANS-CONVERSION",
                            icon = Icons.Default.SyncAlt,
                            active = currentScreen == AppScreen.Converter,
                            color = CyberPrimary,
                            onClick = {
                                viewModel.navigateTo(AppScreen.Converter)
                                scope.launch { drawerState.close() }
                            }
                        )

                        DrawerItemRow(
                            title = "PHYSICAL INSTRUMENTS",
                            icon = Icons.Default.SquareFoot,
                            active = currentScreen == AppScreen.MeasureTools,
                            color = CyberGreen,
                            onClick = {
                                viewModel.navigateTo(AppScreen.MeasureTools)
                                scope.launch { drawerState.close() }
                            }
                        )

                        DrawerItemRow(
                            title = "EQUATION LIBRARIES",
                            icon = Icons.Default.Book,
                            active = currentScreen == AppScreen.FormulaLibrary,
                            color = CyberYellow,
                            onClick = {
                                viewModel.navigateTo(AppScreen.FormulaLibrary)
                                scope.launch { drawerState.close() }
                            }
                        )

                        DrawerItemRow(
                            title = "SYSTEM CONFIG",
                            icon = Icons.Default.Settings,
                            active = currentScreen == AppScreen.Settings,
                            color = CyberText,
                            onClick = {
                                viewModel.navigateTo(AppScreen.Settings)
                                scope.launch { drawerState.close() }
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        HorizontalDivider(color = CyberGlassBorder.copy(alpha = 0.1f), thickness = 1.dp)

                        Text(
                            text = "SmartMeasure Pro v1.0 • Stable Core Offline",
                            color = CyberTextDim,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.alpha(0.6f)
                        )
                    }
                }
            }
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    CyberBottomBar(currentScreen, onTabSelected = { scr ->
                        viewModel.navigateTo(scr)
                    })
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CyberBackground)
                        .drawBehind {
                            val gradientRadius = size.height * 0.75f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(CyberPrimary.copy(alpha = 0.16f), Color.Transparent),
                                    center = Offset(size.width / 2f, 0f),
                                    radius = gradientRadius
                                ),
                                radius = gradientRadius,
                                center = Offset(size.width / 2f, 0f)
                            )
                        }
                        .padding(innerPadding)
                ) {
                    // Custom glowing Cyber Header
                    CyberCustomHeader(
                        screen = currentScreen,
                        onOpenMenu = {
                            scope.launch { drawerState.open() }
                        }
                    )

                    // Page navigation switcher
                    Box(modifier = Modifier.weight(1f)) {
                        when (currentScreen) {
                            AppScreen.Home -> DashboardView(viewModel)
                            AppScreen.Calculator -> CalculatorView(viewModel)
                            AppScreen.Converter -> UnitConverterView(viewModel)
                            AppScreen.MeasureTools -> MeasurementToolsView(viewModel)
                            AppScreen.FormulaLibrary -> FormulaLibraryView(viewModel)
                            AppScreen.Settings -> SettingsView(viewModel)
                            else -> DashboardView(viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DrawerItemRow(
    title: String,
    icon: ImageVector,
    active: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) color.copy(alpha = 0.15f) else Color.Transparent)
            .border(
                1.dp,
                if (active) color.copy(alpha = 0.4f) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) color else CyberTextDim,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                color = if (active) CyberText else CyberTextDim,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CyberCustomHeader(
    screen: AppScreen,
    onOpenMenu: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val titleLabel = when (screen) {
        AppScreen.Home -> "SMARTMEASURE PRO"
        AppScreen.Calculator -> "MATH RECTIFIER"
        AppScreen.Converter -> "UNIT TRANSLATOR"
        AppScreen.MeasureTools -> "METRICS TOOLKIT"
        AppScreen.FormulaLibrary -> "COGNITIVE VAULT"
        AppScreen.Settings -> "SYSTEM REGULATOR"
        else -> "SYSTEM DIAG"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x0CFFFFFF)) // Glass top background
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(Color(0x1FFFFFFF), Color.Transparent)),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    onOpenMenu()
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x0AFFFFFF))
                    .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(14.dp))
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Sidebar Menu",
                    tint = CyberPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "V-OS 2.4",
                    color = CyberPrimary.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                GlowText(
                    text = titleLabel,
                    fontSize = 17.sp,
                    color = CyberPrimary
                )
            }

            CyberBadge(text = "SECURE", color = CyberGreen)
        }
    }
}

@Composable
fun CyberBottomBar(
    currentScreen: AppScreen,
    onTabSelected: (AppScreen) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val items = listOf(
        Triple(AppScreen.Home, "HOME", Icons.Default.Home),
        Triple(AppScreen.Calculator, "CALC", Icons.Default.Calculate),
        Triple(AppScreen.Converter, "CONV", Icons.Default.SyncAlt),
        Triple(AppScreen.MeasureTools, "MEAS", Icons.Default.SquareFoot),
        Triple(AppScreen.Settings, "SETTINGS", Icons.Default.Settings)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xE608080A)) // Beautiful glass translucent black
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(Color(0x1AFFFFFF), Color.Transparent)),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
            .navigationBarsPadding()
            .padding(vertical = 6.dp, horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (scr, label, icon) ->
                val active = currentScreen == scr
                val activeCol = if (scr == AppScreen.Calculator) CyberSecondary else CyberPrimary
                
                Column(
                    modifier = Modifier
                        .clickable {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            onTabSelected(scr)
                        }
                        .padding(vertical = 8.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (active) activeCol else CyberTextDim,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = label,
                        color = if (active) CyberText else CyberTextDim,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
