package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.MathParser
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.SmartMeasureViewModel
import com.example.database.CustomFormulaEntity
import androidx.compose.foundation.text.BasicTextField
import kotlin.math.*

@Composable
fun CalculatorView(viewModel: SmartMeasureViewModel) {
    var mode by viewModel.calculatorMode
    val haptic = LocalHapticFeedback.current
    val customFormulas by viewModel.customFormulas.collectAsState()
    val activeCustomFormula by viewModel.activeCustomFormula

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .padding(horizontal = 16.dp)
    ) {
        // Mode Select Horizontal Row Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalculatorMode.values().forEach { cMode ->
                val active = mode == cMode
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
                            viewModel.addHistory("MODE_CHANGE_LOGIC", "Select Mode: ${cMode.name}", "OK")
                            mode = cMode
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cMode.name.uppercase(),
                        color = if (active) CyberPrimary else CyberTextDim,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Quick load scroll row if no custom formula is active
        if (activeCustomFormula == null && customFormulas.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 2.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CUSTOM:",
                    color = CyberOrange.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                customFormulas.forEach { formula ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyberOrange.copy(alpha = 0.12f))
                            .border(1.dp, CyberOrange.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.activeCustomFormula.value = formula
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = formula.title.uppercase(),
                            color = CyberOrange,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Custom Formula Solver Panel (Visible if a formula is selected/active)
        CustomFormulaSolverPanel(viewModel)

        // Toggle Screens based on active mode
        Box(modifier = Modifier.weight(1f)) {
            when (mode) {
                CalculatorMode.Basic -> StandardCalculatorLayout(viewModel, isScientific = false)
                CalculatorMode.Scientific -> StandardCalculatorLayout(viewModel, isScientific = true)
                CalculatorMode.Programmer -> ProgrammerCalculatorLayout(viewModel)
                CalculatorMode.Financial -> FinancialCalculatorLayout(viewModel)
                CalculatorMode.Graphing -> GraphingCalculatorLayout(viewModel)
            }
        }
    }
}

@Composable
fun CustomFormulaSolverPanel(viewModel: SmartMeasureViewModel) {
    val activeFormula by viewModel.activeCustomFormula
    if (activeFormula == null) return

    val haptic = LocalHapticFeedback.current

    // Extract variables
    val variables = remember(activeFormula) {
        activeFormula?.variables?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
    }

    // Keep track of input value for each variable
    val variableInputs = remember(activeFormula) {
        val inputs = mutableStateMapOf<String, String>()
        variables.forEach { inputs[it] = "0.0" }
        inputs
    }

    // LIVE calculation of substituted expression
    val expandedExpressionStr = remember(activeFormula, variableInputs.toMap()) {
        activeFormula?.let { formula ->
            var expr = if (formula.expression.contains('=')) {
                formula.expression.split('=').last().trim()
            } else {
                formula.expression
            }
            val sortedVars = variables.sortedByDescending { it.length }
            for (v in sortedVars) {
                val value = variableInputs[v] ?: "0.0"
                val replacement = if (value.isBlank()) "0.0" else value
                expr = expr.replace("\\b${Regex.escape(v)}\\b".toRegex(), "($replacement)")
            }
            expr
        } ?: ""
    }

    val evaluatedResult = remember(expandedExpressionStr) {
        try {
            val res = MathParser.eval(expandedExpressionStr)
            if (res.isNaN()) "Error"
            else if (res.isInfinite()) "Infinity"
            else {
                val rounded = (res * 1000000.0).roundToLong() / 1000000.0
                if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
            }
        } catch (e: Exception) {
            "Syntax"
        }
    }

    CyberCard(borderColor = CyberOrange, modifier = Modifier.padding(bottom = 12.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CyberBadge(text = "SOLVER ACTIVE", color = CyberOrange)
                    Text(
                        text = activeFormula?.title ?: "",
                        color = CyberText,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 180.dp)
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.activeCustomFormula.value = null
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close solver",
                        tint = CyberTextDim,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Show active mathematics model
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(8.dp)
            ) {
                Column {
                    Text(
                        text = "MODEL: ${activeFormula?.expression ?: ""}",
                        color = CyberOrange,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    if (expandedExpressionStr.isNotBlank() && expandedExpressionStr != activeFormula?.expression) {
                        Text(
                            text = "EXPANDED: $expandedExpressionStr",
                            color = CyberTextDim,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Render inputs for variables
            if (variables.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    variables.forEach { variable ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Var $variable =",
                                color = CyberTextDim,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.width(64.dp)
                            )

                            // Small input field
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x0AFFFFFF))
                                    .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                BasicTextField(
                                    value = variableInputs[variable] ?: "",
                                    onValueChange = { variableInputs[variable] = it },
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        color = CyberText,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if ((variableInputs[variable] ?: "").isEmpty()) {
                                    Text(
                                        text = "0.0",
                                        color = CyberTextDim.copy(alpha = 0.3f),
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "No custom variable arguments registered.",
                    color = CyberTextDim,
                    fontSize = 11.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Calculated result panel + Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "EVALUATION", color = CyberTextDim, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Text(text = evaluatedResult, color = CyberOrange, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (evaluatedResult != "Error" && evaluatedResult != "Syntax") {
                                viewModel.calculatorInput.value = evaluatedResult
                                viewModel.calculatorResult.value = evaluatedResult
                                viewModel.addHistory("CUSTOM_SOLVE", activeFormula?.title ?: "Formula", "$expandedExpressionStr = $evaluatedResult")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberOrange),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("LOAD RESULT", color = Color.Black, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.calculatorInput.value = expandedExpressionStr
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x14FFFFFF)),
                        border = BorderStroke(1.dp, Color(0x22FFFFFF)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("PASTE EXPR", color = CyberText, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
fun StandardCalculatorLayout(viewModel: SmartMeasureViewModel, isScientific: Boolean) {
    val input by viewModel.calculatorInput
    val result by viewModel.calculatorResult
    val lastExpr by viewModel.lastExpression
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Calculator screen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.3f)
                .clip(RoundedCornerShape(12.dp))
                .background(CyberSurface.copy(alpha = 0.7f))
                .border(1.dp, CyberGlassBorder, RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CyberBadge(
                        text = if (isScientific) "SCIE-M3" else "BASE-M3",
                        color = if (isScientific) CyberSecondary else CyberPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(result))
                        }) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy result",
                                tint = CyberPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Text(
                    text = lastExpr,
                    color = CyberTextDim,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = input.ifEmpty { "0" },
                    color = CyberText,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "= $result",
                    color = CyberSecondary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Buttons Layout
        val buttonsList = if (isScientific) {
            listOf(
                listOf("sin", "cos", "tan", "AC", "DEL"),
                listOf("log", "ln", "sqrt", "^", "/"),
                listOf("pi", "7", "8", "9", "*"),
                listOf("e", "4", "5", "6", "-"),
                listOf("!", "1", "2", "3", "+"),
                listOf("(", ")", "0", ".", "=")
            )
        } else {
            listOf(
                listOf("(", ")", "%", "AC", "DEL"),
                listOf("7", "8", "9", "/"),
                listOf("4", "5", "6", "*"),
                listOf("1", "2", "3", "-"),
                listOf("0", ".", "=", "+")
            )
        }

        Column(
            modifier = Modifier
                .weight(2.7f)
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            buttonsList.forEach { row ->
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    row.forEach { btn ->
                        val isOperation = btn in listOf("/", "*", "-", "+", "=", "AC", "DEL", "%")
                        val isScientificUtil = btn in listOf("sin", "cos", "tan", "log", "ln", "sqrt", "^", "pi", "e", "!", "(", ")")
                        val btnColor = when {
                            btn == "=" -> CyberSecondary
                            btn == "AC" || btn == "DEL" -> CyberOrange
                            isScientificUtil -> CyberYellow
                            isOperation -> CyberPrimary
                            else -> CyberText
                        }
                        val bgColor = if (isOperation || isScientificUtil) CyberSurface else CyberSurface.copy(alpha = 0.5f)

                        CyberCalculatorButton(
                            text = btn,
                            onClick = {
                                when (btn) {
                                    "AC", "DEL", "=" -> viewModel.onCalculatorAction(btn)
                                    "pi" -> viewModel.onCalculatorChar("pi")
                                    "e" -> viewModel.onCalculatorChar("e")
                                    "sin", "cos", "tan", "log", "ln", "sqrt" -> viewModel.onCalculatorChar("$btn(")
                                    else -> viewModel.onCalculatorChar(btn)
                                }
                            },
                            color = btnColor,
                            bgColor = bgColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProgrammerCalculatorLayout(viewModel: SmartMeasureViewModel) {
    val programmerInput by viewModel.programmerInput
    val activeSystem by viewModel.activeSystem
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Digital conversion lines card
        CyberCard(borderColor = CyberSecondary, modifier = Modifier.weight(1.3f)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val sysItems = listOf(
                    Triple(SmartMeasureViewModel.NumberSystem.HEX, "HEX -- ", viewModel.progHex.value),
                    Triple(SmartMeasureViewModel.NumberSystem.DEC, "DEC -- ", viewModel.progDec.value),
                    Triple(SmartMeasureViewModel.NumberSystem.OCT, "OCT -- ", viewModel.progOct.value),
                    Triple(SmartMeasureViewModel.NumberSystem.BIN, "BIN -- ", viewModel.progBin.value)
                )

                sysItems.forEach { (sys, label, value) ->
                    val isSelected = activeSystem == sys
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) CyberPrimary.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.activeSystem.value = sys
                            }
                            .padding(vertical = 4.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) CyberPrimary else CyberTextDim,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = value,
                            color = if (isSelected) CyberSecondary else CyberText,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Programmer Keypad Panel
        val programmerKeys = listOf(
            listOf("A", "B", "C", "AC", "DEL"),
            listOf("D", "E", "F", "AND", "OR"),
            listOf("7", "8", "9", "XOR", "NOT"),
            listOf("4", "5", "6", "LSH", "RSH"),
            listOf("1", "2", "3", "0", "1")
        )

        Column(
            modifier = Modifier
                .weight(2.7f)
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            programmerKeys.forEach { row ->
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    row.forEach { key ->
                        // Disable buttons legal checks
                        val isHexAlpha = key in listOf("A", "B", "C", "D", "E", "F")
                        val isNumeric = key in "23456789"
                        val isBin = key in "01"
                        val isOperation = key in listOf("AND", "OR", "XOR", "NOT", "LSH", "RSH", "AC", "DEL")

                        val isEnabled = when (activeSystem) {
                            SmartMeasureViewModel.NumberSystem.BIN -> isBin || isOperation
                            SmartMeasureViewModel.NumberSystem.OCT -> isBin || isNumeric && key != "8" && key != "9" || isOperation
                            SmartMeasureViewModel.NumberSystem.DEC -> isBin || isNumeric || isOperation
                            SmartMeasureViewModel.NumberSystem.HEX -> isHexAlpha || isNumeric || isBin || isOperation
                        }

                        val keyColor = when {
                            key == "AC" || key == "DEL" -> CyberOrange
                            isHexAlpha -> CyberSecondary
                            isOperation -> CyberPrimary
                            else -> CyberSecondary
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.2f)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isEnabled) CyberSurface else CyberSurface.copy(alpha = 0.1f)
                                )
                                .border(
                                    1.dp,
                                    if (isEnabled) keyColor.copy(alpha = 0.4f) else Color.Gray.copy(alpha = 0.05f),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable(enabled = isEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.onProgrammerKey(key)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                color = if (isEnabled) keyColor else Color.Gray.copy(alpha = 0.2f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FinancialCalculatorLayout(viewModel: SmartMeasureViewModel) {
    var financialSubTab by remember { mutableStateOf("EMI") } // Compound, Discount, GST
    val tabs = listOf("EMI", "COMPOUND", "DISCOUNT", "GST")

    Column(modifier = Modifier.fillMaxSize()) {
        // Internal Selector Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEach { tabName ->
                val selected = financialSubTab == tabName
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) CyberSecondary.copy(alpha = 0.2f) else CyberSurface)
                        .border(
                            1.dp,
                            if (selected) CyberSecondary else Color.Transparent,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { financialSubTab = tabName }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tabName,
                        color = if (selected) CyberSecondary else CyberTextDim,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Sub views
        Box(modifier = Modifier.weight(1f)) {
            when (financialSubTab) {
                "EMI" -> EMISubCalculator(viewModel)
                "COMPOUND" -> CompoundCalculator(viewModel)
                "DISCOUNT" -> DiscountCalculator(viewModel)
                "GST" -> GSTSubCalculator(viewModel)
            }
        }
    }
}

@Composable
fun EMISubCalculator(viewModel: SmartMeasureViewModel) {
    var pInput by viewModel.emiLoanAmount
    var rInput by viewModel.emiInterestRate
    var nInput by viewModel.emiTenor
    val (emi, totalInterest, totalPayment) = viewModel.emiCalculated.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CyberTextField(
            value = pInput,
            onValueChange = { pInput = it },
            placeholder = "Loan Principal Amount",
            leadingIcon = Icons.Default.MonetizationOn,
            accentColor = CyberSecondary,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        CyberTextField(
            value = rInput,
            onValueChange = { rInput = it },
            placeholder = "Annual Interest Rate %",
            leadingIcon = Icons.Default.TrendingUp,
            accentColor = CyberSecondary,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        CyberTextField(
            value = nInput,
            onValueChange = { nInput = it },
            placeholder = "Tenor in months",
            leadingIcon = Icons.Default.CalendarMonth,
            accentColor = CyberSecondary,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(10.dp))

        CyberCard(borderColor = CyberSecondary) {
            GlowText(
                text = "EMI CALCULATION RESULT",
                fontSize = 12.sp,
                color = CyberSecondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Monthly EMI:", color = CyberTextDim, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                Text(text = "$$emi", color = CyberSecondary, fontFamily = FontFamily.Monospace, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Total Interest Payable:", color = CyberTextDim, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                Text(text = "$$totalInterest", color = CyberText, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Total Principal + Interest:", color = CyberTextDim, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                Text(text = "$$totalPayment", color = CyberPrimary, fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CompoundCalculator(viewModel: SmartMeasureViewModel) {
    var pInput by viewModel.ciPrincipal
    var rInput by viewModel.ciRate
    var tInput by viewModel.ciTime
    var freq by viewModel.ciFrequency
    val (finalAmount, interestEarned) = viewModel.compoundInterestCalculated.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CyberTextField(
            value = pInput,
            onValueChange = { pInput = it },
            placeholder = "Principal Amount ($)",
            leadingIcon = Icons.Default.AccountBalance,
            accentColor = CyberPrimary,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        CyberTextField(
            value = rInput,
            onValueChange = { rInput = it },
            placeholder = "Annual Rate (%)",
            leadingIcon = Icons.Default.TrendingUp,
            accentColor = CyberPrimary,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        CyberTextField(
            value = tInput,
            onValueChange = { tInput = it },
            placeholder = "Time Period in years",
            leadingIcon = Icons.Default.CalendarToday,
            accentColor = CyberPrimary,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Compounding Interval:", color = CyberText, fontSize = 13.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
            SpinnerContainer(
                listOf("12" to "Monthly", "4" to "Quarterly", "1" to "Annually"),
                freq,
                onSelected = { freq = it }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        CyberCard(borderColor = CyberPrimary) {
            GlowText(
                text = "INTEREST METRICS",
                fontSize = 12.sp,
                color = CyberPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Final Balance:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(text = "$$finalAmount", color = CyberPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Compound Interest Gained:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(text = "$$interestEarned", color = CyberGreen, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

@Composable
fun DiscountCalculator(viewModel: SmartMeasureViewModel) {
    var original by viewModel.originalPrice
    var percent by viewModel.discountPercent
    val (saved, finalValue) = viewModel.discountCalculated.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CyberTextField(
            value = original,
            onValueChange = { original = it },
            placeholder = "Original Price ($)",
            leadingIcon = Icons.Default.PriceChange,
            accentColor = CyberGreen,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        CyberTextField(
            value = percent,
            onValueChange = { percent = it },
            placeholder = "Discount percentage (%)",
            leadingIcon = Icons.Default.Percent,
            accentColor = CyberGreen,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(10.dp))

        CyberCard(borderColor = CyberGreen) {
            GlowText(
                text = "SAVINGS OVERVIEW",
                fontSize = 12.sp,
                color = CyberGreen,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Final Price:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(text = "$$finalValue", color = CyberGreen, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Amount Saved:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(text = "$$saved", color = CyberText, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

@Composable
fun GSTSubCalculator(viewModel: SmartMeasureViewModel) {
    var amount by viewModel.gstAmount
    var rate by viewModel.gstRate
    var inclusive by viewModel.gstInclusive
    val (net, gst, gross) = viewModel.gstCalculated.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CyberTextField(
            value = amount,
            onValueChange = { amount = it },
            placeholder = "Amount ($)",
            leadingIcon = Icons.Default.MonetizationOn,
            accentColor = CyberYellow,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        CyberTextField(
            value = rate,
            onValueChange = { rate = it },
            placeholder = "GST Rate (%)",
            leadingIcon = Icons.Default.Percent,
            accentColor = CyberYellow,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "GST Inclusive",
                color = CyberText,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = inclusive,
                onCheckedChange = { inclusive = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CyberYellow,
                    checkedTrackColor = CyberYellow.copy(alpha = 0.4f)
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        CyberCard(borderColor = CyberYellow) {
            GlowText(
                text = "GST ESTIMATION REPORT",
                fontSize = 12.sp,
                color = CyberYellow,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Net Price (Pre-tax):", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(text = "$$net", color = CyberText, fontFamily = FontFamily.Monospace)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Tax GST Amount:", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(text = "$$gst", color = CyberYellow, fontFamily = FontFamily.Monospace)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Gross Price (Total):", color = CyberTextDim, fontFamily = FontFamily.Monospace)
                Text(text = "$$gross", color = CyberPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun GraphingCalculatorLayout(viewModel: SmartMeasureViewModel) {
    var eq1 by viewModel.eq1String
    var eq2 by viewModel.eq2String
    val xMin by viewModel.graphXMin
    val xMax by viewModel.graphXMax
    val yMin by viewModel.graphYMin
    val yMax by viewModel.graphYMax

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CyberTextField(
            value = eq1,
            onValueChange = { eq1 = it },
            placeholder = "Function 1: f1(x) = sin(x)",
            accentColor = CyberPrimary
        )

        CyberTextField(
            value = eq2,
            onValueChange = { eq2 = it },
            placeholder = "Function 2: f2(x) = cos(x) * 2",
            accentColor = CyberSecondary
        )

        // Live plotting Canvas widget
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
                .border(1.dp, CyberGlassBorder, RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Drawing grid lines and axis safely
                val yDiff = if (yMax != yMin) (yMax - yMin) else 1.0
                val xDiff = if (xMax != xMin) (xMax - xMin) else 1.0
                val rawXAxisY = (yMax / yDiff) * h
                val rawYAxisX = (-xMin / xDiff) * w

                val xAxisY = if (rawXAxisY.isNaN() || rawXAxisY.isInfinite()) h / 2f else rawXAxisY.toFloat()
                val yAxisX = if (rawYAxisX.isNaN() || rawYAxisX.isInfinite()) w / 2f else rawYAxisX.toFloat()

                // Draw standard grid
                val gridLinesCount = 10
                for (i in 1..gridLinesCount) {
                    val lineX = (i.toFloat() / gridLinesCount) * w
                    val lineY = (i.toFloat() / gridLinesCount) * h
                    drawLine(
                        color = Color.DarkGray.copy(alpha = 0.3f),
                        start = Offset(lineX, 0f),
                        end = Offset(lineX, h),
                        strokeWidth = 0.5.dp.toPx()
                    )
                    drawLine(
                        color = Color.DarkGray.copy(alpha = 0.3f),
                        start = Offset(0f, lineY),
                        end = Offset(w, lineY),
                        strokeWidth = 0.5.dp.toPx()
                    )
                }

                // Drawing axis center crosshair
                drawLine(
                    color = CyberPrimary.copy(alpha = 0.5f),
                    start = Offset(0f, xAxisY),
                    end = Offset(w, xAxisY),
                    strokeWidth = 1.5.dp.toPx()
                )
                drawLine(
                    color = CyberPrimary.copy(alpha = 0.5f),
                    start = Offset(yAxisX, 0f),
                    end = Offset(yAxisX, h),
                    strokeWidth = 1.5.dp.toPx()
                )

                // Plot Equations
                fun plotFunction(eq: String, drawColor: Color) {
                    if (eq.isEmpty()) return
                    val path = Path()
                    var isStarted = false

                    // Plot density points
                    val stepsWidthCount = 120
                    for (i in 0..stepsWidthCount) {
                        val screenX = (i.toFloat() / stepsWidthCount) * w
                        val graphX = xMin + (i.toFloat() / stepsWidthCount) * (xMax - xMin)

                        try {
                            val graphY = MathParser.eval(eq, graphX)
                            if (!graphY.isNaN() && !graphY.isInfinite()) {
                                val yStepDiff = if (yMax != yMin) (yMax - yMin) else 1.0
                                val screenY = (1.0f - ((graphY - yMin) / yStepDiff).toFloat()) * h
                                if (screenY in 0f..h) {
                                    if (!isStarted) {
                                        path.moveTo(screenX, screenY)
                                        isStarted = true
                                    } else {
                                        path.lineTo(screenX, screenY)
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            // Syntax error skip point
                        }
                    }
                    drawPath(
                        path = path,
                        color = drawColor,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                plotFunction(eq1, CyberPrimary)
                plotFunction(eq2, CyberSecondary)
            }
        }

        // Zoom controls overlay
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "X: [${String.format("%.1f", xMin)}, ${String.format("%.1f", xMax)}] // Y: [${String.format("%.1f", yMin)}, ${String.format("%.1f", yMax)}]",
                color = CyberTextDim,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.zoomGraph(0.5) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary.copy(alpha = 0.2f))
                ) {
                    Icon(imageVector = Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = CyberPrimary)
                }
                Button(
                    onClick = { viewModel.zoomGraph(2.0) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary.copy(alpha = 0.2f))
                ) {
                    Icon(imageVector = Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = CyberSecondary)
                }
            }
        }
    }
}

@Composable
fun SpinnerContainer(
    options: List<Pair<String, String>>,
    value: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val displaySelected = options.find { it.first == value }?.second ?: "Select"

    Box {
        Text(
            text = "$displaySelected ▾",
            color = CyberSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clickable { expanded = true }
                .border(0.5.dp, CyberSecondary.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(CyberSurface)
        ) {
            options.forEach { (tag, label) ->
                DropdownMenuItem(
                    text = { Text(label, color = CyberText) },
                    onClick = {
                        onSelected(tag)
                        expanded = false
                    }
                )
            }
        }
    }
}
