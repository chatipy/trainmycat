package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun CatGraphicSelector(type: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        when (type) {
            "litter" -> LitterBoxGraphic(Modifier.fillMaxSize())
            "clicker" -> ClickerTrainingGraphic(Modifier.fillMaxSize())
            "scratch" -> ScratchingPostGraphic(Modifier.fillMaxSize())
            "social" -> SocializationGraphic(Modifier.fillMaxSize())
            "leash" -> LeashAdventureGraphic(Modifier.fillMaxSize())
            else -> VetCatIllustration(Modifier.fillMaxSize())
        }
    }
}

@Composable
fun VetCatIllustration(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "tail_wag")
    val tailRotation by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tail_wag"
    )

    val eyeWink by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000
                1f at 0
                1f at 2800
                0.1f at 2900
                1f at 3000
            }
        ),
        label = "wink"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)

        // Draw background accent circle
        drawCircle(
            color = tertiaryColor.copy(alpha = 0.15f),
            radius = w.coerceAtMost(h) * 0.4f,
            center = Offset(w / 2, h / 2 + 10)
        )

        // 1. Draw Tail (Wagging)
        val tailPath = Path().apply {
            moveTo(center.x + w * 0.15f, center.y + h * 0.15f)
            quadraticBezierTo(
                center.x + w * 0.35f + (tailRotation * 0.8f), center.y - h * 0.15f,
                center.x + w * 0.3f + tailRotation, center.y - h * 0.25f
            )
        }
        drawPath(
            path = tailPath,
            color = secondaryColor,
            style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
        )

        // 2. Draw Body (Minimalist egg shape)
        drawOval(
            color = primaryColor,
            topLeft = Offset(center.x - w * 0.2f, center.y - h * 0.05f),
            size = Size(w * 0.4f, h * 0.35f)
        )

        // 3. Draw Cat Chest (White patch)
        drawOval(
            color = Color.White.copy(alpha = 0.8f),
            topLeft = Offset(center.x - w * 0.1f, center.y + h * 0.05f),
            size = Size(w * 0.2f, h * 0.2f)
        )

        // 4. Draw Head (Slightly larger oval)
        drawOval(
            color = primaryColor,
            topLeft = Offset(center.x - w * 0.22f, center.y - h * 0.22f),
            size = Size(w * 0.44f, h * 0.26f)
        )

        // 5. Draw Ears (Triangles)
        val leftEar = Path().apply {
            moveTo(center.x - w * 0.18f, center.y - h * 0.15f)
            lineTo(center.x - w * 0.24f, center.y - h * 0.34f)
            lineTo(center.x - w * 0.06f, center.y - h * 0.2f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(center.x + w * 0.18f, center.y - h * 0.15f)
            lineTo(center.x + w * 0.24f, center.y - h * 0.34f)
            lineTo(center.x + w * 0.06f, center.y - h * 0.2f)
            close()
        }
        drawPath(leftEar, primaryColor)
        drawPath(rightEar, primaryColor)

        // Ear Insets (Pinkish)
        val leftEarInset = Path().apply {
            moveTo(center.x - w * 0.16f, center.y - h * 0.16f)
            lineTo(center.x - w * 0.21f, center.y - h * 0.30f)
            lineTo(center.x - w * 0.08f, center.y - h * 0.19f)
            close()
        }
        val rightEarInset = Path().apply {
            moveTo(center.x + w * 0.16f, center.y - h * 0.16f)
            lineTo(center.x + w * 0.21f, center.y - h * 0.30f)
            lineTo(center.x + w * 0.08f, center.y - h * 0.19f)
            close()
        }
        drawPath(leftEarInset, Color(245, 160, 180))
        drawPath(rightEarInset, Color(245, 160, 180))

        // 6. Draw Eyes
        // Left Eye (Animated scale vertical for blinking)
        drawOval(
            color = Color.DarkGray,
            topLeft = Offset(center.x - w * 0.12f, center.y - h * 0.13f + (h * 0.02f * (1f - eyeWink))),
            size = Size(w * 0.05f, h * 0.05f * eyeWink)
        )
        // Right Eye
        drawOval(
            color = Color.DarkGray,
            topLeft = Offset(center.x + w * 0.07f, center.y - h * 0.13f),
            size = Size(w * 0.05f, h * 0.05f)
        )

        // Cute Blush circles
        drawCircle(
            color = Color(245, 140, 150, 120),
            radius = w * 0.03f,
            center = Offset(center.x - w * 0.13f, center.y - h * 0.08f)
        )
        drawCircle(
            color = Color(245, 140, 150, 120),
            radius = w * 0.03f,
            center = Offset(center.x + w * 0.13f, center.y - h * 0.08f)
        )

        // 7. Nose & Mouth (Pink Triangle)
        val nosePath = Path().apply {
            moveTo(center.x - w * 0.02f, center.y - h * 0.08f)
            lineTo(center.x + w * 0.02f, center.y - h * 0.08f)
            lineTo(center.x, center.y - h * 0.06f)
            close()
        }
        drawPath(nosePath, Color(245, 110, 130))

        // Whisker Lines
        drawLine(
            color = Color.DarkGray.copy(alpha = 0.5f),
            start = Offset(center.x - w * 0.1f, center.y - h * 0.06f),
            end = Offset(center.x - w * 0.22f, center.y - h * 0.08f),
            strokeWidth = 3f
        )
        drawLine(
            color = Color.DarkGray.copy(alpha = 0.5f),
            start = Offset(center.x - w * 0.1f, center.y - h * 0.04f),
            end = Offset(center.x - w * 0.24f, center.y - h * 0.04f),
            strokeWidth = 3f
        )
        drawLine(
            color = Color.DarkGray.copy(alpha = 0.5f),
            start = Offset(center.x + w * 0.1f, center.y - h * 0.06f),
            end = Offset(center.x + w * 0.22f, center.y - h * 0.08f),
            strokeWidth = 3f
        )
        drawLine(
            color = Color.DarkGray.copy(alpha = 0.5f),
            start = Offset(center.x + w * 0.1f, center.y - h * 0.04f),
            end = Offset(center.x + w * 0.24f, center.y - h * 0.04f),
            strokeWidth = 3f
        )

        // 8. Vet Accessory: Caring Heart collar or stethoscope
        // Draw cute Red Collar with a sparkly Gold Tag
        drawRoundRect(
            color = Color(220, 60, 60),
            topLeft = Offset(center.x - w * 0.13f, center.y - h * 0.01f),
            size = Size(w * 0.26f, h * 0.024f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawCircle(
            color = Color(240, 200, 30),
            radius = w * 0.035f,
            center = Offset(center.x, center.y + h * 0.03f)
        )
        // Red cross inside tag represent the health/veterinary care theme!
        drawLine(
            color = Color.White,
            start = Offset(center.x, center.y + h * 0.02f),
            end = Offset(center.x, center.y + h * 0.04f),
            strokeWidth = 4f
        )
        drawLine(
            color = Color.White,
            start = Offset(center.x - w * 0.015f, center.y + h * 0.03f),
            end = Offset(center.x + w * 0.015f, center.y + h * 0.03f),
            strokeWidth = 4f
        )
    }
}

@Composable
fun LitterBoxGraphic(modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)

        // Draw tidy background
        drawCircle(
            color = primaryColor.copy(alpha = 0.08f),
            radius = w.coerceAtMost(h) * 0.45f,
            center = center
        )

        // 1. Draw modern Litter Tray (rounded box trapezoid)
        val trayPath = Path().apply {
            moveTo(w * 0.18f, h * 0.58f)
            lineTo(w * 0.82f, h * 0.58f)
            lineTo(w * 0.88f, h * 0.78f)
            lineTo(w * 0.12f, h * 0.78f)
            close()
        }
        drawPath(trayPath, secondaryColor)

        // Draw inner sand level
        val sandPath = Path().apply {
            moveTo(w * 0.2f, h * 0.61f)
            lineTo(w * 0.8f, h * 0.61f)
            lineTo(w * 0.85f, h * 0.75f)
            lineTo(w * 0.15f, h * 0.75f)
            close()
        }
        drawPath(sandPath, Color(245, 230, 205))

        // Specks of clean litter
        drawCircle(Color(190, 180, 160), 4f, Offset(w * 0.35f, h * 0.68f))
        drawCircle(Color(190, 180, 160), 3f, Offset(w * 0.45f, h * 0.72f))
        drawCircle(Color(190, 180, 160), 4f, Offset(w * 0.55f, h * 0.65f))
        drawCircle(Color(190, 180, 160), 5f, Offset(w * 0.68f, h * 0.70f))

        // 2. Draw a cute cat inside the bag (popping up head)
        // Cat Head
        drawOval(
            color = tertiaryColor,
            topLeft = Offset(w * 0.38f, h * 0.38f),
            size = Size(w * 0.24f, h * 0.18f)
        )
        // Ears
        val le = Path().apply {
            moveTo(w * 0.40f, h * 0.42f)
            lineTo(w * 0.36f, h * 0.32f)
            lineTo(w * 0.46f, h * 0.40f)
            close()
        }
        val re = Path().apply {
            moveTo(w * 0.60f, h * 0.42f)
            lineTo(w * 0.64f, h * 0.32f)
            lineTo(w * 0.54f, h * 0.40f)
            close()
        }
        drawPath(le, tertiaryColor)
        drawPath(re, tertiaryColor)

        // Eyes
        drawCircle(Color.DarkGray, 5f, Offset(w * 0.45f, h * 0.47f))
        drawCircle(Color.DarkGray, 5f, Offset(w * 0.55f, h * 0.47f))

        // Nose
        drawCircle(Color(250, 150, 150), 4f, Offset(w * 0.5f, h * 0.51f))
    }
}

