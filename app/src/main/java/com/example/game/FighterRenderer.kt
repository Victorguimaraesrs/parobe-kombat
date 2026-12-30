package com.example.game

import android.graphics.Bitmap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.data.BodyArchetype
import com.example.data.Fighter
import com.example.data.MemeAccessory
import com.example.data.ProjectileKind
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class FaceMood {
    NORMAL,
    ATTACK,
    HURT,
    TAUNT,
    KO,
    WIN
}

private val Ink = Color(0xFF070812)
private val SkinTone = Color(0xFFFFD1A9)

fun DrawScope.drawFighterHead(
    fighter: Fighter,
    center: Offset,
    radius: Float,
    mood: FaceMood = FaceMood.NORMAL,
    photoOverride: Bitmap? = null,
    headScaleOverride: Float? = null,
    headOffsetXOverride: Float? = null,
    headOffsetYOverride: Float? = null
) {
    // Aura behind head if equipped
    if (fighter.accessory == MemeAccessory.SUPER_AURA) {
        val auraColor = if (mood == FaceMood.ATTACK) Color(0xFFFFEA00) else Color(0xFF00E5FF)
        for (i in 0 until 10) {
            val ang = (i * 36f) * (Math.PI / 180.0)
            val tipR = radius * (if (i % 2 == 0) 1.52f else 1.24f)
            val p = Path().apply {
                moveTo(center.x + (cos(ang - 0.22) * radius * 0.9f).toFloat(), center.y + (sin(ang - 0.22) * radius * 0.9f).toFloat())
                lineTo(center.x + (cos(ang) * tipR).toFloat(), center.y + (sin(ang) * tipR).toFloat())
                lineTo(center.x + (cos(ang + 0.22) * radius * 0.9f).toFloat(), center.y + (sin(ang + 0.22) * radius * 0.9f).toFloat())
                close()
            }
            drawPath(p, auraColor.copy(alpha = 0.85f))
            drawPath(p, Ink, style = Stroke(width = 2.5f))
        }
    }

    // Thick comic border
    drawCircle(Ink, radius + radius * 0.14f, center)
    drawCircle(
        color = when (mood) {
            FaceMood.HURT -> Color(0xFFFF3B30)
            FaceMood.ATTACK -> Color(0xFFFFD23F)
            FaceMood.WIN -> Color(0xFF34F58C)
            else -> fighter.archetype.accentColor
        },
        radius = radius + radius * 0.06f,
        center = center
    )

    val clip = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                center.x - radius,
                center.y - radius,
                center.x + radius,
                center.y + radius
            )
        )
    }

    clipPath(clip) {
        val photo = photoOverride ?: PhotoStorage.loadCachedBitmap(fighter.photoPath)
        if (photo != null && !photo.isRecycled) {
            val hScale = headScaleOverride ?: fighter.headScale
            val hOffX = headOffsetXOverride ?: fighter.headOffsetX
            val hOffY = headOffsetYOverride ?: fighter.headOffsetY
            val baseScale = (radius * 2f) / min(photo.width, photo.height).toFloat()
            val finalScale = baseScale * hScale.coerceIn(0.6f, 3.0f)
            val drawW = (photo.width * finalScale).toInt().coerceAtLeast(1)
            val drawH = (photo.height * finalScale).toInt().coerceAtLeast(1)
            val left = (center.x - drawW / 2f + hOffX * radius).toInt()
            val top = (center.y - drawH / 2f + hOffY * radius).toInt()

            drawImage(
                image = photo.asImageBitmap(),
                dstOffset = IntOffset(left, top),
                dstSize = IntSize(drawW, drawH)
            )
            // Subtle impact tint
            if (mood == FaceMood.HURT) {
                drawCircle(Color(0x55FF2A2A), radius, center)
            }
        } else {
            drawBuiltInMemeFace(fighter.defaultAvatarIndex, center, radius, mood)
        }
    }

    // Accessories rendered on top of real photo or comic face!
    when (fighter.accessory) {
        MemeAccessory.THUG_GLASSES -> drawThugGlasses(center, radius)
        MemeAccessory.ANGRY_BROWS -> drawAngryBrows(center, radius)
        MemeAccessory.MUSTACHE -> drawEpicMustache(center, radius)
        MemeAccessory.STRAW_HAT -> drawPartyHat(center, radius)
        MemeAccessory.NONE, MemeAccessory.SUPER_AURA -> Unit
    }

    // Hurt sweat drops or KO X-eyes overlay for real photos too
    if (mood == FaceMood.KO && fighter.photoPath != null) {
        val xSize = radius * 0.18f
        val leftEye = Offset(center.x - radius * 0.30f, center.y - radius * 0.1f)
        val rightEye = Offset(center.x + radius * 0.30f, center.y - radius * 0.1f)
        listOf(leftEye, rightEye).forEach { e ->
            drawLine(Color(0xFFFF3B30), Offset(e.x - xSize, e.y - xSize), Offset(e.x + xSize, e.y + xSize), strokeWidth = radius * 0.11f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF3B30), Offset(e.x + xSize, e.y - xSize), Offset(e.x - xSize, e.y + xSize), strokeWidth = radius * 0.11f, cap = StrokeCap.Round)
        }
    }
    if (mood == FaceMood.HURT) {
        // Comic flying tear / sweat
        drawOval(
            color = Color(0xFF40C4FF),
            topLeft = Offset(center.x - radius * 1.1f, center.y - radius * 0.1f),
            size = Size(radius * 0.32f, radius * 0.22f)
        )
        drawOval(
            color = Color(0xFF40C4FF),
            topLeft = Offset(center.x + radius * 0.8f, center.y - radius * 0.2f),
            size = Size(radius * 0.28f, radius * 0.2f)
        )
    }
}

