package model
import kotlinx.serialization.Serializable

@Serializable
class Playlist(
    var id: Int = 0,
    var playlistName: String,
    var yearCreated: Int,
    var mainGenre: String,
)
