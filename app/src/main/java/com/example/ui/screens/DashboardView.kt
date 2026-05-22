package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.HistoryEntity
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberCard
import com.example.ui.components.GlowText
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.SmartMeasureViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardView(viewModel: SmartMeasureViewModel) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val history by viewModel.calculationHistory.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core System Diagnostics Widget
        item {
            SystemDiagnosticsWidget()
        }

        // Modular Grid Header
        item {
            GlowText(
                text = "OPERATIONAL HUB",
                fontSize = 15.sp,
                color = CyberSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Feature shortcuts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardFeatureCard(
                    title = "CALCULATORS",
                    desc = "Basic, Scientific, Financial & Coordinate Graphing tools",
                    icon = Icons.Default.Calculate,
                    accentColor = CyberPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.navigateTo(AppScreen.Calculator)
                    }
                )

                DashboardFeatureCard(
                    title = "CONVERTERS",
                    desc = "Instant multi-category engineering unit conversion tool",
                    icon = Icons.Default.SyncAlt,
                    accentColor = CyberSecondary,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.navigateTo(AppScreen.Converter)
                    }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardFeatureCard(
                    title = "MEASURE TOOLKIT",
                    desc = "Screen Ruler, BMI indices & construction mortar metrics",
                    icon = Icons.Default.SquareFoot,
                    accentColor = CyberGreen,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.navigateTo(AppScreen.MeasureTools)
                    }
                )

                DashboardFeatureCard(
                    title = "EQUATIONS",
                    desc = "Pre-loaded interactive science formulas database",
                    icon = Icons.Default.Book,
                    accentColor = CyberYellow,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.navigateTo(AppScreen.FormulaLibrary)
                    }
                )
            }
        }

        // History list section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GlowText(
                    text = "OFFLINE COMPUTATION JOURNAL",
                    fontSize = 15.sp,
                    color = CyberPrimary
                )
                if (history.isNotEmpty()) {
                    Text(
                        text = "CLEAR ALL",
                        color = CyberSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.clearHistory()
                            }
                            .border(1.dp, CyberSecondary.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (history.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberSurface.copy(alpha = 0.4f))
                        .border(1.dp, CyberTextDim.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = "Empty History",
                            tint = CyberTextDim,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "JOURNAL IS EMPTY -- RUN CALCULATOR ENTRIES",
                            color = CyberTextDim,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            items(history.take(8)) { entry ->
                HistoryRowItem(
                    entry = entry,
                    onCopy = {
                        clipboard.setText(AnnotatedString(entry.result))
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onDelete = {
                        viewModel.deleteHistoryId(entry.id)
                    }
                )
            }
        }
    }
}

@Composable
fun SystemDiagnosticsWidget() {
    val formatter = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.US) }
    var systemTime by remember { mutableStateOf(formatter.format(Date())) }

    LaunchedEffect(Unit) {
        while (true) {
            systemTime = formatter.format(Date())
            kotlinx.coroutines.delay(1000)
        }
    }

    CyberCard(borderColor = CyberPrimary) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "COGNITIVE MODULE RECTIFIER",
                    color = CyberPrimary,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "SYSTIME: $systemTime",
                    color = CyberTextDim,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            CyberBadge(text = "STABLE", color = CyberGreen)
        }

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalDivider(color = CyberGlassBorder.copy(alpha = 0.3f), thickness = 1.dp)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "MEMORY ALLOCATION",
                    color = CyberTextDim,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "0.04% RAM LOAD",
                    color = CyberText,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "OFFLINE LOCAL DATABASE",
                    color = CyberTextDim,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "ACTIVE ROOM SQL",
                    color = CyberPrimary,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DashboardFeatureCard(
    title: String,
    desc: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(136.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0x09FFFFFF)) // Glass container matching HTML bg
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color(0x1CFFFFFF), // Crisp top reflection
                        accentColor.copy(alpha = 0.35f), // Neon identity highlight
                        Color(0x0AFFFFFF)
                    )
                ),
                RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = CyberTextDim.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    color = CyberText,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = desc,
                    color = CyberTextDim,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun HistoryRowItem(
    entry: HistoryEntity,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    var itemIsPreClicked by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x08FFFFFF)) // Clean glass row row
            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp)) // Safe 8% white glass border
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberBadge(text = entry.calculatorType.uppercase(), color = CyberSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = entry.expression,
                    color = CyberTextDim,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
                Text(
                    text = "= ${entry.result}",
                    color = CyberPrimary,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Result",
                        tint = CyberPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Delete Record",
                        tint = CyberOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
