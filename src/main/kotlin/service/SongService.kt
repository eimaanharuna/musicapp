package service

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import model.Song
import playlistSongService
import java.io.File

private val logger: KLogger = KotlinLogging.logger {}

class SongService(
    private val storageFile: File = File("data/songs.json"),
) {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

    private val songs = ArrayList<Song>()
    private var lastId = 1

    init {
        loadFromFile()
    }

    private fun getId(): Int = lastId++

    private fun normalizeEnergy(value: Int): Int = value.coerceIn(1, 5)

    private fun normalizeDanceability(value: String): String {
        val cleaned = value.trim().uppercase()
        return if (cleaned in setOf("L", "M", "H")) cleaned else "M"
    }

    fun addSong(song: Song) {
        song.id = getId()
        song.duration = song.duration.coerceAtLeast(0)
        song.energyLevel = normalizeEnergy(song.energyLevel)
        song.danceability = normalizeDanceability(song.danceability)
        songs.add(song)
        saveToFile()
    }

    fun getSongs(): List<Song> = songs.toList()

    fun getSongById(id: Int): Song? = songs.find { it.id == id }

    fun updateSong(
        id: Int,
        songTitle: String,
        duration: Int,
        genre: String,
        artist: String,
        energyLevel: Int,
        danceability: String,
    ): Boolean {
        val target = getSongById(id) ?: return false
        target.songTitle = songTitle
        target.duration = duration.coerceAtLeast(0)
        target.genre = genre
        target.artist = artist
        target.energyLevel = normalizeEnergy(energyLevel)
        target.danceability = normalizeDanceability(danceability)
        saveToFile()
        return true
    }

    fun removeSong(
        id: Int,
        playlistSongService: PlaylistSongService? = null,
    ): Boolean {
        val removed = songs.removeIf { it.id == id }
        if (removed) {
            saveToFile()
            playlistSongService?.removeLinksForSong(id)
            logger.info { "Removed song id=$id" }
        } else {
            logger.warn { "Remove song failed: id=$id not found" }
        }
        return removed
    }

    private fun saveToFile() {
        storageFile.parentFile?.mkdirs()
        storageFile.writeText(json.encodeToString(songs.toList()))
    }

    private fun loadFromFile() {
        if (!storageFile.exists()) return
        val raw = storageFile.readText()
        if (raw.isBlank()) return

        val loaded: List<Song> = json.decodeFromString(raw)
        songs.clear()
        loaded.forEach { s ->
            s.duration = s.duration.coerceAtLeast(0)
            s.energyLevel = normalizeEnergy(s.energyLevel)
            s.danceability = normalizeDanceability(s.danceability)
            songs.add(s)
        }
        lastId = (songs.maxOfOrNull { it.id } ?: 0) + 1
    }

    fun searchSongsByArtist(artistQuery: String?): List<Song> {
        val cleaned = artistQuery?.trim()?.lowercase().orEmpty()
        if (cleaned.isEmpty()) {
            logger.debug { "Search songs by artist skipped: blank query" }
            return emptyList()
        }

        val matches =
            songs.filter { song ->
                song.artist
                    .trim()
                    .lowercase()
                    .contains(cleaned)
            }
        logger.debug { "Search songs by artist='$cleaned' returned ${matches.size} result(s)" }
        return matches
    }

    // Filter songs by danceability ("L", "M", "H") and/or energyLevel (1..5)
    fun filterSongsByDanceabilityAndEnergy(
        danceability: String? = null,
        energyLevel: Int? = null,
    ): List<Song> {
        val cleanedDanceability =
            danceability
                ?.trim()
                ?.uppercase()
                ?.takeIf { it.isNotEmpty() }

        val normalizedEnergy: Int? =
            if (energyLevel != null) {
                normalizeEnergy(energyLevel)
            } else {
                null
            }

        if (cleanedDanceability == null && normalizedEnergy == null) {
            logger.debug { "Filter songs skipped: neither danceability nor energyLevel provided" }
            return emptyList()
        }

        val filtered =
            songs.filter { song ->
                val matchesDanceability =
                    cleanedDanceability == null ||
                        song.danceability.trim().uppercase() == cleanedDanceability

                val matchesEnergy =
                    normalizedEnergy == null ||
                        song.energyLevel == normalizedEnergy

                matchesDanceability && matchesEnergy
            }

        logger.debug {
            "Filter songs (danceability=$cleanedDanceability, energyLevel=$normalizedEnergy) returned ${filtered.size} result(s)"
        }
        return filtered
    }
}
