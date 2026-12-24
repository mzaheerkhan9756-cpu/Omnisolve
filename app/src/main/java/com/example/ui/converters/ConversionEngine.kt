package com.example.ui.converters

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

enum class ConverterCategory(val label: String) {
    LENGTH("Length"),
    MASS("Mass"),
    TEMPERATURE("Temp"),
    TIME("Time"),
    ENERGY_PRESSURE("Energy & Pressure"),
    DATA("Data")
}

data class UnitDef(
    val id: String,
    val symbol: String,
    val label: String,
    val group: String,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double
)

object ConversionEngine {
    val categories: List<ConverterCategory> = ConverterCategory.entries

    val lengthUnits = listOf(
        UnitDef("mm", "mm", "Millimeter", "Length", { it * 0.001 }, { it / 0.001 }),
        UnitDef("cm", "cm", "Centimeter", "Length", { it * 0.01 }, { it / 0.01 }),
        UnitDef("m", "m", "Meter", "Length", { it }, { it }),
        UnitDef("km", "km", "Kilometer", "Length", { it * 1000.0 }, { it / 1000.0 }),
        UnitDef("in", "in", "Inch", "Length", { it * 0.0254 }, { it / 0.0254 }),
        UnitDef("ft", "ft", "Foot", "Length", { it * 0.3048 }, { it / 0.3048 }),
        UnitDef("mi", "mi", "Mile", "Length", { it * 1609.344 }, { it / 1609.344 })
    )

    val massUnits = listOf(
        UnitDef("mg", "mg", "Milligram", "Mass", { it * 1e-6 }, { it / 1e-6 }),
        UnitDef("g", "g", "Gram", "Mass", { it * 0.001 }, { it / 0.001 }),
        UnitDef("kg", "kg", "Kilogram", "Mass", { it }, { it }),
        UnitDef("oz", "oz", "Ounce", "Mass", { it * 0.028349523125 }, { it / 0.028349523125 }),
        UnitDef("lb", "lb", "Pound", "Mass", { it * 0.45359237 }, { it / 0.45359237 })
    )

    val temperatureUnits = listOf(
        UnitDef("c", "°C", "Celsius", "Temperature", { it }, { it }),
        UnitDef("f", "°F", "Fahrenheit", "Temperature", { (it - 32.0) * 5.0 / 9.0 }, { it * 9.0 / 5.0 + 32.0 }),
        UnitDef("k", "K", "Kelvin", "Temperature", { it - 273.15 }, { it + 273.15 })
    )

    val timeUnits = listOf(
        UnitDef("sec", "sec", "Second", "Time", { it }, { it }),
        UnitDef("min", "min", "Minute", "Time", { it * 60.0 }, { it / 60.0 }),
        UnitDef("hr", "hr", "Hour", "Time", { it * 3600.0 }, { it / 3600.0 }),
        UnitDef("days", "days", "Day", "Time", { it * 86400.0 }, { it / 86400.0 })
    )

    val energyUnits = listOf(
        UnitDef("j", "J", "Joule", "Energy", { it }, { it }),
        UnitDef("cal", "cal", "Calorie", "Energy", { it * 4.184 }, { it / 4.184 }),
        UnitDef("kwh", "kWh", "Kilowatt-hour", "Energy", { it * 3_600_000.0 }, { it / 3_600_000.0 })
    )

    val pressureUnits = listOf(
        UnitDef("pa", "Pa", "Pascal", "Pressure", { it }, { it }),
        UnitDef("atm", "atm", "Atmosphere", "Pressure", { it * 101_325.0 }, { it / 101_325.0 }),
        UnitDef("bar", "bar", "Bar", "Pressure", { it * 100_000.0 }, { it / 100_000.0 })
    )

    val dataUnits = listOf(
        UnitDef("b", "B", "Byte", "Data Storage", { it }, { it }),
        UnitDef("kb", "KB", "Kilobyte (1024 B)", "Data Storage", { it * 1024.0 }, { it / 1024.0 }),
        UnitDef("mb", "MB", "Megabyte", "Data Storage", { it * 1024.0 * 1024.0 }, { it / (1024.0 * 1024.0) }),
        UnitDef("gb", "GB", "Gigabyte", "Data Storage", { it * 1024.0 * 1024.0 * 1024.0 }, { it / (1024.0 * 1024.0 * 1024.0) }),
        UnitDef("tb", "TB", "Terabyte", "Data Storage", { it * 1024.0 * 1024.0 * 1024.0 * 1024.0 }, { it / (1024.0 * 1024.0 * 1024.0 * 1024.0) })
    )

    fun unitsFor(category: ConverterCategory, usePressureSubmode: Boolean = false): List<UnitDef> =
        when (category) {
            ConverterCategory.LENGTH -> lengthUnits
            ConverterCategory.MASS -> massUnits
            ConverterCategory.TEMPERATURE -> temperatureUnits
            ConverterCategory.TIME -> timeUnits
            ConverterCategory.ENERGY_PRESSURE -> if (usePressureSubmode) pressureUnits else energyUnits
            ConverterCategory.DATA -> dataUnits
        }

    fun convert(value: Double, from: UnitDef, to: UnitDef): Double {
        val base = from.toBase(value)
        return to.fromBase(base)
    }

    fun formatValue(value: Double): String {
        if (value == 0.0 || value.isNaN() || value.isInfinite()) return "0"
        val absVal = abs(value)
        if (absVal >= 1e10 || (absVal > 0 && absVal < 1e-6)) {
            return String.format(java.util.Locale.US, "%.5e", value)
                .replace(Regex("0+e"), "e")
                .replace(Regex("\\.e"), "e")
        }
        return BigDecimal.valueOf(value)
            .setScale(6, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
    }
}
