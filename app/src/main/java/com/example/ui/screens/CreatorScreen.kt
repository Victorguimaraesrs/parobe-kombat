package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BodyArchetype
import com.example.data.Fighter
import com.example.data.MemeAccessory
import com.example.data.MemePresets
import com.example.game.FaceMood
import com.example.game.FighterAction
import com.example.game.PhotoStorage
import com.example.game.drawArenaFighter
import com.example.ui.components.ArcadeStatBar
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.FighterAvatar
import com.example.ui.theme.ArcadeBg
import com.example.ui.theme.ArcadeCream
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeInk
import com.example.ui.theme.ArcadeMagenta
import com.example.ui.theme.ArcadeMuted
import com.example.ui.theme.ArcadeOutline
import com.example.ui.theme.ArcadeRed
import com.example.ui.theme.ArcadeSurface
import com.example.ui.theme.ArcadeSurfaceHigh
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.BangersFontFamily
import kotlinx.coroutines.launch

@Composable
fun CreatorScreen(
    onBack: () -> Unit,
    onSaveFighter: (Fighter) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(MemePresets.randomNames.random()) }
    var archetype by remember { mutableStateOf(BodyArchetype.entries.random()) }
    var accessory by remember { mutableStateOf(MemeAccessory.THUG_GLASSES) }
    var specialName by remember { mutableStateOf(archetype.defaultSpecialName) }
    var quote by remember { mutableStateOf(MemePresets.randomQuotes.random()) }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var defaultAvatarIndex by remember { mutableIntStateOf((0..3).random()) }
    var headScale by remember { mutableFloatStateOf(1.15f) }
    var headOffsetX by remember { mutableFloatStateOf(0f) }
    var headOffsetY by remember { mutableFloatStateOf(0f) }
    var bigHeadMode by remember { mutableStateOf(true) }
    var isImporting by remember { mutableStateOf(false) }

    val errorMsg = stringResource(R.string.toast_photo_error)
    val savedMsg = stringResource(R.string.toast_fighter_saved)

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isImporting = true
            scope.launch {
                val savedPath = PhotoStorage.importAndSavePhoto(context, uri)
                if (savedPath != null) {
                    photoPath = savedPath
                    previewBitmap = PhotoStorage.loadCachedBitmap(savedPath)
                    headScale = 1.15f
                    headOffsetX = 0f
                    headOffsetY = 0f
                } else {
                    Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                }
                isImporting = false
            }
        }
    }

    val draftFighter = Fighter(
        name = name.ifBlank { "Lutador Meme" },
        victoryQuote = quote.ifBlank { "Vitória na zoeira!" },
        specialName = specialName.ifBlank { archetype.defaultSpecialName },
        archetype = archetype,
        accessory = accessory,
        photoPath = photoPath,
        defaultAvatarIndex = defaultAvatarIndex,
        headScale = headScale,
        headOffsetX = headOffsetX,
        headOffsetY = headOffsetY,
        bigHeadMode = bigHeadMode,
        isBuiltIn = false
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A1542), ArcadeBg)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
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
                    .testTag("creator_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = ArcadeCream
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "CRIAR LUTADOR MEME",
                fontFamily = BangersFontFamily,
                fontSize = 30.sp,
                color = ArcadeYellow,
                letterSpacing = 1.4.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val nextArch = BodyArchetype.entries.random()
                    archetype = nextArch
                    accessory = MemeAccessory.entries.random()
                    name = MemePresets.randomNames.random()
                    specialName = MemePresets.randomSpecials.random()
                    quote = MemePresets.randomQuotes.random()
                    defaultAvatarIndex = (0..3).random()
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ArcadeMagenta)
                    .border(2.dp, ArcadeOutline, CircleShape)
                    .testTag("creator_randomize_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Casino,
                    contentDescription = stringResource(R.string.btn_randomize),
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
            // Interactive Spotlight Preview Card
            ComicCard(backgroundColor = Color(0xFF1E224A), borderColor = ArcadeYellow) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Draggable head crop editor
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(134.dp)
                                .pointerInput(photoPath, headScale) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        headOffsetX = (headOffsetX + dragAmount.x / 72f).coerceIn(-1.2f, 1.2f)
                                        headOffsetY = (headOffsetY + dragAmount.y / 72f).coerceIn(-1.2f, 1.2f)
                                    }
                                }
                                .testTag("photo_crop_area"),
                            contentAlignment = Alignment.Center
                        ) {
                            FighterAvatar(
                                fighter = draftFighter,
                                mood = FaceMood.TAUNT,
                                photoOverride = previewBitmap,
                                headScaleOverride = headScale,
                                headOffsetXOverride = headOffsetX,
                                headOffsetYOverride = headOffsetY,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (photoPath != null) {
                            Text(
                                text = "Arraste p/ ajustar",
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcadeCyan,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    // Full body preview canvas
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                        ) {
                            val unit = (size.minDimension * 0.36f).coerceIn(36f, 58f)
                            drawArenaFighter(
                                fighter = draftFighter,
                                footX = size.width * 0.5f,
                                footY = size.height * 0.90f,
                                facingRight = true,
                                scaleUnit = unit,
                                animTime = 0.6f,
                                moveState = FighterAction.IDLE,
                                stateProgress = 0.3f,
                                mood = FaceMood.NORMAL,
                                isHitFlash = false
                            )
                        }
                        ComicButton(
                            text = if (isImporting) "LENDO..." else if (photoPath == null) stringResource(R.string.btn_pick_photo) else stringResource(R.string.btn_change_photo),
                            icon = Icons.Default.AddAPhoto,
                            backgroundColor = ArcadeCyan,
                            contentColor = ArcadeInk,
                            height = 48.dp,
                            fontSize = 18.sp,
                            enabled = !isImporting,
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            tag = "pick_photo_button"
                        )
                    }
                }
            }

            // Zoom & Big Head controls
            ComicCard(backgroundColor = ArcadeSurface) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.label_big_head),
                            style = MaterialTheme.typography.titleMedium,
                            color = ArcadeCream
                        )
                        Switch(
                            checked = bigHeadMode,
                            onCheckedChange = { bigHeadMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ArcadeInk,
                                checkedTrackColor = ArcadeYellow
                            ),
                            modifier = Modifier.testTag("big_head_switch")
                        )
                    }
                    if (photoPath != null) {
                        Text(
                            text = stringResource(R.string.label_head_zoom),
                            style = MaterialTheme.typography.labelMedium,
                            color = ArcadeMuted
                        )
                        Slider(
                            value = headScale,
                            onValueChange = { headScale = it },
                            valueRange = 0.8f..2.6f,
                            colors = SliderDefaults.colors(
                                thumbColor = ArcadeYellow,
                                activeTrackColor = ArcadeCyan
                            ),
                            modifier = Modifier.testTag("head_zoom_slider")
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.empty_custom_tip),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArcadeMuted
                        )
                    }
                }
            }

            // Accessory Selector
            Text(
                text = stringResource(R.string.label_select_accessory),
                fontFamily = BangersFontFamily,
                fontSize = 22.sp,
                color = ArcadeYellow,
                letterSpacing = 1.sp
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(MemeAccessory.entries) { acc ->
                    val selected = acc == accessory
                    FilterChip(
                        selected = selected,
                        onClick = { accessory = acc },
                        label = {
                            Text(
                                text = acc.label,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ArcadeYellow,
                            selectedLabelColor = ArcadeInk,
                            containerColor = ArcadeSurfaceHigh,
                            labelColor = ArcadeCream
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ArcadeOutline,
                            selectedBorderColor = ArcadeOutline,
                            borderWidth = 2.dp
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Body Archetype Selector
            Text(
                text = stringResource(R.string.label_select_body),
                fontFamily = BangersFontFamily,
                fontSize = 22.sp,
                color = ArcadeYellow,
                letterSpacing = 1.sp
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(BodyArchetype.entries) { arch ->
                    val selected = arch == archetype
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) arch.accentColor else ArcadeSurface)
                            .border(
                                BorderStroke(if (selected) 3.dp else 2.dp, if (selected) ArcadeYellow else ArcadeOutline),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                archetype = arch
                                specialName = arch.defaultSpecialName
                            }
                            .height(48.dp)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = arch.label,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected && arch.accentColor != Color(0xFF283593)) ArcadeInk else ArcadeCream
                        )
                    }
                }
            }

            // Live stats card
            ComicCard(backgroundColor = ArcadeSurface) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArcadeStatBar("FORÇA", archetype.power, ArcadeRed)
                    ArcadeStatBar("VELOCID.", archetype.speed, ArcadeCyan)
                    ArcadeStatBar("ZOEIRA", archetype.zoeira, ArcadeYellow)
                }
            }

            // Text Fields
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ArcadeYellow,
                unfocusedBorderColor = ArcadeOutline,
                focusedContainerColor = ArcadeSurfaceHigh,
                unfocusedContainerColor = ArcadeSurface,
                focusedTextColor = ArcadeCream,
                unfocusedTextColor = ArcadeCream,
                focusedLabelColor = ArcadeYellow,
                unfocusedLabelColor = ArcadeMuted,
                cursorColor = ArcadeYellow
            )

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 22) name = it },
                label = { Text(stringResource(R.string.label_fighter_name)) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("fighter_name_input")
            )
            OutlinedTextField(
                value = specialName,
                onValueChange = { if (it.length <= 24) specialName = it },
                label = { Text(stringResource(R.string.label_special_move)) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("fighter_special_input")
            )
            OutlinedTextField(
                value = quote,
                onValueChange = { if (it.length <= 60) quote = it },
                label = { Text(stringResource(R.string.label_fighter_quote)) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("fighter_quote_input")
            )

            Spacer(Modifier.height(8.dp))
        }

        // Fixed Bottom Save Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArcadeBg.copy(alpha = 0.94f))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            ComicButton(
                text = stringResource(R.string.btn_save_fighter),
                icon = Icons.Default.Save,
                backgroundColor = ArcadeGreen,
                contentColor = ArcadeInk,
                height = 58.dp,
                fontSize = 26.sp,
                onClick = {
                    onSaveFighter(draftFighter)
                    Toast.makeText(context, savedMsg, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                tag = "save_fighter_button"
            )
        }
    }
}
}
