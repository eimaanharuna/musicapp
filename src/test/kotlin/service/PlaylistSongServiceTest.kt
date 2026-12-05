package service.service

import model.Playlist
import model.Song
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import service.PlaylistService
import service.PlaylistSongService
import service.SongService

class PlaylistSongServiceTest {
    private lateinit var songService: SongService
    private lateinit var playlistService: PlaylistService
    private lateinit var playlistSongService: PlaylistSongService

    @BeforeEach
    fun setUp() {
        songService = SongService()
        playlistService = PlaylistService()
        playlistSongService = PlaylistSongService()
    }

    @Test
    fun `addSongToPlaylist links existing song and playlist and rejects duplicates`() {
        val song =
            Song(
                songTitle = "evan",
                duration = 293,
                genre = "pop",
                artist = "yeule",
                energyLevel = 5,
                danceability = "H",
            )
        songService.addSong(song)
        val savedSong = songService.getSongs().last()

        val playlist =
            Playlist(
                playlistName = "Late Night",
                yearCreated = 2026,
                mainGenre = "pop",
            )
        playlistService.addPlaylist(playlist)
        val savedPlaylist = playlistService.getPlaylists().last()

        val firstAdd =
            playlistSongService.addSongToPlaylist(
                playlistId = savedPlaylist.id,
                songId = savedSong.id,
                playlistService = playlistService,
                songService = songService,
            )
        val duplicateAdd =
            playlistSongService.addSongToPlaylist(
                playlistId = savedPlaylist.id,
                songId = savedSong.id,
                playlistService = playlistService,
                songService = songService,
            )

        Assertions.assertTrue(firstAdd)
        Assertions.assertFalse(duplicateAdd)
        Assertions.assertEquals(1, playlistSongService.getSongsForPlaylist(savedPlaylist.id, songService).size)
    }

    @Test
    fun `addSongToPlaylist returns false when playlist or song does not exist`() {
        val result =
            playlistSongService.addSongToPlaylist(
                playlistId = 999_999,
                songId = 999_999,
                playlistService = playlistService,
                songService = songService,
            )

        Assertions.assertFalse(result)
    }

    @Test
    fun `getSongsForPlaylist and getPlaylistsForSong return expected related entities`() {
        songService.addSong(Song(0, "Track One", 180, "ambient", "Artist A", 2, "L"))
        songService.addSong(Song(0, "Track Two", 210, "electronic", "Artist B", 4, "H"))
        val addedSongs = songService.getSongs().takeLast(2)

        playlistService.addPlaylist(Playlist(playlistName = "Focus", yearCreated = 2026, mainGenre = "ambient"))
        playlistService.addPlaylist(Playlist(playlistName = "Workout", yearCreated = 2026, mainGenre = "electronic"))
        val addedPlaylists = playlistService.getPlaylists().takeLast(2)

        playlistSongService.addSongToPlaylist(addedPlaylists[0].id, addedSongs[0].id, playlistService, songService)
        playlistSongService.addSongToPlaylist(addedPlaylists[1].id, addedSongs[0].id, playlistService, songService)
        playlistSongService.addSongToPlaylist(addedPlaylists[0].id, addedSongs[1].id, playlistService, songService)

        val songsInP1 = playlistSongService.getSongsForPlaylist(addedPlaylists[0].id, songService)
        Assertions.assertEquals(2, songsInP1.size)
        Assertions.assertTrue(songsInP1.any { it.songTitle == "Track One" })
        Assertions.assertTrue(songsInP1.any { it.songTitle == "Track Two" })

        val playlistsForS1 = playlistSongService.getPlaylistsForSong(addedSongs[0].id, playlistService)
        Assertions.assertEquals(2, playlistsForS1.size)
    }

    @Test
    fun `removeSongFromPlaylist removes only the target link`() {
        songService.addSong(Song(0, "Removable", 200, "indie", "Artist C", 3, "M"))
        val savedSong = songService.getSongs().last()

        playlistService.addPlaylist(Playlist(playlistName = "Temp List", yearCreated = 2026, mainGenre = "indie"))
        val savedPlaylist = playlistService.getPlaylists().last()

        playlistSongService.addSongToPlaylist(savedPlaylist.id, savedSong.id, playlistService, songService)

        val removed = playlistSongService.removeSongFromPlaylist(savedPlaylist.id, savedSong.id)
        val removedAgain = playlistSongService.removeSongFromPlaylist(savedPlaylist.id, savedSong.id)

        Assertions.assertTrue(removed)
        Assertions.assertFalse(removedAgain)
        Assertions.assertTrue(playlistSongService.getSongsForPlaylist(savedPlaylist.id, songService).isEmpty())
    }

    @Test
    fun `getLinkById finds existing link and returns null for missing id`() {
        songService.addSong(Song(0, "Link Check", 195, "rock", "Artist D", 4, "M"))
        val savedSong = songService.getSongs().last()

        playlistService.addPlaylist(Playlist(playlistName = "Link Playlist", yearCreated = 2026, mainGenre = "rock"))
        val savedPlaylist = playlistService.getPlaylists().last()

        playlistSongService.addSongToPlaylist(savedPlaylist.id, savedSong.id, playlistService, songService)
        val createdLink = playlistSongService.getAllLinks().last()

        Assertions.assertNotNull(playlistSongService.getLinkById(createdLink.id))
        Assertions.assertNull(playlistSongService.getLinkById(-1))
    }
}