@Composable
fun ClickerTrainingGraphic(modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)

        // Background Circle
        drawCircle(
            color = secondaryColor.copy(alpha = 0.08f),
            radius = w.coerceAtMost(h) * 0.45f,
            center = center
        )

        // 1. Draw Handholding Clicker
        // Clicker Body (Blue pill shape)
        drawRoundRect(
            color = primaryColor,
            topLeft = Offset(w * 0.25f, h * 0.4f),
            size = Size(w * 0.3f, h * 0.16f),
            cornerRadius = CornerRadius(20f, 20f)
        )
        // Metallic trigger button (Yellow)
        drawCircle(
            color = Color(245, 190, 50),
            radius = w * 0.035f,
            center = Offset(w * 0.5f, h * 0.48f)
        )

        // Radiant clicking Soundwaves [CLICK! CLICK!]
        drawArc(
            color = Color(245, 190, 50),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(w * 0.54f, h * 0.38f),
            size = Size(w * 0.1f, h * 0.2f),
            style = Stroke(width = w * 0.012f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(245, 190, 50).copy(alpha = 0.6f),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(w * 0.62f, h * 0.33f),
            size = Size(w * 0.14f, h * 0.3f),
            style = Stroke(width = w * 0.012f, cap = StrokeCap.Round)
        )

        // 2. Draw Cat's paw reaching (High five)
        val pawPath = Path().apply {
            moveTo(w * 0.85f, h * 0.70f)
            quadraticBezierTo(w * 0.75f, h * 0.55f, w * 0.65f, h * 0.52f)
        }
        drawPath(
            pawPath,
            color = Color(240, 140, 70),
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
        )

        // Paw pad (pink)
        drawCircle(Color(250, 170, 180), w * 0.025f, Offset(w * 0.65f, h * 0.52f))
    }
}

