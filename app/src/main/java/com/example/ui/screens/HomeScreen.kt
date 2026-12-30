package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Fighter
import com.example.game.FaceMood
import com.example.game.FighterAction
import com.example.game.drawArenaFighter
import com.example.ui.components.AsyncStageImage
import com.example.ui.components.ComicButton
import com.example.ui.theme.ArcadeBg
import com.example.ui.theme.ArcadeCream
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeInk
import com.example.ui.theme.ArcadeOutline
import com.example.ui.theme.ArcadeRed
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.BangersFontFamily

@Composable
fun HomeScreen(
    fighters: List<Fighter>,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onPlayClick: () -> Unit,
    onCreateClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "home_anim")
    val animTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "idle_time"
    )
    val badgeBounce by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_bounce"
    )

    val showcaseLeft = fighters.firstOrNull { !it.isBuiltIn }
        ?: fighters.firstOrNull { it.photoPath != null }
        ?: fighters.getOrNull(0)
    val showcaseRight = fighters.firstOrNull { it.photoPath != null && it.id != showcaseLeft?.id }
        ?: fighters.firstOrNull { it.id != showcaseLeft?.id }
        ?: showcaseLeft

    Box(modifier = Modifier.fillMaxSize().background(ArcadeBg)) {
        AsyncStageImage(
            resId = R.drawable.img_arena_hero,
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ArcadeBg.copy(alpha = 0.58f),
                            0.42f to ArcadeBg.copy(alpha = 0.25f),
                            0.74f to ArcadeBg.copy(alpha = 0.72f),
                            1.0f to ArcadeBg.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with mute button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ArcadeRed)
                        .border(2.5.dp, ArcadeOutline, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "EDIÇÃO FLIPERAMA",
                        fontFamily = BangersFontFamily,
                        fontSize = 16.sp,
                        color = ArcadeCream,
                        letterSpacing = 1.sp
                    )
                }

                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ArcadeSurface.copy(alpha = 0.9f))
                        .border(2.5.dp, ArcadeOutline, CircleShape)
                        .testTag("sound_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        tint = ArcadeYellow,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Explosive stacked arcade title
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.offset(y = badgeBounce.dp)
            ) {
                Text(
                    text = "PAROBÉ KOMBAT",
                    fontFamily = BangersFontFamily,
                    fontSize = 54.sp,
                    lineHeight = 56.sp,
                    letterSpacing = 2.5.sp,
                    color = ArcadeOutline,
                    modifier = Modifier.offset(x = 4.dp, y = 5.dp)
                )
                Text(
                    text = "PAROBÉ KOMBAT",
                    fontFamily = BangersFontFamily,
                    fontSize = 54.sp,
                    lineHeight = 56.sp,
                    letterSpacing = 2.5.sp,
                    color = ArcadeYellow
                )
            }

            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.titleMedium,
                color = ArcadeCream,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 6.dp, start = 12.dp, end = 12.dp)
            )

            // Live bobblehead showdown canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (showcaseLeft != null && showcaseRight != null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val unit = (size.minDimension * 0.28f).coerceIn(58f, 128f)
                        val footY = size.height * 0.80f
                        drawArenaFighter(
                            fighter = showcaseLeft,
                            footX = size.width * 0.27f,
                            footY = footY,
                            facingRight = true,
                            scaleUnit = unit,
                            animTime = animTime * 2f,
                            moveState = FighterAction.TAUNT,
                            stateProgress = 0.5f,
                            mood = FaceMood.WIN,
                            isHitFlash = false
                        )
                        drawArenaFighter(
                            fighter = showcaseRight,
                            footX = size.width * 0.73f,
                            footY = footY,
                            facingRight = false,
                            scaleUnit = unit,
                            animTime = animTime * 2f + 1.4f,
                            moveState = FighterAction.IDLE,
                            stateProgress = 0.2f,
                            mood = FaceMood.ATTACK,
                            isHitFlash = false
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = 8.dp)
                        .clip(CircleShape)
                        .background(ArcadeRed)
                        .border(3.dp, ArcadeOutline, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_vs),
                        fontFamily = BangersFontFamily,
                        fontSize = 32.sp,
                        color = ArcadeYellow,
                        letterSpacing = 2.sp
                    )
                }
            }

            // Primary CTAs
            ComicButton(
                text = stringResource(R.string.btn_play),
                icon = Icons.Default.SportsMma,
                backgroundColor = ArcadeYellow,
                contentColor = ArcadeInk,
                height = 64.dp,
                fontSize = 30.sp,
                onClick = onPlayClick,
                modifier = Modifier.fillMaxWidth(),
                tag = "home_play_button"
            )
            Spacer(Modifier.height(14.dp))
            ComicButton(
                text = stringResource(R.string.btn_create_fighter),
                icon = Icons.Default.AddAPhoto,
                backgroundColor = ArcadeCyan,
                contentColor = ArcadeInk,
                height = 56.dp,
                fontSize = 24.sp,
                onClick = onCreateClick,
                modifier = Modifier.fillMaxWidth(),
                tag = "home_create_button"
            )
            Spacer(Modifier.height(14.dp))

            // Fighter count pill
            Text(
                text = "${fighters.size} lutadores prontos • ${fighters.count { it.photoPath != null }} com foto",
                style = MaterialTheme.typography.labelMedium,
                color = ArcadeCream.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(6.dp))
        }
    }
}
