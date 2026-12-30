package com.kishan.arghya.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kishan.arghya.domain.LocalAppStrings
import kotlin.math.cos
import kotlin.math.sin

private val WarmPaperPlateBg = Color(0xFFFBF8F1)

@Composable
fun rememberDrawableResId(drawableName: String): Int {
    val context = LocalContext.current
    return remember(context, drawableName) {
        if (drawableName.isBlank()) 0
        else context.resources.getIdentifier(drawableName, "drawable", context.packageName)
    }
}

@Composable
fun ManuscriptZoomDialog(
    resId: Int,
    title: String,
    subtitle: String,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .clickable(onClick = onDismiss)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(20.dp),
                color = WarmPaperPlateBg,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2B2118),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF6B5846),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.closePreview,
                                tint = Color(0xFF2B2118)
                            )
                        }
                    }

                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = "$title manuscript plate",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 540.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(WarmPaperPlateBg)
                    )
                }
            }
        }
    }
}

/**
 * Displays a cropped Warm Paper manuscript illustration drawable when available
 * (via getIdentifier), with tap-to-zoom preview and automatic fallback to our
 * monoline Compose Canvas artwork for items without a PNG yet (e.g. 8 Uttara Mudras).
 */
@Composable
fun MudraArtwork(
    gestureType: String,
    mudraName: String,
    modifier: Modifier = Modifier,
    drawableName: String = "",
    zoomSubtitle: String = "",
    enableZoom: Boolean = true
) {
    val resId = rememberDrawableResId(drawableName)
    var showZoom by remember { mutableStateOf(false) }

    if (resId != 0) {
        Surface(
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .then(if (enableZoom) Modifier.clickable { showZoom = true } else Modifier)
                .semantics { contentDescription = "$mudraName manuscript illustration" },
            shape = RoundedCornerShape(14.dp),
            color = WarmPaperPlateBg,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = "$mudraName illustration",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                )
                if (enableZoom) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(3.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(WarmPaperPlateBg.copy(alpha = 0.85f))
                            .padding(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ZoomIn,
                            contentDescription = "Tap to zoom illustration",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
        if (showZoom) {
            ManuscriptZoomDialog(
                resId = resId,
                title = mudraName,
                subtitle = zoomSubtitle,
                onDismiss = { showZoom = false }
            )
        }
        return
    }

    val strokeColor = MaterialTheme.colorScheme.primary
    val accentFill = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    val guideColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val surfaceColor = MaterialTheme.colorScheme.background

    Surface(
        modifier = modifier.semantics { contentDescription = "$mudraName hand gesture illustration" },
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = minOf(size.width, size.height) * 0.42f
                val sw = (r * 0.085f).coerceIn(2.2f, 5.5f)
                val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val thinStroke = Stroke(width = sw * 0.65f, cap = StrokeCap.Round, join = StrokeJoin.Round)

                // Subtle sacred halo mandala ring
                drawCircle(
                    color = accentFill,
                    radius = r * 1.02f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = guideColor,
                    radius = r * 1.02f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.4f)
                )

                when (gestureType.lowercase()) {
                    "cup_open" -> drawCupOpen(cx, cy, r, strokeColor, accentFill, stroke)
                    "cup_closed" -> drawCupClosed(cx, cy, r, strokeColor, accentFill, stroke)
                    "spread_out" -> drawSpreadOut(cx, cy, r, strokeColor, stroke)
                    "palms_flat_open" -> drawPalmsFlatOpen(cx, cy, r, strokeColor, stroke)
                    "two_fingers" -> drawFingerGroup(cx, cy, r, 2, strokeColor, stroke)
                    "three_fingers" -> drawFingerGroup(cx, cy, r, 3, strokeColor, stroke)
                    "four_fingers" -> drawFingerGroup(cx, cy, r, 4, strokeColor, stroke)
                    "five_fingers" -> drawFiveDome(cx, cy, r, strokeColor, accentFill, stroke)
                    "six_crown" -> drawSixCrown(cx, cy, r, strokeColor, stroke)
                    "downward" -> drawDownward(cx, cy, r, strokeColor, stroke)
                    "anjali" -> drawAnjali(cx, cy, r, strokeColor, accentFill, stroke)
                    "chariot" -> drawChariot(cx, cy, r, strokeColor, stroke)
                    "linked_chain" -> drawLinkedChain(cx, cy, r, strokeColor, stroke)
                    "interlocked" -> drawInterlocked(cx, cy, r, strokeColor, stroke)
                    "facing_palms" -> drawFacingPalms(cx, cy, r, strokeColor, stroke)
                    "hanging" -> drawHanging(cx, cy, r, strokeColor, stroke)
                    "fist" -> drawFist(cx, cy, r, strokeColor, accentFill, stroke)
                    "fish" -> drawFish(cx, cy, r, strokeColor, accentFill, stroke)
                    "turtle" -> drawTurtle(cx, cy, r, strokeColor, accentFill, stroke)
                    "boar" -> drawBoar(cx, cy, r, strokeColor, accentFill, stroke)
                    "lion" -> drawLion(cx, cy, r, strokeColor, stroke)
                    "great_stride" -> drawGreatStride(cx, cy, r, strokeColor, stroke)
                    "mace" -> drawMace(cx, cy, r, strokeColor, accentFill, stroke)
                    "sprout" -> drawSprout(cx, cy, r, strokeColor, accentFill, stroke)
                    "surabhi" -> drawSurabhi(cx, cy, r, strokeColor, stroke)
                    "jnana" -> drawJnana(cx, cy, r, strokeColor, accentFill, stroke)
                    "chakra" -> drawChakra(cx, cy, r, strokeColor, thinStroke, stroke)
                    "yoni" -> drawYoni(cx, cy, r, strokeColor, accentFill, stroke)
                    "lotus" -> drawLotus(cx, cy, r, strokeColor, accentFill, stroke)
                    "linga" -> drawLinga(cx, cy, r, strokeColor, accentFill, stroke)
                    "niryana" -> drawNiryana(cx, cy, r, strokeColor, stroke)
                    else -> drawCupOpen(cx, cy, r, strokeColor, accentFill, stroke)
                }
            }
        }
    }
}