private fun DrawScope.drawBuiltInMemeFace(
    index: Int,
    center: Offset,
    r: Float,
    mood: FaceMood
) {
    val bgColor = when (index % 7) {
        0 -> Color(0xFFFFB74D)
        1 -> Color(0xFFF48FB1)
        2 -> Color(0xFF4FC3F7)
        3 -> Color(0xFF81C784)
        4 -> Color(0xFF7C4DFF) // Diego DJ neon purple
        5 -> Color(0xFFFF5252) // Serginho Moto Boy red
        else -> Color(0xFF3F51B5) // Vereador Alessandro royal blue
    }
    val skinColor = when (index % 7) {
        0 -> Color(0xFFF5B88E)
        1 -> Color(0xFFFFDFC4)
        2 -> Color(0xFFE8B088)
        3 -> Color(0xFFC98A63)
        4 -> Color(0xFFEBB48F)
        5 -> Color(0xFFE0A47A)
        else -> Color(0xFFF2C29B)
    }
    drawRect(bgColor, Offset(center.x - r, center.y - r), Size(r * 2f, r * 2f))

    // Hair / headwear base
    when (index % 7) {
        0 -> { // Zé do Espeto spiky hair + bandana
            drawCircle(Color(0xFF2B1B17), r * 0.82f, Offset(center.x, center.y - r * 0.18f))
            drawCircle(skinColor, r * 0.78f, Offset(center.x, center.y + r * 0.08f))
            drawRect(Color(0xFFFF3B30), Offset(center.x - r * 0.85f, center.y - r * 0.56f), Size(r * 1.7f, r * 0.22f))
        }
        1 -> { // Dona Clô curly hair bun
            drawCircle(Color(0xFF5D4037), r * 0.9f, Offset(center.x, center.y - r * 0.15f))
            drawCircle(Color(0xFF5D4037), r * 0.36f, Offset(center.x, center.y - r * 0.78f))
            drawCircle(skinColor, r * 0.74f, Offset(center.x, center.y + r * 0.1f))
            // Pearl earrings
            drawCircle(Color.White, r * 0.11f, Offset(center.x - r * 0.7f, center.y + r * 0.26f))
            drawCircle(Color.White, r * 0.11f, Offset(center.x + r * 0.7f, center.y + r * 0.26f))
        }
        2 -> { // Beto Faria slick hair
            drawCircle(skinColor, r * 0.78f, Offset(center.x, center.y + r * 0.08f))
            val hair = Path().apply {
                moveTo(center.x - r * 0.78f, center.y - r * 0.1f)
                quadraticTo(center.x - r * 0.1f, center.y - r * 1.1f, center.x + r * 0.82f, center.y - r * 0.3f)
                lineTo(center.x + r * 0.72f, center.y - r * 0.58f)
                quadraticTo(center.x, center.y - r * 1.0f, center.x - r * 0.82f, center.y - r * 0.3f)
                close()
            }
            drawPath(hair, Color(0xFF212121))
        }
        3 -> { // Monstro Gema bald + thick chin
            drawCircle(skinColor, r * 0.82f, Offset(center.x, center.y + r * 0.06f))
            drawRect(Color(0xFF34F58C), Offset(center.x - r * 0.84f, center.y - r * 0.58f), Size(r * 1.68f, r * 0.18f))
        }
        4 -> { // DIEGO DJ: spiky hair + big cyan headphones + neon visor
            drawCircle(skinColor, r * 0.76f, Offset(center.x, center.y + r * 0.1f))
            // Spiky hair top
            drawArc(Color(0xFF1A1A2E), 180f, 180f, true, Offset(center.x - r * 0.74f, center.y - r * 0.78f), Size(r * 1.48f, r * 0.92f))
            // Headphone band
            drawArc(Color(0xFF00E5FF), 190f, 160f, false, Offset(center.x - r * 0.82f, center.y - r * 0.86f), Size(r * 1.64f, r * 1.3f), style = Stroke(r * 0.14f, cap = StrokeCap.Round))
            // Left & right ear cups
            drawRoundRect(Color(0xFFFF4FD8), Offset(center.x - r * 0.94f, center.y - r * 0.25f), Size(r * 0.32f, r * 0.62f), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFFFF4FD8), Offset(center.x + r * 0.62f, center.y - r * 0.25f), Size(r * 0.32f, r * 0.62f), CornerRadius(12f, 12f))
            drawRoundRect(Ink, Offset(center.x - r * 0.94f, center.y - r * 0.25f), Size(r * 0.32f, r * 0.62f), CornerRadius(12f, 12f), style = Stroke(3.5f))
            drawRoundRect(Ink, Offset(center.x + r * 0.62f, center.y - r * 0.25f), Size(r * 0.32f, r * 0.62f), CornerRadius(12f, 12f), style = Stroke(3.5f))
        }
        5 -> { // SERGINHO MOTO BOY: delivery helmet + yellow racing stripe + visor
            drawCircle(Color(0xFFFF3B30), r * 0.88f, Offset(center.x, center.y - r * 0.02f))
            drawRect(Color(0xFFFFD23F), Offset(center.x - r * 0.16f, center.y - r * 0.9f), Size(r * 0.32f, r * 0.42f))
            drawCircle(skinColor, r * 0.66f, Offset(center.x, center.y + r * 0.12f))
            // Helmet visor lip
            drawArc(Color(0xFF00E5FF).copy(alpha = 0.72f), 195f, 150f, true, Offset(center.x - r * 0.78f, center.y - r * 0.56f), Size(r * 1.56f, r * 0.68f))
            drawArc(Ink, 195f, 150f, true, Offset(center.x - r * 0.78f, center.y - r * 0.56f), Size(r * 1.56f, r * 0.68f), style = Stroke(3.5f))
        }
        else -> { // VEREADOR ALESSANDRO: sharp parted hair + suit collar + gold pin
            drawCircle(skinColor, r * 0.78f, Offset(center.x, center.y + r * 0.08f))
            // Slick politician hair
            drawArc(Color(0xFF2D2424), 175f, 190f, true, Offset(center.x - r * 0.78f, center.y - r * 0.82f), Size(r * 1.56f, r * 0.94f))
            drawLine(Color(0xFF5D4037), Offset(center.x - r * 0.3f, center.y - r * 0.72f), Offset(center.x + r * 0.35f, center.y - r * 0.54f), strokeWidth = r * 0.06f)
            // White collar tip + gold lapel dot
            drawCircle(Color(0xFFFFD23F), r * 0.14f, Offset(center.x + r * 0.52f, center.y + r * 0.66f))
            drawCircle(Ink, r * 0.14f, Offset(center.x + r * 0.52f, center.y + r * 0.66f), style = Stroke(2.5f))
        }
    }

    // Funny expressive eyes
    val lx = center.x - r * 0.28f
    val rx = center.x + r * 0.28f
    val ey = center.y - r * 0.06f
    if (mood == FaceMood.KO) {
        val xs = r * 0.16f
        listOf(Offset(lx, ey), Offset(rx, ey)).forEach { e ->
            drawLine(Ink, Offset(e.x - xs, e.y - xs), Offset(e.x + xs, e.y + xs), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
            drawLine(Ink, Offset(e.x + xs, e.y - xs), Offset(e.x - xs, e.y + xs), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
        }
    } else {
        val eyeR = if (mood == FaceMood.HURT) r * 0.22f else r * 0.17f
        drawCircle(Color.White, eyeR, Offset(lx, ey))
        drawCircle(Color.White, eyeR, Offset(rx, ey))
        drawCircle(Ink, eyeR, Offset(lx, ey), style = Stroke(r * 0.05f))
        drawCircle(Ink, eyeR, Offset(rx, ey), style = Stroke(r * 0.05f))
        val pupilOffset = if (mood == FaceMood.TAUNT) r * 0.06f else 0f
        drawCircle(Ink, r * 0.08f, Offset(lx + pupilOffset, ey))
        drawCircle(Ink, r * 0.08f, Offset(rx - pupilOffset, ey))
    }

    // Cheeks
    drawOval(Color(0x44FF3B30), Offset(center.x - r * 0.58f, center.y + r * 0.1f), Size(r * 0.24f, r * 0.14f))
    drawOval(Color(0x44FF3B30), Offset(center.x + r * 0.34f, center.y + r * 0.1f), Size(r * 0.24f, r * 0.14f))

    // Expressive meme mouth
    when (mood) {
        FaceMood.ATTACK -> {
            drawOval(Color(0xFFB71C1C), Offset(center.x - r * 0.3f, center.y + r * 0.18f), Size(r * 0.6f, r * 0.36f))
            drawRect(Color.White, Offset(center.x - r * 0.22f, center.y + r * 0.19f), Size(r * 0.44f, r * 0.1f))
            drawOval(Ink, Offset(center.x - r * 0.3f, center.y + r * 0.18f), Size(r * 0.6f, r * 0.36f), style = Stroke(r * 0.06f))
        }
        FaceMood.HURT -> {
            drawOval(Color(0xFFB71C1C), Offset(center.x - r * 0.2f, center.y + r * 0.22f), Size(r * 0.4f, r * 0.36f))
            drawOval(Ink, Offset(center.x - r * 0.2f, center.y + r * 0.22f), Size(r * 0.4f, r * 0.36f), style = Stroke(r * 0.06f))
        }
        FaceMood.KO -> {
            drawLine(Ink, Offset(center.x - r * 0.25f, center.y + r * 0.34f), Offset(center.x + r * 0.25f, center.y + r * 0.34f), r * 0.07f, cap = StrokeCap.Round)
            drawOval(Color(0xFFFF5252), Offset(center.x + r * 0.02f, center.y + r * 0.34f), Size(r * 0.16f, r * 0.2f))
        }
        FaceMood.WIN, FaceMood.TAUNT -> {
            drawArc(
                color = Color.White,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - r * 0.34f, center.y + r * 0.14f),
                size = Size(r * 0.68f, r * 0.4f)
            )
            drawArc(
                color = Ink,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - r * 0.34f, center.y + r * 0.14f),
                size = Size(r * 0.68f, r * 0.4f),
                style = Stroke(r * 0.06f)
            )
        }
        FaceMood.NORMAL -> {
            drawArc(
                color = Ink,
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(center.x - r * 0.28f, center.y + r * 0.14f),
                size = Size(r * 0.56f, r * 0.28f),
                style = Stroke(r * 0.07f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawThugGlasses(c: Offset, r: Float) {
    val barY = c.y - r * 0.22f
    val h = r * 0.25f
    drawRoundRect(Ink, Offset(c.x - r * 0.78f, barY), Size(r * 1.56f, h), CornerRadius(4f, 4f))
    // White pixel glare
    drawRect(Color.White, Offset(c.x - r * 0.52f, barY + h * 0.18f), Size(r * 0.12f, h * 0.26f))
    drawRect(Color.White, Offset(c.x - r * 0.4f, barY + h * 0.44f), Size(r * 0.1f, h * 0.24f))
    drawRect(Color.White, Offset(c.x + r * 0.22f, barY + h * 0.18f), Size(r * 0.12f, h * 0.26f))
    drawRect(Color.White, Offset(c.x + r * 0.34f, barY + h * 0.44f), Size(r * 0.1f, h * 0.24f))
}

private fun DrawScope.drawAngryBrows(c: Offset, r: Float) {
    drawLine(Ink, Offset(c.x - r * 0.56f, c.y - r * 0.44f), Offset(c.x - r * 0.06f, c.y - r * 0.18f), r * 0.14f, cap = StrokeCap.Round)
    drawLine(Ink, Offset(c.x + r * 0.56f, c.y - r * 0.44f), Offset(c.x + r * 0.06f, c.y - r * 0.18f), r * 0.14f, cap = StrokeCap.Round)
}

private fun DrawScope.drawEpicMustache(c: Offset, r: Float) {
    val p = Path().apply {
        moveTo(c.x, c.y + r * 0.22f)
        cubicTo(c.x - r * 0.24f, c.y + r * 0.08f, c.x - r * 0.58f, c.y + r * 0.46f, c.x - r * 0.68f, c.y + r * 0.24f)
        cubicTo(c.x - r * 0.48f, c.y + r * 0.56f, c.x - r * 0.14f, c.y + r * 0.44f, c.x, c.y + r * 0.34f)
        cubicTo(c.x + r * 0.14f, c.y + r * 0.44f, c.x + r * 0.48f, c.y + r * 0.56f, c.x + r * 0.68f, c.y + r * 0.24f)
        cubicTo(c.x + r * 0.58f, c.y + r * 0.46f, c.x + r * 0.24f, c.y + r * 0.08f, c.x, c.y + r * 0.22f)
        close()
    }
    drawPath(p, Color(0xFF2B1B17))
    drawPath(p, Ink, style = Stroke(2.5f, join = StrokeJoin.Round))
}

private fun DrawScope.drawPartyHat(c: Offset, r: Float) {
    val p = Path().apply {
        moveTo(c.x - r * 0.56f, c.y - r * 0.72f)
        lineTo(c.x + r * 0.06f, c.y - r * 1.62f)
        lineTo(c.x + r * 0.6f, c.y - r * 0.68f)
        close()
    }
    drawPath(p, Color(0xFFFFD23F))
    drawPath(p, Ink, style = Stroke(4f, join = StrokeJoin.Round))
    drawCircle(Color(0xFFFF3B30), r * 0.18f, Offset(c.x + r * 0.06f, c.y - r * 1.64f))
    drawCircle(Ink, r * 0.18f, Offset(c.x + r * 0.06f, c.y - r * 1.64f), style = Stroke(3.5f))
}

/**
 * Draws the full articulated cartoon Street Fighter body + bobbing photo/meme head.
 */
fun DrawScope.drawArenaFighter(
    fighter: Fighter,
    footX: Float,
    footY: Float,
    facingRight: Boolean,
    scaleUnit: Float,
    animTime: Float,
    moveState: FighterAction,
    stateProgress: Float,
    mood: FaceMood,
    isHitFlash: Boolean
) {
    val arch = fighter.archetype
    val dir = if (facingRight) 1f else -1f

    // Ground shadow
    drawOval(
        color = Color(0x66070812),
        topLeft = Offset(footX - scaleUnit * 0.55f, footY - scaleUnit * 0.10f),
        size = Size(scaleUnit * 1.1f, scaleUnit * 0.22f)
    )

    val idleBob = sin(animTime * 6f) * scaleUnit * 0.04f
    val walkSwing = if (moveState == FighterAction.WALK) sin(animTime * 16f) else 0f
    val tauntBounce = if (moveState == FighterAction.TAUNT) sin(animTime * 22f) * scaleUnit * 0.12f else 0f

    val bodyTilt = when (moveState) {
        FighterAction.PUNCH -> 14f * dir
        FighterAction.KICK -> -12f * dir
        FighterAction.SPECIAL -> 20f * dir
        FighterAction.HURT -> -24f * dir
        FighterAction.KO -> -86f * dir
        FighterAction.TAUNT -> sin(animTime * 20f) * 14f
        FighterAction.BLOCK -> -8f * dir
        else -> 0f
    }

    val koDrop = if (moveState == FighterAction.KO) scaleUnit * 0.22f else 0f
    val crouchDrop = if (moveState == FighterAction.BLOCK) scaleUnit * 0.16f else 0f

    translate(left = footX, top = footY - koDrop) {
        rotate(degrees = bodyTilt, pivot = Offset(0f, -scaleUnit * 0.35f)) {
            scale(scaleX = dir, scaleY = 1f, pivot = Offset.Zero) {
                val torsoWidth = if (arch == BodyArchetype.MAROMBA) scaleUnit * 0.78f else scaleUnit * 0.60f
                val torsoHeight = scaleUnit * 0.78f
                val hipY = -scaleUnit * 0.68f + crouchDrop + idleBob - tauntBounce
                val shoulderY = hipY - torsoHeight + scaleUnit * 0.08f

                // Legs
                val leftLegAngle = when (moveState) {
                    FighterAction.WALK -> walkSwing * 28f
                    FighterAction.JUMP -> -22f
                    FighterAction.KICK -> -12f
                    else -> -8f
                }
                val rightLegAngle = when (moveState) {
                    FighterAction.WALK -> -walkSwing * 28f
                    FighterAction.JUMP -> 26f
                    FighterAction.KICK -> -88f * sin(stateProgress * Math.PI).toFloat().coerceAtLeast(0.45f)
                    else -> 12f
                }

                // Back leg
                rotate(leftLegAngle, Offset(-scaleUnit * 0.14f, hipY)) {
                    drawRoundRect(
                        color = arch.pantsColor,
                        topLeft = Offset(-scaleUnit * 0.26f, hipY),
                        size = Size(scaleUnit * 0.24f, scaleUnit * 0.62f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(Ink, Offset(-scaleUnit * 0.26f, hipY), Size(scaleUnit * 0.24f, scaleUnit * 0.62f), CornerRadius(12f, 12f), style = Stroke(4f))
                    // Shoe / sandal
                    drawOval(arch.accentColor, Offset(-scaleUnit * 0.28f, hipY + scaleUnit * 0.54f), Size(scaleUnit * 0.36f, scaleUnit * 0.18f))
                    drawOval(Ink, Offset(-scaleUnit * 0.28f, hipY + scaleUnit * 0.54f), Size(scaleUnit * 0.36f, scaleUnit * 0.18f), style = Stroke(3.5f))
                }

                // Front leg (kicking leg stretches comically!)
                val kickStretch = if (moveState == FighterAction.KICK) 1.38f else 1f
                rotate(rightLegAngle, Offset(scaleUnit * 0.14f, hipY)) {
                    drawRoundRect(
                        color = arch.pantsColor,
                        topLeft = Offset(scaleUnit * 0.02f, hipY),
                        size = Size(scaleUnit * 0.26f, scaleUnit * 0.62f * kickStretch),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(Ink, Offset(scaleUnit * 0.02f, hipY), Size(scaleUnit * 0.26f, scaleUnit * 0.62f * kickStretch), CornerRadius(12f, 12f), style = Stroke(4f))
                    val shoeY = hipY + scaleUnit * 0.54f * kickStretch
                    drawOval(arch.accentColor, Offset(0f, shoeY), Size(scaleUnit * 0.40f, scaleUnit * 0.20f))
                    drawOval(Ink, Offset(0f, shoeY), Size(scaleUnit * 0.40f, scaleUnit * 0.20f), style = Stroke(4f))
                }

                // Back arm
                val backArmAngle = when (moveState) {
                    FighterAction.BLOCK -> -55f
                    FighterAction.TAUNT -> -140f + sin(animTime * 28f) * 20f
                    FighterAction.SPECIAL -> -110f
                    else -> -25f + sin(animTime * 8f) * 8f
                }
                rotate(backArmAngle, Offset(-torsoWidth * 0.38f, shoulderY + scaleUnit * 0.12f)) {
                    drawRoundRect(SkinTone, Offset(-torsoWidth * 0.48f, shoulderY + scaleUnit * 0.1f), Size(scaleUnit * 0.22f, scaleUnit * 0.5f), CornerRadius(10f, 10f))
                    drawRoundRect(Ink, Offset(-torsoWidth * 0.48f, shoulderY + scaleUnit * 0.1f), Size(scaleUnit * 0.22f, scaleUnit * 0.5f), CornerRadius(10f, 10f), style = Stroke(3.5f))
                }

                // Torso
                val shirtTint = if (isHitFlash) Color.White else arch.shirtColor
                drawRoundRect(
                    color = shirtTint,
                    topLeft = Offset(-torsoWidth / 2f, shoulderY),
                    size = Size(torsoWidth, torsoHeight),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(Ink, Offset(-torsoWidth / 2f, shoulderY), Size(torsoWidth, torsoHeight), CornerRadius(18f, 18f), style = Stroke(4.5f))

                // Archetype outfit flair
                when (arch) {
                    BodyArchetype.CHURRASQUEIRO -> {
                        // Red apron bib & grill stripe
                        drawRect(arch.accentColor, Offset(-torsoWidth * 0.32f, shoulderY + torsoHeight * 0.35f), Size(torsoWidth * 0.64f, torsoHeight * 0.62f))
                        drawRect(Ink, Offset(-torsoWidth * 0.32f, shoulderY + torsoHeight * 0.35f), Size(torsoWidth * 0.64f, torsoHeight * 0.62f), style = Stroke(3f))
                    }
                    BodyArchetype.FARIA_LIMER -> {
                        // Bold yellow tie
                        val tie = Path().apply {
                            moveTo(0f, shoulderY + scaleUnit * 0.04f)
                            lineTo(scaleUnit * 0.09f, shoulderY + torsoHeight * 0.72f)
                            lineTo(0f, shoulderY + torsoHeight * 0.88f)
                            lineTo(-scaleUnit * 0.09f, shoulderY + torsoHeight * 0.72f)
                            close()
                        }
                        drawPath(tie, arch.accentColor)
                        drawPath(tie, Ink, style = Stroke(3f))
                    }
                    BodyArchetype.TIA_DO_ZAP -> {
                        // Yellow polka dots
                        drawCircle(arch.accentColor, scaleUnit * 0.07f, Offset(-torsoWidth * 0.2f, shoulderY + torsoHeight * 0.3f))
                        drawCircle(arch.accentColor, scaleUnit * 0.07f, Offset(torsoWidth * 0.2f, shoulderY + torsoHeight * 0.52f))
                        drawCircle(arch.accentColor, scaleUnit * 0.06f, Offset(-torsoWidth * 0.14f, shoulderY + torsoHeight * 0.75f))
                    }
                    BodyArchetype.MAROMBA -> {
                        // Belt & chest lines
                        drawRect(Ink, Offset(-torsoWidth / 2f, shoulderY + torsoHeight * 0.84f), Size(torsoWidth, scaleUnit * 0.11f))
                        drawCircle(Color(0xFFFFD23F), scaleUnit * 0.08f, Offset(0f, shoulderY + torsoHeight * 0.89f))
                    }
                    BodyArchetype.NINJA_DO_PIX -> {
                        // Glowing cyan diagonal sash
                        drawLine(arch.accentColor, Offset(-torsoWidth * 0.45f, shoulderY + scaleUnit * 0.08f), Offset(torsoWidth * 0.45f, shoulderY + torsoHeight * 0.85f), strokeWidth = scaleUnit * 0.14f, cap = StrokeCap.Round)
                    }
                    BodyArchetype.DJ -> {
                        // Neon equalizer chest bars
                        for (b in -1..1) {
                            val bh = torsoHeight * (if (b == 0) 0.52f else 0.34f)
                            drawRect(
                                color = if (b == 0) Color(0xFFFF4FD8) else Color(0xFF00E5FF),
                                topLeft = Offset(b * torsoWidth * 0.22f - scaleUnit * 0.06f, shoulderY + torsoHeight * 0.76f - bh),
                                size = Size(scaleUnit * 0.12f, bh)
                            )
                        }
                    }
                    BodyArchetype.MOTOBOY -> {
                        // Reflective yellow delivery stripes
                        drawRect(Color(0xFFFFD23F), Offset(-torsoWidth / 2f, shoulderY + torsoHeight * 0.36f), Size(torsoWidth, scaleUnit * 0.12f))
                        drawRect(Color(0xFFFFD23F), Offset(-torsoWidth / 2f, shoulderY + torsoHeight * 0.64f), Size(torsoWidth, scaleUnit * 0.12f))
                    }
                    BodyArchetype.VEREADOR -> {
                        // Sharp red-and-gold tie + golden sash
                        val tie = Path().apply {
                            moveTo(0f, shoulderY + scaleUnit * 0.04f)
                            lineTo(scaleUnit * 0.1f, shoulderY + torsoHeight * 0.72f)
                            lineTo(0f, shoulderY + torsoHeight * 0.88f)
                            lineTo(-scaleUnit * 0.1f, shoulderY + torsoHeight * 0.72f)
                            close()
                        }
                        drawPath(tie, Color(0xFFFF3B30))
                        drawPath(tie, Ink, style = Stroke(3f))
                        drawCircle(Color(0xFFFFD23F), scaleUnit * 0.08f, Offset(torsoWidth * 0.26f, shoulderY + torsoHeight * 0.28f))
                    }
                }

                // Front arm + COMIC GIANT GLOVE
                val punchExtend = if (moveState == FighterAction.PUNCH) sin(stateProgress * Math.PI).toFloat().coerceAtLeast(0.35f) * scaleUnit * 0.72f else 0f
                val frontArmX = torsoWidth * 0.26f + punchExtend
                val frontArmY = when (moveState) {
                    FighterAction.BLOCK -> shoulderY + scaleUnit * 0.05f
                    FighterAction.TAUNT -> shoulderY - scaleUnit * 0.24f + sin(animTime * 28f) * scaleUnit * 0.15f
                    FighterAction.SPECIAL -> shoulderY + scaleUnit * 0.14f
                    else -> shoulderY + scaleUnit * 0.26f + idleBob
                }

                drawLine(
                    color = Ink,
                    start = Offset(torsoWidth * 0.18f, shoulderY + scaleUnit * 0.18f),
                    end = Offset(frontArmX, frontArmY),
                    strokeWidth = scaleUnit * 0.22f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = SkinTone,
                    start = Offset(torsoWidth * 0.18f, shoulderY + scaleUnit * 0.18f),
                    end = Offset(frontArmX, frontArmY),
                    strokeWidth = scaleUnit * 0.14f,
                    cap = StrokeCap.Round
                )

                val gloveR = if (moveState == FighterAction.PUNCH) scaleUnit * 0.30f else scaleUnit * 0.21f
                drawCircle(Ink, gloveR + 4f, Offset(frontArmX, frontArmY))
                drawCircle(if (moveState == FighterAction.BLOCK) Color(0xFF00E5FF) else arch.gloveColor, gloveR, Offset(frontArmX, frontArmY))
                drawCircle(Color.White.copy(alpha = 0.55f), gloveR * 0.28f, Offset(frontArmX - gloveR * 0.28f, frontArmY - gloveR * 0.28f))

                // Block shield aura
                if (moveState == FighterAction.BLOCK) {
                    drawArc(
                        color = Color(0xAA00E5FF),
                        startAngle = -65f,
                        sweepAngle = 130f,
                        useCenter = false,
                        topLeft = Offset(scaleUnit * 0.05f, shoulderY - scaleUnit * 0.2f),
                        size = Size(scaleUnit * 0.8f, scaleUnit * 1.35f),
                        style = Stroke(width = scaleUnit * 0.10f, cap = StrokeCap.Round)
                    )
                }

                // Bobblehead photo/meme head (unflipped horizontally so real faces aren't weirdly mirrored!)
                val headR = scaleUnit * (if (fighter.bigHeadMode) 0.56f else 0.42f)
                val headWobble = when (moveState) {
                    FighterAction.HURT -> -18f + sin(animTime * 40f) * 10f
                    FighterAction.TAUNT -> sin(animTime * 22f) * 18f
                    FighterAction.WALK -> sin(animTime * 16f) * 6f
                    else -> sin(animTime * 5f) * 3f
                }
                val headCenter = Offset(0f, shoulderY - headR * 0.82f + idleBob * 1.3f - tauntBounce * 0.5f)
                rotate(headWobble, headCenter) {
                    scale(scaleX = dir, scaleY = 1f, pivot = headCenter) {
                        drawFighterHead(fighter, headCenter, headR, mood)
                    }
                }

                // Dizzy stars when KO'd
                if (moveState == FighterAction.KO) {
                    for (i in 0 until 3) {
                        val a = animTime * 7f + i * 2.1f
                        val sx = headCenter.x + cos(a) * headR * 0.72f
                        val sy = headCenter.y - headR * 0.95f + sin(a) * headR * 0.22f
                        drawCircle(Color(0xFFFFD23F), scaleUnit * 0.1f, Offset(sx, sy))
                        drawCircle(Ink, scaleUnit * 0.1f, Offset(sx, sy), style = Stroke(2.5f))
                    }
                }
            }
        }
    }
}

fun DrawScope.drawMemeProjectile(
    kind: ProjectileKind,
    center: Offset,
    radius: Float,
    time: Float
) {
    // Energy comic trail
    drawCircle(Color(0x66FFD23F), radius * 1.45f, center)
    drawCircle(Color(0xAA00E5FF), radius * 1.15f, center)

    rotate(time * 520f, center) {
        when (kind) {
            ProjectileKind.CHINELO -> {
                // Iconic flying flip-flop!
                drawRoundRect(Color(0xFF00E5FF), Offset(center.x - radius, center.y - radius * 0.55f), Size(radius * 2f, radius * 1.1f), CornerRadius(radius * 0.5f, radius * 0.5f))
                drawRoundRect(Ink, Offset(center.x - radius, center.y - radius * 0.55f), Size(radius * 2f, radius * 1.1f), CornerRadius(radius * 0.5f, radius * 0.5f), style = Stroke(4f))
                drawLine(Color(0xFFFFD23F), Offset(center.x - radius * 0.4f, center.y - radius * 0.45f), Offset(center.x + radius * 0.45f, center.y), strokeWidth = 6f, cap = StrokeCap.Round)
                drawLine(Color(0xFFFFD23F), Offset(center.x - radius * 0.4f, center.y + radius * 0.45f), Offset(center.x + radius * 0.45f, center.y), strokeWidth = 6f, cap = StrokeCap.Round)
            }
            ProjectileKind.ESPETO -> {
                // Flying BBQ skewer!
                drawLine(Color(0xFFD7CCC8), Offset(center.x - radius * 1.2f, center.y), Offset(center.x + radius * 1.2f, center.y), strokeWidth = 8f, cap = StrokeCap.Round)
                for (i in -1..1) {
                    val mx = center.x + i * radius * 0.48f
                    drawCircle(Color(0xFF8D4004), radius * 0.34f, Offset(mx, center.y))
                    drawCircle(Ink, radius * 0.34f, Offset(mx, center.y), style = Stroke(3.5f))
                }
            }
            ProjectileKind.BOLETO -> {
                // Flying angry bill!
                drawRect(Color.White, Offset(center.x - radius * 0.9f, center.y - radius * 0.65f), Size(radius * 1.8f, radius * 1.3f))
                drawRect(Ink, Offset(center.x - radius * 0.9f, center.y - radius * 0.65f), Size(radius * 1.8f, radius * 1.3f), style = Stroke(4f))
                for (i in 0..4) {
                    val bx = center.x - radius * 0.65f + i * radius * 0.3f
                    drawLine(Ink, Offset(bx, center.y - radius * 0.1f), Offset(bx, center.y + radius * 0.45f), strokeWidth = if (i % 2 == 0) 5f else 3f)
                }
                drawRect(Color(0xFFFF3B30), Offset(center.x - radius * 0.7f, center.y - radius * 0.45f), Size(radius * 1.4f, radius * 0.22f))
            }
            ProjectileKind.WHEY -> {
                // Giant Whey protein tub!
                drawRoundRect(Color(0xFF34F58C), Offset(center.x - radius * 0.72f, center.y - radius * 0.85f), Size(radius * 1.44f, radius * 1.7f), CornerRadius(12f, 12f))
                drawRoundRect(Ink, Offset(center.x - radius * 0.72f, center.y - radius * 0.85f), Size(radius * 1.44f, radius * 1.7f), CornerRadius(12f, 12f), style = Stroke(4f))
                drawRect(Ink, Offset(center.x - radius * 0.78f, center.y - radius * 0.95f), Size(radius * 1.56f, radius * 0.36f))
            }
            ProjectileKind.PIX -> {
                // Spinning Pix diamond!
                val p = Path().apply {
                    moveTo(center.x, center.y - radius)
                    lineTo(center.x + radius, center.y)
                    lineTo(center.x, center.y + radius)
                    lineTo(center.x - radius, center.y)
                    close()
                }
                drawPath(p, Color(0xFF34F58C))
                drawPath(p, Ink, style = Stroke(4f, join = StrokeJoin.Round))
                drawCircle(Color.White, radius * 0.25f, center)
            }
            ProjectileKind.VINIL -> {
                // Spinning DJ vinyl record!
                drawCircle(Color(0xFF141422), radius, center)
                drawCircle(Color(0xFF00E5FF), radius * 0.72f, center, style = Stroke(3f))
                drawCircle(Color(0xFFFF4FD8), radius * 0.36f, center)
                drawCircle(Color.White, radius * 0.10f, center)
                drawCircle(Ink, radius, center, style = Stroke(4f))
            }
            ProjectileKind.PIZZA -> {
                // Flying hot pizza slice!
                val p = Path().apply {
                    moveTo(center.x, center.y - radius)
                    lineTo(center.x + radius * 0.9f, center.y + radius * 0.85f)
                    lineTo(center.x - radius * 0.9f, center.y + radius * 0.85f)
                    close()
                }
                drawPath(p, Color(0xFFFFD23F))
                drawPath(p, Ink, style = Stroke(4f, join = StrokeJoin.Round))
                drawRect(Color(0xFFD2691E), Offset(center.x - radius * 0.9f, center.y + radius * 0.62f), Size(radius * 1.8f, radius * 0.24f))
                drawCircle(Color(0xFFFF3B30), radius * 0.18f, Offset(center.x, center.y + radius * 0.1f))
                drawCircle(Color(0xFFFF3B30), radius * 0.15f, Offset(center.x - radius * 0.28f, center.y + radius * 0.42f))
                drawCircle(Color(0xFFFF3B30), radius * 0.15f, Offset(center.x + radius * 0.3f, center.y + radius * 0.44f))
            }
            ProjectileKind.CARIMBO -> {
                // Flying golden law stamp!
                drawRoundRect(Color(0xFFFFD23F), Offset(center.x - radius * 0.85f, center.y + radius * 0.18f), Size(radius * 1.7f, radius * 0.56f), CornerRadius(8f, 8f))
                drawRoundRect(Ink, Offset(center.x - radius * 0.85f, center.y + radius * 0.18f), Size(radius * 1.7f, radius * 0.56f), CornerRadius(8f, 8f), style = Stroke(4f))
                drawRoundRect(Color(0xFF1A237E), Offset(center.x - radius * 0.34f, center.y - radius * 0.85f), Size(radius * 0.68f, radius * 1.05f), CornerRadius(14f, 14f))
                drawRoundRect(Ink, Offset(center.x - radius * 0.34f, center.y - radius * 0.85f), Size(radius * 0.68f, radius * 1.05f), CornerRadius(14f, 14f), style = Stroke(4f))
            }
        }
    }
}
