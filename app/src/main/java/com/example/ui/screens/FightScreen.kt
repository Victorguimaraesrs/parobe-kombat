package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Difficulty
import com.example.data.Fighter
import com.example.data.StageId
import com.example.game.FaceMood
import com.example.game.FightEngine
import com.example.game.FightState
import com.example.game.FighterAction
import com.example.game.FighterRuntime
import com.example.game.MatchPhase
import com.example.game.PlayerInput
import com.example.game.PosterSharer
import com.example.game.SfxType
import com.example.game.drawArenaFighter
import com.example.game.drawMemeProjectile
import com.example.ui.components.AsyncStageImage
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.FighterAvatar
import com.example.ui.theme.ArcadeBg
import com.example.ui.theme.ArcadeCream
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeInk
import com.example.ui.theme.ArcadeMagenta
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.ArcadeOutline
import com.example.ui.theme.ArcadeRed
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.HealthCritEnd
import com.example.ui.theme.HealthCritStart
import com.example.ui.theme.HealthGreenEnd
import com.example.ui.theme.HealthGreenStart
import com.example.ui.theme.HealthWarnEnd
import com.example.ui.theme.HealthWarnStart
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun FightScreen(
    p1: Fighter,
    p2: Fighter,
    stage: StageId,
    difficulty: Difficulty,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onPlaySfx: (SfxType) -> Unit,
    onBackToRoster: () -> Unit,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val engine = remember(p1.id, p2.id, difficulty) {
        FightEngine(
            p1Fighter = p1,
            p2Fighter = p2,
            difficulty = difficulty,
            onSfx = onPlaySfx,
            onHaptic = { strong ->
                haptic.performHapticFeedback(
                    if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                )
            }
        )
    }

    var fightState by remember(engine) { mutableStateOf(engine.state) }

    // Input holder read every frame without causing recompositions
    val inputHolder = remember {
        object {
            @Volatile var left = false
            @Volatile var right = false
            @Volatile var block = false
            @Volatile var jumpQueued = false
            @Volatile var punchQueued = false
            @Volatile var kickQueued = false
            @Volatile var specialQueued = false
            @Volatile var tauntQueued = false

            fun drain(): PlayerInput {
                val snap = PlayerInput(
                    left = left,
                    right = right,
                    block = block,
                    jumpQueued = jumpQueued,
                    punchQueued = punchQueued,
                    kickQueued = kickQueued,
                    specialQueued = specialQueued,
                    tauntQueued = tauntQueued
                )
                jumpQueued = false
                punchQueued = false
                kickQueued = false
                specialQueued = false
                tauntQueued = false
                return snap
            }
        }
    }

    BackHandler {
        if (fightState.phase == MatchPhase.MATCH_OVER) {
            onBackToRoster()
        } else {
            engine.setPaused(!fightState.isPaused)
            fightState = engine.state
        }
    }

    // 60fps real-time fighting game loop
    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                fightState = engine.step(dt, inputHolder.drain())
            }
        }
    }

    val shakeX = if (fightState.shakeIntensity > 0.2f) {
        (Random.nextFloat() * 2f - 1f) * fightState.shakeIntensity
    } else 0f
    val shakeY = if (fightState.shakeIntensity > 0.2f) {
        (Random.nextFloat() * 2f - 1f) * fightState.shakeIntensity * 0.7f
    } else 0f

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ArcadeBg)) {
        val isWide = maxWidth > maxHeight

        Column(modifier = Modifier.fillMaxSize()) {
            // ARENA STAGE SECTION
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (isWide) 1f else 1.25f)
                    .offset { IntOffset(shakeX.roundToInt(), shakeY.roundToInt()) }
            ) {
                AsyncStageImage(
                    resId = stage.bgRes,
                    contentDescription = stage.label,
                    modifier = Modifier.fillMaxSize()
                )

                // Subtle vignette so HP bars & fighters pop cleanly
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to ArcadeInk.copy(alpha = 0.62f),
                                    0.28f to Color.Transparent,
                                    0.85f to Color.Transparent,
                                    1f to ArcadeInk.copy(alpha = 0.45f)
                                )
                            )
                        )
                )

                // Fighting Canvas (fighters + projectiles + comic sparks)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val groundY = size.height * 0.90f
                    val scaleUnit = (minOf(size.width * 0.145f, size.height * 0.25f)).coerceIn(48f, 118f)

                    // Dramatic radial speedlines on special attack or KO
                    val dramatic = fightState.p1.action == FighterAction.SPECIAL ||
                        fightState.p2.action == FighterAction.SPECIAL ||
                        fightState.phase == MatchPhase.ROUND_OVER
                    if (dramatic) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.46f
                        for (i in 0 until 14) {
                            val a = (i * 25.7f + fightState.animTime * 40f) * (Math.PI / 180.0)
                            drawLine(
                                color = if (i % 2 == 0) ArcadeYellow.copy(alpha = 0.35f) else ArcadeCyan.copy(alpha = 0.28f),
                                start = Offset(cx + (cos(a) * size.minDimension * 0.18f).toFloat(), cy + (sin(a) * size.minDimension * 0.18f).toFloat()),
                                end = Offset(cx + (cos(a) * size.maxDimension * 0.9f).toFloat(), cy + (sin(a) * size.maxDimension * 0.9f).toFloat()),
                                strokeWidth = 10f
                            )
                        }
                    }

                    // Fighters
                    val p1FootX = fightState.p1.x * size.width
                    val p1FootY = groundY - fightState.p1.y * size.height
                    drawArenaFighter(
                        fighter = fightState.p1.fighter,
                        footX = p1FootX,
                        footY = p1FootY,
                        facingRight = fightState.p1.facingRight,
                        scaleUnit = scaleUnit,
                        animTime = fightState.animTime,
                        moveState = fightState.p1.action,
                        stateProgress = fightState.p1.stateProgress,
                        mood = fightState.p1.mood,
                        isHitFlash = fightState.p1.hitFlashTimer > 0f
                    )

                    val p2FootX = fightState.p2.x * size.width
                    val p2FootY = groundY - fightState.p2.y * size.height
                    drawArenaFighter(
                        fighter = fightState.p2.fighter,
                        footX = p2FootX,
                        footY = p2FootY,
                        facingRight = fightState.p2.facingRight,
                        scaleUnit = scaleUnit,
                        animTime = fightState.animTime + 0.7f,
                        moveState = fightState.p2.action,
                        stateProgress = fightState.p2.stateProgress,
                        mood = fightState.p2.mood,
                        isHitFlash = fightState.p2.hitFlashTimer > 0f
                    )

                    // Projectiles
                    fightState.projectiles.forEach { proj ->
                        drawMemeProjectile(
                            kind = proj.kind,
                            center = Offset(proj.x * size.width, groundY - proj.y * size.height),
                            radius = scaleUnit * 0.36f,
                            time = fightState.animTime
                        )
                    }

                    // Hit Sparks
                    fightState.sparks.forEach { sp ->
                        val frac = sp.life / sp.maxLife
                        val cx = sp.x * size.width
                        val cy = groundY - sp.y * size.height
                        val rad = scaleUnit * 0.65f * (1.25f - frac * 0.6f)
                        for (i in 0 until 8) {
                            val a = (i * 45f) * (Math.PI / 180.0)
                            drawLine(
                                color = sp.color.copy(alpha = frac),
                                start = Offset(cx + (cos(a) * rad * 0.25f).toFloat(), cy + (sin(a) * rad * 0.25f).toFloat()),
                                end = Offset(cx + (cos(a) * rad).toFloat(), cy + (sin(a) * rad).toFloat()),
                                strokeWidth = 9f * frac,
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(
                            color = Color.White.copy(alpha = frac * 0.85f),
                            radius = rad * 0.32f,
                            center = Offset(cx, cy)
                        )
                    }
                }

                // Meme speech bubbles & comic onomatopoeia popups overlaid in Compose for crisp fonts
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val density = LocalDensity.current
                    val wPx = with(density) { maxWidth.toPx() }
                    val hPx = with(density) { maxHeight.toPx() }
                    val groundY = hPx * 0.90f

                    // Taunt / Special Bubbles
                    fightState.p1.bubbleText?.let { txt ->
                        SpeechBubble(
                            text = txt,
                            accent = ArcadeYellow,
                            modifier = Modifier.offset {
                                IntOffset(
                                    ((fightState.p1.x * wPx) - 110f).roundToInt().coerceIn(8, (wPx - 240f).roundToInt().coerceAtLeast(8)),
                                    (groundY - (fightState.p1.y + 0.44f) * hPx).roundToInt().coerceAtLeast(96)
                                )
                            }
                        )
                    }
                    fightState.p2.bubbleText?.let { txt ->
                        SpeechBubble(
                            text = txt,
                            accent = ArcadeCyan,
                            modifier = Modifier.offset {
                                IntOffset(
                                    ((fightState.p2.x * wPx) - 110f).roundToInt().coerceIn(8, (wPx - 240f).roundToInt().coerceAtLeast(8)),
                                    (groundY - (fightState.p2.y + 0.44f) * hPx).roundToInt().coerceAtLeast(96)
                                )
                            }
                        )
                    }

                    // Comic hit popups ("POW!", "LAPADA!", "COMBO x3!")
                    fightState.popups.forEach { pop ->
                        val alpha = (pop.life / pop.maxLife).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier.offset {
                                IntOffset(
                                    ((pop.x * wPx) - 90f).roundToInt().coerceIn(10, (wPx - 190f).roundToInt().coerceAtLeast(10)),
                                    (groundY - pop.y * hPx).roundToInt().coerceAtLeast(80)
                                )
                            }
                        ) {
                            Text(
                                text = pop.text,
                                fontFamily = BangersFontFamily,
                                fontSize = (32f * pop.scale).sp,
                                color = ArcadeOutline,
                                modifier = Modifier.offset(x = 3.dp, y = 3.dp)
                            )
                            Text(
                                text = pop.text,
                                fontFamily = BangersFontFamily,
                                fontSize = (32f * pop.scale).sp,
                                color = pop.color.copy(alpha = alpha)
                            )
                        }
                    }
                }

                // Classic Street Fighter HUD
                FightHud(
                    state = fightState,
                    isMuted = isMuted,
                    onToggleMute = onToggleMute,
                    onPause = {
                        engine.setPaused(true)
                        fightState = engine.state
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )

                // Center Round / KO Banner
                if (fightState.bannerText.isNotEmpty() && fightState.phase != MatchPhase.MATCH_OVER) {
                    Box(
                        modifier = Modifier.align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = fightState.bannerText,
                            fontFamily = BangersFontFamily,
                            fontSize = if (fightState.bannerText == "K.O.!") 84.sp else 62.sp,
                            color = ArcadeOutline,
                            letterSpacing = 3.sp,
                            modifier = Modifier.offset(x = 5.dp, y = 6.dp)
                        )
                        Text(
                            text = fightState.bannerText,
                            fontFamily = BangersFontFamily,
                            fontSize = if (fightState.bannerText == "K.O.!") 84.sp else 62.sp,
                            color = if (fightState.bannerText == "K.O.!") ArcadeRed else ArcadeYellow,
                            letterSpacing = 3.sp
                        )
                    }
                }

                // Floating controls overlay in landscape mode
                if (isWide) {
                    ArcadeControlsBar(
                        zoeiraReady = fightState.p1.zoeira >= 100f,
                        onLeft = { inputHolder.left = it },
                        onRight = { inputHolder.right = it },
                        onBlock = { inputHolder.block = it },
                        onJump = { inputHolder.jumpQueued = true },
                        onPunch = { inputHolder.punchQueued = true },
                        onKick = { inputHolder.kickQueued = true },
                        onSpecial = { inputHolder.specialQueued = true },
                        onTaunt = { inputHolder.tauntQueued = true },
                        compact = true,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // PORTRAIT ARCADE CABINET CONTROLLER DECK
            if (!isWide) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.75f)
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF1A153E), Color(0xFF0E0F22)))
                        )
                        .border(width = 3.dp, color = ArcadeYellow, shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp))
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Quick Zoeira / Special Status Strip
                        val ready = fightState.p1.zoeira >= 100f
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (ready) ArcadeYellow else ArcadeSurface)
                                .border(2.dp, ArcadeOutline, RoundedCornerShape(10.dp))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (ready) "⚡ ${p1.specialName} PRONTO!" else "Especial: ${fightState.p1.zoeira.roundToInt()}%  •  Use ZOEIRA pra carregar!",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (ready) ArcadeInk else ArcadeCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        ArcadeControlsBar(
                            zoeiraReady = ready,
                            onLeft = { inputHolder.left = it },
                            onRight = { inputHolder.right = it },
                            onBlock = { inputHolder.block = it },
                            onJump = { inputHolder.jumpQueued = true },
                            onPunch = { inputHolder.punchQueued = true },
                            onKick = { inputHolder.kickQueued = true },
                            onSpecial = { inputHolder.specialQueued = true },
                            onTaunt = { inputHolder.tauntQueued = true },
                            compact = false,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                    }
                }
            }
        }

        // PAUSE OVERLAY
        if (fightState.isPaused && fightState.phase != MatchPhase.MATCH_OVER) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ArcadeInk.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                ComicCard(
                    backgroundColor = ArcadeSurface,
                    borderColor = ArcadeYellow,
                    modifier = Modifier.padding(28.dp).widthIn(max = 360.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.pause_title),
                            fontFamily = BangersFontFamily,
                            fontSize = 44.sp,
                            color = ArcadeYellow,
                            letterSpacing = 2.sp
                        )
                        ComicButton(
                            text = stringResource(R.string.btn_resume),
                            icon = Icons.Default.PlayArrow,
                            backgroundColor = ArcadeGreen,
                            onClick = {
                                engine.setPaused(false)
                                fightState = engine.state
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "pause_resume_button"
                        )
                        ComicButton(
                            text = stringResource(R.string.btn_rematch),
                            icon = Icons.Default.Replay,
                            backgroundColor = ArcadeCyan,
                            onClick = {
                                engine.restartMatch()
                                fightState = engine.state
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "pause_restart_button"
                        )
                        ComicButton(
                            text = stringResource(R.string.btn_quit_fight),
                            backgroundColor = ArcadeRed,
                            contentColor = ArcadeCream,
                            onClick = onBackToRoster,
                            modifier = Modifier.fillMaxWidth(),
                            tag = "pause_quit_button"
                        )
                    }
                }
            }
        }

        // MATCH OVER CELEBRATION OVERLAY
        if (fightState.phase == MatchPhase.MATCH_OVER) {
            val playerWon = fightState.winnerIsP1 == true
            val winner = if (playerWon) p1 else p2
            val loser = if (playerWon) p2 else p1
            val winRounds = if (playerWon) fightState.p1.roundsWon else fightState.p2.roundsWon
            val loseRounds = if (playerWon) fightState.p2.roundsWon else fightState.p1.roundsWon

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ArcadeInk.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                ComicCard(
                    backgroundColor = Color(0xFF1E2048),
                    borderColor = if (playerWon) ArcadeYellow else ArcadeRed,
                    modifier = Modifier.padding(20.dp).widthIn(max = 420.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (playerWon) stringResource(R.string.label_victory) else stringResource(R.string.label_defeat),
                            fontFamily = BangersFontFamily,
                            fontSize = 52.sp,
                            color = if (playerWon) ArcadeYellow else ArcadeRed,
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        FighterAvatar(
                            fighter = winner,
                            mood = FaceMood.WIN,
                            modifier = Modifier.size(116.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${winner.name} venceu por $winRounds x $loseRounds!",
                            style = MaterialTheme.typography.titleLarge,
                            color = ArcadeCream,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ArcadeCream)
                                .border(2.5.dp, ArcadeOutline, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "\"${winner.victoryQuote}\"",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = ArcadeInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        ComicButton(
                            text = stringResource(R.string.btn_rematch),
                            icon = Icons.Default.Replay,
                            backgroundColor = ArcadeYellow,
                            onClick = {
                                engine.restartMatch()
                                fightState = engine.state
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "rematch_button"
                        )
                        Spacer(Modifier.height(10.dp))
                        ComicButton(
                            text = stringResource(R.string.btn_share_poster),
                            icon = Icons.Default.Share,
                            backgroundColor = ArcadeCyan,
                            height = 50.dp,
                            fontSize = 21.sp,
                            onClick = {
                                PosterSharer.shareMatchPoster(context, winner, loser, winRounds, loseRounds)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "share_poster_button"
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ComicButton(
                                text = stringResource(R.string.btn_change_fighter),
                                backgroundColor = ArcadeSurface,
                                contentColor = ArcadeCream,
                                height = 48.dp,
                                fontSize = 17.sp,
                                onClick = onBackToRoster,
                                modifier = Modifier.weight(1f),
                                tag = "result_roster_button"
                            )
                            ComicButton(
                                text = stringResource(R.string.btn_home),
                                backgroundColor = ArcadeRed,
                                contentColor = ArcadeCream,
                                height = 48.dp,
                                fontSize = 17.sp,
                                onClick = onBackToHome,
                                modifier = Modifier.weight(0.7f),
                                tag = "result_home_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FightHud(
    state: FightState,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // P1 HUD
            FighterHudSide(
                runtime = state.p1,
                isLeft = true,
                modifier = Modifier.weight(1f)
            )

            // Center Clock & Quick Controls
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ArcadeInk.copy(alpha = 0.9f))
                        .border(2.5.dp, ArcadeYellow, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.roundTimer.roundToInt().coerceAtLeast(0).toString(),
                        fontFamily = BangersFontFamily,
                        fontSize = 28.sp,
                        color = if (state.roundTimer <= 10f) ArcadeRed else ArcadeYellow
                    )
                }
            }

            // CPU HUD
            FighterHudSide(
                runtime = state.p2,
                isLeft = false,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPause,
                modifier = Modifier.testTag("fight_pause_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ArcadeInk.copy(alpha = 0.72f))
                        .border(2.dp, ArcadeCream.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = stringResource(R.string.cd_pause),
                        tint = ArcadeCream,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("fight_mute_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ArcadeInk.copy(alpha = 0.72f))
                        .border(2.dp, ArcadeCream.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        tint = ArcadeYellow,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FighterHudSide(
    runtime: FighterRuntime,
    isLeft: Boolean,
    modifier: Modifier = Modifier
) {
    val hpFraction = (runtime.hp / runtime.maxHp).coerceIn(0f, 1f)
    val hpBrush = when {
        hpFraction > 0.5f -> Brush.horizontalGradient(listOf(HealthGreenStart, HealthGreenEnd))
        hpFraction > 0.25f -> Brush.horizontalGradient(listOf(HealthWarnStart, HealthWarnEnd))
        else -> Brush.horizontalGradient(listOf(HealthCritStart, HealthCritEnd))
    }

    Column(
        modifier = modifier,
        horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isLeft) Arrangement.Start else Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLeft) {
                FighterAvatar(
                    fighter = runtime.fighter,
                    mood = runtime.mood,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Column(horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End) {
                Text(
                    text = runtime.fighter.name,
                    fontFamily = BangersFontFamily,
                    fontSize = 18.sp,
                    color = ArcadeCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(2) { idx ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (idx < runtime.roundsWon) ArcadeYellow else Color(0x55FFFFFF),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            if (!isLeft) {
                Spacer(Modifier.width(6.dp))
                FighterAvatar(
                    fighter = runtime.fighter,
                    mood = runtime.mood,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))

        // HP Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ArcadeInk)
                .border(2.dp, ArcadeCream, RoundedCornerShape(8.dp))
                .padding(2.dp),
            contentAlignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(hpFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(hpBrush)
            )
        }
        Spacer(Modifier.height(3.dp))

        // Zoeira Special Meter
        val zFrac = (runtime.zoeira / 100f).coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(9.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ArcadeInk)
                .padding(1.5.dp),
            contentAlignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(zFrac)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (zFrac >= 1f) ArcadeYellow else ArcadeCyan)
            )
        }
    }
}

@Composable
private fun SpeechBubble(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .widthIn(max = 180.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(ArcadeCream)
            .border(2.5.dp, ArcadeOutline, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = ArcadeInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ArcadeControlsBar(
    zoeiraReady: Boolean,
    onLeft: (Boolean) -> Unit,
    onRight: (Boolean) -> Unit,
    onBlock: (Boolean) -> Unit,
    onJump: () -> Unit,
    onPunch: () -> Unit,
    onKick: () -> Unit,
    onSpecial: () -> Unit,
    onTaunt: () -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val pulse = rememberInfiniteTransition(label = "spec_pulse")
    val specGlow by pulse.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )
    val btnSize = if (compact) 58.dp else 66.dp

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left D-Pad Cluster
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HoldArcadeButton(
                label = "PULAR",
                icon = Icons.Default.KeyboardArrowUp,
                color = ArcadeCyan,
                size = btnSize,
                onPressChanged = { if (it) onJump() },
                contentDescription = stringResource(R.string.cd_jump),
                tag = "ctrl_jump"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HoldArcadeButton(
                    label = "ESQ",
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    color = ArcadeSurface,
                    iconTint = ArcadeCream,
                    size = btnSize,
                    onPressChanged = onLeft,
                    contentDescription = stringResource(R.string.cd_move_left),
                    tag = "ctrl_left"
                )
                HoldArcadeButton(
                    label = "DEF",
                    icon = Icons.Default.Shield,
                    color = Color(0xFF3949AB),
                    iconTint = ArcadeCyan,
                    size = btnSize,
                    onPressChanged = onBlock,
                    contentDescription = stringResource(R.string.cd_block),
                    tag = "ctrl_block"
                )
                HoldArcadeButton(
                    label = "DIR",
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    color = ArcadeSurface,
                    iconTint = ArcadeCream,
                    size = btnSize,
                    onPressChanged = onRight,
                    contentDescription = stringResource(R.string.cd_move_right),
                    tag = "ctrl_right"
                )
            }
        }

        // Right Action Buttons Cluster
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HoldArcadeButton(
                    label = "ZOEIRA",
                    icon = Icons.Default.EmojiEmotions,
                    color = ArcadeMagenta,
                    size = btnSize,
                    onPressChanged = { if (it) onTaunt() },
                    contentDescription = stringResource(R.string.cd_taunt),
                    tag = "ctrl_taunt"
                )
                HoldArcadeButton(
                    label = "ESPEC.",
                    icon = Icons.Default.Bolt,
                    color = if (zoeiraReady) ArcadeYellow.copy(alpha = specGlow) else Color(0xFF3A3E60),
                    iconTint = if (zoeiraReady) ArcadeRed else Color(0xFF8C92B8),
                    borderColor = if (zoeiraReady) ArcadeRed else ArcadeOutline,
                    size = btnSize,
                    onPressChanged = { if (it) onSpecial() },
                    contentDescription = stringResource(R.string.cd_special),
                    tag = "ctrl_special"
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HoldArcadeButton(
                    label = "SOCO",
                    icon = Icons.Default.SportsMma,
                    color = ArcadeOrange,
                    size = btnSize + 4.dp,
                    onPressChanged = { if (it) onPunch() },
                    contentDescription = stringResource(R.string.cd_punch),
                    tag = "ctrl_punch"
                )
                HoldArcadeButton(
                    label = "CHUTE",
                    icon = Icons.Default.Bolt,
                    color = ArcadeRed,
                    iconTint = ArcadeYellow,
                    size = btnSize + 4.dp,
                    onPressChanged = { if (it) onKick() },
                    contentDescription = stringResource(R.string.cd_kick),
                    tag = "ctrl_kick"
                )
            }
        }
    }
}

@Composable
private fun HoldArcadeButton(
    label: String,
    icon: ImageVector,
    color: Color,
    size: Dp,
    onPressChanged: (Boolean) -> Unit,
    contentDescription: String,
    tag: String,
    iconTint: Color = ArcadeInk,
    borderColor: Color = ArcadeOutline
) {
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(size)
            .offset(y = if (pressed) 3.dp else 0.dp)
            .clip(CircleShape)
            .background(if (pressed) color.copy(alpha = 0.78f) else color)
            .border(BorderStroke(3.dp, borderColor), CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressChanged(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onPressChanged(false)
                }
            }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                fontFamily = BangersFontFamily,
                fontSize = 12.sp,
                color = iconTint,
                letterSpacing = 0.6.sp,
                maxLines = 1
            )
        }
    }
}
