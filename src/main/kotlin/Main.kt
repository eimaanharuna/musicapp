import io.github.oshai.kotlinlogging.KotlinLogging
import model.Playlist
import playlistService
import service.PlaylistService

fun mainMenu(): Int {
    print(""" 
         > -------------------------------------
         > |            MUSIC APP               |
         > -------------------------------------
         > | PLAYLIST MENU                          |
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
    logger.info { "Music App Started" }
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

    logger.info { "Music App Exiting" }

}

private val logger = KotlinLogging.logger {}

fun main(){
    runMenu()
}

val playlistService = PlaylistService()

fun addPlaylist() {
    print("Playlist Name: ")
    val playlistName = readlnOrNull()?.trim().orEmpty()
    if (playlistName.isBlank()) {
        println("Please change name as playlist name cannot be blank.")
        return
    }

    print("Year Created: ")
    val yearCreated = readlnOrNull()?.toIntOrNull() ?: 2026

    print("Main Genre: ")
    val mainGenre = readlnOrNull()?.trim().orEmpty().ifBlank { "General" }

    playlistService.addPlaylist(
        Playlist(
            id = 0,
            playlistName = playlistName,
            yearCreated = yearCreated,
            mainGenre = mainGenre
        )
    )
    println("Playlist added.")

}

fun viewPlaylists() {
    val playlists = playlistService.getPlaylists()
    if (playlists.isEmpty()) {
        println("No playlists found.")
        return
    }

    playlists.forEach { p ->
        println("[ID: ${p.id}] ${p.playlistName} (${p.yearCreated}) - Genre: ${p.mainGenre}")
    }
}

fun findPlaylistById() {
    print("Enter playlist ID: ")
    val id = readlnOrNull()?.toIntOrNull()
    if (id == null) {
        println("Please enter a valid number.")
        return
    }

    val playlist = playlistService.getPlaylistById(id)
    if (playlist == null) {
        println("No playlist found with ID $id. Please try again")
    } else {
        println("[ID: ${playlist.id}] ${playlist.playlistName} (${playlist.yearCreated}) — Genre: ${playlist.mainGenre}")
    }
}

fun updatePlaylist() {
    print("Enter playlist ID to update: ")
    val id = readlnOrNull()?.toIntOrNull()
    if (id == null) {
        println("Please try again and enter a valid number.")
        return
    }

    val existing = playlistService.getPlaylistById(id)
    if (existing == null) {
        println("No playlist found with ID $id.")
        return
    }

    print("New Playlist Name (current: '${existing.playlistName}', press Enter to keep): ")
    val nameInput = readlnOrNull()?.trim()
    val newName = if (nameInput.isNullOrEmpty()) existing.playlistName else nameInput

    print("New Year Created (current: ${existing.yearCreated}, press Enter to keep): ")
    val yearInput = readlnOrNull()?.trim()
    val newYear = if (yearInput.isNullOrEmpty()) {
        existing.yearCreated
    } else {
        yearInput.toIntOrNull() ?: existing.yearCreated
    }

    print("New Main Genre (current: '${existing.mainGenre}', press Enter to keep): ")
    val genreInput = readlnOrNull()?.trim()
    val newGenre = if (genreInput.isNullOrEmpty()) existing.mainGenre else genreInput

    if (playlistService.updatePlaylist(id, newName, newYear, newGenre)) {
        println("Playlist updated.")
    } else {
        println("Could not update playlist with ID $id.")
    }
}

fun deletePlaylist() {
    print("Enter playlist ID to delete: ")
    val id = readlnOrNull()?.toIntOrNull()
    if (id == null) {
        println("Please enter a valid number.")
        return
    }

    if (playlistService.removePlaylist(id)) {
        println("Playlist deleted.")
    } else {
        println("No playlist found with ID $id.")
    }
}