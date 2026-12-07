package com.example.board.domain

enum class PostStatus { DRAFT, PUBLISHED, HIDDEN }

data class Post(
    val id: Long,
    val title: String,
    val body: String,
    val authorId: Long,
    val categoryId: Long,
    val status: PostStatus = PostStatus.PUBLISHED,
    val views: Int = 0,
)
