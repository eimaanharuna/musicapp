package service
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import model.Playlist
import playlistSongService
import java.io.File

private val logger = KotlinLogging.logger {}

class PlaylistService(
    private val storageFile: File = File("data/playlists.json"),
) {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

    private val playlists = ArrayList<Playlist>()
    private var lastId = 1

    init {
        loadFromFile()
    }

    private fun getId(): Int = lastId++

    fun addPlaylist(playlist: Playlist) {
        playlist.id = getId()
        playlists.add(playlist)
        saveToFile()
        logger.info {
            "Added playlist id=${playlist.id}, name='${playlist.playlistName}', year=${playlist.yearCreated}, genre='${playlist.mainGenre}'"
        }
    }

    fun getPlaylists(): List<Playlist> {
        logger.debug { "Fetching all playlists (count=${playlists.size})" }
        return playlists.toList()
    }

    fun getPlaylistById(id: Int): Playlist? {
        val found = playlists.find { it.id == id }
        if (found == null) {
            logger.warn { "Playlist lookup failed: id=$id not found" }
        } else {
            logger.debug { "Found playlist id=$id ('${found.playlistName}')" }
        }
        return found
    }

    fun updatePlaylist(
        id: Int,
        playlistName: String,
        yearCreated: Int,
        mainGenre: String,
    ): Boolean {
        val target = getPlaylistById(id)
        if (target == null) {
            logger.warn { "Update playlist aborted: id=$id not found" }
            return false
        }
        target.playlistName = playlistName
        target.yearCreated = yearCreated
        target.mainGenre = mainGenre
        saveToFile()
        logger.info {
            "Updated playlist id=$id -> name='$playlistName', year=$yearCreated, genre='$mainGenre'"
        }
        return true
    }

    fun removePlaylist(
        id: Int,
        playlistSongService: PlaylistSongService? = null,
    ): Boolean {
        val removed = playlists.removeIf { it.id == id }
        if (removed) {
            saveToFile()
            playlistSongService?.removeLinksForPlaylist(id)
            logger.info { "Removed playlist id=$id" }
        } else {
            logger.warn { "Remove playlist failed: id=$id not found" }
        }
        return removed
    }

    private fun saveToFile() {
        storageFile.parentFile?.mkdirs()
        storageFile.writeText(json.encodeToString(playlists.toList()))
        logger.debug { "Saved ${playlists.size} playlists to ${storageFile.path}" }
    }

    private fun loadFromFile() {
        if (!storageFile.exists()) {
            logger.debug { "Playlist storage file not found at ${storageFile.path}; starting empty" }
            return
        }
        val raw = storageFile.readText()
        if (raw.isBlank()) {
            logger.debug { "Playlist storage file ${storageFile.path} is blank; starting empty" }
            return
        }

        val loaded: List<Playlist> = json.decodeFromString(raw)
        playlists.clear()
        playlists.addAll(loaded)
        lastId = (playlists.maxOfOrNull { it.id } ?: 0) + 1
        logger.info { "Loaded ${playlists.size} playlists from ${storageFile.path} (next id=$lastId)" }
    }

    fun filterPlaylistsByMainGenre(mainGenre: String?): List<Playlist> {
        val cleanedGenre = mainGenre?.trim()?.lowercase().orEmpty()
        if (cleanedGenre.isEmpty()) {
            logger.debug { "Filter playlists by mainGenre skipped: blank genre" }
            return emptyList()
        }

        val matches =
            playlists.filter { playlist ->
                playlist.mainGenre.trim().lowercase() == cleanedGenre
            }
        logger.debug { "Filter playlists by mainGenre='$cleanedGenre' returned ${matches.size} result(s)" }
        return matches
    }
}
