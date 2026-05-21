package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.AppDatabase
import com.example.database.HistoryEntity
import com.example.database.HistoryRepository
import com.example.database.CustomFormulaEntity
import com.example.database.CustomFormulaRepository
import com.example.util.MathParser
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.*

enum class AppScreen {
    Splash,
    Home,
    Calculator,
    Converter,
    MeasureTools,
    FormulaLibrary,
    Settings
}

enum class CalculatorMode {
    Basic,
    Scientific,
    Programmer,
    Financial,
    Graphing
}

class SmartMeasureViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = HistoryRepository(db.historyDao())
    private val customFormulaRepository = CustomFormulaRepository(db.customFormulaDao())

    // --- Navigation State ---
    private val _currentScreen = MutableStateFlow(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    // --- Custom Formulas State ---
    val customFormulas: StateFlow<List<CustomFormulaEntity>> = customFormulaRepository.allCustomFormulas
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addCustomFormula(title: String, expression: String, variables: String, description: String, category: String = "CUSTOM") {
        viewModelScope.launch {
            customFormulaRepository.insert(
                CustomFormulaEntity(
                    title = title,
                    expression = expression,
                    variables = variables,
                    description = description,
                    category = category
                )
            )
            addHistory("FORMULA_STORE", title, "CREATED")
        }
    }

    fun deleteCustomFormula(id: Int) {
        viewModelScope.launch {
            customFormulaRepository.deleteById(id)
        }
    }

    fun clearAllCustomFormulas() {
        viewModelScope.launch {
            customFormulaRepository.clearAll()
        }
    }

    fun evaluateCustomFormula(expression: String, variableValues: Map<String, String>): Double {
        var expandedExpr = expression
        val sortedVars = variableValues.keys.sortedByDescending { it.length }
        for (variable in sortedVars) {
            val value = variableValues[variable]?.trim() ?: "0.0"
            val safeValue = "($value)"
            val regex = "\\b${Regex.escape(variable)}\\b".toRegex()
            expandedExpr = expandedExpr.replace(regex, safeValue)
        }
        return MathParser.eval(expandedExpr)
    }

    // --- Offline History State ---
    val calculationHistory: StateFlow<List<HistoryEntity>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addHistory(type: String, expr: String, res: String) {
        viewModelScope.launch {
            repository.insert(HistoryEntity(calculatorType = type, expression = expr, result = res))
        }
    }

    fun deleteHistoryId(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    // --- Active Custom Formula calculation ---
    val activeCustomFormula = mutableStateOf<CustomFormulaEntity?>(null)

    // --- General Calculator State ---
    val calculatorMode = mutableStateOf(CalculatorMode.Basic)
    val calculatorInput = mutableStateOf("")
    val calculatorResult = mutableStateOf("0")
    val lastExpression = mutableStateOf("")

    fun onCalculatorChar(char: String) {
        if (calculatorInput.value == "Error") {
            calculatorInput.value = ""
        }
        calculatorInput.value += char
    }

    fun onCalculatorAction(action: String) {
        when (action) {
            "AC" -> {
                calculatorInput.value = ""
                calculatorResult.value = "0"
            }
            "DEL" -> {
                val cur = calculatorInput.value
                if (cur.isNotEmpty() && cur != "Error") {
                    calculatorInput.value = cur.dropLast(1)
                }
            }
            "=" -> {
                val token = calculatorInput.value
                if (token.isNotEmpty()) {
                    try {
                        val parsed = MathParser.eval(token)
                        val formatted = if (parsed.isNaN()) {
                            "Error"
                        } else if (parsed.isInfinite()) {
                            "Infinity"
                        } else {
                            val rounded = (parsed * 100000000.0).roundToLong() / 100000000.0
                            if (rounded % 1.0 == 0.0) {
                                rounded.toLong().toString()
                            } else {
                                rounded.toString()
                            }
                        }
                        calculatorResult.value = formatted
                        lastExpression.value = token
                        addHistory(calculatorMode.value.name, token, formatted)
                    } catch (e: Exception) {
                        calculatorResult.value = "Error"
                    }
                }
            }
        }
    }

    // --- Programmer Calculator Mode ---
    enum class NumberSystem { BIN, OCT, DEC, HEX }
    val activeSystem = mutableStateOf(NumberSystem.DEC)
    val programmerInput = mutableStateOf("0")
    
    val progHex = derivedStateOf { toHex(programmerInput.value) }
    val progDec = derivedStateOf { toDec(programmerInput.value) }
    val progOct = derivedStateOf { toOct(programmerInput.value) }
    val progBin = derivedStateOf { toBin(programmerInput.value) }

    private fun getCurrentDecValue(): Long {
        return try {
            when (activeSystem.value) {
                NumberSystem.BIN -> programmerInput.value.toLong(2)
                NumberSystem.OCT -> programmerInput.value.toLong(8)
                NumberSystem.DEC -> programmerInput.value.toLong(10)
                NumberSystem.HEX -> programmerInput.value.toLong(16)
                else -> 0L
            }
        } catch (e: Exception) {
            0L
        }
    }

    fun onProgrammerKey(key: String) {
        val cur = programmerInput.value
        when (key) {
            "AC" -> programmerInput.value = "0"
            "DEL" -> {
                if (cur.length > 1) programmerInput.value = cur.dropLast(1)
                else programmerInput.value = "0"
            }
            "AND", "OR", "XOR", "NOT", "LSH", "RSH" -> {
                val decValue = getCurrentDecValue()
                val resultVal = when (key) {
                    "NOT" -> decValue.inv()
                    else -> decValue
                }
                updateProgrammerValue(resultVal)
            }
            else -> {
                val allowed = when (activeSystem.value) {
                    NumberSystem.BIN -> key in "01"
                    NumberSystem.OCT -> key in "01234567"
                    NumberSystem.DEC -> key in "0123456789"
                    NumberSystem.HEX -> key in "0123456789ABCDEF"
                    else -> false
                }
                if (allowed) {
                    if (cur == "0") programmerInput.value = key
                    else programmerInput.value = cur + key
                }
            }
        }
    }

    private fun updateProgrammerValue(decVal: Long) {
        programmerInput.value = when (activeSystem.value) {
            NumberSystem.BIN -> java.lang.Long.toBinaryString(decVal).uppercase()
            NumberSystem.OCT -> java.lang.Long.toOctalString(decVal).uppercase()
            NumberSystem.DEC -> decVal.toString()
            NumberSystem.HEX -> java.lang.Long.toHexString(decVal).uppercase()
            else -> decVal.toString()
        }
    }

    private fun toHex(str: String): String {
        return try {
            val dec = when (activeSystem.value) {
                NumberSystem.BIN -> str.toLong(2)
                NumberSystem.OCT -> str.toLong(8)
                NumberSystem.DEC -> str.toLong(10)
                NumberSystem.HEX -> str.toLong(16)
                else -> 0L
            }
            java.lang.Long.toHexString(dec).uppercase()
        } catch (e: Exception) { "0" }
    }

    private fun toDec(str: String): String {
        return try {
            when (activeSystem.value) {
                NumberSystem.BIN -> str.toLong(2).toString()
                NumberSystem.OCT -> str.toLong(8).toString()
                NumberSystem.DEC -> str.toLong(10).toString()
                NumberSystem.HEX -> str.toLong(16).toString()
                else -> "0"
            }
        } catch (e: Exception) { "0" }
    }

    private fun toOct(str: String): String {
        return try {
            val dec = when (activeSystem.value) {
                NumberSystem.BIN -> str.toLong(2)
                NumberSystem.OCT -> str.toLong(8)
                NumberSystem.DEC -> str.toLong(10)
                NumberSystem.HEX -> str.toLong(16)
                else -> 0L
            }
            java.lang.Long.toOctalString(dec).uppercase()
        } catch (e: Exception) { "0" }
    }

    private fun toBin(str: String): String {
        return try {
            val dec = when (activeSystem.value) {
                NumberSystem.BIN -> str.toLong(2)
                NumberSystem.OCT -> str.toLong(8)
                NumberSystem.DEC -> str.toLong(10)
                NumberSystem.HEX -> str.toLong(16)
                else -> 0L
            }
            java.lang.Long.toBinaryString(dec).uppercase()
        } catch (e: Exception) { "0" }
    }

    // --- Financial Calculator State ---
    val emiLoanAmount = mutableStateOf("100000")
    val emiInterestRate = mutableStateOf("12")
    val emiTenor = mutableStateOf("12") // months
    val ciPrincipal = mutableStateOf("10000")
    val ciRate = mutableStateOf("8")
    val ciTime = mutableStateOf("5") // years
    val ciFrequency = mutableStateOf("12") // compounding freq
    val originalPrice = mutableStateOf("1000")
    val discountPercent = mutableStateOf("15")
    val gstAmount = mutableStateOf("1000")
    val gstRate = mutableStateOf("18")
    val gstInclusive = mutableStateOf(false)

    val emiCalculated = derivedStateOf {
        val p = emiLoanAmount.value.toDoubleOrNull() ?: 0.0
        val rAnnual = emiInterestRate.value.toDoubleOrNull() ?: 0.0
        val n = emiTenor.value.toDoubleOrNull() ?: 0.0
        if (p > 0 && rAnnual > 0 && n > 0) {
            val r = (rAnnual / 12) / 100
            val emi = p * r * (1 + r).pow(n) / ((1 + r).pow(n) - 1)
            val totalPayment = emi * n
            val totalInterest = totalPayment - p
            Triple(roundToDec(emi), roundToDec(totalInterest), roundToDec(totalPayment))
        } else {
            Triple(0.0, 0.0, 0.0)
        }
    }

    val compoundInterestCalculated = derivedStateOf {
        val p = ciPrincipal.value.toDoubleOrNull() ?: 0.0
        val r = (ciRate.value.toDoubleOrNull() ?: 0.0) / 100
        val t = ciTime.value.toDoubleOrNull() ?: 0.0
        val n = ciFrequency.value.toDoubleOrNull() ?: 12.0
        if (p > 0 && r > 0 && t > 0) {
            val amount = p * (1 + r / n).pow(n * t)
            val interest = amount - p
            Pair(roundToDec(amount), roundToDec(interest))
        } else {
            Pair(0.0, 0.0)
        }
    }

    val discountCalculated = derivedStateOf {
        val op = originalPrice.value.toDoubleOrNull() ?: 0.0
        val dp = discountPercent.value.toDoubleOrNull() ?: 0.0
        if (op > 0 && dp >= 0) {
            val saved = op * (dp / 100)
            val finalPrice = op - saved
            Pair(roundToDec(saved), roundToDec(finalPrice))
        } else {
            Pair(0.0, 0.0)
        }
    }

    val gstCalculated = derivedStateOf {
        val amt = gstAmount.value.toDoubleOrNull() ?: 0.0
        val rate = gstRate.value.toDoubleOrNull() ?: 0.0
        if (amt > 0 && rate >= 0) {
            if (gstInclusive.value) {
                val netPrice = amt / (1 + rate / 100)
                val gst = amt - netPrice
                Triple(roundToDec(netPrice), roundToDec(gst), roundToDec(amt))
            } else {
                val gst = amt * (rate / 100)
                val gross = amt + gst
                Triple(roundToDec(amt), roundToDec(gst), roundToDec(gross))
            }
        } else {
            Triple(0.0, 0.0, 0.0)
        }
    }

    private fun roundToDec(v: Double) = (v * 100.0).roundToLong() / 100.0

    // --- Graphing Calculator State ---
    val eq1String = mutableStateOf("sin(x)")
    val eq2String = mutableStateOf("cos(x)")
    val graphXMin = mutableStateOf(-10.0)
    val graphXMax = mutableStateOf(10.0)
    val graphYMin = mutableStateOf(-5.0)
    val graphYMax = mutableStateOf(5.0)

    fun zoomGraph(factor: Double) {
        val xMid = (graphXMin.value + graphXMax.value) / 2
        val yMid = (graphYMin.value + graphYMax.value) / 2
        var xHalf = (graphXMax.value - graphXMin.value) * factor / 2
        var yHalf = (graphYMax.value - graphYMin.value) * factor / 2

        if (xHalf < 0.001) xHalf = 0.001
        if (yHalf < 0.001) yHalf = 0.001

        graphXMin.value = xMid - xHalf
        graphXMax.value = xMid + xHalf
        graphYMin.value = yMid - yHalf
        graphYMax.value = yMid + yHalf
    }

    // --- Unit Converter State ---
    enum class UnitCategory {
        LENGTH, WEIGHT, TEMPERATURE, AREA, VOLUME, TIME, SPEED, DATA_STORAGE, ENERGY
    }
    val converterCategory = mutableStateOf(UnitCategory.LENGTH)
    val unitFrom = mutableStateOf("meter")
    val unitTo = mutableStateOf("foot")
    val converterInput = mutableStateOf("1.0")
    val precisionDigits = mutableStateOf(4)

    val converterResult = derivedStateOf {
        performConversion()
    }

    fun swapConverterUnits() {
        val temp = unitFrom.value
        unitFrom.value = unitTo.value
        unitTo.value = temp
    }

    private fun performConversion(): String {
        val input = converterInput.value.toDoubleOrNull() ?: return "0"
        val cat = converterCategory.value
        val from = unitFrom.value
        val to = unitTo.value

        var baseVal = 0.0
        var finalVal = 0.0

        when (cat) {
            UnitCategory.LENGTH -> {
                val fromMult = when (from) {
                    "mm" -> 0.001
                    "cm" -> 0.01
                    "meter" -> 1.0
                    "km" -> 1000.0
                    "inch" -> 0.0254
                    "foot" -> 0.3048
                    "yard" -> 0.9144
                    "mile" -> 1609.344
                    else -> 1.0
                }
                val toMult = when (to) {
                    "mm" -> 0.001
                    "cm" -> 0.01
                    "meter" -> 1.0
                    "km" -> 1000.0
                    "inch" -> 0.0254
                    "foot" -> 0.3048
                    "yard" -> 0.9144
                    "mile" -> 1609.344
                    else -> 1.0
                }
                baseVal = input * fromMult
                finalVal = baseVal / toMult
            }
            UnitCategory.WEIGHT -> {
                val fromMult = when (from) {
                    "mg" -> 0.001
                    "g" -> 1.0
                    "kg" -> 1000.0
                    "pound" -> 453.59237
                    "ounce" -> 28.349523
                    "ton" -> 1000000.0
                    else -> 1.0
                }
                val toMult = when (to) {
                    "mg" -> 0.001
                    "g" -> 1.0
                    "kg" -> 1000.0
                    "pound" -> 453.59237
                    "ounce" -> 28.349523
                    "ton" -> 1000000.0
                    else -> 1.0
                }
                baseVal = input * fromMult
                finalVal = baseVal / toMult
            }
            UnitCategory.TEMPERATURE -> {
                val c = when (from) {
                    "Celsius" -> input
                    "Fahrenheit" -> (input - 32) * 5/9
                    "Kelvin" -> input - 273.15
                    else -> input
                }
                finalVal = when (to) {
                    "Celsius" -> c
                    "Fahrenheit" -> c * 9/5 + 32
                    "Kelvin" -> c + 273.15
                    else -> c
                }
            }
            UnitCategory.AREA -> {
                val fromMult = when (from) {
                    "square meter" -> 1.0
                    "square foot" -> 0.09290304
                    "acre" -> 4046.8564
                    "hectare" -> 10000.0
                    else -> 1.0
                }
                val toMult = when (to) {
                    "square meter" -> 1.0
                    "square foot" -> 0.09290304
                    "acre" -> 4046.8564
                    "hectare" -> 10000.0
                    else -> 1.0
                }
                baseVal = input * fromMult
                finalVal = baseVal / toMult
            }
            UnitCategory.VOLUME -> {
                val fromMult = when (from) {
                    "liter" -> 1.0
                    "milliliter" -> 0.001
                    "gallon" -> 3.78541178
                    else -> 1.0
                }
                val toMult = when (to) {
                    "liter" -> 1.0
                    "milliliter" -> 0.001
                    "gallon" -> 3.78541178
                    else -> 1.0
                }
                baseVal = input * fromMult
                finalVal = baseVal / toMult
            }
            UnitCategory.TIME -> {
                val fromMult = when (from) {
                    "second" -> 1.0
                    "minute" -> 60.0
                    "hour" -> 3600.0
                    "day" -> 86400.0
                    "week" -> 604800.0
                    "month" -> 2629746.0
                    "year" -> 31556926.0
                    else -> 1.0
                }
                val toMult = when (to) {
                    "second" -> 1.0
                    "minute" -> 60.0
                    "hour" -> 3600.0
                    "day" -> 86400.0
                    "week" -> 604800.0
                    "month" -> 2629746.0
                    "year" -> 31556926.0
                    else -> 1.0
                }
                baseVal = input * fromMult
                finalVal = baseVal / toMult
            }
            UnitCategory.SPEED -> {
                val fromMult = when (from) {
                    "m/s" -> 1.0
                    "km/h" -> 0.27777778
                    "mph" -> 0.44704
                    else -> 1.0
                }
                val toMult = when (to) {
                    "m/s" -> 1.0
                    "km/h" -> 0.27777778
                    "mph" -> 0.44704
                    else -> 1.0
                }
                baseVal = input * fromMult
                finalVal = baseVal / toMult
            }
            UnitCategory.DATA_STORAGE -> {
                val fromMult = when (from) {
                    "bit" -> 1.0
                    "byte" -> 8.0
                    "KB" -> 8000.0
                    "MB" -> 8000000.0
                    "GB" -> 8000000000.0
                    "TB" -> 8000000000000.0
                    else -> 1.0
                }
                val toMult = when (to) {
                    "bit" -> 1.0
                    "byte" -> 8.0
                    "KB" -> 8000.0
                    "MB" -> 8000000.0
                    "GB" -> 8000000000.0
                    "TB" -> 8000000000000.0
                    else -> 1.0
                }
                baseVal = input * fromMult
                finalVal = baseVal / toMult
            }
            UnitCategory.ENERGY -> {
                val fromMult = when (from) {
                    "joule" -> 1.0
                    "calorie" -> 4.184
                    "watt-hour" -> 3600.0
                    else -> 1.0
                }
                val toMult = when (to) {
                    "joule" -> 1.0
                    "calorie" -> 4.184
                    "watt-hour" -> 3600.0
                    else -> 1.0
                }
                baseVal = input * fromMult
                finalVal = baseVal / toMult
            }
        }

        return String.format("%.${precisionDigits.value}f", finalVal)
    }

    // --- Measurement Tools State ---
    val rulerUnitIsInches = mutableStateOf(false)
    val rulerCalibrationPpi = mutableStateOf(160.0)

    // BMI Calculator
    val bmiHeightCm = mutableStateOf(170.0)
    val bmiWeightKg = mutableStateOf(70.0)
    val calculatedBmi = derivedStateOf {
        val h = bmiHeightCm.value / 100.0
        val w = bmiWeightKg.value
        if (h > 0) {
            val bmiVal = w / (h * h)
            val category = when {
                bmiVal < 18.5 -> "Underweight"
                bmiVal < 25.0 -> "Healthy Range"
                bmiVal < 30.0 -> "Overweight"
                else -> "Obese"
            }
            Pair(roundToDec(bmiVal), category)
        } else {
            Pair(0.0, "N/A")
        }
    }

    // Age Calculator
    val birthDateString = mutableStateOf("2000-01-01")
    val calculatedAge = derivedStateOf {
        val parts = birthDateString.value.split("-")
        if (parts.size == 3) {
            val dobYear = parts[0].toIntOrNull() ?: 2000
            val dobMonth = parts[1].toIntOrNull() ?: 1
            val dobDay = parts[2].toIntOrNull() ?: 1

            val currentYear = 2026
            val currentMonth = 5
            val currentDay = 21

            var years = currentYear - dobYear
            var months = currentMonth - dobMonth
            var days = currentDay - dobDay

            if (days < 0) {
                months -= 1
                days += 30
            }
            if (months < 0) {
                years -= 1
                months += 12
            }

            val nextBirthdayMonths = 12 - (months)
            Triple("$years years, $months months, $days days", " DOB verified", nextBirthdayMonths)
        } else {
            Triple("---", "N/A", 0)
        }
    }

    // Screen Size PPI Calculator
    val ppiWidthPixels = mutableStateOf("1080")
    val ppiHeightPixels = mutableStateOf("2400")
    val ppiDiagonalInches = mutableStateOf("6.1")
    val calculatedPpiValue = derivedStateOf {
        val w = ppiWidthPixels.value.toDoubleOrNull() ?: 0.0
        val h = ppiHeightPixels.value.toDoubleOrNull() ?: 0.0
        val d = ppiDiagonalInches.value.toDoubleOrNull() ?: 0.0
        if (w > 0 && h > 0 && d > 0) {
            val diagPixels = sqrt(w*w + h*h)
            val ppi = diagPixels / d
            val widthInches = w / ppi
            val heightInches = h / ppi
            val ratio = gcd(w.toInt(), h.toInt())
            val ratioStr = if (ratio > 0) {
                "${w.toInt() / ratio}:${h.toInt() / ratio}"
            } else {
                "N/A"
            }
            Quadruple(
                roundToDec(ppi),
                "${roundToDec(widthInches)} in (${roundToDec(widthInches * 2.54)} cm)",
                "${roundToDec(heightInches)} in (${roundToDec(heightInches * 2.54)} cm)",
                ratioStr
            )
        } else {
            Quadruple(0.0, "N/A", "N/A", "N/A")
        }
    }

    private fun gcd(a: Int, b: Int): Int {
        return if (b == 0) a else gcd(b, a % b)
    }

    data class Quadruple<out A, out B, out C, out D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    // Distance Coordinate Calculator
    val coordX1 = mutableStateOf("0")
    val coordY1 = mutableStateOf("0")
    val coordX2 = mutableStateOf("3")
    val coordY2 = mutableStateOf("4")
    val coordDistance = derivedStateOf {
        val x1 = coordX1.value.toDoubleOrNull() ?: 0.0
        val y1 = coordY1.value.toDoubleOrNull() ?: 0.0
        val x2 = coordX2.value.toDoubleOrNull() ?: 0.0
        val y2 = coordY2.value.toDoubleOrNull() ?: 0.0
        roundToDec(sqrt((x2 - x1).pow(2) + (y2 - y1).pow(2)))
    }

    // Geometry Form Calculator
    val geoShapeSelected = mutableStateOf("Sphere")
    val geoParam1 = mutableStateOf("5")
    val geoParam2 = mutableStateOf("10")
    val geoParam3 = mutableStateOf("5")
    val geoResult = derivedStateOf {
        val p1 = geoParam1.value.toDoubleOrNull() ?: 0.0
        val p2 = geoParam2.value.toDoubleOrNull() ?: 0.0
        val p3 = geoParam3.value.toDoubleOrNull() ?: 0.0
        when (geoShapeSelected.value) {
            "Sphere" -> {
                val vol = (4.0/3.0) * PI * p1.pow(3)
                val area = 4.0 * PI * p1.pow(2)
                Pair(roundToDec(area), roundToDec(vol))
            }
            "Cone" -> {
                val slantHeight = sqrt(p1*p1 + p2*p2)
                val area = PI * p1 * (p1 + slantHeight)
                val vol = (1.0/3.0) * PI * p1.pow(2) * p2
                Pair(roundToDec(area), roundToDec(vol))
            }
            "Cylinder" -> {
                val area = 2.0 * PI * p1 * (p1 + p2)
                val vol = PI * p1.pow(2) * p2
                Pair(roundToDec(area), roundToDec(vol))
            }
            "Box" -> {
                val area = 2.0 * (p1*p2 + p2*p3 + p1*p3)
                val vol = p1 * p2 * p3
                Pair(roundToDec(area), roundToDec(vol))
            }
            else -> Pair(0.0, 0.0)
        }
    }

    // Construction Wall Calculator
    val wallLengthFt = mutableStateOf("10")
    val wallHeightFt = mutableStateOf("10")
    val wallThicknessIn = mutableStateOf("9")
    val calculatedBricksAndMortar = derivedStateOf {
        val length = wallLengthFt.value.toDoubleOrNull() ?: 0.0
        val height = wallHeightFt.value.toDoubleOrNull() ?: 0.0
        val thickness = wallThicknessIn.value.toDoubleOrNull() ?: 9.0
        if (length > 0 && height > 0) {
            val volumeCuFt = length * height * (thickness / 12)
            val bricks = (volumeCuFt * 13.5).roundToInt()
            val mortarCuFt = roundToDec(volumeCuFt * 0.3)
            val cementBags = roundToDec(mortarCuFt * 0.25)
            Pair(bricks, "$mortarCuFt cu.ft ($cementBags cement bags approx.)")
        } else {
            Pair(0, "N/A")
        }
    }
}
