package com.example.ui.screens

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberCard
import com.example.ui.components.GlowText
import com.example.ui.theme.*
import com.example.viewmodel.SmartMeasureViewModel

@Composable
fun SettingsView(viewModel: SmartMeasureViewModel) {
    val haptic = LocalHapticFeedback.current
    val history by viewModel.calculationHistory.collectAsState()
    var hapticFeedbackEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlowText(
            text = "SYSTEM REGULATOR METRICS",
            fontSize = 15.sp,
            color = CyberPrimary,
            modifier = Modifier.padding(top = 12.dp)
        )

        // Haptic Feedback setting card
        CyberCard(borderColor = CyberPrimary) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "PULSING HAPTIC ENGINES", color = CyberText, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text(text = "Haptic physical clicks touch vibration", color = CyberTextDim, fontSize = 10.sp)
                }
                Switch(
                    checked = hapticFeedbackEnabled,
                    onCheckedChange = { hapticFeedbackEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberPrimary,
                        checkedTrackColor = CyberPrimary.copy(alpha = 0.4f)
                    )
                )
            }
        }

        // Database wipe setting card
        CyberCard(borderColor = CyberSecondary) {
            GlowText(
                text = "SQL DATABASE RECTIFIER",
                color = CyberSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Computation History Cache", color = CyberText, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text(text = "Current storage holds ${history.size} transaction entries", color = CyberTextDim, fontSize = 10.sp)
                }

                if (history.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(CyberSecondary.copy(alpha = 0.22f))
                            .border(1.dp, CyberSecondary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.clearHistory()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(text = "WIPE SQL", color = CyberSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                } else {
                    CyberBadge(text = "EMPTY", color = CyberGreen)
                }
            }
        }

        // Project diagnostic stats Card
        CyberCard(borderColor = CyberGreen) {
            GlowText(text = "TECHNICAL DIAGNOSTICS REPORT", fontSize = 12.sp, color = CyberGreen, modifier = Modifier.padding(bottom = 8.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Operational Status:", color = CyberTextDim, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                Text("FULLY OPERATIONAL (OFFLINE)", color = CyberGreen, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Framework System:", color = CyberTextDim, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                Text("Android Compose M3 Core", color = CyberText, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Precision Engine Bounds:", color = CyberTextDim, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                Text("IEEE 754 Floating-Point", color = CyberText, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
        }
    }
}
