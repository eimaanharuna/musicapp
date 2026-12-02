package service

import model.Playlist

class PlaylistService {

    private val playlists = ArrayList<Playlist>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addPlaylist(playlist: Playlist) {
        playlist.id = getId()
        playlists.add(playlist)
    }

    fun getPlaylists(): List<Playlist> {
        return playlists.toList()
    }

}