private fun DrawScope.drawPalmOutline(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    color: Color,
    stroke: Stroke
) {
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - w / 2f, cy - h / 2f),
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.35f, w * 0.35f),
        style = stroke
    )
}

private fun DrawScope.drawCupOpen(
    cx: Float,
    cy: Float,
    r: Float,
    c: Color,
    fill: Color,
    s: Stroke
) {
    val path = Path().apply {
        moveTo(cx - r * 0.78f, cy - r * 0.1f)
        quadraticTo(cx - r * 0.5f, cy + r * 0.68f, cx, cy + r * 0.68f)
        quadraticTo(cx + r * 0.5f, cy + r * 0.68f, cx + r * 0.78f, cy - r * 0.1f)
    }
    drawPath(path, fill)
    drawPath(path, c, style = s)
    // Open upward fingers on both sides
    for (dir in listOf(-1f, 1f)) {
        drawLine(c, Offset(cx + dir * r * 0.78f, cy - r * 0.1f), Offset(cx + dir * r * 0.86f, cy - r * 0.48f), s.width, StrokeCap.Round)
        drawLine(c, Offset(cx + dir * r * 0.55f, cy + r * 0.05f), Offset(cx + dir * r * 0.58f, cy - r * 0.42f), s.width, StrokeCap.Round)
    }
    // Radiance dot inside cup
    drawCircle(c, radius = r * 0.11f, center = Offset(cx, cy - r * 0.05f))
}

private fun DrawScope.drawCupClosed(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    drawOval(fill, topLeft = Offset(cx - r * 0.72f, cy - r * 0.45f), size = Size(r * 1.44f, r * 0.9f))
    drawOval(c, topLeft = Offset(cx - r * 0.72f, cy - r * 0.45f), size = Size(r * 1.44f, r * 0.9f), style = s)
    val rim = Path().apply {
        moveTo(cx - r * 0.68f, cy)
        quadraticTo(cx, cy + r * 0.25f, cx + r * 0.68f, cy)
    }
    drawPath(rim, c, style = s)
    drawCircle(c, radius = r * 0.08f, center = Offset(cx, cy - r * 0.14f))
}

