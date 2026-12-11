package com.example.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ble.CodecStatusMonitor
import com.example.data.HiddenScenes
import com.example.data.HomeToolProfiles
import com.example.data.NowPlayingApp
import com.example.data.SoftwareAncController
import com.example.ui.theme.ImmersiveBackground
import com.example.ui.theme.ImmersiveLavenderAccent
import com.example.ui.theme.ImmersiveNavBackground
import com.example.ui.theme.ImmersiveSurfaceActive
import com.example.ui.theme.ImmersiveTextSecondary
import com.example.ui.theme.ImmersiveYtRed

enum class SoundMaxTab(
    val title: String,
    val icon: ImageVector,
    val testTag: String
) {
    YT_MUSIC("YT Music", Icons.Default.MusicNote, "nav_tab_yt_music"),
    EQUALIZER("10-Band EQ", Icons.Default.GraphicEq, "nav_tab_equalizer"),
    HEADPHONE("Headphone", Icons.Default.Headphones, "nav_tab_headphone"),
    AI_STUDIO("AI Studio", Icons.Default.AutoAwesome, "nav_tab_ai_studio"),
    HEARING("Gehoor", Icons.Default.Hearing, "nav_tab_hearing")
}

@Composable
fun SoundMaxApp(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("soundmax_ui", Context.MODE_PRIVATE) }
    var selectedTab by remember {
        mutableStateOf(
            SoundMaxTab.values().firstOrNull { it.name == prefs.getString("last_tab", null) }
                ?: SoundMaxTab.YT_MUSIC
        )
    }
    val sceneController = remember(viewModel) { SceneController(viewModel) }
    val softwareAncController = remember { SoftwareAncController(context) }
    val codecMonitor = remember { CodecStatusMonitor(context) }

    LaunchedEffect(Unit) { HiddenScenes.maybeAutoSlim(context) }

    DisposableEffect(viewModel) {
        NowPlayingApp.onBoundPreset = { viewModel.applyPreset(it) }
        onDispose { NowPlayingApp.onBoundPreset = null }
    }

    val isDspEnabled by viewModel.dspManager.isDspEnabled.collectAsStateWithLifecycle()
    val currentPreset by viewModel.dspManager.currentPreset.collectAsStateWithLifecycle()
    val activeAnc by viewModel.dspManager.ancMode.collectAsStateWithLifecycle()
    val selectedCodec by viewModel.dspManager.selectedCodec.collectAsStateWithLifecycle()
    val headsetStatus by sceneController.headsetStatus.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(ImmersiveBackground),
        topBar = {
            MasterDspStatusBar(
                isDspEnabled = isDspEnabled,
                currentPreset = currentPreset,
                activeAnc = activeAnc,
                codecName = selectedCodec.codecName.split(" ").lastOrNull() ?: selectedCodec.name,
                onToggleDsp = { viewModel.setDspEnabled(it) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = ImmersiveNavBackground,
                tonalElevation = 0.dp,
                modifier = Modifier.testTag("soundmax_bottom_navigation")
            ) {
                SoundMaxTab.values().forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            selectedTab = tab
                            prefs.edit().putString("last_tab", tab.name).apply()
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = (-0.2).sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (tab == SoundMaxTab.YT_MUSIC) ImmersiveYtRed else ImmersiveLavenderAccent,
                            selectedTextColor = if (tab == SoundMaxTab.YT_MUSIC) ImmersiveYtRed else ImmersiveLavenderAccent,
                            indicatorColor = ImmersiveSurfaceActive,
                            unselectedIconColor = ImmersiveTextSecondary,
                            unselectedTextColor = ImmersiveTextSecondary
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ImmersiveBackground)
        ) {
            ListeningScenesBar(sceneController = sceneController)
            TodayStatusBar(batteryPercent = headsetStatus.batteryPercent)
            NetworkQualityBar()
            CodecStatusBar(monitor = codecMonitor)
            FeatureFinderBar()
            ActiveHoldsBar()
            WhyNowBar()
            LdacStatusBar(sceneController = sceneController)
            SmartSuggestBar(sceneController = sceneController)
            RecentScenesBar(sceneController = sceneController)
            ReconnectBar(sceneController = sceneController)
            CodecChipBar(
                batteryPercent = headsetStatus.batteryPercent,
                rssi = headsetStatus.rssiDbm
            )
            FavoritesBar(viewModel = viewModel)
            HomeExtrasBar { pid ->
                if (HomeToolProfiles.shows(pid, "night")) NightModeBar()
                if (HomeToolProfiles.shows(pid, "talkthrough")) TalkThroughBar()
                if (HomeToolProfiles.shows(pid, "duck")) DuckBar()
                if (HomeToolProfiles.shows(pid, "talkboost")) TalkBoostBar(viewModel = viewModel)
                if (HomeToolProfiles.shows(pid, "focus")) FocusBar()
                if (HomeToolProfiles.shows(pid, "context")) ContextChipsBar()
                if (HomeToolProfiles.shows(pid, "meeting")) MeetingBar()
                if (HomeToolProfiles.shows(pid, "multipoint")) MultipointBar()
                if (HomeToolProfiles.shows(pid, "folder")) SceneFolderBar(sceneController = sceneController)
                if (HomeToolProfiles.shows(pid, "kidsafe")) KidSafeBar()
                if (HomeToolProfiles.shows(pid, "appmix")) AppMixBar(viewModel = viewModel)
                if (HomeToolProfiles.shows(pid, "volcap")) AppVolumeCapBar()
                if (HomeToolProfiles.shows(pid, "haptic")) HapticIntensityBar()
                if (HomeToolProfiles.shows(pid, "seal")) SealCheckBar()
                if (HomeToolProfiles.shows(pid, "weekly")) WeeklyListenBar()
                if (HomeToolProfiles.shows(pid, "outdoor")) OutdoorSafetyBar()
                if (HomeToolProfiles.shows(pid, "budget")) DailyBudgetBar()
                if (HomeToolProfiles.shows(pid, "streak")) ListenStreakBar()
                if (HomeToolProfiles.shows(pid, "sleeptimer")) SleepTimerBar()
                if (HomeToolProfiles.shows(pid, "quiet")) QuietHoursBar()
                if (HomeToolProfiles.shows(pid, "saver")) BatterySaverBar()
                if (HomeToolProfiles.shows(pid, "backup")) BackupBar(viewModel = viewModel)
                AutomationDigestBar()
                AutoPinHoursBar()
                TravelLockBar()
                BatteryEtaBar(headsetStatus.batteryPercent)
                SmartBatteryBar(currentLevel = headsetStatus.batteryPercent, codecName = selectedCodec.name)
                SlimCatalogBar()
                OneTapBar()
                BestNowConnectBar()
                CrossfeedBar()
                BalanceMonoBar()
                BatteryHistoryBar()
                GattInsightBar(sceneController = sceneController)
                FindHeadsetBar(viewModel = viewModel, sceneController = sceneController)
                GenreEqBar(viewModel = viewModel)
                MicRmsBar()
                PlacePinBar()
                GeofenceBar()
                HeadTrackCalibBar()
                SpatialHorizonBar()
                AppEqBar(viewModel = viewModel)
                EqUndoBar(viewModel = viewModel)
                EqSlotsBar(viewModel = viewModel)
                EqToolsBar(viewModel = viewModel)
                AutoEqBar(viewModel = viewModel)
                EqShapeBar(viewModel = viewModel)
                ParametricEqBar(viewModel = viewModel)
                SoftwareAncBar(controller = softwareAncController)
            }
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    SoundMaxTab.YT_MUSIC -> {
                        YtMusicScreen(
                            viewModel = viewModel,
                            onNavigateToEq = { selectedTab = SoundMaxTab.EQUALIZER },
                            onNavigateToAi = { selectedTab = SoundMaxTab.AI_STUDIO }
                        )
                    }
                    SoundMaxTab.EQUALIZER -> {
                        Column {
                            CodecChipBar(
                                batteryPercent = headsetStatus.batteryPercent,
                                rssi = headsetStatus.rssiDbm
                            )
                            EqualizerScreen(viewModel = viewModel)
                        }
                    }
                    SoundMaxTab.HEADPHONE -> {
                        HeadphoneScreen(viewModel = viewModel)
                    }
                    SoundMaxTab.AI_STUDIO -> {
                        AcousticAiScreen(
                            viewModel = viewModel,
                            onNavigateToEq = { selectedTab = SoundMaxTab.EQUALIZER }
                        )
                    }
                    SoundMaxTab.HEARING -> {
                        Column {
                            WeeklyDoseBar()
                            HearingTestScreen(
                                viewModel = viewModel,
                                onNavigateToEq = { selectedTab = SoundMaxTab.EQUALIZER }
                            )
                        }
                    }
                }
            }
        }
    }
}
