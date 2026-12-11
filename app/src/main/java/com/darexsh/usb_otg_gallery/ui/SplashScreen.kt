package com.darexsh.usb_otg_gallery.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darexsh.usb_otg_gallery.R
import kotlinx.coroutines.delay
import kotlin.math.min

private const val SPLASH_DURATION_MS = 2_400L
private val SplashBlue = Color(0xFF388BFF)
private val SplashCyan = Color(0xFF45E1F4)
private val PhotoPalettes = listOf(
    Color(0xFFFFCF9A) to Color(0xFF3E8991),
    Color(0xFF9DE3F3) to Color(0xFF386BA6),
    Color(0xFFFFD88B) to Color(0xFFDA7852),
    Color(0xFFB8E8D5) to Color(0xFF468C78),
    Color(0xFFB8D5F6) to Color(0xFF4F69A1),
    Color(0xFFF8C6D4) to Color(0xFFB36078),
    Color(0xFF9DE1DE) to Color(0xFF3B8A99),
    Color(0xFFFFD9A0) to Color(0xFFB7683D),
    Color(0xFFC9D2FF) to Color(0xFF615BA5)
)

@Composable
internal fun TransferSplashScreen(onFinished: () -> Unit) {
    var introVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        introVisible = true
        delay(SPLASH_DURATION_MS)
        onFinished()
    }

    val glowTransition = rememberInfiniteTransition(label = "splash-glow")
    val glowScale by glowTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow-scale"
    )
    val artworkAlpha by animateFloatAsState(
        targetValue = if (introVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 520, delayMillis = 80, easing = FastOutSlowInEasing),
        label = "artwork-alpha"
    )
    val artworkScale by animateFloatAsState(
        targetValue = if (introVisible) 1.05f else 0.90f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 230f),
        label = "artwork-scale"
    )
    val artworkOffset by animateFloatAsState(
        targetValue = if (introVisible) -8f else 24f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "artwork-offset"
    )
    val brandAlpha by animateFloatAsState(
        targetValue = if (introVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 440, delayMillis = 40, easing = FastOutSlowInEasing),
        label = "brand-alpha"
    )
    val footerAlpha by animateFloatAsState(
        targetValue = if (introVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 460, delayMillis = 590, easing = FastOutSlowInEasing),
        label = "footer-alpha"
    )
    val transferTransition = rememberInfiniteTransition(label = "photo-transfer")
    val transferProgress by transferTransition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.94f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "transfer-progress"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF07112F),
                        Color(0xFF0A1D49),
                        Color(0xFF0B2857),
                        Color(0xFF07152F)
                    )
                )
            )
    ) {
        val compact = maxHeight < 700.dp

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSplashGlow(glowScale)
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(if (compact) 0.58f else 0.66f)
                .align(Alignment.Center)
                .graphicsLayer {
                    alpha = artworkAlpha
                    scaleX = artworkScale
                    scaleY = artworkScale
                    translationY = artworkOffset.dp.toPx()
                }
        ) {
            drawTransferIllustration(transferProgress)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (compact) 30.dp else 52.dp)
                .graphicsLayer { alpha = brandAlpha }
        ) {
            Image(
                painter = painterResource(R.drawable.about_launcher_icon_round),
                contentDescription = null,
                modifier = Modifier
                    .size(if (compact) 42.dp else 48.dp)
                    .clip(CircleShape)
            )
            Text(
                text = stringResource(R.string.app_name),
                color = Color.White,
                fontSize = if (compact) 21.sp else 23.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 13.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = if (compact) 30.dp else 58.dp)
                .graphicsLayer { alpha = footerAlpha }
        ) {
            SourceTransferPill()
            Spacer(modifier = Modifier.height(if (compact) 12.dp else 16.dp))
            Text(
                text = stringResource(R.string.splash_tagline),
                color = Color.White,
                fontSize = if (compact) 17.sp else 19.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SourceTransferPill() {
    Surface(
        color = Color(0xFF061738).copy(alpha = 0.78f),
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.border(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.18f),
            shape = RoundedCornerShape(28.dp)
        )
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 19.dp, vertical = 10.dp)
        ) {
            Text(
                text = stringResource(R.string.internal_storage),
                color = Color(0xFFEAF4FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            BidirectionalTransferIcon()
            Text(
                text = stringResource(R.string.usb_tab),
                color = Color(0xFFEAF4FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun BidirectionalTransferIcon() {
    Canvas(modifier = Modifier.size(width = 24.dp, height = 18.dp)) {
        val centerY = size.height * 0.5f
        val leftTip = 2.dp.toPx()
        val rightTip = size.width - leftTip
        val headLength = 4.dp.toPx()
        val headHeight = 3.dp.toPx()
        val stroke = 2.dp.toPx()

        drawLine(
            color = SplashCyan,
            start = Offset(leftTip, centerY),
            end = Offset(rightTip, centerY),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = SplashCyan,
            start = Offset(leftTip, centerY),
            end = Offset(leftTip + headLength, centerY - headHeight),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = SplashCyan,
            start = Offset(leftTip, centerY),
            end = Offset(leftTip + headLength, centerY + headHeight),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = SplashCyan,
            start = Offset(rightTip, centerY),
            end = Offset(rightTip - headLength, centerY - headHeight),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = SplashCyan,
            start = Offset(rightTip, centerY),
            end = Offset(rightTip - headLength, centerY + headHeight),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSplashGlow(pulse: Float) {
    val center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.56f)
    val radius = size.maxDimension * 0.48f * pulse
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                SplashCyan.copy(alpha = 0.12f),
                SplashBlue.copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF37A8FF).copy(alpha = 0.07f), Color.Transparent),
            center = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.32f),
            radius = size.width * 0.46f
        ),
        radius = size.width * 0.46f,
        center = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.32f)
    )
}

private fun DrawScope.drawTransferIllustration(progress: Float) {
    val unit = min(size.width / (390f * density), size.height / (450f * density)) * density
    fun px(dp: Float) = dp * unit

    val artWidth = px(370f)
    val artHeight = px(430f)
    val artLeft = (size.width - artWidth) * 0.5f
    val artTop = (size.height - artHeight) * 0.5f

    val phoneX = artLeft + px(10f)
    val phoneY = artTop + px(45f)
    val phoneWidth = px(150f)
    val phoneHeight = px(322f)
    val phoneScreenX = phoneX + px(8f)
    val phoneScreenY = phoneY + px(8f)
    val phoneScreenWidth = phoneWidth - px(16f)
    val phoneScreenHeight = phoneHeight - px(16f)

    // Soft, controlled shadow keeps the illustration dimensional without a photo render.
    drawRoundRect(
        color = Color(0xFF020817).copy(alpha = 0.42f),
        topLeft = Offset(phoneX + px(5f), phoneY + px(9f)),
        size = Size(phoneWidth, phoneHeight),
        cornerRadius = CornerRadius(px(27f))
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF5EB8FF), Color(0xFF315ED0), Color(0xFF183B83)),
            start = Offset(phoneX, phoneY),
            end = Offset(phoneX + phoneWidth, phoneY + phoneHeight)
        ),
        topLeft = Offset(phoneX, phoneY),
        size = Size(phoneWidth, phoneHeight),
        cornerRadius = CornerRadius(px(27f))
    )
    drawRoundRect(
        color = Color(0xFF0A1530),
        topLeft = Offset(phoneX + px(3f), phoneY + px(3f)),
        size = Size(phoneWidth - px(6f), phoneHeight - px(6f)),
        cornerRadius = CornerRadius(px(24f))
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF11284D), Color(0xFF09172F)),
            startY = phoneScreenY,
            endY = phoneScreenY + phoneScreenHeight
        ),
        topLeft = Offset(phoneScreenX, phoneScreenY),
        size = Size(phoneScreenWidth, phoneScreenHeight),
        cornerRadius = CornerRadius(px(20f))
    )
    drawRoundRect(
        color = Color(0xFF92A8C6).copy(alpha = 0.68f),
        topLeft = Offset(phoneX + phoneWidth * 0.40f, phoneY + px(5f)),
        size = Size(phoneWidth * 0.20f, px(2.5f)),
        cornerRadius = CornerRadius(px(2f))
    )
    drawCircle(
        color = Color(0xFF54708F),
        radius = px(2.3f),
        center = Offset(phoneX + phoneWidth * 0.68f, phoneY + px(6f))
    )

    // Gallery tiles use a consistent illustrated landscape style, like miniature app content.
    val gridX = phoneScreenX + px(9f)
    val gridY = phoneScreenY + px(31f)
    val gridGapX = px(4f)
    val gridGapY = px(5f)
    val tileWidth = (phoneScreenWidth - px(18f) - gridGapX * 2f) / 3f
    val tileHeight = px(57f)
    repeat(12) { index ->
        val column = index % 3
        val row = index / 3
        val x = gridX + column * (tileWidth + gridGapX)
        val y = gridY + row * (tileHeight + gridGapY)
        drawMiniLandscape(x, y, tileWidth, tileHeight, index)
    }
    drawRoundRect(
        color = Color.White.copy(alpha = 0.62f),
        topLeft = Offset(phoneScreenX + phoneScreenWidth * 0.36f, phoneY + phoneHeight - px(13f)),
        size = Size(phoneScreenWidth * 0.28f, px(2.5f)),
        cornerRadius = CornerRadius(px(2f))
    )

    val driveX = artLeft + px(236f)
    val driveY = artTop + px(250f)
    val driveWidth = px(128f)
    val driveHeight = px(62f)
    val plugX = driveX - px(27f)
    val plugY = driveY + px(16f)
    val plugWidth = px(34f)
    val plugHeight = px(30f)

    val pathStart = Offset(phoneX + phoneWidth + px(10f), phoneY + phoneHeight * 0.74f)
    val pathEnd = Offset(plugX - px(14f), driveY + driveHeight * 0.5f)
    val controlOne = Offset(pathStart.x + px(8f), pathStart.y - px(4f))
    val controlTwo = Offset(pathEnd.x - px(8f), pathEnd.y - px(4f))
    val transferPath = Path().apply {
        moveTo(pathStart.x, pathStart.y)
        cubicTo(controlOne.x, controlOne.y, controlTwo.x, controlTwo.y, pathEnd.x, pathEnd.y)
    }
    drawPath(
        path = transferPath,
        color = SplashBlue.copy(alpha = 0.20f),
        style = Stroke(width = px(6f))
    )
    drawPath(
        path = transferPath,
        color = SplashCyan.copy(alpha = 0.88f),
        style = Stroke(width = px(2.2f))
    )

    drawRoundRect(
        color = Color(0xFF020817).copy(alpha = 0.40f),
        topLeft = Offset(driveX + px(3f), driveY + px(7f)),
        size = Size(driveWidth, driveHeight),
        cornerRadius = CornerRadius(px(18f))
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF2868CB), Color(0xFF174187), Color(0xFF0E2D63)),
            start = Offset(driveX, driveY),
            end = Offset(driveX + driveWidth, driveY + driveHeight)
        ),
        topLeft = Offset(driveX, driveY),
        size = Size(driveWidth, driveHeight),
        cornerRadius = CornerRadius(px(18f))
    )
    drawRoundRect(
        color = Color(0xFF8AC9FF).copy(alpha = 0.52f),
        topLeft = Offset(driveX + px(9f), driveY + px(6f)),
        size = Size(driveWidth - px(18f), px(1.5f)),
        cornerRadius = CornerRadius(px(1f))
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFE5F0FD), Color(0xFF91A9C6)),
            start = Offset(plugX, plugY),
            end = Offset(plugX + plugWidth, plugY + plugHeight)
        ),
        topLeft = Offset(plugX, plugY),
        size = Size(plugWidth, plugHeight),
        cornerRadius = CornerRadius(px(4f))
    )
    repeat(2) { pin ->
        drawRoundRect(
            color = Color(0xFF52657D),
            topLeft = Offset(plugX + px(8f + pin * 12f), plugY + px(5f)),
            size = Size(px(5f), px(5f)),
            cornerRadius = CornerRadius(px(1f))
        )
    }
    drawUsbGlyph(driveX + driveWidth * 0.54f, driveY + driveHeight * 0.53f, px(0.82f))
    drawCircle(
        color = Color(0xFF8DD9FF),
        radius = px(3f),
        center = Offset(driveX + driveWidth - px(13f), driveY + driveHeight * 0.5f)
    )

    val oneMinus = 1f - progress
    val cardCenter = Offset(
        oneMinus * oneMinus * oneMinus * pathStart.x +
            3f * oneMinus * oneMinus * progress * controlOne.x +
            3f * oneMinus * progress * progress * controlTwo.x +
            progress * progress * progress * pathEnd.x,
        oneMinus * oneMinus * oneMinus * pathStart.y +
            3f * oneMinus * oneMinus * progress * controlOne.y +
            3f * oneMinus * progress * progress * controlTwo.y +
            progress * progress * progress * pathEnd.y
    )
    val cardWidth = px(22f)
    val cardHeight = px(29f)
    drawRoundRect(
        color = Color(0xFF020817).copy(alpha = 0.30f),
        topLeft = Offset(cardCenter.x - cardWidth * 0.5f + px(2f), cardCenter.y - cardHeight * 0.5f + px(3f)),
        size = Size(cardWidth, cardHeight),
        cornerRadius = CornerRadius(px(5f))
    )
    drawMiniLandscape(
        cardCenter.x - cardWidth * 0.5f,
        cardCenter.y - cardHeight * 0.5f,
        cardWidth,
        cardHeight,
        2
    )
}

