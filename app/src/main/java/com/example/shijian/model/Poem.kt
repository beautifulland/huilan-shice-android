package com.example.shijian.model

data class Poem(
    val id: Int,
    val title: String,
    val author: String,
    val dynasty: String,
    val style: String,
    val content: String,
    val note: String,
    val translation: String,
    val analysis: String,
    val authorIntro: String
)
