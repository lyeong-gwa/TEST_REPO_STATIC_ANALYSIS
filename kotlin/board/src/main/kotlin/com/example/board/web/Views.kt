package com.example.board.web

import com.example.board.domain.Comment
import com.example.board.domain.Member
import com.example.board.domain.Post

// [BadCode][OOP-07] 상위 클래스(domain.PostView)와 같은 이름의 하위 클래스
class PostView(id: Long, title: String, val views: Int) : com.example.board.domain.PostView(id, title)

// [BadCode][OOP-07] 상위 클래스(domain.CommentView)와 같은 이름의 하위 클래스
class CommentView(id: Long, text: String, val author: Long) : com.example.board.domain.CommentView(id, text)

// [BadCode][OOP-07] 상위 클래스(domain.MemberView)와 같은 이름의 하위 클래스
class MemberView(id: Long, name: String, val email: String) : com.example.board.domain.MemberView(id, name)

object Views {
    fun of(post: Post): PostView = PostView(post.id, post.title, post.views)

    fun of(comment: Comment): CommentView = CommentView(comment.id, comment.text, comment.authorId)

    fun of(member: Member): MemberView = MemberView(member.id, member.name, member.email)
}
