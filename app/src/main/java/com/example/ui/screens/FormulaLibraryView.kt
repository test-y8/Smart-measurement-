package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.database.CustomFormulaEntity
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberTextField
import com.example.ui.components.GlowText
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SmartMeasureViewModel

data class FormulaItem(
    val category: String, // PHYSICS, CHEMISTRY, ENGINEERING, MATH, CUSTOM
    val title: String,
    val formulaSymbol: String,
    val description: String,
    val explanation: String,
    val customId: Int? = null,
    val variablesList: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaLibraryView(viewModel: SmartMeasureViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("ALL") } // ALL, PHYSICS, CHEMISTRY, ENG, MATH, CUSTOM
    val filterOptions = listOf("ALL", "PHYSICS", "CHEMISTRY", "ENG", "MATH", "CUSTOM")

    var showAddDialog by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    val formulaDataList = remember {
        listOf(
            FormulaItem(
                category = "PHYSICS",
                title = "Newton's Second Law",
                formulaSymbol = "F = m * a",
                description = "Forces acting on an object equal its mass times acceleration.",
                explanation = "F = Force (N), m = mass (kg), a = acceleration (m/s²)",
                variablesList = "m, a"
            ),
            FormulaItem(
                category = "PHYSICS",
                title = "Mass-Energy Equivalence",
                formulaSymbol = "E = m * c^2",
                description = "Einstein's theory of relativity linking mass and energy.",
                explanation = "E = energy (J), m = mass (kg), c = speed of light (3x10⁸ m/s)",
                variablesList = "m"
            ),
            FormulaItem(
                category = "PHYSICS",
                title = "Newton's Law of Gravity",
                formulaSymbol = "F = G * (m1 * m2) / r^2",
                description = "Gravitational attraction model between two localized masses.",
                explanation = "G = gravitational constant (6.674e-11), m1/m2 = masses, r = distance",
                variablesList = "m1, m2, r"
            ),
            FormulaItem(
                category = "CHEMISTRY",
                title = "Ideal Gas Law",
                formulaSymbol = "P * V = n * R * T",
                description = "Equation of state of a hypothetical ideal gas.",
                explanation = "P = pressure, V = volume, n = moles, R = 8.314, T = temp (K)",
                variablesList = "n, T, V"
            ),
            FormulaItem(
                category = "CHEMISTRY",
                title = "Molarity Definition",
                formulaSymbol = "M = n / V",
                description = "Concentration measurement of a solute in solvent solution.",
                explanation = "M = Molarity (mol/L), n = solute quantity (moles), V = liters",
                variablesList = "n, V"
            ),
            FormulaItem(
                category = "CHEMISTRY",
                title = "pH Equation",
                formulaSymbol = "pH = -log(H)",
                description = "Logarithmic metric of hydrogen ion concentration activity.",
                explanation = "pH = acidity scale, H = hydrogen ion molarity",
                variablesList = "H"
            ),
            FormulaItem(
                category = "ENG",
                title = "Ohm's Law",
                formulaSymbol = "V = I * R",
                description = "Voltage electrical current conductor correlation factor.",
                explanation = "V = voltage (V), I = current (A), R = resistance (Ω)",
                variablesList = "I, R"
            ),
            FormulaItem(
                category = "ENG",
                title = "Resonance Frequency",
                formulaSymbol = "f = 1 / (2 * pi * sqrt(L * C))",
                description = "Frequency at which current amplitude is maximized.",
                explanation = "f = frequency (Hz), L = inductance (H), C = capacitance (F)",
                variablesList = "L, C"
            ),
            FormulaItem(
                category = "ENG",
                title = "Mechanical Stress",
                formulaSymbol = "σ = F / A",
                description = "Internal mechanical force concentration acting on unit cross area.",
                explanation = "σ = Stress (Pa), F = force (N), A = Area (m²)",
                variablesList = "F, A"
            ),
            FormulaItem(
                category = "MATH",
                title = "Pythagorean Theorem",
                formulaSymbol = "c = sqrt(a^2 + b^2)",
                description = "Fundamental relation in Euclidean geometry of right triangles.",
                explanation = "a, b = hypotenuse legs, c = hypotenuse diagonal length",
                variablesList = "a, b"
            ),
            FormulaItem(
                category = "MATH",
                title = "Sphere Volume",
                formulaSymbol = "V = (4/3) * pi * r^3",
                description = "Total cumulative geometric internal space enclosed by a sphere boundary.",
                explanation = "V = Volume, r = sphere radius (units)",
                variablesList = "r"
            )
        )
    }

    // Collect Room custom formulas state
    val customFormulasState by viewModel.customFormulas.collectAsState()
    val mappedCustomFormulas = remember(customFormulasState) {
        customFormulasState.map {
            FormulaItem(
                category = "CUSTOM",
                title = it.title,
                formulaSymbol = it.expression,
                description = it.description,
                explanation = "User Variables: ${it.variables}",
                customId = it.id,
                variablesList = it.variables
            )
        }
    }

    val combinedList = remember(formulaDataList, mappedCustomFormulas) {
        formulaDataList + mappedCustomFormulas
    }

    // Filter list
    val filteredList = combinedList.filter { item ->
        val matchesCategory = activeFilter == "ALL" || item.category == activeFilter
        val matchesSearch = item.title.lowercase().contains(searchQuery.lowercase()) ||
                item.formulaSymbol.lowercase().contains(searchQuery.lowercase()) ||
                item.description.lowercase().contains(searchQuery.lowercase())
        matchesCategory && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowText(
                text = "EQUATION COGNITIVE VAULT",
                fontSize = 15.sp,
                color = CyberPrimary
            )
            
            IconButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberGreen.copy(alpha = 0.15f))
                    .size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add custom formula",
                    tint = CyberGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search input
        CyberTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Filter formula symbols (e.g. Einstein)",
            leadingIcon = Icons.Default.Search,
            accentColor = CyberPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Category Row Filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterOptions.forEach { spec ->
                val chosen = activeFilter == spec
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (chosen) CyberPrimary.copy(alpha = 0.22f) else Color(0x06FFFFFF))
                        .border(
                            1.dp,
                            if (chosen) CyberPrimary.copy(alpha = 0.8f) else Color(0x14FFFFFF),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { activeFilter = spec }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = spec,
                        color = if (chosen) CyberPrimary else CyberTextDim,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick creation link button for empty states
        Button(
            onClick = { showAddDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0x0AFFFFFF)),
            border = BorderStroke(1.dp, Color(0x14FFFFFF)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = Icons.Default.AddCircle, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(16.dp))
                Text(
                    text = "INITIALIZE CUSTOM FORMULA",
                    color = CyberText,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // List representation
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (filteredList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "NO COMPATIBLE FORMULAS RETRIEVED",
                            color = CyberTextDim,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            } else {
                items(filteredList) { item ->
                    FormulaCard(
                        item = item,
                        onCopy = {
                            clipboard.setText(AnnotatedString(item.formulaSymbol))
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            viewModel.addHistory("FORMULA_COPY", item.title, "COPIED")
                        },
                        onDelete = item.customId?.let { id ->
                            {
                                viewModel.deleteCustomFormula(id)
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            }
                        },
                        onUseInCalculator = {
                            // Extract custom entity format
                            val formulaEntity = CustomFormulaEntity(
                                id = item.customId ?: 0,
                                title = item.title,
                                expression = item.formulaSymbol,
                                variables = item.variablesList,
                                description = item.description,
                                category = item.category
                            )
                            viewModel.activeCustomFormula.value = formulaEntity
                            viewModel.navigateTo(AppScreen.Calculator)
                        }
                    )
                }
            }
        }
    }

    // Modal Add Custom Formula Dialog
    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var expression by remember { mutableStateOf("") }
        var variables by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    "SAVE COGNITIVE FORMULA",
                    color = CyberPrimary,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Store a customizable formula. Define placeholders which replace values when calculated.",
                        color = CyberTextDim,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )

                    CyberTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = "Title (e.g., Mechanical Power)",
                        leadingIcon = Icons.Default.Label,
                        accentColor = CyberPrimary
                    )

                    CyberTextField(
                        value = expression,
                        onValueChange = { expression = it },
                        placeholder = "Formula (e.g., w / t)",
                        leadingIcon = Icons.Default.Functions,
                        accentColor = CyberPrimary
                    )

                    CyberTextField(
                        value = variables,
                        onValueChange = { variables = it },
                        placeholder = "Variables (comma sep: w, t)",
                        leadingIcon = Icons.Default.Settings,
                        accentColor = CyberPrimary
                    )

                    CyberTextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = "Brief Description",
                        leadingIcon = Icons.Default.Info,
                        accentColor = CyberPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && expression.isNotBlank()) {
                            viewModel.addCustomFormula(
                                title = title,
                                expression = expression,
                                variables = variables,
                                description = description
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary)
                ) {
                    Text("SAVE EQUATION", color = Color.Black, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("CANCEL", color = CyberTextDim, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }
            },
            containerColor = Color(0xFB0F0F14), // Beautiful Dark Glass Panel solid equivalent
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
        )
    }
}

