package service

import kotlinx.serialization.json.Json
import model.Playlist
import model.PlaylistSong
import model.Song
import java.io.File

class PlaylistSongService(
    private val filePath: String = "data/playlist_songs.json",
) {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

    private val links: ArrayList<PlaylistSong> = ArrayList()
    private var nextId: Int = 1

    init {
        loadFromFile()
    }

    private fun loadFromFile() {
        val file = File(filePath)
        if (!file.exists()) {
            file.parentFile?.mkdirs()
            saveToFile()
            return
        }

        val text = file.readText().trim()
        if (text.isEmpty()) {
            links.clear()
            nextId = 1
            return
        }

        val loaded: List<PlaylistSong> = json.decodeFromString(text)
        links.clear()
        links.addAll(loaded)
        nextId = (links.maxOfOrNull { it.id } ?: 0) + 1
    }

    private fun saveToFile() {
        val file = File(filePath)
        file.parentFile?.mkdirs()
        file.writeText(json.encodeToString(links.toList()))
    }

    fun addSongToPlaylist(
        playlistId: Int,
        songId: Int,
        playlistService: PlaylistService,
        songService: SongService,
    ): Boolean {
        if (playlistService.getPlaylistById(playlistId) == null) return false
        if (songService.getSongById(songId) == null) return false
        if (links.any { it.playlistId == playlistId && it.songId == songId }) return false

        val link =
            PlaylistSong(
                id = nextId++,
                playlistId = playlistId,
                songId = songId,
            )
        links.add(link)
        saveToFile()
        return true
    }

    fun getAllLinks(): List<PlaylistSong> = links.toList()

    fun getLinkById(id: Int): PlaylistSong? = links.find { it.id == id }

    fun getSongsForPlaylist(
        playlistId: Int,
        songService: SongService,
    ): List<Song> =
        links
            .filter { it.playlistId == playlistId }
            .mapNotNull { songService.getSongById(it.songId) }

    fun getPlaylistsForSong(
        songId: Int,
        playlistService: PlaylistService,
    ): List<Playlist> =
        links
            .filter { it.songId == songId }
            .mapNotNull { playlistService.getPlaylistById(it.playlistId) }

    fun updateLink(
        linkId: Int,
        newPlaylistId: Int,
        newSongId: Int,
        playlistService: PlaylistService,
        songService: SongService,
    ): Boolean {
        val target = getLinkById(linkId) ?: return false
        if (playlistService.getPlaylistById(newPlaylistId) == null) return false
        if (songService.getSongById(newSongId) == null) return false
        if (links.any { it.id != linkId && it.playlistId == newPlaylistId && it.songId == newSongId }) {
            return false
        }

        target.playlistId = newPlaylistId
        target.songId = newSongId
        saveToFile()
        return true
    }

    fun removeSongFromPlaylist(
        playlistId: Int,
        songId: Int,
    ): Boolean {
        val removed = links.removeIf { it.playlistId == playlistId && it.songId == songId }
        if (removed) {
            saveToFile()
        }
        return removed
    }

    fun removeLinkById(linkId: Int): Boolean {
        val removed = links.removeIf { it.id == linkId }
        if (removed) {
            saveToFile()
        }
        return removed
    }

    fun removeLinksForPlaylist(playlistId: Int): Int {
        val before = links.size
        val removed = links.removeIf { it.playlistId == playlistId }
        if (removed) {
            saveToFile()
        }
        return before - links.size
    }

    fun removeLinksForSong(songId: Int): Int {
        val before = links.size
        val removed = links.removeIf { it.songId == songId }
        if (removed) {
            saveToFile()
        }
        return before - links.size
    }
}
