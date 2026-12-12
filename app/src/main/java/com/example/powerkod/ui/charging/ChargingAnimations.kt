package com.example.powerkod.ui.charging

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.powerkod.data.ChargingTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/*
 * Six "watch face" style charging UIs.
 *
 *   FrostedCapsuleAnimation      -> Blood Pressure : twin side arcs + traffic-light markers
 *   CyberHudAnimation            -> Activity       : three rounded arcs, each a chapter of the charge
 *   NeonPulseAnimation           -> Sun & Moon     : day-cycle ring, sun / moon badges, white pointer
 *   PlasmaOrbAnimation           -> Heart Rate     : U-shaped vessel filled with soft bubbles
 *   SpeedometerGaugeAnimation    -> Compass        : double arc, key badge, compass needle, satellites
 *   MedicationDialAnimation (new)-> Medication     : 24h dot dial, quadrant badges, check button
 */

private const val TWO_PI = 6.2831855f
private const val DEG = 0.017453292f
private val Ink = Color(0xFF0B0C10)

@Composable
private fun rememberLevel(batteryLevel: Int, durationMs: Int = 1400): Animatable<Float, AnimationVector1D> {
    val level = remember { Animatable(0f) }
    LaunchedEffect(batteryLevel) {
        level.animateTo(
            batteryLevel.coerceIn(0, 100) / 100f,
            tween(durationMs, easing = FastOutSlowInEasing)
        )
    }
    return level
}

/** 0..1 linear loop. Use integer multipliers (t * k) for seamless sub-loops. */
@Composable
private fun rememberLoop(durationMs: Int, label: String): State<Float> {
    val transition = rememberInfiniteTransition(label = label)
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMs, easing = LinearEasing)),
        label = label
    )
}

private fun polar(c: Offset, r: Float, deg: Float) = Offset(c.x + r * cos(deg * DEG), c.y + r * sin(deg * DEG))

private fun boltPath(center: Offset, h: Float): Path {
    val w = h * 0.55f
    return Path().apply {
        moveTo(center.x + w * 0.10f, center.y - h / 2f)
        lineTo(center.x - w * 0.50f, center.y + h * 0.06f)
        lineTo(center.x - w * 0.04f, center.y + h * 0.06f)
        lineTo(center.x - w * 0.14f, center.y + h / 2f)
        lineTo(center.x + w * 0.50f, center.y - h * 0.08f)
        lineTo(center.x + w * 0.04f, center.y - h * 0.08f)
        close()
    }
}

/** Small arrow head pointing clockwise along a circle at angle [angDeg]. */
private fun DrawScope.chevron(p: Offset, angDeg: Float, color: Color, s: Float) {
    val dir = Offset(-sin(angDeg * DEG), cos(angDeg * DEG))
    val nrm = Offset(cos(angDeg * DEG), sin(angDeg * DEG))
    val tip = p + dir * s
    val a = p - dir * (s * 0.55f) + nrm * s
    val b = p - dir * (s * 0.55f) - nrm * s
    val w = 2.dp.toPx()
    drawLine(color, a, tip, w, StrokeCap.Round)
    drawLine(color, b, tip, w, StrokeCap.Round)
}

/* ═══════════════════════════════════════════════════════════════════
   1. BLOOD PRESSURE — twin arcs, traffic-light markers
   ═══════════════════════════════════════════════════════════════════ */