private fun DrawScope.drawMiniLandscape(x: Float, y: Float, width: Float, height: Float, index: Int) {
    val unit = density
    val palette = PhotoPalettes[index % PhotoPalettes.size]
    val bounds = Size(width, height)
    val corner = CornerRadius(5f * unit)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.first, palette.first.copy(alpha = 0.88f)),
            startY = y,
            endY = y + height
        ),
        topLeft = Offset(x, y),
        size = bounds,
        cornerRadius = corner
    )
    drawCircle(
        color = Color(0xFFFFF3CC).copy(alpha = 0.92f),
        radius = width * 0.105f,
        center = Offset(x + width * (0.69f - (index % 2) * 0.12f), y + height * 0.30f)
    )
    val backHill = Path().apply {
        moveTo(x, y + height * 0.78f)
        cubicTo(
            x + width * 0.28f, y + height * 0.42f,
            x + width * 0.42f, y + height * 0.77f,
            x + width * 0.61f, y + height * 0.57f
        )
        cubicTo(
            x + width * 0.78f, y + height * 0.40f,
            x + width * 0.87f, y + height * 0.65f,
            x + width, y + height * 0.51f
        )
        lineTo(x + width, y + height)
        lineTo(x, y + height)
        close()
    }
    drawPath(path = backHill, color = palette.second.copy(alpha = 0.66f))
    val frontHill = Path().apply {
        moveTo(x, y + height * 0.83f)
        cubicTo(
            x + width * 0.23f, y + height * 0.69f,
            x + width * 0.40f, y + height * 0.94f,
            x + width * 0.62f, y + height * 0.78f
        )
        cubicTo(
            x + width * 0.79f, y + height * 0.66f,
            x + width * 0.90f, y + height * 0.83f,
            x + width, y + height * 0.73f
        )
        lineTo(x + width, y + height)
        lineTo(x, y + height)
        close()
    }
    drawPath(path = frontHill, color = palette.second)
    drawRoundRect(
        color = Color.White.copy(alpha = 0.64f),
        topLeft = Offset(x, y),
        size = bounds,
        cornerRadius = corner,
        style = Stroke(width = 0.8f * unit)
    )
}

