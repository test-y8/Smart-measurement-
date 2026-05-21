package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartMeasureViewModel
import kotlin.math.*

@Composable
fun MeasurementToolsView(viewModel: SmartMeasureViewModel) {
    var activeToolSub by remember { mutableStateOf("BMI") } // Ruler, PPI, Age, Geometry, Wall
    val toolsList = listOf("BMI", "RULER", "PPI", "AGE", "GEOMETRY", "WALL")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(horizontal = 16.dp)
    ) {
        // Horizontally scrollable tab header for Sub-categories
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            toolsList.forEach { tool ->
                val chosen = activeToolSub == tool
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (chosen) CyberGreen.copy(alpha = 0.22f) else Color(0x06FFFFFF))
                        .border(
                            1.dp,
                            if (chosen) CyberGreen.copy(alpha = 0.8f) else Color(0x14FFFFFF),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { activeToolSub = tool }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tool,
                        color = if (chosen) CyberGreen else CyberTextDim,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tool panels
        Box(modifier = Modifier.weight(1f)) {
            when (activeToolSub) {
                "BMI" -> BmiCalculatorScreen(viewModel)
                "RULER" -> RulerScreen(viewModel)
                "PPI" -> PpiCalculatorScreen(viewModel)
                "AGE" -> AgeCalculatorScreen(viewModel)
                "GEOMETRY" -> GeometryCalculatorScreen(viewModel)
                "WALL" -> WallConstructionCalculator(viewModel)
            }
        }
    }
}

