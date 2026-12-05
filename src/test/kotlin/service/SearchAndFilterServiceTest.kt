package service

import model.Playlist
import model.Song
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class SearchAndFilterServiceTest {
    @TempDir
    lateinit var tempDir: File

    private lateinit var songService: SongService
    private lateinit var playlistService: PlaylistService

    @BeforeEach
    fun setUp() {
        songService = SongService(File(tempDir, "songs.json"))
        songService.addSong(
            Song(
                id = 0,
                songTitle = "Starlight",
                duration = 210,
                genre = "Electronic",
                artist = "Muse",
                energyLevel = 4,
                danceability = "H",
            ),
        )
        songService.addSong(
            Song(
                id = 0,
                songTitle = "Midnight City",
                duration = 243,
                genre = "Synthpop",
                artist = "M83",
                energyLevel = 3,
                danceability = "M",
            ),
        )
        songService.addSong(
            Song(
                id = 0,
                songTitle = "Calm Tide",
                duration = 185,
                genre = "Ambient",
                artist = "Muse",
                energyLevel = 1,
                danceability = "L",
            ),
        )

        playlistService = PlaylistService(File(tempDir, "playlists.json"))
        playlistService.addPlaylist(Playlist(id = 0, playlistName = "Club Mix", yearCreated = 2025, mainGenre = "Electronic"))
        playlistService.addPlaylist(Playlist(id = 0, playlistName = "Evening Drive", yearCreated = 2024, mainGenre = "Synthpop"))
    }

    @Test
    fun `searchSongsByArtist matches case-insensitively and ignores blank queries`() {
        val matches = songService.searchSongsByArtist("muse")
        assertEquals(2, matches.size)
        assertEquals(listOf("Starlight", "Calm Tide"), matches.map { it.songTitle })

        assertTrue(songService.searchSongsByArtist("   ").isEmpty())
        assertTrue(songService.searchSongsByArtist(null).isEmpty())
    }

    @Test
    fun `filterSongsByDanceabilityAndEnergy filters by danceability and energyLevel`() {
        val matches =
            songService.filterSongsByDanceabilityAndEnergy(
                danceability = "h",
                energyLevel = 4,
            )
        assertEquals(1, matches.size)
        assertEquals("Starlight", matches.first().songTitle)
        assertEquals(3, songService.getSongs().size)
    }

    @Test
    fun `filterPlaylistsByMainGenre matches case-insensitively`() {
        val matches = playlistService.filterPlaylistsByMainGenre("electronic")
        assertEquals(1, matches.size)
        assertEquals("Club Mix", matches.first().playlistName)
        assertEquals(2, playlistService.getPlaylists().size)
    }
}