private fun DrawScope.drawUsbGlyph(centerX: Float, centerY: Float, unit: Float) {
    val color = SplashCyan.copy(alpha = 0.95f)
    val stemX = centerX
    drawLine(
        color,
        Offset(stemX, centerY + 9f * unit),
        Offset(stemX, centerY - 7f * unit),
        strokeWidth = 1.7f * unit
    )
    drawLine(
        color,
        Offset(stemX, centerY - 1f * unit),
        Offset(stemX - 7f * unit, centerY - 6f * unit),
        strokeWidth = 1.7f * unit
    )
    drawLine(
        color,
        Offset(stemX, centerY + 2f * unit),
        Offset(stemX + 7f * unit, centerY - 3f * unit),
        strokeWidth = 1.7f * unit
    )
    drawCircle(color, radius = 2f * unit, center = Offset(stemX, centerY - 9f * unit))
    drawCircle(color, radius = 1.8f * unit, center = Offset(stemX - 8f * unit, centerY - 7f * unit))
    drawRoundRect(
        color = color,
        topLeft = Offset(stemX + 5.5f * unit, centerY - 5f * unit),
        size = Size(4f * unit, 4f * unit),
        cornerRadius = CornerRadius(1f * unit)
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(stemX - 2.5f * unit, centerY + 6f * unit),
        size = Size(5f * unit, 4f * unit),
        cornerRadius = CornerRadius(2f * unit)
    )
}
