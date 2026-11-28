package com.tengwear.calculator.logic

import kotlin.math.abs

data class ChemistryCalcResult(
    val error: String? = null,
    val molarMass: Double? = null,      // g/mol
    val mass: Double? = null,           // g
    val moles: Double? = null,          // mol
    val volume: Double? = null,         // L
    val concentration: Double? = null,  // mol/L
    val steps: List<String> = emptyList()
)

object ChemistryCalcSolver {

    private val ATOMIC_MASS: Map<String, Double> = mapOf(
        "H" to 1.008,  "He" to 4.003, "Li" to 6.94,  "Be" to 9.012,
        "B" to 10.81,  "C" to 12.011, "N" to 14.007, "O" to 15.999,
        "F" to 18.998, "Ne" to 20.180,"Na" to 22.990,"Mg" to 24.305,
        "Al" to 26.982,"Si" to 28.085,"P" to 30.974, "S" to 32.06,
        "Cl" to 35.45, "Ar" to 39.948,"K" to 39.098, "Ca" to 40.078,
        "Mn" to 54.938,"Fe" to 55.845,"Ni" to 58.693,"Cu" to 63.546,
        "Zn" to 65.38, "Br" to 79.904,"Ag" to 107.868,"I" to 126.904,
        "Ba" to 137.327,"Au" to 196.967,"Hg" to 200.592,"Pb" to 207.2
    )

    fun molarMassOf(formula: String): Double? {
        val s = formula.trim()
        if (s.isEmpty()) return null
        var i = 0
        var total = 0.0
        while (i < s.length) {
            if (!s[i].isUpperCase()) return null
            val start = i
            i++
            while (i < s.length && s[i].isLowerCase()) i++
            val symbol = s.substring(start, i)
            val atomMass = ATOMIC_MASS[symbol] ?: return null
            val numStart = i
            while (i < s.length && s[i].isDigit()) i++
            val count = if (i > numStart) s.substring(numStart, i).toIntOrNull() ?: return null else 1
            if (count <= 0) return null
            total += atomMass * count
        }
        return if (total > 0) total else null
    }

    fun solveMolarMass(formula: String): ChemistryCalcResult {
        if (formula.isBlank()) return ChemistryCalcResult(error = "请输入化学式")
        val m = molarMassOf(formula)
            ?: return ChemistryCalcResult(error = "无法解析化学式「$formula」")
        return ChemistryCalcResult(
            molarMass = m,
            steps = listOf("化学式：$formula", "M = ${formatNum(m)} g/mol")
        )
    }

    fun solveConcentration(formula: String, massStr: String, volumeStr: String): ChemistryCalcResult {
        val m = molarMassOf(formula)
            ?: return ChemistryCalcResult(error = "无法解析化学式「$formula」")
        val mass = massStr.trim().toDoubleOrNull()
            ?: return ChemistryCalcResult(error = "质量无效")
        val volume = volumeStr.trim().toDoubleOrNull()
            ?: return ChemistryCalcResult(error = "体积无效")
        if (volume <= 0.0) return ChemistryCalcResult(error = "体积需 > 0")
        val n = mass / m
        val c = n / volume
        return ChemistryCalcResult(
            molarMass = m, mass = mass, moles = n,
            volume = volume, concentration = c,
            steps = listOf(
                "M($formula) = ${formatNum(m)} g/mol",
                "n = m/M = ${formatNum(mass)} / ${formatNum(m)} = ${formatNum(n)} mol",
                "c = n/V = ${formatNum(n)} / ${formatNum(volume)} = ${formatNum(c)} mol/L"
            )
        )
    }

    fun solveVolume(formula: String, massStr: String, concStr: String): ChemistryCalcResult {
        val m = molarMassOf(formula)
            ?: return ChemistryCalcResult(error = "无法解析化学式「$formula」")
        val mass = massStr.trim().toDoubleOrNull()
            ?: return ChemistryCalcResult(error = "质量无效")
        val c = concStr.trim().toDoubleOrNull()
            ?: return ChemistryCalcResult(error = "浓度无效")
        if (c <= 0.0) return ChemistryCalcResult(error = "浓度需 > 0")
        val n = mass / m
        val v = n / c
        return ChemistryCalcResult(
            molarMass = m, mass = mass, moles = n,
            volume = v, concentration = c,
            steps = listOf(
                "M($formula) = ${formatNum(m)} g/mol",
                "n = m/M = ${formatNum(mass)} / ${formatNum(m)} = ${formatNum(n)} mol",
                "V = n/c = ${formatNum(n)} / ${formatNum(c)} = ${formatNum(v)} L"
            )
        )
    }

    fun formatNum(v: Double): String {
        if (v.isNaN() || v.isInfinite()) return "—"
        val a = abs(v)
        return when {
            a == 0.0 -> "0"
            a >= 1e6 || a < 1e-4 -> String.format("%.4E", v)
            else -> {
                val s = String.format("%.6f", v)
                s.trimEnd('0').trimEnd('.').ifEmpty { "0" }
            }
        }
    }
}
