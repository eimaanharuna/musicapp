import io.github.oshai.kotlinlogging.KotlinLogging
import model.Playlist
import model.Song
import playlistService
import playlistSongService
import service.PlaylistService
import service.PlaylistSongService
import service.SongService
import java.util.Scanner

val scanner = Scanner(System.`in`)
val songService = SongService()
val playlistSongService = PlaylistSongService()
val playlistService = PlaylistService()

fun mainMenu(): Int {
    print(
        """ 
         > -------------------------------------
         > |            MUSIC APP               |
         > -------------------------------------
         > | PLAYLIST MENU                      |
         > |   1) Add a playlist                |
         > |   2) List all playlists            |
         > |   3) Update a playlist             |
         > |   4) Delete a playlist             |
         > |   5) Find playlist by ID           |
         > |   6) Run Song Menu                 |
         > |   7) Run PlaylistSong Menu         |
         > |   8) Filter Playlist by Main Genre |
         > -------------------------------------
         > |   0) Exit                          |
         > -------------------------------------
         > ==>> """.trimMargin(">"),
    )
    return readlnOrNull()?.toIntOrNull() ?: -1
}

fun runMenu() {
    logger.info { "Music App Started" }
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> addPlaylist()
            2 -> viewPlaylists()
            3 -> updatePlaylist()
            4 -> deletePlaylist()
            5 -> findPlaylistById()
            6 -> runSongMenu()
            7 -> runManagerMenu()
            8 -> handleFilterPlaylistsByMainGenre(scanner, playlistService)
            0 -> println("Exiting App, Thank you for using our services.")
            else -> println("Invalid Option. Please try again.")
        }
    } while (input != 0)

    logger.info { "Music App Exiting" }
}

private val logger = KotlinLogging.logger {}

fun main() {
    runMenu()
}

fun handleFilterPlaylistsByMainGenre(
    scanner: Scanner,
    playlistService: PlaylistService,
) {
    print("Enter main genre to filter playlists: ")
    val genre = scanner.nextLine()
    val results = playlistService.filterPlaylistsByMainGenre(genre)

    if (results.isEmpty()) {
        println("No playlists found with main genre \"$genre\".")
    } else {
        println("Playlists in \"$genre\" (${results.size}):")
        results.forEach { println(" - $it") }
    }
}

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
            mainGenre = mainGenre,
        ),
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
    val newYear =
        if (yearInput.isNullOrEmpty()) {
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
        println("Invalid playlist ID.")
    } else {
        val removed = playlistService.removePlaylist(id, playlistSongService)
        if (removed) {
            println("Playlist deleted.")
        } else {
            println("Playlist not found.")
        }
    }
}

fun runSongMenu() {
    var input: Int

    do {
        input = songMenu()
        when (input) {
            1 -> addSong()
            2 -> viewSongs()
            3 -> updateSong()
            4 -> deleteSong()
            5 -> findSongById()
            6 -> handleFilterSongsByDanceabilityAndEnergy(scanner, songService)
            7 -> handleSearchSongsByArtist(scanner, songService)
            0 -> println("Returning to main menu...")
            else -> println("Invalid Option. Please try again.")
        }
        println()
    } while (input != 0)
}

fun songMenu(): Int {
    print(
        """ 
         > -------------------------------------
         > |            MUSIC APP               |
         > -------------------------------------
         > | SONG MENU                          |
         > |   1) Add a Song                    |
         > |   2) List all Songs                |
         > |   3) Update a Song                 |
         > |   4) Delete a Song                 |
         > |   5) Find Song by ID               |
         > |   6) Filter Songs by Danceability  |
         > |   7) Search Songs by Artists       |
         > -------------------------------------
         > |   0) Exit                          |
         > -------------------------------------
         > ==>> """.trimMargin(">"),
    )
    print("Choose an option: ")
    return readlnOrNull()?.trim()?.toIntOrNull() ?: -1
}

fun handleSearchSongsByArtist(
    scanner: java.util.Scanner,
    songService: SongService,
) {
    print("Enter artist name to search: ")
    val query = scanner.nextLine()
    val results = songService.searchSongsByArtist(query)

    if (results.isEmpty()) {
        println("No songs found for artist \"$query\".")
    } else {
        println("Found ${results.size} song(s):")
        results.forEach { println(" - $it") }
    }
}