@Composable
internal fun FrostedCapsuleAnimation(
    theme: ChargingTheme,
    batteryLevel: Int,
    isCharging: Boolean,
    isSlowCharging: Boolean
) {
    val level = rememberLevel(batteryLevel, 1500)
    val t = rememberLoop(2200, "bp_t")

    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val half = min(size.width, size.height) / 2f
        val R = min(half * 0.72f, half - 46.dp.toPx()).coerceAtLeast(40.dp.toPx())
        val lvl = level.value.coerceIn(0f, 1f)
        val stroke = 22.dp.toPx()
        val span = 120f

        // top -> bottom : good, mid, low
        val cols = if (isSlowCharging)
            listOf(Color(0xFFFFB300), Color(0xFFFF7A33), Color(0xFFFF3B30))
        else
            listOf(Color(0xFF34C759), Color(0xFFFFD60A), Color(0xFFFF453A))

        val yTop = c.y - 0.866f * R - stroke / 2f
        val yBot = c.y + 0.866f * R + stroke / 2f
        val fillBrush = Brush.verticalGradient(cols, startY = yTop, endY = yBot)

        fun rectOf(r: Float) = Offset(c.x - r, c.y - r) to Size(r * 2f, r * 2f)
        val (tl, sz) = rectOf(R)
        val (tl2, sz2) = rectOf(R + stroke * 0.24f)

        val track = Color(0xFF1C1F26)
        drawArc(track, 120f, span, false, tl, sz, style = Stroke(stroke, cap = StrokeCap.Round))
        drawArc(track, 300f, span, false, tl, sz, style = Stroke(stroke, cap = StrokeCap.Round))

        val fillSweep = span * lvl
        if (fillSweep > 0.4f) {
            drawArc(fillBrush, 120f, fillSweep, false, tl, sz, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(fillBrush, 60f - fillSweep, fillSweep, false, tl, sz, style = Stroke(stroke, cap = StrokeCap.Round))
            // gloss
            drawArc(Color.White.copy(alpha = 0.16f), 120f, fillSweep, false, tl2, sz2, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            drawArc(Color.White.copy(alpha = 0.16f), 60f - fillSweep, fillSweep, false, tl2, sz2, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))

            if (isCharging && fillSweep > 10f) {
                val p = t.value
                val seg = 12f
                val pos = p * (fillSweep - seg)
                val a = Color.White.copy(alpha = 0.6f * sin(p * PI.toFloat()))
                drawArc(a, 120f + pos, seg, false, tl, sz, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
                drawArc(a, 60f - pos - seg, seg, false, tl, sz, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
            }
        }

        // markers: hollow ring turns solid when the charge passes it
        val mr = R + stroke / 2f + 18.dp.toPx()
        for (k in 0..2) {
            val aLeft = 132f + k * 48f              // 132 (bottom) -> 228 (top)
            val frac = (aLeft - 120f) / span
            val col = cols[2 - k]
            val lit = lvl >= frac
            for (side in 0..1) {
                val a = if (side == 0) aLeft else 180f - aLeft
                val p = polar(c, mr, a)
                if (lit) drawCircle(col, 7.dp.toPx(), p)
                else drawCircle(col.copy(alpha = 0.85f), 7.dp.toPx(), p, style = Stroke(2.dp.toPx()))
            }
        }
    }
}

/* ═══════════════════════════════════════════════════════════════════
   2. ACTIVITY — three arcs, each a chapter of the charge
   ═══════════════════════════════════════════════════════════════════ */
@Composable
internal fun CyberHudAnimation(
    theme: ChargingTheme,
    batteryLevel: Int,
    isCharging: Boolean
) {
    val level = rememberLevel(batteryLevel, 1600)
    val t = rememberLoop(2400, "act_t")

    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val half = min(size.width, size.height) / 2f
        val R = half * 0.70f
        val lvl = level.value.coerceIn(0f, 1f)
        val stroke = 18.dp.toPx()
        val tl = Offset(c.x - R, c.y - R)
        val sz = Size(R * 2f, R * 2f)
        val tl2 = Offset(c.x - R - stroke * 0.2f, c.y - R - stroke * 0.2f)
        val sz2 = Size((R + stroke * 0.2f) * 2f, (R + stroke * 0.2f) * 2f)

        // start, length, color
        val segs = listOf(
            Triple(125f, 90f, Color(0xFFFF2D55)),
            Triple(235f, 70f, Color(0xFFB8F300)),
            Triple(325f, 90f, Color(0xFF3DE0D2))
        )
        val total = 250f
        val filled = lvl * total

        var off = 0f
        segs.forEach { (st, len, col) ->
            val f = (filled - off).coerceIn(0f, len)
            drawArc(col.copy(alpha = 0.20f), st, len, false, tl, sz, style = Stroke(stroke, cap = StrokeCap.Round))
            if (f > 0.4f) {
                drawArc(col, st, f, false, tl, sz, style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(Color.White.copy(alpha = 0.20f), st, f, false, tl2, sz2, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            }
            chevron(
                polar(c, R, st), st,
                if (f > 0.5f) Color(0xFF101114).copy(alpha = 0.8f) else col.copy(alpha = 0.7f),
                3.5.dp.toPx()
            )
            off += len
        }

        // charging glint travels along the filled path
        if (isCharging && filled > 6f) {
            val p = t.value
            val d = p * filled
            var o = 0f
            segs.forEach { (st, len, _) ->
                if (d >= o && d <= o + len) {
                    drawArc(
                        Color.White.copy(alpha = 0.55f * sin(p * PI.toFloat())),
                        st + (d - o) - 5f, 10f, false, tl, sz,
                        style = Stroke(stroke * 0.55f, cap = StrokeCap.Round)
                    )
                }
                o += len
            }
        }

        // three status dots in the open bottom of the ring
        var o2 = 0f
        segs.forEachIndexed { k, (_, len, col) ->
            val done = filled - o2 >= len - 0.5f
            drawCircle(
                if (done) col else col.copy(alpha = 0.22f),
                3.5.dp.toPx(),
                Offset(c.x + (k - 1) * 24.dp.toPx(), c.y + R * 0.92f)
            )
            o2 += len
        }
    }
}

/* ═══════════════════════════════════════════════════════════════════
   3. SUN & MOON — day-cycle ring
   ═══════════════════════════════════════════════════════════════════ */
@Composable
internal fun NeonPulseAnimation(
    theme: ChargingTheme,
    batteryLevel: Int,
    isCharging: Boolean
) {
    val level = rememberLevel(batteryLevel, 1700)
    val t = rememberLoop(4000, "day_t")

    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val half = min(size.width, size.height) / 2f
        val R = min(half * 0.74f, half - 22.dp.toPx())
        val lvl = level.value.coerceIn(0f, 1f)
        val tt = t.value
        val pulse = 0.5f + 0.5f * sin(tt * TWO_PI)
        val ringW = 26.dp.toPx()
        val sweep = lvl * 360f
        val tl = Offset(c.x - R, c.y - R)
        val sz = Size(R * 2f, R * 2f)

        val night = Color(0xFF6A5BE8)
        val dusk = Color(0xFF2E6FE6)
        val sky = Color(0xFF9CCBFF)

        drawCircle(Color(0xFF1A2233), R, c, style = Stroke(ringW))
        drawCircle(Color.White.copy(alpha = 0.05f), R - ringW / 2f - 5.dp.toPx(), c, style = Stroke(1.5.dp.toPx()))

        if (sweep > 0.5f) {
            rotate(90f, c) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(night, dusk, sky, dusk, night), center = c),
                    startAngle = 0f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = tl,
                    size = sz,
                    style = Stroke(ringW, cap = StrokeCap.Round)
                )
            }
        }

        // inner disc and minute ticks
        val inner = R - ringW / 2f - 12.dp.toPx()
        drawCircle(Color(0xFF0C0E14), inner, c)
        for (i in 0 until 60) {
            val a = 90f + i * 6f
            val lit = (i + 0.5f) / 60f <= lvl
            val len = if (i % 5 == 0) 6.dp.toPx() else 3.5.dp.toPx()
            drawLine(
                if (lit) Color.White.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.14f),
                polar(c, inner - 6.dp.toPx(), a), polar(c, inner - 6.dp.toPx() - len, a),
                1.4.dp.toPx(), StrokeCap.Round
            )
        }

        // pointer
        if (lvl > 0.01f) {
            val a = 90f + sweep
            val p = polar(c, R, a)
            val n = Offset(cos(a * DEG), sin(a * DEG))
            if (isCharging) {
                drawCircle(sky.copy(alpha = (1f - pulse) * 0.5f), 10.dp.toPx() + pulse * 12.dp.toPx(), p, style = Stroke(1.5.dp.toPx()))
            }
            drawLine(Color.Black.copy(alpha = 0.55f), p - n * 17.dp.toPx(), p + n * 17.dp.toPx(), 6.dp.toPx(), StrokeCap.Round)
            drawLine(Color.White, p - n * 16.dp.toPx(), p + n * 16.dp.toPx(), 3.dp.toPx(), StrokeCap.Round)
        }

        // sun badge (top)
        val sun = Offset(c.x, c.y - R)
        drawCircle(Ink, 15.dp.toPx(), sun)
        drawCircle(Color.White.copy(alpha = 0.18f), 15.dp.toPx(), sun, style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFFFFE9A8), 4.5.dp.toPx(), sun)
        rotate(tt * 45f, sun) {
            for (k in 0 until 8) {
                val a = k * 45f
                drawLine(Color(0xFFFFE9A8), polar(sun, 7.dp.toPx(), a), polar(sun, 10.5.dp.toPx(), a), 1.5.dp.toPx(), StrokeCap.Round)
            }
        }

        // moon badge (bottom)
        val moon = Offset(c.x, c.y + R)
        drawCircle(Ink, 15.dp.toPx(), moon)
        drawCircle(Color.White.copy(alpha = 0.18f), 15.dp.toPx(), moon, style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFFC7BDFF), 5.5.dp.toPx(), moon)
        drawCircle(Ink, 4.6.dp.toPx(), Offset(moon.x + 2.4.dp.toPx(), moon.y - 1.8.dp.toPx()))
    }
}

