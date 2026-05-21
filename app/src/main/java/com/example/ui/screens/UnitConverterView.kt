package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.SmartMeasureViewModel

data class CategoryItem(
    val cat: SmartMeasureViewModel.UnitCategory,
    val title: String,
    val icon: ImageVector
)

@Composable
fun UnitConverterView(viewModel: SmartMeasureViewModel) {
    var category by viewModel.converterCategory
    var fromUnit by viewModel.unitFrom
    var toUnit by viewModel.unitTo
    var inpStr by viewModel.converterInput
    var precisionDigit by viewModel.precisionDigits
    val resultStr = viewModel.converterResult.value

    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    // Set of options mapping using strongly typed CategoryItem
    val categoryDetails = listOf(
        CategoryItem(SmartMeasureViewModel.UnitCategory.LENGTH, "LENGTH", Icons.Default.Straighten),
        CategoryItem(SmartMeasureViewModel.UnitCategory.WEIGHT, "WEIGHT", Icons.Default.Scale),
        CategoryItem(SmartMeasureViewModel.UnitCategory.TEMPERATURE, "THERMAL", Icons.Default.Thermostat),
        CategoryItem(SmartMeasureViewModel.UnitCategory.AREA, "AREA", Icons.Default.AspectRatio),
        CategoryItem(SmartMeasureViewModel.UnitCategory.VOLUME, "VOLUME", Icons.Default.WaterDrop),
        CategoryItem(SmartMeasureViewModel.UnitCategory.TIME, "TIME", Icons.Default.AccessTime),
        CategoryItem(SmartMeasureViewModel.UnitCategory.SPEED, "SPEED", Icons.Default.Speed),
        CategoryItem(SmartMeasureViewModel.UnitCategory.DATA_STORAGE, "DATA", Icons.Default.Memory),
        CategoryItem(SmartMeasureViewModel.UnitCategory.ENERGY, "ENERGY", Icons.Default.Bolt)
    )

    // Getting options per active category
    val unitOptions = when (category) {
        SmartMeasureViewModel.UnitCategory.LENGTH -> listOf("mm", "cm", "meter", "km", "inch", "foot", "yard", "mile")
        SmartMeasureViewModel.UnitCategory.WEIGHT -> listOf("mg", "g", "kg", "pound", "ounce", "ton")
        SmartMeasureViewModel.UnitCategory.TEMPERATURE -> listOf("Celsius", "Fahrenheit", "Kelvin")
        SmartMeasureViewModel.UnitCategory.AREA -> listOf("square meter", "square foot", "acre", "hectare")
        SmartMeasureViewModel.UnitCategory.VOLUME -> listOf("liter", "milliliter", "gallon")
        SmartMeasureViewModel.UnitCategory.TIME -> listOf("second", "minute", "hour", "day", "week", "month", "year")
        SmartMeasureViewModel.UnitCategory.SPEED -> listOf("m/s", "km/h", "mph")
        SmartMeasureViewModel.UnitCategory.DATA_STORAGE -> listOf("bit", "byte", "KB", "MB", "GB", "TB")
        SmartMeasureViewModel.UnitCategory.ENERGY -> listOf("joule", "calorie", "watt-hour")
    }

    // Dynamic verification trigger to prevent dropdown errors when switching category
    LaunchedEffect(category) {
        if (fromUnit !in unitOptions) {
            fromUnit = unitOptions.first()
        }
        if (toUnit !in unitOptions) {
            toUnit = if (unitOptions.size > 1) unitOptions[1] else unitOptions.first()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Horizontal categories list
        GlowText(
            text = "SELECT CATEGORY",
            fontSize = 14.sp,
            color = CyberPrimary,
            modifier = Modifier.padding(top = 8.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categoryDetails) { item ->
                val active = category == item.cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) CyberPrimary.copy(alpha = 0.22f) else Color(0x06FFFFFF))
                        .border(
                            1.dp,
                            if (active) CyberPrimary.copy(alpha = 0.8f) else Color(0x14FFFFFF),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            viewModel.addHistory("UNIT_CONVERSION_LOGIC", "Select Category: ${item.cat.name}", "OK")
                            category = item.cat
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (active) CyberPrimary else CyberTextDim,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = item.title,
                            color = if (active) CyberPrimary else CyberTextDim,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = CyberGlassBorder.copy(alpha = 0.2f), thickness = 1.dp)

        // INPUT SECTION BLOCK
        CyberCard(borderColor = CyberSecondary) {
            GlowText(
                text = "UNIT INPUT CONVERTER",
                fontSize = 12.sp,
                color = CyberSecondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            CyberTextField(
                value = inpStr,
                onValueChange = { inpStr = it },
                placeholder = "Enter amount value",
                leadingIcon = Icons.Default.Numbers,
                accentColor = CyberSecondary,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // From / Swap / To Row Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // From dropdown wrapper
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "FROM", color = CyberTextDim, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(4.dp))
                    UnitChooser(unitOptions, fromUnit, onChoose = { fromUnit = it })
                }

                // Swap action button
                IconButton(
                    onClick = {
                        viewModel.swapConverterUnits()
                    },
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberSecondary.copy(alpha = 0.15f))
                        .border(1.dp, CyberSecondary.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Swap Units",
                        tint = CyberSecondary
                    )
                }

                // To dropdown wrapper
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(text = "TO", color = CyberTextDim, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(4.dp))
                    UnitChooser(unitOptions, toUnit, onChoose = { toUnit = it })
                }
            }
        }

        // OUTPUT CONVERSION RESULT DISPLAY CARD
        CyberCard(borderColor = CyberPrimary) {
            GlowText(
                text = "HOLOGRAPHIC CONVERSION READOUT",
                color = CyberPrimary,
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$inpStr $fromUnit",
                        color = CyberTextDim,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$resultStr $toUnit",
                        color = CyberPrimary,
                        fontSize = 24.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = {
                        val transmission = "$inpStr $fromUnit = $resultStr $toUnit"
                        clipboard.setText(AnnotatedString(transmission))
                        viewModel.addHistory("UNIT_CONVERT", "$inpStr $fromUnit", "$resultStr $toUnit")
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberPrimary.copy(alpha = 0.15f))
                        .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy Reading", tint = CyberPrimary)
                }
            }
        }

        // PRECISION BAR SETTINGS
        CyberCard(borderColor = CyberYellow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "PRECISION FRACTIONS", color = CyberText, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text(text = "Adjust standard digital decimal fraction metrics", color = CyberTextDim, fontSize = 10.sp)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { if (precisionDigit > 0) precisionDigit-- },
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(CyberYellow.copy(alpha = 0.15f))
                    ) {
                        Text(text = "-", color = CyberYellow, fontSize = 14.sp)
                    }

                    Text(text = "$precisionDigit s.f.", color = CyberYellow, fontSize = 13.sp, fontFamily = FontFamily.Monospace)

                    IconButton(
                        onClick = { if (precisionDigit < 12) precisionDigit++ },
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(CyberYellow.copy(alpha = 0.15f))
                    ) {
                        Text(text = "+", color = CyberYellow, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun UnitChooser(
    options: List<String>,
    selected: String,
    onChoose: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(CyberSurface)
                .border(0.5.dp, CyberTextDim.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selected,
                color = CyberText,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = CyberSecondary,
                modifier = Modifier.size(16.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(CyberSurface)
                .border(0.5.dp, CyberGlassBorder, RoundedCornerShape(4.dp))
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = item,
                            color = if (item == selected) CyberSecondary else CyberText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    },
                    onClick = {
                        onChoose(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