private fun DrawScope.drawSpreadOut(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    for (dir in listOf(-1f, 1f)) {
        val px = cx + dir * r * 0.44f
        drawPalmOutline(px, cy + r * 0.12f, r * 0.36f, r * 0.56f, c, s)
        for (i in -1..1) {
            val fx = px + i * r * 0.11f
            drawLine(c, Offset(fx, cy - r * 0.16f), Offset(fx + dir * r * 0.04f, cy - r * 0.58f), s.width, StrokeCap.Round)
        }
    }
    drawLine(c, Offset(cx - r * 0.16f, cy + r * 0.1f), Offset(cx + r * 0.16f, cy + r * 0.1f), s.width * 0.7f, StrokeCap.Round)
}

private fun DrawScope.drawPalmsFlatOpen(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    for (dir in listOf(-1f, 1f)) {
        val px = cx + dir * r * 0.48f
        drawRoundRect(
            color = c,
            topLeft = Offset(px - r * 0.24f, cy - r * 0.02f),
            size = Size(r * 0.48f, r * 0.5f),
            cornerRadius = CornerRadius(r * 0.18f, r * 0.18f),
            style = s
        )
        listOf(-0.22f, -0.07f, 0.08f, 0.22f).forEach { dx ->
            drawLine(
                c,
                Offset(px + dx * r, cy - r * 0.02f),
                Offset(px + (dx + dir * 0.08f) * r, cy - r * 0.54f),
                s.width * 0.9f,
                StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawFingerGroup(cx: Float, cy: Float, r: Float, count: Int, c: Color, s: Stroke) {
    drawPalmOutline(cx, cy + r * 0.26f, r * 0.92f, r * 0.52f, c, s)
    val span = r * 0.68f
    val step = if (count > 1) span / (count - 1) else 0f
    for (i in 0 until count) {
        val x = cx - span / 2f + i * step
        drawLine(c, Offset(x, cy), Offset(x, cy - r * 0.56f), s.width * 1.05f, StrokeCap.Round)
        drawCircle(c, radius = s.width * 0.65f, center = Offset(x, cy - r * 0.58f))
    }
}

private fun DrawScope.drawFiveDome(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    val dome = Path().apply {
        moveTo(cx - r * 0.66f, cy + r * 0.48f)
        quadraticTo(cx - r * 0.62f, cy - r * 0.55f, cx, cy - r * 0.66f)
        quadraticTo(cx + r * 0.62f, cy - r * 0.55f, cx + r * 0.66f, cy + r * 0.48f)
    }
    drawPath(dome, fill)
    drawPath(dome, c, style = s)
    // Five ribs uniting at crown
    listOf(-0.42f, -0.2f, 0f, 0.2f, 0.42f).forEach { dx ->
        drawLine(c, Offset(cx + dx * r, cy + r * 0.46f), Offset(cx, cy - r * 0.64f), s.width * 0.7f, StrokeCap.Round)
    }
}

private fun DrawScope.drawSixCrown(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    drawFiveDome(cx, cy - r * 0.05f, r * 0.85f, c, Color.Transparent, s)
    for (dir in listOf(-1f, 1f)) {
        drawLine(
            c,
            Offset(cx + dir * r * 0.52f, cy + r * 0.22f),
            Offset(cx + dir * r * 0.72f, cy + r * 0.6f),
            s.width,
            StrokeCap.Round
        )
    }
}

private fun DrawScope.drawDownward(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    drawRoundRect(
        c,
        topLeft = Offset(cx - r * 0.58f, cy - r * 0.5f),
        size = Size(r * 1.16f, r * 0.42f),
        cornerRadius = CornerRadius(r * 0.16f, r * 0.16f),
        style = s
    )
    listOf(-0.42f, -0.21f, 0f, 0.21f, 0.42f).forEach { dx ->
        drawLine(c, Offset(cx + dx * r, cy - r * 0.08f), Offset(cx + dx * r, cy + r * 0.54f), s.width, StrokeCap.Round)
    }
}

private fun DrawScope.drawAnjali(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    val lotus = Path().apply {
        moveTo(cx, cy - r * 0.7f)
        cubicTo(cx + r * 0.48f, cy - r * 0.2f, cx + r * 0.48f, cy + r * 0.35f, cx, cy + r * 0.62f)
        cubicTo(cx - r * 0.48f, cy + r * 0.35f, cx - r * 0.48f, cy - r * 0.2f, cx, cy - r * 0.7f)
        close()
    }
    drawPath(lotus, fill)
    drawPath(lotus, c, style = s)
    drawLine(c, Offset(cx, cy - r * 0.68f), Offset(cx, cy + r * 0.62f), s.width * 0.75f, StrokeCap.Round)
}

private fun DrawScope.drawChariot(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    drawRoundRect(
        c,
        topLeft = Offset(cx - r * 0.6f, cy - r * 0.22f),
        size = Size(r * 1.2f, r * 0.56f),
        cornerRadius = CornerRadius(r * 0.2f, r * 0.2f),
        style = s
    )
    drawLine(c, Offset(cx, cy - r * 0.22f), Offset(cx, cy + r * 0.34f), s.width * 0.7f, StrokeCap.Round)
    // Extended thumbs & index arms
    drawLine(c, Offset(cx - r * 0.6f, cy - r * 0.02f), Offset(cx - r * 0.88f, cy - r * 0.42f), s.width, StrokeCap.Round)
    drawLine(c, Offset(cx + r * 0.6f, cy - r * 0.02f), Offset(cx + r * 0.88f, cy - r * 0.42f), s.width, StrokeCap.Round)
    drawCircle(c, radius = r * 0.14f, center = Offset(cx - r * 0.34f, cy + r * 0.5f), style = s)
    drawCircle(c, radius = r * 0.14f, center = Offset(cx + r * 0.34f, cy + r * 0.5f), style = s)
}

private fun DrawScope.drawLinkedChain(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    drawOval(c, topLeft = Offset(cx - r * 0.68f, cy - r * 0.28f), size = Size(r * 0.86f, r * 0.56f), style = s)
    drawOval(c, topLeft = Offset(cx - r * 0.18f, cy - r * 0.28f), size = Size(r * 0.86f, r * 0.56f), style = s)
}

private fun DrawScope.drawInterlocked(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    drawPalmOutline(cx - r * 0.22f, cy + r * 0.08f, r * 0.62f, r * 0.5f, c, s)
    drawPalmOutline(cx + r * 0.22f, cy + r * 0.08f, r * 0.62f, r * 0.5f, c, s)
    for (i in -2..2) {
        val x = cx + i * r * 0.18f
        drawLine(c, Offset(x, cy - r * 0.38f), Offset(x, cy + r * 0.02f), s.width * 0.9f, StrokeCap.Round)
    }
}

private fun DrawScope.drawFacingPalms(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    for (dir in listOf(-1f, 1f)) {
        val px = cx + dir * r * 0.42f
        drawLine(c, Offset(px, cy - r * 0.52f), Offset(px, cy + r * 0.52f), s.width * 1.4f, StrokeCap.Round)
        drawLine(c, Offset(px + dir * r * 0.14f, cy - r * 0.35f), Offset(px + dir * r * 0.14f, cy + r * 0.42f), s.width * 0.8f, StrokeCap.Round)
    }
    drawCircle(c, radius = r * 0.1f, center = Offset(cx, cy))
}

private fun DrawScope.drawHanging(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    for (dir in listOf(-1f, 1f)) {
        val px = cx + dir * r * 0.36f
        drawLine(c, Offset(px, cy - r * 0.62f), Offset(px, cy - r * 0.08f), s.width * 1.2f, StrokeCap.Round)
        drawRoundRect(
            c,
            topLeft = Offset(px - r * 0.16f, cy - r * 0.08f),
            size = Size(r * 0.32f, r * 0.62f),
            cornerRadius = CornerRadius(r * 0.14f, r * 0.14f),
            style = s
        )
    }
}

private fun DrawScope.drawFist(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    for (dir in listOf(-1f, 1f)) {
        val fx = cx + dir * r * 0.32f
        drawRoundRect(
            fill,
            topLeft = Offset(fx - r * 0.28f, cy - r * 0.22f),
            size = Size(r * 0.56f, r * 0.58f),
            cornerRadius = CornerRadius(r * 0.2f, r * 0.2f)
        )
        drawRoundRect(
            c,
            topLeft = Offset(fx - r * 0.28f, cy - r * 0.22f),
            size = Size(r * 0.56f, r * 0.58f),
            cornerRadius = CornerRadius(r * 0.2f, r * 0.2f),
            style = s
        )
        drawLine(c, Offset(fx - dir * r * 0.08f, cy - r * 0.22f), Offset(fx - dir * r * 0.08f, cy - r * 0.54f), s.width * 1.2f, StrokeCap.Round)
    }
}

private fun DrawScope.drawFish(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    val body = Path().apply {
        moveTo(cx, cy - r * 0.52f)
        quadraticTo(cx + r * 0.5f, cy, cx, cy + r * 0.52f)
        quadraticTo(cx - r * 0.5f, cy, cx, cy - r * 0.52f)
        close()
    }
    drawPath(body, fill)
    drawPath(body, c, style = s)
    // Thumbs outstretched as fins
    drawLine(c, Offset(cx - r * 0.32f, cy - r * 0.04f), Offset(cx - r * 0.82f, cy - r * 0.24f), s.width * 1.1f, StrokeCap.Round)
    drawLine(c, Offset(cx + r * 0.32f, cy - r * 0.04f), Offset(cx + r * 0.82f, cy - r * 0.24f), s.width * 1.1f, StrokeCap.Round)
    drawCircle(c, radius = r * 0.07f, center = Offset(cx, cy - r * 0.22f))
}

private fun DrawScope.drawTurtle(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    drawOval(fill, topLeft = Offset(cx - r * 0.54f, cy - r * 0.4f), size = Size(r * 1.08f, r * 0.8f))
    drawOval(c, topLeft = Offset(cx - r * 0.54f, cy - r * 0.4f), size = Size(r * 1.08f, r * 0.8f), style = s)
    drawCircle(c, radius = r * 0.14f, center = Offset(cx, cy - r * 0.54f), style = s)
    drawLine(c, Offset(cx - r * 0.48f, cy - r * 0.24f), Offset(cx - r * 0.72f, cy - r * 0.42f), s.width, StrokeCap.Round)
    drawLine(c, Offset(cx + r * 0.48f, cy - r * 0.24f), Offset(cx + r * 0.72f, cy - r * 0.42f), s.width, StrokeCap.Round)
    drawLine(c, Offset(cx - r * 0.46f, cy + r * 0.26f), Offset(cx - r * 0.68f, cy + r * 0.48f), s.width, StrokeCap.Round)
    drawLine(c, Offset(cx + r * 0.46f, cy + r * 0.26f), Offset(cx + r * 0.68f, cy + r * 0.48f), s.width, StrokeCap.Round)
}

private fun DrawScope.drawBoar(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    drawOval(fill, topLeft = Offset(cx - r * 0.62f, cy - r * 0.22f), size = Size(r * 1.24f, r * 0.64f))
    drawOval(c, topLeft = Offset(cx - r * 0.62f, cy - r * 0.22f), size = Size(r * 1.24f, r * 0.64f), style = s)
    // Uplifting tusk thumbs
    val tuskL = Path().apply {
        moveTo(cx - r * 0.34f, cy - r * 0.16f)
        quadraticTo(cx - r * 0.44f, cy - r * 0.62f, cx - r * 0.14f, cy - r * 0.66f)
    }
    drawPath(tuskL, c, style = s)
    val tuskR = Path().apply {
        moveTo(cx + r * 0.34f, cy - r * 0.16f)
        quadraticTo(cx + r * 0.44f, cy - r * 0.56f, cx + r * 0.14f, cy - r * 0.48f)
    }
    drawPath(tuskR, c, style = s)
}

private fun DrawScope.drawLion(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    for (dir in listOf(-1f, 1f)) {
        val hx = cx + dir * r * 0.44f
        drawArc(
            c,
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(hx - r * 0.32f, cy - r * 0.42f),
            size = Size(r * 0.64f, r * 0.64f),
            style = s
        )
        drawPalmOutline(hx, cy + r * 0.2f, r * 0.36f, r * 0.48f, c, s)
    }
}

private fun DrawScope.drawGreatStride(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    for (dir in listOf(-1f, 1f)) {
        val hx = cx + dir * r * 0.42f
        val startY = cy + r * 0.42f
        listOf(-0.2f, -0.06f, 0.08f, 0.2f).forEachIndexed { idx, a ->
            val angle = Math.toRadians((-90.0 + (a * 140.0 * dir)))
            val len = r * (0.72f + (if (idx == 1) 0.14f else 0f))
            drawLine(
                c,
                Offset(hx, startY),
                Offset(hx + (cos(angle) * len).toFloat(), startY + (sin(angle) * len).toFloat()),
                s.width * 0.9f,
                StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawMace(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    drawCircle(fill, radius = r * 0.36f, center = Offset(cx, cy - r * 0.28f))
    drawCircle(c, radius = r * 0.36f, center = Offset(cx, cy - r * 0.28f), style = s)
    drawRoundRect(
        c,
        topLeft = Offset(cx - r * 0.16f, cy + r * 0.08f),
        size = Size(r * 0.32f, r * 0.58f),
        cornerRadius = CornerRadius(r * 0.12f, r * 0.12f),
        style = s
    )
    drawLine(c, Offset(cx - r * 0.44f, cy + r * 0.22f), Offset(cx + r * 0.44f, cy + r * 0.22f), s.width, StrokeCap.Round)
}

private fun DrawScope.drawSprout(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    val leafL = Path().apply {
        moveTo(cx, cy + r * 0.54f)
        quadraticTo(cx - r * 0.72f, cy + r * 0.12f, cx - r * 0.52f, cy - r * 0.5f)
        quadraticTo(cx - r * 0.1f, cy - r * 0.14f, cx, cy + r * 0.54f)
        close()
    }
    val leafR = Path().apply {
        moveTo(cx, cy + r * 0.54f)
        quadraticTo(cx + r * 0.72f, cy + r * 0.12f, cx + r * 0.52f, cy - r * 0.5f)
        quadraticTo(cx + r * 0.1f, cy - r * 0.14f, cx, cy + r * 0.54f)
        close()
    }
    drawPath(leafL, fill)
    drawPath(leafR, fill)
    drawPath(leafL, c, style = s)
    drawPath(leafR, c, style = s)
    drawLine(c, Offset(cx, cy + r * 0.54f), Offset(cx, cy - r * 0.6f), s.width, StrokeCap.Round)
}

private fun DrawScope.drawSurabhi(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    // Crossing diagonals representing little->ring and index->middle tips
    drawLine(c, Offset(cx - r * 0.58f, cy - r * 0.32f), Offset(cx + r * 0.58f, cy + r * 0.1f), s.width, StrokeCap.Round)
    drawLine(c, Offset(cx + r * 0.58f, cy - r * 0.32f), Offset(cx - r * 0.58f, cy + r * 0.1f), s.width, StrokeCap.Round)
    drawLine(c, Offset(cx - r * 0.42f, cy + r * 0.08f), Offset(cx + r * 0.42f, cy + r * 0.52f), s.width, StrokeCap.Round)
    drawLine(c, Offset(cx + r * 0.42f, cy + r * 0.08f), Offset(cx - r * 0.42f, cy + r * 0.52f), s.width, StrokeCap.Round)
    drawCircle(c, radius = s.width * 1.1f, center = Offset(cx, cy - r * 0.12f))
    drawCircle(c, radius = s.width * 1.1f, center = Offset(cx, cy + r * 0.3f))
}

private fun DrawScope.drawJnana(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    // Thumb + index ring
    drawCircle(fill, radius = r * 0.25f, center = Offset(cx - r * 0.12f, cy - r * 0.06f))
    drawCircle(c, radius = r * 0.25f, center = Offset(cx - r * 0.12f, cy - r * 0.06f), style = s)
    // Three straight extended fingers
    listOf(0.18f, 0.38f, 0.56f).forEachIndexed { idx, dx ->
        drawLine(
            c,
            Offset(cx + dx * r, cy + r * 0.32f),
            Offset(cx + (dx + 0.06f) * r, cy - r * (0.56f - idx * 0.1f)),
            s.width,
            StrokeCap.Round
        )
    }
    drawLine(c, Offset(cx - r * 0.12f, cy + r * 0.19f), Offset(cx - r * 0.12f, cy + r * 0.56f), s.width, StrokeCap.Round)
}

private fun DrawScope.drawChakra(cx: Float, cy: Float, r: Float, c: Color, thin: Stroke, s: Stroke) {
    drawCircle(c, radius = r * 0.52f, center = Offset(cx, cy), style = s)
    drawCircle(c, radius = r * 0.16f, center = Offset(cx, cy), style = s)
    for (i in 0 until 8) {
        val angle = Math.toRadians(i * 45.0)
        drawLine(
            c,
            Offset(cx + (cos(angle) * r * 0.16f).toFloat(), cy + (sin(angle) * r * 0.16f).toFloat()),
            Offset(cx + (cos(angle) * r * 0.72f).toFloat(), cy + (sin(angle) * r * 0.72f).toFloat()),
            thin.width,
            StrokeCap.Round
        )
    }
}

private fun DrawScope.drawYoni(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    val diamond = Path().apply {
        moveTo(cx, cy - r * 0.64f)
        lineTo(cx + r * 0.58f, cy)
        lineTo(cx, cy + r * 0.64f)
        lineTo(cx - r * 0.58f, cy)
        close()
    }
    drawPath(diamond, fill)
    drawPath(diamond, c, style = s)
    val innerTri = Path().apply {
        moveTo(cx - r * 0.28f, cy - r * 0.14f)
        lineTo(cx + r * 0.28f, cy - r * 0.14f)
        lineTo(cx, cy + r * 0.34f)
        close()
    }
    drawPath(innerTri, c, style = s)
}

private fun DrawScope.drawLotus(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    val angles = listOf(-58.0, -28.0, 0.0, 28.0, 58.0)
    angles.forEach { deg ->
        val rad = Math.toRadians(deg - 90.0)
        val tipX = cx + (cos(rad) * r * 0.74f).toFloat()
        val tipY = cy + r * 0.3f + (sin(rad) * r * 0.9f).toFloat()
        val p = Path().apply {
            moveTo(cx, cy + r * 0.48f)
            quadraticTo(cx + (tipX - cx) * 0.5f - r * 0.12f, cy + r * 0.06f, tipX, tipY)
            quadraticTo(cx + (tipX - cx) * 0.5f + r * 0.12f, cy + r * 0.06f, cx, cy + r * 0.48f)
            close()
        }
        drawPath(p, fill)
        drawPath(p, c, style = s)
    }
}

private fun DrawScope.drawLinga(cx: Float, cy: Float, r: Float, c: Color, fill: Color, s: Stroke) {
    drawRoundRect(
        fill,
        topLeft = Offset(cx - r * 0.52f, cy + r * 0.04f),
        size = Size(r * 1.04f, r * 0.48f),
        cornerRadius = CornerRadius(r * 0.24f, r * 0.24f)
    )
    drawRoundRect(
        c,
        topLeft = Offset(cx - r * 0.52f, cy + r * 0.04f),
        size = Size(r * 1.04f, r * 0.48f),
        cornerRadius = CornerRadius(r * 0.24f, r * 0.24f),
        style = s
    )
    drawRoundRect(
        fill,
        topLeft = Offset(cx - r * 0.19f, cy - r * 0.62f),
        size = Size(r * 0.38f, r * 0.72f),
        cornerRadius = CornerRadius(r * 0.2f, r * 0.2f)
    )
    drawRoundRect(
        c,
        topLeft = Offset(cx - r * 0.19f, cy - r * 0.62f),
        size = Size(r * 0.38f, r * 0.72f),
        cornerRadius = CornerRadius(r * 0.2f, r * 0.2f),
        style = s
    )
}

private fun DrawScope.drawNiryana(cx: Float, cy: Float, r: Float, c: Color, s: Stroke) {
    for (dir in listOf(-1f, 1f)) {
        val arcPath = Path().apply {
            moveTo(cx + dir * r * 0.1f, cy + r * 0.38f)
            quadraticTo(cx + dir * r * 0.52f, cy - r * 0.02f, cx + dir * r * 0.72f, cy - r * 0.42f)
        }
        drawPath(arcPath, c, style = s)
        drawLine(c, Offset(cx + dir * r * 0.72f, cy - r * 0.42f), Offset(cx + dir * r * 0.48f, cy - r * 0.42f), s.width * 0.9f, StrokeCap.Round)
        drawLine(c, Offset(cx + dir * r * 0.72f, cy - r * 0.42f), Offset(cx + dir * r * 0.72f, cy - r * 0.18f), s.width * 0.9f, StrokeCap.Round)
    }
    drawCircle(c, radius = r * 0.12f, center = Offset(cx, cy + r * 0.36f))
}
