package com.example.board.domain

open class Comment(val id: Long, val postId: Long, val authorId: Long, val text: String)

class Reply(id: Long, postId: Long, authorId: Long, text: String, val parentId: Long) :
    Comment(id, postId, authorId, text)