@Composable
fun BmiCalculatorScreen(viewModel: SmartMeasureViewModel) {
    var height by viewModel.bmiHeightCm
    var weight by viewModel.bmiWeightKg
    val (bmi, category) = viewModel.calculatedBmi.value
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CyberCard(borderColor = CyberGreen) {
            GlowText(
                text = "INDIVIDUAL METRICS DIAGNOSTICS",
                color = CyberGreen,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Height selection slider
            Text(
                text = "HEIGHT: ${height.roundToInt()} cm",
                color = CyberText,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = height.toFloat(),
                onValueChange = { height = it.toDouble() },
                valueRange = 100f..230f,
                colors = SliderDefaults.colors(
                    activeTrackColor = CyberGreen,
                    inactiveTrackColor = CyberGreen.copy(alpha = 0.2f),
                    thumbColor = CyberGreen
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Weight selection slider
            Text(
                text = "WEIGHT: ${weight.roundToInt()} kg",
                color = CyberText,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = weight.toFloat(),
                onValueChange = { weight = it.toDouble() },
                valueRange = 30f..180f,
                colors = SliderDefaults.colors(
                    activeTrackColor = CyberGreen,
                    inactiveTrackColor = CyberGreen.copy(alpha = 0.2f),
                    thumbColor = CyberGreen
                )
            )
        }

        // Live color categorized gauges
        val bannerColor = when (category) {
            "Underweight" -> CyberPrimary
            "Healthy Range" -> CyberGreen
            "Overweight" -> CyberYellow
            else -> CyberSecondary
        }

        CyberCard(borderColor = bannerColor) {
            GlowText(
                text = "BODY MASS INDEX (BMI) STATUS",
                color = bannerColor,
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$bmi",
                        color = bannerColor,
                        fontSize = 32.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "CLASSIFICATION: $category",
                        color = CyberText,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(bannerColor.copy(alpha = 0.15f))
                        .border(1.dp, bannerColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = category.uppercase(),
                        color = bannerColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Multi-colored progress line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                Box(modifier = Modifier.weight(18.5f).fillMaxHeight().background(CyberPrimary))
                Box(modifier = Modifier.weight(6.5f).fillMaxHeight().background(CyberGreen))
                Box(modifier = Modifier.weight(5f).fillMaxHeight().background(CyberYellow))
                Box(modifier = Modifier.weight(10f).fillMaxHeight().background(CyberSecondary))
            }
        }
    }
}

@Composable
fun RulerScreen(viewModel: SmartMeasureViewModel) {
    var rulerInches by viewModel.rulerUnitIsInches
    var dragOffset by remember { mutableStateOf(400f) }
    val ppi by viewModel.rulerCalibrationPpi

    // PPI calibration constant
    val multiplier = if (rulerInches) ppi else ppi / 2.54

    val measurement = dragOffset / multiplier

    Column(modifier = Modifier.fillMaxSize()) {
        CyberCard(borderColor = CyberGreen) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "DOCK CALIBRATED SCREEN RULER", color = CyberGreen, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text(text = "Drag the lower pointer to measure metrics", color = CyberTextDim, fontSize = 10.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "INCH", color = if (rulerInches) CyberGreen else CyberTextDim, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Switch(
                        checked = rulerInches,
                        onCheckedChange = { rulerInches = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberGreen,
                            checkedTrackColor = CyberGreen.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Virtual physical sliding device
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
                .border(1.dp, CyberGlassBorder)
        ) {
            // Draw continuous ticks increments on a Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val h = size.height
                val w = size.width

                // Top tick lines
                var curX = 0f
                var count = 0
                val step = (multiplier / 10).toFloat()
                if (step > 0.1f) {
                    while (curX < w && count < 2000) {
                        val isMajor = count % 10 == 0
                        val isMedium = count % 5 == 0
                        val tickHeight = if (isMajor) 30.dp.toPx() else if (isMedium) 18.dp.toPx() else 10.dp.toPx()
                        drawLine(
                            color = if (isMajor) CyberGreen else CyberTextDim.copy(alpha = 0.4f),
                            start = Offset(curX, 0f),
                            end = Offset(curX, tickHeight),
                            strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx()
                        )
                        curX += step
                        count++
                    }
                }
            }

            // Draggable screen pointer crosshair line
            Box(
                modifier = Modifier
                    .offset(x = dragOffset.dp)
                    .fillMaxHeight()
                    .width(4.dp)
                    .background(CyberSecondary)
            )

            // Circular sliding handle thumb
            Box(
                modifier = Modifier
                    .offset(x = (dragOffset - 16).dp, y = 140.dp)
                    .size(36.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CyberSecondary.copy(alpha = 0.8f))
                    .border(2.dp, CyberText, RoundedCornerShape(6.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            // Constrain boundaries
                            val nextValue = dragOffset + dragAmount.x
                            if (nextValue in 10f..400f) {
                                dragOffset = nextValue
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.DragHandle, contentDescription = "Drag pointer", tint = Color.Black)
            }

            // Overlay active reading
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberSurface.copy(alpha = 0.9f))
                    .border(1.dp, CyberGreen, RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "${String.format("%.2f", measurement)} ${if (rulerInches) "inches" else "cm"}",
                    color = CyberGreen,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PpiCalculatorScreen(viewModel: SmartMeasureViewModel) {
    var wp by viewModel.ppiWidthPixels
    var hp by viewModel.ppiHeightPixels
    var dp by viewModel.ppiDiagonalInches
    val (ppi, wi, hi, ratio) = viewModel.calculatedPpiValue.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CyberCard(borderColor = CyberGreen) {
            GlowText(text = "SCREEN SPECS CALIBRATOR", fontSize = 12.sp, color = CyberGreen, modifier = Modifier.padding(bottom = 12.dp))
            Spacer(modifier = Modifier.height(4.dp))
            CyberTextField(value = wp, onValueChange = { wp = it }, placeholder = "Width Pixels (e.g. 1080)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(modifier = Modifier.height(10.dp))
            CyberTextField(value = hp, onValueChange = { hp = it }, placeholder = "Height Pixels (e.g. 2400)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(modifier = Modifier.height(10.dp))
            CyberTextField(value = dp, onValueChange = { dp = it }, placeholder = "Diagonal Inches (e.g. 6.1)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }

        CyberCard(borderColor = CyberYellow) {
            GlowText(text = "RESOLUTION PHYSICAL REPORT", fontSize = 11.sp, color = CyberYellow, modifier = Modifier.padding(bottom = 8.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Calculated PPI Density:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text("$ppi pixels/inch", color = CyberYellow, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Aspect Ratio:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(ratio, color = CyberText, fontFamily = FontFamily.Monospace)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Physical Width:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(wi, color = CyberText, fontFamily = FontFamily.Monospace)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Physical Height:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(hi, color = CyberText, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

@Composable
fun AgeCalculatorScreen(viewModel: SmartMeasureViewModel) {
    var dob by viewModel.birthDateString
    val (ageString, dobStatus, nextMy) = viewModel.calculatedAge.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CyberCard(borderColor = CyberGreen) {
            GlowText(text = "AGE TIME RECORDER", fontSize = 12.sp, color = CyberGreen, modifier = Modifier.padding(bottom = 12.dp))
            Text(text = "Enter Date of Birth in format YYYY-MM-DD:", color = CyberTextDim, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(8.dp))
            CyberTextField(
                value = dob,
                onValueChange = { dob = it },
                placeholder = "YYYY-MM-DD",
                leadingIcon = Icons.Default.Event,
                accentColor = CyberGreen
            )
        }

        CyberCard(borderColor = CyberPrimary) {
            GlowText(text = "TIME-SPAN CHRONOLOGY", fontSize = 11.sp, color = CyberPrimary, modifier = Modifier.padding(bottom = 8.dp))
            Text(text = "Current Calculated Age:", color = CyberTextDim, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text(text = ageString, color = CyberPrimary, fontSize = 20.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Approx. $nextMy months remaining until next biological birthday celebration loop.",
                color = CyberText,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun GeometryCalculatorScreen(viewModel: SmartMeasureViewModel) {
    var shape by viewModel.geoShapeSelected
    var p1 by viewModel.geoParam1
    var p2 by viewModel.geoParam2
    var p3 by viewModel.geoParam3
    val (area, vol) = viewModel.geoResult.value

    val options = listOf("Sphere", "Cone", "Cylinder", "Box")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CyberCard(borderColor = CyberGreen) {
            GlowText(text = "SOLIDS GEOMETRY ENGINE", fontSize = 12.sp, color = CyberGreen, modifier = Modifier.padding(bottom = 12.dp))
            
            // Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { opt ->
                    val chosen = shape == opt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (chosen) CyberPrimary.copy(alpha = 0.2f) else CyberSurface)
                            .border(1.dp, if (chosen) CyberPrimary else Color.Transparent, RoundedCornerShape(4.dp))
                            .clickable { shape = opt }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = opt, color = if (chosen) CyberPrimary else CyberTextDim, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (shape) {
                "Sphere" -> {
                    CyberTextField(value = p1, onValueChange = { p1 = it }, placeholder = "Radius (r)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                "Cone", "Cylinder" -> {
                    CyberTextField(value = p1, onValueChange = { p1 = it }, placeholder = "Radius (r)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Spacer(modifier = Modifier.height(10.dp))
                    CyberTextField(value = p2, onValueChange = { p2 = it }, placeholder = "Height (h)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                "Box" -> {
                    CyberTextField(value = p1, onValueChange = { p1 = it }, placeholder = "Length (l)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Spacer(modifier = Modifier.height(10.dp))
                    CyberTextField(value = p2, onValueChange = { p2 = it }, placeholder = "Width (w)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Spacer(modifier = Modifier.height(10.dp))
                    CyberTextField(value = p3, onValueChange = { p3 = it }, placeholder = "Height (h)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            }
        }

        CyberCard(borderColor = CyberSecondary) {
            GlowText(text = "MATHEMATICAL BOUNDS READING", fontSize = 11.sp, color = CyberSecondary, modifier = Modifier.padding(bottom = 8.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Surface Area:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text("$area sq.units", color = CyberSecondary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Cubic Volume Quantity:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text("$vol cu.units", color = CyberPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun WallConstructionCalculator(viewModel: SmartMeasureViewModel) {
    var l by viewModel.wallLengthFt
    var h by viewModel.wallHeightFt
    var t by viewModel.wallThicknessIn
    val (bricks, mortar) = viewModel.calculatedBricksAndMortar.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CyberCard(borderColor = CyberGreen) {
            GlowText(text = "WALL BRICK ESTIMATOR", fontSize = 12.sp, color = CyberGreen, modifier = Modifier.padding(bottom = 12.dp))
            CyberTextField(value = l, onValueChange = { l = it }, placeholder = "Wall Length (ft)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(modifier = Modifier.height(10.dp))
            CyberTextField(value = h, onValueChange = { h = it }, placeholder = "Wall Height (ft)", accentColor = CyberGreen, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Wall Thickness:", color = CyberText, fontSize = 13.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                SpinnerContainer(
                    listOf("4.5" to "4.5 inch wall", "9" to "9 inch wall"),
                    t,
                    onSelected = { t = it }
                )
            }
        }

        CyberCard(borderColor = CyberPrimary) {
            GlowText(text = "ESTIMATED BRICKS & MORTAR", fontSize = 11.sp, color = CyberPrimary, modifier = Modifier.padding(bottom = 8.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Modular Bricks Needed:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text("$bricks bricks", color = CyberPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Wet Mortar Volume:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(mortar, color = CyberSecondary, fontFamily = FontFamily.Monospace)
            }
        }
    }
}
