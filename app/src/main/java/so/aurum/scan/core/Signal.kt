
package so.aurum.scan.core

import kotlin.math.abs
import kotlin.math.sqrt

/** One reading as supplied by the hardware. Null means the hardware did not send it. */
data class Reading(
    val raw: Double,
    val depthM: Double? = null,
    val direction: Char? = null,
    val confidence: Int? = null,
)

/**
 * Text format, one reading per line: signal[,depth_m[,F|B|L|R[,confidence]]]
 * Use it only with hardware whose documentation matches. Invalid lines return null.
 */
fun parseLine(line: String): Reading? {
    val p = line.trim().split(',').map { it.trim() }
    if (p.size > 4) return null
    val raw = p[0].toDoubleOrNull()?.takeIf { it.isFinite() } ?: return null
    fun field(i: Int) = p.getOrNull(i)?.takeIf { it.isNotEmpty() }
    val depth = field(1)?.let { s ->
        s.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 } ?: return null
    }
    val dir = field(2)?.let { s ->
        s.uppercase().singleOrNull()?.takeIf { it in "FBLR" } ?: return null
    }
    val conf = field(3)?.let { s -> s.toIntOrNull()?.takeIf { it in 0..100 } ?: return null }
    return Reading(raw, depth, dir, conf)
}

enum class Level { NONE, WEAK, MEDIUM, STRONG, VERY_STRONG }

data class Calibration(val baseline: Double, val noise: Double)

fun calibrate(samples: List<Double>): Calibration {
    require(samples.size >= 10) { "Need at least 10 samples" }
    val mean = samples.average()
    val variance = samples.sumOf { (it - mean) * (it - mean) } / samples.size
    return Calibration(mean, sqrt(variance))
}

/** Median filter, noise gate and hysteresis. [fullScale] is the raw change that equals 100%. */
class SignalProcessor(
    private val calibration: Calibration,
    private val fullScale: Double,
    private val threshold: Double = 15.0,
    private val hysteresis: Double = 5.0,
) {
    private val window = ArrayDeque<Double>()
    var level = Level.NONE
        private set

    fun process(raw: Double): Double {
        window.addLast(raw)
        if (window.size > 5) window.removeFirst()
        val median = window.sorted()[window.size / 2]
        val delta = abs(median - calibration.baseline) - 3 * calibration.noise
        val strength = (delta / fullScale * 100).coerceIn(0.0, 100.0)
        level = nextLevel(strength)
        return strength
    }

    private fun nextLevel(s: Double): Level {
        val starts = listOf(threshold, 35.0, 60.0, 85.0).map { maxOf(it, threshold) }
        var i = level.ordinal
        while (i < starts.size && s >= starts[i]) i++
        while (i > 0 && s < starts[i - 1] - hysteresis) i--
        return Level.values()[i]
    }
}

/** Volume and gap between beeps follow the signal smoothly. */
fun beepVolume(strength: Double, master: Float): Float =
    (master * (0.2 + 0.8 * strength.coerceIn(0.0, 100.0) / 100)).toFloat()

fun beepGapMs(strength: Double): Long =
    (900 - 7.8 * strength.coerceIn(0.0, 100.0)).toLong()

fun csvCell(value: Any?): String {
    var s = value?.toString() ?: ""
    // Stop spreadsheet programs from treating text as a formula.
    if (value is String && s.isNotEmpty() && s[0] in "=+-@") s = "'$s"
    return if (s.any { it == ',' || it == '"' || it == '\n' || it == '\r' })
        "\"" + s.replace("\"", "\"\"") + "\"" else s
}

fun csvRow(vararg values: Any?): String = values.joinToString(",") { csvCell(it) }
