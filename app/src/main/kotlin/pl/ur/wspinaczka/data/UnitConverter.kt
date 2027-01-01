package pl.ur.wspinaczka.data

import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.math.roundToInt

val LocalMeasurementUnit = staticCompositionLocalOf { MeasurementUnit.METRIC }

/**
 * Lekki konwerter jednostek metrycznych <-> imperialnych (m <-> ft, °C <-> °F).
 * Przelicza zarówno pojedyncze wartości, jak i gotowe opisy dróg (np. "18 m · 7 wpinek", "12°C · Dobre tarcie").
 */
object UnitConverter {
    private val metersRegex = Regex("""(-?\d+(?:[.,]\d+)?)\s*m\b""")
    private val celsiusRegex = Regex("""(-?\d+(?:[.,]\d+)?)\s*°\s*C\b""")

    fun metersToFeet(meters: Double): Int = (meters * 3.28084).roundToInt()

    fun celsiusToFahrenheit(celsius: Double): Int = ((celsius * 9.0 / 5.0) + 32.0).roundToInt()

    fun formatMeasurementsInText(text: String, unit: MeasurementUnit): String {
        if (unit == MeasurementUnit.METRIC) return text
        val withFeet = metersRegex.replace(text) { match ->
            val raw = match.groupValues[1].replace(',', '.').toDoubleOrNull()
            if (raw != null) "${metersToFeet(raw)} ft" else match.value
        }
        return celsiusRegex.replace(withFeet) { match ->
            val raw = match.groupValues[1].replace(',', '.').toDoubleOrNull()
            if (raw != null) "${celsiusToFahrenheit(raw)}°F" else match.value
        }
    }
}
