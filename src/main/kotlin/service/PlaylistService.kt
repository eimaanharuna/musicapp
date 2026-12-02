package service
import io.github.oshai.kotlinlogging.KotlinLogging
import model.Playlist

private val logger = KotlinLogging.logger {}

class PlaylistService {
    private val playlists = ArrayList<Playlist>()
    private var lastId = 1

    private fun getId(): Int = lastId++

    fun addPlaylist(playlist: Playlist) {
        playlist.id = getId()
        playlists.add(playlist)
        logger.info { "Added playlist id=${playlist.id}, name='${playlist.playlistName}', year=${playlist.yearCreated}, genre='${playlist.mainGenre}'" }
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

    fun updatePlaylist(id: Int, playlistName: String, yearCreated: Int, mainGenre: String): Boolean {
        val target = getPlaylistById(id)
        if (target == null) {
            logger.warn { "Update aborted: playlist id=$id not found" }
            return false
        }
        target.playlistName = playlistName
        target.yearCreated = yearCreated
        target.mainGenre = mainGenre
        logger.info { "Updated playlist id=$id -> name='$playlistName', year=$yearCreated, genre='$mainGenre'" }
        return true
    }

    fun removePlaylist(id: Int): Boolean {
        val removed = playlists.removeIf { it.id == id }
        if (removed) {
            logger.info { "Removed playlist id=$id" }
        } else {
            logger.warn { "Remove failed: playlist id=$id not found" }
        }
        return removed
    }
}