@Composable
fun ScratchingPostGraphic(modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)

        // Circle outline
        drawCircle(
            color = primaryColor.copy(alpha = 0.07f),
            radius = w.coerceAtMost(h) * 0.45f,
            center = center
        )

        // 1. Wood base of post
        drawRoundRect(
            color = Color(160, 120, 90),
            topLeft = Offset(w * 0.25f, h * 0.76f),
            size = Size(w * 0.5f, h * 0.08f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // 2. Vertical sisal scratching post
        drawRoundRect(
            color = Color(230, 210, 175),
            topLeft = Offset(w * 0.43f, h * 0.25f),
            size = Size(w * 0.14f, h * 0.52f),
            cornerRadius = CornerRadius(5f, 5f)
        )

        // Post texture lines (represents wrapped rope)
        val stepsCount = 15
        val startY = h * 0.28f
        val endY = h * 0.75f
        val stepHeight = (endY - startY) / stepsCount
        for (i in 0 until stepsCount) {
            val ropeY = startY + i * stepHeight
            drawLine(
                color = Color(180, 160, 125),
                start = Offset(w * 0.43f, ropeY),
                end = Offset(w * 0.57f, ropeY),
                strokeWidth = 3f
            )
        }

        // Toy mouse hanging from post top
        drawLine(
            color = Color.Gray,
            start = Offset(w * 0.5f, h * 0.25f),
            end = Offset(w * 0.35f, h * 0.42f),
            strokeWidth = 4f
        )
        drawCircle(
            color = Color.LightGray,
            radius = w * 0.03f,
            center = Offset(w * 0.35f, h * 0.42f)
        )
        // Red ears for the mouse toy
        drawCircle(Color(250, 130, 130), 4f, Offset(w * 0.33f, h * 0.4f))

        // 3. Cat claws scratch visual lines on post
        drawLine(Color.White, Offset(w * 0.47f, h * 0.5f), Offset(w * 0.47f, h * 0.55f), 5f)
        drawLine(Color.White, Offset(w * 0.50f, h * 0.48f), Offset(w * 0.50f, h * 0.53f), 5f)
        drawLine(Color.White, Offset(w * 0.53f, h * 0.51f), Offset(w * 0.53f, h * 0.56f), 5f)
    }
}

