package pushkar.chorus.music.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import pushkar.chorus.music.db.MusicDatabase
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToInt

data class WrappedSongStat(
    val id: String,
    val title: String,
    val artistName: String,
    val albumName: String?,
    val thumbnailUrl: String?,
    val plays: Int,
    val minutes: Int,
    val sharePercent: Float,
    val releaseYear: Int?,
    val firstPlayedDate: String,
    val peakHourLabel: String,
    val peakTimeBucket: String,
    val peakDayName: String,
    val peakDayPercent: Int,
    val peakDateLabel: String,
    val peakDatePlays: Int,
    val longestStreakDays: Int,
    val interestingFact: String,
)

data class WrappedArtistStat(
    val id: String,
    val name: String,
    val thumbnailUrl: String?,
    val plays: Int,
    val minutes: Int,
    val sharePercent: Float,
    val topSongTitle: String?,
)

data class WrappedAlbumStat(
    val id: String,
    val title: String,
    val thumbnailUrl: String?,
    val plays: Int,
    val minutes: Int,
    val uniqueSongs: Int,
)

data class WrappedPersona(
    val title: String,
    val badge: String,
    val description: String,
)

data class WrappedListeningAge(
    val age: Int,
    val eraLabel: String,
    val averageReleaseYear: Int?,
    val oldestSongTitle: String?,
    val oldestSongYear: Int?,
    val newestSongTitle: String?,
    val newestSongYear: Int?,
    val blurb: String,
)

data class WrappedTriviaQuestion(
    val prompt: String,
    val subtitle: String,
    val options: List<String>,
    val correctIndex: Int,
    val revealNote: String,
)

data class WrappedUiState(
    val isLoading: Boolean = true,
    val year: Int = LocalDate.now().year,
    val availableYears: List<Int> = listOf(LocalDate.now().year),
    val totalMinutes: Int = 0,
    val totalHours: Float = 0f,
    val totalPlays: Int = 0,
    val uniqueSongsCount: Int = 0,
    val uniqueArtistsCount: Int = 0,
    val uniqueAlbumsCount: Int = 0,
    val avgDailyMinutes: Int = 0,
    val activeDays: Int = 0,
    val longestListeningStreak: Int = 0,
    val topSongs: List<WrappedSongStat> = emptyList(),
    val topArtists: List<WrappedArtistStat> = emptyList(),
    val topAlbums: List<WrappedAlbumStat> = emptyList(),
    val monthlyMinutes: List<Int> = List(12) { 0 },
    val hourlyMinutes: List<Int> = List(24) { 0 },
    val peakMonthName: String = "Dec",
    val peakMonthMinutes: Int = 0,
    val peakHourLabel: String = "9 PM",
    val peakTimeBucket: String = "Evening",
    val peakDayName: String = "Sunday",
    val repeatIndex: Float = 0f,
    val persona: WrappedPersona = WrappedPersona(
        title = "The Balanced Curator",
        badge = "Harmonic Explorer",
        description = "You blend comfort favorites with steady discovery across every mood."
    ),
    val listeningAge: WrappedListeningAge = WrappedListeningAge(
        age = 24,
        eraLabel = "Modern Classic",
        averageReleaseYear = null,
        oldestSongTitle = null,
        oldestSongYear = null,
        newestSongTitle = null,
        newestSongYear = null,
        blurb = "Your taste bridges fresh releases with timeless replay favorites."
    ),
    val topSongQuiz: WrappedTriviaQuestion? = null,
    val listeningAgeQuiz: WrappedTriviaQuestion? = null,
    val peakMomentQuiz: WrappedTriviaQuestion? = null,
)

