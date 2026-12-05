package model
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistSong(
    var id: Int = 0,
    var playlistId: Int,
    var songId: Int,
)
