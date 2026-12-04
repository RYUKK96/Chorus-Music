package pushkar.chorus.music.ui.screens.wrapped

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import pushkar.chorus.music.viewmodels.WrappedSongStat
import pushkar.chorus.music.viewmodels.WrappedTriviaQuestion
import pushkar.chorus.music.viewmodels.WrappedUiState
import pushkar.chorus.music.viewmodels.WrappedViewModel

private const val TOTAL_SLIDES = 12
private const val SLIDE_DURATION_MS = 8500L

private val SpotifyLime = Color(0xFF1ED760)
private val ElectricViolet = Color(0xFF9B5DE5)
private val SunsetCoral = Color(0xFFFF4D6D)
private val WarmGold = Color(0xFFFFBE0B)
private val CyanGlow = Color(0xFF00F5D4)
private val DeepObsidian = Color(0xFF08080C)

@Composable
fun WrappedScreen(
    navController: NavController,
    viewModel: WrappedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var currentSlide by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var slideProgress by remember { mutableFloatStateOf(0f) }
    var cardPaletteIndex by remember { mutableIntStateOf(0) }

    // Track trivia answers so auto-advance pauses on quiz slides until answered
    var songQuizChoice by remember(uiState.year) { mutableStateOf<Int?>(null) }
    var ageQuizChoice by remember(uiState.year) { mutableStateOf<Int?>(null) }
    var peakQuizChoice by remember(uiState.year) { mutableStateOf<Int?>(null) }

    val isWaitingForQuizAnswer = when (currentSlide) {
        2 -> uiState.topSongQuiz != null && songQuizChoice == null
        5 -> uiState.listeningAgeQuiz != null && ageQuizChoice == null
        9 -> uiState.peakMomentQuiz != null && peakQuizChoice == null
        else -> false
    }

    LaunchedEffect(currentSlide, isPlaying, uiState.isLoading, isWaitingForQuizAnswer) {
        if (uiState.isLoading || !isPlaying || currentSlide >= TOTAL_SLIDES - 1 || isWaitingForQuizAnswer) {
            if (currentSlide >= TOTAL_SLIDES - 1) slideProgress = 1f
            return@LaunchedEffect
        }
        slideProgress = 0f
        val stepMs = 75L
        val steps = (SLIDE_DURATION_MS / stepMs).toInt()
        for (i in 1..steps) {
            delay(stepMs)
            slideProgress = i.toFloat() / steps.toFloat()
        }
        if (currentSlide < TOTAL_SLIDES - 1) {
            currentSlide += 1
        }
    }

    val slideGradient = remember(currentSlide) {
        when (currentSlide) {
            0 -> Brush.verticalGradient(listOf(Color(0xFF0A2E1A), DeepObsidian, Color(0xFF280F44)))
            1 -> Brush.verticalGradient(listOf(Color(0xFF101D42), DeepObsidian, Color(0xFF0A2E25)))
            2 -> Brush.verticalGradient(listOf(Color(0xFF340E3A), DeepObsidian, Color(0xFF141B3A)))
            3 -> Brush.verticalGradient(listOf(Color(0xFF420D25), DeepObsidian, Color(0xFF1E0E38)))
            4 -> Brush.verticalGradient(listOf(Color(0xFF0A2922), DeepObsidian, Color(0xFF2B1908)))
            5 -> Brush.verticalGradient(listOf(Color(0xFF331D06), DeepObsidian, Color(0xFF210E3A)))
            6 -> Brush.verticalGradient(listOf(Color(0xFF0E293B), DeepObsidian, Color(0xFF35132C)))
            7 -> Brush.verticalGradient(listOf(Color(0xFF2B104A), DeepObsidian, Color(0xFF0C243A)))
            8 -> Brush.verticalGradient(listOf(Color(0xFF361D08), DeepObsidian, Color(0xFF280E22)))
            9 -> Brush.verticalGradient(listOf(Color(0xFF0B2E2B), DeepObsidian, Color(0xFF1A153E)))
            10 -> Brush.verticalGradient(listOf(Color(0xFF0D1E3B), DeepObsidian, Color(0xFF0B2B24)))
            else -> Brush.verticalGradient(listOf(Color(0xFF11111B), DeepObsidian))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bg_orb")
    val orbPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orb_scale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(slideGradient)
    ) {
        // Subtle Spotify-Wrapped geometric background accents
        Canvas(modifier = Modifier.fillMaxSize()) {
            val accent = when (currentSlide % 4) {
                0 -> SpotifyLime
                1 -> SunsetCoral
                2 -> ElectricViolet
                else -> WarmGold
            }
            drawCircle(
                color = accent.copy(alpha = 0.10f),
                radius = size.minDimension * 0.48f * orbPulse,
                center = Offset(size.width * 0.88f, size.height * 0.16f),
            )
            drawCircle(
                color = CyanGlow.copy(alpha = 0.07f),
                radius = size.minDimension * 0.36f * (2f - orbPulse),
                center = Offset(size.width * 0.12f, size.height * 0.84f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.04f),
                radius = size.minDimension * 0.56f,
                center = Offset(size.width * 0.5f, size.height * 0.5f),
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = SpotifyLime,
                    modifier = Modifier.align(Alignment.Center)
                )
                return@Box
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Top segmented story progress bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (i in 0 until TOTAL_SLIDES) {
                        val target = when {
                            i < currentSlide -> 1f
                            i == currentSlide -> slideProgress
                            else -> 0f
                        }
                        val animatedWidth by animateFloatAsState(targetValue = target, label = "seg_$i")
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .clickable { currentSlide = i }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedWidth)
                                    .height(4.dp)
                                    .background(Color.White)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Top header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = "CHORUS WRAPPED · ${uiState.year}",
                            color = SpotifyLime,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { isPlaying = !isPlaying }) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Pause or Resume",
                                tint = Color.White,
                            )
                        }
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Wrapped",
                                tint = Color.White,
                            )
                        }
                    }
                }

                // Main slide area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = currentSlide,
                        transitionSpec = {
                            (fadeIn(tween(320)) + scaleIn(initialScale = 0.96f, animationSpec = tween(320))) togetherWith
                                fadeOut(tween(200))
                        },
                        label = "wrapped_slide",
                    ) { slide ->
                        when (slide) {
                            0 -> WelcomeSlide(
                                uiState = uiState,
                                onSelectYear = { viewModel.selectYear(it) },
                                onStart = { currentSlide = 1 },
                            )
                            1 -> ListeningTimeSlide(uiState = uiState)
                            2 -> TriviaSlide(
                                tag = "POP QUIZ · #1 TRACK",
                                accent = SunsetCoral,
                                question = uiState.topSongQuiz,
                                selectedIndex = songQuizChoice,
                                onSelect = { songQuizChoice = it },
                                onContinue = { currentSlide = 3 },
                            )
                            3 -> TopSongSpotlightSlide(uiState = uiState)
                            4 -> TopSongsDeepDiveSlide(uiState = uiState)
                            5 -> TriviaSlide(
                                tag = "POP QUIZ · LISTENING AGE",
                                accent = WarmGold,
                                question = uiState.listeningAgeQuiz,
                                selectedIndex = ageQuizChoice,
                                onSelect = { ageQuizChoice = it },
                                onContinue = { currentSlide = 6 },
                            )
                            6 -> ListeningAgeRevealSlide(uiState = uiState)
                            7 -> TopArtistsSlide(uiState = uiState)
                            8 -> TopAlbumsSlide(uiState = uiState)
                            9 -> TriviaSlide(
                                tag = "POP QUIZ · PEAK VIBE",
                                accent = CyanGlow,
                                question = uiState.peakMomentQuiz,
                                selectedIndex = peakQuizChoice,
                                onSelect = { peakQuizChoice = it },
                                onContinue = { currentSlide = 10 },
                            )
                            10 -> RhythmAndPersonaSlide(uiState = uiState)
                            else -> ShareableSummarySlide(
                                uiState = uiState,
                                paletteIndex = cardPaletteIndex,
                                onSelectPalette = { cardPaletteIndex = it },
                                onShare = {
                                    val summary = buildString {
                                        appendLine("My Chorus Music Wrapped ${uiState.year}")
                                        appendLine("Minutes Listened: ${uiState.totalMinutes} (${uiState.totalHours} hrs)")
                                        appendLine("Listening Age: ${uiState.listeningAge.age} (${uiState.listeningAge.eraLabel})")
                                        uiState.topSongs.firstOrNull()?.let {
                                            appendLine("Top Song: ${it.title} — ${it.artistName} (${it.plays} plays)")
                                            appendLine("First Played: ${it.firstPlayedDate} · Peak: ${it.peakDayName} at ${it.peakHourLabel}")
                                        }
                                        uiState.topArtists.firstOrNull()?.let {
                                            appendLine("Top Artist: ${it.name}")
                                        }
                                        appendLine("Persona: ${uiState.persona.title}")
                                    }
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, summary)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Chorus Wrapped"))
                                }
                            )
                        }
                    }
                }

                // Bottom Prev / Next Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { if (currentSlide > 0) currentSlide -= 1 },
                        enabled = currentSlide > 0,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Previous",
                            tint = if (currentSlide > 0) Color.White else Color.White.copy(alpha = 0.25f),
                        )
                    }

                    Text(
                        text = "${currentSlide + 1} / $TOTAL_SLIDES",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )

                    IconButton(
                        onClick = { if (currentSlide < TOTAL_SLIDES - 1) currentSlide += 1 },
                        enabled = currentSlide < TOTAL_SLIDES - 1,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Next",
                            tint = if (currentSlide < TOTAL_SLIDES - 1) Color.White else Color.White.copy(alpha = 0.25f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeSlide(
    uiState: WrappedUiState,
    onSelectYear: (Int) -> Unit,
    onStart: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "YOUR ${uiState.year} IN SOUND",
            color = SpotifyLime,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.2.sp,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Ready for your\nChorus Wrapped?",
            color = Color.White,
            fontSize = 38.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "You hit play ${uiState.totalPlays} times across ${uiState.uniqueSongsCount} songs and ${uiState.uniqueArtistsCount} artists.",
            color = Color.White.copy(alpha = 0.80f),
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        if (uiState.availableYears.size > 1) {
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.availableYears.take(4).forEach { yr ->
                    FilterChip(
                        selected = yr == uiState.year,
                        onClick = { onSelectYear(yr) },
                        label = { Text("$yr", fontWeight = FontWeight.Bold) },
                    )
                }
            }
        }
        Spacer(Modifier.height(30.dp))
        Button(
            onClick = onStart,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = SpotifyLime, contentColor = Color.Black),
        ) {
            Text(
                text = "Dive Into ${uiState.year}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun ListeningTimeSlide(uiState: WrappedUiState) {
    val animatedMinutes by animateIntAsState(
        targetValue = uiState.totalMinutes,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "minutes_count",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("TOTAL LISTENING TIME", color = SpotifyLime, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
        Spacer(Modifier.height(6.dp))
        Text("$animatedMinutes", color = Color.White, fontSize = 58.sp, fontWeight = FontWeight.Black)
        Text("minutes (${uiState.totalHours} hours)", color = SpotifyLime, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(Modifier.weight(1f), "Peak Month", uiState.peakMonthName, "${uiState.peakMonthMinutes}m")
            StatTile(Modifier.weight(1f), "Best Streak", "${uiState.longestListeningStreak}d", "${uiState.activeDays} active")
            StatTile(Modifier.weight(1f), "Daily Avg", "${uiState.avgDailyMinutes}m", "${uiState.totalPlays} plays")
        }

        Spacer(Modifier.height(22.dp))
        Text("MONTHLY MOMENTUM", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(8.dp))
        SimpleBarChart(
            values = uiState.monthlyMinutes,
            barColor = ElectricViolet,
            peakColor = SpotifyLime,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(14.dp),
        )
    }
}

@Composable
private fun TriviaSlide(
    tag: String,
    accent: Color,
    question: WrappedTriviaQuestion?,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        if (question == null) {
            Text("Keep listening to unlock interactive Wrapped trivia!", color = Color.White.copy(alpha = 0.8f), textAlign = TextAlign.Center)
            return
        }
        Text(tag, color = accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
        Spacer(Modifier.height(8.dp))
        Text(question.prompt, color = Color.White, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(6.dp))
        Text(question.subtitle, color = Color.White.copy(alpha = 0.75f), fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))

        question.options.forEachIndexed { idx, label ->
            val isSelected = selectedIndex == idx
            val isCorrect = idx == question.correctIndex
            val answered = selectedIndex != null

            val bg = when {
                !answered -> Color.White.copy(alpha = 0.10f)
                isCorrect -> SpotifyLime.copy(alpha = 0.28f)
                isSelected && !isCorrect -> SunsetCoral.copy(alpha = 0.28f)
                else -> Color.White.copy(alpha = 0.05f)
            }
            val border = when {
                !answered -> Color.White.copy(alpha = 0.18f)
                isCorrect -> SpotifyLime
                isSelected && !isCorrect -> SunsetCoral
                else -> Color.Transparent
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bg,
                border = BorderStroke(1.5.dp, border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable(enabled = !answered) { onSelect(idx) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (answered && isCorrect) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SpotifyLime)
                    }
                }
            }
        }

        AnimatedVisibility(visible = selectedIndex != null) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                val gotItRight = selectedIndex == question.correctIndex
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = (if (gotItRight) SpotifyLime else WarmGold).copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (gotItRight) "NAILED IT!" else "PLOT TWIST!",
                            color = if (gotItRight) SpotifyLime else WarmGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(question.revealNote, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onContinue,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("See the Full Reveal", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun TopSongSpotlightSlide(uiState: WrappedUiState) {
    val top = uiState.topSongs.firstOrNull()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("YOUR #1 SONG OF ${uiState.year}", color = SunsetCoral, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp)
        Spacer(Modifier.height(16.dp))
        if (top == null) {
            Text("Keep listening to unlock your #1 track!", color = Color.White.copy(alpha = 0.7f))
        } else {
            AsyncImage(
                model = top.thumbnailUrl,
                contentDescription = top.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(172.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = top.title,
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = top.artistName, color = SunsetCoral, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(Modifier.weight(1f), "Plays", "${top.plays}", "times")
                StatTile(Modifier.weight(1f), "Minutes", "${top.minutes}", "min")
                StatTile(Modifier.weight(1f), "Share", "${top.sharePercent}%", "of year")
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.10f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("TRACK DOSSIER", color = SpotifyLime, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
                    FactLine("First Played", top.firstPlayedDate)
                    FactLine("Peak Vibe", "${top.peakDayName}s at ${top.peakHourLabel} (${top.peakTimeBucket})")
                    FactLine("Biggest Obsession", "${top.peakDatePlays} plays on ${top.peakDateLabel}")
                }
            }
        }
    }
}

@Composable
private fun TopSongsDeepDiveSlide(uiState: WrappedUiState) {
    var expandedIndex by remember { mutableIntStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("TOP 5 SONGS · TAP FOR FACTS", color = SpotifyLime, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
        Text("Your Top 5 Breakdown", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(14.dp))
        uiState.topSongs.forEachIndexed { idx, song ->
            ExpandableSongFactCard(
                rank = idx + 1,
                song = song,
                expanded = expandedIndex == idx,
                onToggle = { expandedIndex = if (expandedIndex == idx) -1 else idx },
            )
            Spacer(Modifier.height(9.dp))
        }
    }
}

@Composable
private fun ExpandableSongFactCard(
    rank: Int,
    song: WrappedSongStat,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = if (expanded) 0.14f else 0.08f),
        border = if (expanded) BorderStroke(1.dp, SpotifyLime.copy(alpha = 0.6f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$rank",
                    color = if (rank == 1) SpotifyLime else Color.White.copy(alpha = 0.65f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.width(26.dp),
                    textAlign = TextAlign.Center,
                )
                AsyncImage(
                    model = song.thumbnailUrl,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.12f)),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(song.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${song.artistName} · ${song.plays} plays", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = SpotifyLime,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp, start = 6.dp, end = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    FactLine("First Played", song.firstPlayedDate)
                    FactLine("Most Played Time", "${song.peakHourLabel} (${song.peakTimeBucket})")
                    FactLine("Favorite Day", "${song.peakDayName} (${song.peakDayPercent}% of plays)")
                    FactLine("Biggest Day", "${song.peakDatePlays} plays on ${song.peakDateLabel}")
                    if (song.longestStreakDays > 1) {
                        FactLine("Longest Streak", "${song.longestStreakDays} days in a row")
                    }
                }
            }
        }
    }
}

@Composable
private fun ListeningAgeRevealSlide(uiState: WrappedUiState) {
    val ageInfo = uiState.listeningAge
    val animatedAge by animateIntAsState(
        targetValue = ageInfo.age,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "listening_age_num",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("YOUR LISTENING AGE", color = WarmGold, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "$animatedAge",
            color = Color.White,
            fontSize = 86.sp,
            fontWeight = FontWeight.Black,
        )
        Surface(
            shape = CircleShape,
            color = WarmGold.copy(alpha = 0.20f),
            border = BorderStroke(1.dp, WarmGold),
        ) {
            Text(
                text = ageInfo.eraLabel.uppercase(),
                color = WarmGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.3.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = ageInfo.blurb,
            color = Color.White.copy(alpha = 0.86f),
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
        Spacer(Modifier.height(18.dp))
        if (ageInfo.averageReleaseYear != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(Modifier.weight(1f), "Avg Era", "${ageInfo.averageReleaseYear}", "weighted")
                StatTile(Modifier.weight(1f), "Oldest Spin", "${ageInfo.oldestSongYear ?: "-"}", ageInfo.oldestSongTitle ?: "")
                StatTile(Modifier.weight(1f), "Freshest", "${ageInfo.newestSongYear ?: "-"}", ageInfo.newestSongTitle ?: "")
            }
        }
    }
}

@Composable
private fun TopArtistsSlide(uiState: WrappedUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("MOST STREAMED VOICES", color = ElectricViolet, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
        Text("Your Top Artists", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(16.dp))
        uiState.topArtists.forEachIndexed { idx, artist ->
            val sub = buildString {
                append("${artist.sharePercent}% of listening")
                if (!artist.topSongTitle.isNullOrBlank()) {
                    append(" · #1: ${artist.topSongTitle}")
                }
            }
            RankedRow(
                rank = idx + 1,
                title = artist.name,
                subtitle = sub,
                metric = "${artist.minutes}m",
                thumbnailUrl = artist.thumbnailUrl,
                accent = ElectricViolet,
                circularArt = true,
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun TopAlbumsSlide(uiState: WrappedUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("COMPLETE WORLDS", color = WarmGold, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
        Text("Your Top Albums", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(16.dp))
        uiState.topAlbums.forEachIndexed { idx, album ->
            RankedRow(
                rank = idx + 1,
                title = album.title,
                subtitle = "${album.uniqueSongs} tracks spun · ${album.plays} plays",
                metric = "${album.minutes}m",
                thumbnailUrl = album.thumbnailUrl,
                accent = WarmGold,
                circularArt = false,
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun RhythmAndPersonaSlide(uiState: WrappedUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White.copy(alpha = 0.10f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("YOUR LISTENING PERSONA", color = SpotifyLime, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(4.dp))
                Text(uiState.persona.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(6.dp))
                Text(uiState.persona.description, color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(Modifier.weight(1f), "Peak Hour", uiState.peakHourLabel, uiState.peakTimeBucket)
            StatTile(Modifier.weight(1f), "Top Day", uiState.peakDayName.take(3), "favorite")
            StatTile(Modifier.weight(1f), "Replay", "${uiState.repeatIndex}x", "per song")
        }
        Spacer(Modifier.height(18.dp))
        Text("24-HOUR LISTENING CLOCK", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(8.dp))
        SimpleBarChart(
            values = uiState.hourlyMinutes,
            barColor = CyanGlow,
            peakColor = SpotifyLime,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(14.dp),
        )
    }
}

@Composable
private fun ShareableSummarySlide(
    uiState: WrappedUiState,
    paletteIndex: Int,
    onSelectPalette: (Int) -> Unit,
    onShare: () -> Unit,
) {
    val palettes = listOf(
        Pair("Lime", listOf(SpotifyLime, Color(0xFF0A3A20))),
        Pair("Violet", listOf(ElectricViolet, Color(0xFF150D30))),
        Pair("Coral", listOf(SunsetCoral, Color(0xFF2D0D18))),
        Pair("Gold", listOf(WarmGold, Color(0xFF261808))),
    )
    val selected = palettes[paletteIndex.coerceIn(0, palettes.lastIndex)]
    val isBright = paletteIndex == 0 || paletteIndex == 3
    val primaryText = if (isBright) Color(0xFF06120B) else Color.White
    val secondaryText = if (isBright) Color(0xFF06120B).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.82f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            palettes.forEachIndexed { idx, p ->
                FilterChip(
                    selected = idx == paletteIndex,
                    onClick = { onSelectPalette(idx) },
                    label = { Text(p.first, fontSize = 12.sp) },
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(selected.second))
                .padding(20.dp)
        ) {
            Column {
                Text("CHORUS MUSIC WRAPPED", color = secondaryText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                Text("${uiState.year} Summary", color = primaryText, fontSize = 26.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${uiState.totalMinutes} min · Listening Age ${uiState.listeningAge.age}",
                    color = primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(12.dp))
                Text("TOP ARTISTS", color = secondaryText, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                uiState.topArtists.take(5).forEachIndexed { i, a ->
                    Text("${i + 1}. ${a.name}", color = primaryText, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(10.dp))
                Text("TOP SONGS", color = secondaryText, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                uiState.topSongs.take(5).forEachIndexed { i, s ->
                    Text("${i + 1}. ${s.title}", color = primaryText, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(12.dp))
                Text("${uiState.persona.title} · Peak ${uiState.peakDayName} ${uiState.peakHourLabel}", color = secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onShare,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = SpotifyLime, contentColor = Color.Black),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Share Your Wrapped", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun FactLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(12.dp))
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
    }
}

@Composable
private fun StatTile(modifier: Modifier, label: String, value: String, sub: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.10f),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label.uppercase(), color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RankedRow(
    rank: Int,
    title: String,
    subtitle: String,
    metric: String,
    thumbnailUrl: String?,
    accent: Color,
    circularArt: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.09f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$rank",
                color = if (rank == 1) accent else Color.White.copy(alpha = 0.6f),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.width(28.dp),
                textAlign = TextAlign.Center,
            )
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(if (circularArt) CircleShape else RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.12f)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Text(metric, color = accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun SimpleBarChart(
    values: List<Int>,
    barColor: Color,
    peakColor: Color,
    modifier: Modifier = Modifier,
) {
    val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas
        val gap = 4.dp.toPx()
        val barWidth = ((size.width - gap * (values.size - 1)) / values.size).coerceAtLeast(2f)
        values.forEachIndexed { idx, v ->
            val ratio = (v.toFloat() / maxVal.toFloat()).coerceIn(0.04f, 1f)
            val barH = size.height * ratio
            val x = idx * (barWidth + gap)
            val y = size.height - barH
            drawRoundRect(
                color = if (v == maxVal && v > 0) peakColor else barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(6f, 6f),
            )
        }
    }
}