/* ═══════════════════════════════════════════════════════════════════
   4. HEART RATE — U-shaped vessel with floating bubbles
   ═══════════════════════════════════════════════════════════════════ */
private data class HrBubble(val u: Float, val off: Float, val r: Float, val phase: Float, val outer: Boolean)

@Composable
internal fun PlasmaOrbAnimation(
    theme: ChargingTheme,
    batteryLevel: Int,
    isCharging: Boolean
) {
    val level = rememberLevel(batteryLevel, 1600)
    val t = rememberLoop(6000, "hr_t")
    val primary = theme.primaryColor
    val secondary = theme.secondaryColor

    val bubbles = remember {
        val rnd = Random(42)
        List(28) {
            HrBubble(
                u = rnd.nextFloat(),
                off = rnd.nextFloat() * 2f - 1f,
                r = 4f + rnd.nextFloat() * 9f,
                phase = rnd.nextFloat(),
                outer = it % 3 != 0
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val half = min(size.width, size.height) / 2f
        val lvl = level.value.coerceIn(0f, 1f)
        val tt = t.value
        val pulse = 0.5f + 0.5f * sin(tt * TWO_PI)

        val W = min(half * 0.62f, half - 34.dp.toPx())
        val H = W * 0.50f
        val arcCy = c.y - (W - H) / 2f
        val outerStroke = 38.dp.toPx()
        val innerR = (W - 50.dp.toPx()).coerceAtLeast(20.dp.toPx())
        val innerStroke = 26.dp.toPx()
        val innerH = H * 0.75f

        fun uPath(r: Float, h: Float) = Path().apply {
            moveTo(c.x + r, arcCy - h)
            lineTo(c.x + r, arcCy)
            arcTo(Rect(c.x - r, arcCy - r, c.x + r, arcCy + r), 0f, 180f, false)
            lineTo(c.x - r, arcCy - h)
        }

        val outer = uPath(W, H)
        val inner = uPath(innerR, innerH)
        val cap = StrokeCap.Round
        val join = StrokeJoin.Round

        // vessels
        drawPath(outer, secondary.copy(alpha = 0.40f), style = Stroke(outerStroke + 3.dp.toPx(), cap = cap, join = join))
        drawPath(outer, Color(0xFF0A0810), style = Stroke(outerStroke, cap = cap, join = join))
        drawPath(outer, secondary.copy(alpha = 0.12f), style = Stroke(outerStroke, cap = cap, join = join))
        drawPath(inner, primary.copy(alpha = 0.40f), style = Stroke(innerStroke + 3.dp.toPx(), cap = cap, join = join))
        drawPath(inner, Color(0xFF080D10), style = Stroke(innerStroke, cap = cap, join = join))
        drawPath(inner, primary.copy(alpha = 0.10f), style = Stroke(innerStroke, cap = cap, join = join))

        // little end rings
        listOf(-1f, 1f).forEach {
            drawCircle(Color.White.copy(alpha = 0.28f), 8.dp.toPx(), Offset(c.x + it * W, arcCy - H - outerStroke / 2f - 16.dp.toPx()), style = Stroke(1.5.dp.toPx()))
        }

        val yBottom = arcCy + W + outerStroke / 2f
        val yTop = arcCy - H - outerStroke / 2f
        val yFill = yBottom - (yBottom - yTop) * lvl

        if (lvl > 0.003f) {
            clipRect(left = 0f, top = yFill, right = size.width, bottom = size.height) {
                drawPath(outer, secondary.copy(alpha = 0.40f + 0.06f * pulse), style = Stroke(outerStroke, cap = cap, join = join))
                drawPath(inner, primary.copy(alpha = 0.36f + 0.06f * pulse), style = Stroke(innerStroke, cap = cap, join = join))

                val pmO = PathMeasure().also { it.setPath(outer, false) }
                val pmI = PathMeasure().also { it.setPath(inner, false) }
                val sway = if (isCharging) 0.035f else 0.012f
                bubbles.forEach { b ->
                    val pm = if (b.outer) pmO else pmI
                    val col = if (b.outer) secondary else primary
                    val bandW = if (b.outer) outerStroke else innerStroke
                    val u = (b.u + sway * sin(tt * TWO_PI + b.phase * TWO_PI)).coerceIn(0.02f, 0.98f)
                    val dist = u * pm.length
                    val p = pm.getPosition(dist)
                    val tg = pm.getTangent(dist)
                    val ctr = Offset(p.x - tg.y * b.off * bandW * 0.30f, p.y + tg.x * b.off * bandW * 0.30f)
                    val r = b.r.dp.toPx() * (0.88f + 0.12f * sin(tt * TWO_PI * 2f + b.phase * TWO_PI))
                    drawCircle(
                        Brush.radialGradient(listOf(col.copy(alpha = 0.85f), col.copy(alpha = 0.40f)), center = ctr, radius = r),
                        r, ctr
                    )
                    drawCircle(Color.White.copy(alpha = 0.30f), r, ctr, style = Stroke(1.dp.toPx()))
                }
            }
        }
    }
}

/* ═══════════════════════════════════════════════════════════════════
   5. COMPASS — double arc, key badge, needle, satellite dots
   ═══════════════════════════════════════════════════════════════════ */
@Composable
internal fun SpeedometerGaugeAnimation(
    theme: ChargingTheme,
    batteryLevel: Int,
    isCharging: Boolean
) {
    val level = rememberLevel(batteryLevel, 1700)
    val t = rememberLoop(3000, "compass_t")
    val primary = theme.primaryColor

    val satAngles = remember { floatArrayOf(-60f, 10f, 60f, 120f, 200f, 250f) }
    val satColors = remember {
        listOf(Color(0xFFA78BFA), Color(0xFFFFD60A), Color(0xFF34C759), Color(0xFF3DE0D2), Color(0xFFFF453A), Color(0xFFFFFFFF))
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val half = min(size.width, size.height) / 2f
        val R = min(half * 0.80f, half - 8.dp.toPx())
        val lvl = level.value.coerceIn(0f, 1f)
        val tt = t.value
        val pulse = 0.5f + 0.5f * sin(tt * TWO_PI)
        val sweep = lvl * 360f

        // disc + pie dividers
        drawCircle(Brush.radialGradient(listOf(Color(0xFF24262E), Color(0xFF0B0C0F)), center = c, radius = R), R, c)
        for (i in 0 until 8) {
            val a = i * 45f + 22.5f
            drawLine(Color.White.copy(alpha = 0.06f), polar(c, R * 0.5f, a), polar(c, R * 0.98f, a), 1.dp.toPx())
        }
        drawCircle(Color.White.copy(alpha = 0.08f), R, c, style = Stroke(1.dp.toPx()))

        // double progress arc
        val r1 = R * 0.84f
        val r2 = r1 - 8.dp.toPx()
        drawCircle(Color.White.copy(alpha = 0.07f), r1, c, style = Stroke(5.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.05f), r2, c, style = Stroke(1.5.dp.toPx()))
        if (sweep > 0.5f) {
            drawArc(primary, -90f, sweep, false, Offset(c.x - r1, c.y - r1), Size(r1 * 2f, r1 * 2f), style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
            drawArc(primary.copy(alpha = 0.55f), -90f, sweep, false, Offset(c.x - r2, c.y - r2), Size(r2 * 2f, r2 * 2f), style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
        }

        // satellites light up once the charge passes them
        satAngles.forEachIndexed { i, a ->
            val frac = (((a + 90f) % 360f) + 360f) % 360f / 360f
            val lit = lvl >= frac
            val p = polar(c, R * 0.68f, a)
            if (lit) drawCircle(satColors[i].copy(alpha = 0.22f), 7.dp.toPx(), p)
            drawCircle(if (lit) satColors[i] else Color.White.copy(alpha = 0.14f), 3.dp.toPx(), p)
        }

        // inner compass ring
        val ri = R * 0.52f
        drawCircle(Color(0xFF0D0E12), ri, c)
        drawCircle(Color.White.copy(alpha = 0.10f), ri, c, style = Stroke(1.dp.toPx()))
        for (i in 0 until 72) {
            val a = i * 5f
            val major = i % 18 == 0
            drawLine(
                Color.White.copy(alpha = if (major) 0.65f else 0.18f),
                polar(c, ri * 0.97f, a), polar(c, ri * if (major) 0.80f else 0.89f, a),
                if (major) 2.dp.toPx() else 1.dp.toPx(), StrokeCap.Round
            )
        }

        // needle always points at the charge head
        val headA = -90f + sweep
        val wobble = if (isCharging) sin(tt * TWO_PI * 3f) * 4f else 0f
        rotate(headA + wobble, c) {
            val w = 4.dp.toPx()
            val tip = Path().apply {
                moveTo(c.x + ri * 0.72f, c.y); lineTo(c.x, c.y - w); lineTo(c.x, c.y + w); close()
            }
            val tail = Path().apply {
                moveTo(c.x - ri * 0.40f, c.y); lineTo(c.x, c.y - w); lineTo(c.x, c.y + w); close()
            }
            drawPath(tip, Color.White)
            drawPath(tail, primary)
        }
        drawCircle(Ink, 2.5.dp.toPx(), c)

        // key badge riding the arc head
        val badge = polar(c, r1, if (lvl > 0.003f) headA else -90f)
        val br = 14.dp.toPx() * (1f + (if (isCharging) 0.07f * pulse else 0f))
        drawCircle(Color.Black.copy(alpha = 0.4f), br + 2.dp.toPx(), badge)
        drawCircle(Color.White, br, badge)
        drawPath(boltPath(badge, br * 1.15f), Color(0xFF14161B))
    }
}

/* ═══════════════════════════════════════════════════════════════════
   6. MEDICATION — 24h dot dial with a check button  (new, same signature style)
   ═══════════════════════════════════════════════════════════════════ */
@Composable
internal fun MedicationDialAnimation(
    theme: ChargingTheme,
    batteryLevel: Int,
    isCharging: Boolean
) {
    val level = rememberLevel(batteryLevel, 1700)
    val t = rememberLoop(2400, "med_t")
    val primary = theme.primaryColor

    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val half = min(size.width, size.height) / 2f
        val R = min(half * 0.70f, half - 26.dp.toPx())
        val lvl = level.value.coerceIn(0f, 1f)
        val tt = t.value
        val dots = 48

        drawCircle(Color.White.copy(alpha = 0.05f), R - 20.dp.toPx(), c, style = Stroke(1.dp.toPx()))
        if (lvl > 0.003f) {
            drawArc(
                primary.copy(alpha = 0.55f), -90f, 360f * lvl, false,
                Offset(c.x - (R - 20.dp.toPx()), c.y - (R - 20.dp.toPx())),
                Size((R - 20.dp.toPx()) * 2f, (R - 20.dp.toPx()) * 2f),
                style = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // dots
        for (i in 0 until dots) {
            if (i % 12 == 0) continue
            val a = -90f + i * 360f / dots
            val lit = (i + 0.5f) / dots <= lvl
            val p = polar(c, R, a)
            if (lit) {
                drawCircle(primary.copy(alpha = 0.22f), 5.5.dp.toPx(), p)
                drawCircle(primary, 3.dp.toPx(), p)
            } else {
                drawCircle(Color.White.copy(alpha = 0.18f), 2.dp.toPx(), p)
            }
        }

        // quadrant badges: 00 / 06 / 12 / 18
        for (k in 0..3) {
            val p = polar(c, R, -90f + k * 90f)
            val lit = if (k == 0) lvl > 0.002f else lvl >= k / 4f
            drawCircle(Ink, 11.dp.toPx(), p)
            drawCircle(
                if (lit) primary else Color.White.copy(alpha = 0.28f),
                11.dp.toPx(), p, style = Stroke(1.8.dp.toPx())
            )
            if (lit) drawCircle(primary, 3.5.dp.toPx(), p)
        }

        // moving head
        if (lvl > 0.003f && lvl < 0.999f) {
            val h = polar(c, R, -90f + 360f * lvl)
            if (isCharging) {
                val p = tt
                drawCircle(primary.copy(alpha = (1f - p) * 0.6f), 5.dp.toPx() + p * 14.dp.toPx(), h, style = Stroke(1.5.dp.toPx()))
            }
            drawCircle(Color.White, 5.dp.toPx(), h)
        }

        // check button appears when full
        val done = ((lvl - 0.97f) / 0.03f).coerceIn(0f, 1f)
        if (done > 0f) {
            val b = Offset(c.x + R * 0.80f, c.y + R * 0.80f)
            val br = 15.dp.toPx() * done
            drawCircle(primary, br, b)
            val s = br * 0.42f
            val chk = Path().apply {
                moveTo(b.x - s, b.y)
                lineTo(b.x - s * 0.25f, b.y + s * 0.75f)
                lineTo(b.x + s, b.y - s * 0.7f)
            }
            drawPath(chk, Ink, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/* ═══════════════════════════════════════════════════════════════════
   7. CUSTOM WALLPAPER — user's photo/GIF background with glowing arc
   ═══════════════════════════════════════════════════════════════════ */
@Composable
internal fun CustomWallpaperAnimation(
    theme: ChargingTheme,
    batteryLevel: Int,
    isCharging: Boolean
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val level = rememberLevel(batteryLevel, 1400)
    val primary = theme.primaryColor

    val customUriString = remember {
        val prefs = context.getSharedPreferences("powerkod_prefs", android.content.Context.MODE_PRIVATE)
        prefs.getString("custom_wallpaper_uri", null)
    }

    val imageBitmap = remember(customUriString) {
        if (!customUriString.isNullOrEmpty()) {
            try {
                val uri = android.net.Uri.parse(customUriString)
                val inputStream = context.contentResolver.openInputStream(uri)
                val bmp = android.graphics.BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                bmp?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        } else null
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val R = min(size.width, size.height) / 2f * 0.76f

        drawCircle(Color(0xFF0F1015), R, c)

        if (imageBitmap != null) {
            val clip = Path().apply { addOval(Rect(c, R)) }
            clipPath(clip) {
                drawImage(
                    image = imageBitmap,
                    dstSize = androidx.compose.ui.unit.IntSize((R * 2f).toInt(), (R * 2f).toInt()),
                    dstOffset = androidx.compose.ui.unit.IntOffset((c.x - R).toInt(), (c.y - R).toInt())
                )
            }
        }

        drawCircle(Color.White.copy(alpha = 0.15f), R, c, style = Stroke(3.dp.toPx()))

        val lvl = level.value.coerceIn(0f, 1f)
        val sweep = lvl * 360f
        if (sweep > 0.5f) {
            drawArc(
                primary, -90f, sweep, false,
                Offset(c.x - R, c.y - R), Size(R * 2f, R * 2f),
                style = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