fun handleFilterSongsByDanceabilityAndEnergy(
    scanner: java.util.Scanner,
    songService: SongService,
) {
    print("Enter danceability (L, M, H) or press Enter to skip: ")
    val danceInput = scanner.nextLine().trim().ifEmpty { null }

    print("Enter energy level (1-5) or press Enter to skip: ")
    val energyInputStr = scanner.nextLine().trim()
    val energyInput = if (energyInputStr.isEmpty()) null else energyInputStr.toIntOrNull()

    if (energyInputStr.isNotEmpty() && energyInput == null) {
        println("Invalid energy level. Please enter a number from 1 to 5.")
        return
    }

    val results =
        songService.filterSongsByDanceabilityAndEnergy(
            danceability = danceInput,
            energyLevel = energyInput,
        )

    if (results.isEmpty()) {
        println("No songs matched the selected filter criteria.")
    } else {
        println("Matching songs (${results.size}):")
        results.forEach { println(" - $it") }
    }
}

fun readEnergyLevel(default: Int = 3): Int {
    print("Energy Level (1-5, default $default): ")
    val raw = readlnOrNull()?.trim()
    if (raw.isNullOrEmpty()) return default
    val parsed = raw.toIntOrNull() ?: return default
    return parsed.coerceIn(1, 5)
}

fun readDanceability(default: String = "M"): String {
    print("Danceability (L / M / H, default $default): ")
    val raw = readlnOrNull()?.trim()?.uppercase().orEmpty()
    if (raw.isEmpty()) return default
    return if (raw in setOf("L", "M", "H")) raw else default
}

fun addSong() {
    print("Song Title: ")
    val songTitle = readlnOrNull()?.trim().orEmpty()
    if (songTitle.isBlank()) {
        println("Song title cannot be blank.")
        return
    }

    print("Artist: ")
    val artist = readlnOrNull()?.trim().orEmpty()
    if (artist.isBlank()) {
        println("Artist cannot be blank.")
        return
    }

    print("Duration (seconds): ")
    val duration = (readlnOrNull()?.trim()?.toIntOrNull() ?: 0).coerceAtLeast(0)

    print("Genre: ")
    val genre = readlnOrNull()?.trim().orEmpty().ifBlank { "General" }

    val energyLevel = readEnergyLevel()
    val danceability = readDanceability()
    val songService = SongService()
    songService.addSong(
        Song(
            id = 0,
            songTitle = songTitle,
            duration = duration,
            genre = genre,
            artist = artist,
            energyLevel = energyLevel,
            danceability = danceability,
        ),
    )
    println("Song added.")
}

fun formatSong(s: Song): String =
    "[ID: ${s.id}] ${s.songTitle} - ${s.artist} (${s.duration}s) | Genre: ${s.genre} | Energy: ${s.energyLevel}/5 | Danceability: ${s.danceability}"

fun viewSongs() {
    val songs = songService.getSongs()
    if (songs.isEmpty()) {
        println("No songs found.")
        return
    }

    songs.forEach { s ->
        println(formatSong(s))
    }
}

fun findSongById() {
    print("Enter song ID: ")
    val id = readlnOrNull()?.trim()?.toIntOrNull()
    if (id == null) {
        println("Please enter a valid number.")
        return
    }

    val song = songService.getSongById(id)
    if (song == null) {
        println("No song found with ID $id.")
    } else {
        println(formatSong(song))
    }
}

fun updateSong() {
    print("Enter song ID to update: ")
    val id = readlnOrNull()?.trim()?.toIntOrNull()
    if (id == null) {
        println("Please enter a valid number.")
        return
    }

    val existing = songService.getSongById(id)
    if (existing == null) {
        println("No song found with ID $id.")
        return
    }

    print("New Song Title (current: '${existing.songTitle}', press Enter to keep): ")
    val nameInput = readlnOrNull()?.trim()
    val newTitle = if (nameInput.isNullOrEmpty()) existing.songTitle else nameInput

    print("New Artist (current: '${existing.artist}', press Enter to keep): ")
    val artistInput = readlnOrNull()?.trim()
    val newArtist = if (artistInput.isNullOrEmpty()) existing.artist else artistInput

    print("New Duration in seconds (current: ${existing.duration}, press Enter to keep): ")
    val durationInput = readlnOrNull()?.trim()
    val newDuration =
        if (durationInput.isNullOrEmpty()) {
            existing.duration
        } else {
            durationInput.toIntOrNull()?.coerceAtLeast(0) ?: existing.duration
        }

    print("New Genre (current: '${existing.genre}', press Enter to keep): ")
    val genreInput = readlnOrNull()?.trim()
    val newGenre = if (genreInput.isNullOrEmpty()) existing.genre else genreInput

    val newEnergy = readEnergyLevel(default = existing.energyLevel)
    val newDanceability = readDanceability(default = existing.danceability)

    if (songService.updateSong(id, newTitle, newDuration, newGenre, newArtist, newEnergy, newDanceability)) {
        println("Song updated.")
    } else {
        println("Could not update song with ID $id.")
    }
}

