package com.homeglass.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.homeglass.app.R
import com.homeglass.app.ui.theme.GlassTheme

/**
 * Logo HomeGlass « liquid glass » : galet de verre translucide, réfraction cyan/orange,
 * caustiques, reflet spéculaire et maison givrée. Le reflet balaie lentement le verre et
 * les nappes colorées respirent ; rien ne bouge si les animations sont réduites.
 */
@Composable
fun HomeGlassLogo(
    modifier: Modifier = Modifier,
    logoSize: Dp = 96.dp,
    a11yLabel: String? = null,
) {
    val reduceMotion = GlassTheme.motion.reduceMotion
    val description = a11yLabel ?: stringResource(R.string.logo_description)
    val transition = rememberInfiniteTransition(label = "logoLiquidGlass")
    val rawShimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "logoShimmer",
    )
    val rawBreath by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logoBreath",
    )
    val shimmer = if (reduceMotion) 0.42f else rawShimmer
    val breath = if (reduceMotion) 0.35f else rawBreath

    Canvas(
        modifier = modifier
            .size(logoSize)
            .semantics { contentDescription = description },
    ) {
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f

        // Halo ambiant : lueur orangée en bas à droite, frimas cyan en haut à gauche.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF9F0A).copy(alpha = 0.30f), Color.Transparent),
                center = Offset(cx * 1.08f, cy * 1.12f),
                radius = unit * 0.62f,
            ),
            radius = unit * 0.62f,
            center = Offset(cx, cy),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF64D2FF).copy(alpha = 0.18f), Color.Transparent),
                center = Offset(cx * 0.82f, cy * 0.78f),
                radius = unit * 0.52f,
            ),
            radius = unit * 0.52f,
            center = Offset(cx, cy),
        )

        val body = unit * 0.86f
        val left = cx - body / 2f
        val top = cy - body / 2f
        val corner = body * 0.32f
        val bodyPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(left, top, left + body, top + body),
                    cornerRadius = CornerRadius(corner, corner),
                ),
            )
        }

        // Ombre portée douce du galet.
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(left, top + unit * 0.028f),
            size = Size(body, body),
            cornerRadius = CornerRadius(corner, corner),
        )

        clipPath(bodyPath) {
            // Corps de verre sombre, teinté.
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF3A4F68), Color(0xFF172334), Color(0xFF0A1018)),
                    start = Offset(left, top),
                    end = Offset(left + body, top + body),
                ),
                topLeft = Offset(left, top),
                size = Size(body, body),
            )

            // Nappes liquides colorées, animées par une respiration très lente.
            val orangeCenter = Offset(
                left + body * (0.82f - breath * 0.03f),
                top + body * (0.79f + breath * 0.02f),
            )
            val orangeRadius = body * (0.56f + breath * 0.04f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFB347).copy(alpha = 0.78f),
                        Color(0xFFFF7A00).copy(alpha = 0.34f),
                        Color.Transparent,
                    ),
                    center = orangeCenter,
                    radius = orangeRadius,
                ),
                radius = orangeRadius,
                center = orangeCenter,
            )

            val cyanCenter = Offset(
                left + body * (0.18f + breath * 0.03f),
                top + body * (0.20f - breath * 0.02f),
            )
            val cyanRadius = body * 0.52f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7FE7FF).copy(alpha = 0.62f),
                        Color(0xFF2E9BFF).copy(alpha = 0.24f),
                        Color.Transparent,
                    ),
                    center = cyanCenter,
                    radius = cyanRadius,
                ),
                radius = cyanRadius,
                center = cyanCenter,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFB18CFF).copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(left + body * 0.34f, top + body * 0.64f),
                    radius = body * 0.36f,
                ),
                radius = body * 0.36f,
                center = Offset(left + body * 0.34f, top + body * 0.64f),
            )

            // Vagues de liquide translucide dans la moitié basse.
            val wave = Path().apply {
                moveTo(left, top + body * 0.69f)
                cubicTo(
                    left + body * 0.24f,
                    top + body * (0.59f - breath * 0.02f),
                    left + body * 0.54f,
                    top + body * 0.79f,
                    left + body,
                    top + body * 0.64f,
                )
                lineTo(left + body, top + body)
                lineTo(left, top + body)
                close()
            }
            drawPath(
                path = wave,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.17f), Color.White.copy(alpha = 0.015f)),
                    startY = top + body * 0.56f,
                    endY = top + body,
                ),
            )

            val waveThin = Path().apply {
                moveTo(left, top + body * 0.76f)
                cubicTo(
                    left + body * 0.26f,
                    top + body * (0.70f + breath * 0.02f),
                    left + body * 0.60f,
                    top + body * 0.84f,
                    left + body,
                    top + body * 0.72f,
                )
                lineTo(left + body, top + body)
                lineTo(left, top + body)
                close()
            }
            drawPath(
                path = waveThin,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.11f), Color.Transparent),
                    startY = top + body * 0.68f,
                    endY = top + body,
                ),
            )

            // Reflet spéculaire qui balaie le galet en diagonale.
            val sweepX = left - body * 0.45f + shimmer * body * 1.9f
            val band = Path().apply {
                moveTo(sweepX, top + body)
                lineTo(sweepX + body * 0.26f, top + body)
                lineTo(sweepX + body * 0.74f, top)
                lineTo(sweepX + body * 0.48f, top)
                close()
            }
            drawPath(
                path = band,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.12f),
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.12f),
                        Color.Transparent,
                    ),
                    start = Offset(sweepX, top + body),
                    end = Offset(sweepX + body * 0.74f, top),
                ),
            )

            // Maison givrée.
            val scale = body / 108f * 1.08f
            fun p(x: Float, y: Float): Offset = Offset(
                left + body / 2f + (x - 54f) * scale * 1.08f,
                top + body / 2f + (y - 54f) * scale * 1.08f,
            )
            val house = Path().apply {
                moveTo(p(54f, 28.5f).x, p(54f, 28.5f).y)
                val eaveRight = p(79f, 49.9f)
                lineTo(eaveRight.x, eaveRight.y)
                cubicTo(
                    p(80f, 50.8f).x, p(80f, 50.8f).y,
                    p(79.4f, 52.3f).x, p(79.4f, 52.3f).y,
                    p(78f, 52.3f).x, p(78f, 52.3f).y,
                )
                val roofRight = p(74.5f, 52.3f)
                lineTo(roofRight.x, roofRight.y)
                val wallBottomRight = p(74.5f, 71.5f)
                lineTo(wallBottomRight.x, wallBottomRight.y)
                cubicTo(
                    p(74.5f, 73.7f).x, p(74.5f, 73.7f).y,
                    p(72.7f, 75.5f).x, p(72.7f, 75.5f).y,
                    p(70.5f, 75.5f).x, p(70.5f, 75.5f).y,
                )
                val bottomRight = p(37.5f, 75.5f)
                lineTo(bottomRight.x, bottomRight.y)
                cubicTo(
                    p(35.3f, 75.5f).x, p(35.3f, 75.5f).y,
                    p(33.5f, 73.7f).x, p(33.5f, 73.7f).y,
                    p(33.5f, 71.5f).x, p(33.5f, 71.5f).y,
                )
                val wallBottomLeft = p(33.5f, 52.3f)
                lineTo(wallBottomLeft.x, wallBottomLeft.y)
                val roofLeft = p(30f, 52.3f)
                lineTo(roofLeft.x, roofLeft.y)
                cubicTo(
                    p(28.6f, 52.3f).x, p(28.6f, 52.3f).y,
                    p(28f, 50.8f).x, p(28f, 50.8f).y,
                    p(29f, 49.9f).x, p(29f, 49.9f).y,
                )
                close()
            }
            // Légère ombre sous la maison pour la détacher du verre.
            drawPath(house, Color.Black.copy(alpha = 0.22f))
            drawPath(
                path = house,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.97f),
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.56f),
                    ),
                    startY = top + body * 0.26f,
                    endY = top + body * 0.79f,
                ),
            )
            drawPath(
                path = house,
                color = Color.White.copy(alpha = 0.28f),
                style = Stroke(width = unit * 0.008f),
            )

            // Lentille/orange en verre au centre de la maison.
            val orbCenter = Offset(left + body * 0.5f, top + body * 0.61f)
            val orbRadius = body * 0.092f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF4DC),
                        Color(0xFFFFB340),
                        Color(0xFFFF7A00),
                    ),
                    center = Offset(orbCenter.x - orbRadius * 0.32f, orbCenter.y - orbRadius * 0.36f),
                    radius = orbRadius * 1.55f,
                ),
                radius = orbRadius,
                center = orbCenter,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.80f),
                radius = orbRadius * 0.22f,
                center = Offset(orbCenter.x - orbRadius * 0.34f, orbCenter.y - orbRadius * 0.36f),
            )
        }

        // Reflet supérieur gauche (vitre éclairée par le haut).
        drawArc(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.75f), Color.White.copy(alpha = 0.02f)),
                start = Offset(left, top),
                end = Offset(left + body * 0.85f, top + body * 0.85f),
            ),
            startAngle = 198f,
            sweepAngle = 78f,
            useCenter = false,
            topLeft = Offset(left + body * 0.075f, top + body * 0.075f),
            size = Size(body * 0.85f, body * 0.85f),
            style = Stroke(width = unit * 0.026f, cap = StrokeCap.Round),
        )
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                start = Offset(left + body * 0.16f, top + body * 0.12f),
                end = Offset(left + body * 0.52f, top + body * 0.26f),
            ),
            topLeft = Offset(left + body * 0.16f, top + body * 0.11f),
            size = Size(body * 0.34f, body * 0.095f),
        )

        // Bord du verre : arête claire en haut à gauche, plus discrète en bas à droite.
        drawPath(
            path = bodyPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.88f),
                    Color.White.copy(alpha = 0.26f),
                    Color.White.copy(alpha = 0.10f),
                ),
                start = Offset(left, top),
                end = Offset(left + body, top + body),
            ),
            style = Stroke(width = unit * 0.014f),
        )
        drawPath(
            path = bodyPath,
            color = Color.White.copy(alpha = 0.10f),
            style = Stroke(width = unit * 0.006f),
        )

        // Caustique/reflet chaud sur le bord inférieur.
        drawArc(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFFFB340).copy(alpha = 0.58f),
                    Color(0xFFFFD37A).copy(alpha = 0.28f),
                    Color.Transparent,
                ),
                start = Offset(left + body * 0.15f, top + body * 0.9f),
                end = Offset(left + body * 0.9f, top + body * 0.75f),
            ),
            startAngle = 38f,
            sweepAngle = 108f,
            useCenter = false,
            topLeft = Offset(left + body * 0.075f, top + body * 0.075f),
            size = Size(body * 0.85f, body * 0.85f),
            style = Stroke(width = unit * 0.022f, cap = StrokeCap.Round),
        )
    }
}
