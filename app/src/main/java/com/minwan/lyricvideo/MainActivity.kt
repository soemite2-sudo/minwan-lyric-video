package com.minwan.lyricvideo

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.minwan.lyricvideo.audio.AudioPlayerManager
import com.minwan.lyricvideo.data.LyricsSyncRepository
import com.minwan.lyricvideo.data.SrtLrcFormatter
import com.minwan.lyricvideo.data.VideoExportManager
import com.minwan.lyricvideo.data.VisualBackendRepository
import com.minwan.lyricvideo.model.*
import com.minwan.lyricvideo.ui.components.WaveformBar
import com.minwan.lyricvideo.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MinwanLyricVideoTheme {
                MinwanLyricVideoApp()
            }
        }
    }
}

enum class StudioTab(val title: String) {
    AUDIO("Audio"),
    LYRICS("Lyrics"),
    VISUAL("Visual"),
    EXPORT("Export")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinwanLyricVideoApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playerManager = remember { AudioPlayerManager(context) }
    val syncRepo = remember { LyricsSyncRepository() }
    val visualRepo = remember { VisualBackendRepository() }
    val exportManager = remember { VideoExportManager(context) }

    var selectedTab by remember { mutableStateOf(StudioTab.AUDIO) }
    var state by remember { mutableStateOf(ProjectState()) }
    var ffmpegPreview by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        onDispose { playerManager.release() }
    }

    LaunchedEffect(state.isPlaying) {
        while (state.isPlaying) {
            state = state.copy(
                currentPositionMs = playerManager.currentPositionMs(),
                isPlaying = playerManager.isPlaying()
            )
            delay(200)
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "audio_track"
            state = state.copy(audioUri = uri, audioFileName = fileName, statusMessage = "Loading audio...")
            playerManager.load(uri) { dur ->
                state = state.copy(durationMs = dur, statusMessage = "Audio ready")
            }
            scope.launch {
                val samples = playerManager.extractWaveform(uri)
                state = state.copy(waveformSamples = samples)
            }
        }
    }

    Scaffold(
        containerColor = StudioBackground,
        topBar = {
            TopAppBar(
                title = { Text("MINWAN LYRIC VIDEO") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = StudioSurface)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = StudioSurface) {
                StudioTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        StudioTab.AUDIO -> Icons.Default.GraphicEq
                        StudioTab.LYRICS -> Icons.Default.Lyrics
                        StudioTab.VISUAL -> Icons.Default.AutoAwesome
                        StudioTab.EXPORT -> Icons.Default.MovieCreation
                    }
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(icon, contentDescription = tab.title) },
                        label = { Text(tab.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = StudioAccent,
                            selectedTextColor = StudioAccent
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when (selectedTab) {
                StudioTab.AUDIO -> AudioStudioScreen(
                    state = state,
                    onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
                    onTogglePlay = {
                        if (playerManager.isPlaying()) {
                            playerManager.pause()
                            state = state.copy(isPlaying = false)
                        } else if (state.audioUri != null) {
                            playerManager.play()
                            state = state.copy(isPlaying = true)
                        }
                    },
                    onSeekFraction = { frac ->
                        val target = (state.durationMs * frac).toLong()
                        playerManager.seekTo(target)
                        state = state.copy(currentPositionMs = target)
                    },
                    onTitleChange = { state = state.copy(title = it) }
                )

                StudioTab.LYRICS -> LyricsEditorScreen(
                    state = state,
                    onLyricsChange = { state = state.copy(rawLyrics = it) },
                    onAutoSync = {
                        scope.launch {
                            state = state.copy(isSyncing = true, statusMessage = "AI Auto Sync running...")
                            syncRepo.autoSyncLyrics(state.audioUri, state.durationMs, state.rawLyrics)
                                .onSuccess { lines ->
                                    state = state.copy(
                                        syncedLyrics = lines,
                                        isSyncing = false,
                                        statusMessage = "Synced ${lines.size} lines"
                                    )
                                }
                                .onFailure { err ->
                                    state = state.copy(
                                        isSyncing = false,
                                        statusMessage = err.message ?: "Sync failed"
                                    )
                                }
                        }
                    },
                    onSeekToLine = { line ->
                        playerManager.seekTo(line.startMs)
                        state = state.copy(currentPositionMs = line.startMs)
                    }
                )

                StudioTab.VISUAL -> AiVisualizerScreen(
                    state = state,
                    onPromptChange = { state = state.copy(visualPrompt = it) },
                    onTemplateSelect = { state = state.copy(selectedTemplate = it) },
                    onGenerate = {
                        scope.launch {
                            state = state.copy(isGeneratingVisual = true, statusMessage = "Generating visual...")
                            visualRepo.generateBackground(state.visualPrompt, state.aspectRatio)
                                .onSuccess { url ->
                                    state = state.copy(
                                        generatedBackgroundPath = url,
                                        isGeneratingVisual = false,
                                        statusMessage = "Background ready"
                                    )
                                }
                                .onFailure { err ->
                                    state = state.copy(
                                        isGeneratingVisual = false,
                                        statusMessage = err.message ?: "Visual generation failed"
                                    )
                                }
                        }
                    }
                )

                StudioTab.EXPORT -> ExportScreen(
                    state = state,
                    ffmpegPreview = ffmpegPreview,
                    onAspectChange = { state = state.copy(aspectRatio = it) },
                    onQualityChange = { state = state.copy(exportQuality = it) },
                    onAnimationChange = { state = state.copy(textAnimation = it) },
                    onPrepareExport = {
                        scope.launch {
                            state = state.copy(isExporting = true, exportProgress = 0.25f)
                            runCatching {
                                exportManager.prepareExport(state)
                            }.onSuccess { plan ->
                                ffmpegPreview = plan.ffmpegCommand
                                state = state.copy(
                                    isExporting = false,
                                    exportProgress = 1f,
                                    lastOutputPath = plan.outputFile.absolutePath,
                                    statusMessage = "ASS subtitles & FFmpeg command ready"
                                )
                            }.onFailure { error ->
                                state = state.copy(
                                    isExporting = false,
                                    exportProgress = 0f,
                                    statusMessage = error.message ?: "Export preparation failed"
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AudioStudioScreen(
    state: ProjectState,
    onPickAudio: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    onTitleChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Audio Studio", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = state.title,
            onValueChange = onTitleChange,
            label = { Text("သီချင်းအမည်") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onPickAudio, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.AudioFile, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Audio ရွေးရန် (MP3, WAV, FLAC, AAC)")
        }
        Card(colors = CardDefaults.cardColors(containerColor = StudioSurface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(state.audioFileName ?: "No audio selected", color = StudioTextSecondary)
                val progress = if (state.durationMs > 0) {
                    (state.currentPositionMs.toFloat() / state.durationMs).coerceIn(0f, 1f)
                } else 0f
                WaveformBar(
                    samples = state.waveformSamples,
                    progress = progress,
                    onSeekFraction = onSeekFraction
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(SrtLrcFormatter.formatDisplayClock(state.currentPositionMs))
                    IconButton(onClick = onTogglePlay) {
                        Icon(
                            if (state.isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                            contentDescription = "Play/Pause",
                            tint = StudioAccent,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Text(SrtLrcFormatter.formatDisplayClock(state.durationMs))
                }
            }
        }
    }
}

@Composable
private fun LyricsEditorScreen(
    state: ProjectState,
    onLyricsChange: (String) -> Unit,
    onAutoSync: () -> Unit,
    onSeekToLine: (LyricLine) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Lyrics Editor — AI Auto Sync", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = state.rawLyrics,
            onValueChange = onLyricsChange,
            label = { Text("မြန်မာစာသားများ (တစ်ကြောင်းချင်း)") },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        )
        Button(
            onClick = onAutoSync,
            enabled = !state.isSyncing,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isSyncing) "Syncing..." else "Run AI Auto Sync")
        }
        Text("Timeline (${state.syncedLyrics.size} lines)", color = StudioTextSecondary)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(state.syncedLyrics) { line ->
                val isActive = state.currentPositionMs in line.startMs..line.endMs
                Card(
                    onClick = { onSeekToLine(line) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) StudioSurfaceElevated else StudioSurface
                    )
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(line.text, modifier = Modifier.weight(1f))
                        Text(
                            SrtLrcFormatter.formatLrcTime(line.startMs),
                            color = if (isActive) StudioAccentGold else StudioTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiVisualizerScreen(
    state: ProjectState,
    onPromptChange: (String) -> Unit,
    onTemplateSelect: (VisualTemplate) -> Unit,
    onGenerate: () -> Unit
) {
    Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("AI Visualizer", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = state.visualPrompt,
            onValueChange = onPromptChange,
            label = { Text("Background Visual Prompt") },
            modifier = Modifier.fillMaxWidth()
        )
        Text("Templates", color = StudioTextSecondary)
        VisualTemplate.entries.forEach { tpl ->
            Card(
                onClick = { onTemplateSelect(tpl) },
                colors = CardDefaults.cardColors(
                    containerColor = if (state.selectedTemplate == tpl) StudioSurfaceElevated else StudioSurface
                )
            ) {
                Column(Modifier.padding(12.dp).fillMaxWidth()) {
                    Text(tpl.label, color = if (state.selectedTemplate == tpl) StudioAccentGold else StudioTextPrimary)
                    Text(tpl.description, style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
                }
            }
        }
        Button(onClick = onGenerate, enabled = !state.isGeneratingVisual, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.isGeneratingVisual) "Generating..." else "Generate AI Background")
        }
        if (state.generatedBackgroundPath != null) {
            Text("Asset: ${state.generatedBackgroundPath}", color = StudioSuccess)
        }
    }
}

@Composable
private fun ExportScreen(
    state: ProjectState,
    ffmpegPreview: String,
    onAspectChange: (AspectRatioPreset) -> Unit,
    onQualityChange: (ExportQuality) -> Unit,
    onAnimationChange: (TextAnimationPreset) -> Unit,
    onPrepareExport: () -> Unit
) {
    Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Video Export", style = MaterialTheme.typography.headlineSmall)
        Text("Aspect Ratio", color = StudioTextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AspectRatioPreset.entries.forEach { preset ->
                FilterChip(
                    selected = state.aspectRatio == preset,
                    onClick = { onAspectChange(preset) },
                    label = { Text(preset.label) }
                )
            }
        }
        Text("Quality", color = StudioTextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExportQuality.entries.forEach { quality ->
                FilterChip(
                    selected = state.exportQuality == quality,
                    onClick = { onQualityChange(quality) },
                    label = { Text(quality.label) }
                )
            }
        }
        Text("Text Animation", color = StudioTextSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextAnimationPreset.entries.take(2).forEach { anim ->
                FilterChip(
                    selected = state.textAnimation == anim,
                    onClick = { onAnimationChange(anim) },
                    label = { Text(anim.label) }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextAnimationPreset.entries.drop(2).forEach { anim ->
                FilterChip(
                    selected = state.textAnimation == anim,
                    onClick = { onAnimationChange(anim) },
                    label = { Text(anim.label) }
                )
            }
        }
        Button(onClick = onPrepareExport, enabled = !state.isExporting, modifier = Modifier.fillMaxWidth()) {
            Text("Prepare MP4 Export (${state.aspectRatio.label} • ${state.exportQuality.label})")
        }
        if (state.exportProgress > 0f) {
            LinearProgressIndicator(progress = { state.exportProgress }, modifier = Modifier.fillMaxWidth())
        }
        Text("Status: ${state.statusMessage}", color = StudioTextSecondary)
        if (ffmpegPreview.isNotBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = StudioSurface)) {
                Text(
                    "FFmpeg Command:\n$ffmpegPreview",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
