package com.example.hobbieslib.data.internet

data class ImageResponse(
    val photos: List<Photo>
)

data class Photo(
    val src: Src
)

data class Src(
    val medium: String
)