@Composable
fun FormulaCard(
    item: FormulaItem,
    onCopy: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onUseInCalculator: () -> Unit
) {
    val bColor = when (item.category) {
        "PHYSICS" -> CyberPrimary
        "CHEMISTRY" -> CyberSecondary
        "ENG" -> CyberYellow
        "MATH" -> CyberGreen
        "CUSTOM" -> CyberOrange
        else -> CyberPrimary
    }
    val CyberRed = Color(0xFFFF2255)

    CyberCard(borderColor = bColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                CyberBadge(text = item.category, color = bColor)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    color = CyberText,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(bColor.copy(alpha = 0.15f))
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy formula",
                        tint = bColor,
                        modifier = Modifier.size(15.dp)
                    )
                }

                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyberRed.copy(alpha = 0.15f))
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete custom formula",
                            tint = CyberRed,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Large glowing equation representation box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.4f))
                .padding(14.dp)
        ) {
            Text(
                text = item.formulaSymbol,
                color = bColor,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.description,
            color = CyberTextDim,
            fontSize = 12.sp,
            lineHeight = 15.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = bColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = item.explanation,
                    color = CyberTextDim.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            
            Spacer(modifier = Modifier.width(6.dp))

            Button(
                onClick = onUseInCalculator,
                colors = ButtonDefaults.buttonColors(containerColor = bColor.copy(alpha = 0.22f)),
                border = BorderStroke(1.dp, bColor.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Calculate, contentDescription = null, tint = bColor, modifier = Modifier.size(11.dp))
                    Text(
                        text = "CALCULATE",
                        color = bColor,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
