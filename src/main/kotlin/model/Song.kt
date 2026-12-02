package model

import kotlinx.serialization.Serializable
@Serializable
 class Song (
    var id: Int = 0,
    var songTitle: String,
    var duration: Int,
    var genre: String,
    var artist: String,
    var energyLevel: Int,
    var danceability: String,
 )