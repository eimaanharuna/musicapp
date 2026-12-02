import model.Playlist
import playlistService
import service.PlaylistService

fun mainMenu(): Int {
    print(""" 
         > -------------------------------------
         > |            MUSIC APP               |
         > -------------------------------------
         > | NOTE MENU                          |
         > |   1) Add a playlist                |
         > |   2) List all playlists            |
         > |   3) Update a playlist             |
         > |   4) Delete a playlist             |
         > |   5) Find playlist by ID           |
         > -------------------------------------
         > |   0) Exit                          |
         > -------------------------------------
         > ==>> """.trimMargin(">"))
    return readlnOrNull()?.toIntOrNull() ?: -1
}

fun runMenu (){
    var input : Int
    do {
        input = mainMenu()
        when(input) {
            1 -> addPlaylist()
            2 -> viewPlaylists()
            3 -> updatePlaylist()
            4 -> deletePlaylist()
            5 -> findPlaylistById()
            0 -> println("Exiting App, Thank you for using our services.")
            else -> println("Invalid Option. Please try again.")
        }
    } while (input != 0)
}

fun main(){
    runMenu()
}

val playlistService = PlaylistService()

fun addPlaylist(){
    print("Playlist Name: ")
    val name = readlnOrNull() ?: ""

    print("How many songs?: ")
    val songCount = readlnOrNull()?.toIntOrNull() ?: 0

    print("How long is the playlist?: ")
    val duration = readlnOrNull()?.toIntOrNull() ?: 1

    playlistService.addPlaylist(
        Playlist(0, name, songCount, duration, )
    )

    println("Playlist added")
}

fun viewPlaylists(){
    val playlists = playlistService.getPlaylists()
    if (playlists.isEmpty()){
        println("No playlists found")
        return
    }

    playlists.forEach { p ->
        println("[ID: ${p.id}] ${p.name} - ${p.songCount} songs, ${p.duration} min")
    }

}

fun findPlaylistById() {
    print("Enter playlist ID: ")
    val id = readlnOrNull()?.toIntOrNull()
    if (id == null) {
        println("No ID found")
        return
    }
    val playlist = playlistService.getPlaylists().find { it.id == id }
    if (playlist == null) {
        println("No playlist found with ID $id.")
    } else {
        println("[ID: ${playlist.id}] ${playlist.name} - ${playlist.songCount} songs, ${playlist.duration} min")
    }
}

fun updatePlaylist() {
    print("Enter playlist ID to update: ")
    val id = readlnOrNull()?.toIntOrNull()
    if (id == null) {
        println("Please enter a valid number.")
        return
    }

    val existing = playlistService.getPlaylists().find { it.id == id }
    if (existing == null) {
        println("No playlist found with ID $id.")
        return
    }

    print("New Name (current: '${existing.name}', press Enter to keep): ")
    val nameInput = readlnOrNull()?.trim()
    val newName = if (nameInput.isNullOrEmpty()) existing.name else nameInput

    print("New Song Count (current: ${existing.songCount}, press Enter to keep): ")
    val songInput = readlnOrNull()?.trim()
    val newSongCount = if (songInput.isNullOrEmpty()) {
        existing.songCount
    } else {
        songInput.toIntOrNull()?.coerceAtLeast(0) ?: existing.songCount
    }

    print("New Duration (current: ${existing.duration}, press Enter to keep): ")
    val durationInput = readlnOrNull()?.trim()
    val newDuration = if (durationInput.isNullOrEmpty()) {
        existing.duration
    } else {
        durationInput.toIntOrNull()?.coerceAtLeast(0) ?: existing.duration
    }

    existing.name = newName
    existing.songCount = newSongCount
    existing.duration = newDuration
    println("Playlist updated.")
}

fun deletePlaylist() {
    print("Enter playlist ID to delete: ")
    val id = readlnOrNull()?.toIntOrNull()
    if (id == null) {
        println("Please enter a valid number.")
        return
    }

    val removed = playlistService.getPlaylists().find { it.id == id }
    if (removed == null) {
        println("No playlist found with ID $id.")
    } else {
        // If your getPlaylists() returns a copy, add a removeById(id: Int): Boolean method on PlaylistService
        println("Select option 5 once you add removeById(id) to PlaylistService.")
    }
}