package com.maxmelandriii.contapuntimarafone.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maxmelandriii.contapuntimarafone.ui.components.*
import com.maxmelandriii.contapuntimarafone.domain.models.Player

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerticalLayout(
    innerPadding: PaddingValues,
    noi: Player,
    voi: Player,
    puntiInseritiNoi: String,
    puntiInseritiVoi: String,
    isMaraffaNoi: Boolean,
    isMaraffaVoi: Boolean,
    fireNoi: Boolean = false,
    fireVoi: Boolean = false,
    onNomeNoiChange: (String) -> Unit,
    onNomeVoiChange: (String) -> Unit,
    onPuntiNoiChange: (String) -> Unit,
    onPuntiVoiChange: (String) -> Unit,
    onMaraffaNoiChange: (Boolean) -> Unit,
    onMaraffaVoiChange: (Boolean) -> Unit,
    onAddClick: () -> Unit,
    onUndoClick: () -> Unit,
    onMenuClick: () -> Unit,
    isTablet: Boolean = false,
    // ✨ VALORI OTTIMIZZATI PER TABLET VS PHONE ✨
    iconSize: Dp = if (isTablet) 45.dp else 25.dp,
    nameSize: Int = if (isTablet) 28 else 18,
    pointSize: Int = if (isTablet) 140 else 85,
    insertFontSize: Int = if (isTablet) 42 else 32,
    insertHeight: Dp = if (isTablet) 90.dp else 68.dp,
    maraffaFontSize: Int = if (isTablet) 20 else 14,
    imageHeight: Dp = if (isTablet) 350.dp else 230.dp,
    buttonHeight: Dp = if (isTablet) 90.dp else 68.dp
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val isKeyboardOpen = WindowInsets.isImeVisible

    // ✨ LOGICA PER "CONGELARE" L'ALTEZZA DELL'IMMAGINE ED EVITARE LAG ✨
    var measuredImageHeight by remember { mutableStateOf(0.dp) }
    val animatedImageHeight by animateDpAsState(
        targetValue = if (isKeyboardOpen && !isTablet) 0.dp else if (measuredImageHeight > 0.dp) measuredImageHeight else imageHeight,
        animationSpec = tween(durationMillis = 300),
        label = "ImageHeightAnimation"
    )

    val isDark = isSystemInDarkTheme()
    val cardBgColor = if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.White.copy(alpha = 0.55f)
    }
    val cardElevation = 0.dp

    AmbientLightBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                BannerPubblicitario()
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .widthIn(max = if (isTablet) 700.dp else 600.dp)
                    .padding(horizontal = if (isTablet) 32.dp else 0.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- BLOCCO 1: PUNTEGGI ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = if (isKeyboardOpen && !isTablet) 4.dp else 16.dp, 
                            bottom = if (isKeyboardOpen && !isTablet) 0.dp else if (isTablet) 16.dp else 9.dp
                        )
                ) {
                    // ✨ NASCONDI CORONA SE TASTIERA APERTA (SOLO PHONE) ✨
                    if (!isKeyboardOpen || isTablet) {
                        WinnerBannerRow(puntiVoi = voi.punti, puntiNoi = noi.punti, customIconSize = iconSize)
                    }
                    
                    NameBarRow(
                        nomeNoi = noi.nomeSquad, onNomeNoiChange = onNomeNoiChange,
                        nomeVoi = voi.nomeSquad, onNomeVoiChange = onNomeVoiChange,
                        customFontSize = nameSize
                    )
                    PointSquadRow(
                        puntiNoi = noi.punti,
                        puntiVoi = voi.punti,
                        fireNoi = fireNoi,
                        fireVoi = fireVoi,
                        customFontSize = if (isKeyboardOpen && !isTablet) 65 else pointSize
                    )
                }

                // --- BLOCCO 2: INSERIMENTO E MARAFFA (FLESSIBILE) ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(start = 15.dp, end=15.dp, top = if(isKeyboardOpen && !isTablet)0.dp else 8.dp, bottom = 8.dp),
                    shape = getDynamicRadius(),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = cardElevation)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = if (isTablet) 24.dp else 12.dp)) {
                        InsertPointSquadRow(
                            puntiNoi = puntiInseritiNoi, onPuntiNoiChange = onPuntiNoiChange,
                            puntiVoi = puntiInseritiVoi, onPuntiVoiChange = onPuntiVoiChange,
                            customFontSize = insertFontSize, 
                            customHeight = insertHeight
                        )
                        SwitchMaraffaRow(
                            isMaraffaNoi = isMaraffaNoi, onMaraffaNoiChange = onMaraffaNoiChange,
                            isMaraffaVoi = isMaraffaVoi, onMaraffaVoiChange = onMaraffaVoiChange,
                            customFontSize = maraffaFontSize, 
                            customHeight = insertHeight
                        )

                        // ✨ L'IMMAGINE ORA SI RIDIMENSIONA CON ANIMAZIONE FLUIDA ✨
                        CardImageRow(
                            modifier = Modifier
                                .height(animatedImageHeight)
                                .onGloballyPositioned { coords ->
                                    if (measuredImageHeight == 0.dp && !isKeyboardOpen) {
                                        measuredImageHeight = with(density) { coords.size.height.toDp() }
                                    }
                                },
                            customHeight = imageHeight
                        )
                    }
                }

                // --- BLOCCO 3: COMANDI (FISSO IN FONDO) ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 15.dp, 
                            end = 15.dp, 
                            bottom = if (isKeyboardOpen && !isTablet) 0.dp else 9.dp
                        ),
                    shape = getDynamicRadius(),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = cardElevation)
                ) {
                    ActionButtonsRow(
                        onAddClick = {
                            onAddClick()
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        },
                        onUndoClick = onUndoClick,
                        onMenuClick = onMenuClick,
                        customHeight = if (isKeyboardOpen && !isTablet) 58.dp else buttonHeight
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HorizontalLayout(
    innerPadding: PaddingValues,
    noi: Player,
    voi: Player,
    puntiInseritiNoi: String,
    puntiInseritiVoi: String,
    isMaraffaNoi: Boolean,
    isMaraffaVoi: Boolean,
    fireNoi: Boolean = false,
    fireVoi: Boolean = false,
    onNomeNoiChange: (String) -> Unit,
    onNomeVoiChange: (String) -> Unit,
    onPuntiNoiChange: (String) -> Unit,
    onPuntiVoiChange: (String) -> Unit,
    onMaraffaNoiChange: (Boolean) -> Unit,
    onMaraffaVoiChange: (Boolean) -> Unit,
    onAddClick: () -> Unit,
    onUndoClick: () -> Unit,
    onMenuClick: () -> Unit,
    isTablet: Boolean = false,
    iconSize: Dp = if (isTablet) 55.dp else 40.dp,
    nameSize: Int = if (isTablet) 32 else 24,
    pointSize: Int = if (isTablet) 160 else 120,
    insertFontSize: Int = if (isTablet) 42 else 32,
    insertHeight: Dp = if (isTablet) 90.dp else 80.dp,
    maraffaFontSize: Int = if (isTablet) 20 else 14,
    imageHeight: Dp = if (isTablet) 400.dp else 290.dp,
    buttonHeight: Dp = if (isTablet) 90.dp else 80.dp
) {
    val isKeyboardOpen = WindowInsets.isImeVisible

    val isDark = isSystemInDarkTheme()
    val cardBgColor = if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.White.copy(alpha = 0.55f)
    }
    val cardElevation = 0.dp

    AmbientLightBackground {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .widthIn(max = 1000.dp)
                .padding(
                    top = 16.dp,
                    bottom = if (isKeyboardOpen) 0.dp else 16.dp,
                    start = 24.dp,
                    end = 24.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // --- COLONNA SINISTRA: I Punteggi ---
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                WinnerBannerRow(puntiVoi = voi.punti, puntiNoi = noi.punti, customIconSize = iconSize)
                NameBarRow(
                    nomeNoi = noi.nomeSquad, onNomeNoiChange = onNomeNoiChange,
                    nomeVoi = voi.nomeSquad, onNomeVoiChange = onNomeVoiChange,
                    customFontSize = nameSize
                )
                PointSquadRow(
                    puntiNoi = noi.punti,
                    puntiVoi = voi.punti,
                    fireNoi = fireNoi,
                    fireVoi = fireVoi,
                    customFontSize = pointSize
                )
            }

            // --- COLONNA DESTRA: I Controlli ---
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = if (isKeyboardOpen) Arrangement.Top else Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BannerPubblicitario()
                
                // --- BOX CONTROLLI (FLESSIBILE) ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(vertical = 6.dp),
                    shape = getDynamicRadius(),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = cardElevation)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                        InsertPointSquadRow(
                            puntiNoi = puntiInseritiNoi, onPuntiNoiChange = onPuntiNoiChange,
                            puntiVoi = puntiInseritiVoi, onPuntiVoiChange = onPuntiVoiChange,
                            customFontSize = insertFontSize, customHeight = insertHeight
                        )
                        SwitchMaraffaRow(
                            isMaraffaNoi = isMaraffaNoi, onMaraffaNoiChange = onMaraffaNoiChange,
                            isMaraffaVoi = isMaraffaVoi, onMaraffaVoiChange = onMaraffaVoiChange,
                            customFontSize = maraffaFontSize, customHeight = insertHeight
                        )

                        // ✨ L'IMMAGINE ORA SI RIDIMENSIONA SE LO SPAZIO SCARSEGGIA ✨
                        CardImageRow(
                            modifier = Modifier.weight(1f, fill = false),
                            customHeight = imageHeight
                        )
                    }
                }

                // --- BOX PULSANTI (FISSO IN FONDO) ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 6.dp,
                            bottom = if (isKeyboardOpen) 0.dp else 6.dp
                        ),
                    shape = getDynamicRadius(),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = cardElevation)
                ) {
                    ActionButtonsRow(
                        onAddClick = onAddClick,
                        onUndoClick = onUndoClick,
                        onMenuClick = onMenuClick,
                        customHeight = buttonHeight
                    )
                }
            }
        }
    }
}