@Composable
fun SocializationGraphic(modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)

        drawCircle(
            color = secondaryColor.copy(alpha = 0.08f),
            radius = w.coerceAtMost(h) * 0.45f,
            center = center
        )

        // Draw open carrier box
        drawRoundRect(
            color = primaryColor,
            topLeft = Offset(w * 0.28f, h * 0.42f),
            size = Size(w * 0.44f, h * 0.34f),
            cornerRadius = CornerRadius(20f, 20f)
        )
        // Front door opening
        drawCircle(
            color = Color.DarkGray,
            radius = w * 0.12f,
            center = Offset(w * 0.5f, h * 0.59f)
        )

        // Carrier handle on top
        drawArc(
            color = primaryColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.43f, h * 0.35f),
            size = Size(w * 0.14f, h * 0.14f),
            style = Stroke(width = w * 0.03f)
        )

        // Happy orange cat looking out
        drawCircle(
            color = Color(245, 150, 60),
            radius = w * 0.08f,
            center = Offset(w * 0.5f, h * 0.59f)
        )
        // Cat point ears
        val le = Path().apply {
            moveTo(w * 0.45f, h * 0.56f)
            lineTo(w * 0.42f, h * 0.49f)
            lineTo(w * 0.49f, h * 0.54f)
        }
        val re = Path().apply {
            moveTo(w * 0.55f, h * 0.56f)
            lineTo(w * 0.58f, h * 0.49f)
            lineTo(w * 0.51f, h * 0.54f)
        }
        drawPath(le, Color(245, 150, 60))
        drawPath(re, Color(245, 150, 60))

        // Sparkly hearts indicating safety socialization
        drawCircle(Color(250, 110, 130), 8f, Offset(w * 0.28f, h * 0.32f))
        drawCircle(Color(250, 110, 130), 12f, Offset(w * 0.72f, h * 0.35f))
        drawCircle(Color(250, 110, 130), 6f, Offset(w * 0.65f, h * 0.25f))
    }
}

@Composable
fun LeashAdventureGraphic(modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)

        // Ambient glow
        drawCircle(
            color = primaryColor.copy(alpha = 0.08f),
            radius = w.coerceAtMost(h) * 0.45f,
            center = center
        )

        // 1. Grassy ground lines at bottom
        drawArc(
            color = Color(110, 195, 110),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.15f, h * 0.65f),
            size = Size(w * 0.7f, h * 0.22f)
        )

        // 2. Cat traveler (white/grey)
        drawOval(
            color = Color.LightGray,
            topLeft = Offset(w * 0.35f, h * 0.45f),
            size = Size(w * 0.24f, h * 0.22f)
        )
        // Head
        drawCircle(
            color = Color.LightGray,
            radius = w * 0.07f,
            center = Offset(w * 0.52f, h * 0.42f)
        )
        // Pointy ears
        val ear1 = Path().apply {
            moveTo(w * 0.47f, h * 0.4f)
            lineTo(w * 0.45f, h * 0.33f)
            lineTo(w * 0.51f, h * 0.38f)
        }
        val ear2 = Path().apply {
            moveTo(w * 0.57f, h * 0.4f)
            lineTo(w * 0.59f, h * 0.33f)
            lineTo(w * 0.53f, h * 0.38f)
        }
        drawPath(ear1, Color.LightGray)
        drawPath(ear2, Color.LightGray)

        // 3. Harness (Teal) wrapped on cat body
        drawRoundRect(
            color = Color(30, 175, 165),
            topLeft = Offset(w * 0.38f, h * 0.49f),
            size = Size(w * 0.12f, h * 0.14f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // 4. Leash line looping out to the skies
        val leashPath = Path().apply {
            moveTo(w * 0.44f, h * 0.49f)
            quadraticBezierTo(w * 0.3f, h * 0.25f, w * 0.2f, h * 0.3f)
            quadraticBezierTo(w * 0.12f, h * 0.35f, w * 0.08f, h * 0.2f)
        }
        drawPath(
            leashPath,
            color = Color(30, 175, 165),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )

        // Little yellow flowers in the grass
        drawCircle(Color(250, 220, 50), 6f, Offset(w * 0.3f, h * 0.72f))
        drawCircle(Color(250, 220, 50), 8f, Offset(w * 0.7f, h * 0.74f))
        drawCircle(Color(250, 220, 50), 5f, Offset(w * 0.62f, h * 0.78f))
    }
}