@HiltViewModel
class WrappedViewModel @Inject constructor(
    private val database: MusicDatabase,
) : ViewModel() {

    val selectedYear = MutableStateFlow(LocalDate.now().year)

    private val fullDateFmt = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
    private val shortDateFmt = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)

    val uiState: StateFlow<WrappedUiState> = combine(
        database.events(),
        selectedYear,
    ) { allEvents, targetYear ->
        val years = allEvents
            .map { it.event.timestamp.year }
            .distinct()
            .sortedDescending()
            .ifEmpty { listOf(targetYear) }

        val effectiveYear = if (targetYear in years) targetYear else years.first()
        val yearEvents = allEvents.filter { it.event.timestamp.year == effectiveYear }

        if (yearEvents.isEmpty()) {
            return@combine WrappedUiState(
                isLoading = false,
                year = effectiveYear,
                availableYears = years,
            )
        }

        val monthlyMs = LongArray(12)
        val hourlyMs = LongArray(24)
        val weekdayMs = LongArray(7)
        val activeDates = HashSet<LocalDate>()

        data class SongAcc(
            val id: String,
            val title: String,
            val artistName: String,
            val albumName: String?,
            val thumbnailUrl: String?,
            val releaseYear: Int?,
            var ms: Long = 0L,
            var plays: Int = 0,
            var firstPlayed: LocalDateTime? = null,
            val hourCounts: IntArray = IntArray(24),
            val weekdayCounts: IntArray = IntArray(7),
            val dateCounts: HashMap<LocalDate, Int> = HashMap(),
        )

        data class ArtistAcc(
            val id: String,
            val name: String,
            val thumbnailUrl: String?,
            var ms: Long = 0L,
            var plays: Int = 0,
            val songMs: HashMap<String, Pair<String, Long>> = HashMap(),
        )

        data class AlbumAcc(
            val id: String,
            val title: String,
            val thumbnailUrl: String?,
            var ms: Long = 0L,
            var plays: Int = 0,
            val songIds: HashSet<String> = HashSet(),
        )

        val songMap = HashMap<String, SongAcc>()
        val artistMap = HashMap<String, ArtistAcc>()
        val albumMap = HashMap<String, AlbumAcc>()

        var totalMs = 0L
        var totalPlays = 0
        var weightedReleaseYearSum = 0.0
        var weightedReleaseYearWeight = 0.0
        var oldestSongTitle: String? = null
        var oldestSongYear: Int? = null
        var newestSongTitle: String? = null
        var newestSongYear: Int? = null

        val currentCalYear = LocalDate.now().year

        for (evWithSong in yearEvents) {
            val ev = evWithSong.event
            val song = evWithSong.song
            val entity = song.song
            val ms = if (ev.playTime > 0L) ev.playTime else (entity.duration.coerceAtLeast(30) * 1000L)

            totalMs += ms
            totalPlays += 1

            val ts = ev.timestamp
            val date = ts.toLocalDate()
            val hour = ts.hour.coerceIn(0, 23)
            val weekdayIdx = (ts.dayOfWeek.value % 7).coerceIn(0, 6)

            monthlyMs[(ts.monthValue - 1).coerceIn(0, 11)] += ms
            hourlyMs[hour] += ms
            weekdayMs[weekdayIdx] += ms
            activeDates.add(date)

            val relYear = (entity.year ?: song.album?.year)?.takeIf { it in 1940..currentCalYear }
            if (relYear != null) {
                weightedReleaseYearSum += relYear.toDouble() * ms.toDouble()
                weightedReleaseYearWeight += ms.toDouble()
                if (oldestSongYear == null || relYear < oldestSongYear!!) {
                    oldestSongYear = relYear
                    oldestSongTitle = entity.title
                }
                if (newestSongYear == null || relYear > newestSongYear!!) {
                    newestSongYear = relYear
                    newestSongTitle = entity.title
                }
            }

            val artistLabel = song.artists.joinToString(", ") { it.name }.ifBlank { "Unknown Artist" }
            val sAcc = songMap.getOrPut(entity.id) {
                SongAcc(
                    id = entity.id,
                    title = entity.title,
                    artistName = artistLabel,
                    albumName = song.album?.title ?: entity.albumName,
                    thumbnailUrl = entity.thumbnailUrl,
                    releaseYear = relYear,
                )
            }
            sAcc.ms += ms
            sAcc.plays += 1
            if (sAcc.firstPlayed == null || ts.isBefore(sAcc.firstPlayed)) {
                sAcc.firstPlayed = ts
            }
            sAcc.hourCounts[hour] += 1
            sAcc.weekdayCounts[weekdayIdx] += 1
            sAcc.dateCounts[date] = (sAcc.dateCounts[date] ?: 0) + 1

            for (artist in song.artists) {
                val aAcc = artistMap.getOrPut(artist.id) {
                    ArtistAcc(
                        id = artist.id,
                        name = artist.name,
                        thumbnailUrl = artist.thumbnailUrl,
                    )
                }
                aAcc.ms += ms
                aAcc.plays += 1
                val prev = aAcc.songMs[entity.id]
                aAcc.songMs[entity.id] = Pair(entity.title, (prev?.second ?: 0L) + ms)
            }

            val album = song.album
            if (album != null) {
                val alAcc = albumMap.getOrPut(album.id) {
                    AlbumAcc(
                        id = album.id,
                        title = album.title,
                        thumbnailUrl = album.thumbnailUrl ?: entity.thumbnailUrl,
                    )
                }
                alAcc.ms += ms
                alAcc.plays += 1
                alAcc.songIds.add(entity.id)
            } else if (!entity.albumName.isNullOrBlank()) {
                val key = "name:${entity.albumName}"
                val alAcc = albumMap.getOrPut(key) {
                    AlbumAcc(
                        id = key,
                        title = entity.albumName!!,
                        thumbnailUrl = entity.thumbnailUrl,
                    )
                }
                alAcc.ms += ms
                alAcc.plays += 1
                alAcc.songIds.add(entity.id)
            }
        }

        val dayNames = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

        val totalMinutes = (totalMs / 60_000L).toInt()
        val totalHours = ((totalMinutes / 60f) * 10f).roundToInt() / 10f
        val activeDayCount = activeDates.size.coerceAtLeast(1)
        val avgDailyMinutes = totalMinutes / activeDayCount
        val longestListeningStreak = computeLongestStreak(activeDates)

        val topSongs = songMap.values
            .sortedWith(compareByDescending<SongAcc> { it.ms }.thenByDescending { it.plays })
            .take(5)
            .map { acc ->
                val sPeakHour = acc.hourCounts.indices.maxByOrNull { acc.hourCounts[it] } ?: 20
                val sPeakDayIdx = acc.weekdayCounts.indices.maxByOrNull { acc.weekdayCounts[it] } ?: 5
                val sPeakDayPlays = acc.weekdayCounts[sPeakDayIdx]
                val sPeakDayPct = if (acc.plays > 0) ((sPeakDayPlays * 100f) / acc.plays).roundToInt() else 0
                val peakDateEntry = acc.dateCounts.maxByOrNull { it.value }
                val firstPlayedStr = acc.firstPlayed?.toLocalDate()?.format(fullDateFmt) ?: "Early $effectiveYear"
                val peakDateStr = peakDateEntry?.key?.format(shortDateFmt) ?: firstPlayedStr
                val peakDateCount = peakDateEntry?.value ?: acc.plays
                val songStreak = computeLongestStreak(acc.dateCounts.keys)
                val peakHourStr = formatHour(sPeakHour)
                val bucket = timeBucket(sPeakHour)
                val dayName = dayNames[sPeakDayIdx]

                val fact = buildString {
                    append("First played on $firstPlayedStr. ")
                    append("Your go-to $dayName $bucket track ($peakHourStr, $sPeakDayPct% on ${dayName}s). ")
                    if (peakDateCount > 1) {
                        append("Peak obsession: $peakDateCount plays on $peakDateStr.")
                    } else {
                        append("Spun across ${acc.dateCounts.size} distinct days.")
                    }
                }

                WrappedSongStat(
                    id = acc.id,
                    title = acc.title,
                    artistName = acc.artistName,
                    albumName = acc.albumName,
                    thumbnailUrl = acc.thumbnailUrl,
                    plays = acc.plays,
                    minutes = (acc.ms / 60_000L).toInt().coerceAtLeast(1),
                    sharePercent = if (totalMs > 0L) ((acc.ms * 1000f / totalMs).roundToInt() / 10f) else 0f,
                    releaseYear = acc.releaseYear,
                    firstPlayedDate = firstPlayedStr,
                    peakHourLabel = peakHourStr,
                    peakTimeBucket = bucket,
                    peakDayName = dayName,
                    peakDayPercent = sPeakDayPct,
                    peakDateLabel = peakDateStr,
                    peakDatePlays = peakDateCount,
                    longestStreakDays = songStreak,
                    interestingFact = fact,
                )
            }

        val topArtists = artistMap.values
            .sortedWith(compareByDescending<ArtistAcc> { it.ms }.thenByDescending { it.plays })
            .take(5)
            .map { acc ->
                val topTrack = acc.songMs.values.maxByOrNull { it.second }?.first
                WrappedArtistStat(
                    id = acc.id,
                    name = acc.name,
                    thumbnailUrl = acc.thumbnailUrl,
                    plays = acc.plays,
                    minutes = (acc.ms / 60_000L).toInt().coerceAtLeast(1),
                    sharePercent = if (totalMs > 0L) ((acc.ms * 1000f / totalMs).roundToInt() / 10f) else 0f,
                    topSongTitle = topTrack,
                )
            }

        val topAlbums = albumMap.values
            .sortedWith(compareByDescending<AlbumAcc> { it.ms }.thenByDescending { it.plays })
            .take(5)
            .map {
                WrappedAlbumStat(
                    id = it.id,
                    title = it.title,
                    thumbnailUrl = it.thumbnailUrl,
                    plays = it.plays,
                    minutes = (it.ms / 60_000L).toInt().coerceAtLeast(1),
                    uniqueSongs = it.songIds.size,
                )
            }

        val monthlyMinutes = monthlyMs.map { (it / 60_000L).toInt() }
        val hourlyMinutes = hourlyMs.map { (it / 60_000L).toInt() }

        val peakMonthIdx = monthlyMinutes.indices.maxByOrNull { monthlyMinutes[it] } ?: 11
        val peakHour = hourlyMinutes.indices.maxByOrNull { hourlyMinutes[it] } ?: 21
        val peakDayIdx = weekdayMs.indices.maxByOrNull { weekdayMs[it] } ?: 0
        val peakHourStr = formatHour(peakHour)
        val peakBucket = timeBucket(peakHour)
        val peakDayName = dayNames[peakDayIdx]

        val nightMs = (21..23).sumOf { hourlyMs[it] } + (0..3).sumOf { hourlyMs[it] }
        val morningMs = (5..10).sumOf { hourlyMs[it] }
        val nightPct = if (totalMs > 0L) ((nightMs * 100L) / totalMs).toInt() else 0
        val morningPct = if (totalMs > 0L) ((morningMs * 100L) / totalMs).toInt() else 0
        val repeatIndex = if (songMap.isNotEmpty()) {
            ((totalPlays.toFloat() / songMap.size) * 10f).roundToInt() / 10f
        } else 0f

        val persona = when {
            nightPct >= 38 -> WrappedPersona(
                title = "The Midnight Audiophile",
                badge = "After-Hours Listener",
                description = "Your best listening happens after dark — $nightPct% of your Chorus sessions happened between 9 PM and 4 AM."
            )
            repeatIndex >= 10f -> WrappedPersona(
                title = "The Loop Devotee",
                badge = "Replay Specialist",
                description = "When a track hits right, you live inside it — averaging ${repeatIndex}x plays per song."
            )
            morningPct >= 35 -> WrappedPersona(
                title = "The Dawn Commuter",
                badge = "Sunrise Soundtrack",
                description = "You set the tone early — $morningPct% of your listening powers up your mornings."
            )
            artistMap.size >= 25 && repeatIndex < 4f -> WrappedPersona(
                title = "The Sonic Explorer",
                badge = "Crate Digger",
                description = "Restless ears and wide horizons — you spun ${artistMap.size} distinct artists this year."
            )
            else -> WrappedPersona(
                title = "The Balanced Curator",
                badge = "Harmonic Explorer",
                description = "You blend comfort favorites with steady discovery across ${songMap.size} tracks."
            )
        }

        val listeningAge = computeListeningAge(
            currentYear = currentCalYear,
            avgReleaseYear = if (weightedReleaseYearWeight > 0.0) (weightedReleaseYearSum / weightedReleaseYearWeight).roundToInt() else null,
            oldestTitle = oldestSongTitle,
            oldestYear = oldestSongYear,
            newestTitle = newestSongTitle,
            newestYear = newestSongYear,
            repeatIndex = repeatIndex,
            nightPct = nightPct,
            morningPct = morningPct,
            uniqueArtists = artistMap.size,
        )

        val topSongQuiz = buildTopSongQuiz(topSongs, effectiveYear)
        val listeningAgeQuiz = buildListeningAgeQuiz(listeningAge)
        val peakMomentQuiz = buildPeakMomentQuiz(peakDayName, peakHourStr, peakBucket, effectiveYear)

        WrappedUiState(
            isLoading = false,
            year = effectiveYear,
            availableYears = years,
            totalMinutes = totalMinutes,
            totalHours = totalHours,
            totalPlays = totalPlays,
            uniqueSongsCount = songMap.size,
            uniqueArtistsCount = artistMap.size,
            uniqueAlbumsCount = albumMap.size,
            avgDailyMinutes = avgDailyMinutes,
            activeDays = activeDates.size,
            longestListeningStreak = longestListeningStreak,
            topSongs = topSongs,
            topArtists = topArtists,
            topAlbums = topAlbums,
            monthlyMinutes = monthlyMinutes,
            hourlyMinutes = hourlyMinutes,
            peakMonthName = monthNames[peakMonthIdx],
            peakMonthMinutes = monthlyMinutes[peakMonthIdx],
            peakHourLabel = peakHourStr,
            peakTimeBucket = peakBucket,
            peakDayName = peakDayName,
            repeatIndex = repeatIndex,
            persona = persona,
            listeningAge = listeningAge,
            topSongQuiz = topSongQuiz,
            listeningAgeQuiz = listeningAgeQuiz,
            peakMomentQuiz = peakMomentQuiz,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WrappedUiState(),
    )

    fun selectYear(year: Int) {
        selectedYear.value = year
    }

    private fun computeLongestStreak(dates: Set<LocalDate>): Int {
        if (dates.isEmpty()) return 0
        val sorted = dates.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1].plusDays(1)) {
                current += 1
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }

    private fun computeListeningAge(
        currentYear: Int,
        avgReleaseYear: Int?,
        oldestTitle: String?,
        oldestYear: Int?,
        newestTitle: String?,
        newestYear: Int?,
        repeatIndex: Float,
        nightPct: Int,
        morningPct: Int,
        uniqueArtists: Int,
    ): WrappedListeningAge {
        if (avgReleaseYear != null) {
            val yearsBack = (currentYear - avgReleaseYear).coerceAtLeast(0)
            val age = (18 + (yearsBack * 0.9f).roundToInt()).coerceIn(16, 76)
            val eraLabel = when {
                avgReleaseYear >= currentYear - 3 -> "Hyper-Current Wave"
                avgReleaseYear >= 2018 -> "Late-2010s / 2020s Pulse"
                avgReleaseYear >= 2010 -> "2010s Golden Era"
                avgReleaseYear >= 2000 -> "2000s Nostalgia Core"
                avgReleaseYear >= 1990 -> "90s Analog Soul"
                avgReleaseYear >= 1980 -> "80s Neon Vintage"
                else -> "Timeless Vinyl Heritage"
            }
            val blurb = buildString {
                append("Your streams centered around $avgReleaseYear, giving your ears a musical age of $age. ")
                if (oldestTitle != null && oldestYear != null && newestYear != null && newestYear - oldestYear >= 5) {
                    append("You time-traveled from $oldestYear ($oldestTitle) all the way to $newestYear.")
                } else {
                    append("You know the exact era that hits your wavelength.")
                }
            }
            return WrappedListeningAge(
                age = age,
                eraLabel = eraLabel,
                averageReleaseYear = avgReleaseYear,
                oldestSongTitle = oldestTitle,
                oldestSongYear = oldestYear,
                newestSongTitle = newestTitle,
                newestSongYear = newestYear,
                blurb = blurb,
            )
        }

        // Habit-derived musical age fallback when track release year metadata is unavailable
        val age = (22 + (if (morningPct >= 30) 6 else 0) + (if (repeatIndex >= 8f) 4 else -2) + (if (nightPct >= 35) -3 else 2) + (if (uniqueArtists >= 30) 3 else 0))
            .coerceIn(18, 48)
        val eraLabel = when {
            age <= 21 -> "Midnight Trendsetter"
            age <= 27 -> "Modern Curator"
            age <= 34 -> "Seasoned Selector"
            else -> "Old-Soul Archivist"
        }
        val blurb = "Based on your listening rhythm, replay loyalty (${repeatIndex}x), and artist breadth ($uniqueArtists artists), your ears clock in at $age."
        return WrappedListeningAge(
            age = age,
            eraLabel = eraLabel,
            averageReleaseYear = null,
            oldestSongTitle = null,
            oldestSongYear = null,
            newestSongTitle = null,
            newestSongYear = null,
            blurb = blurb,
        )
    }

    private fun buildTopSongQuiz(topSongs: List<WrappedSongStat>, year: Int): WrappedTriviaQuestion? {
        if (topSongs.size < 2) return null
        val winner = topSongs.first()
        val rawOptions = topSongs.take(4).map { "${it.title} — ${it.artistName}" }
        val sorted = rawOptions.sortedBy { abs((it + year).hashCode()) }
        val correctIdx = sorted.indexOf("${winner.title} — ${winner.artistName}").coerceAtLeast(0)
        return WrappedTriviaQuestion(
            prompt = "Which track ruled your $year?",
            subtitle = "One song pulled ahead of everything else in your queue.",
            options = sorted,
            correctIndex = correctIdx,
            revealNote = "${winner.title} took #1 with ${winner.plays} plays (${winner.minutes} min)!",
        )
    }

    private fun buildListeningAgeQuiz(listeningAge: WrappedListeningAge): WrappedTriviaQuestion {
        val real = listeningAge.age
        val candidates = listOf(
            (real - 9).coerceAtLeast(15),
            real,
            real + 7,
            real + 16,
        ).distinct().sorted()
        val labels = candidates.map { "$it years old" }
        val correctIdx = candidates.indexOf(real).coerceAtLeast(0)
        return WrappedTriviaQuestion(
            prompt = "How old are your ears?",
            subtitle = "We analyzed the eras and habits behind every play.",
            options = labels,
            correctIndex = correctIdx,
            revealNote = "Your Listening Age is $real — ${listeningAge.eraLabel}!",
        )
    }

    private fun buildPeakMomentQuiz(
        peakDayName: String,
        peakHourLabel: String,
        peakBucket: String,
        year: Int,
    ): WrappedTriviaQuestion {
        val real = "$peakDayName · $peakHourLabel"
        val distractors = listOf(
            "Monday · 8 AM",
            "Wednesday · 2 PM",
            "Friday · 10 PM",
            "Sunday · 5 PM",
        ).filter { it != real }.take(3)
        val options = (distractors + real).sortedBy { abs((it + year).hashCode()) }
        val correctIdx = options.indexOf(real).coerceAtLeast(0)
        return WrappedTriviaQuestion(
            prompt = "When were you locked in the most?",
            subtitle = "Guess your peak day and hour of $year.",
            options = options,
            correctIndex = correctIdx,
            revealNote = "$peakDayName at $peakHourLabel ($peakBucket) was your signature listening window!",
        )
    }

    private fun formatHour(hour: Int): String {
        val h = ((hour % 24) + 24) % 24
        val suffix = if (h >= 12) "PM" else "AM"
        val display = if (h % 12 == 0) 12 else h % 12
        return "$display $suffix"
    }

    private fun timeBucket(hour: Int): String = when (hour) {
        in 5..11 -> "Morning"
        in 12..16 -> "Afternoon"
        in 17..20 -> "Evening"
        else -> "Late Night"
    }
}