fun deleteSong() {
    print("Enter song ID to delete: ")
    val id = readlnOrNull()?.trim()?.toIntOrNull()
    if (id == null) {
        println("Invalid song ID.")
    } else {
        val removed = songService.removeSong(id, playlistSongService)
        if (removed) {
            println("Song deleted.")
        } else {
            println("Song not found.")
        }
    }
}

fun playlistSongManagerMenu(): Int {
    print(
        """ 
         > -------------------------------------
         > |        PLAYLIST MANAGER APP        |
         > -------------------------------------
         > | Manager MENU                       |
         > |   1) Add a song to playlist        |
         > |   2) View songs in playlist        |
         > |   3) Remove a song in playlist     |
         > -------------------------------------
         > |   0) Back                          |
         > -------------------------------------
         > ==>> """.trimMargin(">"),
    )
    print("Please choose an option: ")
    return readlnOrNull()?.trim()?.toIntOrNull() ?: -1
}

fun runManagerMenu() {
    logger.info { "Welcome to Manager Menu" }
    var input: Int
    do {
        input = playlistSongManagerMenu()
        when (input) {
            1 -> addSongToPlaylistMenu()
            2 -> viewSongsInPlaylistMenu()
            3 -> removeSongFromPlaylistMenu()
            0 -> println("Going back...")
            else -> println("Invalid Option. Please try again.")
        }
    } while (input != 0)
}

fun addSongToPlaylistMenu() {
    print("Enter playlist ID: ")
    val playlistId = readlnOrNull()?.trim()?.toIntOrNull()
    print("Enter song ID: ")
    val songId = readlnOrNull()?.trim()?.toIntOrNull()

    if (playlistId == null || songId == null) {
        println("Invalid playlist ID or song ID.")
        return
    }

    val added =
        playlistSongService.addSongToPlaylist(
            playlistId = playlistId,
            songId = songId,
            playlistService = playlistService,
            songService = songService,
        )
    if (added) {
        println("Song $songId added to playlist $playlistId.")
    } else {
        println("Could not add song (check that both IDs exist and the song isn't already in the playlist).")
    }
}

fun viewSongsInPlaylistMenu() {
    print("Enter playlist ID: ")
    val playlistId = readlnOrNull()?.trim()?.toIntOrNull()
    if (playlistId == null) {
        println("Invalid playlist ID.")
        return
    }

    if (playlistService.getPlaylistById(playlistId) == null) {
        println("Playlist not found.")
        return
    }

    val songs = playlistSongService.getSongsForPlaylist(playlistId, songService)
    if (songs.isEmpty()) {
        println("No songs in playlist $playlistId.")
    } else {
        println("Songs in playlist $playlistId:")
        songs.forEach { song ->
            println(" - [${song.id}] ${song.songTitle} - ${song.artist} (${song.genre}, ${song.duration}s)")
        }
    }
}

fun removeSongFromPlaylistMenu() {
    print("Enter playlist ID: ")
    val playlistId = readlnOrNull()?.trim()?.toIntOrNull()
    print("Enter song ID: ")
    val songId = readlnOrNull()?.trim()?.toIntOrNull()

    if (playlistId == null || songId == null) {
        println("Invalid playlist ID or song ID.")
        return
    }

    val removed = playlistSongService.removeSongFromPlaylist(playlistId, songId)
    if (removed) {
        println("Song $songId removed from playlist $playlistId.")
    } else {
        println("Song $songId was not found in playlist $playlistId.")
    }
}
