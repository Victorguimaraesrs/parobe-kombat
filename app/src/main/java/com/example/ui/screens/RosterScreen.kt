package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Difficulty
import com.example.data.Fighter
import com.example.data.StageId
import com.example.ui.components.AsyncStageImage
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.FighterAvatar
import com.example.ui.theme.ArcadeBg
import com.example.ui.theme.ArcadeCream
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeInk
import com.example.ui.theme.ArcadeMuted
import com.example.ui.theme.ArcadeOutline
import com.example.ui.theme.ArcadeRed
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeSurfaceHigh
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.BangersFontFamily

@Composable
fun RosterScreen(
    fighters: List<Fighter>,
    selectedP1: Fighter?,
    selectedCpu: Fighter?,
    selectedStage: StageId,
    selectedDifficulty: Difficulty,
    onBack: () -> Unit,
    onSelectP1: (Fighter) -> Unit,
    onSelectCpu: (Fighter) -> Unit,
    onSelectStage: (StageId) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onDeleteFighter: (Fighter) -> Unit,
    onCreateClick: () -> Unit,
    onStartFight: () -> Unit
) {
    BackHandler(onBack = onBack)

    var pickingForP1 by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1D1540), ArcadeBg)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
        ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ArcadeSurface)
                    .border(2.dp, ArcadeOutline, CircleShape)
                    .testTag("roster_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = ArcadeCream
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "ESCOLHA SUA BRIGA",
                fontFamily = BangersFontFamily,
                fontSize = 30.sp,
                color = ArcadeYellow,
                letterSpacing = 1.4.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    if (fighters.isNotEmpty()) {
                        onSelectCpu(fighters.random())
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ArcadeCyan)
                    .border(2.dp, ArcadeOutline, CircleShape)
                    .testTag("random_cpu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Casino,
                    contentDescription = "Sortear rival",
                    tint = ArcadeInk
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // VS Matchup Selector Card
            ComicCard(backgroundColor = Color(0xFF1A1F46), borderColor = ArcadeYellow) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MatchupSlot(
                        label = stringResource(R.string.label_p1),
                        fighter = selectedP1,
                        accent = ArcadeYellow,
                        isActive = pickingForP1,
                        onClick = { pickingForP1 = true },
                        modifier = Modifier.weight(1f),
                        tag = "slot_p1"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .clip(CircleShape)
                            .background(ArcadeRed)
                            .border(2.5.dp, ArcadeOutline, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.label_vs),
                            fontFamily = BangersFontFamily,
                            fontSize = 22.sp,
                            color = ArcadeYellow
                        )
                    }
                    MatchupSlot(
                        label = stringResource(R.string.label_cpu),
                        fighter = selectedCpu,
                        accent = ArcadeRed,
                        isActive = !pickingForP1,
                        onClick = { pickingForP1 = false },
                        modifier = Modifier.weight(1f),
                        tag = "slot_cpu"
                    )
                }
            }

            // Roster header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (pickingForP1) "ESCOLHENDO: VOCÊ (P1)" else "ESCOLHENDO: RIVAL (CPU)",
                    fontFamily = BangersFontFamily,
                    fontSize = 22.sp,
                    color = if (pickingForP1) ArcadeYellow else ArcadeRed,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "+ FOTO",
                    fontFamily = BangersFontFamily,
                    fontSize = 20.sp,
                    color = ArcadeCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onCreateClick() }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("roster_add_photo_chip")
                )
            }

            // Fighter Grid (2 columns for bold chunky arcade cards)
            val rows = remember(fighters) { fighters.chunked(2) }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { fighter ->
                            val isP1 = selectedP1?.id == fighter.id
                            val isCpu = selectedCpu?.id == fighter.id
                            FighterCardItem(
                                fighter = fighter,
                                isP1 = isP1,
                                isCpu = isCpu,
                                onClick = {
                                    if (pickingForP1) onSelectP1(fighter) else onSelectCpu(fighter)
                                },
                                onDelete = if (!fighter.isBuiltIn) { { onDeleteFighter(fighter) } } else null,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            AddPhotoGridTile(
                                onClick = onCreateClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                if (fighters.size % 2 == 0) {
                    AddPhotoGridTile(
                        onClick = onCreateClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Stage Selector
            Text(
                text = stringResource(R.string.label_stage),
                fontFamily = BangersFontFamily,
                fontSize = 22.sp,
                color = ArcadeYellow,
                letterSpacing = 1.sp
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(StageId.entries) { stage ->
                    val selected = stage == selectedStage
                    Column(
                        modifier = Modifier
                            .width(176.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) ArcadeYellow else ArcadeSurface)
                            .border(
                                BorderStroke(if (selected) 3.dp else 2.dp, if (selected) ArcadeYellow else ArcadeOutline),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectStage(stage) }
                            .padding(4.dp)
                            .testTag("stage_${stage.id}")
                    ) {
                        AsyncStageImage(
                            resId = stage.bgRes,
                            contentDescription = stage.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Text(
                            text = stage.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (selected) ArcadeInk else ArcadeCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Difficulty Selector
            Text(
                text = stringResource(R.string.label_difficulty),
                fontFamily = BangersFontFamily,
                fontSize = 22.sp,
                color = ArcadeYellow,
                letterSpacing = 1.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Difficulty.entries.forEach { diff ->
                    val selected = diff == selectedDifficulty
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) ArcadeCyan else ArcadeSurface)
                            .border(2.5.dp, ArcadeOutline, RoundedCornerShape(12.dp))
                            .clickable { onSelectDifficulty(diff) }
                            .testTag("difficulty_${diff.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = diff.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (selected) ArcadeInk else ArcadeCream,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
        }

        // Fixed Bottom FIGHT CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArcadeBg.copy(alpha = 0.94f))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            ComicButton(
                text = stringResource(R.string.btn_fight),
                icon = Icons.Default.SportsMma,
                backgroundColor = ArcadeRed,
                contentColor = ArcadeCream,
                height = 60.dp,
                fontSize = 30.sp,
                enabled = selectedP1 != null && selectedCpu != null,
                onClick = onStartFight,
                modifier = Modifier.fillMaxWidth(),
                tag = "start_fight_button"
            )
        }
    }
}
}

@Composable
private fun MatchupSlot(
    label: String,
    fighter: Fighter?,
    accent: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isActive) accent.copy(alpha = 0.22f) else ArcadeSurfaceHigh.copy(alpha = 0.45f))
            .border(if (isActive) 3.dp else 1.5.dp, if (isActive) accent else ArcadeOutline, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(8.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = BangersFontFamily,
            fontSize = 16.sp,
            color = accent,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(4.dp))
        if (fighter != null) {
            FighterAvatar(
                fighter = fighter,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = fighter.name,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = ArcadeCream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FighterCardItem(
    fighter: Fighter,
    isP1: Boolean,
    isCpu: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isP1 && isCpu -> ArcadeCyan
        isP1 -> ArcadeYellow
        isCpu -> ArcadeRed
        else -> ArcadeOutline
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ArcadeSurface)
            .border(if (isP1 || isCpu) 3.dp else 2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(10.dp)
            .testTag("fighter_card_${fighter.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    FighterAvatar(
                        fighter = fighter,
                        modifier = Modifier.size(72.dp)
                    )
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.align(Alignment.TopEnd).testTag("delete_fighter_${fighter.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.btn_delete),
                            tint = ArcadeRed.copy(alpha = 0.9f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = fighter.name,
                style = MaterialTheme.typography.titleMedium,
                color = ArcadeCream,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = fighter.archetype.label,
                style = MaterialTheme.typography.labelMedium,
                color = ArcadeMuted,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (fighter.photoPath != null) {
                    MiniBadge(stringResource(R.string.label_custom_badge), ArcadeCyan, ArcadeInk)
                }
                if (isP1) MiniBadge("P1", ArcadeYellow, ArcadeInk)
                if (isCpu) MiniBadge("CPU", ArcadeRed, ArcadeCream)
            }
        }
    }
}

@Composable
private fun MiniBadge(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fg
        )
    }
}

@Composable
private fun AddPhotoGridTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ArcadeSurfaceHigh.copy(alpha = 0.7f))
            .border(2.5.dp, ArcadeCyan, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(12.dp)
            .testTag("add_photo_grid_tile"),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AddAPhoto,
                contentDescription = stringResource(R.string.btn_create_fighter),
                tint = ArcadeCyan,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "CRIAR NOVO COM FOTO",
                fontFamily = BangersFontFamily,
                fontSize = 22.sp,
                color = ArcadeCyan,
                letterSpacing = 1.sp
            )
        }
    }
}
