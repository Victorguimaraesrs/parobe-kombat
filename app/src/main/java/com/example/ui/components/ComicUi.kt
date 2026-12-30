package com.example.ui.components

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Fighter
import com.example.game.FaceMood
import com.example.game.drawFighterHead
import com.example.ui.theme.ArcadeCream
import com.example.ui.theme.ArcadeInk
import com.example.ui.theme.ArcadeOutline
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.BangersFontFamily

@Composable
fun AsyncStageImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun ComicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = ArcadeYellow,
    contentColor: Color = ArcadeInk,
    icon: ImageVector? = null,
    height: Dp = 56.dp,
    fontSize: TextUnit = 24.sp,
    enabled: Boolean = true,
    tag: String = "comic_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shiftY by animateDpAsState(
        targetValue = if (pressed && enabled) 4.dp else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "btn_shift"
    )
    val shape = RoundedCornerShape(14.dp)
    val fill = if (enabled) backgroundColor else Color(0xFF3E4266)
    val fg = if (enabled) contentColor else Color(0xFF9EA4C8)

    Box(
        modifier = modifier
            .height(height + 5.dp)
            .testTag(tag)
    ) {
        // Hard comic drop shadow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = 5.dp)
                .clip(shape)
                .background(ArcadeOutline)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = shiftY)
                .clip(shape)
                .background(fill)
                .border(BorderStroke(3.dp, ArcadeOutline), shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                    onClick = onClick
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = fg,
                    fontFamily = BangersFontFamily,
                    fontSize = fontSize,
                    letterSpacing = 1.4.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ComicCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ArcadeSurface,
    borderColor: Color = ArcadeOutline,
    borderWidth: Dp = 3.dp,
    shadowOffset: Dp = 4.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(modifier = modifier.padding(bottom = shadowOffset)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = shadowOffset)
                .clip(shape)
                .background(ArcadeOutline)
        )
        Surface(
            color = backgroundColor,
            shape = shape,
            border = BorderStroke(borderWidth, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
fun FighterAvatar(
    fighter: Fighter,
    modifier: Modifier = Modifier,
    mood: FaceMood = FaceMood.NORMAL,
    photoOverride: Bitmap? = null,
    headScaleOverride: Float? = null,
    headOffsetXOverride: Float? = null,
    headOffsetYOverride: Float? = null
) {
    Canvas(modifier = modifier.clip(CircleShape)) {
        val radius = size.minDimension * 0.41f
        drawFighterHead(
            fighter = fighter,
            center = Offset(size.width / 2f, size.height / 2f),
            radius = radius,
            mood = mood,
            photoOverride = photoOverride,
            headScaleOverride = headScaleOverride,
            headOffsetXOverride = headOffsetXOverride,
            headOffsetYOverride = headOffsetYOverride
        )
    }
}

@Composable
fun ArcadeStatBar(
    label: String,
    value: Int,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ArcadeCream,
            modifier = Modifier.width(72.dp),
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ArcadeOutline)
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value.coerceIn(1, 10) / 10f))
                    .fillMaxSize()
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$value",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = barColor
        )
    }
}
